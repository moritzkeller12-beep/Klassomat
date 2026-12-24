package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Test

class TransferTest {

    @Test
    fun csvExportAndImportRoundTrip() {
        val kids = listOf(
            Kid(1, "Anna", level = 4, gender = Gender.Female),
            Kid(2, "Mia;Lena", level = 2, gender = Gender.Female),
            Kid(3, "O\"Neil", level = 5, gender = Gender.Male),
        )
        val csv = kidsToCsv(kids)
        assertEquals("Name;Geschlecht;Stärke\r\nAnna;M;4\r\n\"Mia;Lena\";M;2\r\n\"O\"\"Neil\";J;5\r\n", csv)

        val parsed = parseKidsCsv(csv)
        assertEquals(0, parsed.skipped)
        assertEquals(listOf("Anna", "Mia;Lena", "O\"Neil"), parsed.kids.map { it.name })
        assertEquals(listOf(Gender.Female, Gender.Female, Gender.Male), parsed.kids.map { it.gender })
        assertEquals(listOf(4, 2, 5), parsed.kids.map { it.level })
    }

    @Test
    fun acceptsCommaTabHeaderBomAndBlankNames() {
        val comma = "\uFEFFName,Geschlecht,Stärke\r\nAnna,M,4\r\n,,\r\nBen,J,2\r\n"
        val a = parseKidsCsv(comma)
        assertEquals(1, a.skipped)
        assertEquals(listOf("Anna", "Ben"), a.kids.map { it.name })
        assertEquals(listOf(4, 2), a.kids.map { it.level })

        val tab = "Name\tGeschlecht\tStärke\nCem\tJunge\t5\nDora\tMädchen\t1"
        val b = parseKidsCsv(tab)
        assertEquals(listOf("Cem", "Dora"), b.kids.map { it.name })
        assertEquals(listOf(Gender.Male, Gender.Female), b.kids.map { it.gender })
        assertEquals(listOf(5, 1), b.kids.map { it.level })
    }

    @Test
    fun genderWordsStrengthDefaultAndClamping() {
        val csv = "Name;Geschlecht;Stärke\nA;male;9\nB;f;0\nC;weiblich;\nD;Junge;3\nE;;7"
        val parsed = parseKidsCsv(csv)
        assertEquals(
            listOf(Gender.Male, Gender.Female, Gender.Female, Gender.Male, Gender.Male),
            parsed.kids.map { it.gender },
        )
        assertEquals(listOf(5, 1, 3, 3, 5), parsed.kids.map { it.level })
    }

    @Test
    fun emptyInputGivesNothing() {
        assertEquals(CsvImport(emptyList(), 0), parseKidsCsv(""))
        assertEquals(CsvImport(emptyList(), 0), parseKidsCsv("   \r\n"))
    }

    @Test
    fun classNameComesFromFileName() {
        assertEquals("3b", classNameFromCsvFile("3b.csv"))
        assertEquals("Klasse 1a Sport", classNameFromCsvFile("Klasse 1a Sport.CSV"))
        assertEquals("ohneendung", classNameFromCsvFile("ohneendung"))
        assertEquals("", classNameFromCsvFile(""))
        assertEquals("", classNameFromCsvFile(null))
        // Exported files are named klassomat-<class>.csv; the import drops that prefix.
        assertEquals("3a", classNameFromCsvFile("klassomat-3a.csv"))
        assertEquals("Klasse 1", classNameFromCsvFile("klassomat-Klasse 1.csv"))
    }

    @Test
    fun fileNameIsSafe() {
        assertEquals("klassomat-3a.csv", csvFileName("3a"))
        assertEquals("klassomat-3b-Sport.csv", csvFileName(" 3b Sport "))
        assertEquals("klassomat-Klasse.csv", csvFileName("///"))
    }
}
