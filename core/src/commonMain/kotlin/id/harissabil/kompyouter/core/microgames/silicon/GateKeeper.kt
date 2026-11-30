package id.harissabil.kompyouter.core.microgames.silicon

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
import kotlin.random.Random

enum class Logic { And, Or }

sealed interface Circuit {
    data class Input(
        val index: Int,
    ) : Circuit

    data class Gate(
        val logic: Logic,
        val left: Circuit,
        val right: Circuit,
    ) : Circuit

    data class Not(
        val input: Circuit,
    ) : Circuit
}

fun Circuit.value(inputs: List<Boolean>): Boolean =
    when (this) {
        is Circuit.Input -> {
            inputs[index]
        }

        is Circuit.Not -> {
            !input.value(inputs)
        }

        is Circuit.Gate -> {
            when (logic) {
                Logic.And -> left.value(inputs) && right.value(inputs)
                Logic.Or -> left.value(inputs) || right.value(inputs)
            }
        }
    }

data class GateKeeperRound(
    val circuit: Circuit,
    val inputs: List<Boolean>,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed {
    val lit: Boolean
        get() = circuit.value(inputs)

    fun inputCenter(index: Int): ScenePoint =
        ScenePoint(
            GateKeeper.SWITCH_X,
            if (inputs.size == 2) GateKeeper.TWO_INPUT_Y[index] else GateKeeper.THREE_INPUT_Y[index],
        )
}

object GateKeeper : Microgame<GateKeeperRound> {
    const val SWITCH_X = 258f
    const val SWITCH_HALF = 56f
    val TWO_INPUT_Y = listOf(300f, 540f)
    val THREE_INPUT_Y = listOf(280f, 420f, 560f)

    override val id = MicrogameId.GateKeeper
    override val district = District.SiliconStreet

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): GateKeeperRound {
        val random = Random(seed)
        val a = Circuit.Input(0)
        val b = Circuit.Input(1)
        val c = Circuit.Input(2)

        fun logic() = Logic.entries.random(random)
        val circuit =
            when (level) {
                Level.One -> Circuit.Gate(logic(), a, b)
                Level.Two -> Circuit.Gate(logic(), Circuit.Gate(logic(), a, b), c)
                Level.Three -> Circuit.Gate(logic(), Circuit.Gate(logic(), a, b), Circuit.Not(c))
            }
        val inputCount = if (level == Level.One) 2 else 3
        val dark =
            allInputs(inputCount)
                .filterNot { circuit.value(it) }
                .random(random)
        return GateKeeperRound(circuit, dark, durationMillis = tempo.microgameMillis, elapsedMillis = 0)
    }

    private fun allInputs(count: Int): List<List<Boolean>> =
        (0 until (1 shl count)).map { bits -> List(count) { bits and (1 shl it) != 0 } }

    override fun tick(
        round: GateKeeperRound,
        elapsedMillis: Long,
    ): GateKeeperRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: GateKeeperRound,
        gesture: Gesture,
    ): GateKeeperRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val index =
            round.inputs.indices.firstOrNull {
                val center = round.inputCenter(it)
                abs(center.x - gesture.at.x) < SWITCH_HALF && abs(center.y - gesture.at.y) < SWITCH_HALF
            } ?: return round
        return round.copy(inputs = round.inputs.mapIndexed { at, on -> if (at == index) !on else on })
    }

    override fun outcome(round: GateKeeperRound): Outcome? =
        when {
            round.lit -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
