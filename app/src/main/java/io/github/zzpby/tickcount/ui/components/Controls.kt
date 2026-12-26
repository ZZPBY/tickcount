package io.github.zzpby.tickcount.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A circular icon action with a 48dp pointer target and a smaller visual circle.
 *
 * The header uses a 40dp circle in the design, but the thing under a thumb should
 * never be smaller than 48dp. The extra ring is transparent; the visible dot is
 * still the size the screens are drawn against.
 */
@Composable
fun RoundIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    visualSize: Dp = 40.dp,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(visualSize),
            shape = CircleShape,
            color = if (filled) scheme.primary else scheme.surfaceContainerHigh,
            contentColor = if (filled) scheme.onPrimary else scheme.onSurface,
            border = if (filled) null else BorderStroke(1.dp, scheme.outlineVariant),
            shadowElevation = if (filled) 2.dp else 0.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                content()
            }
        }
    }
}
