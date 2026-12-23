package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SessionTest {

    private fun kids(n: Int) = (1..n).map { Kid(id = it, name = "Kind $it", level = (it % 5) + 1) }

    // --- GroupSession ---

    @Test
    fun buildShowsGroupsAndStartsTheMixingAnimation() {
        val s = GroupSession()
        assertTrue(s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random))
        assertEquals(2, s.groups?.size)
        assertTrue(s.shuffling)
        assertTrue(s.showingGroups)
        assertFalse(s.infeasible)
        assertEquals(1, s.shuffleRun)

        s.finishShuffle()
        assertFalse(s.shuffling)
        assertTrue(s.showingGroups)
    }

    @Test
    fun buildingAgainRestartsTheMixingTimer() {
        val s = GroupSession()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        s.finishShuffle()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        assertEquals(2, s.shuffleRun)
        assertTrue(s.shuffling)
    }

    @Test
    fun clearOrderHidesOrderAndKeepsGroups() {
        val s = GroupSession()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        s.finishShuffle()
        s.shuffleOrder(kids(6))
        assertNotNull(s.order)
        s.clearOrder()
        assertNull(s.order)
        assertTrue(s.showingGroups)
        assertNotNull(s.groups)
    }

    @Test
    fun adjustHidesGroupsButKeepsTheLastResult() {
        val s = GroupSession()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        s.finishShuffle()
        s.adjust()
        assertFalse(s.showingGroups)
        assertNotNull(s.groups)
        assertFalse(s.shuffling)
    }

    @Test
    fun infeasibleRulesAreReportedWithoutGroupsOrAnimation() {
        // Three kids who must all stay apart cannot share two groups.
        val a = Kid(1, "A", excluded = setOf(2, 3))
        val b = Kid(2, "B", excluded = setOf(1, 3))
        val c = Kid(3, "C", excluded = setOf(1, 2))
        val s = GroupSession()
        assertFalse(s.build(listOf(a, b, c), GroupRule.BySize(2), true, GenderMode.Random))
        assertTrue(s.infeasible)
        assertNull(s.groups)
        assertFalse(s.shuffling)
        assertFalse(s.showingGroups)
        assertEquals(0, s.shuffleRun)
    }

    @Test
    fun puzzleTakesOneKidFromEveryBaseGroupAndKeepsEveryone() {
        val base = listOf(
            listOf(Kid(1, "A"), Kid(2, "B"), Kid(3, "C")),
            listOf(Kid(4, "D"), Kid(5, "E"), Kid(6, "F")),
            listOf(Kid(7, "G"), Kid(8, "H"), Kid(9, "I")),
        )
        val puzzle = jigsawGroups(base)
        assertEquals(3, puzzle.size)
        assertEquals((1..9).toSet(), puzzle.flatten().map { it.id }.toSet())
        // The order follows the base groups: base group 1 first, then 2, then 3.
        assertEquals(listOf(1, 4, 7), puzzle[0].map { it.id })
        assertEquals(listOf(2, 5, 8), puzzle[1].map { it.id })
        assertEquals(listOf(3, 6, 9), puzzle[2].map { it.id })
        val baseOf = base.flatMapIndexed { i, g -> g.map { it.id to i } }.toMap()
        puzzle.forEach { group ->
            assertEquals(3, group.size)
            assertEquals(setOf(0, 1, 2), group.map { baseOf.getValue(it.id) }.toSet())
        }
        // Uneven groups: the last puzzle group is smaller, nobody is lost or doubled.
        val uneven = listOf(listOf(Kid(1, "A"), Kid(2, "B")), listOf(Kid(3, "C")), listOf(Kid(4, "D"), Kid(5, "E")))
        val smaller = jigsawGroups(uneven)
        assertEquals(listOf(3, 2), smaller.map { it.size })
        assertEquals(setOf(1, 2, 3, 4, 5), smaller.flatten().map { it.id }.toSet())
        assertEquals(listOf(1, 3, 4), smaller[0].map { it.id })
        assertEquals(listOf(2, 5), smaller[1].map { it.id })
        assertTrue(jigsawGroups(emptyList()).isEmpty())
        // Every kid knows its base group, so the puzzle cards can keep the base colours.
        val baseIndex = baseGroupIndex(base)
        assertEquals(base.flatten().map { it.id }.toSet(), baseIndex.keys)
        base.forEachIndexed { i, g -> g.forEach { assertEquals(i, baseIndex.getValue(it.id)) } }
        assertTrue(baseGroupIndex(null).isEmpty())
    }

    @Test
    fun puzzleCanBeSwitchedAndIsKeptWhileToggleBackAndForth() {
        val s = GroupSession()
        assertFalse(s.setPuzzle(true))
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        s.finishShuffle()
        assertFalse(s.puzzle)
        assertNull(s.puzzleGroups)

        assertTrue(s.setPuzzle(true))
        assertTrue(s.puzzle)
        assertEquals(3, s.puzzleGroups?.size)
        assertEquals(2, s.puzzleGroups?.first()?.size)
        val firstPuzzle = s.puzzleGroups
        assertEquals(kids(6).map { it.id }.toSet(), firstPuzzle?.flatten()?.map { it.id }?.toSet())

        s.setPuzzle(false)
        assertFalse(s.puzzle)
        assertEquals(firstPuzzle, s.puzzleGroups)
        s.setPuzzle(true)
        assertEquals(firstPuzzle, s.puzzleGroups)

        s.adjust()
        assertFalse(s.puzzle)
        assertNull(s.puzzleGroups)
    }

    @Test
    fun buildingInPuzzleModeKeepsPuzzleAndNormalBuildLeavesIt() {
        val s = GroupSession()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random, puzzle = true)
        assertTrue(s.puzzle)
        assertNotNull(s.puzzleGroups)
        s.finishShuffle()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random, puzzle = true)
        assertTrue(s.puzzle)
        assertEquals(3, s.puzzleGroups?.size)
        s.finishShuffle()
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        assertFalse(s.puzzle)
        assertNull(s.puzzleGroups)
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random, puzzle = true)
        s.clear()
        assertFalse(s.puzzle)
        assertNull(s.puzzleGroups)
    }

    @Test
    fun clearDropsTheResultAfterClassDataChanged() {
        val s = GroupSession()
        s.selectTab(1)
        s.build(kids(6), GroupRule.BySize(3), true, GenderMode.Random)
        s.clear()
        assertEquals(1, s.tab) // the chosen tab is not affected
        assertNull(s.groups)
        assertFalse(s.infeasible)
        assertFalse(s.shuffling)
        assertFalse(s.showingGroups)
        assertFalse(s.puzzle)
        assertNull(s.puzzleGroups)
    }

    @Test
    fun orderShufflesAllPresentKidsAndNeverRepeatsTwiceInARow() {
        val s = GroupSession()
        val kids = kids(5)
        assertNull(s.order)
        s.shuffleOrder(kids)
        assertEquals(kids.map { it.id }.toSet(), s.order?.map { it.id }?.toSet())
        assertEquals(5, s.order?.size)
        var previous = s.order?.map { it.id }
        repeat(10) {
            s.shuffleOrder(kids)
            val next = s.order?.map { it.id }
            assertEquals(kids.map { it.id }.toSet(), next?.toSet())
            assertNotEquals(previous, next)
            previous = next
        }
        s.clear()
        assertNull(s.order)
    }

    @Test
    fun randomOrderKeepsEveryKidAndHandlesSmallLists() {
        val kids = kids(4)
        val previous = kids.map { it.id }
        val next = randomOrder(kids, previous, Random(7))
        assertEquals(previous.toSet(), next.map { it.id }.toSet())
        assertNotEquals(previous, next.map { it.id })
        // With two kids the only other order is forced.
        val two = kids(2)
        assertEquals(listOf(2, 1), randomOrder(two, listOf(1, 2), Random(1)).map { it.id })
        assertEquals(listOf(1), randomOrder(kids(1)).map { it.id })
        assertEquals(emptyList<Kid>(), randomOrder(emptyList()))
    }

    @Test
    fun singleKidGivesOneGroupWithoutError() {
        // The button on the Gruppen tab stays disabled below two kids, so this only documents
        // that the algorithm itself never fails on a single kid.
        val s = GroupSession()
        assertTrue(s.build(kids(1), GroupRule.BySize(3), true, GenderMode.Random))
        assertEquals(listOf(listOf(1)), s.groups?.map { g -> g.map { it.id } })
        assertFalse(s.infeasible)
    }

    // --- DrawSession ---

    @Test
    fun drawPicksOnlyPresentKidsThatWereNotDrawnYet() {
        val all = kids(3)
        val absent = all[2]
        val present = all.take(2)
        val d = DrawSession()
        d.start(present)
        assertTrue(d.drawing)
        d.finish(present)
        assertFalse(d.drawing)
        val first = d.pickedId
        assertTrue(first != null && present.any { it.id == first })
        assertEquals(setOf(first), d.drawnIds)

        // Second draw takes the other present kid, never the absent one.
        d.start(present)
        d.finish(present)
        val second = d.pickedId
        assertTrue(second != null && second != first)
        assertEquals(present.map { it.id }.toSet(), d.drawnIds)
        assertFalse(absent.id in d.drawnIds)

        // Pool is empty: no animation starts and nothing changes.
        d.start(present)
        assertFalse(d.drawing)
        d.finish(present)
        assertEquals(present.map { it.id }.toSet(), d.drawnIds)
        assertEquals(second, d.pickedId)
    }

    @Test
    fun allKidsAreDrawnExactlyOnceBeforeThePoolIsEmpty() {
        val present = kids(5)
        val d = DrawSession()
        repeat(5) {
            d.start(present)
            assertTrue(d.drawing)
            d.finish(present)
        }
        assertEquals(present.map { it.id }.toSet(), d.drawnIds)
        d.start(present)
        assertFalse(d.drawing)
    }

    @Test
    fun startDoesNothingWithoutKidsInThePool() {
        val d = DrawSession()
        d.start(emptyList())
        assertFalse(d.drawing)
        d.finish(emptyList())
        assertNull(d.pickedId)
        assertTrue(d.drawnIds.isEmpty())
    }

    @Test
    fun resetBringsEveryKidBackIntoThePool() {
        val present = kids(2)
        val d = DrawSession()
        d.start(present)
        d.finish(present)
        d.reset()
        assertNull(d.pickedId)
        assertTrue(d.drawnIds.isEmpty())
        assertFalse(d.drawing)
        d.start(present)
        assertTrue(d.drawing)
    }

    @Test
    fun fairDrawPrefersKidsThatWereNotDrawnForLong() {
        // Kid 1 was drawn last round; kids 2 and 3 never: only 2 or 3 can be picked.
        val mixed = listOf(Kid(1, "A", lastPicked = 3), Kid(2, "B", lastPicked = 0), Kid(3, "C", lastPicked = 0))
        repeat(20) { assertTrue(pickFair(mixed, Random(it))!!.id in 2..3) }
        // Only kid 3 lags behind: it is picked every time.
        val one = listOf(Kid(1, "A", lastPicked = 2), Kid(2, "B", lastPicked = 2), Kid(3, "C", lastPicked = 1))
        repeat(20) { assertEquals(3, pickFair(one, Random(it))!!.id) }
        assertNull(pickFair(emptyList()))
    }

    @Test
    fun drawWithoutFairModeIgnoresTheHistory() {
        val list = listOf(Kid(1, "A", lastPicked = 5), Kid(2, "B", lastPicked = 5), Kid(3, "C", lastPicked = 0))
        // Fair: only the kid that was never drawn.
        repeat(20) { assertEquals(3, DrawSession(Random(it)).finish(list, fair = true)) }
        // Not fair: every kid can be drawn, regardless of the history.
        val picked = (0 until 40).map { DrawSession(Random(it)).finish(list, fair = false) }.toSet()
        assertEquals(setOf(1, 2, 3), picked)
    }

    @Test
    fun drawSessionReturnsThePickedKidForTheFairHistory() {
        val present = kids(3)
        val d = DrawSession(Random(3))
        d.start(present)
        val first = d.finish(present)
        assertTrue(first != null && present.any { it.id == first })
        assertEquals(first, d.pickedId)
        assertNull(DrawSession(Random(3)).finish(emptyList()))
    }

    @Test
    fun forgetDropsAKidFromDrawnListAndPickedKid() {
        val present = kids(2)
        val d = DrawSession()
        d.start(present)
        d.finish(present)
        val picked = d.pickedId!!
        d.forget(picked)
        assertNull(d.pickedId)
        assertTrue(d.drawnIds.isEmpty())
        // Forgetting a kid that is not part of the draw changes nothing.
        d.forget(99)
        assertNull(d.pickedId)
    }
}
