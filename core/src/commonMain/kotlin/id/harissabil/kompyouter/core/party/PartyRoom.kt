package id.harissabil.kompyouter.core.party

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.PartyLines
import kotlin.math.roundToInt
import kotlin.random.Random

sealed interface Recipient {
    data object Host : Recipient

    data object Everyone : Recipient

    data class Player(
        val id: String,
    ) : Recipient
}

data class Outbound(
    val to: Recipient,
    val message: ServerMessage,
)

data class RoundEntry(
    val outcome: Outcome,
    val points: Int,
)

sealed interface PartyPhase {
    data object Lobby : PartyPhase

    data class Playing(
        val round: Int,
        val game: MicrogameId,
        val seed: Long,
        val startsAtMillis: Long,
        val endsAtMillis: Long,
        val durationMillis: Long,
        val entries: Map<String, RoundEntry>,
    ) : PartyPhase

    data class Results(
        val round: Int,
        val game: MicrogameId,
        val nextAtMillis: Long,
    ) : PartyPhase

    data object Podium : PartyPhase
}

data class PartyRoom(
    val code: String,
    val seed: Long,
    val match: Int,
    val unlocked: List<District>,
    val settings: MatchSettings,
    val players: List<PartyPlayer>,
    val phase: PartyPhase,
    val removeDroppedAt: Map<String, Long>,
) {
    val lobby: ServerMessage.Lobby
        get() = ServerMessage.Lobby(code, settings, unlocked, players, started = phase != PartyPhase.Lobby)
}

data class Step(
    val room: PartyRoom,
    val out: List<Outbound>,
)

sealed interface ScoreGap {
    data class Ahead(
        val points: Int,
        val of: String,
    ) : ScoreGap

    data class Behind(
        val points: Int,
        val of: String,
    ) : ScoreGap
}

object Party {
    const val MAX_PLAYERS = 8
    const val NAME_LIMIT = 8
    const val START_DELAY_MILLIS = 1_000L
    const val RESULTS_MILLIS = 5_000L
    const val GRACE_MILLIS = 2_000L
    const val REJOIN_MILLIS = 30_000L
    const val ROUNDS_PER_SPEED_UP = 3
    val roundChoices = listOf(5, 10, 15)
    private const val DEFAULT_ROUNDS = 10
    private const val WIN_POINTS = 100
    private const val TIME_POINTS = 400
    private const val CODE_LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    private const val ROUND_SEED = 7_919L
    private const val MATCH_SEED = 104_729L

    fun newCode(random: Random): String =
        CharArray(4) {
            CODE_LETTERS[random.nextInt(CODE_LETTERS.length)]
        }.concatToString()

    fun open(
        code: String,
        seed: Long,
        host: ClientMessage.Host,
    ): PartyRoom {
        val unlocked = host.unlocked.distinct().ifEmpty { listOf(District.SiliconStreet) }
        return PartyRoom(
            code = code,
            seed = seed,
            match = 0,
            unlocked = unlocked,
            settings = MatchSettings(DEFAULT_ROUNDS, PartySpeed.Normal, unlocked),
            players = emptyList(),
            phase = PartyPhase.Lobby,
            removeDroppedAt = emptyMap(),
        )
    }

    fun tempo(
        speed: PartySpeed,
        round: Int,
    ): Tempo {
        val (first, last) =
            when (speed) {
                PartySpeed.Chill -> 1 to 3
                PartySpeed.Normal -> 2 to 4
                PartySpeed.Spicy -> 3 to 5
            }
        return Tempo.forParty(minOf(last, first + round / ROUNDS_PER_SPEED_UP))
    }

    fun level(
        speed: PartySpeed,
        round: Int,
        rounds: Int,
    ): Level =
        when (speed) {
            PartySpeed.Chill -> if (round < rounds / 2) Level.One else Level.Two
            PartySpeed.Normal -> if (round < 2) Level.One else Level.Two
            PartySpeed.Spicy -> if (round >= rounds - rounds / 3) Level.Three else Level.Two
        }

    fun score(
        outcome: Outcome,
        millisLeft: Long,
        durationMillis: Long,
    ): Int =
        when (outcome) {
            Outcome.Won -> {
                WIN_POINTS +
                    (TIME_POINTS * millisLeft.coerceIn(0, durationMillis).toFloat() / durationMillis).roundToInt()
            }

            Outcome.Lost -> {
                0
            }
        }

    fun places(players: List<PartyPlayer>): Map<String, Int> =
        players.associate { player -> player.id to 1 + players.count { it.score > player.score } }

    fun gap(
        players: List<PartyPlayer>,
        playerId: String,
    ): ScoreGap? {
        val me = players.firstOrNull { it.id == playerId } ?: return null
        val above = players.filter { it.score > me.score }.minByOrNull { it.score }
        if (above != null) return ScoreGap.Behind(above.score - me.score, above.name)
        val below = players.filter { it.score < me.score }.maxByOrNull { it.score } ?: return null
        return ScoreGap.Ahead(me.score - below.score, below.name)
    }

