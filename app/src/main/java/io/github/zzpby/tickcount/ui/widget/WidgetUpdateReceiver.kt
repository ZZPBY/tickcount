package io.github.zzpby.tickcount.ui.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Redraws every placed widget when the app or the clock underneath it has just changed.
 *
 * An update swaps the app underneath a widget that the launcher is still holding. Some
 * launchers answer that by applying the next `RemoteViews` to the view hierarchy they
 * already have instead of inflating a new one, and `RemoteViews` drops any action whose
 * view is not in that hierarchy silently — so a layout whose ids moved leaves the widget
 * showing yesterday's picture for good. Drawing once right after the replace gives the
 * launcher a fresh set of actions before anyone looks at it.
 *
 * A clock or time-zone change matters for the same reason a midnight does: the day count,
 * the date line and the instant the countdown is anchored to all move at once, while the
 * `Chronometer` keeps ticking from the old base. Drawing here puts them back together, and
 * the draw re-arms the boundary alarm for the new local midnight.
 *
 * The midnight alarm is re-armed by the same draw, which matters because a package replace
 * is not a restart: nothing else in the app runs at that moment. All three actions are sent
 * to this app directly or belong to the broadcasts Android 8 still delivers to manifest
 * receivers, so the receiver stays unexported.
 */
class WidgetUpdateReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            -> refreshAllWidgets(context)
        }
    }
}
