package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeSessionTest {

    private var clock = 1_000L
    private val session = TimeSession { clock }

    @Test
    fun toggleStartsAndStopsTheStopwatch() {
        assertFalse(session.timer(1).running)
        assertFalse(session.timer(1).hasData)

        session.toggle(1)
        clock += 2_500
        assertTrue(session.timer(1).running)
        assertEquals(2_500L, session.timer(1).elapsed(clock))

        session.toggle(1)
        clock += 1_000
        assertFalse(session.timer(1).running)
        assertTrue(session.timer(1).hasData)
        // Stopped: the time collected so far stays frozen.
        assertEquals(2_500L, session.timer(1).elapsed(clock))

        // Starting again continues from the stored time.
        session.toggle(1)
        clock += 500
        assertEquals(3_000L, session.timer(1).elapsed(clock))
    }

    @Test
    fun lapOnlyWorksWhileRunning() {
        session.lap(1)
        assertEquals(emptyList<Long>(), session.timer(1).laps)
        assertFalse(session.timer(1).hasData)

        session.toggle(1)
        clock += 1_000
        session.lap(1)
        clock += 2_000
        session.lap(1)
        assertEquals(listOf(1_000L, 2_000L), session.timer(1).laps)

        session.toggle(1)
        clock += 5_000
        session.lap(1)
        assertEquals(listOf(1_000L, 2_000L), session.timer(1).laps)
    }

    @Test
    fun timersAreIndependentPerKid() {
        session.toggle(1)
        clock += 1_000
        session.toggle(2)
        clock += 1_500
        assertEquals(2_500L, session.timer(1).elapsed(clock))
        assertEquals(1_500L, session.timer(2).elapsed(clock))
        session.reset(1)
        assertFalse(session.timer(1).hasData)
        assertTrue(session.timer(2).running)
    }

    @Test
    fun startAllClearsOldTimersAndStartsEveryKidAtTheSameMoment() {
        session.toggle(1)
        clock += 3_000
        session.lap(1)

        session.startAll(listOf(1, 2, 3))
        clock += 700
        for (id in 1..3) {
            assertTrue(session.timer(id).running)
            assertEquals(700L, session.timer(id).elapsed(clock))
            assertEquals(emptyList<Long>(), session.timer(id).laps)
        }
        // Absent kids are not in the list, so they get no stopwatch.
        assertFalse(session.timer(4).hasData)
    }

    @Test
    fun stopAllStopsRunningClocksAndKeepsTimes() {
        session.startAll(listOf(1, 2, 3))
        clock += 1_000
        session.toggle(2) // kid 2 stops early
        clock += 500
        session.lap(1)
        clock += 500
        session.stopAll()
        clock += 9_000
        assertFalse(session.timer(1).running)
        assertFalse(session.timer(2).running)
        assertFalse(session.timer(3).running)
        assertEquals(2_000L, session.timer(1).elapsed(clock))
        assertEquals(1_000L, session.timer(2).elapsed(clock))
        assertEquals(2_000L, session.timer(3).elapsed(clock))
        assertEquals(listOf(1_500L), session.timer(1).laps)
        // Starting again continues from the stored time.
        session.toggle(1)
        clock += 100
        assertEquals(2_100L, session.timer(1).elapsed(clock))
    }

    @Test
    fun continueAllResumesStoppedClocksAndKeepsTimes() {
        session.startAll(listOf(1, 2))
        clock += 1_000
        session.toggle(2) // kid 2 stops early
        clock += 500
        session.stopAll()
        clock += 5_000
        // Kid 3 has no stopwatch yet: it starts at zero.
        session.continueAll(listOf(1, 2, 3))
        clock += 300
        assertTrue(session.timer(1).running)
        assertTrue(session.timer(2).running)
        assertTrue(session.timer(3).running)
        assertEquals(1_800L, session.timer(1).elapsed(clock))
        assertEquals(1_300L, session.timer(2).elapsed(clock))
        assertEquals(300L, session.timer(3).elapsed(clock))
        // Continuing again while all run changes nothing.
        session.continueAll(listOf(1, 2, 3))
        clock += 100
        assertEquals(1_900L, session.timer(1).elapsed(clock))
    }

    @Test
    fun resetAllClearsEveryStopwatch() {
        session.startAll(listOf(1, 2))
        clock += 400
        session.resetAll()
        assertTrue(session.timers.isEmpty())
        assertFalse(session.timer(1).hasData)
        assertFalse(session.timer(2).hasData)
    }
}
