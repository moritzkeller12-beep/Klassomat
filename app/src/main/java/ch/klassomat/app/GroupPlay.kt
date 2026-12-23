package ch.klassomat.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DrawCard(model: AppModel) {
    val d = model.draw
    val data = model.data
    val c = MaterialTheme.colorScheme
    val picked = data.kids.firstOrNull { it.id == d.pickedId }
    val pool = data.presentKids.filter { it.id !in d.drawnIds }
    val drawing = d.drawing

    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (data.kids.isEmpty()) {
                Text("Noch keine Kinder. Lege sie in den Einstellungen an.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
            } else {
                Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
                    when {
                        drawing -> ShuffleName(pool.map { it.name })
                        picked != null -> key(picked.id) { PickedName(picked.name) }
                        else -> Text(
                            if (pool.isEmpty()) "Alle Kinder wurden gezogen." else "Bereit",
                            fontSize = 40.sp,
                            lineHeight = 46.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = c.onSurface,
                        )
                    }
                }
                if (pool.isNotEmpty()) {
                    Text(
                        "${pool.size} von ${data.presentKids.size} Kindern übrig",
                        style = MaterialTheme.typography.bodyMedium,
                        color = c.onSurfaceVariant,
                    )
                }
                PillButton(
                    if (drawing) "Wird gezogen …" else "Kind auswählen",
                    { model.drawKid() },
                    Modifier.fillMaxWidth(),
                    enabled = !drawing && pool.isNotEmpty(),
                )
                AnimatedVisibility(
                    visible = d.drawnIds.isNotEmpty(),
                    enter = fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 8 },
                    exit = fadeOut(tween(120)),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            data.kids.filter { it.id in d.drawnIds }.forEach { kid ->
                                Surface(shape = RoundedCornerShape(50), color = c.surfaceVariant) {
                                    Text(kid.name, Modifier.padding(horizontal = 12.dp, vertical = 6.dp), style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                        PillButton("Zurücksetzen", { model.resetDraw() }, Modifier.fillMaxWidth(), tonal = true)
                    }
                }
            }
        }
    }
}

/** Names flash quickly while the draw is running. */
@Composable
private fun ShuffleName(names: List<String>) {
    if (names.isEmpty()) return
    val c = MaterialTheme.colorScheme
    var index by remember { mutableIntStateOf(kotlin.random.Random.nextInt(names.size)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60)
            index = kotlin.random.Random.nextInt(names.size)
        }
    }
    val pulse by rememberInfiniteTransition(label = "draw").animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(150), RepeatMode.Reverse),
        label = "pulse",
    )
    Text(
        names[index % names.size],
        modifier = Modifier.graphicsLayer {
            scaleX = pulse
            scaleY = pulse
        },
        fontSize = 42.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = c.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

/** The drawn name pops in with a small spring. */
@Composable
private fun PickedName(name: String) {
    val scale = remember { Animatable(0.6f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) { alpha.animateTo(1f, tween(140)) }
    LaunchedEffect(Unit) { scale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 320f)) }
    Text(
        name,
        modifier = Modifier.graphicsLayer {
            scaleX = scale.value
            scaleY = scale.value
            this.alpha = alpha.value
        },
        fontSize = 42.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        color = MaterialTheme.colorScheme.primary,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
internal fun OrderCard(model: AppModel) {
    val g = model.group
    val data = model.data
    val c = MaterialTheme.colorScheme
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AnimatedContent(
                targetState = g.order == null,
                transitionSpec = {
                    (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 40 }) togetherWith fadeOut(tween(120))
                },
                label = "orderResult",
            ) { empty ->
                if (empty) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Zufällige Reihenfolge der anwesenden Kinder – zum Vorlesen, Präsentieren oder für Ämtli.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                        PillButton(
                            "Reihenfolge mischen",
                            { model.shuffleOrder() },
                            Modifier.fillMaxWidth(),
                            enabled = data.kids.isNotEmpty(),
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PillButton("Anpassen", { model.clearOrder() }, Modifier.weight(1f), tonal = true)
                            PillButton("Nochmal mischen", { model.shuffleOrder() }, Modifier.weight(1f))
                        }
                        val order = g.order
                        if (order != null) {
                            key(order) {
                                order.forEachIndexed { i, kid -> OrderRow(i + 1, kid.name) }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** One numbered row of the order; each row fades in with a short delay. */
@Composable
private fun OrderRow(number: Int, name: String) {
    val c = MaterialTheme.colorScheme
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay((number - 1) * 30L)
        shown = true
    }
    val p by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 380f),
        label = "orderReveal",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .graphicsLayer {
                alpha = p.coerceIn(0f, 1f)
                translationY = (1f - p.coerceIn(0f, 1f)) * 18f
            },
    ) {
        Text("$number", Modifier.width(34.dp), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = c.primary)
        Text(name, fontSize = 21.sp, fontWeight = FontWeight.Medium)
    }
}
