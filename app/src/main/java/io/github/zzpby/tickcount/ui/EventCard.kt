package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.domain.CountdownListEntry
import io.github.zzpby.tickcount.domain.daysFromToday
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.theme.CardGap
import io.github.zzpby.tickcount.ui.theme.CardNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.EVENT_WASH_ALPHA
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.eventAccent
import io.github.zzpby.tickcount.ui.theme.hairline
import java.time.LocalDate
import kotlin.math.abs

/**
 * One countdown as a card.
 *
 * The day count is the largest thing on it, in a column of its own on the left, because the
 * number is what the card exists to say; the name only says which countdown it is. The
 * serif number carries the printed-calendar feel the rest of the redesign is built on.
 */
@Composable
fun EventCard(
    entry: CountdownListEntry,
    today: LocalDate,
    /**
     * The quiet line under the name. The date on the home list, the time on a calendar day,
     * where every card already shares one date.
     */
    detailText: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val event = entry.event
    val scheme = MaterialTheme.colorScheme
    val accent = eventAccent(event.colorHue)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = CardGap / 2)
            .clip(CardShape)
            .background(scheme.surfaceContainerHigh)
            // Only a countdown that was given a colour tints its card. Washing the default
            // would wash it in the theme's own accent, making every card look chosen when
            // none of them are.
            .then(
                if (event.colorHue != null) {
                    Modifier.background(accent.copy(alpha = EVENT_WASH_ALPHA))
                } else {
                    Modifier
                }
            )
            .hairline(CardShape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 13.dp, end = 12.dp, top = 13.dp, bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DayCount(
            days = daysFromToday(event.date, today),
            isPast = entry.isPast,
            accent = accent,
        )

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (event.pinned) {
                    PinnedBadge()
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (entry.isPast) scheme.onSurfaceVariant else scheme.onSurface,
                )
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = detailText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.5.sp,
                    lineHeight = 17.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = scheme.onSurfaceVariant,
            )

            if (event.tags.isNotEmpty()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = event.tags.joinToString("   "),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = accent,
                )
            }
        }

        Spacer(Modifier.width(8.dp))
        ChevronIcon(
            pointsLeft = false,
            size = 15.dp,
            color = scheme.onSurfaceVariant,
            strokeWidth = 1.7.dp,
            modifier = Modifier.padding(top = 2.dp),
        )
    }
}

/**
 * How far off the countdown is, in the three-line form the left column uses: a caption, the
 * number, and what it counts.
 *
 * Today, tomorrow and yesterday stay words. A "0 days" would be arithmetic where a word is
 * shorter and says more, and it would be the one card in the list that reads as a bug.
 */
@Composable
private fun DayCount(days: Long, isPast: Boolean, accent: Color) {
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.width(68.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (days) {
            // A timed countdown can be past while its day is still today, so the word
            // has to dim the way the number does once it has gone by.
            0L -> CountWord(
                stringResource(R.string.widget_today),
                if (isPast) scheme.onSurfaceVariant else accent,
            )
            1L -> CountWord(stringResource(R.string.widget_tomorrow), accent)
            -1L -> CountWord(stringResource(R.string.list_yesterday), scheme.onSurfaceVariant)
            else -> {
                Text(
                    text = stringResource(
                        if (isPast) R.string.card_caption_past else R.string.card_caption_future
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
                Text(
                    text = abs(days).toString(),
                    style = CardNumberTextStyle.copy(
                        // Long gaps still fit the column without the number climbing out of
                        // the card; the common one- and two-digit cases keep their size.
                        fontSize = when {
                            abs(days) >= 1000L -> 24.sp
                            abs(days) >= 100L -> 30.sp
                            else -> 40.sp
                        },
                    ),
                    color = if (isPast) scheme.onSurfaceVariant else accent,
                )
                Text(
                    text = stringResource(
                        if (isPast) R.string.card_unit_past else R.string.card_unit_future
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** One of the three short words that stands in for a number: today, tomorrow, yesterday. */
@Composable
private fun CountWord(text: String, color: Color) {
    Text(
        text = text,
        // English words such as "Yesterday" are much longer than a day number, so the
        // word states use the title size rather than the display size.
        style = MaterialTheme.typography.titleSmall.copy(
            fontSize = 13.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold,
        ),
        color = color,
    )
}

@Composable
private fun PinnedBadge() {
    Text(
        text = stringResource(R.string.label_pinned),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .clip(PillShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(horizontal = 7.dp, vertical = 1.dp),
    )
}
