package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.progress.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ArcadeTest {
    private val docks = District.NetworkDocks

    @Test
    fun eachDistrictOffersItsFourGamesAndItsBoss() {
        assertEquals(
            25,
            Arcade.tiles.values
                .flatten()
                .size,
        )
        assertEquals(MicrogameId.TrafficJam, Arcade.tiles.getValue(docks).last())
    }

    @Test
    fun aGameOpensOnceMetAndABossOnceBeaten() {
        val met =
            SaveData().recordRunEnd(
                docks,
                RunMode.Story,
                1,
                listOf(MicrogameId.PacketRush),
                listOf(MicrogameId.PacketRush, MicrogameId.Firewall, MicrogameId.TrafficJam),
                stageCleared = false,
            )
        assertTrue(Arcade.open(MicrogameId.PacketRush, met))
        assertTrue(Arcade.open(MicrogameId.Firewall, met))
        assertEquals(false, Arcade.open(MicrogameId.TrafficJam, met))
        assertEquals(false, Arcade.open(MicrogameId.LostPacket, met))
        val beaten =
            met.recordRunEnd(
                docks,
                RunMode.Story,
                13,
                listOf(MicrogameId.TrafficJam),
                listOf(MicrogameId.TrafficJam),
                true,
            )
        assertTrue(Arcade.open(MicrogameId.TrafficJam, beaten))
        assertEquals(3, Arcade.openCount(beaten))
    }

    @Test
    fun anArcadeRunKeepsTheBestScorePerGame() {
        val arcade = RunMode.Arcade(MicrogameId.Firewall)
        val first = SaveData().recordRunEnd(docks, arcade, 9, emptyList(), listOf(MicrogameId.Firewall), false)
        val worse = first.recordRunEnd(docks, arcade, 4, emptyList(), listOf(MicrogameId.Firewall), false)
        val better = worse.recordRunEnd(docks, arcade, 12, emptyList(), listOf(MicrogameId.Firewall), false)
        assertEquals(listOf(9, 9, 12), listOf(first, worse, better).map { Arcade.best(MicrogameId.Firewall, it) })
        assertEquals(null, better.districts[docks]?.bestRuns?.firstOrNull())
    }

    @Test
    fun everyGameShowsTheFirstSentenceOfItsConceptCard() {
        Arcade.tiles.values.flatten().forEach { game ->
            val (title, line) = assertNotNull(Cards.conceptLine(game), "$game")
            val card = Cards.details.values.single { it.title == title } as CardDetail.Concept
            assertTrue(card.explanation.startsWith(line.dropLast(1)), "$game: $line")
            assertTrue(line.endsWith("."), "$game: $line")
        }
    }

    @Test
    fun quittingAnArcadeRunGoesBackToTheGalleryAndOtherRunsToTheMap() {
        assertEquals(QuitTarget.Gallery, RunMode.Arcade(MicrogameId.Firewall).quitTarget)
        assertEquals(
            listOf(QuitTarget.Map, QuitTarget.Map),
            listOf(RunMode.Story, RunMode.Endless).map { it.quitTarget },
        )
    }
}
