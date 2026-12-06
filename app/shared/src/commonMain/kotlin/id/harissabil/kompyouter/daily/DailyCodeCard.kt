package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate

private const val CARD_MAX_WIDTH = 408f

data class FittedCard(
    val rect: Rect,
    val top: Float,
) {
    val fit: Float = minOf(1f, CARD_MAX_WIDTH / rect.width)
    val bottom: Float = top + rect.height * fit

    fun toLandscape(at: Offset): Offset =
        Offset(rect.center.x + (at.x - PortraitStage.width / 2f) / fit, rect.top + (at.y - top) / fit)
}

fun DrawScope.drawFitted(
    card: FittedCard,
    content: DrawScope.() -> Unit,
) {
    translate(PortraitStage.width / 2f - card.rect.center.x, card.top - card.rect.top) {
        scale(card.fit, Offset(card.rect.center.x, card.rect.top)) { content() }
    }
}
