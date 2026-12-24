package ch.klassomat.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

// Both sides follow the look of the Swiss 5-franc coin: a silver cupronickel disc with a raised
// rim, a beaded ring and matte relief. Kopf = Bildseite: Helvetia as a woman with long hair, a
// headband and a dress, face turned to the right, legend CONFOEDERATIO HELVETICA. Zahl = Wertseite
// («5 FR.» above the filled shield with the light Swiss cross, year «2026» below).
private val CoinBase = Color(0xFFC6CACD)
private val CoinRim = Color(0xFF838A91)
private val CoinLight = Color(0xFFF0F2F3)
private val CoinMid = Color(0xFFA3A9AE)
private val CoinInk = Color(0xFF4E545A)

/**
 * One side of the coin, drawn in the style of the 5-franc piece. Both sides share the same
 * silver disc, rim and beaded ring; only the relief in the middle differs.
 */
@Composable
internal fun CoinFace(heads: Boolean, diameter: Dp) {
    val measurer = rememberTextMeasurer()
    Box(
        modifier = Modifier.size(diameter).clip(CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(diameter)) {
            val s = size.minDimension
            val r = s / 2f
            val c = Offset(s / 2f, s / 2f)
            drawCircle(CoinBase)
            // Soft sheen towards the upper left, as on brushed metal.
            drawCircle(CoinLight.copy(alpha = 0.50f), radius = r * 0.62f, center = Offset(c.x - r * 0.22f, c.y - r * 0.26f))
            // Raised outer rim with a bright inner edge.
            drawCircle(CoinRim, radius = r * 0.962f, center = c, style = Stroke(width = s * 0.045f))
            drawCircle(CoinLight.copy(alpha = 0.85f), radius = r * 0.885f, center = c, style = Stroke(width = s * 0.012f))
            // Beaded ring (Perlkreis).
            val beads = 52
            val ring = r * 0.848f
            for (k in 0 until beads) {
                val a = Math.toRadians(k * 360.0 / beads)
                drawCircle(CoinRim, radius = s * 0.0115f, center = Offset(c.x + (cos(a) * ring).toFloat(), c.y + (sin(a) * ring).toFloat()))
            }
            if (heads) drawHelvetia(measurer, c, r) else drawValue(measurer, c, r)
        }
    }
}

