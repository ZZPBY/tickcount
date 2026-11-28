package io.github.zzpby.tickcount.ui.widget

import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.EventStore
import io.github.zzpby.tickcount.domain.widgetDisplayEvent
import io.github.zzpby.tickcount.domain.widgetSwitchOrder
import io.github.zzpby.tickcount.ui.theme.TickCountTheme
import java.time.LocalDate

/**
 * What a manual widget's corner switch opens: every countdown, and the one it shows marked.
 *
 * An ordinary activity rather than a pop-up. A launcher draws a `RemoteViews` picture and
 * hands taps back through a `PendingIntent`; it has no slot for a menu anchored to a widget,
 * so "choose freely" is expressed as a page of this app.
 *
 * Picking writes the binding and redraws the widget before closing, so the home screen is
 * already showing the new countdown when the launcher comes back. Back leaves everything as
 * it was: this page is a chooser, not a configuration the widget needs to be valid.
 */
class CountdownWidgetPickerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID,
        ) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        val today = LocalDate.now()
        val stored = EventStore(this).load()
        val events = widgetSwitchOrder(stored, today)
        // The same resolution the widget itself uses, so a deleted countdown or an older
        // binding marks whatever is actually on screen rather than nothing.
        val currentId = widgetDisplayEvent(
            events = stored,
            binding = CountdownWidgets.savedEventId(this, appWidgetId),
            today = today,
        )?.id

        setContent {
            TickCountTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    WidgetEventPicker(
                        title = stringResource(R.string.widget_picker_title),
                        events = events,
                        selectedId = currentId,
                        onPick = { eventId ->
                            CountdownWidgets.saveEventId(this, appWidgetId, eventId)
                            CountdownWidgets.update(
                                this,
                                appWidgetId,
                                SingleWidgetKind.MANUAL,
                            )
                            finish()
                        },
                        onCancel = { finish() },
                    )
                }
            }
        }
    }
}
