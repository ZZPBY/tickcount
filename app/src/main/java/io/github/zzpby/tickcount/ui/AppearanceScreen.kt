package io.github.zzpby.tickcount.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.data.ThemePreset
import io.github.zzpby.tickcount.ui.components.CheckIcon
import io.github.zzpby.tickcount.ui.components.HueSlider
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.components.SectionLabel
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.PanelShape
import io.github.zzpby.tickcount.ui.theme.PreviewNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.hairline
import io.github.zzpby.tickcount.ui.theme.heroColors
import io.github.zzpby.tickcount.ui.theme.schemeFor

/**
 * Picks the colour the whole app is painted in.
 *
 * The page itself is the live preview: the theme is applied from settings as soon as it
 * changes, so choosing a preset or dragging the hue repaints this screen and everything
 * behind it. The preview card at the top simply names that effect. The hue strip is always
 * present now; touching it is what chooses the custom theme, so no seventh preset card is
 * needed.
 */
@Composable
fun AppearanceScreen(
    settings: AppSettings,
    onPreset: (ThemePreset) -> Unit,
    onCustomHue: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            overline = stringResource(R.string.settings_overline),
            title = stringResource(R.string.settings_appearance),
            summary = stringResource(R.string.appearance_subtitle),
        )

        Column(modifier = Modifier.padding(horizontal = Gutter)) {
            LivePreviewCard(themeName = stringResource(settings.preset.labelRes))
            Spacer(Modifier.height(16.dp))

            SectionLabel(stringResource(R.string.appearance_presets))
            PresetGrid(
                current = settings.preset,
                customHue = settings.customHue,
                onPreset = onPreset,
            )

            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(scheme.surfaceContainerHigh)
                    .hairline(CardShape)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.appearance_custom_title),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.appearance_custom_tune),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(10.dp))
                HueSlider(
                    hue = settings.customHue,
                    onHueChange = onCustomHue,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.appearance_custom_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionLabel(stringResource(R.string.appearance_surfaces))
            SurfaceLadder()
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.appearance_theme_sync_note),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(28.dp))
        }
    }
}

/** What choosing a theme does, shown in the theme that is currently on. */
@Composable
private fun LivePreviewCard(themeName: String) {
    val scheme = MaterialTheme.colorScheme
    val hero = heroColors()
    val heroBrush = remember(hero.top, hero.bottom) {
        Brush.linearGradient(listOf(hero.top, hero.bottom))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PanelShape)
            .background(scheme.surfaceContainerHigh)
            .hairline(PanelShape)
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.appearance_live_preview),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = themeName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = scheme.primary,
            )
        }
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(126.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(heroBrush)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.widget_upcoming_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = hero.soft,
                    maxLines = 1,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.widget_preview_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = hero.content,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.widget_preview_date_short),
                    style = MaterialTheme.typography.labelSmall,
                    color = hero.soft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = stringResource(R.string.card_caption_future),
                        style = MaterialTheme.typography.labelSmall,
                        color = hero.soft,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.preview_days_number),
                        style = PreviewNumberTextStyle.copy(fontSize = 32.sp, lineHeight = 32.sp),
                        color = hero.content,
                        modifier = Modifier.alignByBaseline(),
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.card_unit_future),
                        style = MaterialTheme.typography.titleSmall,
                        color = hero.soft,
                        modifier = Modifier.alignByBaseline(),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(126.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(scheme.surfaceContainer)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(R.string.widget_upcoming_header),
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Spacer(Modifier.height(7.dp))
                PreviewListRow(
                    name = stringResource(R.string.widget_preview_name_second),
                    days = stringResource(R.string.widget_preview_days_second),
                )
                Spacer(Modifier.height(6.dp))
                PreviewListRow(
                    name = stringResource(R.string.widget_preview_name_third),
                    days = stringResource(R.string.widget_preview_days_third),
                )
            }
        }
    }
}

