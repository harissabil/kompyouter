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
    fun theWeekRunsFromAWarmMondayToABrutalSunday() {
        assertEquals(Difficulty.Brutal, Difficulty.of(DailyBoot.FIRST_DAY))
        assertEquals(
            listOf(
                Difficulty.WarmBoot,
                Difficulty.Normal,
                Difficulty.Normal,
                Difficulty.Hard,
                Difficulty.Hard,
                Difficulty.Harder,
            ),
            (1L..6L).map { Difficulty.of(DailyBoot.FIRST_DAY + it) },
        )
        assertEquals(Difficulty.Brutal, DailyBoot.plan(DailyBoot.FIRST_DAY + 7, DailyBoot.pool).difficulty)
    }

    @Test
    fun tempoRisesWithinTwoTimesAndTheFirstGameIsTheGentlest() {
        Difficulty.entries.forEach { difficulty ->
            val games =
                DailyBoot
                    .plan(
                        DailyBoot.FIRST_DAY + Difficulty.entries.indexOf(difficulty),
                        DailyBoot.pool,
                    ).games
            games.zipWithNext().forEach { (before, after) ->
                assertTrue(after.tempo.speed >= before.tempo.speed, "$difficulty")
            }
            assertTrue(games.all { it.tempo.speed <= 2f }, "$difficulty")
            assertTrue(
                games.drop(1).all {
                    it.level >= games.first().level &&
                        it.tempo.speed >= games.first().tempo.speed
                },
            )
        }
        assertTrue(Difficulty.Brutal.levels.all { it == Level.Three })
    }

    @Test
    fun aPerfectRunScoresTheDaysMaximumAndFailsScoreNothing() {
        listOf(day, DailyBoot.FIRST_DAY).forEach { someDay ->
            val plan = DailyBoot.plan(someDay, DailyBoot.pool)
            val perfect = plan.games.map { DailyResult(Outcome.Won, it.tempo.microgameMillis) }
            assertEquals(plan.difficulty.maxScore, DailyBoot.total(plan, perfect))
            assertEquals(
                0,
                DailyBoot.total(plan, plan.games.map { DailyResult(Outcome.Lost, it.tempo.microgameMillis) }),
            )
        }
        assertEquals(2_500, Difficulty.WarmBoot.maxScore)
        assertEquals(3_750, Difficulty.Brutal.maxScore)
        val sunday = DailyBoot.plan(DailyBoot.FIRST_DAY, DailyBoot.pool)
        val oneWinNoTimeLeft = listOf(DailyResult(Outcome.Won, 0)) + List(4) { DailyResult(Outcome.Lost, 0) }
        assertEquals(150, DailyBoot.total(sunday, oneWinNoTimeLeft))
    }

    @Test
    fun bootsAreNumberedFromTheFirstDay() {
        assertEquals(1, DailyBoot.number(DailyBoot.FIRST_DAY))
        assertEquals(12, DailyBoot.number(DailyBoot.FIRST_DAY + 11))
    }
}
