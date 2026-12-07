package id.harissabil.kompyouter.daily

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.core.daily.DailyBoot
import id.harissabil.kompyouter.core.daily.DailyPlan
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.MemorySaveStore
import id.harissabil.kompyouter.theme.KompyouterTheme

private val portraitPools =
    DailyBoot.pool.mapValues { (_, games) -> games.filter { it in portraitGames }.ifEmpty { portraitGames.toList() } }

fun dailyPlan(today: DailyToday): DailyPlan {
    val forced = today.forcedGame?.takeIf { it in portraitGames }
    val pools = forced?.let { game -> portraitPools + (Microgames.districtOf(game) to listOf(game)) } ?: portraitPools
    return DailyBoot.plan(today.day, pools, today.brokenDistricts)
}

@Composable
fun DailyApp(
    today: DailyToday,
    runs: Int,
    bonusRuns: Int,
    showBonus: Boolean,
    onFinished: (List<DailyResult>) -> Unit,
    onBonusFinished: (Boolean) -> Unit,
) {
    val audioOut = rememberAudioOut()
    val player = remember(audioOut) { SoundPlayer(audioOut) { Volumes(effects = 1f, music = 0.8f) } }
    val save = remember { GameSave(MemorySaveStore()) }
    val plan = remember(today.day) { dailyPlan(today) }
    var met by remember(today.day) { mutableStateOf(today.metGames) }
    val bonus = remember(today.day) { dailyBonus(today) }
    CompositionLocalProvider(LocalSoundPlayer provides player, LocalGameSave provides save) {
        KompyouterTheme {
            if (showBonus && bonus != null && bonusRuns > 0) {
                DailyScene(
                    plan = remember(plan) { bonusPlan(plan) },
                    met = MicrogameId.entries.toSet(),
                    runs = bonusRuns,
                    bonus = bonus,
                    onFinished = { results -> onBonusFinished(results.single().outcome == Outcome.Won) },
                )
            } else if (runs > 0) {
                DailyScene(
                    plan = plan,
                    met = met,
                    runs = runs,
                    bonus = null,
                    onFinished = { results ->
                        if (!today.you.guest) met = met + plan.games.map { it.id }
                        onFinished(results)
                    },
                )
            }
        }
    }
}