    fun uniqueName(
        wanted: String,
        taken: Set<String>,
    ): String {
        if (wanted !in taken) return wanted
        PartyLines.diceNames.firstOrNull { wanted in PartyLines.diceNames && it !in taken }?.let { return it }
        return generateSequence(2) { it + 1 }
            .map { number -> wanted.take(NAME_LIMIT - number.toString().length) + number }
            .first { it !in taken }
    }

    fun game(
        room: PartyRoom,
        round: Int,
        previous: MicrogameId?,
    ): MicrogameId {
        val pool = room.settings.districts.flatMap { Microgames.plans.getValue(it).pool }
        val choices = (pool - setOfNotNull(previous)).ifEmpty { pool }
        return choices.random(Random(room.seed + room.match * MATCH_SEED + round * ROUND_SEED))
    }

    fun roundSeed(
        room: PartyRoom,
        round: Int,
    ): Long = Random(room.seed + room.match * MATCH_SEED + round).nextLong()

    fun settings(
        room: PartyRoom,
        settings: MatchSettings,
    ): Step {
        val districts = settings.districts.filter { it in room.unlocked }.distinct()
        val valid = room.phase == PartyPhase.Lobby && settings.rounds in roundChoices && districts.isNotEmpty()
        if (!valid) return Step(room, emptyList())
        val changed = room.copy(settings = settings.copy(districts = districts))
        return Step(changed, listOf(Outbound(Recipient.Everyone, changed.lobby)))
    }

    fun join(
        room: PartyRoom,
        join: ClientMessage.Join,
    ): Step {
        val known = room.players.firstOrNull { it.id == join.playerId }
        if (known != null) {
            val back =
                room.copy(
                    players = room.players.map { if (it.id == join.playerId) it.copy(connected = true) else it },
                    removeDroppedAt = room.removeDroppedAt - join.playerId,
                )
            return Step(back, listOf(Outbound(Recipient.Everyone, back.lobby)))
        }
        val name = join.name.trim().take(NAME_LIMIT)
        val refusal =
            when {
                room.phase != PartyPhase.Lobby -> JoinRefusal.Started
                room.players.size >= MAX_PLAYERS -> JoinRefusal.Full
                name.isEmpty() -> JoinRefusal.BadName
                else -> null
            }
        if (refusal !=
            null
        ) {
            return Step(room, listOf(Outbound(Recipient.Player(join.playerId), ServerMessage.Refused(refusal))))
        }
        val taken = room.players.map { it.color }.toSet()
        val color = if (join.color in taken) CursorColor.entries.first { it !in taken } else join.color
        val unique = uniqueName(name, room.players.map { it.name }.toSet())
        val joined =
            room.copy(
                players =
                    room.players + PartyPlayer(join.playerId, unique, color, score = 0, connected = true),
            )
        return Step(joined, listOf(Outbound(Recipient.Everyone, joined.lobby)))
    }

    fun ready(
        room: PartyRoom,
        playerId: String,
    ): Step {
        if (room.phase != PartyPhase.Lobby) return Step(room, emptyList())
        val ready = room.copy(players = room.players.map { if (it.id == playerId) it.copy(ready = true) else it })
        return Step(ready, listOf(Outbound(Recipient.Everyone, ready.lobby)))
    }

    fun leave(
        room: PartyRoom,
        playerId: String,
    ): Step =
        if (room.phase == PartyPhase.Lobby) {
            remove(room, setOf(playerId))
        } else {
            disconnect(room, playerId)
        }

    fun drop(
        room: PartyRoom,
        playerId: String,
        nowMillis: Long,
    ): Step {
        val step = disconnect(room, playerId)
        if (room.phase != PartyPhase.Lobby) return step
        return step.copy(
            room =
                step.room.copy(
                    removeDroppedAt =
                        room.removeDroppedAt + (playerId to nowMillis + REJOIN_MILLIS),
                ),
        )
    }

    private fun disconnect(
        room: PartyRoom,
        playerId: String,
    ): Step {
        val dropped =
            room.copy(
                players =
                    room.players.map {
                        if (it.id ==
                            playerId
                        ) {
                            it.copy(connected = false)
                        } else {
                            it
                        }
                    },
            )
        return Step(dropped, listOf(Outbound(Recipient.Everyone, dropped.lobby)))
    }

    private fun remove(
        room: PartyRoom,
        playerIds: Set<String>,
    ): Step {
        val left =
            room.copy(
                players = room.players.filter { it.id !in playerIds },
                removeDroppedAt =
                    room.removeDroppedAt - playerIds,
            )
        return Step(left, listOf(Outbound(Recipient.Everyone, left.lobby)))
    }

