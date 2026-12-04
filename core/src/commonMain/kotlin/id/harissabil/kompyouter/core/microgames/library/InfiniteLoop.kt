package id.harissabil.kompyouter.core.microgames.library

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import id.harissabil.kompyouter.core.lang.Compare
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Item
import id.harissabil.kompyouter.core.lang.Keyword
import id.harissabil.kompyouter.core.lang.Piece
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.Slot
import id.harissabil.kompyouter.core.lang.StepKind
import id.harissabil.kompyouter.core.lang.Stmt
import id.harissabil.kompyouter.core.lang.compared
import id.harissabil.kompyouter.core.lang.name
import id.harissabil.kompyouter.core.lang.num
import id.harissabil.kompyouter.core.lang.pic
import id.harissabil.kompyouter.core.lang.planBug
import id.harissabil.kompyouter.core.lang.print
import id.harissabil.kompyouter.core.lang.run
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

enum class Verdict { Done, Forever }

data class BossLoop(
    val program: Program,
    val lines: List<CodeLine>,
    val want: List<Item>,
    val bug: Int?,
) {
    val fine: Boolean
        get() = bug == null
}

data class InfiniteLoopRound(
    val loops: List<BossLoop>,
    val current: Int,
    val openedAt: Long,
    val fixedAt: Long?,
    val ranMillis: Long,
    val wrongs: Int,
    val itStopsShown: Boolean,
    val printMillis: Long,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val loop: BossLoop?
        get() = loops.getOrNull(current)

    private fun runningMillis(now: Long): Long = ranMillis + if (loop == null) 0 else (fixedAt ?: now) - openedAt

    fun meter(now: Long): Float =
        runningMillis(now) * InfiniteLoop.METER_PER_SECOND / 1_000f + wrongs * InfiniteLoop.WRONG_CHUNK

    fun printed(now: Long): Int {
        val shown = loop ?: return 0
        val limit = if (shown.fine) shown.want.size else shown.want.size + InfiniteLoop.EXTRA_STARS
        return ((now - openedAt) / printMillis).toInt().coerceIn(0, limit)
    }

    fun verdict(now: Long): Verdict? {
        val shown = loop ?: return null
        return when {
            shown.fine && printed(now) == shown.want.size -> Verdict.Done
            !shown.fine && printed(now) == shown.want.size + InfiniteLoop.EXTRA_STARS -> Verdict.Forever
            else -> null
        }
    }
}

object InfiniteLoop : Microgame<InfiniteLoopRound> {
    val card = CodeCard(textLeft = 250f, firstLineY = 260f)
    val itStops = ScenePoint(1005f, 450f)
    const val IT_STOPS_HALF_WIDTH = 120f
    const val IT_STOPS_HALF_HEIGHT = 34f
    const val METER_PER_SECOND = 0.05f
    const val WRONG_CHUNK = 0.3f
    const val EXTRA_STARS = 2
    const val SLAM_MILLIS = 600L
    private const val DURATION_MILLIS = 20_000L
    private const val PRINT_MILLIS = 300f
    private const val BASE_LOOPS = 4
    private const val EXTRA_LOOPS_PER_SPEED = 4f
    private const val FINE_FROM_SPEED = 1.5f
    private const val FINE_LOOPS = 2

    override val id = MicrogameId.InfiniteLoop
    override val district = District.CodeLibrary

    fun loopCount(speed: Float): Int = BASE_LOOPS + ((speed - 1f) * EXTRA_LOOPS_PER_SPEED).roundToInt()

    private fun countUp(
        count: Int,
        reset: Boolean,
    ): Program {
        val body =
            listOfNotNull(
                Stmt.Print(pic(Icon.Star)),
                Stmt.Bump("i", Slot(Piece.Step(StepKind.Up), chip = true)),
                if (reset) Stmt.ResetTo("i", 0, Slot(Piece.Reset(kept = false), chip = true)) else null,
            )
        return Program(
            listOf(
                Stmt.Declare(Keyword.Var, "i", num(0)),
                Stmt.While(compared(name("i"), Compare.Less, num(count), chip = true), listOf(Stmt.Joined(body))),
            ),
        )
    }

