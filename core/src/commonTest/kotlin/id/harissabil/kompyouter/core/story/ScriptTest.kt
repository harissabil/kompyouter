package id.harissabil.kompyouter.core.story

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ScriptTest {
    private val lines = Script.networkDocks.lines.win

    @Test
    fun hostLinesNeverRepeatTwiceInARowAndAreStable() {
        val picks = List(40) { Script.pick(lines, seed = 8, turn = it) }
        picks.zipWithNext { previous, next -> assertNotEquals(previous, next) }
        assertTrue(picks.toSet().size == lines.size)
        assertEquals(picks, List(40) { Script.pick(lines, seed = 8, turn = it) })
    }

    @Test
    fun theGameOverLogFollowsTheScript() {
        assertEquals(
            listOf(
                "*** FATAL ERROR in Network Docks.exe ***",
                "lives remaining: 0",
                "games cleared: 9",
                "cause: Firewall",
            ),
            Script.gameOverLog("Network Docks", 9, "Firewall"),
        )
    }

    @Test
    fun theDocksIntroHasFourPanelsAndTheOutroThree() {
        assertEquals(4, Script.networkDocks.intro.size)
        assertEquals(3, Script.networkDocks.outro.size)
        assertTrue(Script.networkDocks.intro.all { it.lines.size in 1..2 })
    }
}
