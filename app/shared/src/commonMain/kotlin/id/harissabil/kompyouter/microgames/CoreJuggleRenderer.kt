package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import id.harissabil.kompyouter.core.microgames.os.CoreJuggleRound

fun DrawScope.drawCoreJuggle(
    round: CoreJuggleRound,
    screen: Rect,
    idle: Long,
) {
    drawDinerBackdrop(screen)
    drawDinerCounterBand(screen)
    drawKitchen(round.kitchen, round.elapsedMillis, idle)
}
