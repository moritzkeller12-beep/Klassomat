package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RandomSessionTest {

    private val rnd = Random(42)

    // --- Shared random logic ---

    @Test
    fun randomNumbersStayInRangeAndIncludeBothBounds() {
        repeat(200) {
            val r = randomNumbers(3, 7, 5, rnd)
            assertEquals(5, r.size)
            assertTrue(r.all { it in 3..7 })
        }
        // With enough draws both bounds and every number in between appear.
        assertEquals(setOf(1, 2, 3, 4, 5, 6), randomNumbers(1, 6, 6000, rnd).toSet())
        assertEquals(listOf(4, 4, 4), randomNumbers(4, 4, 3, rnd))
        assertEquals(emptyList<Int>(), randomNumbers(5, 4, 3, rnd))
        assertEquals(emptyList<Int>(), randomNumbers(1, 9, 0, rnd))
    }

    @Test
    fun uniqueNumbersNeverRepeatAndSkipExcluded() {
        repeat(50) {
            val r = uniqueNumbers(1, 10, 4, setOf(2, 5, 9), rnd)
            assertEquals(4, r.size)
            assertEquals(4, r.toSet().size)
            assertTrue(r.none { it in setOf(2, 5, 9) })
            assertTrue(r.all { it in 1..10 })
        }
        // Whole range: every number exactly once.
        val all = uniqueNumbers(1, 10, 10, random = rnd)
        assertEquals((1..10).toSet(), all.toSet())
        assertEquals(10, all.size)
        // Smaller pool than requested: only what is left.
        assertEquals(listOf(3), uniqueNumbers(1, 3, 5, setOf(1, 2), rnd))
        assertEquals(emptyList<Int>(), uniqueNumbers(1, 3, 2, setOf(1, 2, 3), rnd))
        assertEquals(emptyList<Int>(), uniqueNumbers(6, 2, 1, random = rnd))
    }

    @Test
    fun uniqueNumbersAreUniform() {
        val counts = IntArray(5)
        repeat(5000) { counts[uniqueNumbers(1, 5, 1, random = rnd)[0] - 1]++ }
        counts.forEach { assertTrue("count $it", it in 850..1150) }
    }

    @Test
    fun diceAreUniformAndIndependent() {
        val faces = IntArray(6)
        val pairs = HashMap<Int, Int>()
        repeat(6000) {
            val d = rollFaces(2, rnd)
            assertEquals(2, d.size)
            d.forEach {
                assertTrue(it in 1..6)
                faces[it - 1]++
            }
            pairs.merge(d[0] * 10 + d[1], 1, Int::plus)
        }
        // 6000 rolls of two dice = 12000 faces, about 2000 per face.
        faces.forEach { assertTrue("face count $it", it in 1800..2200) }
        // All 36 combinations appear, none is far from the expected ~167.
        assertEquals(36, pairs.size)
        pairs.values.forEach { assertTrue("pair count $it", it in 100..240) }
        assertEquals(emptyList<Int>(), rollFaces(0, rnd))
    }

    @Test
    fun coinIsFair() {
        var heads = 0
        repeat(4000) { if (coinFlip(rnd)) heads++ }
        assertTrue("heads $heads", heads in 1850..2150)
    }

    @Test
    fun wheelResultLandsUnderThePointer() {
        for (n in 2..15) {
            for (i in 0 until n) {
                var current = 0f
                repeat(3) {
                    val target = wheelTargetRotation(current, n, i)
                    assertEquals(i, wheelIndexAt(target, n))
                    assertTrue(target > current)
                    current = target
                }
            }
        }
        // A full turn keeps the same field; negative angles work too.
        assertEquals(wheelIndexAt(37f, 6), wheelIndexAt(37f + 720f, 6))
        assertEquals(wheelIndexAt(0f, 4), wheelIndexAt(-360f, 4))
    }

    @Test
    fun wordListParsingHandlesLinesCommasAndDuplicates() {
        assertEquals(listOf("Apfel", "Birne", "Kirsche"), parseWordList(" Apfel \nBirne, Kirsche;"))
        assertEquals(listOf("Apfel", "Birne"), parseWordList("Apfel\napfel\n\nAPFEL, Birne"))
        assertEquals(listOf("zwei Wörter"), parseWordList("  zwei   Wörter  "))
        assertEquals(emptyList<String>(), parseWordList(" \n , ; "))
        assertEquals(BINGO_WORD_LENGTH, parseWordList("x".repeat(100))[0].length)
        val many = parseWordList((1..300).joinToString("\n") { "Wort $it" })
        assertEquals(BINGO_WORD_MAX, many.size)
        // uniqueWords keeps every word once and stops at the pool size.
        assertEquals(emptyList<String>(), uniqueWords(listOf("A"), 1, setOf("A"), rnd))
        assertEquals(listOf("B"), uniqueWords(listOf("A", "B"), 3, setOf("A"), rnd))
    }

    @Test
    fun numberInputKeepsAtMostFourDigits() {
        assertEquals("1234", numberInput("12a3-4"))
        assertEquals("1234", numberInput("123456"))
        assertEquals("", numberInput("abc"))
        assertEquals("0", numberInput("0"))
    }

    @Test
    fun rangeErrorNamesTheCause() {
        assertNull(rangeError("0", "9999"))
        assertNull(rangeError("7", "7"))
        assertEquals("Gib bei «Von» und «Bis» je eine Zahl ein.", rangeError("", "10"))
        assertEquals("Die untere Grenze muss kleiner oder gleich der oberen sein.", rangeError("10", "5"))
        assertEquals("Die Grenzen müssen zwischen 0 und 9999 liegen.", rangeError("0", "10000"))
        assertEquals("Die Grenzen müssen zwischen 1 und 999 liegen.", rangeError("0", "5", 1, BINGO_LIMIT))
    }

    @Test
    fun wheelFieldsSurviveJsonAndOldFilesGetTheDefaultWheel() {
        assertEquals(4, DEFAULT_WHEEL.size)
        assertEquals(4, DEFAULT_WHEEL.map { it.color }.toSet().size)
        val data = AppData(wheel = listOf(WheelField("Aufgabe", "★", 5), WheelField("Pause", "", 2)))
        assertEquals(data, appDataFromJson(data.toJson()))
        // Old backup without the wheel key: prepared wheel with four fields.
        assertEquals(DEFAULT_WHEEL, appDataFromJson("""{"classes":[]}""")!!.wheel)
        // Text and symbol are optional: a field may carry only a symbol or only its colour.
        val repaired = appDataFromJson("""{"wheel":[{"label":"","color":99},{"symbol":"★","color":1},{"label":"Lied","symbol":"♪","color":2},"kaputt"]}""")!!.wheel
        assertEquals(
            listOf(WheelField("", "", WHEEL_COLOR_COUNT - 1), WheelField("", "★", 1), WheelField("Lied", "♪", 2)),
            repaired,
        )
        // Empty list falls back to the default wheel.
        assertEquals(DEFAULT_WHEEL, appDataFromJson("""{"wheel":[]}""")!!.wheel)
    }
}
