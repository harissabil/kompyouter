package id.harissabil.kompyouter.core.microgames

import kotlin.test.assertTrue

object ActionBudget {
    const val MICROGAME_MAX_ACTIONS = 4
    const val BOSS_MILLIS_PER_ACTION = 1_500L

    fun checkMicrogame(
        actions: Int,
        what: String,
    ) {
        assertTrue(actions in 1..MICROGAME_MAX_ACTIONS, "$what needed $actions actions")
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
