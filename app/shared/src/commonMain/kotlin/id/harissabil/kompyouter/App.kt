package id.harissabil.kompyouter

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.harissabil.kompyouter.scenes.RotateDeviceScene
import id.harissabil.kompyouter.scenes.StageScene
import id.harissabil.kompyouter.theme.KompyouterTheme

@Composable
fun App(
    rotateInPortrait: Boolean,
    onQuit: (() -> Unit)?,
) {
    KompyouterTheme {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            if (rotateInPortrait && maxHeight > maxWidth) RotateDeviceScene() else StageScene(onQuit)
        }
    }
}
