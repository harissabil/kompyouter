package id.harissabil.kompyouter.daily

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.core.daily.DailyBoot
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.MemorySaveStore
import id.harissabil.kompyouter.theme.KompyouterTheme

private val portraitGames = setOf(MicrogameId.BitFlip)

val portraitPools =
    DailyBoot.pool.mapValues { (_, games) -> games.filter { it in portraitGames }.ifEmpty { portraitGames.toList() } }

@Composable
fun DailyApp(
    today: DailyToday,
    runs: Int,
    onFinished: (List<DailyResult>) -> Unit,
) {
    val audioOut = rememberAudioOut()
    val player = remember(audioOut) { SoundPlayer(audioOut) { Volumes(effects = 1f, music = 0.8f) } }
    val save = remember { GameSave(MemorySaveStore()) }
    val plan = remember(today.day) { DailyBoot.plan(today.day, portraitPools) }
    CompositionLocalProvider(LocalSoundPlayer provides player, LocalGameSave provides save) {
        KompyouterTheme {
            if (runs >
                0
            ) {
                DailyScene(
                    plan = plan,
                    showHint = today.you.fresh && runs == 1,
                    runs = runs,
                    onFinished = onFinished,
                )
            }
        }
    }
}
