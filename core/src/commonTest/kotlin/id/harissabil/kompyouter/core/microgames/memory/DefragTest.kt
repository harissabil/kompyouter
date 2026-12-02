package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DefragTest {
    private val slowest = Tempo.forCleared(0)
    private val seeds = 0L until 40L

    private fun DefragRound.tap(file: MemoryFile) =
        Defrag.handle(this, Gesture.Tap(ScenePoint(Defrag.slotX(file.start), Defrag.ROW_Y)))

    private fun DefragRound.movable(): List<MemoryFile> = files.filter { slideStart(it) != it.start }

    @Test
    fun slidingEachFileLeftInTurnWinsWithinTheActionBudget() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                var round = Defrag.start(seed, slowest, level)
                assertEquals(level.ordinal + 1, round.movable().size, "$level $seed")
                var taps = 0
                while (Defrag.outcome(round) == null) {
                    round = round.tap(round.movable().first())
                    taps += 1
                }
                assertEquals(Outcome.Won, Defrag.outcome(round))
                assertEquals(level.ordinal + 1, taps)
                ActionBudget.checkMicrogame(taps, level, "Defrag")
            }
        }
    }

    @Test
    fun everyFileHasToMove() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = Defrag.start(seed, slowest, level)
                round.movable().forEach { skipped ->
                    val partly =
                        round.movable().filter { it != skipped }.fold(round) { current, file ->
                            current.tap(current.files.first { it.label == file.label })
                        }
                    assertNull(Defrag.outcome(partly), "$level $seed skipping ${skipped.label}")
                }
            }
        }
    }

    @Test
    fun atLevelThreeTheNewFileOnlyJustFits() {
        seeds.forEach { seed ->
            val round = Defrag.start(seed, slowest, Level.Three)
            assertEquals(Defrag.SLOTS - round.files.sumOf { it.length }, round.need)
        }
    }

    @Test
    fun tappingAGapDoesNothingAndTimeRunningOutLoses() {
        val round = Defrag.start(5, slowest, Level.Two)
        val gap = (0 until Defrag.SLOTS).first { slot -> round.files.none { slot in it.start until it.end } }
        assertEquals(round, Defrag.handle(round, Gesture.Tap(ScenePoint(Defrag.slotX(gap), Defrag.ROW_Y))))
        assertEquals(Outcome.Lost, Defrag.outcome(Defrag.tick(round, round.durationMillis)))
        assertTrue(round.freeAtEnd < round.need)
    }

    @Test
    fun sameSeedGivesTheSameRound() {
        assertEquals(Defrag.start(9, slowest, Level.Three), Defrag.start(9, slowest, Level.Three))
        assertTrue((0L until 10L).map { Defrag.start(it, slowest, Level.Three) }.toSet().size > 1)
    }
}
