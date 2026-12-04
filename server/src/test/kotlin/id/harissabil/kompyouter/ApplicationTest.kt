package id.harissabil.kompyouter

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.party.ClientMessage
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.JoinRefusal
import id.harissabil.kompyouter.core.party.PartyJson
import id.harissabil.kompyouter.core.party.ServerMessage
import io.ktor.client.plugins.websocket.DefaultClientWebSocketSession
import io.ktor.client.plugins.websocket.webSocketSession
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import io.ktor.websocket.Frame
import io.ktor.websocket.close
import io.ktor.websocket.readText
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import io.ktor.client.plugins.websocket.WebSockets as ClientWebSockets

class ApplicationTest {
    private fun ApplicationTestBuilder.party() = createClient { install(ClientWebSockets) }

    private suspend fun DefaultClientWebSocketSession.say(message: ClientMessage) =
        send(Frame.Text(PartyJson.encode(message)))

    private suspend fun DefaultClientWebSocketSession.hear(): ServerMessage =
        withTimeout(10_000) {
            val frame = incoming.receive() as Frame.Text
            requireNotNull(PartyJson.decodeServer(frame.readText()))
        }

    @Test
    fun healthRespondsOk() =
        testApplication {
            application { module(webRoot = null) }
            val response = client.get("/health")
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("ok", response.bodyAsText())
        }

    @Test
    fun aPhoneJoinsPlaysOneRoundAndSeesTheResults() =
        testApplication {
            application { module(webRoot = null) }
            val client = party()
            val host = client.webSocketSession("/party/host")
            host.say(ClientMessage.Host(listOf(District.SiliconStreet)))
            val code = assertIs<ServerMessage.Lobby>(host.hear()).code
            val phone = client.webSocketSession("/party/${code.lowercase()}")
            phone.say(ClientMessage.Join("phone-1", "Rina", CursorColor.Pink))
            assertEquals(listOf("Rina"), assertIs<ServerMessage.Lobby>(host.hear()).players.map { it.name })
            assertIs<ServerMessage.Lobby>(phone.hear())
            host.say(ClientMessage.Start)
            val round = assertIs<ServerMessage.RoundStart>(phone.hear())
            assertIs<ServerMessage.RoundStart>(host.hear())
            phone.say(ClientMessage.Result(round.round, Outcome.Won, millisLeft = 2_000))
            assertIs<ServerMessage.RoundProgress>(host.hear())
            val results = assertIs<ServerMessage.RoundResults>(host.hear())
            assertEquals(Outcome.Won, results.gains.single().outcome)
            assertEquals(results, phone.hear())
            host.close()
            phone.close()
        }

    @Test
    fun anUnknownCodeIsRefusedAndTheHostLeavingTellsThePhones() =
        testApplication {
            application { module(webRoot = null) }
            val client = party()
            val stray = client.webSocketSession("/party/ZZZZ")
            stray.say(ClientMessage.Join("p", "Sari", CursorColor.Blue))
            assertEquals(ServerMessage.Refused(JoinRefusal.NoRoom), stray.hear())
            val host = client.webSocketSession("/party/host")
            host.say(ClientMessage.Host(emptyList()))
            val code = assertIs<ServerMessage.Lobby>(host.hear()).code
            val phone = client.webSocketSession("/party/$code")
            phone.say(ClientMessage.Join("p", "Sari", CursorColor.Blue))
            assertIs<ServerMessage.Lobby>(phone.hear())
            assertIs<ServerMessage.Lobby>(host.hear())
            host.close()
            assertEquals(ServerMessage.HostLeft, phone.hear())
            assertNull(withTimeout(10_000) { phone.incoming.receiveCatching().getOrNull() })
        }

    @Test
    fun aPhoneThatLeavesTheLobbyIsRemovedAndOneThatDropsIsGreyed() =
        testApplication {
            application { module(webRoot = null) }
            val client = party()
            val host = client.webSocketSession("/party/host")
            host.say(ClientMessage.Host(emptyList()))
            val code = assertIs<ServerMessage.Lobby>(host.hear()).code
            val leaver = client.webSocketSession("/party/$code")
            leaver.say(ClientMessage.Join("leaver", "Rina", CursorColor.Pink))
            assertIs<ServerMessage.Lobby>(host.hear())
            val dropper = client.webSocketSession("/party/$code")
            dropper.say(ClientMessage.Join("dropper", "Bayu", CursorColor.Blue))
            assertIs<ServerMessage.Lobby>(host.hear())
            leaver.say(ClientMessage.Leave)
            assertEquals(listOf("Bayu"), assertIs<ServerMessage.Lobby>(host.hear()).players.map { it.name })
            dropper.close()
            val greyed = assertIs<ServerMessage.Lobby>(host.hear()).players.single()
            assertEquals("Bayu" to false, greyed.name to greyed.connected)
            host.close()
        }
}
