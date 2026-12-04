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
import id.harissabil.kompyouter.core.lang.Expr
import id.harissabil.kompyouter.core.lang.Icon
import id.harissabil.kompyouter.core.lang.Keyword
import id.harissabil.kompyouter.core.lang.Program
import id.harissabil.kompyouter.core.lang.Stmt
import id.harissabil.kompyouter.core.lang.name
import id.harissabil.kompyouter.core.lang.print
import id.harissabil.kompyouter.core.lang.run
import kotlin.math.abs
import kotlin.random.Random

data class SameListRound(
    val program: Program,
    val lines: List<CodeLine>,
    val options: List<List<Icon>>,
    val answer: Int,
    val chosen: Int?,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    fun optionCenter(option: Int): ScenePoint =
        ScenePoint(
            SameList.OPTION_X,
            SameList.OPTION_MIDDLE_Y + (option - (options.size - 1) / 2f) * SameList.optionStep(options.size),
        )
}

object SameList : Microgame<SameListRound> {
    val card = CodeCard(textLeft = 232f, firstLineY = 285f)
    const val ASKED = "a"
    const val OPTION_X = 930f
    const val OPTION_MIDDLE_Y = 440f
    const val OPTION_HALF_WIDTH = 145f
    const val OPTION_HALF_HEIGHT = 48f
    private val fruit = listOf(Icon.Apple, Icon.Banana, Icon.Grapes)

    fun optionStep(count: Int): Float = if (count == 2) 150f else 120f

    override val id = MicrogameId.SameList
    override val district = District.CodeLibrary

    private fun declare(
        label: String,
        from: String,
        copy: Boolean,
    ): Stmt = Stmt.Declare(Keyword.Val, label, if (copy) Expr.CopyOf(from) else name(from))

    private fun program(
        first: Icon,
        copies: List<Boolean>,
        adds: List<Pair<String, Icon>>,
    ): Program {
        val names = listOf("b", "c").take(copies.size)
        val declares =
            names.mapIndexed { index, name ->
                declare(
                    name,
                    if (index ==
                        0
                    ) {
                        ASKED
                    } else {
                        names[index - 1]
                    },
                    copies[index],
                )
            }
        val addStatements = adds.map { (list, icon) -> Stmt.AddTo(list, icon) }
        val tail = if (addStatements.size == 1) addStatements else listOf(Stmt.Joined(addStatements))
        return Program(listOf(Stmt.Declare(Keyword.Val, ASKED, Expr.NewList(first))) + declares + tail)
    }

    private fun shape(
        random: Random,
        level: Level,
    ): Pair<List<Boolean>, List<String>> =
        when (level) {
            Level.One -> {
                listOf(false) to listOf("b")
            }

            Level.Two -> {
                listOf(random.nextBoolean()) to listOf("b")
            }

            Level.Three -> {
                (if (random.nextBoolean()) listOf(false, true) else listOf(true, false)) to
                    listOf("b", "c").shuffled(random)
            }
        }

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): SameListRound {
        val random = Random(seed)
        val (copies, adders) = shape(random, level)
        val icons = fruit.shuffled(random)
        val adds = adders.mapIndexed { index, list -> list to icons[index + 1] }
        val actual = program(icons[0], copies, adds)
        val answer = actual.run().lists.getValue(ASKED)
        val readings =
            copies.indices
                .fold(listOf(emptyList<Boolean>())) { partial, _ -> partial.flatMap { listOf(it + false, it + true) } }
                .map { program(icons[0], it, adds).run().lists.getValue(ASKED) }
                .distinct()
                .filter { it != answer }
        val wrong = readings.shuffled(random).take(if (level == Level.Three) 2 else 1)
        val options = (wrong + listOf(answer)).shuffled(random)
        return SameListRound(actual, actual.print(), options, options.indexOf(answer), null, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: SameListRound,
        elapsedMillis: Long,
    ): SameListRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: SameListRound,
        gesture: Gesture,
    ): SameListRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val option =
            round.options.indices.firstOrNull {
                val center = round.optionCenter(it)
                abs(center.x - gesture.at.x) < OPTION_HALF_WIDTH && abs(center.y - gesture.at.y) < OPTION_HALF_HEIGHT
            } ?: return round
        return round.copy(chosen = option)
    }

    override fun outcome(round: SameListRound): Outcome? =
        when {
            round.chosen != null -> if (round.chosen == round.answer) Outcome.Won else Outcome.Lost
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
