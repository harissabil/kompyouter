package id.harissabil.kompyouter.core.microgames.network

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.abs
import kotlin.random.Random

enum class Disguise { None, Envelope }

sealed interface Visitor {
    data class Friend(
        val mark: Mark,
    ) : Visitor

    data class Spiky(
        val disguise: Disguise,
    ) : Visitor
}

sealed interface Flight {
    data object Waiting : Flight

    data object Flying : Flight

    data class Blocked(
        val atMillis: Long,
        val x: Float,
    ) : Flight

    data class Arrived(
        val atMillis: Long,
    ) : Flight
}

data class Incoming(
    val visitor: Visitor,
    val laneY: Float,
    val spawnAtMillis: Long,
    val flight: Flight,
)

data class FirewallRound(
    val incoming: List<Incoming>,
    val speed: Float,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun xOf(packet: Incoming): Float =
        when (val flight = packet.flight) {
            Flight.Waiting -> Firewall.SPAWN_X
            Flight.Flying -> Firewall.SPAWN_X + speed * (elapsedMillis - packet.spawnAtMillis)
            is Flight.Blocked -> flight.x
            is Flight.Arrived -> Firewall.WALL_X
        }
}

object Firewall : Microgame<FirewallRound> {
    const val SPAWN_X = -60f
    const val WALL_X = 820f
    const val TAP_RADIUS = 70f
    private val lanes = listOf(250f, 330f, 410f, 490f)
    private const val TRAVEL_SHARE = 0.45f
    private const val LAST_SPAWN_SHARE = 0.4f

    override val id = MicrogameId.Firewall
    override val district = District.NetworkDocks

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): FirewallRound {
        val random = Random(seed)
        val (count, spiky) =
            when (level) {
                Level.One -> 5 to 2
                Level.Two -> 6 to 2
                Level.Three -> 7 to 3
            }
        val disguise =
            when (level) {
                Level.One -> Disguise.None
                Level.Two, Level.Three -> Disguise.Envelope
            }
        val visitors =
            (
                List(spiky) { Visitor.Spiky(if (it == 0) Disguise.None else disguise) } +
                    List(count - spiky) { Visitor.Friend(Mark.entries.random(random)) }
            ).shuffled(random)
        val duration = tempo.microgameMillis
        val spawnStep = duration * LAST_SPAWN_SHARE / (count - 1)
        val shuffledLanes = List(count) { lanes[(it + random.nextInt(lanes.size)) % lanes.size] }
        return FirewallRound(
            incoming =
                visitors.mapIndexed { index, visitor ->
                    Incoming(visitor, shuffledLanes[index], (index * spawnStep).toLong(), Flight.Waiting)
                },
            speed = (WALL_X - SPAWN_X) / (duration * TRAVEL_SHARE),
            durationMillis = duration,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: FirewallRound,
        elapsedMillis: Long,
    ): FirewallRound {
        val moved = round.copy(elapsedMillis = elapsedMillis)
        return moved.copy(
            incoming =
                moved.incoming.map { packet ->
                    when (packet.flight) {
                        Flight.Waiting -> {
                            if (elapsedMillis >= packet.spawnAtMillis) packet.copy(flight = Flight.Flying) else packet
                        }

                        Flight.Flying -> {
                            val arrivedAt = packet.spawnAtMillis + ((WALL_X - SPAWN_X) / round.speed).toLong()
                            if (elapsedMillis >= arrivedAt) packet.copy(flight = Flight.Arrived(arrivedAt)) else packet
                        }

                        is Flight.Blocked, is Flight.Arrived -> {
                            packet
                        }
                    }
                },
        )
    }

    override fun handle(
        round: FirewallRound,
        gesture: Gesture,
    ): FirewallRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val target =
            round.incoming
                .filter { it.flight == Flight.Flying && near(round, it, gesture.at) }
                .minByOrNull { abs(round.xOf(it) - gesture.at.x) } ?: return round
        val blocked = target.copy(flight = Flight.Blocked(round.elapsedMillis, round.xOf(target)))
        return round.copy(incoming = round.incoming.map { if (it === target) blocked else it })
    }

    override fun outcome(round: FirewallRound): Outcome? {
        val goodBlocked = round.incoming.any { it.visitor is Visitor.Friend && it.flight is Flight.Blocked }
        val badArrived = round.incoming.any { it.visitor is Visitor.Spiky && it.flight is Flight.Arrived }
        val settled = round.incoming.all { it.flight is Flight.Blocked || it.flight is Flight.Arrived }
        return when {
            goodBlocked || badArrived -> Outcome.Lost
            settled -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
    }

    private fun near(
        round: FirewallRound,
        packet: Incoming,
        at: ScenePoint,
    ): Boolean = abs(round.xOf(packet) - at.x) < TAP_RADIUS && abs(packet.laneY - at.y) < TAP_RADIUS
}
