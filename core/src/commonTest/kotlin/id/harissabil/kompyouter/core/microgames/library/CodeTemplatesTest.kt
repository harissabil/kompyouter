package id.harissabil.kompyouter.core.microgames.library

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import id.harissabil.kompyouter.core.lang.fixesFor
import id.harissabil.kompyouter.core.lang.maxLines
import id.harissabil.kompyouter.core.lang.run
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CodeTemplatesTest {
    private val slowest = Tempo.forCleared(0)
    private val seeds = 0L until 80L
    private val bossTempos =
        listOf(Tempo.Slowest, Tempo.forEndlessBoss(Tempo.forEndless(0)), Tempo.forEndlessBoss(Tempo.forEndless(16)))

    private fun checkReadable(
        lines: List<CodeLine>,
        most: Int,
        what: String,
    ) {
        assertTrue(lines.size <= most, "$what has ${lines.size} lines")
        lines.forEach { assertTrue(it.length <= CodeCard.MAX_LINE_LENGTH, "$what line is ${it.length} long") }
    }

    private fun sameListLines(level: Level): Int = if (level == Level.Three) 4 else 3

    @Test
    fun sameListHasOneRightPictureAndDistinctDistractors() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = SameList.start(seed, slowest, level)
                val what = "Same List $level $seed"
                checkReadable(round.lines, sameListLines(level), what)
                assertEquals(if (level == Level.Three) 3 else 2, round.options.size, what)
                assertEquals(round.options.size, round.options.toSet().size, what)
                assertEquals(
                    listOf(round.answer),
                    round.options.indices.filter {
                        round.options[it] ==
                            round.program.run().lists[SameList.ASKED]
                    },
                )
                ActionBudget.checkMicrogame(1, level, what)
            }
        }
    }

    @Test
    fun findTheBugHasExactlyOneChipThatGivesTheWant() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = FindTheBug.start(seed, slowest, level)
                val what = "Find the Bug $level $seed"
                checkReadable(round.lines, maxLines(level), what)
                assertEquals(listOf(round.bug), round.program.fixesFor(round.want), what)
                assertTrue(round.got != round.want && round.got.isNotEmpty(), what)
                val chips = round.lines.flatMap { line -> line.tokens.filter { it.chip } }
                assertTrue(chips.size in 2..4, "$what has ${chips.size} chips")
                ActionBudget.checkMicrogame(1, level, what)
            }
        }
    }

    @Test
    fun loopCountOffersThreeNumbersWithTheAnswerOnce() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = LoopCount.start(seed, slowest, level)
                val what = "Loop Count $level $seed"
                checkReadable(round.lines, maxLines(level), what)
                assertEquals(3, round.options.toSet().size, what)
                assertEquals(1, round.options.count { it == round.answer }, what)
                assertTrue(round.answer <= if (level == Level.Three) 9 else 6, what)
                assertTrue(round.options.all { it >= 1 }, what)
                ActionBudget.checkMicrogame(1, level, what)
            }
        }
    }

    @Test
    fun missingPieceTrayHasTheNeededPiecesAndDistinctOthers() {
        Level.entries.forEach { level ->
            seeds.forEach { seed ->
                val round = MissingPiece.start(seed, slowest, level)
                val what = "Missing Piece $level $seed"
                checkReadable(round.lines, maxLines(level), what)
                assertEquals(if (level == Level.Three) 2 else 1, round.gaps.size, what)
                assertEquals(3, round.tray.toSet().size, what)
                assertTrue(round.gaps.all { it.piece in round.tray }, what)
                ActionBudget.checkMicrogame(round.gaps.size, level, what)
            }
        }
    }

    @Test
    fun everyBossLoopIsShortAndHasExactlyOneEndlessChip() {
        bossTempos.forEach { tempo ->
            seeds.forEach { seed ->
                InfiniteLoop.start(seed, tempo, Level.Two).loops.forEach { loop ->
                    val what = "Infinite Loop ${tempo.speed} $seed"
                    checkReadable(loop.lines, 4, what)
                    val result = loop.program.run()
                    if (loop.fine) {
                        assertTrue(!result.endless && result.output == loop.want, what)
                    } else {
                        assertTrue(result.endless, what)
                        assertEquals(listOf(loop.bug), loop.program.fixesFor(loop.want), what)
                    }
                }
            }
        }
    }
}
