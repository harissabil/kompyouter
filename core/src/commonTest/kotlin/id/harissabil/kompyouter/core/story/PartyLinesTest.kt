package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.RoundGain
import kotlin.test.Test
import kotlin.test.assertEquals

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
            PartyLines.roundComment(0, listOf(gain("p0", 420), gain("p1", 0), gain("p2", 0)), players),
        )
        assertEquals(
            "Rina with the speed run!",
            PartyLines.roundComment(1, listOf(gain("p0", 420), gain("p1", 200), gain("p2", 0)), players),
        )
        assertEquals(
            "Photo finish! I need a replay!",
            PartyLines.roundComment(0, listOf(gain("p0", 420), gain("p1", 400), gain("p2", 0)), players),
        )
        assertEquals(
            "Full house! No losers! Very rare!",
            PartyLines.roundComment(1, players.map { gain(it.id, 300) }, players),
        )
        assertEquals("Nobody?! NOBODY?!", PartyLines.roundComment(0, players.map { gain(it.id, 0) }, players))
        assertEquals(
            "That's how you do it, Rina!",
            PartyLines.roundComment(2, listOf(gain("p0", 300)), players.take(1)),
        )
    }
}
