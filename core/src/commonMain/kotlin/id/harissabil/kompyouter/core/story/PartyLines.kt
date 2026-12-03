package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.RoundGain

object PartyLines {
    private const val CLOSE_POINTS = 30

    val diceNames =
        listOf(
            "Pixel",
            "Bitbot",
            "Nibble",
            "Chippy",
            "Sprite",
            "Floppy",
            "Turbo",
            "Zippy",
            "Ping",
            "Loopy",
            "Nano",
            "Megabit",
            "Kilobyte",
            "Bleep",
            "Bloop",
            "Cookie",
            "Widget",
            "Gizmo",
            "Qwerty",
            "Hotkey",
            "Spacebar",
            "Pointer",
            "Modem",
            "Dongle",
        )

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
    private const val LAST_PLACE_AGAIN = "{loser}, buddy. Next round. Believe."
    private const val MATCH_POINT = "Final round! Everything on the line!"
    private const val PODIUM = "And the champion of the city... {name}!"
    private const val LOBBY_EMPTY = "Grab your phones! I'll wait. Impatiently."
    private const val LOBBY_SOME = "{n} in, room for {m} more. Phones out!"
    private const val LOBBY_FULL = "Full house! Somebody press Start!"

    fun lastPlace(players: List<PartyPlayer>): String? {
        if (players.size < 2) return null
        val lowest = players.minOf { it.score }
        return players.singleOrNull { it.score == lowest }?.id
    }

    fun roundComment(
        round: Int,
        rounds: Int,
        gains: List<RoundGain>,
        players: List<PartyPlayer>,
        previousLast: String?,
    ): String {
        val winners = gains.filter { it.outcome == Outcome.Won }
        val last = lastPlace(players)
        val lines =
            when {
                round + 2 == rounds -> listOf(MATCH_POINT)
                winners.isEmpty() -> everyoneFailed
                gains.size > 1 && winners.size == gains.size -> everyoneSucceeded
                winners.size > 1 && winners[0].points - winners[1].points <= CLOSE_POINTS -> closeFinish
                last != null && last == previousLast -> listOf(LAST_PLACE_AGAIN)
                else -> wonByOne
            }
        val winner = players.firstOrNull { it.id == winners.firstOrNull()?.playerId }?.name.orEmpty()
        val loser = players.firstOrNull { it.id == last }?.name.orEmpty()
        return lines[round % lines.size].replace("{winner}", winner).replace("{loser}", loser)
    }

    fun lobbyLine(players: Int): String =
        when (players) {
            0 -> {
                LOBBY_EMPTY
            }

            Party.MAX_PLAYERS -> {
                LOBBY_FULL
            }

            else -> {
                LOBBY_SOME
                    .replace(
                        "{n}",
                        players.toString(),
                    ).replace("{m}", (Party.MAX_PLAYERS - players).toString())
            }
        }

    fun podiumLine(name: String): String = PODIUM.replace("{name}", name)
}
