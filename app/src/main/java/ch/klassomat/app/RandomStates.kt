package ch.klassomat.app

import android.os.SystemClock
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

// --- Zufall tab: one small state object per tool. Nothing here is saved (wheel fields are in AppData). ---

/**
 * Glücksrad: the result and target angle are fixed before the animation starts. The spin runs
 * on the session clock, so closing the tool or switching tabs does not restart or stop it.
 */
class WheelState(private val random: Random, private val now: () -> Long = { SystemClock.elapsedRealtime() }) {

    /** Angle the wheel is drawn at (the final angle after a spin). */
    var rotation by mutableFloatStateOf(0f)
        private set

    /** Target angle of the running spin; [result] lands under the pointer there. */
    var target by mutableFloatStateOf(0f)
        private set
    var spinning by mutableStateOf(false)
        private set
    var result by mutableStateOf<Int?>(null)
        private set

    /** Start time of the running spin. */
    private var spinStart = 0L

    /** Picks the result now and fixes the target angle. The animation cannot change it. */
    fun spin(fieldCount: Int) {
        if (spinning || fieldCount < 2) return
        val index = random.nextInt(fieldCount)
        result = index
        target = wheelTargetRotation(rotation, fieldCount, index)
        spinStart = now()
        spinning = true
    }

    /** Milliseconds until the running spin ends; 0 when nothing spins or the time is up. */
    fun remainingMs(): Long = if (!spinning) 0L else (SPIN_MS - (now() - spinStart)).coerceAtLeast(0L)

    /**
     * Angle of the running spin right now, eased like the wheel animation. A reopened wheel
     * starts its animation here, so it continues in step with the session clock instead of
     * snapping to the target or restarting.
     */
    fun angleNow(): Float {
        if (!spinning) return rotation
        val done = (1f - remainingMs().toFloat() / SPIN_MS).coerceIn(0f, 1f)
        return rotation + (target - rotation) * FastOutSlowInEasing.transform(done)
    }

    /** Ends the spin when its time is up; safe to call at any time. */
    fun finishIfDue() {
        if (spinning && remainingMs() == 0L) finishSpin()
    }

    /** Animation done: the wheel stays at its target angle. */
    fun finishSpin() {
        rotation = target
        spinning = false
    }

    /** The fields changed, so an old result no longer fits. */
    fun clear() {
        result = null
        spinning = false
        target = rotation
    }
}

/** Würfel: the faces of the last roll and the number of dice. */
class DiceState(private val random: Random) {
    var count by mutableIntStateOf(2)
        private set
    var dice by mutableStateOf<List<Int>>(emptyList())
        private set

    /** Counts rolls, so the UI can show its short roll animation once per roll. */
    var run by mutableIntStateOf(0)
        private set

    fun changeCount(value: Int) {
        val n = value.coerceIn(1, DICE_MAX)
        if (n != count) {
            count = n
            dice = emptyList()
        }
    }

    fun roll() {
        dice = rollFaces(count, random)
        run++
    }
}

/** Zufallszahl: bounds, count, series option and the last draw. */
class NumberState(private val random: Random) {
    var from by mutableStateOf("1")
        private set
    var to by mutableStateOf("100")
        private set
    var count by mutableIntStateOf(1)
        private set
    var unique by mutableStateOf(false)
        private set
    var results by mutableStateOf<List<Int>>(emptyList())
        private set

    /** Numbers already drawn in the current series (only used with [unique]). */
    var drawn by mutableStateOf<Set<Int>>(emptySet())
        private set

    /** The allowed range, or null while the bounds are empty or invalid. */
    val range: IntRange?
        get() = if (error != null) null else from.toInt()..to.toInt()

    /** What is wrong with the bounds, or null when they are fine. */
    val error: String? get() = rangeError(from, to)

    /** Numbers of the range that are not drawn yet. */
    val remaining: Int get() = range?.let { it.last - it.first + 1 - drawn.count { n -> n in it } } ?: 0

    /** True when a draw would give exactly [count] numbers. */
    val canDraw: Boolean get() = range != null && (!unique || remaining >= count)

    /** Ends the series: drawn numbers and the last result are cleared. */
    fun clearSeries() {
        drawn = emptySet()
        results = emptyList()
    }

    fun changeFrom(text: String) {
        from = numberInput(text)
        clearSeries()
    }