@Composable
private fun PreviewListRow(name: String, days: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = days,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

/**
 * The six built-in papers, in two rows of three.
 *
 * Each card is painted by the palette it offers, so white and black are recognisable without
 * reading the name. The selected card gets a border and a check mark; the accent dot is the
 * other half of a palette, since white, blue and green all have a light page.
 */
@Composable
private fun PresetGrid(
    current: ThemePreset,
    customHue: Float,
    onPreset: (ThemePreset) -> Unit,
) {
    val presets = ThemePreset.entries.filterNot { it == ThemePreset.CUSTOM }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        presets.chunked(3).forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                row.forEach { preset ->
                    PresetCard(
                        preset = preset,
                        customHue = customHue,
                        selected = current == preset,
                        onClick = { onPreset(preset) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun PresetCard(
    preset: ThemePreset,
    customHue: Float,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = remember(preset, customHue) { schemeFor(preset, customHue) }
    val shaping = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier
            .height(86.dp)
            .clip(shaping)
            .background(scheme.background)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) scheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = shaping,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Spacer(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(scheme.primary)
            )
            Spacer(Modifier.weight(1f))
            if (selected) {
                CheckIcon(
                    size = 16.dp,
                    color = scheme.primary,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(preset.labelRes),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = scheme.onBackground,
            maxLines = 1,
        )
    }
}

/**
 * The three surface levels the app actually uses, one on top of the other.
 *
 * Drawn so the choice can be checked at a glance: a theme whose card, panel and
 * background are too close together looks flat everywhere else in the app, and this
 * is the one place that shows it without hunting for an example.
 */
@Composable
private fun SurfaceLadder() {
    val scheme = MaterialTheme.colorScheme
    val shaping = CardShape

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shaping)
            .background(scheme.surfaceContainerHigh)
            .hairline(shaping),
    ) {
        SurfaceRow(
            label = stringResource(R.string.appearance_background),
            hint = stringResource(R.string.appearance_background_hint),
            color = scheme.surface,
        )
        HorizontalDivider(
            color = scheme.outlineVariant.copy(alpha = 0.7f),
            thickness = 1.dp,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp),
        )
        SurfaceRow(
            label = stringResource(R.string.appearance_panel),
            hint = stringResource(R.string.appearance_panel_hint),
            color = scheme.surfaceContainer,
        )
        HorizontalDivider(
            color = scheme.outlineVariant.copy(alpha = 0.7f),
            thickness = 1.dp,
            modifier = Modifier.padding(start = 14.dp, end = 14.dp),
        )
        SurfaceRow(
            label = stringResource(R.string.appearance_card),
            hint = stringResource(R.string.appearance_card_hint),
            color = scheme.surfaceContainerHigh,
        )
    }
}

@Composable
private fun SurfaceRow(
    label: String,
    hint: String,
    color: Color,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(color)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(9.dp),
                ),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = hint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * The name each preset is shown under.
 *
 * An extension rather than a field on the enum, so that the stored settings — which the
 * theme reads before any screen exists — do not have to know about resources.
 */
internal val ThemePreset.labelRes: Int
    get() = when (this) {
        ThemePreset.WHITE -> R.string.theme_white
        ThemePreset.BLACK -> R.string.theme_black
        ThemePreset.TEAL -> R.string.theme_teal
        ThemePreset.MIST -> R.string.theme_mist
        ThemePreset.AMBER -> R.string.theme_amber
        ThemePreset.ROSE -> R.string.theme_rose
        ThemePreset.CUSTOM -> R.string.theme_custom
    }

/** The one-line description under the theme name on the Settings preview card. */
internal val ThemePreset.descriptionRes: Int
    get() = when (this) {
        ThemePreset.WHITE -> R.string.theme_white_sub
        ThemePreset.BLACK -> R.string.theme_black_sub
        ThemePreset.TEAL -> R.string.theme_teal_sub
        ThemePreset.MIST -> R.string.theme_mist_sub
        ThemePreset.AMBER -> R.string.theme_amber_sub
        ThemePreset.ROSE -> R.string.theme_rose_sub
        ThemePreset.CUSTOM -> R.string.theme_custom_sub
    }
