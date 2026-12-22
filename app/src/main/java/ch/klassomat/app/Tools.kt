package ch.klassomat.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import android.graphics.Paint
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import androidx.core.graphics.withSave
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

const val SPIN_MS = 3800

// --- Overview and open tool frame ---

@Composable
fun RandomTab(model: AppModel) {
    val tool = model.random.tool
    BackHandler(enabled = tool != null) { model.random.closeTool() }
    // The wheel keeps spinning on the session clock even while its tool or tab is closed.
    val wheel = model.random.wheel
    LaunchedEffect(wheel.spinning) {
        while (wheel.spinning) {
            wheel.finishIfDue()
            if (wheel.spinning) delay(wheel.remainingMs().coerceAtLeast(1L))
        }
    }
    AnimatedContent(
        targetState = tool,
        transitionSpec = {
            if (targetState != null) {
                (fadeIn(tween(200)) + slideInHorizontally(tween(230)) { it / 8 }) togetherWith fadeOut(tween(120))
            } else {
                (fadeIn(tween(200)) + slideInHorizontally(tween(230)) { -it / 12 }) togetherWith
                    (fadeOut(tween(120)) + slideOutHorizontally(tween(200)) { it / 8 })
            }
        },
        label = "randomTool",
    ) { open ->
        if (open == null) {
            ScreenColumn {
                ScreenTitle("Zufall")
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        RandomTool.entries.chunked(columns).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { t ->
                                    AppCard(Modifier.weight(1f), onClick = { model.random.openTool(t) }) {
                                        Column(Modifier.fillMaxWidth().padding(vertical = 22.dp, horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            ToolGlyph(t, MaterialTheme.colorScheme.primary)
                                            Text(t.title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.fillMaxWidth().widthIn(max = MAX_CONTENT_WIDTH)) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { model.random.closeTool() }) { Icon(AppIcons.ArrowBack, "Zurück", Modifier.size(24.dp)) }
                        Text(open.title, style = MaterialTheme.typography.titleLarge)
                    }
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        when (open) {
                            RandomTool.Wheel -> WheelTool(model)
                            RandomTool.Dice -> DiceTool(model)
                            RandomTool.Number -> NumberTool(model)
                            RandomTool.Bingo -> BingoTool(model)
                            RandomTool.Coin -> CoinTool(model)
                        }
                    }
                }
            }
        }
    }
}

// --- Glücksrad ---

val WheelColors = GroupPalette
val WheelColorNames = listOf("Rot", "Blau", "Grün", "Gelb", "Violett", "Türkis", "Rosa", "Orange")
val WheelSymbols = listOf("★", "♪", "?", "!", "♥", "☺", "✎", "⚑")

