package ch.klassomat.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Simple line glyph per tool, drawn with a few shapes (no icon library). */
@Composable
internal fun ToolGlyph(tool: RandomTool, color: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = 2.dp.toPx()
        val stroke = Stroke(width = w, cap = StrokeCap.Round)
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.40f
        when (tool) {
            // Glücksrad: circle with four spokes and a hub.
            RandomTool.Wheel -> {
                drawCircle(color, radius = r, center = Offset(cx, cy), style = stroke)
                for (k in 0 until 4) {
                    val a = Math.toRadians((k * 45).toDouble())
                    val dx = (Math.cos(a) * r).toFloat()
                    val dy = (Math.sin(a) * r).toFloat()
                    drawLine(color, Offset(cx - dx, cy - dy), Offset(cx + dx, cy + dy), strokeWidth = w, cap = StrokeCap.Round)
                }
                drawCircle(color, radius = w, center = Offset(cx, cy))
            }
            // Würfel: rounded square with three pips.
            RandomTool.Dice -> {
                val s = size.minDimension * 0.40f
                drawRoundRect(color, Offset(cx - s, cy - s), Size(s * 2, s * 2), CornerRadius(4.dp.toPx()), style = stroke)
                val d = s * 0.45f
                drawCircle(color, radius = w * 0.8f, center = Offset(cx - d, cy - s * 0.35f))
                drawCircle(color, radius = w * 0.8f, center = Offset(cx, cy))
                drawCircle(color, radius = w * 0.8f, center = Offset(cx + d, cy + s * 0.35f))
            }
            // Zufallszahl: hash sign.
            RandomTool.Number -> {
                val s = r
                drawLine(color, Offset(cx - s * 0.45f, cy - s), Offset(cx - s * 0.75f, cy + s), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + s * 0.45f, cy - s), Offset(cx + s * 0.15f, cy + s), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - s, cy - s * 0.3f), Offset(cx + s, cy - s * 0.3f), strokeWidth = w, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - s, cy + s * 0.3f), Offset(cx + s, cy + s * 0.3f), strokeWidth = w, cap = StrokeCap.Round)
            }
            // Bingo: grid with two marked cells.
            RandomTool.Bingo -> {
                val s = size.minDimension * 0.40f
                drawRoundRect(color, Offset(cx - s, cy - s), Size(s * 2, s * 2), CornerRadius(3.dp.toPx()), style = stroke)
                drawLine(color, Offset(cx - s, cy), Offset(cx + s, cy), strokeWidth = w * 0.8f, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy - s), Offset(cx, cy + s), strokeWidth = w * 0.8f, cap = StrokeCap.Round)
                drawCircle(color, radius = w * 0.9f, center = Offset(cx - s * 0.5f, cy - s * 0.5f))
                drawCircle(color, radius = w * 0.9f, center = Offset(cx + s * 0.5f, cy + s * 0.5f))
            }
            // Münzwurf: coin with an inner ring and a small notch.
            RandomTool.Coin -> {
                drawCircle(color, radius = r, center = Offset(cx, cy), style = stroke)
                drawCircle(color, radius = r * 0.45f, center = Offset(cx, cy))
                val p = Path().apply {
                    moveTo(cx, cy - r * 0.62f)
                    relativeLineTo(0.16f * r, 0.32f * r)
                    relativeLineTo(0.36f * r, 0.06f * r)
                }
                drawPath(p, color, style = stroke)
            }
        }
    }
}
