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
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.random.Random

data class LockWindow(
    val opensAt: Long,
    val closesAt: Long,
    val lockedAt: Long?,
) {
    fun open(nowMillis: Long): Boolean = lockedAt == null && nowMillis in opensAt until closesAt

    fun missed(nowMillis: Long): Boolean = lockedAt == null && nowMillis >= closesAt

    fun left(nowMillis: Long): Float = ((closesAt - nowMillis).toFloat() / (closesAt - opensAt)).coerceIn(0f, 1f)
}

data class DinnerRushRound(
    val kitchen: Kitchen,
    val phone: DeviceSpot,
    val rings: List<Ring>,
    val locks: List<LockWindow>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object DinnerRush : Microgame<DinnerRushRound> {
    val layout = KitchenLayout(listOf(210f, 510f, 810f), 430f, 120f, 110f, 305f)
    val phoneSpot = DeviceSpot(Device.Phone, ScenePoint(1110f, 290f))
    val lockPad = ScenePoint(1110f, 530f)
    const val LOCK_HALF = 64f
    const val LOCK_REACH_UP = 110f
    private const val BASE_DURATION_MILLIS = 24_000f
    private const val DURATION_DROP_PER_SPEED = 9_000f
    private const val STARVE_MILLIS = 3_800f
    private const val BELL_MILLIS = 2_000f
    private const val LOCK_OPEN_MILLIS = 1_800f
    private val ringTimes = listOf(4_000f, 11_000f, 17_000f)
    private val lockTimes = listOf(7_500f, 14_000f, 20_000f)

    override val id = MicrogameId.DinnerRush
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): DinnerRushRound {
        val random = Random(seed)
        val speed = tempo.speed
        val dots = if (level == Level.One) 2..2 else 1..3
        val plan = TicketPlan(2, 1_600f, BASE_DURATION_MILLIS - 2_000f, dots, 550f)

        fun scaled(millis: Float) = (millis / speed).roundToLong()
        return DinnerRushRound(
            kitchen = Kitchen(layout, scaled(STARVE_MILLIS), scheduleTickets(plan, random, speed)),
            phone = phoneSpot,
            rings = ringTimes.map { Ring(0, scaled(it), scaled(it + BELL_MILLIS), answeredAt = null) },
            locks = lockTimes.map { LockWindow(scaled(it), scaled(it + LOCK_OPEN_MILLIS), lockedAt = null) },
            durationMillis = (BASE_DURATION_MILLIS - (speed - 1f) * DURATION_DROP_PER_SPEED).roundToLong(),
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: DinnerRushRound,
        elapsedMillis: Long,
    ): DinnerRushRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: DinnerRushRound,
        gesture: Gesture,
    ): DinnerRushRound {
        if (outcome(round) != null) return round
        val now = round.elapsedMillis
        return when (gesture) {
            is Gesture.Swipe -> {
                round.copy(kitchen = round.kitchen.drop(gesture.from, gesture.to, now))
            }

            is Gesture.Tap -> {
                val onPad =
                    abs(gesture.at.x - lockPad.x) < LOCK_HALF && gesture.at.y > lockPad.y - LOCK_REACH_UP &&
                        gesture.at.y < lockPad.y + LOCK_HALF
                round.copy(
                    rings = answer(round.rings, listOf(round.phone), gesture.at, now),
                    locks = round.locks.map { if (onPad && it.open(now)) it.copy(lockedAt = now) else it },
                )
            }
        }
    }

    override fun outcome(round: DinnerRushRound): Outcome? {
        val now = round.elapsedMillis
        return when {
            round.kitchen.starved(now) -> Outcome.Lost
            round.rings.any { it.missed(now) } -> Outcome.Lost
            round.locks.any { it.missed(now) } -> Outcome.Lost
            now >= round.durationMillis -> Outcome.Won
            else -> null
        }
    }
}
