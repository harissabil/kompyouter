package id.harissabil.kompyouter.core.story

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class CutscenePlayerTest {
    private val panels = Script.networkDocks.intro

    private fun CutsceneStep.state() = (this as CutsceneStep.Showing).state

    @Test
    fun textTypesAtFortyCharactersASecond() {
        val state = CutscenePlayer.start(nowMillis = 0)
        assertEquals(0, CutscenePlayer.typed(panels, state, 0))
        assertEquals(20, CutscenePlayer.typed(panels, state, 500))
        assertEquals(panels[0].lines[0].text.length, CutscenePlayer.typed(panels, state, 60_000))
    }

    @Test
    fun aTapFinishesTheLineThenShowsTheNextBubbleThenTheNextPanel() {
        val last = panels.lastIndex
        var state = CutscenePlayer.start(0).copy(panel = last)
        state = CutscenePlayer.tap(panels, state, 100).state()
        assertEquals(panels[last].lines[0].text.length, CutscenePlayer.typed(panels, state, 100))
        state = CutscenePlayer.tap(panels, state, 200).state()
        assertEquals(1, state.line)
        assertEquals(0, CutscenePlayer.typed(panels, state, 200))
        state = CutscenePlayer.tap(panels, state, 300).state()
        assertIs<CutsceneStep.Done>(CutscenePlayer.tap(panels, state, 400))
    }

    @Test
    fun aFinishedSingleLinePanelMovesOnWithOneTap() {
        val state = CutscenePlayer.start(0)
        val next = CutscenePlayer.tap(panels, state, 10_000).state()
        assertEquals(1, next.panel)
        assertEquals(0, next.line)
        assertEquals(10_000, next.panelStartedAtMillis)
    }

    @Test
    fun everyPanelFollowsTheFormatRules() {
        (
            Script.prologue + Script.tutorialStart + Script.tutorialEnd +
                Script.districts.values.flatMap { it.intro + it.outro }
        ).forEach { panel ->
            assertEquals(true, panel.lines.size <= 2)
            panel.lines.forEach { assertEquals(true, it.text.length <= 60, it.text) }
        }
    }
}
