package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.domain.SortOrder
import io.github.zzpby.tickcount.ui.components.ChevronDownIcon
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.hairline

/** The full label in the menu. */
private val SortOrder.labelRes: Int
    get() = when (this) {
        SortOrder.DATE_ASC -> R.string.sort_date_asc
        SortOrder.DATE_DESC -> R.string.sort_date_desc
        SortOrder.ADDED -> R.string.sort_added
    }

/** The short label on the closed pill; the full one would not fit beside a title. */
private val SortOrder.shortLabelRes: Int
    get() = when (this) {
        SortOrder.DATE_ASC -> R.string.sort_short_nearest
        SortOrder.DATE_DESC -> R.string.sort_short_farthest
        SortOrder.ADDED -> R.string.sort_short_added
    }

/**
 * The button that chooses how a list is ordered.
 *
 * A pill with the current order written on it rather than an unlabelled icon: on a
 * screen's section header the order is part of what the list is saying, and a row of
 * three unreadable bars beside a title asks the reader to guess.
 */
@Composable
fun SortButton(
    current: SortOrder,
    onPick: (SortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    var open by remember { mutableStateOf(false) }
    val description = stringResource(R.string.action_sort)

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(PillShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .hairline(PillShape)
                .clickable { open = true }
                .semantics { contentDescription = description }
                .padding(start = 11.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(current.shortLabelRes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(3.dp))
            ChevronDownIcon(
                size = 14.dp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            SortOrder.entries.forEach { option ->
                val selected = option == current
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(option.labelRes),
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    onClick = {
                        onPick(option)
                        open = false
                    },
                    trailingIcon = {
                        if (selected) {
                            Text(
                                text = "✓",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    },
                )
            }
        }
    }
}
