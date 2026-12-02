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
import kotlin.random.Random

data class SweepRound(
    val heap: Heap,
    val swept: Set<Int>,
    val crashed: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

private data class Sketch(
    val columns: List<Int>,
    val pointers: List<Pointer>,
) {
    fun plus(
        pieceColumns: List<Int>,
        piecePointers: List<Pair<Int, Int>>,
    ): Sketch {
        val first = columns.size + 1
        return Sketch(
            columns + pieceColumns,
            pointers + piecePointers.map { (from, to) -> Pointer(first + from, first + to) },
        )
    }
}

object Sweep : Microgame<SweepRound> {
    val root = ScenePoint(190f, 390f)
    private val columnX = listOf(480f, 770f, 1060f)
    private val rowY = listOf(250f, 390f, 530f)

    override val id = MicrogameId.Sweep
    override val district = District.MemoryLane

    private fun live(random: Random): Sketch =
        listOf(
            Sketch(listOf(0, 0, 1), listOf(Pointer(0, 1), Pointer(0, 2), Pointer(1, 3))),
            Sketch(listOf(0, 0, 1), listOf(Pointer(0, 1), Pointer(0, 2), Pointer(2, 3))),
            Sketch(listOf(0, 1, 2), listOf(Pointer(0, 1), Pointer(1, 2), Pointer(2, 3))),
        ).random(random)

    private fun Sketch.lone(random: Random) = plus(listOf(random.nextInt(columnX.size)), emptyList())

    private fun Sketch.pair(
        random: Random,
        cycle: Boolean,
    ): Sketch {
        val column = random.nextInt(columnX.size - 1)
        return plus(listOf(column, column + 1), if (cycle) listOf(0 to 1, 1 to 0) else listOf(0 to 1))
    }

    private fun sketch(
        random: Random,
        level: Level,
    ): Sketch {
        val live = live(random)
        return when (level) {
            Level.One -> (1..random.nextInt(1, 3)).fold(live) { sketch, _ -> sketch.lone(random) }
            Level.Two -> live.pair(random, cycle = false).let { if (random.nextBoolean()) it.lone(random) else it }
            Level.Three -> live.pair(random, cycle = true).lone(random)
        }
    }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): SweepRound {
        val random = Random(seed)
        val sketch =
            generateSequence { sketch(random, level) }
                .first { sketch ->
                    sketch.columns
                        .groupingBy { it }
                        .eachCount()
                        .values
                        .all { it <= rowY.size }
                }
        val seats = MutableList(sketch.columns.size) { root }
        columnX.indices.forEach { column ->
            val members = sketch.columns.indices.filter { sketch.columns[it] == column }
            rowY.shuffled(random).zip(members).forEach { (y, member) -> seats[member] = ScenePoint(columnX[column], y) }
        }
        val names = Heap.names.shuffled(random)
        val boxes =
            listOf(HeapBox(Heap.ROOT_NAME, root)) + seats.mapIndexed { index, seat -> HeapBox(names[index], seat) }
        return SweepRound(Heap(boxes, sketch.pointers), emptySet(), null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: SweepRound,
        elapsedMillis: Long,
    ): SweepRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: SweepRound,
        gesture: Gesture,
    ): SweepRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val box = round.heap.boxAt(gesture.at)?.takeIf { it !in round.swept } ?: return round
        return if (box in round.heap.garbage()) round.copy(swept = round.swept + box) else round.copy(crashed = box)
    }

    override fun outcome(round: SweepRound): Outcome? =
        when {
            round.crashed != null -> Outcome.Lost
            round.swept == round.heap.garbage() -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
