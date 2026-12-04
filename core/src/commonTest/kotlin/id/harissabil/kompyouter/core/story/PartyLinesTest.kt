package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.RoundGain
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PartyLinesTest {
    private val players =
        listOf("Rina", "Bayu", "Sari").mapIndexed {
            index,
            name,
            ->
            PartyPlayer("p$index", name, CursorColor.entries[index], 0, true)
        }

    private fun gain(
        id: String,
        points: Int,
    ) = RoundGain(id, if (points > 0) Outcome.Won else Outcome.Lost, points)

    @Test
    fun kompyPicksTheLineThatFitsTheRound() {
        assertEquals(
            "Rina takes it! Clean, fast, beautiful!",
            PartyLines.roundComment(0, 10, listOf(gain("p0", 420), gain("p1", 0), gain("p2", 0)), players, null),
        )
        assertEquals(
            "Rina with the speed run!",
            PartyLines.roundComment(1, 10, listOf(gain("p0", 420), gain("p1", 200), gain("p2", 0)), players, null),
        )
        assertEquals(
            "Photo finish! I need a replay!",
            PartyLines.roundComment(0, 10, listOf(gain("p0", 420), gain("p1", 400), gain("p2", 0)), players, null),
        )
        assertEquals(
            "Full house! No losers! Very rare!",
            PartyLines.roundComment(1, 10, players.map { gain(it.id, 300) }, players, null),
        )
        assertEquals("Nobody?! NOBODY?!", PartyLines.roundComment(0, 10, players.map { gain(it.id, 0) }, players, null))
        assertEquals(
            "That's how you do it, Rina!",
            PartyLines.roundComment(2, 10, listOf(gain("p0", 300)), players.take(1), null),
        )
    }

    @Test
    fun matchPointLastPlaceAgainLobbyAndPodiumLines() {
        val scored = players.mapIndexed { index, player -> player.copy(score = 300 - index * 100) }
        assertEquals(
            "Final round! Everything on the line!",
            PartyLines.roundComment(8, 10, listOf(gain("p0", 420)), scored, null),
        )
        val again = PartyLines.roundComment(3, 10, listOf(gain("p0", 420), gain("p1", 0), gain("p2", 0)), scored, "p2")
        assertEquals("Sari, buddy. Next round. Believe.", again)
        assertEquals("Grab your phones! I'll wait. Impatiently.", PartyLines.lobbyLine(0))
        assertEquals("4 in, room for 4 more. Phones out!", PartyLines.lobbyLine(4))
        assertEquals("Full house! Somebody press Start!", PartyLines.lobbyLine(8))
        assertEquals("And the champion of the city... Rina!", PartyLines.podiumLine("Rina"))
        assertEquals(24, PartyLines.diceNames.size)
        assertTrue(PartyLines.diceNames.all { it.length <= 8 })
    }
}
