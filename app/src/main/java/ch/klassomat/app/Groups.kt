package ch.klassomat.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.animateColorAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.floor

const val SHUFFLE_MS = 900L
const val DRAW_MS = 650L

/** The eight wheel colours, also used for the group dots. */
val GroupPalette = listOf(
    Color(0xFFE5484D), Color(0xFF0A6CFF), Color(0xFF1E8A4C), Color(0xFFF0B400),
    Color(0xFF8E44D0), Color(0xFF0B7F8C), Color(0xFFD6336C), Color(0xFFC2680A),
)

fun groupColor(index: Int): Color = GroupPalette[((index % GroupPalette.size) + GroupPalette.size) % GroupPalette.size]

/** Wide layout helper: content centred at [MAX_CONTENT_WIDTH] with 20 dp side padding. */
@Composable
fun ScreenColumn(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthInMax()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) { content() }
    }
}

@Composable
private fun Modifier.widthInMax(): Modifier = this.fillMaxWidth().widthIn(max = MAX_CONTENT_WIDTH)

/** Collapsible kid list with attendance chips; shared by Gruppen and Zeit. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AttendanceCard(model: AppModel, modifier: Modifier = Modifier) {
    val data = model.data
    val present = data.kids.count { it.id !in data.absent }
    val open = model.attendanceOpen
    val chevron by animateFloatAsState(if (open) 180f else 0f, tween(220), label = "attendChevron")
    AppCard(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = { model.toggleAttendance() })
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Kinder", style = MaterialTheme.typography.titleMedium)
                Text("$present von ${data.kids.size} anwesend", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(AppIcons.KeyboardArrowDown, null, Modifier.size(24.dp).rotate(chevron))
            }
        }
        AnimatedVisibility(open) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (data.kids.isEmpty()) {
                    Text("Noch keine Kinder. Lege sie in den Einstellungen an.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        data.kids.forEach { kid ->
                            val isPresent = kid.id !in data.absent
                            val c = MaterialTheme.colorScheme
                            Surface(
                                onClick = { model.togglePresent(kid.id) },
                                shape = RoundedCornerShape(50),
                                color = if (isPresent) c.primaryContainer else c.surfaceVariant,
                                contentColor = if (isPresent) c.onPrimaryContainer else c.onSurfaceVariant,
                            ) {
                                Text(
                                    kid.name,
                                    Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        PillButton("Alle da", { model.allPresent() }, tonal = true, enabled = data.absent.isNotEmpty())
                    }
                }
            }
        }
    }
}

/** Small coloured dot with optional size. */
@Composable
fun ColorDot(color: Color, modifier: Modifier = Modifier, size: Int = 10) {
    Box(modifier.size(size.dp).clip(CircleShape).background(color))
}

@Composable
fun GroupsTab(model: AppModel) {
    val data = model.data
    val g = model.group
    val d = model.draw
    val c = MaterialTheme.colorScheme

    LaunchedEffect(g.shuffleRun, g.shuffling) {
        if (g.shuffling) { delay(SHUFFLE_MS); model.finishShuffle() }
    }
    LaunchedEffect(d.drawing) {
        if (d.drawing) { delay(DRAW_MS); model.finishDraw() }
    }
    BackHandler(enabled = g.showingGroups) { model.adjustGroups() }

    // The attendance and setup controls step aside as soon as a result is shown.
    val showSettings = when (g.tab) {
        0 -> !g.showingGroups
        1 -> !d.drawing && d.pickedId == null && d.drawnIds.isEmpty()
        else -> g.order == null
    }

    ScreenColumn {
        ScreenTitle("Gruppen")
        Segmented(listOf("Gruppen bilden", "Kind auswählen", "Reihenfolge"), g.tab, { model.selectGroupsTab(it) }, Modifier.fillMaxWidth())
        AnimatedVisibility(showSettings, enter = fadeIn(tween(200)), exit = fadeOut(tween(140))) {
            Column {
                Spacer(Modifier.height(14.dp))
                AttendanceCard(model)
            }
        }
        Spacer(Modifier.height(14.dp))
        AnimatedContent(
            targetState = g.tab,
            transitionSpec = {
                (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 30 }) togetherWith fadeOut(tween(120))
            },
            label = "groupMode",
        ) { mode ->
            when (mode) {
                0 -> AnimatedContent(
                    targetState = g.showingGroups,
                    transitionSpec = {
                        (fadeIn(tween(200)) + slideInVertically(tween(220)) { it / 40 }) togetherWith
                            (fadeOut(tween(120)) + slideOutVertically(tween(160)) { -it / 40 })
                    },
                    label = "groupSetup",
                ) { showing ->
                    if (!showing) {
                        val present = data.presentKids.size
                        val size = data.effectiveGroupSize
                        val quick = (2..6).filter { it <= maxOf(2, present) }
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Row(
                                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                                            Text("Gruppengrösse", style = MaterialTheme.typography.titleMedium)
                                            Text("Kinder pro Gruppe", style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        CountStepper(
                                            value = size,
                                            min = 2,
                                            max = maxOf(2, present),
                                            onChange = { model.setGroupSize(it) },
                                        )
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().selectableGroup().padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        quick.forEach { value ->
                                            SizeChip(value, selected = value == size, onClick = { model.setGroupSize(value) })
                                        }
                                    }
                                }
                            }
                            if (data.kids.isEmpty()) {
                                HintCard(
                                    "Noch keine Kinder",
                                    "Füge unter Einstellungen Kinder hinzu, um Gruppen zu bilden.",
                                    Modifier.fillMaxWidth(),
                                )
                            }
                            PillButton(
                                text = if (present >= 2) "Gruppen bilden" else "Mindestens 2 Kinder nötig",
                                onClick = { model.buildGroups() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = present >= 2,
                            )
                            if (g.infeasible) {
                                InfeasibleCard(data.presentKids.size, Modifier.fillMaxWidth())
                            }
                        }
                    } else {
                        Column {
                            ResultHeader(model)
                            Spacer(Modifier.height(12.dp))
                            GroupResult(model)
                        }
                    }
                }
                1 -> DrawCard(model)
                2 -> OrderCard(model)
            }
        }
    }
}

