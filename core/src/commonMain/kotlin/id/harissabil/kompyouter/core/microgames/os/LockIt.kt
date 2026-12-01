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

enum class Side { Left, Right }

data class LockItRound(
    val firstSide: Side,
    val firstArrives: Long,
    val secondArrives: Long,
    val walkMillis: Long,
    val lockedAt: Long?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun arrives(side: Side): Long = if (side == firstSide) firstArrives else secondArrives

    fun threadX(side: Side): Float {
        val left = (arrives(side) - elapsedMillis).coerceAtLeast(0).toFloat() / walkMillis * LockIt.WALK_DISTANCE
        return when (side) {
            Side.Left -> LockIt.BOX_X - LockIt.STOP_OFFSET - left
            Side.Right -> LockIt.BOX_X + LockIt.STOP_OFFSET + left
        }
    }

    val inTime: Boolean
        get() = lockedAt != null && lockedAt >= firstArrives - LockIt.GRACE_MILLIS && lockedAt < secondArrives

    val windowOpen: Boolean
        get() = lockedAt == null && elapsedMillis >= firstArrives - LockIt.GRACE_MILLIS && elapsedMillis < secondArrives

    fun windowLeft(): Float =
        ((secondArrives - elapsedMillis).toFloat() / (secondArrives - firstArrives)).coerceIn(0f, 1f)
}

fun onLock(
    at: ScenePoint,
    lock: ScenePoint,
): Boolean =
    abs(at.x - lock.x) < LockIt.LOCK_HALF_WIDTH && at.y > lock.y - LockIt.LOCK_REACH_UP &&
        at.y < lock.y + LockIt.LOCK_REACH_DOWN

object LockIt : Microgame<LockItRound> {
    const val BOX_X = 640f
    const val STOP_OFFSET = 170f
    const val WALK_DISTANCE = 360f
    const val GRACE_MILLIS = 120L
    const val LOCK_HALF_WIDTH = 100f
    const val LOCK_REACH_UP = 90f
    const val LOCK_REACH_DOWN = 200f
    val padlock = ScenePoint(BOX_X, 256f)
    private const val WALK_MILLIS = 1_600f

    override val id = MicrogameId.LockIt
    override val district = District.OsDiner

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): LockItRound {
        val random = Random(seed)
        val (first, gap) =
            when (level) {
                Level.One -> 2_200f to 1_500f
                Level.Two -> 2_000f to 1_100f
                Level.Three -> 1_800f to 750f
            }
        val firstArrives = first + random.nextInt(0, 400)
        return LockItRound(
            firstSide = Side.entries.random(random),
            firstArrives = (firstArrives / tempo.speed).roundToLong(),
            secondArrives = ((firstArrives + gap) / tempo.speed).roundToLong(),
            walkMillis = (WALK_MILLIS / tempo.speed).roundToLong(),
            lockedAt = null,
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: LockItRound,
        elapsedMillis: Long,
    ): LockItRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: LockItRound,
        gesture: Gesture,
    ): LockItRound {
        if (gesture !is Gesture.Tap || outcome(round) != null || !onLock(gesture.at, padlock)) return round
        return round.copy(lockedAt = round.elapsedMillis)
    }

    override fun outcome(round: LockItRound): Outcome? =
        when {
            round.lockedAt != null -> if (round.inTime) Outcome.Won else Outcome.Lost
            round.elapsedMillis >= round.secondArrives -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
