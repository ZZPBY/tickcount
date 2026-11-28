package io.github.zzpby.tickcount.ui.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle

/**
 * The **automatic** single-countdown widget's entry point.
 *
 * It has no configuration to be given and no countdown to store: every draw asks the domain
 * which countdown is nearest, so the widget moves on by itself once a day has passed. That
 * is also why it appears in the widget picker as its own entry instead of being a mode of
 * the manual one — there is nothing to pick, and a switch on it would have nothing to do.
 *
 * The two kinds share the layout, the palette and the boundary alarm, which is why the
 * drawing lives in [CountdownWidgets] and this stays a thin translation of the framework
 * callbacks.
 */
class AutoCountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach {
            CountdownWidgets.update(context, it, SingleWidgetKind.AUTO)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        CountdownWidgets.update(context, appWidgetId, SingleWidgetKind.AUTO, newOptions)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        // No binding to clear, but the widget's boundary alarm has to go with it.
        appWidgetIds.forEach { CountdownWidgets.forget(context, it) }
    }
}
