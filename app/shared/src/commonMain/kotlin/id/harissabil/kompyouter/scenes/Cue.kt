package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import id.harissabil.kompyouter.theme.Motion

sealed interface Cue {
    data class Effect(
        val id: SoundId,
    ) : Cue

    data class Jingle(
        val tempoSpeed: Float,
    ) : Cue
}

private const val FUSE_TICK_MILLIS = 250L

fun stageCues(
    before: StageState,
    after: StageState,
): List<Cue> {
    val old = before.run.beat
    val new = after.run.beat
    val cues = mutableListOf<Cue>()
    val playing = (old as? Beat.Play)?.round
    val now =
        when (new) {
            is Beat.Play -> new.round
            is Beat.Result -> new.round
            is Beat.Between, is Beat.GameOver -> null
        }
    if (playing != null && now != null) {
        val earlier = playing.packets.count { it is Packet.Delivered }
        now.packets
            .filterIsInstance<Packet.Delivered>()
            .drop(earlier)
            .forEach { cues += Cue.Effect(if (it.house.mark == it.mark) SoundId.GameTick else SoundId.GameWrong) }
        if (new is Beat.Play) fuseTick(playing, new.round)?.let { cues += it }
    }
    if (new.startedAtMillis != old.startedAtMillis || new::class != old::class) {
        when (new) {
            is Beat.Play -> {
                cues += Cue.Effect(SoundId.GameCommand)
            }

            is Beat.Result -> {
                cues += Cue.Effect(if (new.outcome == Outcome.Won) SoundId.GameWin else SoundId.GameFail)
            }

            is Beat.Between -> {
                cues += Cue.Jingle(after.run.tempo.speed)
                when {
                    new.speedUp -> cues += Cue.Effect(SoundId.BeatSpeedUp)
                    new.reaction == Reaction.Happy -> cues += Cue.Effect(SoundId.BeatCount)
                    new.reaction == Reaction.Panicked -> cues += Cue.Effect(SoundId.BeatLifeLost)
                    else -> Unit
                }
            }

            is Beat.GameOver -> {
                cues += Cue.Effect(SoundId.GlitchLaugh)
            }
        }
    }
    return cues
}

private fun fuseTick(
    before: PacketRushRound,
    after: PacketRushRound,
): Cue? {
    val leftBefore = before.durationMillis - before.elapsedMillis
    val leftAfter = after.durationMillis - after.elapsedMillis
    val crossed = leftBefore / FUSE_TICK_MILLIS != leftAfter / FUSE_TICK_MILLIS
    return if (leftAfter in 1 until Motion.FUSE_WARNING_MILLIS && crossed) Cue.Effect(SoundId.GameFuse) else null
}
