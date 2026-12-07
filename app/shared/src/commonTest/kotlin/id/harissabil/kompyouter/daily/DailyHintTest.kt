package id.harissabil.kompyouter.daily

import id.harissabil.kompyouter.core.daily.DailyStats
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.test.Test
import kotlin.test.assertEquals

class DailyHintTest {
    private val today =
        DailyToday(day = 20_000, number = 1, players = 0, you = DailyStats(streak = 0, best = 0, played = false))

    private fun holder(): DailyHolder = DailyHolder(dailyPlan(today), null) {}

    private fun DailyHolder.playFor(millis: Long) {
        onFramesStart()
        onFrame(0)
        onFrame(millis)
    }

    @Test
    fun theHintStaysFor2500MillisThenFades() {
        val untouched = holder().state.value
        assertEquals(1f, untouched.copy(playMillis = 2_500).hintAlpha)
        assertEquals(0.5f, untouched.copy(playMillis = 2_650).hintAlpha)
        assertEquals(0f, untouched.copy(playMillis = 2_800).hintAlpha)
    }

    @Test
    fun theFirstTouchStartsTheFadeAndLaterTouchesDoNotMoveIt() {
        val holder = holder()
        holder.playFor(500)
        holder.onGesture(Gesture.Tap(ScenePoint(1f, 1f)))
        holder.onGesture(Gesture.Tap(ScenePoint(1f, 1f)))
        val touched = holder.state.value
        assertEquals(500L, touched.firstTouchMillis)
        assertEquals(0.5f, touched.copy(playMillis = 650).hintAlpha)
        assertEquals(0f, touched.copy(playMillis = 800).hintAlpha)
    }
}
