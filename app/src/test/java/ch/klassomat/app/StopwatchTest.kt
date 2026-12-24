package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StopwatchTest {

    @Test
    fun stoppedWatchStaysAtZero() {
        val w = Stopwatch()
        assertFalse(w.running)
        assertFalse(w.hasData)
        assertEquals(0L, w.elapsed(5000))
    }

    @Test
    fun startThenStopKeepsTheElapsedTime() {
        val running = Stopwatch().toggle(1_000)
        assertTrue(running.running)
        assertEquals(2_500L, running.elapsed(3_500))

        val stopped = running.toggle(3_500)
        assertFalse(stopped.running)
        assertEquals(2_500L, stopped.base)
        assertEquals(2_500L, stopped.elapsed(99_000))
    }

    @Test
    fun resumeContinuesFromTheStoppedTime() {
        var w = Stopwatch().toggle(1_000).toggle(3_500) // 2.5 s
        w = w.toggle(10_000) // runs again
        assertEquals(3_000L, w.elapsed(10_500)) // 2.5 s + 0.5 s
        w = w.toggle(10_500)
        assertEquals(3_000L, w.base)
        assertEquals(3_000L, w.elapsed(50_000))
    }

    @Test
    fun lapsMeasureTheTimeSinceTheLastLap() {
        val start = Stopwatch().toggle(1_000)
        val lap1 = start.lap(3_500) // 2.5 s
        assertEquals(listOf(2_500L), lap1.laps)
        val lap2 = lap1.lap(4_000) // 0.5 s
        assertEquals(listOf(2_500L, 500L), lap2.laps)
        assertEquals(3_000L, lap2.elapsed(4_000))
        // Laps do not change the total time.
        assertEquals(3_000L, lap2.toggle(4_000).elapsed(9_000))
    }

    @Test
    fun lapWhileStoppedDoesNothing() {
        val stopped = Stopwatch().toggle(1_000).toggle(2_000)
        assertEquals(stopped, stopped.lap(3_000))
    }

    @Test
    fun lapsContinueAfterPauseAndResume() {
        var w = Stopwatch().toggle(0 + 1).lap(3_001) // lap 3.0 s
        w = w.toggle(5_001) // stop at 5.0 s
        w = w.toggle(20_001) // resume
        w = w.lap(22_001) // total is 7.0 s, last lap mark was at 3.0 s -> lap of 4.0 s
        assertEquals(listOf(3_000L, 4_000L), w.laps)
        assertEquals(7_000L, w.elapsed(22_001))
    }

    @Test
    fun hasDataIsTrueWhenRunningOrWhenTimeWasMeasured() {
        assertFalse(Stopwatch().hasData)
        assertTrue(Stopwatch().toggle(10).hasData)
        assertTrue(Stopwatch().toggle(10).toggle(20).hasData)
    }

    @Test
    fun toggleUsesOnlyTheGivenTimeSoStartAllCanShareOneReferencePoint() {
        // All watches created with the same start value show the same elapsed time.
        val t0 = 123_456L
        val a = Stopwatch(startedAt = t0)
        val b = Stopwatch(startedAt = t0)
        assertEquals(a.elapsed(t0 + 4_321), b.elapsed(t0 + 4_321))
        // Stopping one kid does not affect the other.
        val aStopped = a.toggle(t0 + 2_000)
        assertEquals(2_000L, aStopped.elapsed(t0 + 9_000))
        assertEquals(9_000L, b.elapsed(t0 + 9_000))
    }
}
