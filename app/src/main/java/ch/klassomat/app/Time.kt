package ch.klassomat.app

import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.min

/** Width of one stopwatch card; gives two cards per row on a phone with the shared side margin. */
private val CARD_MIN_WIDTH = 150.dp

@Composable
fun TimeTab(model: AppModel) {
    val kids = model.data.presentKids
    val timers = model.time.timers
    val listView = model.data.timeList
    val anyData = kids.any { timers[it.id]?.hasData == true }
    val anyRunning = kids.any { timers[it.id]?.running == true }
    // True while the teacher confirms resetting all times.
    var confirmReset by rememberSaveable { mutableStateOf(false) }
    // Drag and drop state, shared by the stopwatch cards (grid) and the rows (list).
    val gridState = rememberLazyGridState()
    val listState = rememberLazyListState()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val drag = remember(listView) { DragReorderState() }

    // Scroll the view while the finger is near the top or bottom edge, and update the drop target.
    LaunchedEffect(drag.draggedId, listView) {
        if (drag.draggedId == null) return@LaunchedEffect
        val edge = with(density) { 72.dp.toPx() }
        val maxStep = with(density) { 16.dp.toPx() }
        while (drag.draggedId != null) {
            withFrameNanos { }
            if (drag.draggedId == null) break
            val view = drag.viewRect
            val y = drag.pointer.y
            val dy = when {
                y > view.bottom - edge -> min(maxStep, ((y - (view.bottom - edge)) / edge + 0.35f) * maxStep)
                y < view.top + edge -> -min(maxStep, (((view.top + edge) - y) / edge + 0.35f) * maxStep)
                else -> 0f
            }
            if (dy != 0f) {
                if (listView) listState.scrollBy(dy) else gridState.scrollBy(dy)
            }
            drag.updateTarget()
        }
    }
    // One frame clock for all cards. Only the time text reads it, so nothing else recomposes per frame.
    val now: MutableLongState = remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(anyRunning) {
        if (anyRunning) {
            now.longValue = SystemClock.elapsedRealtime()
            while (true) {
                withFrameNanos { now.longValue = SystemClock.elapsedRealtime() }
            }
        }
    }
    if (listView) {
        // List view: the kids one below the other, each with name, time, laps, stop and lap.
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().onGloballyPositioned { drag.viewRect = it.boundsInRoot() },
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Box(Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxWidth()) {
                    TimeHeader(model, kids, anyData, anyRunning, listView = true, showAttendance = !anyData) { confirmReset = true }
                }
            }
            if (kids.isNotEmpty()) {
                item {
                    AppCard(Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                            kids.forEachIndexed { index, kid ->
                                TimerListRow(
                                    kid = kid,
                                    timer = model.timer(kid.id),
                                    now = now,
                                    model = model,
                                    dragging = drag.draggedId == kid.id,
                                    dragOffset = if (drag.draggedId == kid.id) drag.dragOffset else Offset.Zero,
                                    dropTarget = drag.overId == kid.id && drag.draggedId != null && drag.draggedId != kid.id,
                                    onBounds = { drag.bounds[kid.id] = it },
                                    onLeave = { drag.bounds.remove(kid.id) },
                                    onDragStart = { local ->
                                        if (drag.start(kid.id, local)) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    },
                                    onDrag = { amount -> drag.drag(kid.id, amount) },
                                    onDragEnd = { drag.end(kid.id)?.let { (from, to) -> model.moveKid(from, to) } },
                                )
                                if (index < kids.lastIndex) ListDivider()
                            }
                        }
                    }
                }
            }
            if (anyData) {
                // Once a clock has been started, the attendance list moves to the end of the screen.
                item {
                    AttendanceCard(model, Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxWidth())
                }
            }
        }
    } else {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Adaptive(CARD_MIN_WIDTH),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.widthIn(max = MAX_CONTENT_WIDTH).fillMaxSize().onGloballyPositioned { drag.viewRect = it.boundsInRoot() },
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    TimeHeader(model, kids, anyData, anyRunning, listView = false, showAttendance = !anyData) { confirmReset = true }
                }
                items(kids, key = { it.id }) { kid ->
                    TimerItem(
                        kid = kid,
                        timer = model.timer(kid.id),
                        now = now,
                        model = model,
                        dragging = drag.draggedId == kid.id,
                        dragOffset = if (drag.draggedId == kid.id) drag.dragOffset else Offset.Zero,
                        dropTarget = drag.overId == kid.id && drag.draggedId != null && drag.draggedId != kid.id,
                        modifier = Modifier.animateItem(),
                        onBounds = { drag.bounds[kid.id] = it },
                        onLeave = { drag.bounds.remove(kid.id) },
                        onDragStart = { local ->
                            if (drag.start(kid.id, local)) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        },
                        onDrag = { amount -> drag.drag(kid.id, amount) },
                        onDragEnd = { drag.end(kid.id)?.let { (from, to) -> model.moveKid(from, to) } },
                    )
                }
                if (anyData) {
                    // Once a clock has been started, the attendance list moves to the end of the screen.
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        AttendanceCard(model, Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Alle Zeiten zurücksetzen?") },
            text = { Text("Alle Zeiten und Rundenzeiten der anwesenden Kinder werden gelöscht.") },
            confirmButton = {
                TextButton(onClick = {
                    model.resetAll()
                    confirmReset = false
                }) {
                    Text("Zurücksetzen", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) {
                    Text("Abbrechen", style = MaterialTheme.typography.labelLarge)
                }
            },
        )
    }
}

