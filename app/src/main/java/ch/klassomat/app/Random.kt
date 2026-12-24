package ch.klassomat.app

import kotlin.random.Random

// --- Shared random logic. Every tool uses one Random; the animations only show the result. ---

/** All numbers from [from] to [to] (bounds included), each equally likely. */
fun randomNumbers(from: Int, to: Int, count: Int, random: Random = Random.Default): List<Int> =
    if (from > to || count <= 0) emptyList() else List(count) { random.nextInt(from, to + 1) }

/** [count] different numbers from [from]..[to], each equally likely, skipping [exclude]. */
fun uniqueNumbers(from: Int, to: Int, count: Int, exclude: Set<Int> = emptySet(), random: Random = Random.Default): List<Int> {
    if (from > to || count <= 0) return emptyList()
    val pool = (from..to).filterTo(ArrayList()) { it !in exclude }
    return takeShuffled(pool, count, random)
}

/** [count] different words from [words], each equally likely, skipping [exclude]. */
fun uniqueWords(words: List<String>, count: Int, exclude: Set<String> = emptySet(), random: Random = Random.Default): List<String> {
    if (count <= 0) return emptyList()
    return takeShuffled(words.filterTo(ArrayList()) { it !in exclude }, count, random)
}

/** Partial Fisher-Yates shuffle: returns [count] different elements of [pool], each equally likely. */
private fun <T> takeShuffled(pool: ArrayList<T>, count: Int, random: Random): List<T> {
    val n = minOf(count, pool.size)
    for (i in 0 until n) {
        val j = i + random.nextInt(pool.size - i)
        val swap = pool[i]
        pool[i] = pool[j]
        pool[j] = swap
    }
    return pool.subList(0, n).toList()
}

/** [count] independent dice, each 1..6, equally likely. */
fun rollFaces(count: Int, random: Random = Random.Default): List<Int> = List(count) { random.nextInt(1, 7) }

/** Fair coin: true = Kopf, false = Zahl. */
fun coinFlip(random: Random = Random.Default): Boolean = random.nextBoolean()

/** Index of the field under the pointer (top) when the wheel is turned clockwise by [rotation] degrees. */
fun wheelIndexAt(rotation: Float, count: Int): Int {
    if (count <= 0) return 0
    val a = ((-rotation % 360f) + 360f) % 360f
    return ((a / (360f / count)).toInt()) % count
}

/** Clockwise angle that brings field [index] under the pointer, after [turns] full turns. */
fun wheelTargetRotation(current: Float, count: Int, index: Int, turns: Int = 5): Float {
    if (count <= 0) return current
    val seg = 360f / count
    val center = (index + 0.5f) * seg
    val delta = ((-center - current) % 360f + 360f) % 360f
    return current + turns * 360f + delta
}

// --- Limits of the tools (all in one place) ---

const val NUMBER_LIMIT = 9999
const val BINGO_LIMIT = 999
const val BINGO_WORD_MAX = 200
const val BINGO_WORD_LENGTH = 40
const val BINGO_WORD_TEXT_MAX = 5000
const val DICE_MAX = 6
const val NUMBER_COUNT_MAX = 10

/**
 * Reads a Bingo word list: one word per line or separated by comma or semicolon. Trims words,
 * collapses inner whitespace, drops duplicates (ignoring case), shortens long words, stops at
 * [BINGO_WORD_MAX]. Empty parts are skipped.
 */
fun parseWordList(text: String): List<String> {
    val seen = HashSet<String>()
    val out = ArrayList<String>()
    for (part in text.split('\n', '\r', ',', ';')) {
        val word = part.trim().replace(Regex("\\s+"), " ").take(BINGO_WORD_LENGTH)
        if (word.isEmpty()) continue
        if (!seen.add(word.lowercase())) continue
        out += word
        if (out.size >= BINGO_WORD_MAX) break
    }
    return out
}

/** Keeps at most 4 digits, so a bound is always between 0 and 9999. */
fun numberInput(text: String): String = text.filter { it.isDigit() }.take(4)

/**
 * Error text for the two bounds, or null when they are usable. [min]..[max] is the allowed range,
 * for example 0..9999 for the random number and 1..999 for Bingo.
 */
fun rangeError(fromText: String, toText: String, min: Int = 0, max: Int = NUMBER_LIMIT): String? {
    val a = fromText.toIntOrNull()
    val b = toText.toIntOrNull()
    return when {
        a == null || b == null -> "Gib bei «Von» und «Bis» je eine Zahl ein."
        a < min || b < min || a > max || b > max -> "Die Grenzen müssen zwischen $min und $max liegen."
        a > b -> "Die untere Grenze muss kleiner oder gleich der oberen sein."
        else -> null
    }
}

/** The five tools of the Zufall tab. */
enum class RandomTool(val title: String) {
    Wheel("Glücksrad"), Dice("Würfel"), Number("Zufallszahl"), Bingo("Bingo"), Coin("Münzwurf"),
}
