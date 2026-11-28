package io.github.zzpby.tickcount.ui.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.edit
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.data.EventStore
import io.github.zzpby.tickcount.data.SettingsStore
import io.github.zzpby.tickcount.domain.CountdownUnit
import io.github.zzpby.tickcount.domain.UnitCount
import io.github.zzpby.tickcount.domain.WidgetCountdown
import io.github.zzpby.tickcount.domain.WidgetShape
import io.github.zzpby.tickcount.domain.breakdownOf
import io.github.zzpby.tickcount.domain.countdownTo
import io.github.zzpby.tickcount.domain.storedWidgetEventId
import io.github.zzpby.tickcount.domain.widgetBoundaryFor
import io.github.zzpby.tickcount.domain.widgetCountdownFor
import io.github.zzpby.tickcount.domain.widgetDisplayEvent
import io.github.zzpby.tickcount.domain.widgetShapeFor
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.ConcurrentHashMap

private const val PREFS = "tickcount_widgets"
private const val KEY_ACTION_TICK = "io.github.zzpby.tickcount.WIDGET_TICK"
private const val TAG = "TickCountWidget"

/** Both arrangements own a clock, and every update re-bases both. */
private val CLOCKS = intArrayOf(R.id.row_clock, R.id.col_clock)

/** The ink the widget's most important text is drawn in, in either arrangement. */
private val PRIMARY_TEXTS = intArrayOf(
    R.id.row_days,
    R.id.row_clock,
    R.id.col_days,
    R.id.col_clock,
)

/** The quieter lines: the countdown's name, the date under the clock, and the switch. */
private val SECONDARY_TEXTS = intArrayOf(
    R.id.row_name,
    R.id.col_name,
    R.id.col_date,
    R.id.row_switch,
    R.id.col_switch,
)

/**
 * The two ways a single home-screen widget can decide what it counts down to.
 *
 * The choice is the provider, not a stored value: the widget picker offers two entries, and
 * an instance never changes from one kind to the other. That keeps the automatic one free of
 * a switch, a binding and a picker, and lets the manual one keep all three.
 */
enum class SingleWidgetKind {
    /** Shows the nearest countdown still ahead, moving on by itself; nothing to pick. */
    AUTO,

    /** Shows an explicitly chosen countdown, with a corner switch to the picker. */
    MANUAL,
}

/**
 * The home-screen widget's plumbing, kept out of the providers so a receiver stays a thin
 * translation of framework callbacks.
 *
 * The display is split in two on purpose. A widget cannot be redrawn every second
 * — Android allows one periodic update per half hour — so the whole-day count is
 * static text and the ticking comes from a `Chronometer`, which the system drives
 * on its own without waking this app at all.
 */
object CountdownWidgets {

    /**
     * The boundary each placed instance's alarm is already armed for, keyed by widget id.
     *
     * A resize fires the options callback many times over, and re-arming on every one of
     * those steps is a system call per frame for no gain. The boundary is compared rather
     * than the widget, because the right instant changes the moment the countdown it shows
     * is edited — and a value that is no longer right has to replace the alarm, not skip it.
     */
    private val scheduledBoundaries = ConcurrentHashMap<Int, Long>()

    // ------------------------------------------------------------- placement

    /**
     * The countdown a manual widget instance was configured to show.
     *
     * Stored as the countdown's id rather than its date, so that editing a
     * countdown's date — or putting a second one on the same day — leaves the widget
     * pointing at the same countdown. The automatic kind has no binding at all: its
     * countdown is "whatever is next", which is not a value worth storing.
     *
     * Read out of the preference map rather than with `getString`, because this key held
     * a long (the date) before it held a string (the id). `getString` throws on the older
     * one, and a thrown draw is swallowed as "not drawn this time" — which is how a widget
     * placed before that change came to be frozen for good, reaching only a reinstall.
     * An old value is dropped on sight; the id it would map to cannot be recovered from a
     * date, so the widget falls back to the next countdown and draws.
     */
    fun savedEventId(context: Context, appWidgetId: Int): String? {
        val prefs = prefs(context)
        val key = key(appWidgetId)
        val stored = prefs.all[key]
        val id = storedWidgetEventId(stored)
        if (id == null && stored != null) {
            prefs.edit { remove(key) }
        }
        return id
    }

