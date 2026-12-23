package ch.klassomat.app

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Builds random groups from the class list.
 *
 * Priority: 1) exclusions are never violated, 2) preferred partners stay together as often as
 * possible, 3) gender mix (only in [GenderMode.Mixed]), 4) group strength (if enabled),
 * 5) everything else is random. [GenderMode.Separate] puts boys and girls into their own groups.
 * If no valid assignment exists, [Result.infeasible] is true.
 */
object Grouper {

    class Result(val groups: List<List<Kid>>, val infeasible: Boolean = false)

    private const val GREEDY_ATTEMPTS = 20
    private const val REPAIR_RESTARTS = 12
    private const val REPAIR_STEPS = 250
    private const val IMPROVE_PASSES = 200
    private const val EPS = 1e-9

    /**
     * Builds the groups according to [rule]: [GroupRule.BySize] targets kids per group,
     * [GroupRule.ByCount] asks for exactly that many groups (as far as the kids allow).
     */
    fun groups(
        kids: List<Kid>,
        rule: GroupRule,
        useStrength: Boolean,
        genderMode: GenderMode = GenderMode.Random,
        rnd: Random = Random.Default,
    ): Result {
        if (kids.isEmpty()) return Result(emptyList())
        if (genderMode == GenderMode.Separate) {
            val parts = separateParts(kids)
            val counts = separateCounts(IntArray(parts.size) { parts[it].size }, rule)
            val out = ArrayList<List<Kid>>()
            for (i in parts.indices) {
                val groups = partition(parts[i], counts[i], useStrength, mixed = false, rnd)
                    ?: return Result(emptyList(), infeasible = true)
                out += groups
            }
            return Result(out.shuffled(rnd))
        }
        val k = totalGroups(kids.size, rule)
        val out = partition(kids, k, useStrength, mixed = genderMode == GenderMode.Mixed, rnd)
            ?: return Result(emptyList(), infeasible = true)
        return Result(out)
    }

    /**
     * Group sizes that [groups] will produce for [kids] (same rules, including «Getrennt»),
     * large groups first. Used for the preview in the setup screen.
     */
    fun sizesFor(kids: List<Kid>, rule: GroupRule, genderMode: GenderMode = GenderMode.Random): List<Int> {
        if (kids.isEmpty()) return emptyList()
        if (genderMode == GenderMode.Separate) {
            val parts = separateParts(kids)
            val sizes = IntArray(parts.size) { parts[it].size }
            val counts = separateCounts(sizes, rule)
            return parts.indices.flatMap { i -> partitionSizes(sizes[i], counts[i]) }.sortedDescending()
        }
        return partitionSizes(kids.size, totalGroups(kids.size, rule))
    }

    private fun separateParts(kids: List<Kid>): List<List<Kid>> = listOf(
        kids.filter { it.gender == Gender.Female },
        kids.filter { it.gender == Gender.Male },
    ).filter { it.isNotEmpty() }

    private fun totalGroups(n: Int, rule: GroupRule): Int = when (rule) {
        is GroupRule.ByCount -> rule.count.coerceIn(1, n)
        is GroupRule.BySize -> numberOfGroups(n, rule.size)
    }

    private fun numberOfGroups(n: Int, groupSize: Int): Int =
        (n.toDouble() / groupSize.coerceAtLeast(1)).roundToInt().coerceIn(1, n)

    /** Groups per gender part ([sizes] = kids in each part) for the chosen [rule]. */
    private fun separateCounts(sizes: IntArray, rule: GroupRule): IntArray = when (rule) {
        is GroupRule.ByCount -> countsForParts(sizes, rule.count)
        is GroupRule.BySize -> separateSizeCounts(sizes, rule.size)
    }

    /** Groups per gender part for a target [groupSize], balanced across the parts. */
    private fun separateSizeCounts(sizes: IntArray, groupSize: Int): IntArray {
        val counts = IntArray(sizes.size) { numberOfGroups(sizes[it], groupSize) }
        // Keep all groups about the same size across both genders: e.g. 4 boys and 1 girl in
        // groups of 3 become two pairs of boys plus the girl alone, not 4 boys plus 1 girl.
        while (true) {
            val largest = sizes.indices.maxOf { ceilDiv(sizes[it], counts[it]) }
            val smallest = sizes.indices.minOf { sizes[it] / counts[it] }
            if (largest - smallest <= 1) break
            val split = sizes.indices
                .filter { ceilDiv(sizes[it], counts[it]) == largest && counts[it] < sizes[it] }
                .maxByOrNull { sizes[it] } ?: break
            counts[split]++
        }
        return counts
    }

