package io.github.zzpby.tickcount.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.zzpby.tickcount.R
import io.github.zzpby.tickcount.ui.theme.HeroNumberTextStyle
import io.github.zzpby.tickcount.ui.theme.hairline

/**
 * The first-run illustration: a little paper calendar with its rings, a soft
 * orbit and two labels, all drawn in the theme's own colours.
 *
 * It is decorative and hidden from semantics; the text beside it says what it
 * means. The composition is deliberately fixed-size: it is a drawing, not a
 * piece of information that has to scale with the system font.
 */
@Composable
fun CountdownEmptyIllustration(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .clearAndSetSemantics { },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke = 1.dp.toPx()

            drawRoundRect(
                color = scheme.primaryContainer.copy(alpha = 0.62f),
                topLeft = Offset(w * 0.05f, h * 0.09f),
                size = Size(w * 0.90f, h * 0.80f),
                cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            )
            drawOval(
                color = scheme.primary.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.05f, h * 0.20f),
                size = Size(w * 0.90f, h * 0.60f),
                style = Stroke(
                    width = stroke,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f, 7f)),
                ),
            )

            // Two small hand-drawn crosses and two dots, the same vocabulary as the
            // rest of the app's icons.
            val star = w * 0.014f
            listOf(
                Offset(w * 0.17f, h * 0.24f),
                Offset(w * 0.83f, h * 0.62f),
            ).forEach { at ->
                drawLine(scheme.primary.copy(alpha = 0.6f), at.copy(y = at.y - star), at.copy(y = at.y + star), stroke, StrokeCap.Round)
                drawLine(scheme.primary.copy(alpha = 0.6f), at.copy(x = at.x - star), at.copy(x = at.x + star), stroke, StrokeCap.Round)
            }
            drawCircle(scheme.primary.copy(alpha = 0.16f), radius = w * 0.012f, center = Offset(w * 0.86f, h * 0.22f))
            drawCircle(scheme.primary.copy(alpha = 0.13f), radius = w * 0.017f, center = Offset(w * 0.14f, h * 0.70f))
        }

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-4).dp)
                .width(158.dp)
                .height(166.dp)
                .graphicsLayer(rotationZ = -5f)
                .shadow(16.dp, RoundedCornerShape(26.dp), clip = false)
                .clip(RoundedCornerShape(26.dp))
                .background(scheme.surfaceContainerHigh),
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(scheme.primary)
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(7.dp).background(scheme.surfaceContainerHigh, CircleShape))
                    Box(Modifier.size(7.dp).background(scheme.surfaceContainerHigh, CircleShape))
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = "5",
                        style = HeroNumberTextStyle.copy(fontSize = 68.sp, lineHeight = 62.sp),
                        color = scheme.onSurface,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.sample_days_left),
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(9.dp))
                    Box(
                        Modifier
                            .width(56.dp)
                            .height(3.dp)
                            .background(scheme.outlineVariant, CircleShape)
                    )
                }
            }
        }

        ArtTag(
            text = stringResource(R.string.empty_art_tag_two),
            withCheck = true,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 18.dp, y = (-10).dp)
                .graphicsLayer(rotationZ = -8f),
        )
        ArtTag(
            text = stringResource(R.string.empty_art_tag_one),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = (-14).dp, y = (-2).dp)
                .graphicsLayer(rotationZ = 6f),
        )
    }
}

@Composable
private fun ArtTag(
    text: String,
    modifier: Modifier = Modifier,
    withCheck: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    Row(
        modifier = modifier
            .shadow(10.dp, shape, clip = false)
            .clip(shape)
            .background(scheme.surfaceContainerHigh)
            .hairline(shape, scheme.outlineVariant)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (withCheck) {
            CheckIcon(size = 13.dp, color = scheme.primary)
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = scheme.onSurfaceVariant,
        )
    }
}
