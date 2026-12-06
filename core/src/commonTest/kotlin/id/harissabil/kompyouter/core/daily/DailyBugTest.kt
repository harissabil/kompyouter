package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.lang.fixesFor
import id.harissabil.kompyouter.core.microgames.library.FindTheBug
import id.harissabil.kompyouter.core.microgames.library.chipCenter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DailyBugTest {
    @Test
    fun everyProgramIsDistinctAndHasBugsToPlant() {
        assertEquals(DailyBugs.programs.size, DailyBugs.programs.toSet().size)
        DailyBugs.programs.indices.forEach { program ->
            assertTrue(DailyBugs.choices(program).isNotEmpty(), "program $program")
        }
    }

    @Test
    fun everyPlantableBugBreaksTheProgramInExactlyOnePlace() {
        DailyBugs.programs.indices.forEach { program ->
            DailyBugs.choices(program).forEach { choice ->
                assertTrue(choice.bugs.size in 1..3)
                choice.bugs.forEach { bug ->
                    assertNotEquals(bug.want, bug.got.output)
                    assertEquals(listOf(choice.chip), bug.shown.fixesFor(bug.want))
                }
            }
        }
    }

    @Test
    fun aPlantDecodesToItsBugAndPlaysAsFindTheBug() {
        val choice = DailyBugs.choices(0).first()
        val bug = DailyBugs.bug(BugPlant(0, choice.chip, 0))
        assertEquals(choice.bugs.first(), bug)
        val round = FindTheBug.round(choice.bugs.first(), Tempo.forCleared(0))
        val chip = FindTheBug.card.chipCenter(round.lines, choice.chip)
        assertEquals(Outcome.Won, FindTheBug.outcome(FindTheBug.handle(round, Gesture.Tap(chip))))
    }

    @Test
    fun plantsOutsideTheCatalogDecodeToNothing() {
        assertNull(DailyBugs.bug(BugPlant(DailyBugs.programs.size, 0, 0)))
        assertNull(DailyBugs.bug(BugPlant(-1, 0, 0)))
        assertNull(DailyBugs.bug(BugPlant(0, 999, 0)))
        assertNull(DailyBugs.bug(BugPlant(0, DailyBugs.choices(0).first().chip, 3)))
    }

    @Test
    fun theCatalogShowsEveryChipWithItsWrongPieces() {
        val catalog = DailyBugs.catalog()
        assertEquals(DailyBugs.programs.size, catalog.size)
        catalog.forEachIndexed { program, wire ->
            val slots = wire.lines.flatMap { it.tokens }.mapNotNull { it.slot }
            wire.chips.forEach { chip ->
                assertTrue(chip.slot in slots)
                val original =
                    wire.lines
                        .flatMap { it.tokens }
                        .first { it.slot == chip.slot }
                        .text
                assertTrue(original !in chip.pieces, "program $program")
            }
            assertEquals(DailyBugs.choices(program).map { it.chip }, wire.chips.map { it.slot })
        }
    }

    @Test
    fun theBonusTravelsWithToday() {
        val today =
            DailyJson.today(
                """{"day":1,"number":1,"players":0,"you":{"streak":0,"best":0,"played":false},""" +
                    """"bonus":{"name":"someone","plant":{"program":2,"chip":1,"piece":0}}}""",
            )
        assertEquals(DailyBonusWire("someone", BugPlant(2, 1, 0)), today?.bonus)
    }
}
