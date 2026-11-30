package id.harissabil.kompyouter.core.story

import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.ScenePoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GuidedBitFlipTest {
    private val lines = Script.guidedBitFlip

    private fun GuidedStep.Showing.flip(index: Int): GuidedStep =
        GuidedBitFlip.tap(this, Gesture.Tap(round.switchCenter(index)))

    private fun GuidedStep.showing() = this as GuidedStep.Showing

    @Test
    fun followingTheHandWinsThenTheAfterLinesPlay() {
        var step = GuidedBitFlip.start()
        assertEquals(lines.start, step.line)
        while (step.line != lines.correct) {
            step = step.flip(step.round.hint ?: error("no hint before the win")).showing()
        }
        val afterTap = Gesture.Tap(ScenePoint(10f, 10f))
        step = GuidedBitFlip.tap(step, afterTap).showing()
        assertEquals(lines.after[0], step.line)
        step = GuidedBitFlip.tap(step, afterTap).showing()
        assertEquals(lines.after[1], step.line)
        assertIs<GuidedStep.Done>(GuidedBitFlip.tap(step, afterTap))
    }

    @Test
    fun aWrongSwitchGetsTheTryAnotherLineAndTheHandPointsBackAtIt() {
        val start = GuidedBitFlip.start()
        val wrong =
            start.round.switches.indices.first {
                it != start.round.hint &&
                    start.round.target and start.round.weights[it] == 0
            }
        val step = start.flip(wrong).showing()
        assertEquals(lines.wrongTotal, step.line)
        assertEquals(wrong, step.round.hint)
    }

    @Test
    fun aRightSwitchThatIsNotTheLastPointsAtTheNextOne() {
        val start = GuidedBitFlip.start()
        val step = start.flip(start.round.hint ?: error("no hint")).showing()
        assertEquals(lines.pointAt, step.line)
    }

    @Test
    fun tapsAwayFromTheSwitchesChangeNothing() {
        val start = GuidedBitFlip.start()
        assertEquals(start, GuidedBitFlip.tap(start, Gesture.Tap(ScenePoint(10f, 10f))))
    }
}