@Composable
private fun ResultHeader(model: AppModel) {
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
private fun GroupResult(model: AppModel) {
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

/**
 * Mixing animation: placeholder cards in the final layout. Names change quickly in every slot and
 * the cards wobble slightly, so the groups seem to be shuffled before they are revealed.
 */
@Composable
private fun MixStage(
    names: List<String>,
    slots: List<Int>,
    columns: Int,
    nameSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    if (names.isEmpty() || slots.isEmpty()) return
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(85)
            tick++
        }
    }
    val wobble by rememberInfiniteTransition(label = "mix").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wobble",
    )
    val cols = columns.coerceIn(1, slots.size)
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            slots.chunked(cols).forEachIndexed { rowIndex, rowSlots ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowSlots.forEachIndexed { colIndex, kidCount ->
                        val index = rowIndex * cols + colIndex
                        MixCard(index, kidCount, names, tick, wobble, nameSize, Modifier.weight(1f))
                    }
                    repeat(cols - rowSlots.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
        Text("Gruppen werden gemischt …", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MixCard(
    index: Int,
    kidCount: Int,
    names: List<String>,
    tick: Int,
    wobble: Float,
    nameSize: TextUnit,
    modifier: Modifier = Modifier,
) {
    val c = MaterialTheme.colorScheme
    val colour = groupColor(index)
    val direction = if (index % 2 == 0) 1f else -1f
    Surface(
        modifier = modifier.graphicsLayer {
            rotationZ = wobble * 1.4f * direction
            val scale = 1f - abs(wobble) * 0.015f
            scaleX = scale
            scaleY = scale
        },
        shape = CARD_SHAPE,
        color = c.surface,
        border = BorderStroke(2.dp, colour.copy(alpha = 0.35f)),
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("GRUPPE ${index + 1}", style = MaterialTheme.typography.labelMedium, color = colour.copy(alpha = 0.55f))
            repeat(kidCount) { row ->
                Text(
                    names[(index * 31 + row * 17 + tick * 7) % names.size],
                    fontSize = nameSize,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = c.onSurface.copy(alpha = 0.55f),
                )
            }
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

/** Round quick-choice chip for the group size; 48 dp touch target, filled when selected. */
@Composable
private fun SizeChip(value: Int, selected: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(50)
    val bg by animateColorAsState(if (selected) c.primary else c.surfaceVariant.copy(alpha = 0.8f), label = "sizeChipBg")
    val fg by animateColorAsState(if (selected) c.onPrimary else c.onSurface, label = "sizeChipFg")
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(shape)
            .background(bg)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text("$value", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = fg)
    }
}

/** Clear message when the exclusion rules make a valid grouping impossible. */
@Composable
private fun InfeasibleCard(kidCount: Int, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Surface(modifier = modifier, shape = RoundedCornerShape(24.dp), color = c.errorContainer) {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(AppIcons.Warning, contentDescription = null, tint = c.onErrorContainer, modifier = Modifier.padding(top = 1.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Keine gültige Einteilung möglich", style = MaterialTheme.typography.titleMedium, color = c.onErrorContainer)
                Text(
                    "Die Ausschlussregeln lassen sich für $kidCount Kinder mit dieser Gruppengrösse nicht erfüllen. " +
                        "Wähle eine andere Gruppengrösse oder passe die Regeln in den Einstellungen an.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onErrorContainer.copy(alpha = 0.85f),
                )
            }
        }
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DrawCard(model: AppModel) {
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
private fun OrderCard(model: AppModel) {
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
