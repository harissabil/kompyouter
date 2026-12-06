package id.harissabil.kompyouter.daily

import id.harissabil.kompyouter.core.daily.BugPlant
import id.harissabil.kompyouter.core.daily.DailyBonusWire
import id.harissabil.kompyouter.core.daily.DailyBugs
import id.harissabil.kompyouter.core.daily.DailyStats
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.microgames.FindTheBugPlay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class DailyBonusTest {
    private fun today(plant: BugPlant) =
        DailyToday(
            day = 20_000,
            number = 1,
            players = 0,
            you = DailyStats(streak = 0, best = 0, played = true),
            bonus = DailyBonusWire("someone", plant),
        )

    @Test
    fun theBonusPlaysThePlantedBugAsOneGame() {
        val chip = DailyBugs.choices(4).first()
        val today = today(BugPlant(4, chip.chip, 0))
        val bonus = dailyBonus(today)
        assertEquals(DailyBonus("someone", chip.bugs.first()), bonus)
        val plan = bonusPlan(dailyPlan(today))
        val holder = DailyHolder(plan, bonus?.bug) {}
        val round = assertIs<FindTheBugPlay>(holder.state.value.play).round
        assertEquals(chip.chip, round.bug)
        assertEquals(1, holder.state.value.hud.pips.size)
    }

    @Test
    fun aPlantOutsideTheCatalogGivesNoBonus() {
        assertNull(dailyBonus(today(BugPlant(4, 99, 0))))
    }
}
