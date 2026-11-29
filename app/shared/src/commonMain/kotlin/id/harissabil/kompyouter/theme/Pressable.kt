package id.harissabil.kompyouter.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.toSize
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.progress.LocalGameSave
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Stable
class PressFeedback {
    internal val press = Animatable(0f)
    internal val pop = Animatable(1f)
    internal val hover = Animatable(0f)
    var focused by mutableStateOf(false)
        internal set

    val lift: Float
        get() = Motion.PRESS_SINK * press.value - Motion.HOVER_LIFT * hover.value

    val shadow: Float
        get() = Motion.PRESS_SHADOW - (Motion.PRESS_SHADOW - 2f) * press.value + Motion.HOVER_LIFT * hover.value

    val scaleX: Float
        get() = (1f + 0.04f * press.value) * pop.value

    val scaleY: Float
        get() = (1f - 0.06f * press.value) * pop.value

    val tilt: Float
        get() = hover.value
}

@Composable
fun rememberPressFeedback(): PressFeedback = remember { PressFeedback() }

@Composable
fun Modifier.pressable(
    feedback: PressFeedback,
    onClick: () -> Unit,
): Modifier {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val sounds = LocalSoundPlayer.current
    val save = LocalGameSave.current
    val reduceMotion = rememberReduceMotion()
    val latestOnClick by rememberUpdatedState(onClick)
    var keyHeld by remember { mutableStateOf(false) }
    val press = {
        sounds.playVaried(SoundId.UiDown)
        if (save.data.value.settings.vibration) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        scope.launch { feedback.press.animateTo(1f, tween(Motion.PRESS_MILLIS, easing = FastOutSlowInEasing)) }
        Unit
    }
    val release = { inside: Boolean ->
        if (inside) {
            sounds.playVaried(SoundId.UiUp)
            latestOnClick()
        }
        scope.settle(feedback, inside && !reduceMotion)
    }
    return onFocusChanged { feedback.focused = it.isFocused }
        .focusable()
        .onKeyEvent { event ->
            val activates = event.key == Key.Enter || event.key == Key.Spacebar || event.key == Key.NumPadEnter
            when {
                !activates -> {
                    false
                }

                event.type == KeyEventType.KeyDown && !keyHeld -> {
                    keyHeld = true
                    press()
                    true
                }

                event.type == KeyEventType.KeyUp && keyHeld -> {
                    keyHeld = false
                    release(true)
                    true
                }

                else -> {
                    true
                }
            }
        }.pointerInput(feedback) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    if (event.changes.firstOrNull()?.type != PointerType.Mouse) continue
                    val target =
                        when (event.type) {
                            PointerEventType.Enter -> 1f
                            PointerEventType.Exit -> 0f
                            else -> continue
                        }
                    scope.launch {
                        feedback.hover.animateTo(
                            target,
                            spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
                        )
                    }
                }
            }
        }.pointerInput(feedback) {
            awaitEachGesture {
                val down = awaitFirstDown()
                down.consume()
                press()
                var inside = true
                while (true) {
                    val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    inside =
                        change.position.let { Rect(0f, 0f, size.toSize().width, size.toSize().height).contains(it) }
                    change.consume()
                    if (!change.pressed) break
                }
                release(inside)
            }
        }
}

private fun CoroutineScope.settle(
    feedback: PressFeedback,
    popped: Boolean,
) {
    launch {
        feedback.press.animateTo(
            0f,
            spring(dampingRatio = if (popped) Motion.PRESS_DAMPING else 1f, stiffness = Motion.PRESS_STIFFNESS),
        )
    }
    if (popped) {
        launch {
            feedback.pop.animateTo(Motion.RELEASE_POP, tween(Motion.PRESS_MILLIS))
            feedback.pop.animateTo(1f, spring(dampingRatio = Motion.PRESS_DAMPING, stiffness = Motion.PRESS_STIFFNESS))
        }
    }
}
