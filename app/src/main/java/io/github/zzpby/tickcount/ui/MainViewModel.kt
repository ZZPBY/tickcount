package io.github.zzpby.tickcount.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.zzpby.tickcount.data.AppLanguage
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.data.Backup
import io.github.zzpby.tickcount.data.BackupCodec
import io.github.zzpby.tickcount.data.BackupCrypto
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.data.EventStore
import io.github.zzpby.tickcount.data.ImportMode
import io.github.zzpby.tickcount.data.ReadOutcome
import io.github.zzpby.tickcount.data.SettingsStore
import io.github.zzpby.tickcount.data.ThemePreset
import io.github.zzpby.tickcount.data.WidgetPanel
import io.github.zzpby.tickcount.data.WidgetTextSize
import io.github.zzpby.tickcount.data.previewOf
import io.github.zzpby.tickcount.domain.SortOrder
import io.github.zzpby.tickcount.domain.icsFor
import io.github.zzpby.tickcount.domain.resolvedOn
import io.github.zzpby.tickcount.notify.Reminders
import io.github.zzpby.tickcount.ui.widget.refreshAllWidgets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.crypto.AEADBadTagException

/**
 * Owns the whole app state: the saved countdowns, the month the calendar is
 * showing, and the clock.
 *
 * The clock lives here rather than in a composition so that rotating the device
 * never restarts or stutters it, and so there is exactly one timer in the process.
 *
 * Countdowns are held as a list rather than a date-keyed map because a day may hold
 * more than one, which is also why every lookup is by id.
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val store = EventStore(application)

    /**
     * Read before anything else, because the theme is applied above this view model
     * and has to be right on the first frame rather than one frame later.
     */
    private val settingsStore = SettingsStore(application)

    private val _events = MutableStateFlow(store.load())
    val events: StateFlow<List<CountdownEvent>> = _events.asStateFlow()

    private val _settings = MutableStateFlow(settingsStore.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    /** True until the first-run card has been read once. */
    private val _showGuide = MutableStateFlow(!settingsStore.hasSeenGuide())
    val showGuide: StateFlow<Boolean> = _showGuide.asStateFlow()

    /**
     * The clock every screen reads.
     *
     * Ticking while somebody is watching and stopping when nobody is, rather than for the
     * life of the process: an app left in the background has no one looking at a countdown,
     * and a coroutine waking every second to say so is work for nothing. The five seconds of
     * grace are for the gaps a configuration change makes.
     */
    val now: StateFlow<ZonedDateTime> = flow {
        while (true) {
            emit(ZonedDateTime.now())
            // Land on the next whole second. The displayed value is always recomputed from
            // the wall clock, so a late tick can never make the clock drift — it just
            // redraws the correct time.
            delay(1_000L - System.currentTimeMillis() % 1_000L)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = ZonedDateTime.now(),
    )

    private val _visibleMonth = MutableStateFlow(YearMonth.now())
    val visibleMonth: StateFlow<YearMonth> = _visibleMonth.asStateFlow()

    init {
        // Placed widgets are redrawn on every launch. It keeps them in step after the
        // app has been away, and it doubles as the way out of a launcher that stopped
        // telling the widget its size: opening the app pushes the current arrangement
        // back out, without the user having to delete the widget and add it again.
        //
        // Off the main thread because it reads the store and talks to the widget
        // service once per placed widget, neither of which belongs in a constructor.
        viewModelScope.launch(Dispatchers.IO) {
            refreshAllWidgets(application)
        }
    }

    // ------------------------------------------------------------- countdowns

    fun event(id: String?): CountdownEvent? =
        id?.let { wanted -> _events.value.firstOrNull { it.id == wanted } }

    /** Adds [event], or replaces the stored one carrying the same id. */
    fun saveEvent(event: CountdownEvent) {
        val index = _events.value.indexOfFirst { it.id == event.id }
        val updated = if (index >= 0) {
            _events.value.toMutableList().also { it[index] = event }
        } else {
            _events.value + event
        }
        persist(updated)
    }

    fun removeEvent(id: String) {
        if (_events.value.none { it.id == id }) return
        persist(_events.value.filterNot { it.id == id })
    }

    /**
     * Adds several countdowns at once, which is what the editor's batch add produces.
     *
     * One write and one round of widget refreshes for the whole batch rather than one per
     * countdown: the document is rewritten whole on every save, so saving them one at a time
     * would rewrite it — and redraw every placed widget — a hundred times over for a single
     * answer from the user.
     */
    fun saveEvents(events: List<CountdownEvent>) {
        if (events.isEmpty()) return
        val byId = _events.value.associateBy { it.id }.toMutableMap()
        events.forEach { byId[it.id] = it }
        persist(byId.values.toList())
    }

    /**
     * Pins or unpins a countdown, which is what keeps it at the top of any list it
     * appears in.
     */
    fun togglePin(id: String) {
        val event = _events.value.firstOrNull { it.id == id } ?: return
        saveEvent(event.copy(pinned = !event.pinned))
    }

    /**
     * A blank countdown on [date], ready for the editor.
     *
     * The id is minted here rather than on save so that the editor, the delete
     * confirmation and the widget all refer to the same thing from the start. The
     * colour is left unset: the default is the theme's own, and nothing is assigned
     * on the user's behalf. The added-at stamp is taken now, because that is the
     * moment it is being added.
     */
    fun draftEvent(date: LocalDate): CountdownEvent = CountdownEvent(
        id = CountdownEvent.newId(),
        date = date,
        title = "",
        createdAt = System.currentTimeMillis(),
    )

    private fun persist(events: List<CountdownEvent>) {
        _events.value = events
        store.save(events)
        // Any placed widget is showing one of these countdowns and has no way of
        // knowing one was renamed, re-timed, moved, or removed.
        refreshAllWidgets(getApplication())
        // The reminder is for the next countdown, so it is only right while the list is.
        if (_settings.value.remind) {
            Reminders.schedule(
                getApplication(),
                events,
                _settings.value.remindMinutes,
                _settings.value.remindLeadMinutes,
            )
        }
    }

    // -------------------------------------------------------------- backup

    /**
     * The whole app as one file, encrypted only when [password] is given.
     *
     * Encryption is the caller's choice rather than the default: a forgotten password
     * cannot be recovered from anywhere, because there is no server and no account to
     * recover it from.
     */
    fun exportBackup(password: String?): String {
        val document = BackupCodec.encode(Backup(_events.value, _settings.value))
        return if (password.isNullOrEmpty()) {
            document
        } else {
            BackupCrypto.encrypt(document, password.toCharArray())
        }
    }

    /**
     * The same countdowns as an iCalendar file, for a calendar the app does not own.
     *
     * A separate export rather than the backup one: the backup restores this app, this one
     * hands the dates to another program, and they cannot be the same file.
     */
    fun exportIcs(): String {
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)
        // Resolved first: a yearly countdown goes out as the day it next comes round, with
        // the yearly rule attached, rather than as the day it was first entered on.
        return icsFor(_events.value.resolvedOn(now.toLocalDate()), zone, now)
    }

    /**
     * Opens a backup file without putting anything back.
     *
     * Kept apart from applying it so that the file, and any password on it, are settled
     * before the screen asks whether to replace or merge. Asking first and reporting a
     * wrong password afterwards throws away an answer the user has already given.
     */
    fun readBackup(text: String, password: String?): ReadOutcome {
        val document = try {
            if (BackupCrypto.isEncrypted(text)) {
                val given = password ?: return ReadOutcome.WrongPassword
                BackupCrypto.decrypt(text, given.toCharArray())
            } else {
                text
            }
        } catch (e: AEADBadTagException) {
            // GCM authenticates as it decrypts, so a wrong password fails the tag rather
            // than yielding plausible nonsense.
            return ReadOutcome.WrongPassword
        } catch (e: Exception) {
            return ReadOutcome.Unreadable
        }

        val restored = try {
            BackupCodec.decode(document)
        } catch (e: Exception) {
            return ReadOutcome.NotABackup
        }

        return ReadOutcome.Read(restored, previewOf(restored, _events.value))
    }

    /** Puts a backup that [readBackup] accepted back, replacing or merging by [mode]. */
    fun applyBackup(backup: Backup, mode: ImportMode): Int {
        val events = when (mode) {
            ImportMode.REPLACE -> backup.events
            // Same id means the same countdown, so the file wins; anything else is
            // added alongside what is already here.
            ImportMode.MERGE -> {
                val byId = _events.value.associateBy { it.id }.toMutableMap()
                backup.events.forEach { byId[it.id] = it }
                byId.values.toList()
            }
        }

        persist(events)
        // The file carries no reminder settings: the notification permission and the alarms
        // belong to this device, not to a list of dates. Decoding one therefore fills in the
        // defaults, and taking them would silently turn a reminder that is on here off. What
        // the file *does* say about the app — theme, sort, language, widgets — is applied.
        val current = _settings.value
        _settings.value = backup.settings.copy(
            remind = current.remind,
            remindMinutes = current.remindMinutes,
            remindLeadMinutes = current.remindLeadMinutes,
        )
        settingsStore.save(_settings.value)
        // The restored settings decide the widgets' panel and text size too, and the
        // refresh inside persist() ran before they were saved.
        refreshAllWidgets(getApplication())

        return events.size
    }

    // ------------------------------------------------------------------ theme

    fun chooseTheme(preset: ThemePreset) {
        updateSettings(_settings.value.copy(preset = preset))
    }

    /**
     * Stores a mixed hue and makes it the active theme. The strip is always on
     * screen now, so dragging it has to be enough to choose the custom paper.
     */
    fun chooseCustomHue(hue: Float) {
        updateSettings(_settings.value.copy(preset = ThemePreset.CUSTOM, customHue = hue))
    }

    /**
     * The order the home list is drawn in. Kept beside the theme because it is the
     * same kind of thing: a preference that outlives the process.
     */
    fun chooseSortOrder(order: SortOrder) {
        updateSettings(_settings.value.copy(sortOrder = order))
    }

    /**
     * The language the interface is in. The activity watches this and rebuilds itself,
     * because the strings come from resources and those are fixed once it has started.
     */
    fun chooseLanguage(language: AppLanguage) {
        updateSettings(_settings.value.copy(language = language))
    }

    /**
     * The panel the home-screen widgets wear.
     *
     * Redrawn at once rather than left for the half-hourly widget update: the widgets are
     * what this setting is about, and the user may well be looking at one through the
     * widget page.
     */
    fun chooseWidgetPanel(panel: WidgetPanel) {
        updateSettings(_settings.value.copy(widgetPanel = panel))
        refreshAllWidgets(getApplication())
    }

    /** The list widget's text size; applied the same way, and redrawn at once. */
    fun chooseWidgetTextSize(size: WidgetTextSize) {
        updateSettings(_settings.value.copy(widgetTextSize = size))
        refreshAllWidgets(getApplication())
    }

    /**
     * Whether a manual single widget shows its corner switch.
     *
     * Only the manual kind has one, so this changes nothing on the automatic widget or on
     * the list. Redrawn at once like the panel, because the setting is about the widgets.
     */
    fun chooseWidgetManualSwitch(on: Boolean) {
        updateSettings(_settings.value.copy(widgetManualSwitch = on))
        refreshAllWidgets(getApplication())
    }

    /** The first-run card has been read; it is not shown again on this install. */
    fun dismissGuide() {
        settingsStore.markGuideSeen()
        _showGuide.value = false
    }

    /**
     * Turns the reminder on or off.
     *
     * The permission itself is asked for by the screen, which owns the activity result: by
     * the time this is called, the answer is already known.
     */
    fun chooseRemind(on: Boolean) {
        updateSettings(_settings.value.copy(remind = on))
        reschedule()
    }

    /** The time of day the reminder arrives, as minutes after midnight. */
    fun chooseRemindMinutes(minutes: Int) {
        updateSettings(_settings.value.copy(remindMinutes = minutes))
        reschedule()
    }

    /**
     * How many minutes before the countdown the reminder arrives; 0 is at that moment.
     *
     * Minutes rather than days: the offset is open-ended, so "half an hour before" and "two
     * days before" are the same setting with a different number.
     */
    fun chooseRemindLead(minutes: Int) {
        updateSettings(
            _settings.value.copy(
                remindLeadMinutes = minutes.coerceIn(0, Reminders.MAX_LEAD_MINUTES),
            )
        )
        reschedule()
    }

    /** A notification to prove that the permission and the channel work. */
    fun sendTestNotification() {
        Reminders.deliverTest(getApplication())
    }

    /**
     * This countdown's own reminder offset, or null to follow the app-wide one.
     *
     * A copy of the event rather than a field somewhere else: the offset belongs to the
     * countdown, is exported with it, and disappears when it does.
     */
    fun chooseEventLead(id: String, leadMinutes: Int?) {
        val event = _events.value.firstOrNull { it.id == id } ?: return
        saveEvent(
            event.copy(
                remindLeadMinutes = leadMinutes?.coerceIn(0, Reminders.MAX_LEAD_MINUTES),
            )
        )
    }

    private fun reschedule() {
        val settings = _settings.value
        if (settings.remind) {
            Reminders.schedule(
                getApplication(),
                _events.value,
                settings.remindMinutes,
                settings.remindLeadMinutes,
            )
        } else {
            Reminders.cancel(getApplication())
        }
    }

    private fun updateSettings(next: AppSettings) {
        _settings.value = next
        settingsStore.save(next)
    }

    // ------------------------------------------------------------------ month

    fun showMonth(month: YearMonth) {
        _visibleMonth.value = month
    }

    fun stepMonth(delta: Long) {
        _visibleMonth.value = _visibleMonth.value.plusMonths(delta)
    }

    fun goToToday() {
        _visibleMonth.value = YearMonth.now()
    }
}
