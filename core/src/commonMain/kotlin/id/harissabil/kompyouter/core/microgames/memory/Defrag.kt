package id.harissabil.kompyouter.core.microgames.memory

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import kotlin.math.abs
import kotlin.random.Random

data class MemoryFile(
    val label: String,
    val start: Int,
    val length: Int,
) {
    val end: Int
        get() = start + length
}

data class DefragRound(
    val files: List<MemoryFile>,
    val need: Int,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val freeAtEnd: Int
        get() = Defrag.SLOTS - files.maxOf { it.end }

    fun slideStart(file: MemoryFile): Int = files.map { it.end }.filter { it <= file.start }.maxOrNull() ?: 0
}

object Defrag : Microgame<DefragRound> {
    const val SLOTS = 8
    const val FIRST_SLOT_X = 215f
    const val SLOT_STEP = 121f
    const val ROW_Y = 460f
    const val SLOT_HALF = 55f
    private const val HIT_MARGIN = 6f
    private val labels = listOf("A", "B", "C", "D")

    override val id = MicrogameId.Defrag
    override val district = District.MemoryLane

    private fun layout(
        random: Random,
        level: Level,
    ): DefragRound? {
        val moving = level.ordinal + 1
        val gap = if (level == Level.Three) 1 else 2
        val head = if (level == Level.Three) 0 else random.nextInt(1, 3)
        val lengths = List(moving) { random.nextInt(1, 3) }
        val trailing = SLOTS - head - moving * gap - lengths.sum()
        if (trailing < 0) return null
        val slack = gap - 1
        val starts = lengths.runningFold(head + gap) { start, length -> start + length + gap }
        val headFile = listOfNotNull(MemoryFile(labels[0], 0, head).takeIf { head > 0 })
        val files =
            headFile +
                lengths.indices.map { MemoryFile(labels[headFile.size + it], starts[it], lengths[it]) }
        return DefragRound(files, need = moving * gap + trailing - slack, durationMillis = 0, elapsedMillis = 0)
    }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): DefragRound {
        val random = Random(seed)
        return generateSequence(0) { it + 1 }
            .firstNotNullOf { layout(random, level) }
            .copy(durationMillis = tempo.microgameMillis)
    }

    override fun tick(
        round: DefragRound,
        elapsedMillis: Long,
    ): DefragRound = round.copy(elapsedMillis = elapsedMillis)

    fun slotX(slot: Int): Float = FIRST_SLOT_X + slot * SLOT_STEP

    override fun handle(
        round: DefragRound,
        gesture: Gesture,
    ): DefragRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        if (abs(gesture.at.y - ROW_Y) > SLOT_HALF + HIT_MARGIN) return round
        val slot = (0 until SLOTS).firstOrNull { abs(gesture.at.x - slotX(it)) < SLOT_STEP / 2 } ?: return round
        val file = round.files.firstOrNull { slot in it.start until it.end } ?: return round
        val slid = file.copy(start = round.slideStart(file))
        return round.copy(files = round.files.map { if (it == file) slid else it })
    }

    override fun outcome(round: DefragRound): Outcome? =
        when {
            round.freeAtEnd >= round.need -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
