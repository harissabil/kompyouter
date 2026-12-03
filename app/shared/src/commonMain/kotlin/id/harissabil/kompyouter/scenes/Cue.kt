package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Announcement
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.microgames.tally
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
    val playing = (old as? Beat.Play)?.play
    val now =
        when (new) {
            is Beat.Play -> new.play
            is Beat.Result -> new.play
            is Beat.Between, is Beat.Gamble, is Beat.BossIntro, is Beat.StageClear, is Beat.GameOver -> null
        }
    if (playing != null && now != null) {
        val earlier = playing.tally()
        val later = now.tally()
        repeat(later.good - earlier.good) { cues += Cue.Effect(SoundId.GameTick) }
        repeat(later.bad - earlier.bad) { cues += Cue.Effect(SoundId.GameWrong) }
        if (new is Beat.Play) fuseTick(playing, new.play)?.let { cues += it }
    }
    if (before.run.comboMultiplier > 1 && after.run.combo == 0) {
        cues += Cue.Effect(SoundId.ComboBroken)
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
                    new.announcement == Announcement.Boss -> cues += Cue.Effect(SoundId.BeatBoss)
                    new.announcement == Announcement.SpeedUp -> cues += Cue.Effect(SoundId.BeatSpeedUp)
                    new.reaction == Reaction.Happy -> cues += Cue.Effect(SoundId.BeatCount)
                    new.reaction == Reaction.Panicked -> cues += Cue.Effect(SoundId.BeatLifeLost)
                    else -> Unit
                }
            }

            is Beat.Gamble, is Beat.BossIntro -> {
                cues += Cue.Effect(SoundId.GlitchLaugh)
            }

            is Beat.StageClear -> {
                cues += Cue.Effect(SoundId.GameWin)
            }

            is Beat.GameOver -> {
                cues += Cue.Effect(SoundId.GlitchLaugh)
            }
        }
    }
    return cues
}

private fun fuseTick(
    before: MicrogamePlay<*>,
    after: MicrogamePlay<*>,
): Cue? {
    val leftBefore = before.durationMillis - before.elapsedMillis
    val leftAfter = after.durationMillis - after.elapsedMillis
    val crossed = leftBefore / FUSE_TICK_MILLIS != leftAfter / FUSE_TICK_MILLIS
    return if (leftAfter in 1 until Motion.FUSE_WARNING_MILLIS && crossed) Cue.Effect(SoundId.GameFuse) else null
}
