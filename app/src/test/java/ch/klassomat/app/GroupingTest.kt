package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.random.Random

class GroupingTest {

    private fun kid(
        id: Int,
        level: Int = 3,
        preferred: Set<Int> = emptySet(),
        excluded: Set<Int> = emptySet(),
        gender: Gender = Gender.Male,
    ) = Kid(id, "Kind $id", level, preferred, excluded, gender)

    private fun kid(id: Int, level: Int, gender: Gender) = Kid(id, "Kind $id", level, emptySet(), emptySet(), gender)

    /** Links every rule in both directions, as the app does. */
    private fun linked(kids: List<Kid>): List<Kid> = kids.map { k ->
        k.copy(
            preferred = k.preferred + kids.filter { k.id in it.preferred }.map { it.id },
            excluded = k.excluded + kids.filter { k.id in it.excluded }.map { it.id },
        )
    }

    private fun group(kids: List<Kid>, rule: GroupRule, useStrength: Boolean, genderMode: GenderMode, rnd: Random) =
        Grouper.groups(kids, rule, useStrength, genderMode, rnd)

    private fun expectedGroupCount(n: Int, size: Int): Int =
        Math.round(n.toDouble() / size).toInt().coerceIn(1, n)

    private fun assertValidPartition(kids: List<Kid>, groups: List<List<Kid>>, groupSize: Int) {
        val k = expectedGroupCount(kids.size, groupSize)
        assertEquals("group count", k, groups.size)
        val flat = groups.flatten()
        assertEquals("every kid exactly once", kids.map { it.id }.sorted(), flat.map { it.id }.sorted())
        val sizes = groups.map { it.size }
        assertTrue("sizes differ by at most 1: $sizes", sizes.max() - sizes.min() <= 1)
        assertTrue("groups are not empty", sizes.min() >= 1)
    }

    private fun assertNoExclusionViolated(groups: List<List<Kid>>) {
        for (group in groups) {
            val ids = group.map { it.id }.toSet()
            for (k in group) {
                for (e in k.excluded) assertFalse("${k.id} and $e are excluded but together", e in ids)
            }
        }
    }

    @Test
    fun noKidsGivesEmptyResult() {
        val r = group(emptyList(), GroupRule.BySize(3), true, GenderMode.Random, Random(1))
        assertTrue(r.groups.isEmpty())
        assertFalse(r.infeasible)
    }

    @Test
    fun singleKidGetsOneGroup() {
        val r = group(listOf(kid(1)), GroupRule.BySize(4), true, GenderMode.Random, Random(1))
        assertEquals(listOf(listOf(1)), r.groups.map { g -> g.map { it.id } })
    }

    @Test
    fun sizesAreAsEqualAsPossible() {
        for (n in 2..31) {
            for (size in 2..6) {
                val kids = (1..n).map { kid(it) }
                val r = group(kids, GroupRule.BySize(size), true, GenderMode.Random, Random(n * 31 + size))
                assertFalse(r.infeasible)
                assertValidPartition(kids, r.groups, size)
            }
        }
    }

    @Test
    fun remainderIsSpreadEvenly() {
        val kids = (1..10).map { kid(it) }
        val r = group(kids, GroupRule.BySize(3), true, GenderMode.Random, Random(7))
        assertEquals(listOf(3, 3, 4), r.groups.map { it.size }.sorted())
    }

    @Test
    fun exclusionsAreNeverViolated() {
        val rnd = Random(42)
        repeat(60) {
            val n = 8 + rnd.nextInt(20)
            val excluded = Array(n) { HashSet<Int>() }
            repeat(n) {
                val a = rnd.nextInt(n)
                val b = rnd.nextInt(n)
                if (a != b && rnd.nextDouble() < 0.35) {
                    excluded[a] += b
                    excluded[b] += a
                }
            }
            val kids = linked((0 until n).map { i -> kid(i, 1 + rnd.nextInt(5), excluded = excluded[i]) })
            val size = 2 + rnd.nextInt(4)
            val r = group(kids, GroupRule.BySize(size), rnd.nextBoolean(), GenderMode.Random, rnd)
            if (!r.infeasible) {
                assertValidPartition(kids, r.groups, size)
                assertNoExclusionViolated(r.groups)
            }
        }
    }

