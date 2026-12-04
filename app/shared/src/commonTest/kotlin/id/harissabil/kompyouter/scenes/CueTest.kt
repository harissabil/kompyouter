package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Announcement
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.game.Reaction
import id.harissabil.kompyouter.core.game.Run
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.microgames.LostPacketPlay
import id.harissabil.kompyouter.core.microgames.MicrogamePlay
import id.harissabil.kompyouter.core.microgames.Microgames
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CueTest {
    private val tempo = Tempo.forCleared(0)

    private fun state(beat: Beat<MicrogamePlay<*>>) =
        StageState(Run(1, RunMode.Story, 4, 0, emptyList(), emptyList(), beat), 0, Overlay.None, previousBeat = null)

    private fun playing(play: MicrogamePlay<*>) = state(Beat.Play(10, play.microgame.id, play, boss = false))

    @Test
    fun theCommandSoundsWhenAMicrogameStarts() {
        val play = Microgames.start(MicrogameId.LostPacket, 3, tempo, Level.One)
        val before = state(Beat.Between(0, Reaction.Ready, Announcement.None))
        assertEquals(listOf<Cue>(Cue.Effect(SoundId.GameCommand)), stageCues(before, playing(play)))
    }

    @Test
    fun aRightAnswerTicksAndAWrongOneBuzzes() {
        val play = Microgames.start(MicrogameId.LostPacket, 3, tempo, Level.Three)
        val round = (play as LostPacketPlay).round
        val right = play.handle(Gesture.Tap(round.buttons.first { it.number in round.missing }.center))
        assertEquals(listOf<Cue>(Cue.Effect(SoundId.GameTick)), stageCues(playing(play), playing(right)))
        val wrong = right.handle(Gesture.Tap(round.buttons.first { it.number !in round.missing }.center))
        assertEquals(listOf<Cue>(Cue.Effect(SoundId.GameWrong)), stageCues(playing(right), playing(wrong)))
    }

    @Test
    fun theBossAndALostLifeHaveTheirOwnSounds() {
        val result =
            state(
                Beat.Result(
                    20,
                    MicrogameId.Firewall,
                    Microgames.start(MicrogameId.Firewall, 1, tempo, Level.One),
                    Outcome.Lost,
                    boss = false,
                ),
            )
        val boss = stageCues(result, state(Beat.Between(40, Reaction.Happy, Announcement.Boss)))
        assertTrue(Cue.Effect(SoundId.BeatBoss) in boss)
        val lost = stageCues(result, state(Beat.Between(40, Reaction.Panicked, Announcement.None)))
        assertTrue(Cue.Effect(SoundId.BeatLifeLost) in lost)
        assertTrue(lost.any { it is Cue.Jingle })
    }

    @Test
    fun theFuseTicksOnlyInTheLastSecond() {
        val play = Microgames.start(MicrogameId.NameLookup, 3, tempo, Level.One)
        val duration = play.durationMillis
        val early = play.tick(duration - 1600)
        assertTrue(Cue.Effect(SoundId.GameFuse) !in stageCues(playing(early), playing(early.tick(duration - 1490))))
        val late = play.tick(duration - 760)
        assertTrue(Cue.Effect(SoundId.GameFuse) in stageCues(playing(late), playing(late.tick(duration - 740))))
    }
}
