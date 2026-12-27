package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.domain.Lunar
import io.github.zzpby.tickcount.domain.SortOrder
import io.github.zzpby.tickcount.domain.countdownList
import io.github.zzpby.tickcount.domain.daysFromToday
import io.github.zzpby.tickcount.ui.calendar.MonthCalendar
import io.github.zzpby.tickcount.ui.components.PlusIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.components.SearchIcon
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.PillShape
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime

/**
 * The month, and underneath it whatever the chosen day holds.
 *
 * The grid and the answer to it are on screen together. The page is now one scroll:
 * months with many events can push the day's list below the fold, which is the right
 * trade for a calendar that is opened to find a particular day rather than to browse.
 */
@Composable
fun CalendarScreen(
    month: YearMonth,
    today: LocalDate,
    now: ZonedDateTime,
    selectedDate: LocalDate?,
    eventsByDate: Map<LocalDate, List<CountdownEvent>>,
    sortOrder: SortOrder,
    onSelectDate: (LocalDate) -> Unit,
    onStepMonth: (Long) -> Unit,
    onMonthClick: () -> Unit,
    onToday: () -> Unit,
    onAddDate: (LocalDate) -> Unit,
    onSearch: () -> Unit,
    onOpenEvent: (String) -> Unit,
    onLongPressEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeFormatter = rememberDateFormatter(R.string.time_format)
    val allDay = stringResource(R.string.field_all_day)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "calendar-header") {
            ScreenHeader(
                overline = dateOverline(today),
                title = stringResource(R.string.tab_calendar),
                summary = stringResource(R.string.calendar_pick_a_day),
                actions = {
                    RoundIconButton(
                        onClick = onSearch,
                        contentDescription = stringResource(R.string.search_hint),
                    ) {
                        SearchIcon(
                            size = 19.dp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            )
        }

        item(key = "calendar-grid") {
            MonthCalendar(
                month = month,
                selectedDate = selectedDate,
                today = today,
                events = eventsByDate,
                onSelect = onSelectDate,
                onStepMonth = onStepMonth,
                onMonthClick = onMonthClick,
                onToday = onToday,
                modifier = Modifier.padding(horizontal = 14.dp),
            )
        }

        if (selectedDate == null) {
            item(key = "calendar-hint") {
                CalendarNotice(stringResource(R.string.calendar_pick_a_day))
            }
        } else {
            item(key = "calendar-day-head") {
                DayHead(
                    selectedDate = selectedDate,
                    today = today,
                    onAdd = { onAddDate(selectedDate) },
                )
            }

            val entries = countdownList(
                eventsByDate[selectedDate].orEmpty(),
                today,
                sortOrder,
                now,
            )
            if (entries.isEmpty()) {
                item(key = "calendar-day-empty") {
                    CalendarNotice(stringResource(R.string.calendar_day_empty))
                }
            } else {
                items(entries, key = { it.event.id }) { entry ->
                    EventCard(
                        entry = entry,
                        today = today,
                        detailText = withLunar(
                            entry.event,
                            entry.event.time?.format(timeFormatter) ?: allDay,
                        ),
                        onClick = { onOpenEvent(entry.event.id) },
                        onLongClick = { onLongPressEvent(entry.event.id) },
                        modifier = Modifier.padding(horizontal = Gutter),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayHead(
    selectedDate: LocalDate,
    today: LocalDate,
    onAdd: () -> Unit,
) {
    val dateFormatter = rememberDateFormatter(R.string.date_format_day)
    val lunar = Lunar.fromSolar(selectedDate)
    val lunarText = if (lunar != null) {
        lunarLabel(lunar.month, lunar.day, lunar.leap)
    } else {
        null
    }
    val days = daysFromToday(selectedDate, today)
    val remainingText = when {
        days > 0 -> pluralStringResource(R.plurals.widget_days_left, days.toInt(), days.toInt())
        days < 0 -> pluralStringResource(R.plurals.widget_days_ago, (-days).toInt(), (-days).toInt())
        else -> stringResource(R.string.widget_today)
    }
    val sub = listOfNotNull(lunarText, remainingText).joinToString(" · ")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(top = 18.dp, bottom = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = selectedDate.format(dateFormatter),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(10.dp))
        Button(
            onClick = onAdd,
            shape = PillShape,
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            PlusIcon(
                size = 14.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.action_add),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@Composable
private fun CalendarNotice(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 44.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
