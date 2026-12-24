package ch.klassomat.app

import androidx.compose.animation.core.FastOutSlowInEasing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RandomStateTest {

    private val rnd = Random(42)

    // --- Shared random logic ---

    @Test
    fun wheelPicksEveryFieldEqually() {
        val w = RandomSession(rnd) { 0L }.wheel
        val counts = IntArray(4)
        repeat(6000) {
            w.spin(4)
            counts[w.result!!]++
            w.finishSpin()
        }
        counts.forEach { assertTrue("field count $it", it in 1300..1700) }
    }

    @Test
    fun wheelResultIsFixedBeforeTheAnimationEnds() {
        val w = RandomSession(Random(1)) { 0L }.wheel
        w.spin(4)
        assertTrue(w.spinning)
        val first = w.result
        assertNotNull(first)
        // A second tap while spinning changes nothing.
        w.spin(4)
        assertEquals(first, w.result)
        w.finishSpin()
        assertFalse(w.spinning)
        assertEquals(first, w.result)
        assertEquals(w.target, w.rotation, 0.001f)
        assertEquals(first, wheelIndexAt(w.rotation, 4))
        // A changed wheel clears the old result.
        w.clear()
        assertNull(w.result)
        // A wheel needs at least two fields.
        val one = RandomSession(Random(1)) { 0L }.wheel
        one.spin(1)
        assertFalse(one.spinning)
        assertNull(one.result)
    }

    @Test
    fun wheelTimerRunsOnTheSessionClock() {
        var t = 1_000L
        val w = RandomSession(Random(1)) { t }.wheel
        w.spin(4)
        assertTrue(w.spinning)
        assertEquals(SPIN_MS.toLong(), w.remainingMs())
        // Closing and reopening the tool later does not restart the spin.
        t += 1_000L
        w.finishIfDue()
        assertTrue(w.spinning)
        assertEquals(SPIN_MS - 1_000L, w.remainingMs())
        t += SPIN_MS
        w.finishIfDue()
        assertFalse(w.spinning)
        assertEquals(w.target, w.rotation, 0.001f)
        assertEquals(0L, w.remainingMs())
        // A finished spin stays finished.
        w.finishIfDue()
        assertFalse(w.spinning)
    }

    @Test
    fun wheelAngleFollowsTheSessionClockWhenReopenedMidSpin() {
        var t = 0L
        val w = RandomSession(Random(1)) { t }.wheel
        assertEquals(0f, w.angleNow(), 0.001f)
        w.spin(4)
        val start = w.rotation
        val target = w.target
        assertEquals(start, w.angleNow(), 0.001f)
        t += SPIN_MS / 2
        val mid = w.angleNow()
        assertTrue(mid > minOf(start, target) && mid < maxOf(start, target))
        assertEquals(start + (target - start) * FastOutSlowInEasing.transform(0.5f), mid, 0.001f)
        t += SPIN_MS / 2 - 100
        val late = w.angleNow()
        // Reopening late continues near the target instead of jumping back to the start.
        assertTrue(kotlin.math.abs(target - late) < kotlin.math.abs(late - start))
        t += 100
        w.finishIfDue()
        assertEquals(target, w.angleNow(), 0.001f)
    }

    @Test
    fun sessionOpensAndClosesTools() {
        val s = RandomSession(rnd)
        assertNull(s.tool)
        s.openTool(RandomTool.Bingo)
        assertEquals(RandomTool.Bingo, s.tool)
        s.closeTool()
        assertNull(s.tool)
        // Every tool has a title and its own state object.
        assertEquals(listOf("Glücksrad", "Würfel", "Zufallszahl", "Bingo", "Münzwurf"), RandomTool.entries.map { it.title })
    }

    // --- Würfel ---

    @Test
    fun diceRollUsesTheChosenCountAndKeepsResults() {
        val d = RandomSession(rnd).dice
        assertEquals(2, d.count)
        assertEquals(emptyList<Int>(), d.dice)
        d.roll()
        assertEquals(2, d.dice.size)
        assertEquals(1, d.run)
        assertTrue(d.dice.all { it in 1..6 })
        d.changeCount(6)
        assertEquals(6, d.count)
        assertEquals(emptyList<Int>(), d.dice)
        d.roll()
        assertEquals(6, d.dice.size)
        assertEquals(2, d.run)
        d.changeCount(99)
        assertEquals(6, d.count)
        d.changeCount(0)
        assertEquals(1, d.count)
        d.roll()
        assertEquals(1, d.dice.size)
        // Choosing the same count again keeps the faces.
        d.changeCount(1)
        assertEquals(1, d.dice.size)
    }

    // --- Zufallszahl ---

    @Test
    fun numberToolDrawsInsideTheRange() {
        val n = RandomSession(rnd).number
        assertEquals(1..100, n.range)
        assertNull(n.error)
        assertTrue(n.canDraw)
        n.draw()
        assertEquals(1, n.results.size)
        assertTrue(n.results[0] in 1..100)
        // Several numbers at once may repeat when "ohne Wiederholung" is off.
        n.changeTo("1")
        n.changeCount(3)
        n.draw()
        assertEquals(listOf(1, 1, 1), n.results)
        // Changing a bound starts fresh; an invalid range draws nothing.
        n.changeFrom("10")
        assertNull(n.range)
        assertNotNull(n.error)
        assertFalse(n.canDraw)
        n.draw()
        assertTrue(n.results.isEmpty())
        n.changeFrom("42")
        n.changeTo("50")
        assertEquals(42..50, n.range)
        n.changeCount(99)
        assertEquals(NUMBER_COUNT_MAX, n.count)
        n.changeCount(0)
        assertEquals(1, n.count)
        // Empty input gives its own message.
        n.changeFrom("")
        assertEquals("Gib bei «Von» und «Bis» je eine Zahl ein.", n.error)
        n.changeFrom("4")
        assertNull(n.error)
    }

    @Test
    fun numberSeriesWithoutRepeats() {
        val n = RandomSession(rnd).number
        n.changeFrom("1")
        n.changeTo("6")
        n.changeCount(2)
        n.changeUnique(true)
        n.draw()
        val first = n.results
        assertEquals(2, first.size)
        assertEquals(2, first.toSet().size)
        assertEquals(first.toSet(), n.drawn)
        n.draw()
        val second = n.results
        assertEquals(2, second.size)
        assertEquals(4, n.drawn.size)
        assertTrue(second.none { it in first })
        n.draw()
        assertEquals(6, n.drawn.size)
        assertEquals(0, n.remaining)
        assertFalse(n.canDraw)
        // Series used up: nothing more is drawn, the last result stays.
        val last = n.results
        n.draw()
        assertEquals(last, n.results)
        // A new series clears drawn numbers and result.
        n.clearSeries()
        assertEquals(0, n.drawn.size)
        assertTrue(n.results.isEmpty())
        assertEquals(6, n.remaining)
        assertTrue(n.canDraw)
        // Changing the range also starts a new series.
        n.draw()
        n.changeTo("7")
        assertTrue(n.drawn.isEmpty())
        assertTrue(n.results.isEmpty())
        // A changed count starts a new series too.
        n.draw()
        n.changeCount(3)
        assertEquals(0, n.drawn.size)
        assertTrue(n.results.isEmpty())
        // Switching the option off clears the series as well.
        n.draw()
        n.changeUnique(false)
        assertEquals(0, n.drawn.size)
        assertTrue(n.results.isEmpty())
    }

    @Test
    fun numberSeriesNeedsEnoughNumbers() {
        val n = RandomSession(rnd).number
        n.changeFrom("1")
        n.changeTo("5")
        n.changeCount(4)
        n.changeUnique(true)
        n.draw()
        assertEquals(4, n.drawn.size)
        n.draw() // only 1 number left, 4 requested
        assertEquals(4, n.drawn.size)
        assertEquals(1, n.remaining)
        assertFalse(n.canDraw)
        // Range smaller than the count right from the start: blocked with a reason, nothing drawn.
        val small = RandomSession(rnd).number
        small.changeFrom("1")
        small.changeTo("3")
        small.changeCount(5)
        small.changeUnique(true)
        assertFalse(small.canDraw)
        assertEquals(3, small.remaining)
        assertTrue(small.drawn.isEmpty())
        small.draw()
        assertTrue(small.results.isEmpty())
        assertTrue(small.drawn.isEmpty())
        // Without the series option the same range draws 5 numbers.
        small.changeUnique(false)
        assertTrue(small.canDraw)
        small.draw()
        assertEquals(5, small.results.size)
    }

    // --- Bingo ---

    @Test
    fun bingoDrawsEveryNumberOnceAndStopsWhenExhausted() {
        val b = RandomSession(rnd).bingo
        assertEquals(1..90, b.range)
        assertEquals(90, b.remaining)
        b.changeTo("10")
        assertEquals(10, b.remaining)
        repeat(10) { b.draw() }
        assertEquals(10, b.drawn.size)
        assertEquals((1..10).toSet(), b.drawn.toSet())
        assertEquals(0, b.remaining)
        // Range used up: no further number.
        b.draw()
        assertEquals(10, b.drawn.size)
        // Reset starts a new series.
        b.reset()
        assertTrue(b.drawn.isEmpty())
        assertEquals(10, b.remaining)
        b.draw()
        assertEquals(1, b.drawn.size)
        // Changing the range starts a new series.
        b.changeFrom("2")
        assertTrue(b.drawn.isEmpty())
        // Invalid range: no draw, no remaining numbers.
        b.changeTo("1")
        assertNull(b.range)
        assertEquals(0, b.remaining)
        b.draw()
        assertTrue(b.drawn.isEmpty())
        b.changeFrom("0")
        b.changeTo("10")
        assertNull(b.range)
        assertEquals("Die Grenzen müssen zwischen 1 und $BINGO_LIMIT liegen.", b.error)
        b.changeFrom("1")
        b.changeTo("2000")
        assertNull(b.range)
        assertEquals("Die Grenzen müssen zwischen 1 und $BINGO_LIMIT liegen.", b.error)
        b.changeTo("")
        assertEquals("Gib bei «Von» und «Bis» je eine Zahl ein.", b.error)
        b.changeTo("9")
        assertNull(b.error)
        assertEquals(1..9, b.range)
    }

    @Test
    fun bingoFirstNumberIsUniform() {
        val b = RandomSession(rnd).bingo
        b.changeTo("5")
        val counts = IntArray(5)
        repeat(3000) {
            b.reset()
            b.draw()
            counts[b.drawn[0] - 1]++
        }
        counts.forEach { assertTrue("number count $it", it in 450..750) }
    }

    @Test
    fun bingoWordsDrawWithoutRepeatAndKeepTheNumberSeries() {
        val b = RandomSession(rnd).bingo
        assertEquals(BingoMode.Numbers, b.mode)
        b.selectMode(BingoMode.Words)
        assertTrue(b.words.isEmpty())
        assertEquals(0, b.wordRemaining)
        b.draw()
        assertTrue(b.drawnWords.isEmpty())
        b.changeWordText("Apfel\nBirne, Kirsche")
        assertTrue(b.words.isEmpty()) // only «Wörter übernehmen» applies the list
        b.applyWords()
        assertEquals(listOf("Apfel", "Birne", "Kirsche"), b.words)
        assertEquals(3, b.wordRemaining)
        repeat(3) { b.draw() }
        assertEquals(3, b.drawnWords.size)
        assertEquals(setOf("Apfel", "Birne", "Kirsche"), b.drawnWords.toSet())
        assertEquals(0, b.wordRemaining)
        b.draw()
        assertEquals(3, b.drawnWords.size)
        // Numbers were not touched by the word series.
        assertTrue(b.drawn.isEmpty())
        b.reset()
        assertTrue(b.drawnWords.isEmpty())
        assertEquals(3, b.wordRemaining)
        // A new list clears the word series; the typed text is capped.
        b.draw()
        b.changeWordText("A".repeat(BINGO_WORD_TEXT_MAX + 50))
        assertEquals(BINGO_WORD_TEXT_MAX, b.wordText.length)
        b.changeWordText("Eins\nZwei")
        b.applyWords()
        assertEquals(listOf("Eins", "Zwei"), b.words)
        assertTrue(b.drawnWords.isEmpty())
        b.draw()
        b.draw()
        assertEquals(setOf("Eins", "Zwei"), b.drawnWords.toSet())
    }

    // --- Münzwurf ---

    @Test
    fun coinFlipSessionStoresKopfOrZahl() {
        val co = RandomSession(rnd).coin
        assertNull(co.coin)
        var kopf = 0
        repeat(3000) {
            co.flip()
            assertEquals(co.run.toLong(), (it + 1).toLong())
            val c = co.coin
            assertTrue(c == 0 || c == 1)
            if (c == 0) kopf++
        }
        assertTrue("kopf $kopf", kopf in 1350..1650)
    }

    // --- Eingabe & Glücksrad-Daten ---
}
