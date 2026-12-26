package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.domain.CountdownListEntry
import io.github.zzpby.tickcount.domain.SortOrder
import io.github.zzpby.tickcount.domain.daysFromToday
import io.github.zzpby.tickcount.ui.components.ArrowUpRightIcon
import io.github.zzpby.tickcount.ui.components.CalendarIcon
import io.github.zzpby.tickcount.ui.components.CountdownEmptyIllustration
import io.github.zzpby.tickcount.ui.components.LockIcon
import io.github.zzpby.tickcount.ui.components.PinIcon
import io.github.zzpby.tickcount.ui.components.PlusIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.components.SearchIcon
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.HeroNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.HeroShape
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.hairline
import io.github.zzpby.tickcount.ui.theme.heroColors
import io.github.zzpby.tickcount.ui.theme.tintWash
import java.time.LocalDate
import kotlin.math.abs

/**
 * Every countdown in one list, with a focus card over it.
 *
 * The focus card is the first entry of the current order, enlarged: the list below
 * it starts at the second entry so the same countdown is never shown twice. When a
 * filter is active the card steps aside and the list shows every match, because the
 * question the reader has asked is no longer "what is next" but "what matches".
 */
@Composable
fun HomeScreen(
    entries: List<CountdownListEntry>,
    today: LocalDate,
    onAdd: () -> Unit,
    onSearch: () -> Unit,
    onOpenCalendar: () -> Unit,
    sortOrder: SortOrder,
    onSortChange: (SortOrder) -> Unit,
    onOpen: (String) -> Unit,
    onLongPress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (entries.isEmpty()) {
        HomeEmpty(today, onAdd, onOpenCalendar, modifier)
        return
    }

    val dateFormatter = rememberDateFormatter(R.string.date_format_short)
    val timeFormatter = rememberDateFormatter(R.string.time_format)

    var withinWeek by rememberSaveable { mutableStateOf(false) }
    var tagFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var reminderDismissed by rememberSaveable(today.toEpochDay()) { mutableStateOf(false) }

    val allTags = remember(entries) {
        entries.flatMap { it.event.tags }.distinct().sorted()
    }
    val filtersActive = withinWeek || tagFilter != null
    val visible = entries
        .filter { tagFilter == null || tagFilter in it.event.tags }
        .filter {
            !withinWeek ||
                (!it.isPast && daysFromToday(it.event.date, today) in 0..7)
        }

    // The focus card is the first entry of the list, so the list starts at the second
    // one while the card is showing. A filter takes the card away and lets every match
    // have a row.
    val focus = if (filtersActive) null else visible.firstOrNull()
    val rest = if (focus != null) visible.drop(1) else visible
    val pastStart = rest.indexOfFirst { it.isPast && !it.event.pinned }

    val upcoming = entries.count { !it.isPast }
    val past = entries.count { it.isPast }
    val upcomingText = if (upcoming > 0) {
        pluralStringResource(R.plurals.home_summary, upcoming, upcoming)
    } else {
        null
    }
    val pastText = if (past > 0) {
        pluralStringResource(R.plurals.home_past_count, past, past)
    } else {
        null
    }
    val summary = when {
        upcomingText != null && pastText != null -> upcomingText + " · " + pastText
        upcomingText != null -> upcomingText
        else -> pluralStringResource(R.plurals.home_summary_past, entries.size, entries.size)
    }

    val todays = entries.filter { !it.isPast && it.event.date == today }
    val tomorrow = entries.filter { !it.isPast && it.event.date == today.plusDays(1) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "home-header") {
            ScreenHeader(
                overline = dateOverline(today),
                title = stringResource(R.string.app_name),
                summary = summary,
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
                    RoundIconButton(
                        onClick = onAdd,
                        contentDescription = stringResource(R.string.action_add),
                        filled = true,
                    ) {
                        PlusIcon(
                            size = 20.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                },
            )
        }

        focus?.let { entry ->
            item(key = "home-focus-${entry.event.id}") {
                FocusCountdownCard(
                    entry = entry,
                    today = today,
                    onClick = { onOpen(entry.event.id) },
                    onLongClick = { onLongPress(entry.event.id) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }

        item(key = "home-section") {
            SectionHead(
                count = rest.count { !it.isPast },
                sortOrder = sortOrder,
                onSortChange = onSortChange,
            )
        }

        item(key = "home-chips") {
            FilterRow(
                withinWeek = withinWeek,
                onWithinWeek = { withinWeek = it },
                allTags = allTags,
                tagFilter = tagFilter,
                onTag = { tagFilter = if (tagFilter == it) null else it },
                onAll = {
                    withinWeek = false
                    tagFilter = null
                },
            )
        }

        if (!reminderDismissed && (todays.isNotEmpty() || tomorrow.isNotEmpty())) {
            item(key = "home-reminder") {
                val due = if (todays.isNotEmpty()) todays else tomorrow
                val names = due.map { it.event.title }
                val shown = when (names.size) {
                    0 -> ""
                    1 -> names.first()
                    2 -> stringResource(R.string.reminder_two, names[0], names[1])
                    else -> pluralStringResource(
                        R.plurals.reminder_more,
                        names.size - 1,
                        names.first(),
                        names.size - 1,
                    )
                }
                ReminderBanner(
                    text = stringResource(
                        if (todays.isNotEmpty()) R.string.reminder_today else R.string.reminder_tomorrow,
                        shown,
                    ),
                    onDismiss = { reminderDismissed = true },
                )
            }
        }

        if (filtersActive && rest.isEmpty()) {
            item(key = "home-no-filter-match") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Gutter, vertical = 44.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.home_nothing_filtered),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        itemsIndexed(rest, key = { _, entry -> entry.event.id }) { index, entry ->
            Column {
                if (index == pastStart) {
                    PastSectionHeading()
                }
                EventCard(
                    entry = entry,
                    today = today,
                    detailText = homeCardDetail(entry, dateFormatter, timeFormatter),
                    onClick = { onOpen(entry.event.id) },
                    onLongClick = { onLongPress(entry.event.id) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }
    }
}

@Composable
private fun homeCardDetail(
    entry: CountdownListEntry,
    dateFormatter: java.time.format.DateTimeFormatter,
    timeFormatter: java.time.format.DateTimeFormatter,
): String {
    val event = entry.event
    val dateText = event.date.format(dateFormatter)
    val time = event.time
    val base = if (time == null) {
        dateText
    } else {
        stringResource(R.string.text_with_time, dateText, time.format(timeFormatter))
    }
    return withLunar(event, base)
}

@Composable
private fun SectionHead(
    count: Int,
    sortOrder: SortOrder,
    onSortChange: (SortOrder) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.widget_upcoming_header),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (count > 0) {
            Spacer(Modifier.width(7.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.weight(1f))
        SortButton(current = sortOrder, onPick = onSortChange)
    }
}

@Composable
private fun FilterRow(
    withinWeek: Boolean,
    onWithinWeek: (Boolean) -> Unit,
    allTags: List<String>,
    tagFilter: String?,
    onTag: (String) -> Unit,
    onAll: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = Gutter)
            .padding(bottom = 13.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            label = stringResource(R.string.filter_all),
            selected = !withinWeek && tagFilter == null,
            onClick = onAll,
        )
        FilterChip(
            label = stringResource(R.string.filter_next_7),
            selected = withinWeek,
            onClick = { onWithinWeek(!withinWeek) },
        )
        allTags.forEach { tag ->
            FilterChip(
                label = tag,
                selected = tagFilter == tag,
                onClick = { onTag(tag) },
            )
        }
    }
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = PillShape
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        color = if (selected) scheme.onPrimary else scheme.onSurfaceVariant,
        maxLines = 1,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) scheme.primary else scheme.surfaceContainerHigh)
            .then(if (selected) Modifier else Modifier.hairline(shape))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

/**
 * The focus card: the paper's hero. The theme's accent makes the one large surface;
 * the countdown's own colour is not used here because this card is about the theme
 * rather than one event's identity.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FocusCountdownCard(
    entry: CountdownListEntry,
    today: LocalDate,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val event = entry.event
    val hero = heroColors()
    val days = daysFromToday(event.date, today)
    val dateFormatter = rememberDateFormatter(R.string.date_format_full)
    val timeFormatter = rememberDateFormatter(R.string.time_format)
    val time = event.time
    val dateText = event.date.format(dateFormatter)
    val base = if (time == null) {
        dateText
    } else {
        stringResource(R.string.text_with_time, dateText, time.format(timeFormatter))
    }
    val detailText = withLunar(event, base)

    val phaseLabel = when {
        event.date == today -> stringResource(R.string.widget_today)
        entry.isPast -> stringResource(R.string.label_countdown_ago)
        else -> stringResource(R.string.widget_upcoming_header)
    }
    val kicker = if (event.pinned) {
        stringResource(R.string.label_pinned) + " · " + phaseLabel
    } else {
        phaseLabel
    }

    val brush = remember(hero.top, hero.bottom) {
        Brush.linearGradient(listOf(hero.top, hero.bottom))
    }

    val word = when (days) {
        0L -> stringResource(R.string.widget_today)
        1L -> stringResource(R.string.widget_tomorrow)
        -1L -> stringResource(R.string.list_yesterday)
        else -> null
    }
    val digits = abs(days)
    val numberStyle = when {
        digits >= 10000L -> HeroNumberTextStyle.copy(fontSize = 40.sp, lineHeight = 38.sp)
        digits >= 1000L -> HeroNumberTextStyle.copy(fontSize = 48.sp, lineHeight = 46.sp)
        digits >= 100L -> HeroNumberTextStyle.copy(fontSize = 60.sp, lineHeight = 56.sp)
        else -> HeroNumberTextStyle
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(brush)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        // Two faint orbits in the top-right are the only decoration drawn on the hero.
        Canvas(Modifier.matchParentSize()) {
            val stroke = 1.dp.toPx()
            val center = Offset(size.width * 0.97f, size.height * 0.02f)
            drawCircle(
                color = hero.content.copy(alpha = 0.08f),
                radius = size.width * 0.42f,
                center = center,
                style = Stroke(stroke),
            )
            drawCircle(
                color = hero.content.copy(alpha = 0.06f),
                radius = size.width * 0.32f,
                center = center,
                style = Stroke(
                    width = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 8f)),
                ),
            )
        }

        Column(
            modifier = Modifier.padding(start = 20.dp, end = 18.dp, top = 18.dp, bottom = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (event.pinned) {
                        PinIcon(size = 14.dp, color = hero.soft)
                    }
                    Text(
                        text = kicker,
                        style = MaterialTheme.typography.labelMedium.copy(
                            letterSpacing = 0.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = hero.soft,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(hero.content.copy(alpha = 0.06f))
                        .border(1.dp, hero.outline, CircleShape)
                        .clearAndSetSemantics { },
                    contentAlignment = Alignment.Center,
                ) {
                    ArrowUpRightIcon(size = 16.dp, color = hero.content)
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = event.title,
                style = MaterialTheme.typography.headlineMedium,
                color = hero.content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = detailText,
                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                color = hero.soft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (event.tags.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    event.tags.take(3).forEach { tag ->
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = hero.content,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .widthIn(max = 150.dp)
                                .clip(PillShape)
                                .background(hero.content.copy(alpha = 0.06f))
                                .hairline(PillShape, hero.outline)
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            if (word != null) {
                Text(
                    text = word,
                    style = HeroNumberTextStyle.copy(fontSize = 34.sp, lineHeight = 38.sp),
                    color = hero.content,
                    maxLines = 1,
                )
            } else {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(
                            if (entry.isPast) R.string.card_caption_past else R.string.card_caption_future
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = hero.soft,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = digits.toString(),
                        style = numberStyle,
                        color = hero.content,
                        maxLines = 1,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(
                            if (entry.isPast) R.string.card_unit_past else R.string.card_unit_future
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        color = hero.soft,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeEmpty(
    today: LocalDate,
    onAdd: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            overline = dateOverline(today),
            title = stringResource(R.string.app_name),
            summary = stringResource(R.string.home_empty_sub),
            actions = {},
        )
        CountdownEmptyIllustration(modifier = Modifier.padding(horizontal = Gutter))
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.home_empty_title),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.home_empty),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onAdd,
            shape = PillShape,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter)
                .heightIn(min = 52.dp),
        ) {
            PlusIcon(
                size = 18.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.home_empty_cta))
        }
        TextButton(
            onClick = onOpenCalendar,
            colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter),
        ) {
            CalendarIcon(
                size = 16.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.home_empty_calendar))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LockIcon(
                size = 13.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.home_empty_trust),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A centred line of explanation, for a list that has nothing to show. */
@Composable
fun CentredNotice(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
    }
}

/**
 * The line at the top of the list saying that something is due today or tomorrow.
 *
 * It is a strip on a tint of the accent rather than a card: it is a message about the list
 * under it, not another countdown in it, and it should not be the thing the eye lands on
 * before the list does.
 */
@Composable
private fun ReminderBanner(text: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(bottom = 6.dp)
            .clip(HeroShape)
            .background(tintWash())
            .padding(start = 16.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDismiss) {
            Text(stringResource(R.string.reminder_dismiss))
        }
    }
}

@Composable
private fun PastSectionHeading() {
    Text(
        text = stringResource(R.string.home_past_section),
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.4.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(top = 14.dp, bottom = 8.dp),
    )
}
