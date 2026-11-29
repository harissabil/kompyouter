package id.harissabil.kompyouter.scenes

import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.core.game.Beat
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.game.Swipe
import id.harissabil.kompyouter.core.microgames.network.Packet
import id.harissabil.kompyouter.core.microgames.network.PacketRush
import id.harissabil.kompyouter.core.microgames.network.PacketRushRound
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CueTest {
    private val stage = Stage(PacketRush)

    private fun state(run: id.harissabil.kompyouter.core.game.Run<PacketRushRound>) =
        StageState(run, 0, Overlay.None, previousBeat = null)

    @Test
    fun theCommandSoundsWhenAMicrogameStarts() {
        val start = stage.start(seed = 3, nowMillis = 0)
        val playing = stage.tick(start, Stage.BETWEEN_MILLIS)
        assertEquals(listOf<Cue>(Cue.Effect(SoundId.GameCommand)), stageCues(state(start), state(playing)))
    }

    @Test
    fun aCorrectDeliveryTicksAndTimingOutFailsThenTheLostLifeSounds() {
        val start = stage.start(seed = 3, nowMillis = 0)
        var run = stage.tick(start, Stage.BETWEEN_MILLIS)
        run = stage.tick(run, Stage.BETWEEN_MILLIS + 100)
        val round = (run.beat as Beat.Play).round
        val front = round.packets.first { it is Packet.Riding }
        val house = round.houses.first { it.mark == front.mark }
        val routed =
            stage.handle(
                run,
                Swipe(
                    house.center.x - PacketRush.JUNCTION.x,
                    house.center.y - PacketRush.JUNCTION.y,
                ),
            )
        val delivered = stage.tick(routed, Stage.BETWEEN_MILLIS + 100 + PacketRush.FLIGHT_MILLIS + 20)
        assertEquals(listOf<Cue>(Cue.Effect(SoundId.GameTick)), stageCues(state(routed), state(delivered)))

        val timedOut = stage.tick(delivered, Stage.BETWEEN_MILLIS + round.durationMillis)
        assertTrue(Cue.Effect(SoundId.GameFail) in stageCues(state(delivered), state(timedOut)))

        val between = stage.tick(timedOut, Stage.BETWEEN_MILLIS + round.durationMillis + Stage.RESULT_MILLIS)
        val cues = stageCues(state(timedOut), state(between))
        assertTrue(Cue.Effect(SoundId.BeatLifeLost) in cues)
        assertTrue(cues.any { it is Cue.Jingle })
    }

    @Test
    fun theFuseTicksOnlyInTheLastSecond() {
        val start = stage.start(seed = 3, nowMillis = 0)
        val playing = stage.tick(start, Stage.BETWEEN_MILLIS)
        val duration = (playing.beat as Beat.Play).round.durationMillis
        val early = stage.tick(playing, Stage.BETWEEN_MILLIS + duration - 1600)
        val earlyNext = stage.tick(early, Stage.BETWEEN_MILLIS + duration - 1490)
        assertTrue(Cue.Effect(SoundId.GameFuse) !in stageCues(state(early), state(earlyNext)))
        val late = stage.tick(earlyNext, Stage.BETWEEN_MILLIS + duration - 760)
        val lateNext = stage.tick(late, Stage.BETWEEN_MILLIS + duration - 740)
        assertTrue(Cue.Effect(SoundId.GameFuse) in stageCues(state(late), state(lateNext)))
    }
}
