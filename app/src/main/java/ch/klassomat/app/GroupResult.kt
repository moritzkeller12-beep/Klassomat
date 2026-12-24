package ch.klassomat.app

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.floor
import kotlinx.coroutines.delay

@Composable
internal fun ResultHeader(model: AppModel) {
    val g = model.group
    val c = MaterialTheme.colorScheme
    val shown = if (g.puzzle) g.puzzleGroups else g.groups
    val count = shown?.size ?: 0
    val kids = shown?.sumOf { it.size } ?: 0
    AppCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("$count Gruppen · $kids Kinder", style = MaterialTheme.typography.titleMedium)
            if (g.puzzle && g.puzzleGroups != null) {
                Text("Punkte zeigen die Stammgruppe. Jede Gruppe hat ein Kind aus jeder Stammgruppe.", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                PillButton("Stammgruppen anzeigen", { model.setGroupPuzzle(false) }, Modifier.fillMaxWidth(), tonal = true)
            } else {
                PillButton("Gruppenpuzzle starten", { model.setGroupPuzzle(true) }, Modifier.fillMaxWidth(), tonal = false) {
                    Icon(AppIcons.Extension, null, Modifier.size(18.dp))
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PillButton("Anpassen", { model.adjustGroups() }, Modifier.weight(1f), tonal = true)
                PillButton("Neu mischen", { model.buildGroups() }, Modifier.weight(1f))
            }
        }
    }
}

/** Mixing placeholders while the groups are shuffled, then the final group cards. */
@Composable
internal fun GroupResult(model: AppModel) {
    val g = model.group
    val data = model.data
    AnimatedContent(
        targetState = g.shuffling to g.puzzle,
        transitionSpec = {
            (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 50 }) togetherWith fadeOut(tween(120))
        },
        label = "groupGrid",
    ) { (shuffling, puzzle) ->
        if (shuffling) {
            val shown = if (puzzle) g.puzzleGroups else g.groups
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val columns = maxOf(1, floor(maxWidth.value / 150f).toInt())
                MixStage(
                    names = data.presentKids.map { it.name },
                    slots = shown.orEmpty().map { it.size },
                    columns = columns,
                    nameSize = 17.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            GroupGrid(model)
        }
    }
}

@Composable
private fun GroupGrid(model: AppModel) {
    val g = model.group
    val base = g.groups
    val shown = if (g.puzzle) g.puzzleGroups else base
    val baseIndex = remember(base) { baseGroupIndex(base) }
    if (shown == null) return
    var zoom by rememberSaveable { mutableIntStateOf(-1) }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = maxOf(1, floor(maxWidth.value / 150f).toInt())
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            shown.chunked(columns).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowItems.forEach { kids ->
                        val index = shown.indexOf(kids)
                        GroupCard(
                            kids = kids,
                            index = index,
                            puzzle = g.puzzle,
                            baseIndex = baseIndex,
                            modifier = Modifier.weight(1f),
                            onClick = { zoom = index },
                        )
                    }
                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
    if (zoom in shown.indices) {
        GroupZoom(zoom, shown, g.puzzle, baseIndex) { zoom = -1 }
    }
}

@Composable
private fun GroupCard(
    kids: List<Kid>,
    index: Int,
    puzzle: Boolean,
    baseIndex: Map<Int, Int>,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val color = groupColor(index)
    val shape = CARD_SHAPE
    val border = if (puzzle) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else BorderStroke(2.dp, color)
    // Each card springs in with a short delay, so the groups appear one after another.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(index, kids) {
        shown = false
        delay(index * 55L)
        shown = true
    }
    val reveal by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 380f),
        label = "groupReveal",
    )
    Surface(
        onClick = { onClick?.invoke() ?: Unit },
        enabled = onClick != null,
        modifier = modifier.graphicsLayer {
            val scale = 0.90f + 0.10f * reveal
            scaleX = scale
            scaleY = scale
            alpha = reveal.coerceIn(0f, 1f)
            translationY = (1f - reveal.coerceIn(0f, 1f)) * 26f
        },
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = border,
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                (if (puzzle) "PUZZLE " else "GRUPPE ") + (index + 1),
                style = MaterialTheme.typography.labelMedium,
                color = if (puzzle) MaterialTheme.colorScheme.onSurfaceVariant else color,
            )
            kids.forEach { kid ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (puzzle) {
                        ColorDot(groupColor(baseIndex[kid.id] ?: 0), size = 8)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        kid.name,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupZoom(index: Int, groups: List<List<Kid>>, puzzle: Boolean, baseIndex: Map<Int, Int>, onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val c = MaterialTheme.colorScheme
        val pager = rememberPagerState(initialPage = index.coerceIn(0, (groups.size - 1).coerceAtLeast(0)), pageCount = { groups.size })
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClickLabel = "Schliessen",
                    onClick = onDismiss,
                )
                .padding(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            val bigSize = if (maxWidth >= 600.dp) 48.sp else 36.sp
            HorizontalPager(
                state = pager,
                modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxWidth(),
                pageSpacing = 16.dp,
            ) { page ->
                val kids = groups[page]
                val colour = groupColor(page)
                val frame = if (puzzle) neutralCardBorder() else colour.copy(alpha = 0.6f)
                val labelColour = if (puzzle) c.onSurfaceVariant else colour
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Surface(
                        modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        color = c.surface,
                        border = BorderStroke(if (puzzle) 1.dp else 2.dp, frame),
                        shadowElevation = 8.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 24.dp, vertical = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                                Box(Modifier.size(14.dp).clip(CircleShape).background(labelColour))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (puzzle) "PUZZLE-GRUPPE ${page + 1}" else "GRUPPE ${page + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = labelColour,
                                )
                            }
                            kids.forEach { kid ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val dot = if (puzzle) groupColor(baseIndex[kid.id] ?: 0) else colour
                                    Box(Modifier.size(12.dp).clip(CircleShape).background(dot))
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        kid.name,
                                        fontSize = bigSize,
                                        lineHeight = bigSize * 1.18f,
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
