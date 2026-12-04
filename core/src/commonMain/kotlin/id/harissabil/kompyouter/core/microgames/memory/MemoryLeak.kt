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
import kotlin.math.roundToInt
import kotlin.random.Random

sealed interface LeakEvent {
    val at: Long

    data class Drip(
        override val at: Long,
        val sharesParent: Boolean,
    ) : LeakEvent

    data class Erase(
        override val at: Long,
        val sparesBox: Boolean,
    ) : LeakEvent
}

data class Drop(
    val center: ScenePoint,
    val at: Long,
)

data class Erasure(
    val from: ScenePoint,
    val to: ScenePoint,
    val at: Long,
)

data class MemoryLeakRound(
    val seed: Long,
    val heap: Heap,
    val pending: List<LeakEvent>,
    val fired: Int,
    val swept: Int,
    val lastDrop: Drop?,
    val lastErasure: Erasure?,
    val overflowed: Boolean,
    val crashed: ScenePoint?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val used: Int
        get() = heap.boxes.size - 1
}

object MemoryLeak : Microgame<MemoryLeakRound> {
    val root = ScenePoint(300f, 390f)
    val columnX = listOf(560f, 830f, 1080f)
    val rowY = listOf(250f, 390f, 530f)
    val capacity = columnX.size * rowY.size
    private const val DURATION_MILLIS = 20_000L
    private const val BASE_ERASES = 6
    private const val EXTRA_ERASES_PER_SPEED = 6f
    private const val EXTRA_DRIPS = 3
    private const val SPARING_EVERY = 3
    private const val STARTING_BOXES = 4
    private const val MOST_CUT = 2

    override val id = MicrogameId.MemoryLeak
    override val district = District.MemoryLane

    private val slots = columnX.indices.flatMap { column -> rowY.map { ScenePoint(columnX[column], it) } }

    private fun column(point: ScenePoint): Int = columnX.indexOf(point.x)

    fun erases(speed: Float): Int = BASE_ERASES + ((speed - 1f) * EXTRA_ERASES_PER_SPEED).roundToInt()

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): MemoryLeakRound {
        val speed = tempo.speed
        val eraseCount = erases(speed)
        val dripCount = BASE_ERASES + EXTRA_DRIPS
        val drips =
            List(dripCount) { index ->
                LeakEvent.Drip(DURATION_MILLIS * (2 * index + 1) / (2 * dripCount), sharesParent = speed > 1f)
            }
        val erases =
            List(eraseCount) { index ->
                LeakEvent.Erase(
                    DURATION_MILLIS * (index + 1) / (eraseCount + 1),
                    sparesBox = speed > 1f && index % SPARING_EVERY == SPARING_EVERY - 1,
                )
            }
        val empty =
            MemoryLeakRound(
                seed = seed,
                heap = Heap(listOf(HeapBox(Heap.ROOT_NAME, root)), emptyList()),
                pending = (drips + erases).sortedBy { it.at },
                fired = 0,
                swept = 0,
                lastDrop = null,
                lastErasure = null,
                overflowed = false,
                crashed = null,
                durationMillis = DURATION_MILLIS,
                elapsedMillis = 0,
            )
        val filled =
            (1..STARTING_BOXES).fold(
                empty,
            ) { round, index -> round.drip(Random(seed - index), sharesParent = false) }
        return filled.copy(lastDrop = null)
    }

    private fun MemoryLeakRound.drip(
        random: Random,
        sharesParent: Boolean,
    ): MemoryLeakRound {
        val live = heap.reachable()
        val taken = heap.boxes.map { it.center }.toSet()

        fun parents(slot: ScenePoint): List<Int> =
            if (column(slot) == 0) {
                listOf(Heap.ROOT)
            } else {
                live.filter { it != Heap.ROOT && column(heap.boxes[it].center) == column(slot) - 1 }
            }
        val slot =
            slots.filter { it !in taken && parents(it).isNotEmpty() }.randomOrNull(random)
                ?: return copy(overflowed = true)
        val parentChoices = parents(slot).shuffled(random)
        val names = Heap.names - heap.boxes.map { it.name }.toSet()
        val box = heap.boxes.size
        val pointers = parentChoices.take(if (sharesParent) 2 else 1).map { Pointer(it, box) }
        return copy(
            heap = Heap(heap.boxes + HeapBox(names.random(random), slot), heap.pointers + pointers),
            lastDrop = Drop(slot, elapsedMillis),
        )
    }

    private fun MemoryLeakRound.erase(
        random: Random,
        sparesBox: Boolean,
        at: Long,
    ): MemoryLeakRound {
        val live = heap.reachable()
        val cuts =
            heap.pointers
                .filter { it.from in live }
                .associateWith { live.size - Heap(heap.boxes, heap.pointers - it).reachable().size }
        val wanted = if (sparesBox) 0..0 else 1..MOST_CUT
        val pointer =
            cuts.filterValues { it in wanted }.keys.randomOrNull(random)
                ?: cuts
                    .filterValues { it > 0 }
                    .minByOrNull { it.value }
                    ?.key
                    ?.takeUnless { sparesBox }
                ?: return this
        return copy(
            heap = Heap(heap.boxes, heap.pointers - pointer),
            lastErasure = Erasure(heap.boxes[pointer.from].center, heap.boxes[pointer.to].center, at),
        )
    }

    override fun tick(
        round: MemoryLeakRound,
        elapsedMillis: Long,
    ): MemoryLeakRound {
        if (outcome(round) != null) return round
        val due = round.pending.takeWhile { it.at <= elapsedMillis }
        val fired =
            due.fold(round) { current, event ->
                val random = Random(current.seed * 31 + current.fired)
                val next =
                    when (event) {
                        is LeakEvent.Drip -> current.copy(elapsedMillis = event.at).drip(random, event.sharesParent)
                        is LeakEvent.Erase -> current.erase(random, event.sparesBox, event.at)
                    }
                next.copy(fired = current.fired + 1)
            }
        return fired.copy(pending = round.pending.drop(due.size), elapsedMillis = elapsedMillis)
    }

    override fun handle(
        round: MemoryLeakRound,
        gesture: Gesture,
    ): MemoryLeakRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val box = round.heap.boxAt(gesture.at) ?: return round
        return if (box in round.heap.garbage()) {
            round.copy(heap = round.heap.without(box), swept = round.swept + 1)
        } else {
            round.copy(crashed = round.heap.boxes[box].center)
        }
    }

    override fun outcome(round: MemoryLeakRound): Outcome? =
        when {
            round.crashed != null || round.overflowed -> Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Won
            else -> null
        }
}
