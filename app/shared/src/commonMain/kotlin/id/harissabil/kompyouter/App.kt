package id.harissabil.kompyouter

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import id.harissabil.kompyouter.scenes.RotateDeviceScene
import id.harissabil.kompyouter.scenes.StageScene
import id.harissabil.kompyouter.scenes.TitleScene
import id.harissabil.kompyouter.theme.KompyouterTheme

private enum class Scene { Title, Stage }

@Composable
fun App(
    rotateInPortrait: Boolean,
    onStart: () -> Unit,
    onQuit: (() -> Unit)?,
) {
    KompyouterTheme {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            var scene by rememberSaveable { mutableStateOf(Scene.Title) }
            when {
                rotateInPortrait && maxHeight > maxWidth -> {
                    RotateDeviceScene()
                }

                scene == Scene.Title -> {
                    TitleScene(
                        onStart = {
                            onStart()
                            scene = Scene.Stage
                        },
                    )
                }

                else -> {
                    StageScene(onQuit)
                }
            }
        }
    }
}
