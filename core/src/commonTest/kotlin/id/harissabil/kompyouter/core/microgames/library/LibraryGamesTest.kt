package id.harissabil.kompyouter.core.microgames.library

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

fun CodeCard.chipCenter(
    lines: List<CodeLine>,
    slot: Int,
): ScenePoint = boxes(lines).first { lines[it.line].tokens[it.token].slot == slot }.center

class LibraryGamesTest {
    private val slowest = Tempo.forCleared(0)

    @Test
    fun sameListWinsOnTheRightPictureAndLosesOnAnother() {
        Level.entries.forEach { level ->
            val round = SameList.start(3, slowest, level)
            assertEquals(
                Outcome.Won,
                SameList.outcome(SameList.handle(round, Gesture.Tap(round.optionCenter(round.answer)))),
            )
            val wrong = round.options.indices.first { it != round.answer }
            assertEquals(Outcome.Lost, SameList.outcome(SameList.handle(round, Gesture.Tap(round.optionCenter(wrong)))))
        }
        val round = SameList.start(3, slowest, Level.One)
        assertEquals(Outcome.Lost, SameList.outcome(SameList.tick(round, round.durationMillis)))
        assertEquals(SameList.start(9, slowest, Level.Three), SameList.start(9, slowest, Level.Three))
    }

    @Test
    fun findTheBugWinsOnTheBugChipOnly() {
        Level.entries.forEach { level ->
            val round = FindTheBug.start(5, slowest, level)
            val tap = { slot: Int ->
                FindTheBug.handle(round, Gesture.Tap(FindTheBug.card.chipCenter(round.lines, slot)))
            }
            assertEquals(Outcome.Won, FindTheBug.outcome(tap(round.bug)))
            val others =
                round.lines
                    .flatMap { it.tokens }
                    .filter { it.chip }
                    .mapNotNull { it.slot } - round.bug
            others.forEach { assertEquals(Outcome.Lost, FindTheBug.outcome(tap(it))) }
            assertNull(FindTheBug.outcome(FindTheBug.handle(round, Gesture.Tap(ScenePoint(640f, 650f)))))
        }
        assertEquals(FindTheBug.start(9, slowest, Level.Three), FindTheBug.start(9, slowest, Level.Three))
        assertNotEquals(FindTheBug.start(9, slowest, Level.Two), FindTheBug.start(10, slowest, Level.Two))
    }

    @Test
    fun loopCountWinsOnTheCount() {
        Level.entries.forEach { level ->
            val round = LoopCount.start(7, slowest, level)
            val right = round.options.indexOf(round.answer)
            assertEquals(
                Outcome.Won,
                LoopCount.outcome(LoopCount.handle(round, Gesture.Tap(round.optionCenter(right)))),
            )
            val wrong = round.options.indices.first { it != right }
            assertEquals(
                Outcome.Lost,
                LoopCount.outcome(LoopCount.handle(round, Gesture.Tap(round.optionCenter(wrong)))),
            )
        }
        assertEquals(LoopCount.start(9, slowest, Level.Three), LoopCount.start(9, slowest, Level.Three))
    }

    @Test
    fun missingPieceFillsGapsLeftToRight() {
        Level.entries.forEach { level ->
            val round = MissingPiece.start(4, slowest, level)
            val filled =
                round.gaps.fold(round) { current, gap ->
                    MissingPiece.handle(current, Gesture.Tap(current.trayCenter(current.tray.indexOf(gap.piece))))
                }
            assertEquals(Outcome.Won, MissingPiece.outcome(filled))
            val wrong = round.tray.indices.first { round.tray[it] != round.gaps.first().piece }
            assertEquals(
                Outcome.Lost,
                MissingPiece.outcome(MissingPiece.handle(round, Gesture.Tap(round.trayCenter(wrong)))),
            )
        }
        val round = MissingPiece.start(4, slowest, Level.One)
        assertEquals(Outcome.Lost, MissingPiece.outcome(MissingPiece.tick(round, round.durationMillis)))
        assertEquals(MissingPiece.start(9, slowest, Level.Three), MissingPiece.start(9, slowest, Level.Three))
    }
}
