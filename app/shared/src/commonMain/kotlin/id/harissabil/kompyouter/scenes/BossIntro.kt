package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.util.lerp
import id.harissabil.kompyouter.core.game.Stage
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Line
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.progress
import id.harissabil.kompyouter.theme.spring
import id.harissabil.kompyouter.theme.svgPath

private val bolt = svgPath("M600 0 L700 260 L620 300 L720 720 L560 720 L640 360 L560 320 Z")
private val paxFlap = svgPath("M8 50 L130 140 L252 50")
private val paxCap = svgPath("M60 46 Q66 -4 130 -8 Q194 -4 200 46 Z")
private val paxBrows = svgPath("M70 150 l26 10 M190 150 l-26 10")
private val paxMouth = svgPath("M100 196 H160")
private val glitchBody =
    svgPath("M820 620 L800 420 L850 450 L870 330 L910 400 L940 300 L960 400 L1010 370 L1020 500 L1080 470 L1070 620 Z")
private val glitchBrows = svgPath("M880 480 L916 494 M1010 480 L974 494")
private val glitchGrin = svgPath("M880 540 Q945 590 1010 540 Z")

private const val BOSS_LINE_WIDTH = 460f

fun DrawScope.drawBossIntro(
    host: Host,
    beatMillis: Long,
    bossName: String,
    lines: List<Line>,
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val screen = viewport.screen
    val idle = if (reduceMotion) 0L else beatMillis
    val enter = if (reduceMotion) 1f else easeOut(progress(beatMillis, Motion.SHRINK_MILLIS))
    drawRect(host.colors.back, screen.topLeft, Size(640f - screen.left, screen.height))
    drawRect(Palette.BossNight, Offset(640f, screen.top), Size(screen.right - 640f, screen.height))
    translate(0f, lerp(-720f, 0f, enter)) { inkPath(bolt, Palette.BitsyYellow, Ink.HEAVY) }
    translate(lerp(-500f, 140f, enter), 300f + bob(idle, 4f, Motion.BOB_PERIOD_MILLIS)) {
        drawHostBossFace(host, measurer, type) {
            inkRect(0f, 40f, 260f, 200f, Palette.PaxBlueLight, Ink.HEAVY, radius = 26f)
            inkLine(paxFlap, Ink.HEAVY)
            inkPath(paxCap, Palette.GlitchPink, 9f)
            inkLine(paxBrows, 9f)
            inkLine(paxMouth, 9f)
        }
    }
    translate(lerp(500f, 0f, enter), bob(idle + 400, 4f, Motion.BOB_PERIOD_MILLIS)) {
        translate(-12f, 6f) { drawPath(glitchBody, Palette.GlitchCyan) }
        inkPath(glitchBody, Palette.GlitchPink, Ink.HEAVY)
        inkLine(glitchBrows, 9f)
        drawPath(glitchGrin, Palette.Ink)
    }
    val slam =
        if (reduceMotion) {
            1f
        } else {
            lerp(
                2.4f,
                1f,
                spring(beatMillis, Motion.COMMAND_DAMPING, Motion.COMMAND_STIFFNESS),
            )
        }
    drawSticker(
        measurer,
        Labels.Stage.BOSS,
        Sticker(type.display, 170f, Palette.White, outline = 24f, shadow = 12f),
        Offset(STAGE_WIDTH / 2, 120f),
        rotationDegrees = -6f,
        scale = slam,
    )
    drawSticker(
        measurer,
        bossName,
        Sticker(type.display, 56f, Palette.BitsyYellow, outline = 10f, shadow = 0f),
        Offset(STAGE_WIDTH / 2, 236f),
    )
    val step = Stage.BOSS_INTRO_MILLIS / (lines.size + 1)
    lines.forEachIndexed { index, line ->
        if (beatMillis >= step * (index + 1) || reduceMotion) {
            val height = measureSpeech(line, BOSS_LINE_WIDTH, measurer, type).height
            drawSpeech(
                line,
                if (index % 2 == 0) Offset(60f, 662f - height) else Offset(700f, 692f - height),
                maxWidth = BOSS_LINE_WIDTH,
                tail = Tail.None,
                measurer = measurer,
                type = type,
            )
        }
    }
}
