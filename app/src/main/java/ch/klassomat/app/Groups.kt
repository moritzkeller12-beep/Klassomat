package ch.klassomat.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlinx.coroutines.delay

const val SHUFFLE_MS = 900L
const val DRAW_MS = 650L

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
                        val c = MaterialTheme.colorScheme
                        data.kids.forEach { kid ->
                            val isPresent = kid.id !in data.absent
                            SelectChip(
                                isPresent, { model.togglePresent(kid.id) },
                                selectedColor = c.primaryContainer,
                                selectedContentColor = c.onPrimaryContainer,
                                unselectedContentColor = c.onSurfaceVariant,
                            ) {
                                Text(kid.name, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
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
                        val byCount = data.groupByCount
                        val size = data.effectiveGroupSize
                        val count = data.effectiveGroupCount
                        val quick = (2..6).filter { it <= maxOf(2, present) }
                        val rule: GroupRule = if (byCount) GroupRule.ByCount(count) else GroupRule.BySize(size)
                        val plan = Grouper.sizesFor(data.presentKids, rule, data.genderMode)
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            AppCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.fillMaxWidth()) {
                                    Segmented(
                                        listOf("Kinder pro Gruppe", "Anzahl Gruppen"),
                                        if (byCount) 1 else 0,
                                        { model.setGroupByCount(it == 1) },
                                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                                    )
                                    Row(
                                        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                                            Text(if (byCount) "Anzahl Gruppen" else "Gruppengrösse", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                if (byCount) "So viele Gruppen" else "Kinder pro Gruppe",
                                                style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        CountStepper(
                                            value = if (byCount) count else size,
                                            min = if (byCount) 1 else 2,
                                            max = maxOf(if (byCount) 1 else 2, present),
                                            onChange = { if (byCount) model.setGroupCount(it) else model.setGroupSize(it) },
                                        )
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().selectableGroup().padding(start = 16.dp, end = 16.dp, bottom = 6.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        quick.forEach { value ->
                                            val selected = value == (if (byCount) count else size)
                                            SizeChip(value, selected = selected, onClick = { if (byCount) model.setGroupCount(value) else model.setGroupSize(value) })
                                        }
                                    }
                                    if (plan.isNotEmpty()) {
                                        Text(
                                            "Ergibt ${plan.size} ${if (plan.size == 1) "Gruppe" else "Gruppen"}: ${plan.joinToString(", ")} Kinder",
                                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = c.onSurfaceVariant,
                                        )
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

/**
 * Mixing animation: placeholder cards in the final layout. Names change quickly in every slot and
 * the cards wobble slightly, so the groups seem to be shuffled before they are revealed.
 */
@Composable
internal fun MixStage(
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
                    "Die Ausschlussregeln lassen sich für $kidCount Kinder mit dieser Einteilung nicht erfüllen. " +
                        "Wähle eine andere Gruppengrösse oder Anzahl Gruppen oder passe die Regeln in den Einstellungen an.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onErrorContainer.copy(alpha = 0.85f),
                )
            }
        }
    }
}
