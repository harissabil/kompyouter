package id.harissabil.kompyouter.core.microgames.os

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.hypot
import kotlin.math.roundToLong
import kotlin.random.Random

enum class Device { Phone, Keyboard, Mouse }

data class DeviceSpot(
    val device: Device,
    val center: ScenePoint,
)

data class Ring(
    val spot: Int,
    val startsAt: Long,
    val endsAt: Long,
    val answeredAt: Long?,
) {
    fun ringing(nowMillis: Long): Boolean = answeredAt == null && nowMillis in startsAt until endsAt

    fun missed(nowMillis: Long): Boolean = answeredAt == null && nowMillis >= endsAt

    fun left(nowMillis: Long): Float = ((endsAt - nowMillis).toFloat() / (endsAt - startsAt)).coerceIn(0f, 1f)
}

fun answer(
    rings: List<Ring>,
    spots: List<DeviceSpot>,
    at: ScenePoint,
    nowMillis: Long,
): List<Ring> {
    val spot =
        spots.indices.firstOrNull { hypot(spots[it].center.x - at.x, spots[it].center.y - at.y) < Interrupt.HIT_RADIUS }
            ?: return rings
    val ring = rings.firstOrNull { it.spot == spot && it.ringing(nowMillis) } ?: return rings
    return rings.map { if (it == ring) it.copy(answeredAt = nowMillis) else it }
}

data class InterruptRound(
    val spots: List<DeviceSpot>,
    val rings: List<Ring>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object Interrupt : Microgame<InterruptRound> {
    const val HIT_RADIUS = 90f
    private val allSpots =
        listOf(
            DeviceSpot(Device.Phone, ScenePoint(220f, 300f)),
            DeviceSpot(Device.Keyboard, ScenePoint(1040f, 280f)),
            DeviceSpot(Device.Mouse, ScenePoint(1060f, 470f)),
            DeviceSpot(Device.Keyboard, ScenePoint(220f, 480f)),
        )
    private const val FIRST_RING_MILLIS = 800f
    private const val BELL_MILLIS = 1_700f

    override val id = MicrogameId.Interrupt
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): InterruptRound {
        val random = Random(seed)
        val (spotCount, ringCount, spacing) =
            when (level) {
                Level.One -> Triple(3, 3, 1_500f)
                Level.Two -> Triple(4, 4, 1_000f)
                Level.Three -> Triple(4, 4, 650f)
            }
        val spots = allSpots.take(spotCount)
        val rings =
            (0 until ringCount).fold(emptyList<Ring>()) { made, index ->
                val startsAt = ((FIRST_RING_MILLIS + index * spacing) / tempo.speed).roundToLong()
                val busy = made.filter { it.endsAt > startsAt }.map { it.spot }.toSet()
                val spot = (spots.indices - busy).random(random)
                made + Ring(spot, startsAt, startsAt + (BELL_MILLIS / tempo.speed).roundToLong(), answeredAt = null)
            }
        return InterruptRound(spots, rings, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: InterruptRound,
        elapsedMillis: Long,
    ): InterruptRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: InterruptRound,
        gesture: Gesture,
    ): InterruptRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        return round.copy(rings = answer(round.rings, round.spots, gesture.at, round.elapsedMillis))
    }

    override fun outcome(round: InterruptRound): Outcome? =
        when {
            round.rings.any { it.missed(round.elapsedMillis) } -> Outcome.Lost
            round.rings.all { it.answeredAt != null } -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
