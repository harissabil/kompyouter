package id.harissabil.kompyouter.core.microgames.library

import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Microgame
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.game.Timed
import id.harissabil.kompyouter.core.lang.Bug
import id.harissabil.kompyouter.core.lang.CodeCard
import id.harissabil.kompyouter.core.lang.CodeLine
import id.harissabil.kompyouter.core.lang.Compare
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Item
import id.harissabil.kompyouter.core.lang.Layout
import id.harissabil.kompyouter.core.lang.Piece
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.RangeKind
import id.harissabil.kompyouter.core.lang.Slot
import id.harissabil.kompyouter.core.lang.Stmt
import id.harissabil.kompyouter.core.lang.compared
import id.harissabil.kompyouter.core.lang.name
import id.harissabil.kompyouter.core.lang.num
import id.harissabil.kompyouter.core.lang.pic
import id.harissabil.kompyouter.core.lang.planBug
import id.harissabil.kompyouter.core.lang.print
import kotlin.random.Random

data class FindTheBugRound(
    val program: Program,
    val lines: List<CodeLine>,
    val want: List<Item>,
    val got: List<Item>,
    val bug: Int,
    val tapped: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object FindTheBug : Microgame<FindTheBugRound> {
    val card = CodeCard(textLeft = 222f, firstLineY = 295f)

    override val id = MicrogameId.FindTheBug
    override val district = District.CodeLibrary

    internal fun correct(
        random: Random,
        level: Level,
    ): Program =
        when (level) {
            Level.One -> {
                Program(
                    listOf(
                        Stmt.Repeat(
                            num(random.nextInt(2, 5), chip = true),
                            listOf(Stmt.Print(pic(Icon.Star, chip = true))),
                            Layout.Inline,
                        ),
                    ),
                )
            }

            Level.Two -> {
                val rangeChip = random.nextBoolean()
                Program(
                    listOf(
                        Stmt.For(
                            "i",
                            num(random.nextInt(0, 2), chip = true),
                            Slot(Piece.Range(RangeKind.entries.random(random)), chip = rangeChip),
                            num(random.nextInt(3, 5), chip = !rangeChip),
                            null,
                            listOf(Stmt.Print(name("i", chip = true))),
                            Layout.Block,
                        ),
                    ),
                )
            }

            Level.Three -> {
                val opChip = random.nextBoolean()
                val printed = if (random.nextBoolean()) name("i", chip = true) else pic(Icon.Star, chip = true)
                Program(
                    listOf(
                        Stmt.For(
                            "i",
                            num(1),
                            Slot(Piece.Range(RangeKind.Through)),
                            num(random.nextInt(4, 6), chip = true),
                            null,
                            listOf(
                                Stmt.If(
                                    compared(
                                        name("i"),
                                        Compare.entries.random(random),
                                        num(random.nextInt(2, 4), chip = !opChip),
                                        chip = opChip,
                                    ),
                                    listOf(Stmt.Print(printed)),
                                    Layout.Inline,
                                ),
                            ),
                            Layout.Block,
                        ),
                    ),
                )
            }
        }

    private fun canBreak(level: Level): (Piece) -> Boolean =
        when (level) {
            Level.One -> { piece -> piece is Piece.Num }
            Level.Two -> { piece -> piece is Piece.Num || piece is Piece.Range }
            Level.Three -> { piece -> piece is Piece.Num || piece is Piece.Op }
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): FindTheBugRound {
        val random = Random(seed)
        val bug =
            generateSequence(0) {
                it + 1
            }.firstNotNullOf { planBug(random, correct(random, level), canBreak(level), endless = false) }
        return round(bug, tempo)
    }

    fun round(
        bug: Bug,
        tempo: Tempo,
    ): FindTheBugRound =
        FindTheBugRound(
            bug.shown,
            bug.shown.print(),
            bug.want,
            bug.got.output,
            bug.chip,
            null,
            tempo.microgameMillis,
            0,
        )

    override fun tick(
        round: FindTheBugRound,
        elapsedMillis: Long,
    ): FindTheBugRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: FindTheBugRound,
        gesture: Gesture,
    ): FindTheBugRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val chip = card.chipAt(round.lines, gesture.at) ?: return round
        return round.copy(tapped = chip)
    }

    override fun outcome(round: FindTheBugRound): Outcome? =
        when {
            round.tapped != null -> if (round.tapped == round.bug) Outcome.Won else Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
