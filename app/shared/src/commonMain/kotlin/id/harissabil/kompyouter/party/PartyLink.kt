package id.harissabil.kompyouter.party

import id.harissabil.kompyouter.core.party.ClientMessage
import id.harissabil.kompyouter.core.party.PartyJson
import id.harissabil.kompyouter.core.party.ServerMessage
import io.ktor.client.HttpClient
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

const val PARTY_ADDRESS = "wss://kompyouter.dev/party/"

class PartyLink(
    private val scope: CoroutineScope,
) {
    private val queue = Channel<ClientMessage>(Channel.UNLIMITED)

    fun open(
        path: String,
        first: ClientMessage,
        onMessage: (ServerMessage) -> Unit,
        onClosed: () -> Unit,
    ) {
        scope.launch {
            val session =
                runCatching {
                    HttpClient { install(WebSockets) }.use { client ->
                        client.webSocket(PARTY_ADDRESS + path) {
                            send(Frame.Text(PartyJson.encode(first)))
                            val writer =
                                launch {
                                    for (message in queue) send(Frame.Text(PartyJson.encode(message)))
                                    close()
                                }
                            for (frame in incoming) {
                                (frame as? Frame.Text)?.readText()?.let(PartyJson::decodeServer)?.let(onMessage)
                            }
                            writer.cancel()
                        }
                    }
                }
            session.exceptionOrNull()?.let { if (it is CancellationException) throw it }
            onClosed()
        }
    }

    fun send(message: ClientMessage) {
        queue.trySend(message)
    }

    fun leave() {
        queue.trySend(ClientMessage.Leave)
        queue.close()
    }
}
