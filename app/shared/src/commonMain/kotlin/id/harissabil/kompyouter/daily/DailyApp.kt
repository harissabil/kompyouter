package id.harissabil.kompyouter.daily

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.RenderMusicAhead
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.districtTracks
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

fun dailyPlan(today: DailyToday): DailyPlan =
    DailyBoot.plan(today.day, portraitPools, today.brokenDistricts, today.breakSchedule)

private const val GAME_MUSIC = 0.8f
private const val MENU_MUSIC = 0.35f

@Composable
fun DailyApp(
    today: DailyToday,
    runs: Int,
    bonusRuns: Int,
    showBonus: Boolean,
    onFinished: (List<DailyResult>) -> Unit,
    onBonusFinished: (Boolean) -> Unit,
    muted: Boolean,
    menu: Boolean,
) {
    val audioOut = rememberAudioOut()
    val silent by rememberUpdatedState(muted)
    val onMenu by rememberUpdatedState(menu)
    val player =
        remember(audioOut) {
            SoundPlayer(audioOut) {
                when {
                    silent -> Volumes(effects = 0f, music = 0f)
                    onMenu -> Volumes(effects = 1f, music = MENU_MUSIC)
                    else -> Volumes(effects = 1f, music = GAME_MUSIC)
                }
            }
        }
    val save = remember { GameSave(MemorySaveStore()) }
    val plan = remember(today.day) { dailyPlan(today) }
    var met by remember(today.day) { mutableStateOf(today.metGames) }
    val bonus = remember(today.day) { dailyBonus(today) }
    RenderMusicAhead(player)
    LaunchedEffect(plan) {
        player.prepare(plan.games.map { districtTracks(it.district).first to it.tempo.speed } + (Track.Map to 1f))
    }
    LaunchedEffect(muted, menu) { player.applyMusicVolume() }
    CompositionLocalProvider(LocalSoundPlayer provides player, LocalGameSave provides save) {
        if (menu) PlayMusic(Track.Map)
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
