package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.RoundGain

object PartyLines {
    private const val CLOSE_POINTS = 30

    private val wonByOne =
        listOf(
            "{winner} takes it! Clean, fast, beautiful!",
            "{winner} with the speed run!",
            "That's how you do it, {winner}!",
        )
    private val everyoneSucceeded =
        listOf(
            "Everybody made it! I'm so proud I could crash!",
            "Full house! No losers! Very rare!",
        )
    private val everyoneFailed =
        listOf(
            "Nobody?! NOBODY?!",
            "Glitch is laughing at all of you. I can hear it.",
        )
    private val closeFinish =
        listOf(
            "Photo finish! I need a replay!",
            "Milliseconds! MILLISECONDS!",
        )

    fun roundComment(
        round: Int,
        gains: List<RoundGain>,
        players: List<PartyPlayer>,
    ): String {
        val winners = gains.filter { it.outcome == Outcome.Won }
        val lines =
            when {
                winners.isEmpty() -> everyoneFailed
                gains.size > 1 && winners.size == gains.size -> everyoneSucceeded
                winners.size > 1 && winners[0].points - winners[1].points <= CLOSE_POINTS -> closeFinish
                else -> wonByOne
            }
        val winner = players.firstOrNull { it.id == winners.firstOrNull()?.playerId }?.name.orEmpty()
        return lines[round % lines.size].replace("{winner}", winner)
    }
}
