package com.kevinho.iosck.ui

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.min

enum class CameraGlyphName {
    FLASH_AUTO,
    DEPTH,
    LIVE_AUTO,
    TIMER,
    EXPOSURE,
    STYLES,
    ASPECT,
    NIGHT,
    GRID,
    LEVEL,
    EFFECTS,
    MORE,
    FLIP,
}

/** Minimal custom vector line-art used instead of emoji or copied platform icon assets. */
@Composable
fun CameraGlyph(
    name: CameraGlyphName,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val unit = min(size.width, size.height) / 36f
        val stroke = 1.8f * unit
        fun point(x: Float, y: Float) = Offset(x * size.width / 36f, y * size.height / 36f)
        fun line(x1: Float, y1: Float, x2: Float, y2: Float, weight: Float = stroke) {
            drawLine(tint, point(x1, y1), point(x2, y2), weight, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
        fun ring(x: Float, y: Float, radius: Float, weight: Float = stroke) {
            drawCircle(tint, radius * unit, point(x, y), style = Stroke(weight))
        }
        fun dot(x: Float, y: Float, radius: Float = 1.25f) {
            drawCircle(tint, radius * unit, point(x, y))
        }
        fun path(points: List<Pair<Float, Float>>, close: Boolean = false, fill: Boolean = false, weight: Float = stroke) {
            val shape = Path().apply {
                points.forEachIndexed { index, pair ->
                    val p = point(pair.first, pair.second)
                    if (index == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                if (close) close()
            }
            if (fill) drawPath(shape, tint) else drawPath(shape, tint, style = Stroke(weight, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
        }

        when (name) {
            CameraGlyphName.FLASH_AUTO -> {
                path(listOf(18f to 2f, 8f to 18f, 15f to 18f, 12f to 32f, 27f to 13f, 19f to 13f, 22f to 2f), close = true, fill = true)
                ring(27f, 26f, 6f, 1.5f * unit)
                line(24.3f, 28.5f, 27f, 23.4f, 1.15f * unit)
                line(27f, 23.4f, 29.7f, 28.5f, 1.15f * unit)
                line(25.4f, 26.7f, 28.6f, 26.7f, 1.05f * unit)
            }
            CameraGlyphName.DEPTH -> {
                ring(18f, 18f, 3.4f, 1.6f * unit)
                ring(18f, 7.5f, 5.2f, 1.5f * unit)
                ring(28.5f, 18f, 5.2f, 1.5f * unit)
                ring(18f, 28.5f, 5.2f, 1.5f * unit)
                ring(7.5f, 18f, 5.2f, 1.5f * unit)
                line(8f, 28f, 28f, 8f, 1.35f * unit)
            }
            CameraGlyphName.LIVE_AUTO -> {
                ring(16f, 17f, 12f, 1.6f * unit)
                ring(16f, 17f, 8f, 1.45f * unit)
                ring(16f, 17f, 3.5f, 1.4f * unit)
                ring(27f, 27f, 6f, 1.4f * unit)
                line(24.2f, 29.5f, 27f, 24.2f, 1.05f * unit)
                line(27f, 24.2f, 29.8f, 29.5f, 1.05f * unit)
                line(25.5f, 27.7f, 28.5f, 27.7f, 1f * unit)
            }
            CameraGlyphName.TIMER -> {
                ring(17f, 19f, 12f, 1.8f * unit)
                line(17f, 19f, 17f, 12f)
                line(17f, 19f, 23f, 22f)
                line(13f, 3.5f, 21f, 3.5f)
                line(17f, 4f, 17f, 7f)
                path(listOf(28f to 9f, 31f to 9f, 31f to 12f), weight = 1.6f * unit)
            }
            CameraGlyphName.EXPOSURE -> {
                line(18f, 5f, 18f, 20f, 2f * unit)
                line(10.5f, 12.5f, 25.5f, 12.5f, 2f * unit)
                line(11f, 27f, 25f, 27f, 2f * unit)
            }
            CameraGlyphName.STYLES -> {
                for (row in 0..4) for (column in 0..4) {
                    val radius = if (row == 2 && column == 2) 1.9f else 1.35f
                    dot(8f + column * 5f, 8f + row * 5f, radius)
                }
                line(6f, 31f, 30f, 31f, 1.2f * unit)
            }
            CameraGlyphName.ASPECT -> {
                line(6f, 13f, 6f, 7f); line(6f, 7f, 13f, 7f)
                line(23f, 7f, 30f, 7f); line(30f, 7f, 30f, 13f)
                line(6f, 23f, 6f, 29f); line(6f, 29f, 13f, 29f)
                line(23f, 29f, 30f, 29f); line(30f, 29f, 30f, 23f)
                line(13f, 18f, 23f, 18f, 1.3f * unit)
                line(13f, 21f, 23f, 21f, 1.3f * unit)
            }
            CameraGlyphName.NIGHT -> {
                path(listOf(23f to 5f, 20f to 5f, 15f to 7f, 12f to 12f, 12f to 18f, 15f to 23f, 20f to 26f, 26f to 26f, 31f to 22f, 27f to 22f, 23f to 19f, 21f to 14f, 21f to 9f, 23f to 5f), close = true, fill = true)
                dot(9f, 11f, 1f)
                dot(6f, 22f, 1.1f)
                dot(29f, 7f, 1f)
            }
            CameraGlyphName.GRID -> {
                line(12f, 4f, 12f, 32f, 2f * unit)
                line(24f, 4f, 24f, 32f, 2f * unit)
                line(4f, 12f, 32f, 12f, 2f * unit)
                line(4f, 24f, 32f, 24f, 2f * unit)
            }
            CameraGlyphName.LEVEL -> {
                ring(18f, 18f, 10.5f, 1.9f * unit)
                line(2f, 18f, 34f, 18f, 2f * unit)
                line(5f, 14.5f, 5f, 21.5f, 1.4f * unit)
                line(31f, 14.5f, 31f, 21.5f, 1.4f * unit)
            }
            CameraGlyphName.EFFECTS -> {
                path(listOf(25f to 5f, 20f to 5f, 16f to 7f, 14f to 12f, 12f to 26f, 10f to 31f), weight = 2.2f * unit)
                path(listOf(8f to 15f, 23f to 15f), weight = 1.8f * unit)
                path(listOf(7f to 21f, 19f to 21f), weight = 1.8f * unit)
            }
            CameraGlyphName.MORE -> {
                for (row in 0..2) for (column in 0..2) dot(8f + column * 10f, 8f + row * 10f, 1.7f)
            }
            CameraGlyphName.FLIP -> {
                path(listOf(29f to 12f, 26f to 7f, 20f to 4f, 13f to 5f, 8f to 10f, 6f to 15f), weight = 2f * unit)
                path(listOf(6f to 15f, 6f to 9f, 1f to 13f), weight = 2f * unit)
                path(listOf(7f to 24f, 10f to 29f, 16f to 32f, 23f to 31f, 28f to 26f, 30f to 21f), weight = 2f * unit)
                path(listOf(30f to 21f, 30f to 27f, 35f to 23f), weight = 2f * unit)
            }
        }
    }
}

@Composable
fun GalleryThumbnail(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(Color(0xFF262C36))
        drawRect(Color(0xFF536879), topLeft = Offset(0f, h * 0.04f), size = androidx.compose.ui.geometry.Size(w, h * 0.34f))
        drawRect(Color(0xFFD2B486), topLeft = Offset(0f, h * 0.55f), size = androidx.compose.ui.geometry.Size(w, h * 0.45f))
        drawLine(Color(0xFF4C4540), Offset(0f, h * 0.56f), Offset(w, h * 0.43f), h * 0.07f)
        for (row in 0..3) for (column in 0..5) {
            val left = w * (0.08f + column * 0.145f)
            val top = h * (0.21f + row * 0.105f)
            drawRoundRect(
                color = if ((row + column) % 3 == 0) Color(0xFFE4DED2) else Color(0xFFB9C1C5),
                topLeft = Offset(left, top),
                size = androidx.compose.ui.geometry.Size(w * 0.105f, h * 0.07f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.018f),
            )
        }
    }
}
