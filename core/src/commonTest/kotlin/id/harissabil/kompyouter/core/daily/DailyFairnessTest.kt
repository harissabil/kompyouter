package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.perfectMove
import id.harissabil.kompyouter.core.microgames.Microgames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val FRAME_MILLIS = 16L
private const val SEEDS = 40L

private fun wins(
    id: MicrogameId,
    seed: Long,
    step: Int,
): Boolean {
    var play = Microgames.start(id, seed, Tempo.forParty(step), Difficulty.Brutal.levels.last())
    var now = 0L
    while (Microgames.outcome(play) == null) {
        now += FRAME_MILLIS
        play = Microgames.tick(play, now)
        perfectMove(play)?.let { play = Microgames.handle(play, it) }
    }
    return Microgames.outcome(play) == Outcome.Won
}

class DailyFairnessTest {
    @Test
    fun perfectPlayWinsEveryPoolGameAtTheSundaySetting() {
        val brutal = Difficulty.Brutal
        val failures =
            DailyBoot.pool.values.flatten().flatMap { id ->
                brutal.steps.distinct().flatMap { step ->
                    (0L until SEEDS).mapNotNull { seed ->
                        "$id step $step seed $seed".takeIf { !wins(id, seed, step) }
                    }
                }
            }
        assertEquals(emptyList(), failures)
    }

    @Test
    fun glitchCanOnlyBreakADistrictWithATwistThatIsFairForAtLeastOneOfItsGames() {
        assertEquals(
            mapOf(
                District.SiliconStreet to listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink),
                District.OsDiner to listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink),
                District.NetworkDocks to listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink),
                District.MemoryLane to listOf(GlitchEffect.UpsideDown, GlitchEffect.Blink),
            ),
            DailyBoot.fairBreaks(DailyBoot.pool),
        )
    }

    @Test
    fun aBreakTwistsOnlyItsDistrictsGameAndNeverAnUnfairOne() {
        val plan =
            DailyBoot.plan(
                DailyBoot.FIRST_DAY,
                DailyBoot.pool,
                mapOf(
                    District.OsDiner to GlitchEffect.Mirror,
                    District.CodeLibrary to GlitchEffect.Mirror,
                ),
            )
        assertEquals(listOf(null, GlitchEffect.Mirror, null, null, null), plan.games.map { it.twist })
        assertTrue(GlitchEffect.Mirror.fairOn(plan.games[1].id))
    }
}
