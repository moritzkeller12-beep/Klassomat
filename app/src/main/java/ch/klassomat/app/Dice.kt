package ch.klassomat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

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
internal fun DiceTool(model: AppModel) {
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
