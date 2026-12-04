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
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Layout
import id.harissabil.kompyouter.core.lang.Piece
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.RangeKind
import id.harissabil.kompyouter.core.lang.Slot
import id.harissabil.kompyouter.core.lang.Stmt
import id.harissabil.kompyouter.core.lang.num
import id.harissabil.kompyouter.core.lang.pic
import id.harissabil.kompyouter.core.lang.print
import id.harissabil.kompyouter.core.lang.run
import kotlin.math.abs
import kotlin.random.Random

data class LoopCountRound(
    val program: Program,
    val lines: List<CodeLine>,
    val answer: Int,
    val options: List<Int>,
    val chosen: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun optionCenter(option: Int): ScenePoint =
        ScenePoint(LoopCount.FIRST_OPTION_X + option * LoopCount.OPTION_STEP, LoopCount.OPTION_Y)
}

object LoopCount : Microgame<LoopCountRound> {
    val card = CodeCard(textLeft = 222f, firstLineY = 285f)
    const val FIRST_OPTION_X = 880f
    const val OPTION_STEP = 150f
    const val OPTION_Y = 345f
    const val OPTION_HALF = 60f
    private val star = listOf(Stmt.Print(pic(Icon.Star)))

    override val id = MicrogameId.LoopCount
    override val district = District.CodeLibrary

    private fun loop(
        random: Random,
        level: Level,
    ): Program =
        when (level) {
            Level.One -> {
                Program(listOf(Stmt.Repeat(num(random.nextInt(2, 7)), star, Layout.Inline)))
            }

            Level.Two -> {
                val from = random.nextInt(0, 2)
                val kind = RangeKind.entries.random(random)
                val to = random.nextInt(3, 6)
                Program(listOf(Stmt.For("i", num(from), Slot(Piece.Range(kind)), num(to), null, star, Layout.Block)))
            }

            Level.Three -> {
                if (random.nextBoolean()) {
                    val step = random.nextInt(2, 4)
                    Program(
                        listOf(
                            Stmt.For(
                                "i",
                                num(random.nextInt(0, 2)),
                                Slot(Piece.Range(RangeKind.Through)),
                                num(random.nextInt(6, 10)),
                                step,
                                star,
                                Layout.Block,
                            ),
                        ),
                    )
                } else {
                    val outer = random.nextInt(2, 4)
                    val inner = random.nextInt(2, 10 / outer)
                    Program(
                        listOf(
                            Stmt.Repeat(num(outer), listOf(Stmt.Repeat(num(inner), star, Layout.Inline)), Layout.Block),
                        ),
                    )
                }
            }
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): LoopCountRound {
        val random = Random(seed)
        val program = loop(random, level)
        val answer = program.run().output.size
        val first = (answer - random.nextInt(0, 3)).coerceAtLeast(1)
        val options = (first until first + 3).toList()
        return LoopCountRound(program, program.print(), answer, options, null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: LoopCountRound,
        elapsedMillis: Long,
    ): LoopCountRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: LoopCountRound,
        gesture: Gesture,
    ): LoopCountRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val option =
            round.options.indices.firstOrNull {
                val center = round.optionCenter(it)
                abs(center.x - gesture.at.x) < OPTION_HALF && abs(center.y - gesture.at.y) < OPTION_HALF
            } ?: return round
        return round.copy(chosen = option)
    }

    override fun outcome(round: LoopCountRound): Outcome? =
        when {
            round.chosen != null -> if (round.options[round.chosen] == round.answer) Outcome.Won else Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