@Composable
private fun WheelTool(model: AppModel) {
    val state = model.random.wheel
    val fields = model.data.wheel
    val c = MaterialTheme.colorScheme
    val rotation by animateFloatAsState(
        targetValue = if (state.spinning) state.target else state.rotation,
        animationSpec = tween(if (state.spinning) SPIN_MS else 0, easing = FastOutSlowInEasing),
        label = "wheel",
    )
    var editIndex by remember { mutableStateOf<Int?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            WheelCanvas(fields, rotation, Modifier.fillMaxWidth().height(300.dp).clickable(enabled = !state.spinning) { state.spin(fields.size) })
            val result = state.result
            if (result != null && result in fields.indices) {
                val f = fields[result]
                Text(
                    listOf(f.symbol, f.label).filter { it.isNotEmpty() }.joinToString(" ").ifEmpty { WheelColorNames[f.color] },
                    fontSize = 30.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                )
            } else {
                Text("Tippe auf das Rad oder drücke «Drehen».", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            PillButton("Drehen", { state.spin(fields.size) }, Modifier.fillMaxWidth(), enabled = !state.spinning && fields.size >= 2)
        }
    }

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(vertical = 8.dp)) {
            fields.forEachIndexed { i, f ->
                Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f).height(48.dp).clickable { editIndex = i }, verticalAlignment = Alignment.CenterVertically) {
                        ColorDot(WheelColors[f.color], size = 16)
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
        val path = androidx.compose.ui.graphics.Path().apply {
            moveTo(center.x, center.y - radius - 12.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y - radius + 8.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y - radius + 8.dp.toPx())
            close()
        }
        drawPath(path, pointerColor)
        fields.forEachIndexed { i, f ->
            val start = -90f + i * seg + rotation
            drawArc(WheelColors[f.color], start, seg, true, Offset(center.x - radius, center.y - radius), Size(radius * 2, radius * 2))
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
                        color = if (f.color == 3) "#2B2100".toColorInt() else android.graphics.Color.WHITE
                        textSize = textPx
                        textAlign = Paint.Align.CENTER
                        typeface = android.graphics.Typeface.DEFAULT_BOLD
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
            WheelColors.forEachIndexed { i, col ->
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(col).border(if (color == i) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        .semantics { contentDescription = "Farbe ${WheelColorNames[i]}" }
                        .clickable { color = i },
                    contentAlignment = Alignment.Center,
                ) { if (color == i) Icon(AppIcons.Check, null, Modifier.size(20.dp), tint = Color.White) }
            }
        }
        Text("Text und Symbol sind freiwillig; ein Feld kann auch nur ein Symbol oder nur seine Farbe zeigen.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        DialogActions("Speichern", { onSave(WheelField(label.trim(), symbol, color)) }, onDismiss)
    }
}

// --- Würfel ---

/** Pips of each face in a 3 x 3 grid: column, row (0 until 2). */
private val PIPS = listOf(
    listOf(1 to 1),
    listOf(0 to 0, 2 to 2),
    listOf(0 to 0, 1 to 1, 2 to 2),
    listOf(0 to 0, 2 to 0, 0 to 2, 2 to 2),
    listOf(0 to 0, 2 to 0, 1 to 1, 0 to 2, 2 to 2),
    listOf(0 to 0, 2 to 0, 0 to 1, 2 to 1, 0 to 2, 2 to 2),
)

/**
 * Würfel: one to six classic dice. Tap the dice or the button to roll. The faces are chosen
 * before the short roll animation starts; the animation cannot change them and runs only once
 * per roll (not again when the tool is opened again).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiceTool(model: AppModel) {
    val s = model.random.dice
    val c = MaterialTheme.colorScheme
    // Run counter already shown when this tool was opened; a new composition must not replay a roll.
    var seenRun by remember { mutableIntStateOf(s.run) }
    // Faces shown while the roll animation runs.
    var rolling by remember { mutableStateOf(false) }
    var faces by remember { mutableStateOf(emptyList<Int>()) }
    val pop = remember { Animatable(1f) }

    LaunchedEffect(s.run) {
        if (s.run == seenRun) return@LaunchedEffect
        seenRun = s.run
        rolling = true
        pop.snapTo(0.86f)
        repeat(7) {
            faces = rollFaces(s.count)
            delay(65)
        }
        rolling = false
        pop.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 520f))
    }

    val dice = if (rolling) faces.takeIf { it.size == s.count } ?: s.dice else s.dice

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = { if (!rolling) s.roll() },
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth().graphicsLayer {
                        scaleX = pop.value
                        scaleY = pop.value
                    },
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val side: Dp = when {
                        s.count <= 3 -> 76.dp
                        s.count <= 4 -> 64.dp
                        else -> 52.dp
                    }
                    val shown = if (dice.isEmpty()) List(s.count) { 0 } else dice
                    shown.forEach { face -> Die(face, side) }
                }
                when {
                    rolling -> Text("Die Würfel rollen …", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    s.dice.isEmpty() -> Text("Tippe auf die Würfel, um zu würfeln.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    s.count > 1 -> Text("Summe ${s.dice.sum()}", style = MaterialTheme.typography.titleLarge)
                }
                PillButton("Würfeln", { s.roll() }, Modifier.fillMaxWidth(), enabled = !rolling)
            }
        }
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Anzahl Würfel", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (s.count == 1) "Ein Würfel" else "${s.count} Würfel gleichzeitig",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.onSurfaceVariant,
                        )
                    }
                    CountStepper(s.count, 1, DICE_MAX, enabled = !rolling) { s.changeCount(it) }
                }
            }
        }
    }
}

/** One classic die with 1 until 6 pips; face 0 is an empty placeholder before the first roll. */
@Composable
private fun Die(face: Int, side: Dp) {
    val c = MaterialTheme.colorScheme
    Canvas(Modifier.size(side)) {
        val s = size.minDimension
        val radius = s * 0.20f
        drawRoundRect(c.surfaceVariant.copy(alpha = 0.65f), Offset.Zero, Size(s, s), CornerRadius(radius))
        drawRoundRect(c.outlineVariant, Offset.Zero, Size(s, s), CornerRadius(radius), style = Stroke(width = s * 0.04f))
        if (face in 1..6) {
            val pip = s * 0.085f
            val cell = s * 0.24f
            val mid = s / 2f
            PIPS[face - 1].forEach { (col, row) ->
                drawCircle(c.onSurface, pip, Offset(mid + (col - 1) * cell, mid + (row - 1) * cell))
            }
        }
    }
}

// --- Zufallszahl ---

@Composable
private fun NumberField(value: String, label: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value, onChange, modifier, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumberChip(value: String, large: Boolean = true, accent: Boolean = false) {
    val c = MaterialTheme.colorScheme
    Box(
        Modifier.clip(RoundedCornerShape(if (large) 18.dp else 50.dp)).background(if (accent) c.primary else c.surfaceVariant).padding(horizontal = if (large) 18.dp else 12.dp, vertical = if (large) 10.dp else 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(value, fontSize = if (large) 34.sp else 16.sp, fontWeight = FontWeight.Bold, color = if (accent) c.onPrimary else c.onSurface, maxLines = 1)
    }
}

@Composable
private fun NumberTool(model: AppModel) {
    val n = model.random.number
    val c = MaterialTheme.colorScheme
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                NumberField(n.from, "Von", { n.changeFrom(it) }, Modifier.weight(1f))
                NumberField(n.to, "Bis", { n.changeTo(it) }, Modifier.weight(1f))
            }
            Text("Zahlen von 0 bis 9999; beide Grenzen sind eingeschlossen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            n.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.error) }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Anzahl", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                CountStepper(n.count, 1, NUMBER_COUNT_MAX) { n.changeCount(it) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Ohne Wiederholung", style = MaterialTheme.typography.titleMedium)
                    Text("Jede Zahl nur einmal pro Serie.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                Switch(checked = n.unique, onCheckedChange = { n.changeUnique(it) })
            }
            if (n.results.isNotEmpty()) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    n.results.forEach { NumberChip("$it") }
                }
            }
            PillButton("Ziehen", { n.draw() }, Modifier.fillMaxWidth(), enabled = n.canDraw)
            if (!n.canDraw) {
                val reason = when {
                    n.range == null -> "Die Grenzen sind noch nicht gültig."
                    n.unique && n.remaining < n.count -> if (n.remaining == 0) "Alle Zahlen der Serie sind gezogen." else "Zu wenige Zahlen übrig (${n.remaining} von ${n.count} nötig)."
                    else -> null
                }
                reason?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant) }
            }
            if (n.unique) {
                val r = n.range
                if (r != null) {
                    Text("Gezogen: ${n.drawn.size} von ${r.last - r.first + 1} · übrig: ${n.remaining}", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                }
                if (n.drawn.isNotEmpty() || n.results.isNotEmpty()) {
                    PillButton("Neue Serie", { n.clearSeries() }, Modifier.fillMaxWidth(), tonal = true)
                }
            }
        }
    }
}