/** Bildseite: legend in a semicircle above the bust of Helvetia, a woman with long hair. */
private fun DrawScope.drawHelvetia(measurer: TextMeasurer, c: Offset, r: Float) {
    arcText(measurer, "CONFOEDERATIO HELVETICA", c, r * 0.705f, 116f, 9.sp, FontWeight.SemiBold)
    val field = Path().apply {
        addOval(Rect(c.x - r * 0.80f, c.y - r * 0.80f, c.x + r * 0.80f, c.y + r * 0.80f))
    }
    clipPath(field) {
        // Long hair that flows from the head over the shoulders, with soft waves at the ends.
        val hair = Path().apply {
            moveTo(c.x - 0.52f * r, c.y + 0.64f * r)
            cubicTo(c.x - 0.68f * r, c.y + 0.36f * r, c.x - 0.64f * r, c.y - 0.10f * r, c.x - 0.46f * r, c.y - 0.36f * r)
            cubicTo(c.x - 0.30f * r, c.y - 0.60f * r, c.x + 0.10f * r, c.y - 0.66f * r, c.x + 0.34f * r, c.y - 0.42f * r)
            cubicTo(c.x + 0.50f * r, c.y - 0.26f * r, c.x + 0.48f * r, c.y - 0.02f * r, c.x + 0.44f * r, c.y + 0.22f * r)
            cubicTo(c.x + 0.42f * r, c.y + 0.38f * r, c.x + 0.54f * r, c.y + 0.46f * r, c.x + 0.48f * r, c.y + 0.66f * r)
            cubicTo(c.x + 0.34f * r, c.y + 0.56f * r, c.x + 0.24f * r, c.y + 0.50f * r, c.x + 0.12f * r, c.y + 0.52f * r)
            cubicTo(c.x - 0.10f * r, c.y + 0.50f * r, c.x - 0.34f * r, c.y + 0.58f * r, c.x - 0.52f * r, c.y + 0.64f * r)
            close()
        }
        // Dress with rounded shoulders and a soft neckline.
        val dress = Path().apply {
            moveTo(c.x - 0.68f * r, c.y + 0.92f * r)
            cubicTo(c.x - 0.66f * r, c.y + 0.62f * r, c.x - 0.50f * r, c.y + 0.42f * r, c.x - 0.22f * r, c.y + 0.34f * r)
            cubicTo(c.x - 0.06f * r, c.y + 0.44f * r, c.x + 0.10f * r, c.y + 0.44f * r, c.x + 0.26f * r, c.y + 0.34f * r)
            cubicTo(c.x + 0.52f * r, c.y + 0.42f * r, c.x + 0.66f * r, c.y + 0.62f * r, c.x + 0.68f * r, c.y + 0.92f * r)
            close()
        }
        translate(0.015f * r, 0.02f * r) {
            drawPath(hair, CoinInk)
            drawPath(dress, CoinInk)
        }
        drawPath(hair, CoinMid)
        drawPath(dress, CoinMid)
        // Slim neck between chin and neckline.
        val neck = Path().apply {
            moveTo(c.x - 0.10f * r, c.y + 0.18f * r)
            lineTo(c.x + 0.14f * r, c.y + 0.18f * r)
            lineTo(c.x + 0.20f * r, c.y + 0.46f * r)
            lineTo(c.x - 0.14f * r, c.y + 0.46f * r)
            close()
        }
        translate(0.012f * r, 0.018f * r) { drawPath(neck, CoinInk) }
        drawPath(neck, CoinLight)
        // Recessed opening in the hair, then the face turned to the right.
        drawOval(CoinInk, topLeft = Offset(c.x - 0.30f * r, c.y - 0.46f * r), size = Size(0.62f * r, 0.70f * r))
        drawOval(CoinBase, topLeft = Offset(c.x - 0.285f * r, c.y - 0.45f * r), size = Size(0.59f * r, 0.67f * r))
        val f = Offset(c.x + 0.02f * r, c.y - 0.10f * r)
        val face = Path().apply {
            moveTo(f.x - 0.20f * r, f.y - 0.02f * r)
            cubicTo(f.x - 0.22f * r, f.y - 0.24f * r, f.x - 0.04f * r, f.y - 0.34f * r, f.x + 0.10f * r, f.y - 0.30f * r)
            cubicTo(f.x + 0.20f * r, f.y - 0.27f * r, f.x + 0.23f * r, f.y - 0.14f * r, f.x + 0.21f * r, f.y - 0.05f * r)
            lineTo(f.x + 0.25f * r, f.y + 0.065f * r)
            lineTo(f.x + 0.195f * r, f.y + 0.10f * r)
            lineTo(f.x + 0.205f * r, f.y + 0.165f * r)
            lineTo(f.x + 0.165f * r, f.y + 0.205f * r)
            cubicTo(f.x + 0.18f * r, f.y + 0.32f * r, f.x + 0.05f * r, f.y + 0.39f * r, f.x - 0.06f * r, f.y + 0.35f * r)
            cubicTo(f.x - 0.19f * r, f.y + 0.30f * r, f.x - 0.24f * r, f.y + 0.10f * r, f.x - 0.20f * r, f.y - 0.02f * r)
            close()
        }
        translate(0.015f * r, 0.02f * r) { drawPath(face, CoinInk) }
        drawPath(face, CoinLight)
        // Facial features in relief: eyebrow, eye, nostril, lips and ear.
        drawArc(CoinInk, startAngle = 200f, sweepAngle = 110f, useCenter = false, topLeft = Offset(f.x + 0.03f * r, f.y - 0.20f * r), size = Size(0.15f * r, 0.09f * r), style = Stroke(width = 0.020f * r))
        drawOval(CoinInk, topLeft = Offset(f.x + 0.06f * r, f.y - 0.115f * r), size = Size(0.08f * r, 0.042f * r))
        drawLine(CoinInk, start = Offset(f.x + 0.18f * r, f.y - 0.075f * r), end = Offset(f.x + 0.245f * r, f.y - 0.10f * r), strokeWidth = 0.014f * r)
        drawCircle(CoinInk, radius = 0.011f * r, center = Offset(f.x + 0.195f * r, f.y + 0.09f * r))
        drawArc(CoinInk, startAngle = 20f, sweepAngle = 140f, useCenter = false, topLeft = Offset(f.x + 0.125f * r, f.y + 0.125f * r), size = Size(0.105f * r, 0.09f * r), style = Stroke(width = 0.016f * r))
        drawLine(CoinInk, start = Offset(f.x + 0.145f * r, f.y + 0.20f * r), end = Offset(f.x + 0.195f * r, f.y + 0.20f * r), strokeWidth = 0.020f * r)
        drawArc(CoinInk, startAngle = 100f, sweepAngle = 150f, useCenter = false, topLeft = Offset(f.x - 0.15f * r, f.y - 0.04f * r), size = Size(0.10f * r, 0.16f * r), style = Stroke(width = 0.018f * r))
        // Small earring below the ear.
        drawCircle(CoinLight, radius = 0.030f * r, center = Offset(c.x - 0.12f * r, c.y + 0.13f * r))
        drawCircle(CoinInk, radius = 0.030f * r, center = Offset(c.x - 0.12f * r, c.y + 0.13f * r), style = Stroke(width = 0.014f * r))
        // Front lock over the forehead and down the side.
        val lock = Path().apply {
            moveTo(c.x - 0.32f * r, c.y - 0.34f * r)
            cubicTo(c.x - 0.12f * r, c.y - 0.62f * r, c.x + 0.24f * r, c.y - 0.60f * r, c.x + 0.34f * r, c.y - 0.34f * r)
            cubicTo(c.x + 0.20f * r, c.y - 0.46f * r, c.x + 0.00f * r, c.y - 0.48f * r, c.x - 0.13f * r, c.y - 0.32f * r)
            cubicTo(c.x - 0.20f * r, c.y - 0.20f * r, c.x - 0.26f * r, c.y - 0.06f * r, c.x - 0.30f * r, c.y + 0.16f * r)
            cubicTo(c.x - 0.44f * r, c.y - 0.02f * r, c.x - 0.42f * r, c.y - 0.22f * r, c.x - 0.32f * r, c.y - 0.34f * r)
            close()
        }
        translate(0.012f * r, 0.018f * r) { drawPath(lock, CoinInk) }
        drawPath(lock, CoinMid)
        // Hair strands as fine relief lines.
        drawArc(CoinInk, startAngle = 115f, sweepAngle = 70f, useCenter = false, topLeft = Offset(c.x - 0.44f * r, c.y - 0.52f * r), size = Size(0.34f * r, 0.60f * r), style = Stroke(width = 0.014f * r))
        drawArc(CoinInk, startAngle = 55f, sweepAngle = 80f, useCenter = false, topLeft = Offset(c.x - 0.46f * r, c.y + 0.06f * r), size = Size(0.24f * r, 0.44f * r), style = Stroke(width = 0.014f * r))
        // Headband (diadem) across the hair.
        val band = Path().apply {
            moveTo(c.x - 0.38f * r, c.y - 0.24f * r)
            cubicTo(c.x - 0.28f * r, c.y - 0.52f * r, c.x + 0.08f * r, c.y - 0.62f * r, c.x + 0.32f * r, c.y - 0.42f * r)
            cubicTo(c.x + 0.10f * r, c.y - 0.53f * r, c.x - 0.22f * r, c.y - 0.44f * r, c.x - 0.36f * r, c.y - 0.19f * r)
            close()
        }
        translate(0.010f * r, 0.014f * r) { drawPath(band, CoinInk) }
        drawPath(band, CoinLight)
        drawPath(band, CoinInk, style = Stroke(width = 0.014f * r))
        // Necklace: small pendant dots along the neckline.
        drawArc(CoinInk, startAngle = 40f, sweepAngle = 100f, useCenter = false, topLeft = Offset(c.x - 0.16f * r, c.y + 0.30f * r), size = Size(0.34f * r, 0.24f * r), style = Stroke(width = 0.016f * r))
        drawCircle(CoinLight, radius = 0.026f * r, center = Offset(c.x + 0.01f * r, c.y + 0.44f * r))
        drawCircle(CoinInk, radius = 0.026f * r, center = Offset(c.x + 0.01f * r, c.y + 0.44f * r), style = Stroke(width = 0.013f * r))
        // Dress fold.
        drawLine(CoinInk, start = Offset(c.x - 0.14f * r, c.y + 0.70f * r), end = Offset(c.x, c.y + 0.80f * r), strokeWidth = 0.02f * r)
        drawLine(CoinInk, start = Offset(c.x + 0.14f * r, c.y + 0.70f * r), end = Offset(c.x, c.y + 0.80f * r), strokeWidth = 0.02f * r)
    }
}

