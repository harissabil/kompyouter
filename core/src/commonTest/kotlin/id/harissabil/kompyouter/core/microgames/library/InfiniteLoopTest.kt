package id.harissabil.kompyouter.core.microgames.library

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.ActionBudget
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class InfiniteLoopTest {
    private val bossTempos =
        listOf(Tempo.Slowest, Tempo.forEndlessBoss(Tempo.forEndless(0)), Tempo.forEndlessBoss(Tempo.forEndless(16)))
    private val readMillis = 1_500L

    private data class Played(
        val round: InfiniteLoopRound,
        val actions: Int,
        val highestMeter: Float,
        val foreverOnFine: Boolean,
    )

    private fun play(
        round: InfiniteLoopRound,
        answer: Boolean,
    ): Played {
        var current = round
        var now = 0L
        var actions = 0
        var highest = 0f
        var foreverOnFine = false
        while (InfiniteLoop.outcome(current) == null) {
            now += 50
            current = InfiniteLoop.tick(current, now)
            highest = maxOf(highest, current.meter(now))
            val loop = current.loop ?: break
            if (loop.fine && current.verdict(now) == Verdict.Forever) foreverOnFine = true
            if (answer && current.fixedAt == null && now - current.openedAt >= readMillis &&
                InfiniteLoop.outcome(current) == null
            ) {
                val bug = loop.bug
                val target = if (bug == null) InfiniteLoop.itStops else InfiniteLoop.card.chipCenter(loop.lines, bug)
                current = InfiniteLoop.handle(current, Gesture.Tap(target))
                actions += 1
            }
        }
        return Played(current, actions, highest, foreverOnFine)
    }

    @Test
    fun perfectPlayWinsWithRoomAtEveryBossTempoWithinTheBudget() {
        bossTempos.forEach { tempo ->
            (0L until 30L).forEach { seed ->
                val played = play(InfiniteLoop.start(seed, tempo, Level.Two), answer = true)
                val what = "${tempo.speed} $seed"
                assertEquals(Outcome.Won, InfiniteLoop.outcome(played.round), what)
                assertTrue(played.highestMeter < 0.7f, "$what meter reached ${played.highestMeter}")
                assertEquals(played.round.loops.size, played.actions, what)
                ActionBudget.checkBoss(played.actions, played.round.durationMillis, "Infinite Loop $what")
                assertTrue(!played.foreverOnFine, what)
            }
        }
    }

    @Test
    fun fourLoopsAtOnePointZeroUpToSixFasterAndFineLoopsOnlyFromOnePointFive() {
        assertEquals(4, InfiniteLoop.start(1, Tempo.Slowest, Level.Two).loops.size)
        val fastest = InfiniteLoop.start(1, bossTempos.last(), Level.Two)
        assertEquals(6, fastest.loops.size)
        assertTrue(fastest.itStopsShown && fastest.loops.any { it.fine })
        val middle = InfiniteLoop.start(1, bossTempos[1], Level.Two)
        assertTrue(!middle.itStopsShown && middle.loops.none { it.fine })
    }

    @Test
    fun aFineLoopShowsDoneAndAnEndlessOneShowsForever() {
        val round = InfiniteLoop.start(2, bossTempos.last(), Level.Two)
        val endless = InfiniteLoop.tick(round, round.printMillis * 20)
        assertEquals(Verdict.Forever, endless.verdict(endless.elapsedMillis))
        val fineIndex = round.loops.indexOfFirst { it.fine }
        val atFine = round.copy(current = fineIndex)
        assertEquals(Verdict.Done, atFine.verdict(round.printMillis * 20))
        assertEquals(atFine.loops[fineIndex].want.size, atFine.printed(round.printMillis * 20))
    }

    @Test
    fun wrongChipsAndIdlingFillTheMeter() {
        val round = InfiniteLoop.start(3, Tempo.Slowest, Level.Two)
        assertEquals(Outcome.Lost, InfiniteLoop.outcome(play(round, answer = false).round))
        val loop = round.loops.first()
        val wrongChip =
            loop.lines.flatMap { it.tokens }.filter { it.chip }.mapNotNull { it.slot }.first {
                it !=
                    loop.bug
            }
        val tapped = InfiniteLoop.handle(round, Gesture.Tap(InfiniteLoop.card.chipCenter(loop.lines, wrongChip)))
        assertEquals(InfiniteLoop.WRONG_CHUNK, tapped.meter(0))
        assertEquals(InfiniteLoop.start(9, Tempo.Slowest, Level.Two), InfiniteLoop.start(9, Tempo.Slowest, Level.Two))
        assertNotEquals(
            InfiniteLoop.start(9, Tempo.Slowest, Level.Two),
            InfiniteLoop.start(12, Tempo.Slowest, Level.Two),
        )
    }
}
