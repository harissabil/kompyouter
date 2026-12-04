package id.harissabil.kompyouter

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.http.content.default
import io.ktor.server.http.content.staticFiles
import io.ktor.server.netty.Netty
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import io.ktor.server.websocket.WebSockets
import io.ktor.server.websocket.pingPeriod
import io.ktor.server.websocket.timeout
import io.ktor.server.websocket.webSocket
import java.io.File
import kotlin.random.Random
import kotlin.time.Duration.Companion.seconds

fun main() {
    val port = System.getenv("PORT")?.toIntOrNull() ?: 8080
    embeddedServer(Netty, port = port, host = "0.0.0.0") {
        module(webRoot = System.getenv("WEB_ROOT")?.let(::File))
    }.start(wait = true)
}

fun Application.module(webRoot: File?) {
    val party = PartyServer(clock = System::currentTimeMillis, random = Random.Default)
    party.startTicking(this)
    install(WebSockets) {
        pingPeriod = 10.seconds
        timeout = 10.seconds
    }
    routing {
        get("/health") {
            call.respondText("ok")
        }
        webSocket("/party/host") { party.host(this) }
        webSocket("/party/{code}") { party.player(call.parameters["code"].orEmpty(), this) }
        if (webRoot != null) staticFiles("/", webRoot) { default("index.html") }
    }
}
