package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.microgames.network.TrafficJam
import id.harissabil.kompyouter.core.microgames.network.TrafficJamRound
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker

fun DrawScope.drawTrafficJam(
    round: TrafficJamRound,
    viewport: Viewport,
    effectsMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
    hud: Boolean,
) {
    drawBeltScene(round.houses, round.packets, round.elapsedMillis, viewport.screen, effectsMillis, reduceMotion)
    if (hud) {
        val tally = Labels.Stage.jamTally(round.wrong, TrafficJam.WRONG_LIMIT, round.badIn)
        val color = if (round.wrong > 0) Palette.GlitchPink else Palette.Cream
        val text = Sticker(type.terminal, 30f, color, outline = 0f, shadow = 0f)
        val size = measureSticker(measurer, tally, text)
        drawRoundRect(Palette.Ink, Offset(80f, 520f), Size(size.width + 40f, 48f), CornerRadius(10f))
        drawSticker(measurer, tally, text, Offset(100f + size.width / 2, 544f))
        drawBossTag(viewport, measurer, type, Labels.microgame(MicrogameId.TrafficJam))
    }
}

fun DrawScope.drawBossTag(
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    name: String,
) {
    val boss = Sticker(type.display, 30f, Palette.Cream, outline = 7f, shadow = 0f)
    val title = Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val bossWidth = measureSticker(measurer, Labels.Stage.BOSS_TAG, boss).width
    val titleWidth = measureSticker(measurer, name, title).width
    val left = viewport.safe.left + 28f
    val tag = Rect(left, viewport.safe.top + 20f, left + bossWidth + titleWidth + 46f, viewport.safe.top + 76f)
    rotate(-4f, tag.center) {
        inkRect(tag.left, tag.top, tag.width, tag.height, Palette.GlitchPink, 6f, radius = 12f)
        drawSticker(measurer, Labels.Stage.BOSS_TAG, boss, Offset(tag.left + 16f + bossWidth / 2, tag.center.y))
        drawSticker(measurer, name, title, Offset(tag.left + 30f + bossWidth + titleWidth / 2, tag.center.y + 2f))
    }
}
