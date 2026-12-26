package io.github.zzpby.tickcount.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The second half of the hand-drawn icon set: the marks the redesigned screens
 * needed beyond the original navigation and settings rows.
 *
 * Same rule as the rest of the app: line drawings on one stroke width, filling
 * whatever canvas the caller gives them, so no icon artifact has to be shipped.
 */

@Composable
fun HouseIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        val path = Path().apply {
            moveTo(w * 0.14f, h * 0.47f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.47f)
            moveTo(w * 0.23f, h * 0.42f)
            lineTo(w * 0.23f, h * 0.85f)
            lineTo(w * 0.77f, h * 0.85f)
            lineTo(w * 0.77f, h * 0.42f)
        }
        drawPath(path, color, style = stroke)
        drawLine(
            color = color,
            start = Offset(w * 0.44f, h * 0.85f),
            end = Offset(w * 0.44f, h * 0.61f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(w * 0.56f, h * 0.85f),
            end = Offset(w * 0.56f, h * 0.61f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun ArrowUpRightIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawLine(color, Offset(w * 0.28f, h * 0.72f), Offset(w * 0.72f, h * 0.28f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.38f, h * 0.28f), Offset(w * 0.72f, h * 0.28f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.72f, h * 0.28f), Offset(w * 0.72f, h * 0.62f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun PinIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        val head = Path().apply {
            moveTo(w * 0.35f, h * 0.15f)
            lineTo(w * 0.65f, h * 0.15f)
            lineTo(w * 0.58f, h * 0.45f)
            lineTo(w * 0.73f, h * 0.57f)
            lineTo(w * 0.27f, h * 0.57f)
            lineTo(w * 0.42f, h * 0.45f)
            close()
        }
        drawPath(head, color, style = stroke)
        drawLine(color, Offset(w * 0.5f, h * 0.57f), Offset(w * 0.5f, h * 0.87f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun EditIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        val body = Path().apply {
            moveTo(w * 0.22f, h * 0.78f)
            lineTo(w * 0.30f, h * 0.58f)
            lineTo(w * 0.68f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.32f)
            lineTo(w * 0.42f, h * 0.72f)
            close()
        }
        drawPath(body, color, style = stroke)
        drawLine(color, Offset(w * 0.58f, h * 0.28f), Offset(w * 0.72f, h * 0.42f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun MoreIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val r = w * 0.075f
        listOf(0.25f, 0.5f, 0.75f).forEach { x ->
            drawCircle(color, radius = r, center = Offset(w * x, h * 0.5f))
        }
    }
}

@Composable
fun ClockIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawCircle(color, radius = w * 0.38f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        drawLine(color, Offset(w * 0.5f, h * 0.30f), Offset(w * 0.5f, h * 0.52f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.52f), Offset(w * 0.65f, h * 0.61f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun RepeatIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        // Top arrow going right.
        drawLine(color, Offset(w * 0.18f, h * 0.36f), Offset(w * 0.80f, h * 0.36f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.80f, h * 0.36f), Offset(w * 0.64f, h * 0.21f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.80f, h * 0.36f), Offset(w * 0.64f, h * 0.51f), stroke.width, StrokeCap.Round)
        // Bottom arrow going left.
        drawLine(color, Offset(w * 0.82f, h * 0.64f), Offset(w * 0.20f, h * 0.64f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.20f, h * 0.64f), Offset(w * 0.36f, h * 0.49f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.20f, h * 0.64f), Offset(w * 0.36f, h * 0.79f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun MoonIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        val path = Path().apply {
            moveTo(w * 0.66f, h * 0.14f)
            cubicTo(w * 0.36f, h * 0.20f, w * 0.20f, h * 0.50f, w * 0.30f, h * 0.72f)
            cubicTo(w * 0.42f, h * 0.96f, w * 0.72f, h * 0.92f, w * 0.84f, h * 0.66f)
            cubicTo(w * 0.64f, h * 0.72f, w * 0.48f, h * 0.58f, w * 0.48f, h * 0.42f)
            cubicTo(w * 0.48f, h * 0.30f, w * 0.58f, h * 0.20f, w * 0.66f, h * 0.14f)
            close()
        }
        drawPath(path, color, style = stroke)
    }
}

@Composable
fun CheckIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawLine(color, Offset(w * 0.18f, h * 0.52f), Offset(w * 0.42f, h * 0.76f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.76f), Offset(w * 0.84f, h * 0.26f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun ChevronDownIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawLine(color, Offset(w * 0.20f, h * 0.36f), Offset(w * 0.50f, h * 0.66f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.80f, h * 0.36f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun DownloadIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawLine(color, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.5f, h * 0.64f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.30f, h * 0.45f), Offset(w * 0.5f, h * 0.65f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.70f, h * 0.45f), Offset(w * 0.5f, h * 0.65f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.82f, h * 0.84f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun UploadIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawLine(color, Offset(w * 0.5f, h * 0.66f), Offset(w * 0.5f, h * 0.18f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.30f, h * 0.37f), Offset(w * 0.5f, h * 0.17f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.70f, h * 0.37f), Offset(w * 0.5f, h * 0.17f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.82f, h * 0.84f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun LockIcon(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = lineStroke(w)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.43f),
            size = Size(w * 0.60f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
            style = stroke,
        )
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.32f, h * 0.14f),
            size = Size(w * 0.36f, h * 0.56f),
            style = stroke,
        )
        drawCircle(color, radius = w * 0.035f, center = Offset(w * 0.50f, h * 0.63f))
    }
}

private fun lineStroke(width: Float): Stroke =
    Stroke(width = width * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