    /** Sizes of [n] kids in [k] groups: as equal as possible, larger groups first. */
    private fun partitionSizes(n: Int, k: Int): List<Int> {
        val base = n / k
        val rem = n % k
        return List(k) { base + if (it < rem) 1 else 0 }
    }

    /**
     * Groups per gender part ([sizes] = kids in each part) for a fixed total [target]. The parts
     * keep the total; groups are moved between the parts while that makes their sizes more even.
     */
    private fun countsForParts(sizes: IntArray, target: Int): IntArray {
        val total = sizes.sum()
        val k = target.coerceIn(sizes.size, total)
        val counts = IntArray(sizes.size) { maxOf(1, (k.toDouble() * sizes[it] / total).roundToInt()) }
        while (counts.sum() < k) {
            val i = sizes.indices.filter { counts[it] < sizes[it] }.maxByOrNull { sizes[it].toDouble() / counts[it] } ?: break
            counts[i]++
        }
        while (counts.sum() > k) {
            val i = sizes.indices.filter { counts[it] > 1 }.minByOrNull { sizes[it].toDouble() / counts[it] } ?: break
            counts[i]--
        }
        while (true) {
            var bestDelta = -EPS
            var from = -1
            var to = -1
            for (a in sizes.indices) {
                if (counts[a] <= 1) continue
                for (b in sizes.indices) {
                    if (a == b || counts[b] >= sizes[b]) continue
                    val sa = sizes[a].toDouble()
                    val sb = sizes[b].toDouble()
                    val delta = sa * sa / (counts[a] - 1) + sb * sb / (counts[b] + 1) - sa * sa / counts[a] - sb * sb / counts[b]
                    if (delta < bestDelta) {
                        bestDelta = delta; from = a; to = b
                    }
                }
            }
            if (from < 0) break
            counts[from]--
            counts[to]++
        }
        return counts
    }

    private fun ceilDiv(a: Int, b: Int): Int = (a + b - 1) / b

    private fun isBetter(p1: Int, m1: Double, v1: Double, p2: Int, m2: Double, v2: Double): Boolean =
        p1 > p2 || (p1 == p2 && (m1 < m2 - EPS || (abs(m1 - m2) <= EPS && v1 < v2 - EPS)))

