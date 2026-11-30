package id.harissabil.kompyouter.theme

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import id.harissabil.kompyouter.art.YOU_CURSOR_HEIGHT
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.art.drawYouCursor

private const val MIN_HIT = 64f
private const val FOCUS_GAP = 6f
private const val POINT_RIGHT_DEGREES = 125f
private const val CURSOR_INSET = 46f

enum class FocusPointer { FromLeft, OnTile }

@Composable
fun StickerTile(
    bounds: Rect,
    radius: Float,
    viewport: Viewport,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
    tiltDegrees: Float = 0f,
    primary: Boolean = false,
    shadowShift: Float = 0f,
    pointer: FocusPointer = FocusPointer.FromLeft,
    focusRequester: FocusRequester = remember { FocusRequester() },
    content: DrawScope.() -> Unit,
) {
    val feedback = rememberPressFeedback()
    val reduceMotion = rememberReduceMotion()
    val keyboard = LocalInputMode.current.keyboard
    val loops = rememberInfiniteTransition()
    val pulse by loops.animateFloat(
        initialValue = 1f,
        targetValue = if (primary && !reduceMotion) 1.04f else 1f,
        animationSpec =
            infiniteRepeatable(
                tween(Motion.PULSE_MILLIS / 2, easing = FastOutSlowInEasing),
                RepeatMode.Reverse,
            ),
    )
    val focusBob by loops.animateFloat(
        initialValue = -4f,
        targetValue = if (reduceMotion) -4f else 4f,
        animationSpec =
            infiniteRepeatable(
                tween(Motion.FOCUS_BOB_MILLIS / 2, easing = FastOutSlowInEasing),
                RepeatMode.Reverse,
            ),
    )
    val hit = bounds.inflate(((MIN_HIT - minOf(bounds.width, bounds.height)) / 2).coerceAtLeast(0f))
    Canvas(
        modifier
            .stageBounds(viewport, hit)
            .focusRequester(focusRequester)
            .pressable(feedback, onClick, locked),
    ) {
        scale(viewport.scale, Offset.Zero) {
            translate(-hit.left, -hit.top) {
                val center = bounds.center
                withTransform({
                    translate(feedback.nudge, 0f)
                    rotate(tiltDegrees, center)
                }) {
                    drawRoundRect(
                        Palette.Ink,
                        Offset(bounds.left + shadowShift, bounds.top + feedback.shadow),
                        bounds.size,
                        CornerRadius(radius),
                    )
                    withTransform({
                        translate(0f, feedback.lift)
                        rotate(if (reduceMotion) 0f else feedback.tilt, center)
                        scale(feedback.scaleX * pulse, feedback.scaleY * pulse, center)
                    }) {
                        content()
                    }
                    if (feedback.focused && keyboard) {
                        val ring = bounds.inflate(FOCUS_GAP + Ink.BOLD / 2)
                        drawRoundRect(
                            Palette.Ink,
                            ring.topLeft,
                            ring.size,
                            CornerRadius(radius + FOCUS_GAP + Ink.BOLD / 2),
                            style = inkStroke(Ink.BOLD),
                        )
                        when (pointer) {
                            FocusPointer.FromLeft -> {
                                drawYouArrow(
                                    Offset(
                                        ring.left - YOU_CURSOR_HEIGHT * 1.05f + focusBob,
                                        center.y - YOU_CURSOR_HEIGHT / 2,
                                    ),
                                    YOU_CURSOR_HEIGHT,
                                    tiltDegrees = POINT_RIGHT_DEGREES,
                                )
                            }

                            FocusPointer.OnTile -> {
                                drawYouCursor(
                                    Offset(
                                        bounds.right - CURSOR_INSET * 2,
                                        bounds.bottom - CURSOR_INSET + focusBob,
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
