package id.harissabil.kompyouter.core.microgames

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertNotNull

class RandomInputTest {
    private fun Random.point() = ScenePoint(nextFloat() * 1280f, nextFloat() * 720f)

    @Test
    fun everyMicrogameFinishesUnderRandomInputAtEveryTempoAndLevel() {
        MicrogameId.entries.forEach { id ->
            repeat(SEEDS) { seed ->
                val random = Random(seed)
                val tempo = Tempo.forParty(1 + seed % 5)
                val level = Level.entries[seed % Level.entries.size]
                var play = Microgames.start(id, seed.toLong(), tempo, level)
                var elapsed = 0L
                while (play.outcome == null && elapsed <= play.durationMillis + PLAY_OUT_MILLIS) {
                    elapsed += STEP_MILLIS
                    play = Microgames.tick(play, elapsed)
                    if (play.outcome == null && random.nextInt(4) == 0) {
                        val gesture =
                            if (random.nextBoolean()) {
                                Gesture.Tap(
                                    random.point(),
                                )
                            } else {
                                Gesture.Swipe(random.point(), random.point())
                            }
                        play = Microgames.handle(play, gesture)
                    }
                }
                assertNotNull(play.outcome, "$id seed $seed did not finish")
            }
        }
    }

    private companion object {
        const val SEEDS = 400
        const val STEP_MILLIS = 50L
        const val PLAY_OUT_MILLIS = 3_000L
    }
}
