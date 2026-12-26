package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.domain.CountdownListEntry
import io.github.zzpby.tickcount.domain.SearchScope
import io.github.zzpby.tickcount.domain.matchesQuery
import io.github.zzpby.tickcount.domain.searchText
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton
import io.github.zzpby.tickcount.ui.components.rememberDateFormatter
import io.github.zzpby.tickcount.ui.theme.Gutter
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * The global search, opened from the magnifier on Home or Calendar.
 *
 * It is a whole screen rather than a box above the list: the home screen's height
 * belongs to the focus card and the countdowns, and a search that opens over the
 * app can show more than two results without squeezing the list it filters.
 */
@Composable
fun SearchScreen(
    entries: List<CountdownListEntry>,
    today: LocalDate,
    query: String,
    onQueryChange: (String) -> Unit,
    scope: SearchScope,
    onScopeChange: (SearchScope) -> Unit,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    onLongPress: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormatter = rememberDateFormatter(R.string.date_format_short)
    val timeFormatter = rememberDateFormatter(R.string.time_format)
    val allDay = stringResource(R.string.field_all_day)
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    val visible = entries.filter { entry ->
        val dateText = entry.event.date.format(dateFormatter)
        val time = entry.event.time
        val timeText = if (time == null) allDay else time.format(timeFormatter)
        matchesQuery(
            haystack = searchText(entry.event, scope, dateText, timeText),
            query = query,
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = Gutter, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RoundIconButton(
                onClick = onBack,
                contentDescription = stringResource(R.string.action_back),
                visualSize = 38.dp,
            ) {
                ChevronIcon(
                    pointsLeft = true,
                    size = 19.dp,
                    color = MaterialTheme.colorScheme.onSurface,
                    strokeWidth = 1.8.dp,
                )
            }
            Spacer(Modifier.width(2.dp))
            Text(
                text = stringResource(R.string.search_hint),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        SearchField(
            query = query,
            onQueryChange = onQueryChange,
            scope = scope,
            onScopeChange = onScopeChange,
            modifier = Modifier
                .padding(horizontal = Gutter)
                .focusRequester(focusRequester),
        )

        if (visible.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (entries.isEmpty()) {
                        stringResource(R.string.home_empty)
                    } else {
                        stringResource(R.string.home_no_matches, query.trim())
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = 10.dp, bottom = 24.dp),
            ) {
                items(visible, key = { it.event.id }) { entry ->
                    EventCard(
                        entry = entry,
                        today = today,
                        detailText = dateAndTime(entry, dateFormatter, timeFormatter),
                        onClick = { onOpen(entry.event.id) },
                        onLongClick = { onLongPress(entry.event.id) },
                        modifier = Modifier.padding(horizontal = Gutter),
                    )
                }
            }
        }
    }
}

@Composable
private fun dateAndTime(
    entry: CountdownListEntry,
    dateFormatter: DateTimeFormatter,
    timeFormatter: DateTimeFormatter,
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