    private fun countDown(count: Int): Program =
        Program(
            listOf(
                Stmt.Declare(Keyword.Var, "i", num(count)),
                Stmt.While(
                    compared(name("i"), Compare.Greater, num(0), chip = true),
                    listOf(
                        Stmt.Joined(
                            listOf(
                                Stmt.Print(pic(Icon.Star)),
                                Stmt.Bump("i", Slot(Piece.Step(StepKind.Down), chip = true)),
                            ),
                        ),
                    ),
                ),
            ),
        )

    private fun fineLoop(random: Random): BossLoop {
        val count = random.nextInt(2, 6)
        val program = if (random.nextBoolean()) countUp(count, reset = false) else countDown(count)
        return BossLoop(program, program.print(), program.run().output, null)
    }

    private fun endlessLoop(random: Random): BossLoop =
        generateSequence(0) { it + 1 }.firstNotNullOf {
            val count = random.nextInt(2, 6)
            val correct =
                when (random.nextInt(3)) {
                    0 -> countUp(count, reset = false)
                    1 -> countDown(count)
                    else -> countUp(count, reset = true)
                }
            planBug(random, correct, { it is Piece.Step || it is Piece.Reset }, endless = true)?.let {
                BossLoop(it.shown, it.shown.print(), it.want, it.chip)
            }
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): InfiniteLoopRound {
        val random = Random(seed)
        val speed = tempo.speed
        val count = loopCount(speed)
        val itStopsShown = speed >= FINE_FROM_SPEED
        val fine = if (itStopsShown) (1 until count).shuffled(random).take(FINE_LOOPS).toSet() else emptySet()
        val loops = List(count) { if (it in fine) fineLoop(random) else endlessLoop(random) }
        return InfiniteLoopRound(
            loops = loops,
            current = 0,
            openedAt = 0,
            fixedAt = null,
            ranMillis = 0,
            wrongs = 0,
            itStopsShown = itStopsShown,
            printMillis = (PRINT_MILLIS / speed).roundToLong(),
            durationMillis = DURATION_MILLIS,
            elapsedMillis = 0,
        )
    }

    override fun tick(
        round: InfiniteLoopRound,
        elapsedMillis: Long,
    ): InfiniteLoopRound {
        val fixedAt = round.fixedAt
        val next =
            if (fixedAt != null && elapsedMillis >= fixedAt + SLAM_MILLIS) {
                round.copy(
                    current = round.current + 1,
                    openedAt = fixedAt + SLAM_MILLIS,
                    fixedAt = null,
                    ranMillis = round.ranMillis + fixedAt - round.openedAt,
                )
            } else {
                round
            }
        return next.copy(elapsedMillis = elapsedMillis)
    }

    private fun InfiniteLoopRound.tappedItStops(at: ScenePoint): Boolean =
        itStopsShown && abs(at.x - itStops.x) < IT_STOPS_HALF_WIDTH && abs(at.y - itStops.y) < IT_STOPS_HALF_HEIGHT

    override fun handle(
        round: InfiniteLoopRound,
        gesture: Gesture,
    ): InfiniteLoopRound {
        val loop = round.loop
        if (gesture !is Gesture.Tap || outcome(round) != null || round.fixedAt != null || loop == null) return round
        val right =
            when {
                round.tappedItStops(gesture.at) -> loop.fine
                else -> card.chipAt(loop.lines, gesture.at)?.let { it == loop.bug } ?: return round
            }
        return if (right) round.copy(fixedAt = round.elapsedMillis) else round.copy(wrongs = round.wrongs + 1)
    }

    override fun outcome(round: InfiniteLoopRound): Outcome? =
        when {
            round.meter(round.elapsedMillis) >= 1f -> Outcome.Lost
            round.fixedAt != null && round.current == round.loops.lastIndex -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
