package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.CountdownEvent
import io.github.zzpby.tickcount.domain.CountdownPhase
import io.github.zzpby.tickcount.domain.Lunar
import io.github.zzpby.tickcount.domain.countdownTo
import io.github.zzpby.tickcount.domain.formatSlots
import io.github.zzpby.tickcount.ui.components.DocIcon
import io.github.zzpby.tickcount.ui.components.EditIcon
import io.github.zzpby.tickcount.ui.components.PinIcon
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.HeroShape
import io.github.zzpby.tickcount.ui.theme.MetricNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.hairline
import io.github.zzpby.tickcount.ui.theme.heroColors
import java.time.ZonedDateTime

/**
 * One countdown on a screen of its own.
 *
 * The subject is a hero card with six cells: the same `formatSlots` breakdown the
 * app has always shown, laid out as a clock rather than a sentence. The whole line
 * stays in the accessibility tree as the cells' description. The bottom of the
 * screen keeps pin and edit within reach, while delete lives in the more menu above.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EventDetailScreen(
    event: CountdownEvent,
    now: ZonedDateTime,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countdown = remember(now, event) { countdownTo(event.target(now.zone), now) }
    val slots = remember(countdown.parts) { formatSlots(countdown.parts) }
    val line = stringResource(
        R.string.countdown_line_format,
        *slots.toTypedArray(),
    )
    val dateFormatter = rememberDateFormatter(R.string.date_format_full)
    val timeFormatter = rememberDateFormatter(R.string.time_format)
    val allDay = stringResource(R.string.field_all_day)
    val dateText = event.date.format(dateFormatter)
    val timeText = event.time?.format(timeFormatter) ?: allDay
    val lunar = Lunar.fromSolar(event.date)
    val lunarText = if (lunar != null) {
        lunarLabel(lunar.month, lunar.day, lunar.leap)
    } else {
        null
    }
    val dateLine = listOfNotNull(dateText, timeText, lunarText).joinToString(" · ")
    val heading = when (countdown.phase) {
        CountdownPhase.FUTURE -> stringResource(R.string.label_countdown_left)
        CountdownPhase.TODAY -> stringResource(R.string.label_today_elapsed)
        CountdownPhase.PAST -> stringResource(R.string.label_countdown_ago)
    }
    val unitLabels = listOf(
        stringResource(R.string.detail_unit_year),
        stringResource(R.string.detail_unit_month),
        stringResource(R.string.detail_unit_day),
        stringResource(R.string.detail_unit_hour),
        stringResource(R.string.detail_unit_minute),
        stringResource(R.string.detail_unit_second),
    )

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Gutter),
        ) {
            Spacer(Modifier.height(10.dp))
            DetailHero(
                event = event,
                heading = heading,
                dateLine = dateLine,
                slots = slots,
                unitLabels = unitLabels,
                line = line,
            )

            if (event.note.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                DetailCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DocIcon(
                            size = 16.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.field_note),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    // Selectable, because a note often holds an address or a number that is
                    // wanted somewhere else. This is the only screen that reads it.
                    SelectionContainer {
                        Text(
                            text = event.note,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            DetailCard {
                FactRow(
                    label = stringResource(R.string.field_date),
                    value = dateText,
                    sub = lunarText,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    thickness = 1.dp,
                )
                FactRow(
                    label = stringResource(R.string.field_time),
                    value = timeText,
                )
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    thickness = 1.dp,
                )
                FactRow(
                    label = stringResource(R.string.detail_repeats_label),
                    value = stringResource(
                        if (event.repeatsYearly) R.string.detail_repeats_yes else R.string.detail_repeats_no
                    ),
                )
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.detail_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
            )
            Spacer(Modifier.height(16.dp))
        }

        DetailActions(
            pinned = event.pinned,
            onTogglePin = onTogglePin,
            onEdit = onEdit,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailHero(
    event: CountdownEvent,
    heading: String,
    dateLine: String,
    slots: List<String>,
    unitLabels: List<String>,
    line: String,
) {
    val hero = heroColors()
    val brush = remember(hero.top, hero.bottom) {
        Brush.linearGradient(listOf(hero.top, hero.bottom))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(HeroShape)
            .background(brush),
    ) {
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
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = heading,
                    style = MaterialTheme.typography.labelMedium.copy(
                        letterSpacing = 0.4.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = hero.soft,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 2.dp),
                )
                if (event.tags.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.widthIn(max = 170.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        event.tags.forEach { tag ->
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = hero.content,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .widthIn(max = 120.dp)
                                    .clip(PillShape)
                                    .background(hero.content.copy(alpha = 0.06f))
                                    .hairline(PillShape, hero.outline)
                                    .padding(horizontal = 9.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Text(
                text = event.title,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                ),
                color = hero.content,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dateLine,
                style = MaterialTheme.typography.bodyMedium,
                color = hero.soft,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(Modifier.height(18.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clearAndSetSemantics { contentDescription = line },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                slots.forEachIndexed { index, slot ->
                    if (index > 0) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(40.dp)
                                .background(hero.outline),
                        )
                    }
                    val display = if (slot.all { it == '-' }) "—" else slot
                    val valueStyle = if (display.length > 2) {
                        MetricNumberTextStyle.copy(fontSize = 20.sp, lineHeight = 24.sp)
                    } else {
                        MetricNumberTextStyle.copy(fontSize = 28.sp, lineHeight = 32.sp)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = display,
                            style = valueStyle,
                            color = hero.content,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = unitLabels[index],
                            style = MaterialTheme.typography.labelSmall,
                            color = hero.soft,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailActions(
    pinned: Boolean,
    onTogglePin: () -> Unit,
    onEdit: () -> Unit,
) {
    val pinContent = if (pinned) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedButton(
            onClick = onTogglePin,
            shape = PillShape,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (pinned) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                contentColor = pinContent,
            ),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
            modifier = Modifier.height(52.dp),
        ) {
            PinIcon(
                size = 18.dp,
                color = pinContent,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(
                    if (pinned) R.string.action_unpin else R.string.action_pin
                ),
            )
        }
        Button(
            onClick = onEdit,
            shape = PillShape,
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        ) {
            EditIcon(
                size = 18.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.action_edit))
        }
    }
}

/** The rounded panel all the detail cards are cut from. */
@Composable
private fun DetailCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .hairline(CardShape)
            .padding(horizontal = 18.dp, vertical = 15.dp),
        content = content,
    )
}

/** A label column and a value column, with an optional quiet second line. */
@Composable
private fun FactRow(
    label: String,
    value: String,
    sub: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (sub != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
