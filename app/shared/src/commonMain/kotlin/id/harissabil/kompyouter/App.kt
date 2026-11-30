package id.harissabil.kompyouter

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.rememberSaveStore
import id.harissabil.kompyouter.scenes.MapScene
import id.harissabil.kompyouter.scenes.MenuScene
import id.harissabil.kompyouter.scenes.RotateDeviceScene
import id.harissabil.kompyouter.scenes.StageScene
import id.harissabil.kompyouter.scenes.TitleScene
import id.harissabil.kompyouter.theme.InputMode
import id.harissabil.kompyouter.theme.KompyouterTheme
import id.harissabil.kompyouter.theme.LocalInputMode
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.drawStripeWipe
import id.harissabil.kompyouter.theme.easeIn
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.stageScale
import id.harissabil.kompyouter.theme.tracksInputMode
import kotlinx.coroutines.launch

private enum class Scene { Title, Menu, Map, Stage }

private sealed interface Transition {
    val millis: Int

    data class Stripe(
        val color: Color,
        override val millis: Int = Motion.SCENE_WIPE_MILLIS,
    ) : Transition

    data class Iris(
        val center: Offset,
    ) : Transition {
        override val millis = Motion.IRIS_MILLIS
    }
}

@Composable
fun App(
    rotateInPortrait: Boolean,
    onStart: () -> Unit,
) {
    val inputMode = remember { InputMode() }
    val saveStore = rememberSaveStore()
    val save = remember(saveStore) { GameSave(saveStore) }
    val audioOut = rememberAudioOut()
    val player =
        remember(audioOut, save) {
            SoundPlayer(audioOut) {
                save.data.value.settings
                    .let { Volumes(effects = it.effectsVolume, music = it.musicVolume) }
            }
        }
    CompositionLocalProvider(
        LocalInputMode provides inputMode,
        LocalGameSave provides save,
        LocalSoundPlayer provides player,
    ) {
        KompyouterTheme {
            BoxWithConstraints(Modifier.fillMaxSize().tracksInputMode(inputMode)) {
                var scene by rememberSaveable { mutableStateOf(Scene.Title) }
                var transition by remember { mutableStateOf<Transition>(Transition.Stripe(Palette.KompyLime)) }
                val wipe = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()
                val go = { next: Scene, how: Transition ->
                    player.play(SoundId.UiWhoosh)
                    transition = how
                    scope.launch {
                        val half = tween<Float>(how.millis / 2, easing = LinearEasing)
                        wipe.snapTo(0f)
                        wipe.animateTo(1f, half)
                        scene = next
                        wipe.animateTo(2f, half)
                        wipe.snapTo(0f)
                    }
                    Unit
                }
                val back = Transition.Stripe(Palette.KompyLime)
                when {
                    rotateInPortrait && maxHeight > maxWidth -> {
                        RotateDeviceScene()
                    }

                    else -> {
                        when (scene) {
                            Scene.Title -> {
                                TitleScene(
                                    onStart = {
                                        onStart()
                                        go(Scene.Menu, Transition.Stripe(Palette.KompyLime))
                                    },
                                )
                            }

                            Scene.Menu -> {
                                MenuScene(
                                    onStory = { tileCenter -> go(Scene.Map, Transition.Iris(tileCenter)) },
                                    onBack = { go(Scene.Title, back) },
                                )
                            }

                            Scene.Map -> {
                                MapScene(
                                    onPlay = { hostColor ->
                                        go(Scene.Stage, Transition.Stripe(hostColor, Motion.DISTRICT_WIPE_MILLIS))
                                    },
                                    onBack = { go(Scene.Menu, back) },
                                )
                            }

                            Scene.Stage -> {
                                StageScene(onQuit = { go(Scene.Map, back) })
                            }
                        }
                    }
                }
                SceneWipe(wipe.value, transition)
            }
        }
    }
}

@Composable
private fun SceneWipe(
    progress: Float,
    transition: Transition,
) {
    if (progress <= 0f || progress >= 2f) return
    val reduceMotion = rememberReduceMotion()
    Canvas(Modifier.fillMaxSize()) {
        when (transition) {
            is Transition.Stripe -> {
                val unit = size.height / STAGE_HEIGHT
                scale(unit, Offset.Zero) {
                    drawStripeWipe(
                        Rect(0f, 0f, size.width / unit, STAGE_HEIGHT),
                        progress,
                        transition.color,
                        reduceMotion,
                    )
                }
            }

            is Transition.Iris -> {
                drawIris(transition.center, progress)
            }
        }
    }
}

private fun DrawScope.drawIris(
    stageCenter: Offset,
    progress: Float,
) {
    val scale = stageScale(size)
    val offset = Offset((size.width - STAGE_WIDTH * scale) / 2, (size.height - STAGE_HEIGHT * scale) / 2)
    val center = offset + stageCenter * scale
    val farthest =
        listOf(Offset.Zero, Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height))
            .maxOf { (it - center).getDistance() }
    val closed = if (progress < 1f) easeIn(progress) else easeOut(2f - progress)
    val hole =
        Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addOval(Rect(center, farthest * (1f - closed)))
        }
    drawPath(hole, Palette.Ink)
}
