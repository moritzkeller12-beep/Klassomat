package ch.klassomat.app

/**
 * One stopwatch. [startedAt] is a monotonic time value (SystemClock.elapsedRealtime), 0 when
 * stopped. [base] is the time collected before the current run, [laps] the finished lap times.
 * Pure functions: every operation takes the current time as parameter.
 */
data class Stopwatch(
    val startedAt: Long = 0L,
    val base: Long = 0L,
    val lapBase: Long = 0L,
    val laps: List<Long> = emptyList(),
) {
    val running: Boolean get() = startedAt != 0L
    val hasData: Boolean get() = running || base > 0L || laps.isNotEmpty()

    fun elapsed(now: Long): Long = if (running) base + (now - startedAt).coerceAtLeast(0L) else base

    fun toggle(now: Long): Stopwatch =
        if (running) copy(startedAt = 0L, base = elapsed(now)) else copy(startedAt = now)

    fun lap(now: Long): Stopwatch {
        if (!running) return this
        val total = elapsed(now)
        return copy(lapBase = total, laps = laps + (total - lapBase))
    }
}
