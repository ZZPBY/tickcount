package io.github.zzpby.tickcount.ui

import android.content.ClipData
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.BuildConfig
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.data.AppLanguage
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.ui.components.ArchiveIcon
import io.github.zzpby.tickcount.ui.components.BellIcon
import io.github.zzpby.tickcount.ui.components.ChevronIcon
import io.github.zzpby.tickcount.ui.components.DocIcon
import io.github.zzpby.tickcount.ui.components.GlobeIcon
import io.github.zzpby.tickcount.ui.components.GridIcon
import io.github.zzpby.tickcount.ui.components.InfoIcon
import io.github.zzpby.tickcount.ui.components.PaletteIcon
import io.github.zzpby.tickcount.ui.components.ScreenHeader
import io.github.zzpby.tickcount.ui.theme.CardShape
import io.github.zzpby.tickcount.ui.theme.Gutter
import io.github.zzpby.tickcount.ui.theme.HeroNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.IconTileShape
import io.github.zzpby.tickcount.ui.theme.PanelShape
import io.github.zzpby.tickcount.ui.theme.PillShape
import io.github.zzpby.tickcount.ui.theme.eventAccent
import io.github.zzpby.tickcount.ui.theme.hairline
import io.github.zzpby.tickcount.ui.theme.heroColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * The home of everything that is set once and then shapes the rest of the app.
 *
 * Each row now says what its value is rather than only where it goes: the notifications
 * row carries the daily time, appearance carries the current paper, widgets the number of
 * styles, data the number of countdowns, and the changelog the version. The icons sit in
 * soft tinted tiles, one tone per kind of setting.
 */
@Composable
fun SettingsScreen(
    settings: AppSettings,
    eventCount: Int,
    onOpen: (AppScreen) -> Unit,
    onLanguage: () -> Unit,
    onOpenLink: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val reminderTime = String.format(
        Locale.ROOT,
        "%02d:%02d",
        settings.remindMinutes / 60,
        settings.remindMinutes % 60,
    )
    val notificationStatus = if (settings.remind) {
        stringResource(R.string.settings_notify_on, reminderTime)
    } else {
        stringResource(R.string.notify_off_summary)
    }
    val language = stringResource(settings.language.labelRes)
    val themeName = stringResource(settings.preset.labelRes)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        ScreenHeader(
            overline = stringResource(R.string.brand_wordmark),
            title = stringResource(R.string.tab_settings),
            summary = stringResource(R.string.settings_subtitle),
        )

        SettingsThemePreview(
            settings = settings,
            themeName = themeName,
            onClick = { onOpen(AppScreen.APPEARANCE) },
            modifier = Modifier.padding(horizontal = Gutter),
        )

        SettingsGroup(label = stringResource(R.string.settings_group_common)) {
            SettingsRow(
                label = stringResource(R.string.settings_notifications),
                supporting = notificationStatus,
                onClick = { onOpen(AppScreen.REMINDERS) },
                toneHue = 38f,
            ) { tint -> BellIcon(color = tint) }
            SettingsDivider()
            SettingsRow(
                label = stringResource(R.string.settings_appearance),
                supporting = stringResource(R.string.settings_appearance_sub),
                trailing = themeName,
                onClick = { onOpen(AppScreen.APPEARANCE) },
                toneHue = 172f,
            ) { tint -> PaletteIcon(color = tint) }
            SettingsDivider()
            SettingsRow(
                label = stringResource(R.string.settings_widgets),
                supporting = stringResource(R.string.settings_widgets_sub),
                trailing = pluralStringResource(R.plurals.settings_widget_count, 3, 3),
                onClick = { onOpen(AppScreen.WIDGETS) },
                toneHue = 202f,
            ) { tint -> GridIcon(size = 20.dp, color = tint) }
            SettingsDivider()
            SettingsRow(
                label = stringResource(R.string.settings_language),
                trailing = language,
                onClick = onLanguage,
                toneHue = 250f,
            ) { tint -> GlobeIcon(color = tint) }
        }

        SettingsGroup(label = stringResource(R.string.settings_group_data)) {
            SettingsRow(
                label = stringResource(R.string.settings_data),
                supporting = stringResource(R.string.settings_data_sub),
                trailing = pluralStringResource(
                    R.plurals.settings_data_count,
                    eventCount,
                    eventCount,
                ),
                onClick = { onOpen(AppScreen.DATA) },
                toneHue = 340f,
            ) { tint -> ArchiveIcon(color = tint) }
        }

        SettingsGroup(label = stringResource(R.string.settings_group_about)) {
            SettingsRow(
                label = stringResource(R.string.settings_changelog),
                trailing = BuildConfig.VERSION_NAME,
                onClick = { onOpen(AppScreen.CHANGELOG) },
                toneHue = 38f,
            ) { tint -> DocIcon(color = tint) }
            SettingsDivider()
            SettingsRow(
                label = stringResource(R.string.settings_project_intro),
                onClick = { onOpen(AppScreen.INTRO) },
                toneHue = 172f,
            ) { tint -> InfoIcon(color = tint) }
        }

        Spacer(Modifier.height(18.dp))
        ProjectLinkCard(
            onOpen = onOpenLink,
            modifier = Modifier.padding(horizontal = Gutter),
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.settings_footer, BuildConfig.VERSION_NAME),
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Gutter),
        )
        Spacer(Modifier.height(28.dp))
    }
}

