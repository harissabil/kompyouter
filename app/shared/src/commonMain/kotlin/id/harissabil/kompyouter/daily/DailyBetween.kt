package id.harissabil.kompyouter.daily

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.scenes.HostMood
import id.harissabil.kompyouter.scenes.districtFill
import id.harissabil.kompyouter.scenes.drawHostStage
import id.harissabil.kompyouter.scenes.hostOf
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker

private const val KOMPY_SCALE = 0.9127f
private const val HOST_SIZE = 170f

data class DailyBreak(
    val done: Int,
    val last: Outcome,
    val next: District,
    val faster: Boolean,
    val beatMillis: Long,
)

fun DrawScope.drawDailyBetween(
    between: DailyBreak,
    screen: Rect,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    drawRect(districtFill(between.next), screen.topLeft, screen.size)
    drawDots(screen, 22f, 3f, Palette.White.copy(alpha = 0.14f), Offset.Zero)
    val center = PortraitStage.width / 2
    drawSticker(
        measurer,
        Labels.Daily.done(between.done),
        Sticker(type.display, 46f, Palette.Cream, outline = 12f, shadow = 6f),
        Offset(center, 135f),
    )
    if (between.faster) {
        val faster = Sticker(type.display, 40f, Palette.Cream, outline = 0f, shadow = 0f)
        val size = measureSticker(measurer, Labels.Daily.FASTER, faster)
        rotate(-5f, Offset(center, 222f)) {
            inkRect(
                center - size.width / 2 - 18f,
                222f - 26f + 6f,
                size.width + 36f,
                52f,
                Palette.Ink,
                5f,
                radius = 14f,
            )
            inkRect(
                center - size.width / 2 - 18f,
                222f - 26f,
                size.width + 36f,
                52f,
                Palette.GlitchPink,
                5f,
                radius = 14f,
            )
            drawSticker(measurer, Labels.Daily.FASTER, faster, Offset(center, 224f))
        }
    }
    val lift = if (reduceMotion) 0f else bob(between.beatMillis, 6f, 600)
    translate(center, 540f + lift) {
        scale(KOMPY_SCALE, Offset.Zero) {
            translate(-152f, -282f) {
                drawKompyFront(
                    if (between.last ==
                        Outcome.Won
                    ) {
                        KompyFace.Happy
                    } else {
                        KompyFace.Unsure
                    },
                )
            }
        }
    }
    drawHostStage(
        host = hostOf(between.next),
        mood = HostMood.Ready,
        topLeft = Offset(283f, 553f),
        size = HOST_SIZE,
        squash = 1f,
        blink = false,
        wobbleDegrees = 4f,
        measurer = measurer,
        type = type,
    )
    drawSticker(
        measurer,
        Labels.Daily.nextUp(between.next),
        Sticker(type.body, 20f, Palette.White, outline = 0f, shadow = 0f),
        Offset(center, 786f),
    )
}
