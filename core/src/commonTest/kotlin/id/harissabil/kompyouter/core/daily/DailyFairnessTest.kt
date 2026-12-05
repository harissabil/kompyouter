package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.perfectMove
import id.harissabil.kompyouter.core.microgames.Microgames
import kotlin.test.Test
import kotlin.test.assertEquals

private const val FRAME_MILLIS = 16L
private const val SEEDS = 40L

class DailyFairnessTest {
    @Test
    fun perfectPlayWinsEveryPoolGameAtTheSundaySetting() {
        val brutal = Difficulty.Brutal
        val failures =
            DailyBoot.pool.values.flatten().flatMap { id ->
                brutal.steps.distinct().flatMap { step ->
                    (0L until SEEDS).mapNotNull { seed ->
                        var play = Microgames.start(id, seed, Tempo.forParty(step), brutal.levels.last())
                        var now = 0L
                        while (Microgames.outcome(play) == null) {
                            now += FRAME_MILLIS
                            play = Microgames.tick(play, now)
                            perfectMove(play)?.let { play = Microgames.handle(play, it) }
                        }
                        "$id step $step seed $seed".takeIf { Microgames.outcome(play) != Outcome.Won }
                    }
                }
            }
        assertEquals(emptyList(), failures)
    }
}
