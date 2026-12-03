package id.harissabil.kompyouter.core.game

import id.harissabil.kompyouter.core.kompydex.Unlocks
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.progress.SaveData
import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun junkIsFairEverywhereAndEveryRemixModifierFitsSomeGame() {
        assertTrue(MicrogameId.entries.all { GlitchEffect.Junk.fairOn(it) })
        Stage.REMIX_EFFECTS.forEach { effect -> assertTrue(Lineup.Remix.pool.any { effect.fairOn(it) }, "$effect") }
    }

    @Test
    fun theBestRemixRunUnlocksTheRemixCardsInOrder() {
        val runs = listOf(3, 4, 12, 9, 36)
        val saves =
            runs
                .runningFold(
                    SaveData(),
                ) { save, cleared ->
                    save.recordRunEnd(
                        District.SiliconStreet,
                        RunMode.Remix,
                        cleared,
                        emptyList(),
                        emptyList(),
                        false,
                    )
                }.drop(1)
        assertEquals(listOf(3, 4, 12, 12, 36), saves.map { it.remixBest })
        assertEquals(
            listOf(emptyList(), listOf(55), (55..57).toList(), (55..57).toList(), (55..62).toList()),
            saves.map { save ->
                (55..62).filter { it in save.kompydex }
            },
        )
        assertEquals(listOf(4, 8, 16, 16, null), saves.map { Unlocks.nextRemixCard(it.remixBest) })
    }

    @Test
    fun quittingARemixRunGoesBackToRemix() {
        assertEquals(QuitTarget.Remix, RunMode.Remix.quitTarget)
    }
}