    /** Groups [kids] into exactly [k] groups. Returns null when exclusions make this impossible. */
    private fun partition(kids: List<Kid>, k: Int, useStrength: Boolean, mixed: Boolean, rnd: Random): List<List<Kid>>? {
        val n = kids.size
        val target = partitionSizes(n, k).toIntArray()
        val index = HashMap<Int, Int>(n * 2)
        kids.forEachIndexed { i, kid -> index[kid.id] = i }

        // Symmetric adjacency lists. A pair that is both preferred and excluded counts as excluded.
        val pref = Array(n) { HashSet<Int>() }
        val excl = Array(n) { HashSet<Int>() }
        for (i in 0 until n) {
            for (id in kids[i].excluded) {
                val j = index[id] ?: continue
                if (j != i) { excl[i] += j; excl[j] += i }
            }
        }
        for (i in 0 until n) {
            for (id in kids[i].preferred) {
                val j = index[id] ?: continue
                if (j != i && j !in excl[i]) { pref[i] += j; pref[j] += i }
            }
        }
        val prefAdj = Array(n) { pref[it].toIntArray() }
        val exclAdj = Array(n) { excl[it].toIntArray() }
        val level = IntArray(n) { kids[it].level.coerceIn(1, MAX_LEVEL) }
        val mean = if (useStrength) level.sum().toDouble() / k else 0.0

        // Gender: boys per group should match the share of boys in the class (only in mixed mode).
        val boy = BooleanArray(n) { kids[it].gender == Gender.Male }
        val boyShare = if (mixed) boy.count { it }.toDouble() / n else 0.0
        val g = IntArray(n)

        fun canJoin(a: Int, targetGroup: Int, leaving: Int): Boolean {
            for (m in exclAdj[a]) if (m != leaving && g[m] == targetGroup) return false
            return true
        }

        fun conflictCount(group: Int): Int {
            var c = 0
            for (u in 0 until n) if (g[u] == group) for (m in exclAdj[u]) if (g[m] == group) c++
            return c / 2
        }

        fun prefPairs(): Int {
            var c = 0
            for (a in 0 until n) {
                val ga = g[a]
                for (m in prefAdj[a]) if (m > a && g[m] == ga) c++
            }
            return c
        }

        fun mixCost(): Double {
            if (!mixed) return 0.0
            val boys = IntArray(k)
            for (i in 0 until n) if (boy[i]) boys[g[i]]++
            var cost = 0.0
            for (group in 0 until k) {
                val d = boys[group] - target[group] * boyShare
                cost += d * d
            }
            return cost
        }

        fun variance(): Double {
            if (!useStrength) return 0.0
            val sums = DoubleArray(k)
            for (i in 0 until n) sums[g[i]] += level[i]
            var v = 0.0
            for (s in sums) {
                val d = s - mean
                v += d * d
            }
            return v
        }

        /** Random greedy placement, most constrained kids first. Respects exclusions and capacities. */
        fun greedy(): Boolean {
            val count = IntArray(k)
            g.fill(-1)
            for (i in shuffled(n, rnd).sortedByDescending { exclAdj[it].size }) {
                var chosen = -1
                var fewest = Int.MAX_VALUE
                var ties = 0
                for (group in 0 until k) {
                    if (count[group] >= target[group] || !canJoin(i, group, -1)) continue
                    val c = count[group]
                    if (c < fewest) {
                        fewest = c; chosen = group; ties = 1
                    } else if (c == fewest && rnd.nextInt(++ties) == 0) {
                        chosen = group
                    }
                }
                if (chosen < 0) return false
                g[i] = chosen
                count[chosen]++
            }
            return true
        }

        /** Min-conflicts search with swaps; only used when greedy placement gets stuck. */
        fun repair(): Boolean {
            repeat(REPAIR_RESTARTS) {
                val order = shuffled(n, rnd)
                g.fill(-1)
                var pos = 0
                for (group in shuffled(k, rnd)) repeat(target[group]) { g[order[pos++]] = group }
                val conf = IntArray(k) { conflictCount(it) }
                var total = conf.sum()
                var step = 0
                while (total > 0 && step < REPAIR_STEPS) {
                    step++
                    // A random kid that sits next to an excluded kid.
                    var a = -1
                    var seen = 0
                    for (u in 0 until n) {
                        if (exclAdj[u].any { g[it] == g[u] } && rnd.nextInt(++seen) == 0) a = u
                    }
                    if (a < 0) break
                    val x = g[a]
                    var bestB = -1
                    var bestDelta = Int.MAX_VALUE
                    var ties = 0
                    for (b in 0 until n) {
                        val y = g[b]
                        if (y == x) continue
                        g[a] = y; g[b] = x
                        val delta = conflictCount(x) + conflictCount(y) - conf[x] - conf[y]
                        g[a] = x; g[b] = y
                        if (delta < bestDelta) {
                            bestDelta = delta; bestB = b; ties = 1
                        } else if (delta == bestDelta && rnd.nextInt(++ties) == 0) {
                            bestB = b
                        }
                    }
                    if (bestB < 0) break // only one group: nothing to swap
                    if (bestDelta >= 0) {
                        // No improving swap: take a random swap to leave the dead end.
                        var t = 0
                        for (b in 0 until n) if (g[b] != x && rnd.nextInt(++t) == 0) bestB = b
                    }
                    val y = g[bestB]
                    g[a] = y; g[bestB] = x
                    conf[x] = conflictCount(x)
                    conf[y] = conflictCount(y)
                    total = conf.sum()
                }
                if (total == 0) return true
            }
            return false
        }

        /**
         * Local search with improving swaps. Order: more preferred pairs, then a better gender mix,
         * then a more even strength balance.
         */
        fun improve() {
            val sum = IntArray(k)
            val boys = IntArray(k)
            for (i in 0 until n) {
                sum[g[i]] += level[i]
                if (boy[i]) boys[g[i]]++
            }
            repeat(IMPROVE_PASSES) {
                var found = false
                var bestA = -1
                var bestB = -1
                var bestDp = 0
                var bestDm = 0.0
                var bestDv = 0.0
                var ties = 0
                for (a in 0 until n) {
                    val x = g[a]
                    for (b in a + 1 until n) {
                        val y = g[b]
                        if (x == y) continue
                        if (!canJoin(a, y, b) || !canJoin(b, x, a)) continue
                        var dp = 0
                        for (m in prefAdj[a]) {
                            val gm = g[m]
                            if (gm == y) dp++ else if (gm == x) dp--
                        }
                        for (m in prefAdj[b]) {
                            val gm = g[m]
                            if (gm == x) dp++ else if (gm == y) dp--
                        }
                        if (b in pref[a]) dp -= 2 // a and b stay apart when they swap groups
                        var dm = 0.0
                        if (mixed) {
                            val ix = target[x] * boyShare
                            val iy = target[y] * boyShare
                            val ox = boys[x] - ix
                            val oy = boys[y] - iy
                            val nx = ox + (if (boy[b]) 1 else 0) - (if (boy[a]) 1 else 0)
                            val ny = oy + (if (boy[a]) 1 else 0) - (if (boy[b]) 1 else 0)
                            dm = nx * nx + ny * ny - ox * ox - oy * oy
                        }
                        var dv = 0.0
                        if (useStrength) {
                            val sx = sum[x] - level[a] + level[b]
                            val sy = sum[y] - level[b] + level[a]
                            val ox = sum[x] - mean
                            val oy = sum[y] - mean
                            val nx = sx - mean
                            val ny = sy - mean
                            dv = nx * nx + ny * ny - ox * ox - oy * oy
                        }
                        val better = if (!found) {
                            dp > 0 || (dp == 0 && (dm < -EPS || (abs(dm) <= EPS && dv < -EPS)))
                        } else {
                            isBetter(dp, dm, dv, bestDp, bestDm, bestDv)
                        }
                        if (better) {
                            found = true
                            bestA = a; bestB = b; bestDp = dp; bestDm = dm; bestDv = dv; ties = 1
                        } else if (found && dp == bestDp && abs(dm - bestDm) <= EPS && abs(dv - bestDv) <= EPS && rnd.nextInt(++ties) == 0) {
                            bestA = a; bestB = b
                        }
                    }
                }
                if (!found) return
                val x = g[bestA]
                val y = g[bestB]
                g[bestA] = y; g[bestB] = x
                sum[x] += level[bestB] - level[bestA]
                sum[y] += level[bestA] - level[bestB]
                boys[x] += (if (boy[bestB]) 1 else 0) - (if (boy[bestA]) 1 else 0)
                boys[y] += (if (boy[bestA]) 1 else 0) - (if (boy[bestB]) 1 else 0)
            }
        }

        var best: IntArray? = null
        var bestPairs = -1
        var bestMix = Double.MAX_VALUE
        var bestVar = Double.MAX_VALUE
        repeat(GREEDY_ATTEMPTS) {
            if (greedy()) {
                improve()
                val pairs = prefPairs()
                val m = mixCost()
                val v = variance()
                if (best == null || isBetter(pairs, m, v, bestPairs, bestMix, bestVar)) {
                    best = g.copyOf()
                    bestPairs = pairs
                    bestMix = m
                    bestVar = v
                }
            }
        }
        if (best == null && repair()) {
            improve()
            best = g.copyOf()
        }
        val assignment = best ?: return null
        return List(k) { group ->
            kids.indices.filter { assignment[it] == group }.map { kids[it] }.shuffled(rnd)
        }.filter { it.isNotEmpty() }.shuffled(rnd)
    }
}

