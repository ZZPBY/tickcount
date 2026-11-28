package io.github.zzpby.tickcount.ui.widget

import android.appwidget.AppWidgetManager
import android.content.Intent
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
import io.github.zzpby.tickcount.domain.widgetSwitchOrder
import io.github.zzpby.tickcount.ui.theme.TickCountTheme
import java.time.LocalDate

/**
 * The screen the launcher shows while a **manual** widget is being placed: pick which
 * countdown that instance should display.
 *
 * The result is set to [RESULT_CANCELED] before anything else, so backing out leaves no
 * widget behind — which is the behaviour the widget framework expects.
 *
 * The automatic widget has no such screen: there is nothing to choose. Its entry in the
 * picker simply places it, and [CountdownWidgets] resolves what it shows on every draw.
 */
class CountdownWidgetConfigActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val appWidgetId = intent?.extras
            ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID

        setResult(
            RESULT_CANCELED,
            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
        )
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }

        // The same order the switch page and the automatic widget walk: what is still
        // ahead, nearest first, then what has gone by, most recent first. Resolving the
        // yearly ones here too, so a birthday sorts by the day it next comes round rather
        // than by the day it was entered on.
        val events = widgetSwitchOrder(EventStore(this).load(), LocalDate.now())

        setContent {
            TickCountTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    WidgetEventPicker(
                        title = stringResource(R.string.widget_config_title),
                        events = events,
                        selectedId = null,
                        onPick = { eventId ->
                            CountdownWidgets.saveEventId(this, appWidgetId, eventId)
                            CountdownWidgets.update(
                                this,
                                appWidgetId,
                                SingleWidgetKind.MANUAL,
                            )
                            setResult(
                                RESULT_OK,
                                Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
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
