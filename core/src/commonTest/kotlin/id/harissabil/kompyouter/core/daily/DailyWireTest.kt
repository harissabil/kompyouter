package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.Outcome
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DailyWireTest {
    @Test
    fun aRunIsSentAsWinsAndTimeLeft() {
        val text = DailyJson.request(20_800, listOf(DailyResult(Outcome.Won, 1_200), DailyResult(Outcome.Lost, 0)))
        assertEquals(
            """{"day":20800,"results":[{"won":true,"millisLeft":1200},{"won":false,"millisLeft":0}]}""",
            text,
        )
    }

    @Test
    fun theServersTodayAndReceiptAreRead() {
        val today =
            DailyJson.today(
                """{"day":20800,"number":8,"players":3,"you":{"streak":2,"best":900,"played":false,"score":null,"rank":null,"marks":null},"extra":1}""",
            )
        assertEquals(DailyToday(20_800, 8, 3, DailyStats(streak = 2, best = 900, played = false)), today)
        assertEquals(
            DailyRunReceipt(counted = true, score = 1_840, rank = 1, players = 4, streak = 3, best = 1_840),
            DailyJson.receipt("""{"counted":true,"score":1840,"rank":1,"players":4,"streak":3,"best":1840}"""),
        )
    }

    @Test
    fun brokenServerTextIsRejected() {
        assertNull(DailyJson.today("not json"))
        assertNull(DailyJson.receipt("""{"error":"server error","status":500}"""))
    }
}
