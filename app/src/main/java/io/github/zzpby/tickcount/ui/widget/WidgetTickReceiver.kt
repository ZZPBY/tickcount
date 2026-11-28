package io.github.zzpby.tickcount.ui.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * The receiver the per-widget boundary alarms point at.
 *
 * It is deliberately not an [android.appwidget.AppWidgetProvider]: the alarm exists to make
 * the *app* redraw everything (both single kinds and the list), regardless of which provider
 * happened to arm it. Targeting a provider would have tied the chain to that provider still
 * being the one on screen, and would have made an automatic widget's alarm arrive at the
 * manual receiver.
 */
class WidgetTickReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (CountdownWidgets.isTick(intent)) {
            CountdownWidgets.refreshAfterTick(context)
        }
    }
}
