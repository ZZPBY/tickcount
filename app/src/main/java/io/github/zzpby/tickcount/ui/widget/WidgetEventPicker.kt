package io.github.zzpby.tickcount.ui.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import java.time.format.DateTimeFormatter

/**
 * The list of countdowns a manual single widget can show.
 *
 * Two screens use it: the configuration the launcher shows while that widget is being
 * placed, and the page its corner switch opens afterwards. They differ only in the title
 * and in whether one row is marked as the current one, so they share this instead of
 * keeping two copies of the list.
 *
 * The rows are in the same order an automatic widget walks: what is still ahead, nearest
 * first, then what has gone by, most recent first.
 */
@Composable
internal fun WidgetEventPicker(
    title: String,
    events: List<CountdownEvent>,
    selectedId: String?,
    onPick: (String) -> Unit,
    onCancel: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(Modifier.height(16.dp))

        if (events.isEmpty()) {
            Text(
                text = stringResource(R.string.widget_config_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val formatter = rememberDateFormatter(R.string.date_format_full)
                val timeFormatter = rememberDateFormatter(R.string.time_format)
                events.forEach { event ->
                    WidgetEventRow(
                        title = event.title,
                        subtitle = dateLine(event, formatter, timeFormatter),
                        current = event.id == selectedId,
                        onClick = { onPick(event.id) },
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onCancel) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    }
}

/**
 * The date a countdown is on, with its time after it when it names one.
 *
 * The list is what someone picks from, so a countdown set to 09:30 has to look different
 * from an all-day one here — otherwise the only way to tell them apart is to pick one and
 * read the widget.
 */
@Composable
private fun dateLine(
    event: CountdownEvent,
    formatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter,
): String {
    val date = event.date.format(formatter)
    val time = event.time ?: return date
    return stringResource(R.string.text_with_time, date, time.format(timeFormatter))
}

/** One countdown in the list, marked when it is the one the widget is already showing. */
@Composable
private fun WidgetEventRow(
    title: String,
    subtitle: String,
    current: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (current) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                if (current) {
                    Text(
                        text = stringResource(R.string.widget_picker_current),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
