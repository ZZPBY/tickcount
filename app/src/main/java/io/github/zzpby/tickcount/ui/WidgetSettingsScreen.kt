package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.data.WidgetPanel
import io.github.zzpby.tickcount.data.WidgetTextSize
import io.github.zzpby.tickcount.ui.components.PlusIcon
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.components.SectionLabel
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.CountdownLineTextStyle
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.IconTileShape
import io.github.zzpby.tickcount.ui.theme.hairline

/** The name each panel and text size is shown under. */
private val WidgetPanel.labelRes: Int
    get() = when (this) {
        WidgetPanel.LIGHT -> R.string.appearance_widget_light
        WidgetPanel.DARK -> R.string.appearance_widget_dark
        WidgetPanel.SYSTEM -> R.string.appearance_widget_system
    }

private val WidgetTextSize.labelRes: Int
    get() = when (this) {
        WidgetTextSize.SMALL -> R.string.appearance_widget_text_small
        WidgetTextSize.STANDARD -> R.string.appearance_widget_text_standard
        WidgetTextSize.LARGE -> R.string.appearance_widget_text_large
    }

/** The panel's four colours, chosen the same way the real widget chooses them. */
private data class WidgetPalette(
    val background: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
)

/**
 * The home-screen widgets' own appearance: a panel and a text size.
 *
 * The preview is drawn in Compose from the same panel colours and text sizes the
 * RemoteViews layouts use, so changing a choice here moves the picture before it
 * reaches the launcher. The app's theme is deliberately not consulted: a widget
 * sits on a wallpaper, outside this window.
 */
@Composable
fun WidgetSettingsScreen(
    settings: AppSettings,
    onPanel: (WidgetPanel) -> Unit,
    onTextSize: (WidgetTextSize) -> Unit,
    onManualSwitch: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val darkPanel = when (settings.widgetPanel) {
        WidgetPanel.LIGHT -> false
        WidgetPanel.DARK -> true
        WidgetPanel.SYSTEM -> systemDark
    }
    val palette = WidgetPalette(
        background = colorResource(
            if (darkPanel) R.color.widget_dark_background else R.color.widget_light_background
        ),
        outline = colorResource(
            if (darkPanel) R.color.widget_dark_outline else R.color.widget_light_outline
        ),
        textPrimary = colorResource(
            if (darkPanel) R.color.widget_dark_text_primary else R.color.widget_light_text_primary
        ),
        textSecondary = colorResource(
            if (darkPanel) R.color.widget_dark_text_secondary else R.color.widget_light_text_secondary
        ),
    )
    val listScale = when (settings.widgetTextSize) {
        WidgetTextSize.SMALL -> 0.85f
        WidgetTextSize.STANDARD -> 1f
        WidgetTextSize.LARGE -> 1.15f
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            overline = stringResource(R.string.settings_overline),
            title = stringResource(R.string.settings_widgets),
            summary = stringResource(R.string.widget_settings_intro),
        )

        Column(modifier = Modifier.padding(horizontal = Gutter)) {
            WidgetPreviewCard(
                palette = palette,
                manualSwitch = settings.widgetManualSwitch,
                listScale = listScale,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.widgets_preview_single),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.widgets_preview_list),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.appearance_widget_panel))
            SegmentRow(
                labels = WidgetPanel.entries.map { stringResource(it.labelRes) },
                selectedIndex = WidgetPanel.entries.indexOf(settings.widgetPanel),
                onPick = { onPanel(WidgetPanel.entries[it]) },
            )

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.appearance_widget_text_size))
            SegmentRow(
                labels = WidgetTextSize.entries.map { stringResource(it.labelRes) },
                selectedIndex = WidgetTextSize.entries.indexOf(settings.widgetTextSize),
                onPick = { onTextSize(WidgetTextSize.entries[it]) },
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.appearance_widget_note),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(scheme.surfaceContainerHigh)
                    .hairline(CardShape)
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.appearance_widget_manual_switch),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onSurface,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.appearance_widget_manual_switch_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Switch(
                        checked = settings.widgetManualSwitch,
                        onCheckedChange = onManualSwitch,
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            AddWidgetCard()
            Spacer(Modifier.height(28.dp))
        }
    }
}

/** The wallpaper-like plate with the two widgets it is previewing. */
@Composable
private fun WidgetPreviewCard(
    palette: WidgetPalette,
    manualSwitch: Boolean,
    listScale: Float,
) {
    val shape = RoundedCornerShape(30.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF103B31), Color(0xFF071E19))
                )
            )
            .padding(14.dp),
    ) {
        SingleWidgetPreview(
            palette = palette,
            manualSwitch = manualSwitch,
        )
        Spacer(Modifier.height(10.dp))
        ListWidgetPreview(
            palette = palette,
            scale = listScale,
        )
    }
}

@Composable
private fun SingleWidgetPreview(
    palette: WidgetPalette,
    manualSwitch: Boolean,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.background)
            .border(1.dp, palette.outline, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.widget_preview_name_third),
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.widget_preview_days_third),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                maxLines = 1,
            )
            if (manualSwitch) {
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.outline),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.widget_switch_symbol),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary,
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.widget_preview_clock),
            style = CountdownLineTextStyle.copy(
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
            ),
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.widget_preview_date),
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ListWidgetPreview(
    palette: WidgetPalette,
    scale: Float,
) {
    val shape = RoundedCornerShape(20.dp)
    val rows = listOf(
        R.string.widget_preview_name to R.string.widget_preview_days,
        R.string.widget_preview_name_second to R.string.widget_preview_days_second,
        R.string.widget_preview_name_third to R.string.widget_preview_days_third,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.background)
            .border(1.dp, palette.outline, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(
            text = stringResource(R.string.widget_upcoming_header),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = (11f * scale).sp),
            fontWeight = FontWeight.SemiBold,
            color = palette.textSecondary,
        )
        Spacer(Modifier.height(4.dp))
        rows.forEachIndexed { index, (nameRes, daysRes) ->
            if (index > 0) {
                Spacer(Modifier.height(3.dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(nameRes),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = (13f * scale).sp,
                    ),
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(daysRes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = (12f * scale).sp,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SegmentRow(
    labels: List<String>,
    selectedIndex: Int,
    onPick: (Int) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 46.dp)
                    .clip(shape)
                    .background(
                        if (selected) scheme.primaryContainer else scheme.surfaceContainerHigh
                    )
                    .border(
                        width = 1.dp,
                        color = if (selected) scheme.primary else scheme.outlineVariant,
                        shape = shape,
                    )
                    .clickable { onPick(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) {
                        scheme.onPrimaryContainer
                    } else {
                        scheme.onSurface
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AddWidgetCard() {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(scheme.surfaceContainerHigh)
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = scheme.outlineVariant,
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
                    ),
                    cornerRadius = CornerRadius(26.dp.toPx(), 26.dp.toPx()),
                )
            }
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(IconTileShape)
                    .background(scheme.surfaceContainer),
                contentAlignment = Alignment.Center,
            ) {
                PlusIcon(
                    size = 20.dp,
                    color = scheme.primary,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.widgets_add_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = scheme.onSurface,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = stringResource(R.string.widgets_add_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}
