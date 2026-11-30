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

enum class Channel { Red, Green, Blue }

enum class Strength { Off, Half, Full }

data class Pixel(
    val red: Strength,
    val green: Strength,
    val blue: Strength,
) {
    operator fun get(channel: Channel): Strength =
        when (channel) {
            Channel.Red -> red
            Channel.Green -> green
            Channel.Blue -> blue
        }

    fun with(
        channel: Channel,
        strength: Strength,
    ): Pixel =
        when (channel) {
            Channel.Red -> copy(red = strength)
            Channel.Green -> copy(green = strength)
            Channel.Blue -> copy(blue = strength)
        }

    companion object {
        val Black = Pixel(Strength.Off, Strength.Off, Strength.Off)
    }
}

data class PixelMixRound(
    val target: Pixel,
    val pixel: Pixel,
    val halves: Boolean,
    override val durationMillis: Long,
    override val elapsedMillis: Long,
) : Timed

object PixelMix : Microgame<PixelMixRound> {
    const val BUTTON_Y = 415f
    const val BUTTON_HALF_WIDTH = 50f
    const val BUTTON_HALF_HEIGHT = 58f
    val buttonX = mapOf(Channel.Red to 920f, Channel.Green to 1030f, Channel.Blue to 1140f)

    override val id = MicrogameId.PixelMix
    override val district = District.SiliconStreet

    override fun start(
        seed: Long,
        tempo: Tempo,
        level: Level,
    ): PixelMixRound {
        val random = Random(seed)
        val strengths = if (level == Level.Three) Strength.entries else listOf(Strength.Off, Strength.Full)
        val pixels =
            strengths.flatMap { red ->
                strengths.flatMap { green -> strengths.map { blue -> Pixel(red, green, blue) } }
            }
        val start = if (level == Level.One) Pixel.Black else pixels.random(random)
        val candidates = pixels.filter { it != start && it != Pixel.Black }
        val target =
            if (level == Level.Three) {
                candidates.filter { pixel -> Channel.entries.any { pixel[it] == Strength.Half } }.random(random)
            } else {
                candidates.random(random)
            }
        return PixelMixRound(target, start, level == Level.Three, tempo.microgameMillis, 0)
    }

    override fun tick(
        round: PixelMixRound,
        elapsedMillis: Long,
    ): PixelMixRound = round.copy(elapsedMillis = elapsedMillis)

    override fun handle(
        round: PixelMixRound,
        gesture: Gesture,
    ): PixelMixRound {
        if (gesture !is Gesture.Tap || outcome(round) != null) return round
        val channel = Channel.entries.firstOrNull { hits(it, gesture.at) } ?: return round
        val next =
            when (round.pixel[channel]) {
                Strength.Off -> if (round.halves) Strength.Half else Strength.Full
                Strength.Half -> Strength.Full
                Strength.Full -> Strength.Off
            }
        return round.copy(pixel = round.pixel.with(channel, next))
    }

    private fun hits(
        channel: Channel,
        at: ScenePoint,
    ): Boolean = abs(buttonX.getValue(channel) - at.x) < BUTTON_HALF_WIDTH && abs(BUTTON_Y - at.y) < BUTTON_HALF_HEIGHT

    override fun outcome(round: PixelMixRound): Outcome? =
        when {
            round.pixel == round.target -> Outcome.Won
            round.elapsedMillis >= round.durationMillis -> Outcome.Lost
            else -> null
        }
}