    fun start(
        room: PartyRoom,
        nowMillis: Long,
    ): Step {
        val canStart = room.phase == PartyPhase.Lobby && room.players.any { it.connected }
        if (!canStart) return Step(room, emptyList())
        val fresh =
            room.copy(
                players = room.players.filter { it.connected }.map { it.copy(score = 0) },
                removeDroppedAt = emptyMap(),
            )
        return startRound(fresh, round = 0, previous = null, nowMillis)
    }

    fun playAgain(room: PartyRoom): Step {
        if (room.phase != PartyPhase.Podium) return Step(room, emptyList())
        val players = room.players.filter { it.connected }.map { it.copy(score = 0, ready = true) }
        val lobby = room.copy(match = room.match + 1, players = players, phase = PartyPhase.Lobby)
        return Step(lobby, listOf(Outbound(Recipient.Everyone, lobby.lobby)))
    }

    private fun startRound(
        room: PartyRoom,
        round: Int,
        previous: MicrogameId?,
        nowMillis: Long,
    ): Step {
        val game = game(room, round, previous)
        val seed = roundSeed(room, round)
        val speed = room.settings.speed
        val duration =
            Microgames
                .start(
                    game,
                    seed,
                    tempo(speed, round),
                    level(speed, round, room.settings.rounds),
                ).durationMillis
        val startsAt = nowMillis + START_DELAY_MILLIS
        val playing =
            PartyPhase.Playing(
                round,
                game,
                seed,
                startsAt,
                startsAt + duration + GRACE_MILLIS,
                duration,
                emptyMap(),
            )
        val message = ServerMessage.RoundStart(round, room.settings, game, seed, START_DELAY_MILLIS)
        return Step(room.copy(phase = playing), listOf(Outbound(Recipient.Everyone, message)))
    }

    fun result(
        room: PartyRoom,
        playerId: String,
        result: ClientMessage.Result,
        nowMillis: Long,
    ): Step {
        val playing = room.phase as? PartyPhase.Playing ?: return Step(room, emptyList())
        val known = room.players.any { it.id == playerId }
        if (!known || result.round != playing.round || playerId in playing.entries) return Step(room, emptyList())
        val entry = RoundEntry(result.outcome, score(result.outcome, result.millisLeft, playing.durationMillis))
        val entries = playing.entries + (playerId to entry)
        val updated = room.copy(phase = playing.copy(entries = entries))
        val progress = ServerMessage.RoundProgress(playing.round, entries.mapValues { it.value.outcome })
        val ticked = tick(updated, nowMillis)
        return Step(ticked.room, listOf(Outbound(Recipient.Host, progress)) + ticked.out)
    }

    fun tick(
        room: PartyRoom,
        nowMillis: Long,
    ): Step =
        when (val phase = room.phase) {
            is PartyPhase.Playing -> {
                val everyoneIn = room.players.filter { it.connected }.all { it.id in phase.entries }
                if (everyoneIn ||
                    nowMillis >= phase.endsAtMillis
                ) {
                    endRound(room, phase, nowMillis)
                } else {
                    Step(room, emptyList())
                }
            }

            is PartyPhase.Results -> {
                when {
                    nowMillis < phase.nextAtMillis -> {
                        Step(room, emptyList())
                    }

                    phase.round + 1 >= room.settings.rounds -> {
                        Step(
                            room.copy(phase = PartyPhase.Podium),
                            listOf(Outbound(Recipient.Everyone, ServerMessage.Podium(room.players))),
                        )
                    }

                    else -> {
                        startRound(room, phase.round + 1, phase.game, nowMillis)
                    }
                }
            }

            PartyPhase.Lobby -> {
                val expired = room.removeDroppedAt.filterValues { nowMillis >= it }.keys
                if (expired.isEmpty()) Step(room, emptyList()) else remove(room, expired)
            }

            PartyPhase.Podium -> {
                Step(room, emptyList())
            }
        }

    private fun endRound(
        room: PartyRoom,
        playing: PartyPhase.Playing,
        nowMillis: Long,
    ): Step {
        val missed = RoundEntry(Outcome.Lost, 0)
        val gains =
            room.players
                .map {
                    RoundGain(
                        it.id,
                        (playing.entries[it.id] ?: missed).outcome,
                        (playing.entries[it.id] ?: missed).points,
                    )
                }.sortedByDescending { it.points }
        val players =
            room.players
                .map { player -> player.copy(score = player.score + gains.first { it.playerId == player.id }.points) }
                .sortedByDescending { it.score }
        val ended =
            room.copy(
                players = players,
                phase =
                    PartyPhase.Results(
                        playing.round,
                        playing.game,
                        nowMillis + RESULTS_MILLIS,
                    ),
            )
        val message =
            ServerMessage.RoundResults(
                playing.round,
                room.settings.rounds,
                playing.game,
                gains,
                players,
                RESULTS_MILLIS,
            )
        return Step(ended, listOf(Outbound(Recipient.Everyone, message)))
    }
}