// --- Bingo ---

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BingoTool(model: AppModel) {
    val b = model.random.bingo
    val c = MaterialTheme.colorScheme
    val numbers = b.mode == BingoMode.Numbers
    val hasResult = if (numbers) b.drawn.isNotEmpty() else b.drawnWords.isNotEmpty()
    val exhausted = if (numbers) b.range != null && b.remaining == 0 else b.words.isNotEmpty() && b.wordRemaining == 0
    var pop by remember { mutableStateOf(false) }
    val lastCount = if (numbers) b.drawn.size else b.drawnWords.size
    LaunchedEffect(lastCount) { if (lastCount > 0) { pop = true; delay(220L); pop = false } }
    val scale by animateFloatAsState(if (pop) 1.08f else 1f, tween(160), label = "bingoPop")

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val lastNumber = b.drawn.lastOrNull()
            val lastWord = b.drawnWords.lastOrNull()
            if (numbers && lastNumber != null) {
                Text("LETZTE ZAHL", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text("$lastNumber", fontSize = 92.sp, lineHeight = 100.sp, fontWeight = FontWeight.Bold, color = c.primary, modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            } else if (!numbers && lastWord != null) {
                Text("LETZTES WORT", style = MaterialTheme.typography.labelMedium, color = c.onSurfaceVariant)
                Text(lastWord, fontSize = if (lastWord.length > 12) 34.sp else 50.sp, lineHeight = 56.sp, fontWeight = FontWeight.Bold, color = c.primary, textAlign = TextAlign.Center, modifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale })
            } else {
                Text(if (numbers) "Noch keine Zahl gezogen." else "Noch kein Wort gezogen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton(if (numbers) "Zahl ziehen" else "Wort ziehen", { b.draw() }, Modifier.weight(1f), enabled = !exhausted)
                PillButton("Zurücksetzen", { b.reset() }, Modifier.weight(1f), tonal = true, enabled = hasResult)
            }
            if (exhausted) {
                Text(if (numbers) "Alle Zahlen sind gezogen. Zurücksetzen startet eine neue Serie." else "Alle Wörter sind gezogen. Zurücksetzen startet eine neue Serie.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
    }

    AnimatedVisibility(!hasResult) {
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Segmented(listOf("Zahlen", "Wörter"), if (numbers) 0 else 1, { b.selectMode(if (it == 0) BingoMode.Numbers else BingoMode.Words) }, Modifier.fillMaxWidth())
                if (numbers) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NumberField(b.from, "Von", { b.changeFrom(it) }, Modifier.weight(1f))
                        NumberField(b.to, "Bis", { b.changeTo(it) }, Modifier.weight(1f))
                    }
                    Text("Zahlen von 1 bis $BINGO_LIMIT; beide Grenzen sind eingeschlossen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    b.error?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = c.error) }
                    Text("${b.remaining} Zahlen übrig", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                } else {
                    OutlinedTextField(b.wordText, { b.changeWordText(it) }, Modifier.fillMaxWidth().height(130.dp), label = { Text("Wortliste") })
                    Text("Ein Wort pro Zeile oder mit Komma getrennt; höchstens $BINGO_WORD_MAX Wörter je $BINGO_WORD_LENGTH Zeichen.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    Text("${b.words.size} Wörter bereit · ${b.wordRemaining} übrig", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                    PillButton("Wörter übernehmen", { b.applyWords() }, Modifier.fillMaxWidth(), tonal = true, enabled = b.wordText.isNotBlank())
                }
            }
        }
    }

    if (numbers && b.drawn.isNotEmpty() || !numbers && b.drawnWords.isNotEmpty()) {
        AppCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (numbers) {
                    val r = b.range
                    if (r != null) {
                        Text("Zahlen", style = MaterialTheme.typography.titleMedium)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (n in r.first..r.last) NumberChip("$n", large = false, accent = n in b.drawn)
                        }
                    }
                } else {
                    Text("Gezogene Wörter", style = MaterialTheme.typography.titleMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        b.drawnWords.forEachIndexed { i, w -> NumberChip(w, large = false, accent = i == b.drawnWords.lastIndex) }
                    }
                }
            }
        }
    }
}

