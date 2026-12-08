package id.harissabil.kompyouter.core.daily

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.story.Labels
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DailyWireTest {
    @Test
    fun aRunIsSentAsWinsTimeLeftAndTheGamesPlayed() {
        val plan = DailyBoot.plan(SUNDAY, DailyBoot.pool)
        val text = DailyJson.request(plan, listOf(DailyResult(Outcome.Won, 1_200), DailyResult(Outcome.Lost, 0)))
        val games = plan.games.joinToString(",") { "\"${it.id.name}\"" }
        assertEquals(
            """{"day":$SUNDAY,"results":[{"won":true,"millisLeft":1200},{"won":false,"millisLeft":0}],"games":[$games]}""",
            text,
        )
    }

    @Test
    fun theBreakScheduleIsReadDayByDayAndUnknownNamesAreSkipped() {
        val today =
            DailyJson.today(
                """{"day":20797,"number":4,"players":0,"you":{"streak":0,"best":0,"played":false},"schedule":{"from":20795,"breaks":[[{"district":"OsDiner","twist":"Blink"}],[],[{"district":"Nowhere","twist":"Blink"},{"district":"MemoryLane","twist":"UpsideDown"}]]}}""",
            )
        val schedule = today?.breakSchedule
        assertEquals(20795L, schedule?.from)
        assertEquals(mapOf(District.OsDiner to GlitchEffect.Blink), schedule?.breaksOn(20795))
        assertEquals(emptyMap(), schedule?.breaksOn(20796))
        assertEquals(mapOf(District.MemoryLane to GlitchEffect.UpsideDown), schedule?.breaksOn(20797))
        assertEquals(emptyMap(), schedule?.breaksOn(20798))
    }

    @Test
    fun theGamesAPlayerHasMetAreReadByName() {
        val today =
            DailyJson.today(
                """{"day":20800,"number":8,"players":3,"you":{"streak":0,"best":0,"played":false,"guest":false,"muted":true,"met":["Sweep","NotAGame","LoopCount"]}}""",
            )
        assertEquals(setOf(MicrogameId.Sweep, MicrogameId.LoopCount), today?.metGames)
        assertEquals(true, today?.you?.muted)
    }

    @Test
    fun everyDailyGameHasAHintAndTheOthersHaveNone() {
        val withoutHint = MicrogameId.entries.filter { Labels.Daily.hint(it) == null }
        assertEquals(
            listOf(
                MicrogameId.FullAdder,
                MicrogameId.DinnerRush,
                MicrogameId.TrafficJam,
                MicrogameId.MemoryLeak,
                MicrogameId.InfiniteLoop,
            ).sorted(),
            withoutHint.sorted(),
        )
    }

    @Test
    fun theServersTodayIsRead() {
        val today =
            DailyJson.today(
                """{"day":20800,"number":8,"players":3,"you":{"streak":2,"best":900,"played":false,"fresh":true,"score":null,"rank":null,"marks":null},"extra":1}""",
            )
        assertEquals(DailyToday(20_800, 8, 3, DailyStats(streak = 2, best = 900, played = false, fresh = true)), today)
    }

    @Test
    fun brokenServerTextIsRejected() {
        assertNull(DailyJson.today("not json"))
        assertNull(DailyJson.today("""{"error":"server error","status":500}"""))
    }

    @Test
    fun theDaysGamesAreSentByName() {
        val plan = DailyBoot.plan(20_800, DailyBoot.pool.mapValues { (_, games) -> games.take(1) })
        assertEquals("""["Bit Flip","Core Juggle","Packet Rush","Sweep","Same List?"]""", DailyJson.games(plan))
    }

    @Test
    fun glitchsBreakIsReadAndUnknownTwistsAreDropped() {
        val today =
            DailyJson.today(
                """{"day":20800,"number":8,"players":3,"you":{"streak":0,"best":0,"played":false},""" +
                    """"breaks":[{"district":"OsDiner","twist":"Mirror"},{"district":"MemoryLane","twist":"Junk"}]}""",
            )
        assertEquals(mapOf(District.OsDiner to GlitchEffect.Mirror), today?.brokenDistricts)
    }

    @Test
    fun todaysCardIsAConceptFromOneOfTodaysGames() {
        repeat(40) { offset ->
            val plan = DailyBoot.plan(SUNDAY + offset, DailyBoot.pool)
            val card = DailyBoot.card(plan)
            assertTrue(plan.games.any { card in Unlocks.conceptsOf(it.id) }, "day $offset card $card")
        }
    }

    @Test
    fun thePageGetsTheThirtyConceptCardsWithTheirFullKompydexText() {
        val cards =
            Json.decodeFromString(
                DailyCards.serializer(),
                DailyJson.cards(DailyBoot.plan(SUNDAY, DailyBoot.pool)),
            )
        assertEquals((1..30).toList(), cards.all.map { it.number })
        cards.all.forEach { card ->
            val concept = Cards.details.getValue(card.number) as CardDetail.Concept
            assertEquals(concept.explanation to concept.inRealLife, card.explanation to card.inRealLife)
        }
        assertEquals("Binary" to "SiliconStreet", cards.all.first().title to cards.all.first().district)
        assertEquals(cards.all.first { it.number == cards.today.number }, cards.today)
    }
}
