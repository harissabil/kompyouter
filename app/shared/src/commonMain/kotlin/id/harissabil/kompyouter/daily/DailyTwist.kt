package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import id.harissabil.kompyouter.core.game.Gesture
import id.harissabil.kompyouter.core.game.GlitchEffect
import id.harissabil.kompyouter.core.game.ScenePoint
import id.harissabil.kompyouter.microgames.drawBlinkStatic

private val stageCenter = Offset(PortraitStage.width / 2f, PortraitStage.height / 2f)

fun DrawScope.drawTwisted(
    twist: GlitchEffect?,
    elapsedMillis: Long,
    durationMillis: Long,
    reduceMotion: Boolean,
    drawGame: DrawScope.() -> Unit,
) {
    when (twist) {
        GlitchEffect.Mirror -> {
            scale(-1f, 1f, stageCenter) { drawGame() }
        }

        GlitchEffect.UpsideDown -> {
            scale(1f, -1f, stageCenter) { drawGame() }
        }

        GlitchEffect.Blink -> {
            drawGame()
            if (elapsedMillis >= GlitchEffect.blinkShowMillis(durationMillis)) {
                drawBlinkStatic(if (reduceMotion) 0L else elapsedMillis, PortraitStage)
            }
        }

        null, GlitchEffect.DoubleTime, GlitchEffect.ColourSwap, GlitchEffect.FakeButtons, GlitchEffect.Junk -> {
            drawGame()
        }
    }
}

fun untwisted(
    twist: GlitchEffect?,
    at: Offset,
): Offset =
    when (twist) {
        GlitchEffect.Mirror -> Offset(PortraitStage.width - at.x, at.y)

        GlitchEffect.UpsideDown -> Offset(at.x, PortraitStage.height - at.y)

        null, GlitchEffect.Blink, GlitchEffect.DoubleTime, GlitchEffect.ColourSwap, GlitchEffect.FakeButtons,
        GlitchEffect.Junk,
        -> at
    }

fun untwisted(
    twist: GlitchEffect?,
    gesture: Gesture,
): Gesture =
    when (gesture) {
        is Gesture.Tap -> Gesture.Tap(untwisted(twist, gesture.at))
        is Gesture.Swipe -> Gesture.Swipe(untwisted(twist, gesture.from), untwisted(twist, gesture.to))
    }

private fun untwisted(
    twist: GlitchEffect?,
    point: ScenePoint,
): ScenePoint = untwisted(twist, Offset(point.x, point.y)).let { ScenePoint(it.x, it.y) }
