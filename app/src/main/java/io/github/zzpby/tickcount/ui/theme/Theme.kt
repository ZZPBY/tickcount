package io.github.zzpby.tickcount.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import io.github.zzpby.tickcount.data.AppSettings
import io.github.zzpby.tickcount.data.SettingsStore

/**
 * Material 3 theme, built from whichever hue the user chose.
 *
 * Deliberately without `dynamicColor`: the point of the appearance setting is that
 * the palette is something the user picked, and colours taken from the wallpaper
 * are precisely the ones they cannot pick. The Android 12+ branch that used to
 * read them is gone, along with the hand-written indigo fallback it sat beside —
 * every scheme now comes out of [schemeFor].
 *
 * [settings] is nullable so that a screen which only wants the app's colours — the
 * widget picker, say — can write `TickCountTheme { }` and have the stored choice
 * read for it. A default argument cannot do that, because reading it needs
 * `remember`, and a default argument is not a composable scope.
 */
@Composable
fun TickCountTheme(
    settings: AppSettings? = null,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val resolved = settings ?: remember(context) { SettingsStore(context).load() }
    val colorScheme = remember(resolved) { schemeFor(resolved) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TickCountTypography,
        content = content,
    )
}

/**
 * True when the scheme in force is a dark one, decided from the scheme rather than
 * from the settings.
 *
 * Callers that colour something by hand — an event's own hue, which needs a
 * different lightness on each side — then work the same whichever way the theme
 * was chosen, and without having to be handed the settings.
 */
@Composable
fun isDarkScheme(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

/**
 * The four colours of the one large card on a screen.
 *
 * Light themes use the accent itself as the page, dark themes use its container:
 * a light theme's primary is dark enough to carry white text, while a dark theme's
 * primary is a light accent that would be too loud as a whole card. Both sides end
 * up with the same structure without the caller having to know which theme is on.
 */
data class HeroColors(
    val top: Color,
    val bottom: Color,
    val content: Color,
    val soft: Color,
    val outline: Color,
)

@Composable
fun heroColors(): HeroColors {
    val scheme = MaterialTheme.colorScheme
    val dark = isDarkScheme()
    val top = if (dark) scheme.primaryContainer else scheme.primary
    val content = if (dark) scheme.onPrimaryContainer else scheme.onPrimary
    return remember(top, content) {
        HeroColors(
            top = top,
            bottom = lerp(top, Color.Black, 0.14f),
            content = content,
            soft = content.copy(alpha = 0.72f),
            outline = content.copy(alpha = 0.18f),
        )
    }
}
