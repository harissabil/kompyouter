package id.harissabil.kompyouter.daily

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.MemorySaveStore
import id.harissabil.kompyouter.theme.KompyouterTheme

@Composable
fun DailyApp(day: Long) {
    val audioOut = rememberAudioOut()
    val player = remember(audioOut) { SoundPlayer(audioOut) { Volumes(effects = 1f, music = 0.8f) } }
    val save = remember { GameSave(MemorySaveStore()) }
    CompositionLocalProvider(LocalSoundPlayer provides player, LocalGameSave provides save) {
        KompyouterTheme { DailyScene(seed = day) }
    }
}
