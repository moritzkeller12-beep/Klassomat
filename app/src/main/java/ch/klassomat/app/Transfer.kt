package ch.klassomat.app

/** Result of reading a CSV file: the kids to import and the number of skipped lines. */
data class CsvImport(val kids: List<NewKid>, val skipped: Int)

/** Writes kids as CSV: `Name;Geschlecht;Stärke` (semicolon = separator Swiss Excel expects). */
fun kidsToCsv(kids: List<Kid>): String = buildString {
    append("Name;Geschlecht;Stärke\r\n")
    for (k in kids) append(csvCell(k.name)).append(';').append(k.gender.short).append(';').append(k.level).append("\r\n")
}

private fun csvCell(value: String): String =
    if (value.any { it == ';' || it == ',' || it == '"' || it == '\n' || it == '\r' })
        "\"" + value.replace("\"", "\"\"") + "\"" else value

/** Splits one CSV line at [delimiter], respecting double quotes. */
private fun splitCsvLine(line: String, delimiter: Char): List<String> {
    val out = ArrayList<String>()
    val cur = StringBuilder()
    var quoted = false
    var i = 0
    while (i < line.length) {
        val ch = line[i]
        if (quoted && ch == '"' && i + 1 < line.length && line[i + 1] == '"') {
            cur.append('"'); i++
        } else if (ch == '"') {
            quoted = !quoted
        } else if (!quoted && ch == delimiter) {
            out += cur.toString(); cur.setLength(0)
        } else {
            cur.append(ch)
        }
        i++
    }
    out += cur.toString()
    return out
}

private fun detectDelimiter(line: String): Char =
    listOf(';', ',', '\t').maxByOrNull { d -> line.count { it == d } } ?: ';'

private fun parseGender(value: String): Gender = when (value.trim().lowercase()) {
    "j", "junge", "jungen", "male", "männlich", "maennlich", "boy" -> Gender.Male
    "m", "mädchen", "maedchen", "female", "f", "w", "weiblich", "girl" -> Gender.Female
    else -> Gender.Male
}

/**
 * Reads kids from CSV text: column 1 name, optional column 2 gender, optional column 3 strength
 * (1–5). Comma, semicolon and tab work as separator; a header line is skipped; empty names count
 * as skipped lines.
 */
fun parseKidsCsv(text: String): CsvImport {
    val lines = text.removePrefix("\uFEFF").lines().filter { it.isNotBlank() }
    if (lines.isEmpty()) return CsvImport(emptyList(), 0)
    val delimiter = detectDelimiter(lines.first())
    val kids = ArrayList<NewKid>()
    var skipped = 0
    for ((index, raw) in lines.withIndex()) {
        val cells = splitCsvLine(raw.trimEnd('\r'), delimiter)
        val name = cells.getOrNull(0)?.trim().orEmpty()
        if (index == 0 && name.equals("name", ignoreCase = true)) continue
        if (name.isEmpty()) { skipped++; continue }
        kids += NewKid(
            name = name.take(40),
            gender = parseGender(cells.getOrNull(1).orEmpty()),
            level = (cells.getOrNull(2)?.trim()?.toIntOrNull() ?: 3).coerceIn(1, MAX_LEVEL),
        )
    }
    return CsvImport(kids, skipped)
}

/** Class name for a CSV import: picked file name without extension (empty if unknown). */
fun classNameFromCsvFile(fileName: String?): String =
    fileName?.substringBeforeLast('.')?.trim()?.removePrefix("klassomat-")?.trim().orEmpty().take(40)

/** Safe file name for the CSV export of [className]. */
fun csvFileName(className: String): String {
    val safe = className.trim().map { if (it.isLetterOrDigit() || it == '-' || it == '_') it else '-' }
        .joinToString("").trim('-').ifEmpty { "Klasse" }
    return "klassomat-$safe.csv"
}
