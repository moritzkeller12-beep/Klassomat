package ch.klassomat.app

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.withSave
import kotlin.math.cos
import kotlin.math.sin

// --- Glücksrad ---

val WheelColorNames = listOf("Rot", "Blau", "Grün", "Gelb", "Violett", "Türkis", "Rosa", "Orange")
val WheelSymbols = listOf("★", "♪", "?", "!", "♥", "☺", "✎", "⚑")

@Composable
internal fun WheelTool(model: AppModel) {
    val state = model.random.wheel
    val fields = model.data.wheel
    val c = MaterialTheme.colorScheme
    // Starts where the session clock is (a reopened wheel continues mid-spin) and runs the rest.
    val angle = remember { Animatable(state.angleNow()) }
    LaunchedEffect(state.spinning, state.target) {
        if (state.spinning) {
            angle.snapTo(state.angleNow())
            angle.animateTo(state.target, tween(state.remainingMs().toInt().coerceAtLeast(1), easing = FastOutSlowInEasing))
        } else {
            angle.snapTo(state.rotation)
        }
    }
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WheelCanvas(fields, angle.value, Modifier.fillMaxWidth().height(300.dp).clickable(enabled = !state.spinning) { state.spin(fields.size) })
            // The result is fixed when the spin starts, but it appears only after the wheel stops.
            val result = state.result.takeIf { !state.spinning }
            if (result != null && result in fields.indices) {
                val f = fields[result]
                Text(
                    listOf(f.symbol, f.label).filter { it.isNotEmpty() }.joinToString(" ").ifEmpty { WheelColorNames[f.color] },
                    fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                )
            } else {
                val hint = if (state.spinning) "Das Rad dreht…" else "Tippe auf das Rad oder drücke «Drehen»."
                Text(hint, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            PillButton("Drehen", { state.spin(fields.size) }, Modifier.fillMaxWidth(), enabled = !state.spinning && fields.size >= 2)
        }
    }

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 8.dp)) {
            fields.forEachIndexed { i, f ->
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).height(48.dp).clickable { editIndex = i }, verticalAlignment = Alignment.CenterVertically) {
                        ColorDot(GroupPalette[f.color], size = 16)
                        Spacer(Modifier.width(10.dp))
                        val text = listOf(f.symbol, f.label).filter { it.isNotEmpty() }.joinToString(" ")
                        Text(text.ifEmpty { WheelColorNames[f.color] }, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    }
                    IconButton(onClick = { model.moveWheelField(i, -1) }, enabled = i > 0, modifier = Modifier.size(48.dp)) { Icon(AppIcons.ArrowUpward, "Nach oben", Modifier.size(20.dp)) }
                    IconButton(onClick = { model.moveWheelField(i, 1) }, enabled = i < fields.lastIndex, modifier = Modifier.size(48.dp)) { Icon(AppIcons.ArrowDownward, "Nach unten", Modifier.size(20.dp)) }
                    IconButton(onClick = { model.removeWheelField(i) }, enabled = fields.size > 2, modifier = Modifier.size(48.dp)) { Icon(AppIcons.Delete, "Feld entfernen", Modifier.size(20.dp)) }
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                PillButton("Feld hinzufügen", { adding = true }, Modifier.fillMaxWidth(), tonal = true, enabled = fields.size < 12)
            }
        }
    }

    val idx = editIndex
    if (idx != null && idx in fields.indices) {
        WheelFieldDialog(fields[idx], onDismiss = { editIndex = null }) { field -> model.updateWheelField(idx, field); editIndex = null }
    }
    if (adding) {
        WheelFieldDialog(WheelField("", "", fields.size % WHEEL_COLOR_COUNT), onDismiss = { adding = false }) { field -> model.addWheelField(field); adding = false }
    }
}

@Composable
private fun WheelCanvas(fields: List<WheelField>, rotation: Float, modifier: Modifier = Modifier) {
    val count = fields.size
    val pointerColor = MaterialTheme.colorScheme.onSurface
    val outlineColor = MaterialTheme.colorScheme.outline
    Canvas(modifier) {
        val radius = size.minDimension * 0.45f
        val center = Offset(size.width / 2f, size.height / 2f)
        val seg = 360f / maxOf(1, count)
        // Pointer at the top.
        val path = Path().apply {
            moveTo(center.x, center.y - radius - 12.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y - radius + 8.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y - radius + 8.dp.toPx())
            close()
        }
        drawPath(path, pointerColor)
        fields.forEachIndexed { i, f ->
            val start = -90f + i * seg + rotation
            drawArc(GroupPalette[f.color], start, seg, true, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2))
            drawArc(Color.White.copy(alpha = 0.7f), start, seg, true, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2), style = Stroke(1.5.dp.toPx()))
            val text = listOf(f.symbol, f.label).filter { it.isNotEmpty() }.joinToString(" ")
            if (text.isNotEmpty() && seg >= 11f) {
                val mid = Math.toRadians((start + seg / 2).toDouble())
                val tx = center.x + cos(mid).toFloat() * radius * 0.64f
                val ty = center.y + sin(mid).toFloat() * radius * 0.64f
                val textPx = 15.sp.toPx()
                val dy = 5.dp.toPx()
                drawContext.canvas.nativeCanvas.apply {
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (f.color == 3) WheelYellowInk.toArgb() else Color.White.toArgb()
                        textSize = textPx
                        textAlign = Paint.Align.CENTER
                        typeface = Typeface.DEFAULT_BOLD
                    }
                    val tilt = start + seg / 2 + 90f
                    withSave {
                        rotate(if (cos(mid) < 0f) tilt + 180f else tilt, tx, ty)
                        drawText(text.take(14), tx, ty + (if (cos(mid) < 0f) -dy else dy), paint)
                    }
                }
            }
        }
        drawCircle(Color.White, radius * 0.13f, center)
        drawCircle(outlineColor, radius * 0.13f, center, style = Stroke(2.dp.toPx()))
    }
}

@Composable
private fun WheelFieldDialog(initial: WheelField, onDismiss: () -> Unit, onSave: (WheelField) -> Unit) {
    var label by rememberSaveable { mutableStateOf(initial.label) }
    var symbol by rememberSaveable { mutableStateOf(initial.symbol) }
    var color by rememberSaveable { mutableIntStateOf(initial.color) }
    DialogFrame(onDismiss) {
        Text("Feld bearbeiten", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(label, { label = it.take(24) }, Modifier.fillMaxWidth(), label = { Text("Text (freiwillig)") }, singleLine = true)
        Text("Symbol (freiwillig)", style = MaterialTheme.typography.titleMedium)
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            WheelSymbols.forEach { s ->
                val sel = symbol == s
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant).clickable { symbol = if (sel) "" else s },
                    contentAlignment = Alignment.Center,
                ) { Text(s, fontSize = 21.sp, color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface) }
            }
        }
        Text("Farbe", style = MaterialTheme.typography.titleMedium)
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            GroupPalette.forEachIndexed { i, col ->
                ColorSwatch(col, color == i, { color = i }, "Farbe ${WheelColorNames[i]}")
            }
        }
        Text("Text und Symbol sind freiwillig; ein Feld kann auch nur ein Symbol oder nur seine Farbe zeigen.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DialogActions("Speichern", { onSave(WheelField(label.trim(), symbol, color)) }, onDismiss)
    }
}
