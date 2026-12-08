package id.harissabil.kompyouter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import id.harissabil.kompyouter.core.daily.DailyJson
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.daily.DailyApp
import id.harissabil.kompyouter.daily.dailyPlan
import id.harissabil.kompyouter.theme.KompyouterTheme
import kompyouter.app.shared.generated.resources.Res
import kompyouter.app.shared.generated.resources.baloo_2
import kompyouter.app.shared.generated.resources.lilita_one
import kompyouter.app.shared.generated.resources.vt323
import kotlinx.coroutines.await
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.preloadFont
import kotlin.js.Promise

@OptIn(ExperimentalResourceApi::class)
@Composable
fun WebDailyApp() {
    val fonts = listOf(preloadFont(Res.font.lilita_one), preloadFont(Res.font.baloo_2), preloadFont(Res.font.vt323))
    var today by remember { mutableStateOf<DailyToday?>(null) }
    var runs by remember { mutableIntStateOf(0) }
    var bonusRuns by remember { mutableIntStateOf(0) }
    var showBonus by remember { mutableStateOf(false) }
    var muted by remember { mutableStateOf<Boolean?>(null) }
    var menu by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        onStart {
            showBonus = false
            runs += 1
        }
        onBonus {
            showBonus = true
            bonusRuns += 1
        }
        onMute { muted = it }
        onMenu { menu = it }
        today = DailyJson.today(todayText().await<JsString>().toString())
    }
    val loaded = today
    if (loaded != null && fonts.all { it.value != null }) {
        KompyouterTheme { ProvideCardArt() }
        DailyApp(
            today = loaded,
            runs = runs,
            bonusRuns = bonusRuns,
            showBonus = showBonus,
            onFinished = { results -> runFinished(DailyJson.request(dailyPlan(loaded), results)) },
            onBonusFinished = ::bonusFinished,
            muted = muted ?: loaded.you.muted,
            menu = menu,
        )
        LaunchedEffect(Unit) {
            val plan = dailyPlan(loaded)
            gameReady(DailyJson.games(plan), DailyJson.cards(plan), DailyJson.bugs())
        }
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun todayText(): Promise<JsString> = js("fetch('/api/today').then(response => response.text())")

@OptIn(ExperimentalWasmJsInterop::class)
private fun runFinished(request: String): Unit = js("window.kompyouterRunFinished(request)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun gameReady(
    games: String,
    cards: String,
    bugs: String,
): Unit = js("window.kompyouterGameReady(games, cards, bugs)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun bonusFinished(won: Boolean): Unit = js("window.kompyouterBonusFinished(won)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun onBonus(start: () -> Unit): Unit = js("window.kompyouterBonus = start")

@OptIn(ExperimentalWasmJsInterop::class)
private fun onMenu(menu: (Boolean) -> Unit): Unit = js("window.kompyouterMenu = menu")

@OptIn(ExperimentalWasmJsInterop::class)
private fun onMute(mute: (Boolean) -> Unit): Unit = js("window.kompyouterMute = mute")

@OptIn(ExperimentalWasmJsInterop::class)
private fun onStart(start: () -> Unit): Unit = js("window.kompyouterStart = start")
