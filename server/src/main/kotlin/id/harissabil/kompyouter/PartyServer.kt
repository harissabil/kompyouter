package id.harissabil.kompyouter

import id.harissabil.kompyouter.core.party.ClientMessage
import id.harissabil.kompyouter.core.party.JoinRefusal
import id.harissabil.kompyouter.core.party.Outbound
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyJson
import id.harissabil.kompyouter.core.party.PartyRoom
import id.harissabil.kompyouter.core.party.Recipient
import id.harissabil.kompyouter.core.party.ServerMessage
import id.harissabil.kompyouter.core.party.Step
import io.ktor.websocket.Frame
import io.ktor.websocket.WebSocketSession
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

private class Room(
    var state: PartyRoom,
    val host: WebSocketSession,
    val players: MutableMap<String, WebSocketSession> = mutableMapOf(),
)

class PartyServer(
    private val clock: () -> Long,
    private val random: Random,
) {
    private val lock = Mutex()
    private val rooms = mutableMapOf<String, Room>()

    fun startTicking(scope: CoroutineScope) {
        scope.launch {
            while (isActive) {
                delay(TICK_MILLIS)
                lock.withLock { rooms.values.toList().forEach { room -> apply(room, Party.tick(room.state, clock())) } }
            }
        }
    }

    suspend fun host(session: WebSocketSession) {
        val first = (session.incoming.receiveCatching().getOrNull() as? Frame.Text)?.readText()
        val open = first?.let(PartyJson::decodeClient) as? ClientMessage.Host ?: return session.close()
        val room =
            lock.withLock {
                val code = generateSequence { Party.newCode(random) }.first { it !in rooms }
                Room(Party.open(code, random.nextLong(), open), session).also { rooms[code] = it }
            }
        session.send(room.state.lobby)
        try {
            for (frame in session.incoming) {
                val message = (frame as? Frame.Text)?.readText()?.let(PartyJson::decodeClient)
                when (message) {
                    ClientMessage.Start -> {
                        lock.withLock { apply(room, Party.start(room.state, clock())) }
                    }

                    ClientMessage.PlayAgain -> {
                        lock.withLock { apply(room, Party.playAgain(room.state)) }
                    }

                    is ClientMessage.Settings -> {
                        lock.withLock {
                            apply(
                                room,
                                Party.settings(room.state, message.settings),
                            )
                        }
                    }

                    ClientMessage.Leave -> {
                        break
                    }

                    is ClientMessage.Host, is ClientMessage.Join, ClientMessage.Ready, is ClientMessage.Result,
                    null,
                    -> {
                        Unit
                    }
                }
            }
        } finally {
            lock.withLock {
                rooms.remove(room.state.code)
                room.players.values.forEach {
                    it.send(ServerMessage.HostLeft)
                    it.close()
                }
            }
        }
    }

    suspend fun player(
        code: String,
        session: WebSocketSession,
    ) {
        val first = (session.incoming.receiveCatching().getOrNull() as? Frame.Text)?.readText()
        val join = first?.let(PartyJson::decodeClient) as? ClientMessage.Join ?: return session.close()
        val room = lock.withLock { rooms[code.uppercase()] }
        if (room == null) {
            session.send(ServerMessage.Refused(JoinRefusal.NoRoom))
            return session.close()
        }
        val accepted =
            lock.withLock {
                val step = Party.join(room.state, join)
                val joined = step.room.players.any { it.id == join.playerId }
                if (joined) room.players[join.playerId] = session
                apply(room, step)
                if (!joined) session.close()
                joined
            }
        if (!accepted) return
        var leaving = false
        try {
            for (frame in session.incoming) {
                val message = (frame as? Frame.Text)?.readText()?.let(PartyJson::decodeClient)
                when (message) {
                    is ClientMessage.Result -> {
                        lock.withLock {
                            apply(
                                room,
                                Party.result(room.state, join.playerId, message, clock()),
                            )
                        }
                    }

                    ClientMessage.Ready -> {
                        lock.withLock { apply(room, Party.ready(room.state, join.playerId)) }
                    }

                    ClientMessage.Leave -> {
                        leaving = true
                        break
                    }

                    is ClientMessage.Host, is ClientMessage.Join, ClientMessage.Start, ClientMessage.PlayAgain,
                    is ClientMessage.Settings, null,
                    -> {
                        Unit
                    }
                }
            }
        } finally {
            lock.withLock {
                if (room.players[join.playerId] === session) {
                    room.players.remove(join.playerId)
                    val step =
                        if (leaving) {
                            Party.leave(room.state, join.playerId)
                        } else {
                            Party.drop(room.state, join.playerId, clock())
                        }
                    apply(room, step)
                }
            }
        }
    }

    private suspend fun apply(
        room: Room,
        step: Step,
    ) {
        room.state = step.room
        step.out.forEach { send(room, it) }
    }

    private suspend fun send(
        room: Room,
        outbound: Outbound,
    ) {
        when (val to = outbound.to) {
            Recipient.Host -> room.host.send(outbound.message)
            Recipient.Everyone -> (room.players.values + room.host).forEach { it.send(outbound.message) }
            is Recipient.Player -> room.players[to.id]?.send(outbound.message)
        }
    }

    private suspend fun WebSocketSession.send(message: ServerMessage) {
        outgoing.trySend(Frame.Text(PartyJson.encode(message)))
    }

    private companion object {
        const val TICK_MILLIS = 200L
    }
}