/**
 * Fixed top of the Zeit tab, identical in card and list view: title, attendance (until a clock
 * has been started), the main button and the reset button (or the empty hint). The drag hint
 * appears only in card view.
 */
@Composable
private fun TimeHeader(
    model: AppModel,
    kids: List<Kid>,
    anyData: Boolean,
    anyRunning: Boolean,
    listView: Boolean,
    showAttendance: Boolean,
    onReset: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        ScreenTitle("Zeit")
        // Same attendance selection as on the Gruppen tab: tick who is at school today.
        if (showAttendance && model.data.kids.isNotEmpty()) {
            AttendanceCard(model, Modifier.fillMaxWidth().padding(bottom = 10.dp))
        }
        if (kids.isEmpty()) {
            HintCard(
                title = "Keine Kinder anwesend",
                text = if (model.data.kids.isEmpty()) "Füge unter Einstellungen Kinder hinzu. Jedes Kind erhält eine eigene Stoppuhr."
                else "Tippe oben auf «Kinder», um zu wählen, wer heute da ist.",
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (anyRunning) {
                    // While any clock runs, the main button stops all clocks (red).
                    PillButton(
                        text = "Alle stoppen",
                        onClick = { model.stopAll() },
                        modifier = Modifier.weight(1f),
                        danger = true,
                    ) {
                        StopGlyph(10.dp, MaterialTheme.colorScheme.onError)
                    }
                } else if (anyData) {
                    // Stopped clocks continue from their stored time; reset is the tonal button.
                    PillButton(
                        text = "Weiter",
                        onClick = { model.continueAll() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(AppIcons.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    PillButton(
                        text = "Alle starten",
                        onClick = { model.startAll() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(AppIcons.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
                if (anyData) {
                    PillButton("Zurücksetzen", onReset, tonal = true)
                }
            }
            if (kids.size > 1) {
                Text(
                    if (listView) "Zeile lange drücken, um sie zu verschieben." else "Karte lange drücken, um sie zu verschieben.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
    }
}

/** One stopwatch card in the grid; a long press starts dragging it onto another card. */
@Composable
private fun TimerItem(
    kid: Kid,
    timer: Stopwatch,
    now: State<Long>,
    model: AppModel,
    dragging: Boolean,
    dragOffset: Offset,
    dropTarget: Boolean,
    modifier: Modifier = Modifier,
    onBounds: (Rect) -> Unit,
    onLeave: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .dragReorder(kid.id, dragging, onBounds, onLeave, onDragStart, onDrag, onDragEnd),
    ) {
        TimerCard(kid, timer, now, model, dragging, dragOffset, dropTarget)
    }
}

/** Compact stopwatch card: name, time, start/stop, lap and laps. */
@Composable
private fun TimerCard(
    kid: Kid,
    timer: Stopwatch,
    now: State<Long>,
    model: AppModel,
    dragging: Boolean = false,
    dragOffset: Offset = Offset.Zero,
    dropTarget: Boolean = false,
) {
    val c = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                if (dragging) {
                    translationX = dragOffset.x
                    translationY = dragOffset.y
                    scaleX = 1.04f
                    scaleY = 1.04f
                    alpha = 0.96f
                }
            },
        shape = CARD_SHAPE,
        color = c.surface,
        border = BorderStroke(
            if (dropTarget) 2.dp else 1.dp,
            when {
                dropTarget -> c.primary
                timer.running -> c.primary.copy(alpha = 0.5f)
                else -> neutralCardBorder()
            },
        ),
        shadowElevation = when {
            dragging -> 8.dp
            timer.running -> 0.dp
            else -> 1.dp
        },
    ) {
        Column(Modifier.padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            TimerHeader(kid, timer, model)
            TimerControls(kid, timer, now, model)
        }
    }
}

/**
 * One kid in the list view: name and time on the left, the lap chips between them and the
 * buttons, reset, start/stop and lap on the right. Up to four laps sit in two rows of two; more
 * add rows. A long press starts dragging the row like a card.
 */
@Composable
private fun TimerListRow(
    kid: Kid,
    timer: Stopwatch,
    now: State<Long>,
    model: AppModel,
    dragging: Boolean,
    dragOffset: Offset,
    dropTarget: Boolean,
    onBounds: (Rect) -> Unit,
    onLeave: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .dragReorder(kid.id, dragging, onBounds, onLeave, onDragStart, onDrag, onDragEnd),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    translationY = dragOffset.y
                    if (dragging) {
                        val s = 1.01f
                        scaleX = s
                        scaleY = s
                    }
                }
                .background(
                    when {
                        dragging -> c.surface
                        dropTarget -> c.primary.copy(alpha = 0.10f)
                        else -> Color.Transparent
                    },
                    RoundedCornerShape(12.dp),
                )
                .padding(start = 14.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    kid.name,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                TimeText(timer, now, fontSize = 18.sp)
            }
            if (timer.laps.isNotEmpty()) {
                // Laps between name/time and buttons: two equal columns filling the gap.
                LapGrid(timer.laps, chipWidth = 36.dp, fontSize = 9.sp)
            }
            if (timer.hasData) {
                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClickLabel = "Zurücksetzen", role = Role.Button) { model.resetTimer(kid.id) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        AppIcons.Refresh,
                        contentDescription = "Zeit von ${kid.name} zurücksetzen",
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            StartStopButton(kid, timer, model)
            LapButton(kid, timer, model)
        }
    }
}

/** Name row with the reset icon; the same header in the card and in the list. */
@Composable
private fun TimerHeader(kid: Kid, timer: Stopwatch, model: AppModel) {
    val c = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            kid.name,
            fontSize = 15.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (timer.hasData) {
            // 48 dp touch target; only the small refresh icon is visible.
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClickLabel = "Zurücksetzen", role = Role.Button) { model.resetTimer(kid.id) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    AppIcons.Refresh,
                    contentDescription = "Zeit von ${kid.name} zurücksetzen",
                    tint = c.onSurfaceVariant,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            Spacer(Modifier.height(48.dp))
        }
    }
}

/**
 * Card content below the name: time with the lap chips beside it in two columns (two next to
 * each other, then two below; more laps add rows), then stop/start and lap buttons.
 */
@Composable
private fun TimerControls(kid: Kid, timer: Stopwatch, now: State<Long>, model: AppModel) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimeText(timer, now, fontSize = 19.sp)
        if (timer.laps.isNotEmpty()) {
            // Two equal columns right of the large time, filling the rest of the card width.
            LapGrid(timer.laps, chipWidth = 32.dp, fontSize = 8.sp)
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        StartStopButton(kid, timer, model, Modifier.weight(1f))
        LapButton(kid, timer, model)
    }
}

/** Red stop / primary start-or-continue button, 48 dp high; shared by card and list. */
@Composable
private fun StartStopButton(kid: Kid, timer: Stopwatch, model: AppModel, modifier: Modifier = Modifier) {
    val c = MaterialTheme.colorScheme
    Button(
        onClick = { model.toggleTimer(kid.id) },
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(horizontal = 8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (timer.running) c.error else c.primary,
            contentColor = if (timer.running) c.onError else c.onPrimary,
        ),
    ) {
        if (timer.running) {
            StopGlyph(10.dp, c.onError)
            Spacer(Modifier.width(5.dp))
            Text("Stopp", fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        } else {
            Icon(AppIcons.PlayArrow, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(1.dp))
            Text(
                if (timer.base > 0L) "Weiter" else "Start",
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

/** Tonal lap button, 48 dp high; shared by card and list. */
@Composable
private fun LapButton(kid: Kid, timer: Stopwatch, model: AppModel, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = { model.lap(kid.id) },
        enabled = timer.running,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(horizontal = 10.dp),
    ) {
        Text("Runde", fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/**
 * Lap chips in two equal columns of [chipWidth]: two next to each other, then two below, and so
 * on. The equal cells fill the available width evenly, in the list between name/time and the
 * buttons and in the card right of the time.
 */
@Composable
private fun LapGrid(laps: List<Long>, chipWidth: Dp, fontSize: TextUnit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        laps.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                pair.forEach { lap -> LapChip(lap, chipWidth, fontSize) }
                if (pair.size == 1) Spacer(Modifier.width(chipWidth))
            }
        }
    }
}

/** Lap chip «mm:ss.cc» with a fixed width so both columns line up; the time is centred. */
@Composable
private fun LapChip(lap: Long, chipWidth: Dp, fontSize: TextUnit) {
    val c = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.width(chipWidth),
        shape = RoundedCornerShape(8.dp),
        color = c.surfaceVariant.copy(alpha = 0.9f),
    ) {
        Text(
            formatTime(lap),
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            textAlign = TextAlign.Center,
            style = TextStyle(fontSize = fontSize, lineHeight = fontSize * 1.2f, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
            color = c.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun TimeText(timer: Stopwatch, now: State<Long>, fontSize: TextUnit = 24.sp) {
    val c = MaterialTheme.colorScheme
    Text(
        formatTime(timer.elapsed(now.value)),
        style = TextStyle(fontSize = fontSize, lineHeight = fontSize * 1.17f, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
        color = if (timer.hasData) c.onSurface else c.onSurfaceVariant.copy(alpha = 0.7f),
        maxLines = 1,
    )
}

@Composable
private fun StopGlyph(size: Dp, color: Color) {
    Box(Modifier.size(size).clip(RoundedCornerShape(2.dp)).background(color))
}

@Composable
private fun ListDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
    )
}

/** Long-press drag handling shared by the stopwatch card (grid) and the row (list). */
@Composable
private fun Modifier.dragReorder(
    kidId: Int,
    dragging: Boolean,
    onBounds: (Rect) -> Unit,
    onLeave: () -> Unit,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
): Modifier {
    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDrag by rememberUpdatedState(onDrag)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    DisposableEffect(kidId) {
        onDispose { onLeave() }
    }
    return this
        .zIndex(if (dragging) 1f else 0f)
        .onGloballyPositioned { onBounds(it.boundsInRoot()) }
        .pointerInput(kidId) {
            detectDragGesturesAfterLongPress(
                onDragStart = { currentOnDragStart(it) },
                onDrag = { change, dragAmount ->
                    change.consume()
                    currentOnDrag(dragAmount)
                },
                onDragEnd = { currentOnDragEnd() },
                onDragCancel = { currentOnDragEnd() },
            )
        }
}

/** Shared drag state of the Zeit tab: positions, dragged kid, offset and drop target. */
private class DragReorderState {
    val bounds = mutableMapOf<Int, Rect>()
    var viewRect: Rect = Rect.Zero
    var pointer: Offset = Offset.Zero
        private set
    var draggedId by mutableStateOf<Int?>(null)
        private set
    var dragOffset by mutableStateOf(Offset.Zero)
        private set
    var overId by mutableStateOf<Int?>(null)
        private set

    /** Starts dragging [id] at [local] inside its bounds; false when the bounds are unknown. */
    fun start(id: Int, local: Offset): Boolean {
        val b = bounds[id] ?: return false
        pointer = b.topLeft + local
        draggedId = id
        dragOffset = Offset.Zero
        overId = null
        return true
    }

    fun drag(id: Int, amount: Offset) {
        if (draggedId != id) return
        dragOffset += amount
        pointer += amount
        updateTarget()
    }

    /** Ends dragging [id]; returns the pair (from, to) when the kid moved onto another kid. */
    fun end(id: Int): Pair<Int, Int>? {
        if (draggedId != id) return null
        val to = overId
        draggedId = null
        overId = null
        dragOffset = Offset.Zero
        return if (to != null && to != id) id to to else null
    }

    fun updateTarget() {
        val id = draggedId
        overId = if (id == null) null else bounds.entries.firstOrNull { (other, rect) -> other != id && rect.contains(pointer) }?.key
    }
}
