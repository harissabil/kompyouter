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
import androidx.compose.ui.graphics.drawscope.scale
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.rememberSaveStore
import id.harissabil.kompyouter.scenes.RotateDeviceScene
import id.harissabil.kompyouter.scenes.StageScene
import id.harissabil.kompyouter.scenes.TitleScene
import id.harissabil.kompyouter.theme.InputMode
import id.harissabil.kompyouter.theme.KompyouterTheme
import id.harissabil.kompyouter.theme.LocalInputMode
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.drawStripeWipe
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.tracksInputMode
import kotlinx.coroutines.launch

private enum class Scene { Title, Stage }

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
            SoundPlayer(
                audioOut,
            ) {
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
                val wipe = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()
                val go = { next: Scene ->
                    player.play(SoundId.UiWhoosh)
                    scope.launch {
                        val half = tween<Float>(Motion.SCENE_WIPE_MILLIS / 2, easing = LinearEasing)
                        wipe.snapTo(0f)
                        wipe.animateTo(1f, half)
                        scene = next
                        wipe.animateTo(2f, half)
                        wipe.snapTo(0f)
                    }
                    Unit
                }
                when {
                    rotateInPortrait && maxHeight > maxWidth -> {
                        RotateDeviceScene()
                    }

                    scene == Scene.Title -> {
                        TitleScene(
                            onStart = {
                                onStart()
                                go(Scene.Stage)
                            },
                        )
                    }

                    else -> {
                        StageScene(onQuit = { go(Scene.Title) })
                    }
                }
                SceneWipe(wipe.value)
            }
        }
    }
}

@Composable
private fun SceneWipe(progress: Float) {
    if (progress <= 0f || progress >= 2f) return
    val reduceMotion = rememberReduceMotion()
    Canvas(Modifier.fillMaxSize()) {
        val unit = size.height / STAGE_HEIGHT
        scale(unit, Offset.Zero) {
            drawStripeWipe(Rect(0f, 0f, size.width / unit, STAGE_HEIGHT), progress, Palette.KompyLime, reduceMotion)
        }
    }
}
