package id.harissabil.kompyouter.core.party

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.Microgames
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

    data object Finished : PartyPhase
}

data class PartyRoom(
    val code: String,
    val seed: Long,
    val rounds: Int,
    val districts: List<District>,
    val players: List<PartyPlayer>,
    val phase: PartyPhase,
) {
    val lobby: ServerMessage.Lobby
        get() = ServerMessage.Lobby(code, rounds, players)
}

data class Step(
    val room: PartyRoom,
    val out: List<Outbound>,
)

object Party {
    const val MAX_PLAYERS = 8
    const val NAME_LIMIT = 8
    const val START_DELAY_MILLIS = 3_000L
    const val RESULTS_MILLIS = 5_000L
    const val GRACE_MILLIS = 2_000L
    const val ROUNDS_PER_SPEED_UP = 3
    val roundChoices = listOf(5, 10, 15)
    private const val DEFAULT_ROUNDS = 10
    private const val WIN_POINTS = 100
    private const val TIME_POINTS = 400
    private const val MAX_TEMPO_STEP = 3
    private const val CODE_LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"

    fun newCode(random: Random): String =
        CharArray(4) {
            CODE_LETTERS[random.nextInt(CODE_LETTERS.length)]
        }.concatToString()

    fun open(
        code: String,
        seed: Long,
        host: ClientMessage.Host,
    ): PartyRoom =
        PartyRoom(
            code = code,
            seed = seed,
            rounds = host.rounds.takeIf { it in roundChoices } ?: DEFAULT_ROUNDS,
            districts = host.districts.distinct().ifEmpty { listOf(District.SiliconStreet) },
            players = emptyList(),
            phase = PartyPhase.Lobby,
        )

    fun tempo(round: Int): Tempo = Tempo.forParty(minOf(MAX_TEMPO_STEP, 1 + round / ROUNDS_PER_SPEED_UP))

    fun level(
        round: Int,
        rounds: Int,
    ): Level = if (round < rounds / 2) Level.One else Level.Two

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

    fun game(
        room: PartyRoom,
        round: Int,
        previous: MicrogameId?,
    ): MicrogameId {
        val pool = room.districts.flatMap { Microgames.plans.getValue(it).pool }
        val choices = (pool - setOfNotNull(previous)).ifEmpty { pool }
        return choices.random(Random(room.seed + round * ROUND_SEED))
    }

    fun roundSeed(
        room: PartyRoom,
        round: Int,
    ): Long = Random(room.seed + round).nextLong()

    fun join(
        room: PartyRoom,
        join: ClientMessage.Join,
    ): Step {
        val known = room.players.firstOrNull { it.id == join.playerId }
        if (known != null) {
            val players = room.players.map { if (it.id == join.playerId) it.copy(connected = true) else it }
            return Step(
                room.copy(players = players),
                listOf(Outbound(Recipient.Everyone, room.copy(players = players).lobby)),
            )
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
        val players = room.players + PartyPlayer(join.playerId, name, color, score = 0, connected = true)
        val joined = room.copy(players = players)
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
    ): Step {
        val players =
            if (room.phase == PartyPhase.Lobby) {
                room.players.filter { it.id != playerId }
            } else {
                room.players.map { if (it.id == playerId) it.copy(connected = false) else it }
            }
        val left = room.copy(players = players)
        return Step(left, listOf(Outbound(Recipient.Everyone, left.lobby)))
    }

    fun start(
        room: PartyRoom,
        nowMillis: Long,
    ): Step {
        val canStart =
            (room.phase == PartyPhase.Lobby || room.phase == PartyPhase.Finished) && room.players.any { it.connected }
        if (!canStart) return Step(room, emptyList())
        val fresh = room.copy(players = room.players.filter { it.connected }.map { it.copy(score = 0) })
        return startRound(fresh, round = 0, previous = null, nowMillis)
    }

    private fun startRound(
        room: PartyRoom,
        round: Int,
        previous: MicrogameId?,
        nowMillis: Long,
    ): Step {
        val game = game(room, round, previous)
        val seed = roundSeed(room, round)
        val duration = Microgames.start(game, seed, tempo(round), level(round, room.rounds)).durationMillis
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
        val message = ServerMessage.RoundStart(round, room.rounds, game, seed, START_DELAY_MILLIS)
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
        val updated = room.copy(phase = playing.copy(entries = playing.entries + (playerId to entry)))
        val progress =
            ServerMessage.RoundProgress(
                playing.round,
                (playing.entries + (playerId to entry)).mapValues {
                    it.value.outcome
                },
            )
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
                    nowMillis < phase.nextAtMillis -> Step(room, emptyList())
                    phase.round + 1 >= room.rounds -> Step(room.copy(phase = PartyPhase.Finished), emptyList())
                    else -> startRound(room, phase.round + 1, phase.game, nowMillis)
                }
            }

            PartyPhase.Lobby, PartyPhase.Finished -> {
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
            room.players.map { player ->
                player.copy(
                    score =
                        player.score + gains.first { it.playerId == player.id }.points,
                )
            }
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
        val message = ServerMessage.RoundResults(playing.round, room.rounds, gains, players)
        return Step(ended, listOf(Outbound(Recipient.Everyone, message)))
    }

    private const val ROUND_SEED = 7_919L
}
