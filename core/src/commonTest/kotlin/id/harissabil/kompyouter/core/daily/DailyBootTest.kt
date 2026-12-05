package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class DailyBootTest {
    private val day = DailyBoot.FIRST_DAY + 6

    @Test
    fun theSameDayGivesEveryoneTheSameRun() {
        assertEquals(DailyBoot.plan(day, DailyBoot.pool), DailyBoot.plan(day, DailyBoot.pool))
    }

    @Test
    fun differentDaysGiveDifferentRuns() {
        val seeds = (0L until 10L).map { DailyBoot.plan(day + it, DailyBoot.pool).games.map { game -> game.seed } }
        assertEquals(10, seeds.toSet().size)
        assertNotEquals(DailyBoot.plan(day, DailyBoot.pool), DailyBoot.plan(day + 1, DailyBoot.pool))
    }

    @Test
    fun oneGamePerDistrictInDistrictOrderFromItsPool() {
        (0L until 30L).forEach { offset ->
            val plan = DailyBoot.plan(day + offset, DailyBoot.pool)
            assertEquals(District.entries, plan.games.map { it.district })
            plan.games.forEach { assertTrue(it.id in DailyBoot.pool.getValue(it.district), "$offset ${it.id}") }
        }
    }

    @Test
    fun tempoNeverDropsAndNoGameIsLevelThree() {
        val games = DailyBoot.plan(day, DailyBoot.pool).games
        assertEquals(DailyBoot.GAMES, games.size)
        games.zipWithNext().forEach { (before, after) -> assertTrue(after.tempo.speed >= before.tempo.speed) }
        assertTrue(games.last().tempo.speed > games.first().tempo.speed)
        assertTrue(games.none { it.level == Level.Three })
    }

    @Test
    fun aPerfectRunScoresTheMaximumAndFailsScoreNothing() {
        val plan = DailyBoot.plan(day, DailyBoot.pool)
        val perfect = plan.games.map { DailyResult(Outcome.Won, it.tempo.microgameMillis) }
        assertEquals(DailyBoot.MAX_SCORE, DailyBoot.total(plan, perfect))
        assertEquals(0, DailyBoot.total(plan, plan.games.map { DailyResult(Outcome.Lost, it.tempo.microgameMillis) }))
        val oneWinNoTimeLeft = listOf(DailyResult(Outcome.Won, 0)) + List(4) { DailyResult(Outcome.Lost, 0) }
        assertEquals(100, DailyBoot.total(plan, oneWinNoTimeLeft))
    }

    @Test
    fun bootsAreNumberedFromTheFirstDay() {
        assertEquals(1, DailyBoot.number(DailyBoot.FIRST_DAY))
        assertEquals(12, DailyBoot.number(DailyBoot.FIRST_DAY + 11))
    }
}
