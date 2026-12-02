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
import id.harissabil.kompyouter.core.lang.Expr
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Keyword
import id.harissabil.kompyouter.core.lang.Layout
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.Stmt
import id.harissabil.kompyouter.core.lang.Token
import id.harissabil.kompyouter.core.lang.compared
import id.harissabil.kompyouter.core.lang.name
import id.harissabil.kompyouter.core.lang.num
import id.harissabil.kompyouter.core.lang.pic
import id.harissabil.kompyouter.core.lang.print
import kotlin.math.abs
import kotlin.random.Random

data class Gap(
    val line: Int,
    val token: Int,
    val piece: String,
)

data class MissingPieceRound(
    val program: Program,
    val lines: List<CodeLine>,
    val gaps: List<Gap>,
    val tray: List<String>,
    val used: List<Int>,
    val wrong: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val filled: Int
        get() = used.size

    val gapCells: Set<Pair<Int, Int>>
        get() = gaps.map { it.line to it.token }.toSet()

    fun trayCenter(slot: Int): ScenePoint =
        if (lines.size <= MissingPiece.ROW_TRAY_LINES) {
            ScenePoint(MissingPiece.FIRST_TRAY_X + slot * MissingPiece.TRAY_STEP, MissingPiece.TRAY_Y)
        } else {
            ScenePoint(MissingPiece.SIDE_TRAY_X, MissingPiece.FIRST_SIDE_TRAY_Y + slot * MissingPiece.SIDE_TRAY_STEP)
        }
}

object MissingPiece : Microgame<MissingPieceRound> {
    val card = CodeCard(textLeft = 272f, firstLineY = 285f)
    val pieces = listOf(")", "}", "\"", "=")
    const val FIRST_TRAY_X = 390f
    const val TRAY_STEP = 200f
    const val TRAY_Y = 465f
    const val TRAY_HALF = 55f
    const val ROW_TRAY_LINES = 2
    const val SIDE_TRAY_X = 1010f
    const val FIRST_SIDE_TRAY_Y = 290f
    const val SIDE_TRAY_STEP = 135f
    private val words = listOf("hi", "Kompy", "Inter")

    override val id = MicrogameId.MissingPiece
    override val district = District.CodeLibrary

    private fun program(
        random: Random,
        level: Level,
    ): Program {
        val word = Expr.Text(words.random(random))
        val count = random.nextInt(2, 5)
        val oneLiners =
            listOf(
                Program(listOf(Stmt.Repeat(num(count), listOf(Stmt.Print(pic(Icon.Star))), Layout.Inline))),
                Program(listOf(Stmt.Print(word, newLine = true))),
            )
        val twoLiners =
            listOf(
                Program(listOf(Stmt.Declare(Keyword.Val, "name", word), Stmt.Print(name("name"), newLine = true))),
                Program(
                    listOf(
                        Stmt.Declare(Keyword.Val, "n", num(count)),
                        Stmt.Repeat(name("n"), listOf(Stmt.Print(pic(Icon.Star))), Layout.Inline),
                    ),
                ),
                Program(
                    listOf(
                        Stmt.Declare(Keyword.Val, "n", num(count)),
                        Stmt.If(
                            compared(name("n"), Compare.Greater, num(1)),
                            listOf(Stmt.Print(word)),
                            Layout.Inline,
                        ),
                    ),
                ),
            )
        val blocks =
            listOf(
                Program(listOf(Stmt.Repeat(num(count), listOf(Stmt.Print(word, newLine = true)), Layout.Block))),
                Program(
                    listOf(
                        Stmt.Declare(Keyword.Val, "n", num(count)),
                        Stmt.If(compared(name("n"), Compare.Greater, num(1)), listOf(Stmt.Print(word)), Layout.Block),
                    ),
                ),
            )
        return when (level) {
            Level.One -> oneLiners.random(random)
            Level.Two -> twoLiners.random(random)
            Level.Three -> (twoLiners + blocks).random(random)
        }
    }

    private fun candidates(lines: List<CodeLine>): List<Gap> =
        lines.flatMapIndexed { lineIndex, line ->
            line.tokens.mapIndexedNotNull { tokenIndex, token ->
                (token as? Token.Text)?.takeIf { it.slot == null && it.text in pieces }?.let {
                    Gap(
                        lineIndex,
                        tokenIndex,
                        it.text,
                    )
                }
            }
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): MissingPieceRound {
        val random = Random(seed)
        val gapCount = if (level == Level.Three) 2 else 1
        val (program, gaps) =
            generateSequence(0) { it + 1 }.firstNotNullOf {
                val program = program(random, level)
                val chosen =
                    candidates(program.print())
                        .shuffled(random)
                        .distinctBy { it.piece }
                        .take(gapCount)
                        .sortedWith(compareBy({ it.line }, { it.token }))
                (program to chosen).takeIf { chosen.size == gapCount }
            }
        val needed = gaps.map { it.piece }
        val tray = (needed + (pieces - needed.toSet()).shuffled(random).take(3 - needed.size)).shuffled(random)
        return MissingPieceRound(program, program.print(), gaps, tray, emptyList(), null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: MissingPieceRound,
        elapsedMillis: Long,
    ): MissingPieceRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: MissingPieceRound,
        gesture: Gesture,
    ): MissingPieceRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val slot =
            round.tray.indices.firstOrNull {
                val center = round.trayCenter(it)
                it !in round.used && abs(center.x - gesture.at.x) < TRAY_HALF &&
                    abs(center.y - gesture.at.y) < TRAY_HALF
            } ?: return round
        return if (round.tray[slot] ==
            round.gaps[round.filled].piece
        ) {
            round.copy(used = round.used + slot)
        } else {
            round.copy(wrong = slot)
        }
    }

    override fun outcome(round: MissingPieceRound): Outcome? =
        when {
            round.wrong != null -> Outcome.Lost
            round.filled == round.gaps.size -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
