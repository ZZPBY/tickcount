package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.components.RoundIconButton

/** What the button on the left of the bar does. */
enum class TitleBarNavigation { NONE, BACK }

/**
 * The bar a pushed screen carries: a circular back button on the left, a short
 * label when the screen does not set its own title, and whatever that screen
 * offers on the right.
 *
 * The three tab roots own the top of the window themselves: their names are set
 * at display size inside the content, so a bar above them would only be an empty
 * strip. The home screen has always worked that way; the redesigned calendar and
 * settings screens follow it.
 */
@Composable
fun AppTitleBar(
    title: String?,
    navigation: TitleBarNavigation,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (navigation == TitleBarNavigation.BACK) {
            val description = stringResource(R.string.action_back)
            RoundIconButton(
                onClick = onNavigate,
                contentDescription = description,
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
        }

        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
            )
        } else {
            Spacer(Modifier.weight(1f))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            content = actions,
        )
    }
}
