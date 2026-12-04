package id.harissabil.kompyouter.core.microgames

import id.harissabil.kompyouter.core.game.Level
import kotlin.test.assertTrue

object ActionBudget {
    const val BOSS_MILLIS_PER_ACTION = 1_500L

    fun maxActions(level: Level): Int =
        when (level) {
            Level.One -> 3
            Level.Two -> 4
            Level.Three -> 6
        }

    fun checkMicrogame(
        actions: Int,
        level: Level,
        what: String,
    ) {
        assertTrue(actions in 1..maxActions(level), "$what $level needed $actions actions")
    }

    fun checkBoss(
        actions: Int,
        durationMillis: Long,
        what: String,
    ) {
        assertTrue(
            actions * BOSS_MILLIS_PER_ACTION <= durationMillis,
            "$what needed $actions actions in $durationMillis ms",
        )
    }
}