// --- Münzwurf ---

private const val FLIP_MS = 900
private const val FLIP_TURN = 1440f

/**
 * Münzwurf: a coin with two clearly different sides (Kopf = Bildseite, Zahl = Wertseite), drawn
 * after the Swiss 5-franc coin. The result is chosen before the flip animation starts; the coin
 * spins with alternating sides and lands on that result, which is shown only when the animation
 * ends. The animation runs once per flip (not again when the tool is opened again).
 */
@Composable
private fun CoinTool(model: AppModel) {
    val s = model.random.coin
    val c = MaterialTheme.colorScheme
    // Run counter already shown when this tool was opened; a new composition must not replay a flip.
    var seenRun by remember { mutableIntStateOf(s.run) }
    val angle = remember { Animatable(0f) }
    var animating by remember { mutableStateOf(false) }
    // True from the very first frame of a new flip, so the result never shows before the animation.
    val flipping = animating || s.run != seenRun
    LaunchedEffect(s.run) {
        if (s.run == seenRun) return@LaunchedEffect
        seenRun = s.run
        animating = true
        angle.snapTo(0f)
        angle.animateTo(FLIP_TURN, tween(FLIP_MS, easing = FastOutSlowInEasing))
        animating = false
    }
    val result = s.coin
    // Before the first flip, show a real side (Kopf or Zahl) instead of a neutral placeholder.
    val startHeads = remember { Random.nextBoolean() }
    val halfTurn = (angle.value / 180f).toInt() + 1
    val heads = when {
        result == null -> startHeads
        !flipping -> result == 0
        // Only the last half turn shows the result; the sides before it vary from flip to flip.
        halfTurn.toFloat() * 180f >= FLIP_TURN -> result == 0
        else -> {
            val side = ((s.run * 1103515245 + halfTurn * 12345) ushr 16) and 1
            if (side == 1) result == 0 else result != 0
        }
    }
    val diameter = 180.dp

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppCard(Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(diameter)
                            .graphicsLayer {
                                rotationX = angle.value
                                cameraDistance = 14f * density
                            }
                            .clip(CircleShape)
                            .clickable(enabled = !flipping, onClickLabel = "Münze werfen", role = Role.Button) { s.flip() },
                        contentAlignment = Alignment.Center,
                    ) {
                        CoinFace(heads = heads, diameter = diameter)
                    }
                }
                Text(
                    when {
                        flipping -> "Die Münze fliegt …"
                        result == null -> "Tippe auf die Münze."
                        result == 0 -> "Kopf"
                        else -> "Zahl"
                    },
                    style = if (flipping || result == null) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.headlineLarge,
                    color = if (flipping || result == null) c.onSurfaceVariant else c.onSurface,
                )
                PillButton("Münzwurf", { s.flip() }, Modifier.fillMaxWidth(), enabled = !flipping)
            }
        }
    }
}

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
private fun CoinFace(heads: Boolean, diameter: Dp) {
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
