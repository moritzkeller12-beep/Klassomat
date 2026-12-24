package ch.klassomat.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ModelTest {

    @Test
    fun kidLinksAreStoredOnBothSides() {
        var data = AppData()
        data = data.addKid("Anna", 4, emptySet(), emptySet())
        data = data.addKid("Ben", 2, emptySet(), emptySet())
        data = data.addKid("Cem", 3, emptySet(), emptySet())
        val anna = data.kids[0].id
        val ben = data.kids[1].id
        val cem = data.kids[2].id

        data = data.updateKid(anna, "Anna", 4, preferred = setOf(ben), excluded = setOf(cem))

        assertEquals(setOf(ben), data.kids[0].preferred)
        assertEquals(setOf(anna), data.kids[1].preferred)
        assertEquals(setOf(cem), data.kids[0].excluded)
        assertEquals(setOf(anna), data.kids[2].excluded)
        assertTrue(data.kids[1].excluded.isEmpty())

        // Exclusions always win: a kid cannot be both preferred partner and excluded.
        data = data.updateKid(anna, "Anna", 4, preferred = setOf(ben, cem), excluded = setOf(ben, cem))
        assertTrue(data.kids[0].preferred.isEmpty())
        assertEquals(setOf(ben, cem), data.kids[0].excluded)
        assertTrue(data.kids[2].preferred.isEmpty())
        assertEquals(setOf(anna), data.kids[1].excluded)
        assertEquals(setOf(anna), data.kids[2].excluded)
    }

    @Test
    fun removingAKidCleansAllLinks() {
        var data = AppData().addKid("Anna", 3, emptySet(), emptySet()).addKid("Ben", 3, emptySet(), emptySet())
        val anna = data.kids[0].id
        val ben = data.kids[1].id
        data = data.updateKid(anna, "Anna", 3, setOf(ben), emptySet())
        data = data.removeKid(ben)
        assertEquals(1, data.kids.size)
        assertTrue(data.kids[0].preferred.isEmpty())
        val added = data.addKid("Neu", 3, emptySet(), emptySet())
        assertEquals(anna + 2, added.kids.last().id)
    }

    @Test
    fun jsonRoundTripKeepsEveryField() {
        var data = AppData(groupSize = 4, useStrength = false)
        data = data.addKid("Anna", 5, emptySet(), emptySet())
        data = data.addKid("Ben", 2, emptySet(), emptySet())
        data = data.addKid("Cem", 3, emptySet(), emptySet())
        data = data.updateKid(data.kids[0].id, "Anna", 5, setOf(data.kids[1].id), setOf(data.kids[2].id))
        data = data.updateKid(data.kids[2].id, "Cem", 1, emptySet(), setOf(data.kids[1].id))

        val restored = appDataFromJson(data.toJson())
        assertEquals(data, restored)
        assertEquals(4, restored!!.groupSize)
        assertFalse(restored.useStrength)
    }

    @Test
    fun brokenJsonFallsBackToEmptyData() {
        assertEquals(null, appDataFromJson("{ not json"))
        assertEquals(null, appDataFromJson(""))
    }

    @Test
    fun unusableLinksInJsonAreDropped() {
        val text = """{"nextId":1,"groupSize":3,"useStrength":true,"kids":[
            {"id":1,"name":"A","level":9,"preferred":[2,99],"excluded":[2,77]},
            {"id":2,"name":"B","level":3,"preferred":[1],"excluded":[1]}
        ]}"""
        val data = appDataFromJson(text)!!
        assertEquals(3, data.nextId)
        assertEquals(5, data.kids[0].level)
        assertTrue(data.kids[0].preferred.isEmpty())
        assertEquals(setOf(2), data.kids[0].excluded)
        assertEquals(setOf(1), data.kids[1].excluded)
    }

    @Test
    fun absenceIsPersistedAndCleanedUp() {
        var data = AppData().addKid("Anna", 3, emptySet(), emptySet()).addKid("Ben", 3, emptySet(), emptySet())
        val anna = data.kids[0].id
        val ben = data.kids[1].id
        data = data.withPresent(ben, present = false)
        assertEquals(setOf(ben), data.absent)
        assertEquals(listOf(anna), data.presentKids.map { it.id })
        assertEquals(data, appDataFromJson(data.toJson()))
        data = data.removeKid(ben)
        assertTrue(data.absent.isEmpty())
        data = data.withPresent(anna, present = false).withPresent(anna, present = true)
        assertTrue(data.absent.isEmpty())
    }

    @Test
    fun appearanceIsPersisted() {
        val data = AppData(theme = ThemeMode.Dark, accent = "violett")
        val restored = appDataFromJson(data.toJson())!!
        assertEquals(ThemeMode.Dark, restored.theme)
        assertEquals("violett", restored.accent)
        // Unknown values fall back to defaults instead of failing.
        val fallback = appDataFromJson("""{"theme":"Neon","accent":"unsichtbar"}""")!!
        assertEquals(ThemeMode.System, fallback.theme)
        assertEquals(Accents.first().key, fallback.accent)
    }

    @Test
    fun timeListChoiceIsPersisted() {
        assertFalse(AppData().timeList)
        val data = AppData(timeList = true)
        assertEquals(data, appDataFromJson(data.toJson()))
        assertTrue(appDataFromJson(data.toJson())!!.timeList)
        // Old files without the field use the cards view.
        assertFalse(appDataFromJson("{}")!!.timeList)
    }

    @Test
    fun addSeveralKidsAtOnceSkipsEmptyNames() {
        val data = AppData().addKids(
            listOf(
                NewKid("Anna", Gender.Female, 5),
                NewKid("   ", Gender.Male, 3),
                NewKid("Ben", Gender.Male, 2),
            ),
        )
        assertEquals(listOf("Anna", "Ben"), data.kids.map { it.name })
        assertEquals(listOf(Gender.Female, Gender.Male), data.kids.map { it.gender })
        assertEquals(listOf(5, 2), data.kids.map { it.level })
        assertTrue(data.kids.all { it.preferred.isEmpty() && it.excluded.isEmpty() })
        assertEquals(3, data.nextId)
        assertEquals("J", Gender.Male.short)
        assertEquals("M", Gender.Female.short)
    }

    @Test
    fun genderAndGenderModeRoundTrip() {
        var data = AppData(genderMode = GenderMode.Separate)
        data = data.addKid("Anna", 4, emptySet(), emptySet(), Gender.Female)
        data = data.addKid("Ben", 2, emptySet(), emptySet())
        data = data.updateKid(data.kids[1].id, "Ben", 2, emptySet(), emptySet(), Gender.Male)
        val restored = appDataFromJson(data.toJson())!!
        assertEquals(data, restored)
        assertEquals(Gender.Female, restored.kids[0].gender)
        assertEquals(Gender.Male, restored.kids[1].gender)
        assertEquals(GenderMode.Separate, restored.genderMode)
        // Old data without gender fields still loads.
        val old = appDataFromJson("""{"kids":[{"id":1,"name":"A"}]}""")!!
        assertEquals(Gender.Male, old.kids[0].gender)
        assertEquals(GenderMode.Random, old.genderMode)
    }

    @Test
    fun classesKeepKidsAndAbsenceSeparate() {
        var data = AppData()
        data = data.addKid("Anna", 3, emptySet(), emptySet(), Gender.Female)
        val firstId = data.activeClass.id
        assertEquals("Klasse 1", data.activeClass.name)

        data = data.addClass("3b")
        assertEquals("3b", data.activeClass.name)
        assertTrue(data.kids.isEmpty())
        data = data.addKid("Ben", 2, emptySet(), emptySet())
        val ben = data.kids[0].id
        data = data.withPresent(ben, present = false)
        assertEquals(listOf("Ben"), data.kids.map { it.name })
        assertEquals(setOf(ben), data.absent)

        data = data.selectClass(firstId)
        assertEquals(listOf("Anna"), data.kids.map { it.name })
        assertTrue(data.absent.isEmpty())

        val restored = appDataFromJson(data.toJson())!!
        assertEquals(data, restored)
        assertEquals(2, restored.classes.size)
        assertEquals(firstId, restored.activeClassId)

        data = data.renameClass(firstId, "  ")
        assertEquals("Klasse 1", data.activeClass.name)
        data = data.renameClass(firstId, "1a")
        assertEquals("1a", data.activeClass.name)

        data = data.removeClass(firstId)
        assertEquals(1, data.classes.size)
        assertEquals("3b", data.activeClass.name)
        data = data.removeClass(data.activeClass.id)
        assertEquals(1, data.classes.size)
    }

    @Test
    fun legacyJsonWithKidsAtRootBecomesOneClass() {
        val text = """{"nextId":3,"groupSize":4,"absent":[2],"kids":[
            {"id":1,"name":"Anna","level":4,"gender":"Female"},
            {"id":2,"name":"Ben","level":2}
        ]}"""
        val data = appDataFromJson(text)!!
        assertEquals(1, data.classes.size)
        assertEquals(1, data.activeClassId)
        assertEquals("Klasse 1", data.activeClass.name)
        assertEquals(listOf("Anna", "Ben"), data.kids.map { it.name })
        assertEquals(setOf(2), data.absent)
        assertEquals(3, data.nextId)
        assertEquals(4, data.groupSize)
        assertEquals(data, appDataFromJson(data.toJson()))
    }

    @Test
    fun movingAKidReordersAndPersists() {
        var data = AppData().addKids(listOf(NewKid("A"), NewKid("B"), NewKid("C")))
        val a = data.kids[0].id
        val b = data.kids[1].id
        val c = data.kids[2].id
        data = data.moveKid(a, c)
        assertEquals(listOf("B", "C", "A"), data.kids.map { it.name })
        data = data.moveKid(c, b)
        assertEquals(listOf("C", "B", "A"), data.kids.map { it.name })
        data = data.moveKid(a, 999)
        assertEquals(listOf("C", "B", "A"), data.kids.map { it.name })
        assertEquals(data, appDataFromJson(data.toJson()))
    }

    @Test
    fun importCreatesANewClassNamedAfterTheFile() {
        val data = AppData().addKids(listOf(NewKid("Anna")))
        val imported = data.importClass("3b", listOf(NewKid("Ben", Gender.Female, 4), NewKid("Cem")))
        assertEquals(listOf("Klasse 1", "3b"), imported.classes.map { it.name })
        assertEquals("3b", imported.activeClass.name)
        assertEquals(listOf("Ben", "Cem"), imported.kids.map { it.name })
        assertEquals(listOf(Gender.Female, Gender.Male), imported.kids.map { it.gender })
        assertEquals(listOf(4, 3), imported.kids.map { it.level })
        assertEquals(listOf("Anna"), imported.classes.first().kids.map { it.name })

        // Empty name falls back to «Klasse N»; taken names get a counter.
        val unnamed = AppData().importClass("  ", listOf(NewKid("A")))
        assertEquals("Klasse 2", unnamed.activeClass.name)
        val twice = imported.importClass("3b", listOf(NewKid("D")))
        assertEquals("3b 2", twice.activeClass.name)
        // Names compare without case; the written name keeps its spelling.
        assertEquals("3B 3", twice.importClass("3B", listOf(NewKid("E"))).activeClass.name)
        assertEquals(appDataFromJson(twice.toJson()), twice)
    }

    @Test
    fun fairDrawHistoryIsStoredPerClassAndPersists() {
        var data = AppData().addKids(listOf(NewKid("Anna"), NewKid("Ben")))
        data = data.addClass("3b").addKids(listOf(NewKid("Cem")))
        val cem = data.activeClass.kids[0].id
        assertEquals(1, data.activeClass.drawRound)
        data = data.withPicked(cem)
        assertEquals(1, data.activeClass.kids[0].lastPicked)
        assertEquals(1, data.activeClass.drawRound)
        data = data.nextDrawRound()
        assertEquals(2, data.activeClass.drawRound)
        data = data.withPicked(cem)
        assertEquals(2, data.activeClass.kids[0].lastPicked)

        val restored = appDataFromJson(data.toJson())!!
        assertEquals(data, restored)
        // The other class keeps its own history.
        assertEquals(1, restored.classes[0].drawRound)
        assertTrue(restored.classes[0].kids.all { it.lastPicked == 0 })
        // Unknown kids and old files without the fields are harmless.
        assertEquals(data, data.withPicked(999))
        val old = appDataFromJson("""{"kids":[{"id":1,"name":"A"}]}""")!!
        assertEquals(0, old.kids[0].lastPicked)
        assertEquals(1, old.activeClass.drawRound)
    }

    @Test
    fun fairDrawOrchestrationRoundTrip() {
        var data = AppData().addKids(listOf(NewKid("A"), NewKid("B"), NewKid("C")))
        val draw = DrawSession(Random(5))
        // Fair on: a full round notes every kid in round 1; reset opens round 2.
        repeat(3) {
            val id = draw.finish(data.presentKids, data.fairDraw)
            data = data.afterDraw(id, data.fairDraw)
        }
        assertTrue(data.kids.all { it.lastPicked == 1 })
        val hadDrawn = draw.drawnIds.isNotEmpty()
        draw.reset()
        data = data.afterDrawReset(hadDrawn, data.fairDraw)
        assertEquals(2, data.activeClass.drawRound)
        // Fair off: drawing and resetting leave the history untouched.
        val off = data.copy(fairDraw = false)
        val id = draw.finish(off.presentKids, off.fairDraw)
        assertTrue(id != null)
        assertEquals(off, off.afterDraw(id, off.fairDraw))
        assertEquals(off, off.afterDrawReset(true, off.fairDraw))
        // Nothing drawn: no new round even with fair on.
        assertEquals(data, data.afterDrawReset(false, true))
        assertEquals(data, data.afterDraw(null, true))
        assertEquals(data, data.afterDrawReset(true, false))
    }

    @Test
    fun fairDrawSettingDefaultsOnAndPersists() {
        assertTrue(AppData().fairDraw)
        val off = AppData(fairDraw = false)
        assertFalse(appDataFromJson(off.toJson())!!.fairDraw)
        // Old files without the field use the default (on).
        assertTrue(appDataFromJson("""{"useStrength":false}""")!!.fairDraw)
    }

    @Test
    fun backupNeedsKnownStructure() {
        // Foreign or empty JSON must not replace the classes with an empty class.
        assertNull(backupFromJson("{}"))
        assertNull(backupFromJson("""{"foo":1}"""))
        assertNull(backupFromJson("""{"classes":"keine Liste"}"""))
        assertNull(backupFromJson("""{"kids":"keine Liste"}"""))
        // A version alone is not a backup; it needs the classes or kids list.
        assertNull(backupFromJson("""{"version":1}"""))
        assertNull(backupFromJson("{ not json"))
        assertNull(backupFromJson(""))
        // Current backups, old class lists and very old files with kids at the root stay valid.
        val data = AppData().addKid("Anna", 3, emptySet(), emptySet()).addKid("Ben", 4, emptySet(), emptySet())
        assertEquals(data, backupFromJson(data.toJson()))
        assertEquals(1, backupFromJson("""{"kids":[{"id":1,"name":"A"}]}""")!!.kids.size)
        assertNotNull(backupFromJson("""{"classes":[]}"""))
    }

    @Test
    fun groupSizeStaysWithinPresentKids() {
        var data = AppData().addKids(listOf(NewKid("A"), NewKid("B"), NewKid("C"), NewKid("D"), NewKid("E")))
        val kids = data.kids
        assertEquals(5, data.withGroupSize(5).groupSize)
        assertEquals(2, data.withGroupSize(1).groupSize)
        assertEquals(5, data.copy(groupSize = 5).effectiveGroupSize)
        // Two kids are absent: the stored size stays, the effective size follows the three present kids.
        data = data.withPresent(kids[3].id, false).withPresent(kids[4].id, false)
        assertEquals(3, data.withGroupSize(5).groupSize)
        assertEquals(3, data.copy(groupSize = 5).effectiveGroupSize)
        // Three kids absent: only two are present, so the effective size drops to 2.
        assertEquals(2, data.withPresent(kids[2].id, false).copy(groupSize = 5).effectiveGroupSize)
        // With no present kids the smallest size is 2.
        assertEquals(2, AppData(groupSize = 6).effectiveGroupSize)
    }

    @Test
    fun groupCountModeStaysWithinPresentKidsAndIsSaved() {
        var data = AppData().addKids(listOf(NewKid("A"), NewKid("B"), NewKid("C"), NewKid("D"), NewKid("E")))
        val kids = data.kids
        assertEquals(5, data.withGroupCount(9).groupCount)
        assertEquals(1, data.withGroupCount(0).groupCount)
        assertEquals(3, data.copy(groupCount = 7).withPresent(kids[3].id, false).withPresent(kids[4].id, false).effectiveGroupCount)
        assertEquals(1, AppData(groupCount = 6).effectiveGroupCount)
        // The chosen mode and count survive saving and loading.
        val saved = data.withGroupByCount(true).withGroupCount(2)
        val restored = appDataFromJson(saved.toJson())!!
        assertEquals(true, restored.groupByCount)
        assertEquals(2, restored.groupCount)
        // Older files without the new fields start in the «Kinder pro Gruppe» mode.
        assertEquals(false, appDataFromJson("""{"kids":[]}""")!!.groupByCount)
        assertEquals(4, appDataFromJson("""{"kids":[]}""")!!.groupCount)
    }

    @Test
    fun timeFormatting() {
        assertEquals("00:00.00", formatTime(0))
        assertEquals("00:00.01", formatTime(10))
        assertEquals("00:00.00", formatTime(9))
        assertEquals("00:01.00", formatTime(1000))
        assertEquals("01:02.34", formatTime(62345))
        assertEquals("59:59.99", formatTime(3_599_999))
        assertEquals("1:00:00.00", formatTime(3_600_000))
        assertEquals("1:01:05.09", formatTime(3_665_099))
        assertEquals("00:00.00", formatTime(-5))
    }
}
