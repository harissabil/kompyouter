package id.harissabil.kompyouter.daily

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.core.daily.DailyBoot
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.daily.DailyRunReceipt
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.MemorySaveStore
import id.harissabil.kompyouter.theme.KompyouterTheme
import kotlinx.coroutines.launch

private val portraitGames = setOf(MicrogameId.BitFlip)

private val portraitPools =
    DailyBoot.pool.mapValues { (_, games) -> games.filter { it in portraitGames }.ifEmpty { portraitGames.toList() } }

@Composable
fun DailyApp(
    today: DailyToday,
    submit: suspend (List<DailyResult>) -> DailyRunReceipt?,
) {
    val audioOut = rememberAudioOut()
    val player = remember(audioOut) { SoundPlayer(audioOut) { Volumes(effects = 1f, music = 0.8f) } }
    val save = remember { GameSave(MemorySaveStore()) }
    val plan = remember(today.day) { DailyBoot.plan(today.day, portraitPools) }
    var scored by remember { mutableStateOf(!today.you.played) }
    var ending by remember { mutableStateOf<DailyEnding?>(null) }
    val scope = rememberCoroutineScope()
    CompositionLocalProvider(LocalSoundPlayer provides player, LocalGameSave provides save) {
        KompyouterTheme {
            DailyScene(
                plan = plan,
                ending = ending,
                onFinished = { results ->
                    if (scored) {
                        scored = false
                        ending = DailyEnding.Sending
                        scope.launch { ending = submit(results)?.let(DailyEnding::Counted) ?: DailyEnding.Practice }
                    } else {
                        ending = DailyEnding.Practice
                    }
                },
                onPractice = { ending = null },
            )
        }
    }
}