    fun changeTo(text: String) {
        to = numberInput(text)
        clearSeries()
    }

    fun changeCount(value: Int) {
        count = value.coerceIn(1, NUMBER_COUNT_MAX)
        clearSeries()
    }

    fun changeUnique(value: Boolean) {
        unique = value
        clearSeries()
    }

    /** Draws [count] numbers. With [unique] no number of the series is repeated. */
    fun draw() {
        val r = range ?: return
        if (!canDraw) return
        val out = if (unique) uniqueNumbers(r.first, r.last, count, drawn, random) else randomNumbers(r.first, r.last, count, random)
        if (out.isEmpty()) return
        results = out
        if (unique) drawn = drawn + out
    }
}

/** Bingo type: numbers from a range or words from an entered list. */
enum class BingoMode { Numbers, Words }

/** Bingo: range, word list and the draws of both series so far. */
class BingoState(private val random: Random) {
    var mode by mutableStateOf(BingoMode.Numbers)
        private set
    var from by mutableStateOf("1")
        private set
    var to by mutableStateOf("90")
        private set
    var drawn by mutableStateOf<List<Int>>(emptyList())
        private set
    var wordText by mutableStateOf("")
        private set
    var words by mutableStateOf<List<String>>(emptyList())
        private set
    var drawnWords by mutableStateOf<List<String>>(emptyList())
        private set

    fun selectMode(value: BingoMode) {
        mode = value
    }

    /** What is wrong with the bounds, or null when they are fine (1 until 999). */
    val error: String? get() = rangeError(from, to, 1, BINGO_LIMIT)
    val range: IntRange?
        get() = if (error != null) null else from.toInt()..to.toInt()
    val remaining: Int get() = range?.let { it.last - it.first + 1 - drawn.size } ?: 0
    val wordRemaining: Int get() = (words.size - drawnWords.size).coerceAtLeast(0)

    fun changeFrom(text: String) {
        from = numberInput(text)
        drawn = emptyList()
    }

    fun changeTo(text: String) {
        to = numberInput(text)
        drawn = emptyList()
    }

    /** Stores the typed word list text (capped), without changing the active words yet. */
    fun changeWordText(text: String) {
        wordText = text.take(BINGO_WORD_TEXT_MAX)
    }

    /** Reads the typed list into [words] and starts a new word series. */
    fun applyWords() {
        words = parseWordList(wordText)
        drawnWords = emptyList()
    }

    /** Draws one number or word that was not drawn in the active series yet. */
    fun draw() {
        when (mode) {
            BingoMode.Numbers -> {
                val r = range ?: return
                val out = uniqueNumbers(r.first, r.last, 1, drawn.toSet(), random)
                if (out.isNotEmpty()) drawn = drawn + out[0]
            }
            BingoMode.Words -> {
                if (words.isEmpty() || wordRemaining == 0) return
                val out = uniqueWords(words, 1, drawnWords.toSet(), random)
                if (out.isNotEmpty()) drawnWords = drawnWords + out[0]
            }
        }
    }

    fun reset() {
        if (mode == BingoMode.Words) drawnWords = emptyList() else drawn = emptyList()
    }
}

/** Münzwurf: the last result and the number of flips. */
class CoinState(private val random: Random) {
    /** null = not flipped yet, 0 = Kopf, 1 = Zahl. */
    var coin by mutableStateOf<Int?>(null)
        private set

    /** Counts flips, so the UI can show its short flip animation once per flip. */
    var run by mutableIntStateOf(0)
        private set

    fun flip() {
        coin = if (coinFlip(random)) 0 else 1
        run++
    }
}

/**
 * Session state of the Zufall tab: the open tool and one small state object per tool. Nothing
 * here is saved to disk; the session survives tab switches and rotation, not the end of the process.
 */
class RandomSession(random: Random = Random.Default, now: () -> Long = { SystemClock.elapsedRealtime() }) {

    /** Open tool, or null while the grid with all tools is shown. */
    var tool by mutableStateOf<RandomTool?>(null)
        private set

    val wheel = WheelState(random, now)
    val dice = DiceState(random)
    val number = NumberState(random)
    val bingo = BingoState(random)
    val coin = CoinState(random)

    fun openTool(value: RandomTool) {
        tool = value
    }

    fun closeTool() {
        tool = null
    }
}
