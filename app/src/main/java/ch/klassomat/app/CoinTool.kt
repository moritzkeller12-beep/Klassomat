package ch.klassomat.app

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.random.Random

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
internal fun CoinTool(model: AppModel) {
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
