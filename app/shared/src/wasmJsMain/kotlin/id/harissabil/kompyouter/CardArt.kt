package id.harissabil.kompyouter

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import id.harissabil.kompyouter.core.kompydex.CardDetail
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.kompydex.drawDiagram
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

private const val ART_WIDTH = 480
private const val ART_HEIGHT = 220

@Composable
fun ProvideCardArt() {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val density = LocalDensity.current
    LaunchedEffect(measurer, type, density) { onCardArt { number -> cardArt(number, measurer, type, density) } }
}

@OptIn(ExperimentalEncodingApi::class)
private fun cardArt(
    number: Int,
    measurer: TextMeasurer,
    type: GameType,
    density: Density,
): String {
    val concept = Cards.details[number] as? CardDetail.Concept ?: return ""
    val bitmap = ImageBitmap(ART_WIDTH, ART_HEIGHT)
    val inset = Ink.REGULAR
    CanvasDrawScope().draw(
        density,
        LayoutDirection.Ltr,
        Canvas(bitmap),
        Size(ART_WIDTH.toFloat(), ART_HEIGHT.toFloat()),
    ) {
        drawDiagram(concept.diagram, Rect(inset, inset, ART_WIDTH - inset, ART_HEIGHT - inset), measurer, type)
    }
    val png = Image.makeFromBitmap(bitmap.asSkiaBitmap()).encodeToData(EncodedImageFormat.PNG) ?: return ""
    return "data:image/png;base64," + Base64.encode(png.bytes)
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun onCardArt(art: (Int) -> String): Unit = js("window.kompyouterCardArt = art")
