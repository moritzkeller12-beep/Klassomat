package ch.klassomat.app

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

/** Duration of one wheel spin. */
const val SPIN_MS = 3800

/**
 * Session state of the random draw: every present kid is drawn at most once until the teacher
 * resets the draw. Absent kids never take part. The fair selection prefers kids that were not
 * drawn for a long time (see [pickFair]). Nothing here is saved to disk.
 */
class DrawSession(private val random: Random = Random.Default) {

    var pickedId by mutableStateOf<Int?>(null)
        private set
    var drawing by mutableStateOf(false)
        private set
    var drawnIds by mutableStateOf<Set<Int>>(emptySet())
        private set

    /** Starts the draw animation when at least one kid is still in the pool. */
    fun start(presentKids: List<Kid>) {
        if (!drawing && presentKids.any { it.id !in drawnIds }) drawing = true
    }

    /** Picks one kid from the pool at the end of the animation and returns its id. */
    fun finish(presentKids: List<Kid>, fair: Boolean = true): Int? {
        val pool = presentKids.filter { it.id !in drawnIds }
        val kid = if (fair) pickFair(pool, random) else pickUniform(pool, random)
        if (kid != null) {
            drawnIds = drawnIds + kid.id
            pickedId = kid.id
        }
        drawing = false
        return kid?.id
    }

    fun reset() {
        drawnIds = emptySet()
        pickedId = null
        drawing = false
    }

    /** Drops one kid that was removed from the class or marked absent. */
    fun forget(id: Int) {
        drawnIds = drawnIds - id
        if (pickedId == id) pickedId = null
    }
}

/**
 * Session state of the Gruppen tab: open view, last result, mixing state, order and puzzle
 * groups. Lives across tab switches and rotation; nothing here is saved to disk.
 */
class GroupSession {

    /** 0 = Gruppen bilden, 1 = Kind auswählen, 2 = Reihenfolge. */
    var tab by mutableIntStateOf(0)
        private set
    var groups by mutableStateOf<List<List<Kid>>?>(null)
        private set
    var infeasible by mutableStateOf(false)
        private set
    var shuffling by mutableStateOf(false)
        private set

    /** Counts build calls, so the mixing timer restarts when the teacher mixes again. */
    var shuffleRun by mutableIntStateOf(0)
        private set

    /** True while the groups fill the screen and the setup controls are hidden. */
    var showingGroups by mutableStateOf(false)
        private set

    /** Random order of the present kids (mode 2), or null before the first mix. */
    var order by mutableStateOf<List<Kid>?>(null)
        private set

    /** True while the puzzle groups (one expert per base group) are shown instead of [groups]. */
    var puzzle by mutableStateOf(false)
        private set

    /** Puzzle groups built from the current [groups], or null. Kept while switching back and forth. */
    var puzzleGroups by mutableStateOf<List<List<Kid>>?>(null)
        private set

    fun selectTab(value: Int) {
        tab = value
    }

    /**
     * Builds new groups and shows them. With [puzzle] the puzzle groups are built right away and
     * shown after the mixing animation. Returns true when a valid grouping was found.
     */
    fun build(
        presentKids: List<Kid>,
        rule: GroupRule,
        useStrength: Boolean,
        genderMode: GenderMode,
        puzzle: Boolean = false,
        random: Random = Random.Default,
    ): Boolean {
        val result = Grouper.groups(presentKids, rule, useStrength, genderMode, random)
        infeasible = result.infeasible
        groups = result.groups.ifEmpty { null }
        val base = groups
        if (puzzle && base != null) {
            puzzleGroups = jigsawGroups(base)
            this.puzzle = true
        } else {
            puzzleGroups = null
            this.puzzle = false
        }
        shuffling = groups != null
        if (shuffling) shuffleRun++
        showingGroups = groups != null
        return groups != null
    }

    /**
     * Switches between base groups ([on] = false) and puzzle groups ([on] = true). Puzzle groups
     * are built once per mix; switching back and forth keeps them. False when there are no groups.
     */
    fun setPuzzle(on: Boolean): Boolean {
        if (!on) {
            puzzle = false
            return groups != null
        }
        val base = groups ?: return false
        if (puzzleGroups == null) puzzleGroups = jigsawGroups(base)
        puzzle = true
        return true
    }

    /** Brings back the setup controls (attendance, group size, button). */
    fun adjust() {
        showingGroups = false
        puzzle = false
        puzzleGroups = null
    }

    fun finishShuffle() {
        shuffling = false
    }

    /** Puts all [presentKids] into a new random order, never the same order twice in a row. */
    fun shuffleOrder(presentKids: List<Kid>) {
        order = randomOrder(presentKids, order?.map { it.id })
    }

    /** Hides a shown order and brings the setup controls back. */
    fun clearOrder() {
        order = null
    }

    /** The class data changed, so an old grouping and an old order no longer fit. */
    fun clear() {
        groups = null
        infeasible = false
        shuffling = false
        showingGroups = false
        puzzle = false
        puzzleGroups = null
        order = null
    }
}

/**
 * Session state of the Zeit tab: one stopwatch per kid id. [now] is the monotonic clock and can
 * be replaced in tests. Nothing here is saved to disk; stopwatches live as long as the process.
 */
class TimeSession(private val now: () -> Long = { SystemClock.elapsedRealtime() }) {

    val timers = mutableStateMapOf<Int, Stopwatch>()

    fun timer(id: Int): Stopwatch = timers[id] ?: Stopwatch()

    fun toggle(id: Int) {
        timers[id] = timer(id).toggle(now())
    }

    /** Stores a lap. Does nothing while the stopwatch of [id] is stopped. */
    fun lap(id: Int) {
        val t = timer(id)
        if (t.running) timers[id] = t.lap(now())
    }

    fun reset(id: Int) {
        timers.remove(id)
    }

    /** Clears every stopwatch and starts all [ids] at the same reference point. */
    fun startAll(ids: List<Int>) {
        val start = now()
        timers.clear()
        for (id in ids) timers[id] = Stopwatch(startedAt = start)
    }

    /**
     * Continues all stopped stopwatches of [ids] at the same moment. Running clocks, times and
     * laps stay; kids without a stopwatch yet start at zero.
     */
    fun continueAll(ids: List<Int>) {
        val start = now()
        for (id in ids) {
            val sw = timer(id)
            if (!sw.running) timers[id] = sw.toggle(start)
        }
    }

    /** Stops all running stopwatches at the same moment; the times and laps stay. */
    fun stopAll() {
        val stop = now()
        for ((id, sw) in timers.entries.toList()) {
            if (sw.running) timers[id] = sw.toggle(stop)
        }
    }

    fun resetAll() {
        timers.clear()
    }
}