/**
 * The current theme as a small piece of paper, beside its name.
 *
 * The little card follows the actual theme's surface and hero colours rather than drawing
 * a generic sample, so it changes the moment the theme does. Its border is what keeps the
 * white theme's paper distinguishable from the card it sits on.
 */
@Composable
private fun SettingsThemePreview(
    settings: AppSettings,
    themeName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val hero = heroColors()
    val heroBrush = remember(hero.top, hero.bottom) {
        Brush.linearGradient(listOf(hero.top, hero.bottom))
    }
    val paperShape = RoundedCornerShape(22.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(PanelShape)
            .background(scheme.surfaceContainerHigh)
            .hairline(PanelShape)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .size(width = 104.dp, height = 86.dp)
                .clip(paperShape)
                .background(scheme.surface)
                .hairline(paperShape)
                .padding(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(heroBrush)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.sample_days_number),
                        style = HeroNumberTextStyle.copy(fontSize = 28.sp, lineHeight = 28.sp),
                        color = hero.content,
                    )
                    Text(
                        text = stringResource(R.string.sample_days_left),
                        style = MaterialTheme.typography.labelSmall,
                        color = hero.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(scheme.surfaceContainerHigh),
            )
        }

        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_theme_current),
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = themeName,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(settings.preset.descriptionRes),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        ChevronIcon(
            pointsLeft = false,
            size = 18.dp,
            color = scheme.onSurfaceVariant,
        )
    }
}

/** One card of rows, with the name of what they have in common above it. */
@Composable
private fun SettingsGroup(
    label: String,
    content: @Composable () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.6.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = Gutter + 4.dp, top = 18.dp, bottom = 8.dp),
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Gutter)
            .hairline(CardShape),
        shape = CardShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        // The rows are stacked here rather than handed to the Surface: its content slot
        // lays its children out on top of one another.
        Column { content() }
    }
}

/** The gap between two rows, held clear of the icon tiles so the text column stays unbroken. */
@Composable
private fun SettingsDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 66.dp, end = 16.dp)
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

/**
 * One destination: a tinted square, its name, what the value currently is, and the way in.
 */
@Composable
private fun SettingsRow(
    label: String,
    onClick: () -> Unit,
    toneHue: Float,
    modifier: Modifier = Modifier,
    supporting: String? = null,
    trailing: String? = null,
    icon: @Composable (Color) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val tone = eventAccent(toneHue)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            // A floor rather than a fixed height: at a large system font the row has to grow
            // with its text instead of clipping it.
            .heightIn(min = 64.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(IconTileShape)
                .background(tone.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            icon(tone)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = scheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (supporting != null) {
                Spacer(Modifier.height(1.dp))
                Text(
                    text = supporting,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(4.dp))
        ChevronIcon(
            pointsLeft = false,
            size = 16.dp,
            color = scheme.onSurfaceVariant,
        )
    }
}

/**
 * Where the project lives: the mark, what it is, the address, and the way out.
 *
 * The address copies rather than opens, and the button beside it opens rather than copies —
 * the two things someone might want from a repository link, each given its own target
 * instead of one control guessing. The confirmation replaces the address in place for a
 * moment, because a snackbar would need a host this screen has none of, and the text it
 * replaces is the thing that was just copied anyway.
 */
@Composable
private fun ProjectLinkCard(onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val shaping = RoundedCornerShape(18.dp)
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val url = stringResource(R.string.about_link_url)

    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shaping)
            .background(scheme.surfaceContainerHigh)
            .border(1.dp, scheme.outlineVariant, shaping)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(IconTileShape)
                .background(scheme.inverseSurface),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = null,
                tint = scheme.inverseOnSurface,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.intro_github_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (copied) {
                    stringResource(R.string.intro_copied)
                } else {
                    url
                },
                style = MaterialTheme.typography.bodySmall,
                color = if (copied) scheme.primary else scheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable {
                        // The clipboard is written through a coroutine because the current
                        // API is suspending. The label is null because that is what the
                        // deprecated one-liner this replaced put on the clip — a label is
                        // only ever shown by clipboard inspectors, and changing it here
                        // would be a difference nobody asked for.
                        scope.launch {
                            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText(null, url)))
                        }
                        copied = true
                    }
                    .padding(vertical = 3.dp),
            )
        }

        Spacer(Modifier.width(10.dp))

        OutlinedButton(
            onClick = onOpen,
            shape = PillShape,
            border = BorderStroke(1.dp, scheme.outlineVariant),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Text(stringResource(R.string.intro_go))
        }
    }
}

/** The name each language is shown under, in that language rather than the current one. */
internal val AppLanguage.labelRes: Int
    get() = when (this) {
        AppLanguage.SYSTEM -> R.string.language_system
        AppLanguage.CHINESE -> R.string.language_chinese
        AppLanguage.ENGLISH -> R.string.language_english
    }
