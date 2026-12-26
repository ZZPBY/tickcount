package io.github.zzpby.tickcount.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.domain.CalendarCell
import io.github.zzpby.tickcount.domain.firstDayOfWeek
import io.github.zzpby.tickcount.domain.monthCells
import io.github.zzpby.tickcount.domain.weekDaysInOrder
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.components.ChevronDownIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton
import io.github.zzpby.tickcount.ui.components.currentLocale
import io.github.zzpby.tickcount.ui.theme.eventAccent
import io.github.zzpby.tickcount.ui.theme.PanelShape
import io.github.zzpby.tickcount.ui.theme.PillShape
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** How many countdown dots fit under a day number before they stop being legible. */
private const val MAX_DOTS = 3

/**
 * The month grid.
 *
 * Everything here is plain Compose layout: 42 cells compose eagerly and cheaply,
 * which avoids pulling in a calendar dependency for what is ultimately a
 * `ChronoUnit` loop and a `Row`.
 */
@Composable
fun MonthCalendar(
    month: YearMonth,
    selectedDate: LocalDate?,
    today: LocalDate,
    events: Map<LocalDate, List<CountdownEvent>>,
    onSelect: (LocalDate) -> Unit,
    onStepMonth: (Long) -> Unit,
    onMonthClick: () -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = currentLocale()
    val calendarLocale = remember(locale) { if (locale.language.isEmpty()) Locale.getDefault() else locale }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = PanelShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 0.dp,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            MonthHeader(
                month = month,
                locale = calendarLocale,
                onStepMonth = onStepMonth,
                onMonthClick = onMonthClick,
                onToday = onToday,
            )
            Spacer(Modifier.height(4.dp))
            WeekDayHeader(locale = calendarLocale)
            Spacer(Modifier.height(2.dp))
            MonthGrid(
                month = month,
                locale = calendarLocale,
                selectedDate = selectedDate,
                today = today,
                events = events,
                onSelect = onSelect,
            )
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    locale: Locale,
    onStepMonth: (Long) -> Unit,
    onMonthClick: () -> Unit,
    onToday: () -> Unit,
) {
    val pattern = stringResource(R.string.month_label_format)
    val formatter = remember(pattern, locale) { DateTimeFormatter.ofPattern(pattern, locale) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Tapping the title opens the year/month chooser, which is far quicker
        // than stepping through months when the target is years away.
        Row(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(PillShape)
                .clickable(onClick = onMonthClick),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = month.format(formatter),
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 22.sp),
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp, bottom = 7.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = month.year.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 9.dp),
            )
            Spacer(Modifier.width(2.dp))
            ChevronDownIcon(
                size = 16.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 7.dp),
            )
        }

        Box(
            modifier = Modifier
                .clip(PillShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .clickable(onClick = onToday)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = stringResource(R.string.action_today),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }

        Spacer(Modifier.width(2.dp))
        RoundIconButton(
            onClick = { onStepMonth(-1) },
            contentDescription = stringResource(R.string.action_previous_month),
            visualSize = 32.dp,
        ) {
            ChevronIcon(
                pointsLeft = true,
                size = 17.dp,
                color = MaterialTheme.colorScheme.onSurface,
                strokeWidth = 1.8.dp,
            )
        }
        RoundIconButton(
            onClick = { onStepMonth(1) },
            contentDescription = stringResource(R.string.action_next_month),
            visualSize = 32.dp,
        ) {
            ChevronIcon(
                pointsLeft = false,
                size = 17.dp,
                color = MaterialTheme.colorScheme.onSurface,
                strokeWidth = 1.8.dp,
            )
        }
    }
}

@Composable
private fun WeekDayHeader(locale: Locale) {
    val days = remember(locale) {
        weekDaysInOrder(locale).map { it.getDisplayName(TextStyle.SHORT, locale) }
    }

    Row(modifier = Modifier.fillMaxWidth()) {
        days.forEach { label ->
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    locale: Locale,
    selectedDate: LocalDate?,
    today: LocalDate,
    events: Map<LocalDate, List<CountdownEvent>>,
    onSelect: (LocalDate) -> Unit,
) {
    val cells = remember(month, locale) { monthCells(month, firstDayOfWeek(locale)) }

    Column(modifier = Modifier.fillMaxWidth()) {
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                week.forEach { cell ->
                    DayCell(
                        cell = cell,
                        isSelected = cell.date == selectedDate,
                        isToday = cell.date == today,
                        accents = events[cell.date].orEmpty().map { eventAccent(it.colorHue) },
                        onClick = { onSelect(cell.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: CalendarCell,
    isSelected: Boolean,
    isToday: Boolean,
    accents: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val numberColor = when {
        isSelected -> colorScheme.onPrimary
        isToday -> colorScheme.primary
        cell.inMonth -> colorScheme.onSurface
        else -> colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
    }

    val description = remember(cell.date) {
        cell.date.format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    Box(
        modifier = modifier
            .aspectRatio(1.02f)
            .padding(3.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .then(
                        when {
                            isSelected -> Modifier.background(colorScheme.primary)
                            isToday -> Modifier.border(1.5.dp, colorScheme.primary, CircleShape)
                            else -> Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = cell.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected || isToday) FontWeight.SemiBold else FontWeight.Normal,
                    color = numberColor,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clearAndSetSemantics { },
                )
            }

            Spacer(Modifier.height(3.dp))
            // Up to three dots, so a day holding several countdowns looks different
            // from a day holding one. The row keeps its height when empty so every
            // number sits on the same line across the month.
            Row(
                modifier = Modifier
                    .height(5.dp)
                    .clearAndSetSemantics { },
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                accents.take(MAX_DOTS).forEach { accent ->
                    Box(
                        Modifier
                            .size(4.dp)
                            .background(accent, CircleShape)
                    )
                }
            }
        }
    }
}
