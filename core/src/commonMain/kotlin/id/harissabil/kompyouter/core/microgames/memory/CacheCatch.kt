package id.harissabil.kompyouter.core.microgames.memory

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

data class CacheCatchRound(
    val items: List<String>,
    val requests: List<Int>,
    val slots: Int,
    val cached: List<Int>,
    val target: Int,
    val playbackFrom: Long?,
    val requestMillis: Long,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val hits: Int
        get() = requests.count { it in cached }

    fun answered(nowMillis: Long): Int =
        playbackFrom?.let { ((nowMillis - it) / requestMillis).toInt().coerceIn(0, requests.size) } ?: 0

    val playedOut: Boolean
        get() = playbackFrom != null && answered(elapsedMillis) == requests.size

    val memoryWidth: Float
        get() = items.size * CacheCatch.ITEM_STEP + CacheCatch.MEMORY_PADDING

    val memoryCenterX: Float
        get() = CacheCatch.MEMORY_RIGHT - memoryWidth / 2f

    fun itemCenter(item: Int): ScenePoint =
        ScenePoint(memoryCenterX + (item - (items.size - 1) / 2f) * CacheCatch.ITEM_STEP, CacheCatch.ROW_Y)

    fun slotCenter(slot: Int): ScenePoint =
        ScenePoint(CacheCatch.FIRST_SLOT_X + slot * CacheCatch.SLOT_STEP, CacheCatch.ROW_Y)
}

object CacheCatch : Microgame<CacheCatchRound> {
    const val ROW_Y = 385f
    const val MEMORY_RIGHT = 1250f
    const val MEMORY_PADDING = 36f
    const val ITEM_STEP = 84f
    const val ITEM_HALF = 37f
    const val FIRST_SLOT_X = 410f
    const val SLOT_STEP = 110f
    const val SLOT_HALF = 52f
    private const val HIT_MARGIN = 8f
    private const val REQUEST_MILLIS = 300f
    private val letters = listOf("A", "B", "C", "D", "E", "F")

    override val id = MicrogameId.CacheCatch
    override val district = District.MemoryLane

    private data class Shape(
        val items: Int,
        val slots: Int,
        val counts: List<Int>,
        val decoy: Boolean,
    )

    private fun shape(level: Level): Shape =
        when (level) {
            Level.One -> Shape(items = 4, slots = 2, counts = listOf(3, 1, 1), decoy = false)
            Level.Two -> Shape(items = 5, slots = 3, counts = listOf(2, 2, 1, 1), decoy = false)
            Level.Three -> Shape(items = 6, slots = 3, counts = listOf(3, 2, 2), decoy = true)
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): CacheCatchRound {
        val random = Random(seed)
        val shape = shape(level)
        val asked = (0 until shape.items).shuffled(random)
        val repeats =
            shape.counts.indices
                .flatMap { index ->
                    List(shape.counts[index]) { asked[index] }
                }.shuffled(random)
        val requests = if (shape.decoy) listOf(asked[shape.counts.size]) + repeats else repeats
        val target =
            requests
                .groupingBy { it }
                .eachCount()
                .values
                .sortedDescending()
                .take(shape.slots)
                .sum()
        return CacheCatchRound(
            items = letters.take(shape.items),
            requests = requests,
            slots = shape.slots,
            cached = emptyList(),
            target = target,
            playbackFrom = null,
            requestMillis = (REQUEST_MILLIS / tempo.speed).roundToLong(),
            durationMillis = tempo.microgameMillis,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: CacheCatchRound,
        elapsedMillis: Long,
    ): CacheCatchRound = round.copy(elapsedMillis = elapsedMillis)

    private fun ScenePoint.near(
        center: ScenePoint,
        half: Float,
    ): Boolean = abs(x - center.x) < half + HIT_MARGIN && abs(y - center.y) < half + HIT_MARGIN

    override fun handle(
        round: CacheCatchRound,
        gesture: Gesture,
    ): CacheCatchRound {
        if (gesture !is Gesture.Tap || round.playbackFrom != null || outcome(round) != null) return round
        val slot = round.cached.indices.firstOrNull { gesture.at.near(round.slotCenter(it), SLOT_HALF) }
        if (slot != null) return round.copy(cached = round.cached - round.cached[slot])
        val item =
            round.items.indices.firstOrNull { it !in round.cached && gesture.at.near(round.itemCenter(it), ITEM_HALF) }
                ?: return round
        val cached = round.cached + item
        return round.copy(cached = cached, playbackFrom = round.elapsedMillis.takeIf { cached.size == round.slots })
    }

    override fun outcome(round: CacheCatchRound): Outcome? =
        when {
            round.playedOut -> if (round.hits >= round.target) Outcome.Won else Outcome.Lost
            round.playbackFrom == null && round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
