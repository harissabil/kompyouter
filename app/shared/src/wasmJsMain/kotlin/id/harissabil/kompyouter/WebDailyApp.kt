package id.harissabil.kompyouter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import id.harissabil.kompyouter.core.daily.DailyJson
import id.harissabil.kompyouter.core.daily.DailyResult
import id.harissabil.kompyouter.core.daily.DailyRunReceipt
import id.harissabil.kompyouter.core.daily.DailyToday
import id.harissabil.kompyouter.daily.DailyApp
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
    LaunchedEffect(Unit) { today = DailyJson.today(fetchText("/api/today", null)) }
    val loaded = today
    if (loaded != null && fonts.all { it.value != null }) {
        DailyApp(loaded) { results -> submitRun(loaded.day, results) }
    }
}

private suspend fun submitRun(
    day: Long,
    results: List<DailyResult>,
): DailyRunReceipt? = DailyJson.receipt(fetchText("/api/run", DailyJson.request(day, results)))

private suspend fun fetchText(
    path: String,
    body: String?,
): String = fetchPromise(path, body).await<JsString>().toString()

@OptIn(ExperimentalWasmJsInterop::class)
private fun fetchPromise(
    path: String,
    body: String?,
): Promise<JsString> =
    js(
        "fetch(path, body === null ? {} : " +
            "{ method: 'POST', headers: { 'Content-Type': 'application/json' }, body: body })" +
            ".then(response => response.text())",
    )
