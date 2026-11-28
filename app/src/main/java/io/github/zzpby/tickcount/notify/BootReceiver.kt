package io.github.zzpby.tickcount.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.github.zzpby.tickcount.data.EventStore
import io.github.zzpby.tickcount.data.SettingsStore
import io.github.zzpby.tickcount.ui.widget.refreshAllWidgets

/**
 * Puts the reminder and the widgets back after a restart.
 *
 * Alarms do not survive a reboot, and a countdown app whose reminders quietly stop working
 * after the phone is switched off once is worse than one that never offered them.
 *
 * The widgets are redrawn for the same reason, and even when the reminder is off. A
 * `Chronometer` counts from the device's own uptime, which a reboot resets, so the last
 * picture a launcher is holding no longer means what it did; drawing once here re-bases it
 * and re-arms the boundary alarm the reboot took away.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        refreshAllWidgets(context)

        val settings = SettingsStore(context).load()
        if (!settings.remind) return
        Reminders.schedule(
            context,
            EventStore(context).load(),
            settings.remindMinutes,
            settings.remindLeadMinutes,
        )
    }
}
