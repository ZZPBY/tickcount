package io.github.zzpby.tickcount.ui.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

/**
 * The **manual** single-countdown widget's entry point.
 *
 * The countdown is chosen when the widget is placed, and the corner switch opens the picker
 * to choose another. Its sibling [AutoCountdownWidgetProvider] follows the list on its own,
 * which is why the two are separate entries in the widget picker rather than one widget with
 * a mode.
 *
 * There is no `onReceive` override: the scheduled redraws go straight to [WidgetTickReceiver],
 * so the alarms do not depend on which kind of widget happens to be on the home screen.
 */
class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach {
            CountdownWidgets.update(context, it, SingleWidgetKind.MANUAL)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        // A resize can cross one of the shape thresholds, so the arrangement is
        // picked again rather than merely redrawn. The bundle is passed straight
        // through: it is the authoritative size, and reading it back from
        // AppWidgetManager can still return the previous one.
        CountdownWidgets.update(context, appWidgetId, SingleWidgetKind.MANUAL, newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        // Otherwise the mapping from widget id to chosen countdown outlives the widget,
        // and so does the alarm it had armed for itself.
        appWidgetIds.forEach { CountdownWidgets.forget(context, it) }
    }
}