    fun saveEventId(context: Context, appWidgetId: Int, eventId: String) {
        prefs(context).edit { putString(key(appWidgetId), eventId) }
    }

    fun forget(context: Context, appWidgetId: Int) {
        prefs(context).edit { remove(key(appWidgetId)) }
        cancelTick(context, appWidgetId)
    }

    private fun key(appWidgetId: Int) = "widget_$appWidgetId"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // -------------------------------------------------------------- redrawing

    /** Every placed instance of both kinds, for when the app's own data changed underneath. */
    fun refreshAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        manager.getAppWidgetIds(
            ComponentName(context, CountdownWidgetProvider::class.java)
        ).forEach { update(context, it, SingleWidgetKind.MANUAL) }
        manager.getAppWidgetIds(
            ComponentName(context, AutoCountdownWidgetProvider::class.java)
        ).forEach { update(context, it, SingleWidgetKind.AUTO) }
    }

    fun update(
        context: Context,
        appWidgetId: Int,
        kind: SingleWidgetKind,
        options: Bundle? = null,
    ) {
        try {
            draw(context, appWidgetId, kind, options)
        } catch (error: RuntimeException) {
            // A widget that throws once must not stay frozen for ever. Swallowing it
            // here means the next callback — the half-hourly update, the next resize,
            // the app being opened — gets a fresh attempt rather than a dead receiver.
            Log.w(TAG, "could not draw widget $appWidgetId", error)
        }
    }

    /**
     * Redraws everything after one of the alarms fired.
     *
     * The per-widget guard is dropped first: an alarm is inexact, and the instant it was
     * armed for is not necessarily the instant it is delivered at — a boundary computed
     * from "right now" can therefore come out equal to the one that has just fired, and
     * the draw would skip re-arming an alarm that no longer exists. Clearing the map costs
     * one `setAndAllowWhileIdle` per placed instance, once per boundary.
     */
    fun refreshAfterTick(context: Context) {
        scheduledBoundaries.clear()
        refreshAllWidgets(context)
    }

    private fun draw(
        context: Context,
        appWidgetId: Int,
        kind: SingleWidgetKind,
        options: Bundle?,
    ) {
        val manager = AppWidgetManager.getInstance(context)
        val (widthDp, heightDp) = widgetSize(manager, appWidgetId, options)
        val shape = widgetShapeFor(widthDp, heightDp)
        Log.d(TAG, "widget $appWidgetId ($kind) measured ${widthDp}x${heightDp}dp -> $shape")

        // One layout id for every shape, so a resize is an ordinary property change
        // rather than a re-inflate. See the layout's own comment for why that matters.
        val views = RemoteViews(context.packageName, R.layout.widget_countdown_v2)

        // Read once: the panel and the switch setting come from the same document, and the
        // draw should not see a settings write land between the two.
        val settings = SettingsStore(context).load()
        views.applyPalette(
            palette = widgetPalette(context, settings.widgetPanel),
            panelId = R.id.widget_root,
            primaryIds = PRIMARY_TEXTS,
            secondaryIds = SECONDARY_TEXTS,
        )

        // A manual widget whose countdown was deleted falls back to what the automatic one
        // would show. The decision itself lives in the domain, where a test can reach it.
        val today = LocalDate.now()
        val events = EventStore(context).load()
        val binding = if (kind == SingleWidgetKind.MANUAL) {
            savedEventId(context, appWidgetId)
        } else {
            null
        }
        val event = widgetDisplayEvent(events = events, binding = binding, today = today)
        val switch = kind == SingleWidgetKind.MANUAL && settings.widgetManualSwitch

        arrange(views, shape, switch)
        if (event == null) {
            renderEmpty(context, views, shape)
        } else {
            render(context, views, event, shape)
        }

        views.setOnClickPendingIntent(
            R.id.widget_root,
            openApp(context, appWidgetId, eventId = event?.id),
        )
        if (switch) {
            val picker = switchToPicker(context, appWidgetId)
            views.setOnClickPendingIntent(R.id.row_switch, picker)
            views.setOnClickPendingIntent(R.id.col_switch, picker)
        }
        manager.updateAppWidget(appWidgetId, views)
        scheduleNextTick(context, appWidgetId, event)
    }

    /**
     * Fills both arrangements in, so that a resize has nothing to do but flip visibility.
     *
     * Every id written here exists in the single layout whether or not its arrangement is
     * the one on screen.
     *
     * A countdown that names a time says so on the widget, and where depends on the shape:
     * the stacked arrangement has a date line to put it on, and the others have only the
     * day word, so it goes there instead. Without this the widget counted to half past nine
     * while showing nothing but a date — the arithmetic and the words disagreed.
     */
    private fun render(
        context: Context,
        views: RemoteViews,
        event: CountdownEvent,
        shape: WidgetShape,
    ) {
        val now = ZonedDateTime.now()
        val countdown = widgetCountdownFor(event.date, now, event.time)
        val target = event.target(now.zone)
        val time = event.time?.format(widgetFormatter(context, R.string.time_format))

        views.setTextViewText(R.id.row_name, event.title)
        views.setTextViewText(R.id.col_name, event.title)
        // The stacked arrangement has room to spell the countdown out in calendar
        // units; the one-line arrangement keeps the single day total.
        views.setTextViewText(R.id.row_days, withTime(context, dayLabel(context, countdown), time))
        views.setTextViewText(
            R.id.col_days,
            withTime(
                context,
                calendarLabel(context, target, now, countdown),
                // Nothing to add here: the date line below carries it.
                time.takeIf { shape != WidgetShape.STACK },
            ),
        )
        views.setTextViewText(R.id.col_date, dateLabel(context, event, time))

        // The Chronometer is anchored to the nearer midnight, never to the target
        // itself: counting to a date months away would render as thousands of
        // hours. `null` format leaves Android's own HH:MM:SS.
        val elapsed = SystemClock.elapsedRealtime()
        val offset = countdown.secondsToBoundary * 1_000L
        val base = if (countdown.countingDown) elapsed + offset else elapsed - offset
        CLOCKS.forEach { id ->
            views.setChronometer(id, base, null, true)
            views.setChronometerCountDown(id, countdown.countingDown)
        }
    }

    /** "明天 09:30" — the time only where the shape has nowhere else to put it. */
    private fun withTime(context: Context, label: String, time: String?): String =
        if (time == null) label else context.getString(R.string.text_with_time, label, time)

    /**
     * The line under the countdown's name: the date, and the time it names.
     *
     * The weekday gives way to the time rather than sitting beside it. A widget is short of
     * width, and for a countdown set to half past nine, "09:30" says more than "Friday".
     */
    private fun dateLabel(context: Context, event: CountdownEvent, time: String?): String =
        if (time == null) {
            event.date.format(widgetFormatter(context, R.string.date_format_full))
        } else {
            context.getString(
                R.string.text_with_time,
                event.date.format(widgetFormatter(context, R.string.date_format_short)),
                time,
            )
        }

    private fun renderEmpty(context: Context, views: RemoteViews, shape: WidgetShape) {
        val message = context.getString(R.string.label_no_countdown)
        views.setTextViewText(R.id.row_name, message)
        views.setTextViewText(R.id.col_name, message)
        views.setTextViewText(R.id.row_days, "")
        views.setTextViewText(R.id.col_days, "")
        views.setTextViewText(R.id.col_date, "")

        // Nothing to hand out: the switch stays out of the way until there is, and the
        // small arrangement gives its band back rather than holding an empty line.
        views.setViewVisibility(R.id.row_switch, View.GONE)
        views.setViewVisibility(R.id.col_switch, View.GONE)
        if (shape != WidgetShape.STACK) {
            views.setViewVisibility(R.id.col_footer, View.GONE)
        }

        // A stopped clock cannot be hidden outright in every launcher, so it is left
        // showing a dash rather than a stalled number.
        val now = SystemClock.elapsedRealtime()
        CLOCKS.forEach { views.setChronometer(it, now, "—", false) }

        // Even the narrowest shape can say why it is empty. In the one-line shape the
        // whole column is hidden anyway, so this costs nothing there.
        views.setViewVisibility(R.id.col_name, View.VISIBLE)
    }

    /**
     * How far off the countdown is, in the words a person would use.
     *
     * Today is today whether its moment is still ahead or has just gone by — only the clock
     * changes direction — and tomorrow is tomorrow at any hour of today, because the count
     * is in calendar days like the list's.
     */
    private fun dayLabel(context: Context, countdown: WidgetCountdown): String = when {
        countdown.days == 0L -> context.getString(R.string.widget_today)
        countdown.countingDown && countdown.days == 1L -> context.getString(R.string.widget_tomorrow)
        // A plural resource rather than a plain string: English needs "1 day left",
        // and Chinese carries a single `other` form.
        countdown.countingDown -> context.resources.getQuantityString(
            R.plurals.widget_days_left,
            countdown.days.toInt(),
            countdown.days,
        )

        else -> context.resources.getQuantityString(
            R.plurals.widget_days_ago,
            (-countdown.days).toInt(),
            (-countdown.days),
        )
    }

    /**
     * The tall shape's label: the same countdown spelled out in calendar units.
     *
     * "Today" and "tomorrow" stay words in both shapes — they are shorter and
     * clearer than the arithmetic that produces them. Everything else becomes the
     * years/months/days split, so a date a year out reads "1 year 1 month 4 days"
     * where the one-row shape has room only for "400 days".
     */
    private fun calendarLabel(
        context: Context,
        target: ZonedDateTime,
        now: ZonedDateTime,
        countdown: WidgetCountdown,
    ): String = when {
        countdown.days == 0L -> context.getString(R.string.widget_today)
        countdown.countingDown && countdown.days == 1L -> context.getString(R.string.widget_tomorrow)
        else -> {
            val spelled = spelledOut(context, breakdownOf(countdownTo(target, now).parts))
            // Only reachable if every unit came out zero, which the cases above
            // should have caught; the total is a safe thing to fall back to.
            if (spelled.isEmpty()) {
                dayLabel(context, countdown)
            } else {
                context.getString(
                    if (countdown.countingDown) {
                        R.string.widget_breakdown_left
                    } else {
                        R.string.widget_breakdown_ago
                    },
                    spelled,
                )
            }
        }
    }

    /** "1 year 1 month 4 days" — each unit carries its own separator. */
    private fun spelledOut(context: Context, units: List<UnitCount>): String {
        val resources = context.resources
        return units.joinToString("") { (unit, count) ->
            val plural = when (unit) {
                CountdownUnit.YEAR -> R.plurals.widget_years
                CountdownUnit.MONTH -> R.plurals.widget_months
                CountdownUnit.DAY -> R.plurals.widget_breakdown_days
            }
            resources.getQuantityString(plural, count.toInt(), count)
        }.trim()
    }

    // ----------------------------------------------------------------- shapes

    /**
     * Shows the rows the shape has room for and hides the rest.
     *
     * Every branch is a visibility change on a view that always exists. That is the
     * point of the single layout: no launcher is ever asked to re-inflate the widget,
     * so none of them can get it wrong and leave the content frozen.
     *
     * [switch] is false on the automatic kind, and on a manual one whose corner switch has
     * been turned off. The bottom band then only carries the date when the shape has one;
     * the smallest stacked shape gives it back rather than leaving an empty strip.
     */
    private fun arrange(views: RemoteViews, shape: WidgetShape, switch: Boolean) {
        val oneLine = shape == WidgetShape.ROW
        views.setViewVisibility(R.id.widget_row, shown(oneLine))
        views.setViewVisibility(R.id.widget_column, shown(!oneLine))

        // Too narrow for the name beside the clock: keep the countdown and drop only
        // the outer two rows.
        views.setViewVisibility(
            R.id.col_footer,
            shown(shape == WidgetShape.STACK || (shape == WidgetShape.MINI && switch)),
        )
        views.setViewVisibility(R.id.col_name, shown(shape == WidgetShape.STACK))
        views.setViewVisibility(
            R.id.col_days,
            shown(shape == WidgetShape.STACK || shape == WidgetShape.MINI),
        )
        views.setViewVisibility(R.id.col_date, shown(shape == WidgetShape.STACK))
        views.setViewVisibility(R.id.row_switch, shown(switch))
        views.setViewVisibility(R.id.col_switch, shown(switch))
    }

    private fun shown(on: Boolean) = if (on) View.VISIBLE else View.GONE

    // ------------------------------------------------------------------ clock

    /**
     * Arms the redraw for the next instant the widget's own text changes.
     *
     * The alarm is per widget, because two instances can show countdowns whose moments are
     * different, and one shared alarm for the earliest of them would leave the other
     * ticking past its own moment. `setAndAllowWhileIdle` is inexact and, unlike the exact
     * variants, needs no alarm permission — which is what lets the app keep its promise of
     * declaring none. Alarms do not survive a reboot, but the framework updates every
     * provider when the system boots, and [WidgetUpdateReceiver] redraws on a time change;
     * either path re-arms this one through the same draw.
     */
    private fun scheduleNextTick(context: Context, appWidgetId: Int, event: CountdownEvent?) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        if (event == null) {
            alarms.cancel(tickIntent(context, appWidgetId))
            scheduledBoundaries.remove(appWidgetId)
            return
        }

        val boundary = widgetBoundaryFor(
            date = event.date,
            now = ZonedDateTime.now(),
            time = event.time,
        ).toEpochMilli()
        // Already armed for this instant. A resize gesture calls this many times a second,
        // and re-arming on each step buys nothing.
        if (scheduledBoundaries[appWidgetId] == boundary) return

        alarms.setAndAllowWhileIdle(AlarmManager.RTC, boundary, tickIntent(context, appWidgetId))
        scheduledBoundaries[appWidgetId] = boundary
    }

    private fun cancelTick(context: Context, appWidgetId: Int) {
        context.getSystemService(AlarmManager::class.java)
            ?.cancel(tickIntent(context, appWidgetId))
        scheduledBoundaries.remove(appWidgetId)
    }

    private fun tickIntent(context: Context, appWidgetId: Int) = PendingIntent.getBroadcast(
        context,
        appWidgetId,
        Intent(context, WidgetTickReceiver::class.java).setAction(KEY_ACTION_TICK),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /**
     * The tap target for the manual widget's switch: the page that lists every countdown.
     *
     * An activity rather than a broadcast, because the point is to choose freely instead of
     * stepping through the list. It is a normal screen of this app — a pop-up anchored to
     * the widget is not something a launcher offers a `RemoteViews` to draw.
     */
    private fun switchToPicker(context: Context, appWidgetId: Int) = PendingIntent.getActivity(
        context,
        appWidgetId,
        Intent(context, CountdownWidgetPickerActivity::class.java)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** True when a broadcast is a scheduled redraw rather than a framework update. */
    fun isTick(intent: Intent?) = intent?.action == KEY_ACTION_TICK
}
