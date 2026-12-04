package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.progress.SaveData
import id.harissabil.kompyouter.core.story.Labels
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RemixTest {
    private val flips = listOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown)

    @Test
    fun flipsNeverTouchCodeBinaryDigitsOrGamesReadInOrder() {
        val reads =
            Microgames.plans.getValue(District.CodeLibrary).games +
                listOf(MicrogameId.BitFlip, MicrogameId.FullAdder, MicrogameId.LostPacket, MicrogameId.CacheCatch)
        reads.forEach { game -> flips.forEach { assertTrue(!it.fairOn(game), "$it on $game") } }
        assertTrue(!GlitchEffect.Mirror.fairOn(MicrogameId.Defrag))
        assertTrue(GlitchEffect.UpsideDown.fairOn(MicrogameId.Defrag))
    }

    @Test
    fun blinkIsOnlyFairOnStaticTargetsAndNeverCodeLibraryOrBosses() {
        val codeGames = Microgames.plans.getValue(District.CodeLibrary).games
        val moving =
            listOf(
                MicrogameId.ClockTick,
                MicrogameId.CoreJuggle,
                MicrogameId.LockIt,
                MicrogameId.Interrupt,
                MicrogameId.PacketRush,
                MicrogameId.Firewall,
            )
        (codeGames + moving + Microgames.bosses).forEach { game ->
            assertFalse(GlitchEffect.Blink.fairOn(game), "Blink must not be fair on $game")
        }
        val staticTargets =
            listOf(
                MicrogameId.BitFlip,
                MicrogameId.GateKeeper,
                MicrogameId.PixelMix,
                MicrogameId.Untangle,
                MicrogameId.LostPacket,
                MicrogameId.NameLookup,
                MicrogameId.Sweep,
                MicrogameId.CacheCatch,
                MicrogameId.Defrag,
                MicrogameId.StackTower,
            )
        staticTargets.forEach { game ->
            assertTrue(GlitchEffect.Blink.fairOn(game), "Blink should be fair on $game")
        }
        assertEquals(2_560L, GlitchEffect.blinkShowMillis(6_400L))
        assertEquals(1_600L, GlitchEffect.blinkShowMillis(4_000L))
        assertEquals(GlitchEffect.BLINK_MIN_SHOW_MILLIS, GlitchEffect.blinkShowMillis(2_000L))
    }

    @Test
    fun junkIsOutOfRemixAndEveryRemixRuleFitsSomeGame() {
        assertTrue(MicrogameId.entries.all { GlitchEffect.Junk.fairOn(it) })
        assertFalse(GlitchEffect.Junk in Stage.REMIX_EFFECTS)
        assertEquals(
            setOf(GlitchEffect.Mirror, GlitchEffect.UpsideDown, GlitchEffect.Blink, GlitchEffect.DoubleTime),
            Stage.REMIX_EFFECTS.toSet(),
        )
        Stage.REMIX_EFFECTS.forEach { effect -> assertTrue(Lineup.Remix.pool.any { effect.fairOn(it) }, "$effect") }
    }

    @Test
    fun theBestRemixRunUnlocksCardsByWinsAndSavesBestScoreSeparately() {
        val runs = listOf(3 to 1_200, 4 to 900, 12 to 8_400, 9 to 12_500, 36 to 10_000)
        val saves =
            runs
                .runningFold(
                    SaveData(),
                ) { save, (cleared, score) ->
                    save.recordRunEnd(
                        District.SiliconStreet,
                        RunMode.Remix,
                        cleared,
                        emptyList(),
                        emptyList(),
                        false,
                        score = score,
                    )
                }.drop(1)
        assertEquals(listOf(3, 4, 12, 12, 36), saves.map { it.remixBest })
        assertEquals(listOf(1_200, 1_200, 8_400, 12_500, 12_500), saves.map { it.remixBestScore })
        assertEquals(
            listOf(emptyList(), listOf(55), (55..57).toList(), (55..57).toList(), (55..62).toList()),
            saves.map { save ->
                (55..62).filter { it in save.kompydex }
            },
        )
        assertEquals(listOf(4, 8, 16, 16, null), saves.map { Unlocks.nextRemixCard(it.remixBest) })
    }

    @Test
    fun scoreFormattingAddsCommasAtThousands() {
        assertEquals("0", Labels.Remix.formatScore(0))
        assertEquals("950", Labels.Remix.formatScore(950))
        assertEquals("1,200", Labels.Remix.formatScore(1_200))
        assertEquals("31,240", Labels.Remix.formatScore(31_240))
    }

    @Test
    fun quittingARemixRunGoesBackToRemix() {
        assertEquals(QuitTarget.Remix, RunMode.Remix.quitTarget)
    }
}