/** Fisher-Yates shuffle of 0 until n. */
internal fun shuffled(n: Int, rnd: Random): IntArray {
    val a = IntArray(n) { it }
    for (i in n - 1 downTo 1) {
        val j = rnd.nextInt(i + 1)
        val t = a[i]; a[i] = a[j]; a[j] = t
    }
    return a
}

/** Maps every kid id to the index of its base group; used for the puzzle colours. */
fun baseGroupIndex(groups: List<List<Kid>>?): Map<Int, Int> =
    groups.orEmpty().flatMapIndexed { index, kids -> kids.map { it.id to index } }.toMap()

/**
 * Jigsaw / expert method: the first puzzle group gets the first kid of every base group, the
 * second gets the second kid and so on. The kids keep the order of their base groups: the kid
 * from base group 1 comes first, then the kid from base group 2, and so on. Every kid appears once.
 */
fun jigsawGroups(groups: List<List<Kid>>): List<List<Kid>> {
    val rounds = groups.maxOfOrNull { it.size } ?: 0
    return (0 until rounds).map { i -> groups.mapNotNull { it.getOrNull(i) } }
}

/** Random order of [kids]; never the same order as [previous] twice in a row when there is a choice. */
fun randomOrder(kids: List<Kid>, previous: List<Int>? = null, random: Random = Random.Default): List<Kid> {
    if (kids.size < 2) return kids
    var next = kids.shuffled(random)
    var guard = 0
    while (next.map { it.id } == previous && guard++ < 8) next = kids.shuffled(random)
    return next
}

/** Picks the kid that was not drawn for the longest time (smallest lastPicked), random among ties. */
fun pickFair(pool: List<Kid>, random: Random = Random.Default): Kid? {
    if (pool.isEmpty()) return null
    val oldest = pool.minOf { it.lastPicked }
    val candidates = pool.filter { it.lastPicked == oldest }
    return candidates[random.nextInt(candidates.size)]
}

/** Picks one kid uniformly from [pool], regardless of history. */
fun pickUniform(pool: List<Kid>, random: Random = Random.Default): Kid? =
    if (pool.isEmpty()) null else pool[random.nextInt(pool.size)]