/** Wertseite: «5 FR.» über dem Schild mit Schweizer Kreuz und das Jahr. */
private fun DrawScope.drawValue(measurer: TextMeasurer, c: Offset, r: Float) {
    val five = TextStyle(color = CoinRim, fontSize = (r * 0.34f).toSp(), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
    val m = measurer.measure("5 FR.", five)
    drawText(m, topLeft = Offset(c.x - m.size.width / 2f, c.y - 0.16f * r - m.size.height * 0.8f))
    val shield = Path().apply {
        moveTo(c.x - 0.22f * r, c.y + 0.04f * r)
        lineTo(c.x + 0.22f * r, c.y + 0.04f * r)
        lineTo(c.x + 0.20f * r, c.y + 0.36f * r)
        lineTo(c.x, c.y + 0.56f * r)
        lineTo(c.x - 0.20f * r, c.y + 0.36f * r)
        close()
    }
    drawPath(shield, CoinRim)
    drawRect(CoinLight, topLeft = Offset(c.x - 0.055f * r, c.y + 0.11f * r), size = Size(0.11f * r, 0.31f * r))
    drawRect(CoinLight, topLeft = Offset(c.x - 0.15f * r, c.y + 0.20f * r), size = Size(0.30f * r, 0.11f * r))
    val small = TextStyle(color = CoinRim, fontSize = (r * 0.12f).toSp(), fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
    val y = measurer.measure("2026", small)
    drawText(y, topLeft = Offset(c.x - y.size.width / 2f, c.y + 0.74f * r - y.size.height * 0.8f))
}

/** Draws [text] along an arc above the coin centre (letters rotate with the arc). */
private fun DrawScope.arcText(
    measurer: TextMeasurer,
    text: String,
    c: Offset,
    radius: Float,
    spanDeg: Float,
    size: TextUnit,
    weight: FontWeight,
) {
    val step = spanDeg / (text.length - 1)
    text.forEachIndexed { i, ch ->
        if (ch == ' ') return@forEachIndexed
        val deg = -spanDeg / 2f + step * i
        val a = Math.toRadians(deg.toDouble())
        val p = Offset(c.x + (sin(a) * radius).toFloat(), c.y - (cos(a) * radius).toFloat())
        val layout = measurer.measure(
            ch.toString(),
            TextStyle(color = CoinInk, fontSize = size, fontWeight = weight, fontFamily = FontFamily.SansSerif),
        )
        rotate(degrees = deg, pivot = p) {
            drawText(layout, topLeft = Offset(p.x - layout.size.width / 2f, p.y - layout.size.height / 2f))
        }
    }
}