    @Test
    fun exclusionTriangleIsInfeasibleForSizeTwoAndThree() {
        val kids = linked(listOf(kid(1, excluded = setOf(2, 3)), kid(2, excluded = setOf(3)), kid(3)))
        assertTrue(group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(1)).infeasible)
        assertTrue(group(kids, GroupRule.BySize(3), true, GenderMode.Random, Random(1)).infeasible)
    }

    @Test
    fun fourMutuallyExcludedKidsAreInfeasibleForPairs() {
        val kids = linked((1..4).map { i -> kid(i, excluded = (1..4).filter { it != i }.toSet()) })
        assertTrue(group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(3)).infeasible)
        // 7 kids in pairs give 4 groups (2,2,2,1): the four mutually excluded kids now fit.
        val others = linked((1..7).map { i -> kid(i, excluded = if (i <= 4) (1..4).filter { it != i }.toSet() else emptySet()) })
        repeat(10) { seed ->
            val r = group(others, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            assertFalse("solvable case reported as infeasible", r.infeasible)
            assertValidPartition(others, r.groups, 2)
            assertNoExclusionViolated(r.groups)
        }
    }

    @Test
    fun exclusionsThatForceAResultAreRespected() {
        // A-B excluded, C-D excluded, size 2: groups must be {A,C/B,D} style pairs, never A-B or C-D.
        val kids = linked(listOf(kid(1, excluded = setOf(2)), kid(2), kid(3, excluded = setOf(4)), kid(4)))
        repeat(30) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            assertFalse(r.infeasible)
            assertNoExclusionViolated(r.groups)
            assertValidPartition(kids, r.groups, 2)
        }
    }

    @Test
    fun preferredPartnersStayTogether() {
        val kids = linked(
            listOf(
                kid(1, preferred = setOf(2)), kid(2),
                kid(3, preferred = setOf(4)), kid(4),
            ),
        )
        repeat(40) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            val pairs = r.groups.map { g -> g.map { it.id }.sorted() }.sortedBy { it[0] }
            assertEquals(listOf(listOf(1, 2), listOf(3, 4)), pairs)
        }
    }

    @Test
    fun exclusionBeatsPreference() {
        // A prefers B but they are excluded: they must never be together, other kids fill the groups.
        val kids = linked(
            listOf(
                kid(1, preferred = setOf(2), excluded = setOf(2)),
                kid(2), kid(3), kid(4),
            ),
        )
        repeat(40) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            assertFalse(r.infeasible)
            assertNoExclusionViolated(r.groups)
            assertValidPartition(kids, r.groups, 2)
        }
    }

    @Test
    fun preferenceIsKeptWhenCompatibleWithExclusions() {
        // A prefers B, A excludes C: {A,B} is possible and must be chosen.
        val kids = linked(
            listOf(
                kid(1, preferred = setOf(2), excluded = setOf(3)),
                kid(2), kid(3), kid(4),
            ),
        )
        repeat(40) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            assertFalse(r.infeasible)
            assertNoExclusionViolated(r.groups)
            val together = r.groups.any { g -> g.map { it.id }.toSet() == setOf(1, 2) }
            assertTrue("A and B should be together", together)
        }
    }

    @Test
    fun strengthIsBalancedWhenEnabled() {
        val levels = listOf(5, 5, 5, 5, 1, 1, 1, 1)
        val kids = levels.mapIndexed { i, lv -> kid(i + 1, lv) }
        repeat(30) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            val sums = r.groups.map { g -> g.sumOf { it.level } }
            assertEquals("every pair sums to 6: $sums", listOf(6, 6, 6, 6), sums)
        }
    }

    @Test
    fun strengthIsBalancedForThreeKidGroups() {
        val levels = listOf(5, 5, 5, 5, 4, 4, 4, 4, 3, 3, 3, 3)
        val kids = levels.mapIndexed { i, lv -> kid(i + 1, lv) }
        repeat(20) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Random, Random(seed))
            val sums = r.groups.map { g -> g.sumOf { it.level } }
            assertEquals("every group sums to 12: $sums", listOf(12, 12, 12, 12), sums)
        }
    }

    @Test
    fun strengthCanBeIgnored() {
        val levels = listOf(5, 5, 5, 5, 5, 5, 1, 1, 1, 1, 1, 1)
        val kids = levels.mapIndexed { i, lv -> kid(i + 1, lv) }
        var sawUnbalanced = false
        repeat(60) { seed ->
            val r = group(kids, GroupRule.BySize(3), false, GenderMode.Random, Random(seed))
            assertFalse(r.infeasible)
            assertValidPartition(kids, r.groups, 3)
            val sums = r.groups.map { g -> g.sumOf { it.level } }
            if (sums.max() - sums.min() >= 3) sawUnbalanced = true
        }
        assertTrue("without strength setting the result should vary in strength", sawUnbalanced)
    }

    @Test
    fun resultsVaryBetweenRuns() {
        val kids = (1..12).map { kid(it) }
        val seen = HashSet<String>()
        repeat(20) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Random, Random(seed))
            seen += r.groups.map { g -> g.map { it.id }.sorted().joinToString(",") }.sorted().joinToString("|")
        }
        assertTrue("expected several different results, got ${seen.size}", seen.size > 3)
    }

    @Test
    fun preferencesWinOverBalance() {
        // Two strong-preference pairs and a strength mix: preference must be satisfied even if that
        // makes strength sums less balanced.
        val kids = linked(
            listOf(
                kid(1, 5, preferred = setOf(2)), kid(2, 5),
                kid(3, 1, preferred = setOf(4)), kid(4, 1),
                kid(5, 3), kid(6, 3),
            ),
        )
        repeat(20) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Random, Random(seed))
            val groups = r.groups.map { g -> g.map { it.id }.toSet() }.toSet()
            assertTrue("1 and 2 together", groups.any { 1 in it && 2 in it })
            assertTrue("3 and 4 together", groups.any { 3 in it && 4 in it })
        }
    }

    @Test
    fun separateModeBuildsSingleGenderGroups() {
        val kids = (1..12).map { i -> kid(i, 3, if (i <= 6) Gender.Male else Gender.Female) }
        repeat(15) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Separate, Random(seed))
            assertFalse(r.infeasible)
            assertValidPartition(kids, r.groups, 3)
            assertTrue("every group has one gender: ${r.groups.map { g -> g.map { it.gender.short } }}",
                r.groups.all { g -> g.map { it.gender }.toSet().size == 1 })
            assertEquals(6, r.groups.sumOf { g -> g.count { it.gender == Gender.Male } })
        }
    }

    @Test
    fun separateModeSplitsUnevenClassesIntoOwnGroups() {
        // 4 boys and 3 girls with size 2: boys get two pairs, girls get a pair and a single.
        val kids = (1..7).map { i -> kid(i, 3, if (i <= 4) Gender.Male else Gender.Female) }
        repeat(10) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Separate, Random(seed))
            assertFalse(r.infeasible)
            assertEquals(r.groups.flatten().map { it.id }.sorted(), kids.map { it.id }.sorted())
            assertTrue(r.groups.all { g -> g.map { it.gender }.toSet().size == 1 })
            val sizes = r.groups.map { it.size }.sorted()
            assertEquals(listOf(1, 2, 2, 2), sizes)
        }
    }

    @Test
    fun separateModeKeepsGroupSizesEvenAcrossGenders() {
        // 4 boys and 1 girl with group size 3 must not give one group of 4 and one single.
        val kids = (1..5).map { i -> kid(i, 3, if (i <= 4) Gender.Male else Gender.Female) }
        repeat(10) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Separate, Random(seed))
            assertFalse(r.infeasible)
            assertEquals(listOf(1, 2, 2), r.groups.map { it.size }.sorted())
            assertTrue(r.groups.all { g -> g.map { it.gender }.toSet().size == 1 })
            assertEquals(kids.map { it.id }.sorted(), r.groups.flatten().map { it.id }.sorted())
        }
    }

    @Test
    fun separateModeStillRespectsExclusionsAndPartners() {
        val kids = linked(
            listOf(
                kid(1, gender = Gender.Male, preferred = setOf(2)), kid(2), kid(3), kid(4),
                kid(5, gender = Gender.Female, excluded = setOf(6)), kid(6), kid(7), kid(8),
            ),
        )
        repeat(20) { seed ->
            val r = group(kids, GroupRule.BySize(2), true, GenderMode.Separate, Random(seed))
            assertFalse(r.infeasible)
            assertNoExclusionViolated(r.groups)
            assertTrue(r.groups.all { g -> g.map { it.gender }.toSet().size == 1 })
            assertTrue(r.groups.any { g -> g.map { it.id }.toSet() == setOf(1, 2) })
        }
    }

    @Test
    fun mixedModeSpreadsBothGendersOverAllGroups() {
        val kids = (1..12).map { i -> kid(i, 3, if (i <= 6) Gender.Male else Gender.Female) }
        repeat(15) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Mixed, Random(seed))
            assertFalse(r.infeasible)
            assertValidPartition(kids, r.groups, 3)
            val boysPerGroup = r.groups.map { g -> g.count { it.gender == Gender.Male } }.sorted()
            assertEquals("boys spread evenly: $boysPerGroup", listOf(1, 1, 2, 2), boysPerGroup)
            val girlsPerGroup = r.groups.map { g -> g.count { it.gender == Gender.Female } }.sorted()
            assertEquals(listOf(1, 1, 2, 2), girlsPerGroup)
        }
    }

    @Test
    fun mixedModeUsesBothGendersInEveryGroupWhenPossible() {
        // 14 kids (8 boys, 6 girls), group size 4 -> 4 groups of sizes 4, 4, 3, 3.
        // The best mix gives every group exactly 2 boys.
        val kids = (1..14).map { i -> kid(i, 3, if (i <= 8) Gender.Male else Gender.Female) }
        repeat(15) { seed ->
            val r = group(kids, GroupRule.BySize(4), true, GenderMode.Mixed, Random(seed))
            assertFalse(r.infeasible)
            assertValidPartition(kids, r.groups, 4)
            val boysPerGroup = r.groups.map { g -> g.count { it.gender == Gender.Male } }
            assertEquals("boys per group: $boysPerGroup", listOf(2, 2, 2, 2), boysPerGroup)
            val girlsPerGroup = r.groups.map { g -> g.count { it.gender == Gender.Female } }.sorted()
            assertEquals(listOf(1, 1, 2, 2), girlsPerGroup)
        }
    }

    @Test
    fun randomModeIgnoresGender() {
        val kids = (1..12).map { i -> kid(i, 3, if (i <= 6) Gender.Male else Gender.Female) }
        var sawSingleGenderGroup = false
        repeat(40) { seed ->
            val r = group(kids, GroupRule.BySize(3), true, GenderMode.Random, Random(seed))
            assertValidPartition(kids, r.groups, 3)
            if (r.groups.any { g -> g.map { it.gender }.toSet().size == 1 }) sawSingleGenderGroup = true
        }
        assertTrue("random mode should sometimes produce single-gender groups", sawSingleGenderGroup)
    }

    @Test
    fun fixedGroupCountGivesExactlyThatManyGroups() {
        for (n in 3..20) {
            for (k in 1..n) {
                val kids = (1..n).map { kid(it) }
                val r = group(kids, GroupRule.ByCount(k), true, GenderMode.Random, Random(n * 17 + k))
                assertFalse(r.infeasible)
                assertEquals("groups for n=$n k=$k", k, r.groups.size)
                assertEquals(kids.map { it.id }.sorted(), r.groups.flatten().map { it.id }.sorted())
                val sizes = r.groups.map { it.size }
                assertTrue("sizes differ by at most 1: $sizes", sizes.max() - sizes.min() <= 1)
            }
        }
    }

    @Test
    fun fixedGroupCountWorksWithSeparateGenders() {
        val kids = (1..11).map { i -> kid(i, 3, if (i <= 6) Gender.Male else Gender.Female) }
        for (k in 2..9) {
            for (seed in 0..4) {
                val r = group(kids, GroupRule.ByCount(k), true, GenderMode.Separate, Random(seed * 13 + k))
                assertFalse(r.infeasible)
                assertEquals("groups for k=$k", k, r.groups.size)
                assertTrue(r.groups.all { g -> g.map { it.gender }.toSet().size == 1 })
                assertEquals(kids.map { it.id }.sorted(), r.groups.flatten().map { it.id }.sorted())
                // Pure gender groups cannot always be even: 6 boys and 5 girls in 3 groups leave 5, 3, 3.
                val sizes = r.groups.map { it.size }
                assertTrue("sizes for k=$k: $sizes", sizes.max() - sizes.min() <= if (k == 3) 2 else 1)
            }
        }
    }

    @Test
    fun previewSizesMatchTheRealGroupsInEveryMode() {
        assertEquals(listOf(3, 3, 3, 2), Grouper.sizesFor((1..11).map { kid(it) }, GroupRule.BySize(3)))
        assertEquals(listOf(4, 4, 3, 3), Grouper.sizesFor((1..14).map { kid(it) }, GroupRule.ByCount(4)))
        assertEquals(listOf(4, 3), Grouper.sizesFor((1..7).map { kid(it, 3, if (it <= 4) Gender.Male else Gender.Female) }, GroupRule.BySize(3), GenderMode.Separate))
        assertEquals(listOf(2, 2, 1), Grouper.sizesFor((1..5).map { kid(it, 3, if (it <= 4) Gender.Male else Gender.Female) }, GroupRule.BySize(3), GenderMode.Separate))
        assertEquals(emptyList<Int>(), Grouper.sizesFor(emptyList(), GroupRule.BySize(3)))
        val classes = listOf(
            (1..11).map { i -> kid(i, 3, if (i <= 6) Gender.Male else Gender.Female) },
            (1..7).map { i -> kid(i, 3, if (i <= 4) Gender.Male else Gender.Female) },
            (1..5).map { i -> kid(i, 3, if (i <= 4) Gender.Male else Gender.Female) },
            (1..12).map { kid(it) },
        )
        for (kids in classes) {
            for (mode in GenderMode.entries) {
                for (size in 2..5) {
                    val plan = Grouper.sizesFor(kids, GroupRule.BySize(size), mode)
                    val real = Grouper.groups(kids, GroupRule.BySize(size), true, mode, Random(kids.size * 7 + size)).groups.map { it.size }.sortedDescending()
                    assertEquals("preview for n=${kids.size} size=$size mode=$mode", real, plan)
                }
                for (k in 1..kids.size) {
                    val plan = Grouper.sizesFor(kids, GroupRule.ByCount(k), mode)
                    val real = Grouper.groups(kids, GroupRule.ByCount(k), true, mode, Random(kids.size * 5 + k)).groups.map { it.size }.sortedDescending()
                    assertEquals("preview for n=${kids.size} k=$k mode=$mode", real, plan)
                }
            }
        }
    }

    @Test
    fun varianceOfBalancedGroupingIsSmall() {
        val rnd = Random(9)
        repeat(25) { attempt ->
            val n = 24
            val kids = (1..n).map { kid(it, 1 + rnd.nextInt(5)) }
            val r = group(kids, GroupRule.BySize(4), true, GenderMode.Random, Random(attempt))
            val sums = r.groups.map { g -> g.sumOf { it.level } }
            val mean = sums.average()
            val spread = sums.maxOf { abs(it - mean) }
            assertTrue("spread too large: $sums", spread <= 2.0)
        }
    }
}
