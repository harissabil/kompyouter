package id.harissabil.kompyouter.microgames

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import id.harissabil.kompyouter.core.microgames.network.Cargo
import id.harissabil.kompyouter.core.microgames.network.Mark
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

const val ENVELOPE_WIDTH = 92f
const val ENVELOPE_HEIGHT = 64f

private val boardFlap = svgPath("M-42 -28 L0 4 L42 -28")
private val spikyBody =
    svgPath(
        "M-40 -30 L-28 -44 L-14 -32 L0 -48 L14 -32 L28 -44 L40 -30 L54 -14 L44 0 L54 14 L40 30 L28 44 L14 32 L0 48 " +
            "L-14 32 L-28 44 L-40 30 L-54 14 L-44 0 L-54 -14 Z",
    )
private val spikyBrows = svgPath("M-20 -8 l12 5 M20 -8 l-12 5")
private val spikyMouth = svgPath("M-16 16 L-8 10 L0 16 L8 10 L16 16")
private val disguiseSpikes =
    svgPath("M-46 -10 L-56 -2 L-46 6 M46 -10 L56 -2 L46 6 M-20 32 L-14 42 L-8 32 M8 32 L14 42 L20 32")

fun DrawScope.drawCargo(
    cargo: Cargo,
    center: Offset,
    tilt: Float,
    size: Float = 1f,
    screen: Rect? = null,
) {
    if (screen != null && (center.x < screen.left - ENVELOPE_WIDTH || center.x > screen.right + ENVELOPE_WIDTH)) return
    when (cargo) {
        is Cargo.Letter -> drawLetter(cargo.mark, center, tilt, size)
        Cargo.Spiky -> drawSpikyPacket(center, tilt, size)
    }
}

fun DrawScope.drawLetter(
    mark: Mark,
    center: Offset,
    tilt: Float,
    size: Float = 1f,
) {
    drawEnvelope(markColor(mark), center, tilt, size) { drawMark(mark, Offset(0f, 12f), 9f) }
}

fun DrawScope.drawEnvelope(
    fill: Color,
    center: Offset,
    tilt: Float,
    size: Float,
    stamp: DrawScope.() -> Unit,
) {
    translate(center.x, center.y) {
        rotate(tilt, Offset.Zero) {
            scale(size, Offset.Zero) {
                drawRoundRect(
                    Palette.Ink,
                    Offset(-ENVELOPE_WIDTH / 2, -ENVELOPE_HEIGHT / 2 + 6f),
                    Size(ENVELOPE_WIDTH, ENVELOPE_HEIGHT),
                    CornerRadius(8f),
                )
                inkRect(
                    -ENVELOPE_WIDTH / 2,
                    -ENVELOPE_HEIGHT / 2,
                    ENVELOPE_WIDTH,
                    ENVELOPE_HEIGHT,
                    fill,
                    Ink.REGULAR,
                    radius = 8f,
                )
                inkLine(boardFlap, Ink.REGULAR)
                stamp()
            }
        }
    }
}

fun DrawScope.drawSpikyPacket(
    center: Offset,
    tilt: Float,
    size: Float = 1f,
    echo: Offset = Offset(-6f, 4f),
) {
    translate(center.x, center.y) {
        rotate(tilt, Offset.Zero) {
            scale(size, Offset.Zero) {
                translate(echo.x, echo.y) { drawPath(spikyBody, Palette.GlitchCyan) }
                inkPath(spikyBody, Palette.GlitchPink, Ink.REGULAR)
                inkLine(spikyBrows, Ink.REGULAR)
                inkLine(spikyMouth, 5f)
            }
        }
    }
}

fun DrawScope.drawDisguisedPacket(
    center: Offset,
    tilt: Float,
) {
    translate(-6f, 4f) {
        drawEnvelope(Palette.GlitchCyan, center, tilt, 1f) {}
    }
    drawEnvelope(Palette.GlitchPink, center, tilt, 1f) {
        inkLine(disguiseSpikes, 5f)
        inkLine(spikyBrows, 5f)
        inkLine(spikyMouth, 4f)
    }
}

fun DrawScope.drawMark(
    mark: Mark,
    center: Offset,
    half: Float,
) {
    val (x, y) = center
    when (mark) {
        Mark.Circle -> {
            inkCircle(x, y, half, Palette.Ink, Ink.THIN)
        }

        Mark.Square -> {
            inkRect(x - half, y - half, half * 2, half * 2, Palette.Ink, Ink.THIN)
        }

        Mark.Triangle -> {
            inkPath(
                Path().apply {
                    moveTo(x, y - half)
                    lineTo(x + half * 1.2f, y + half * 0.9f)
                    lineTo(x - half * 1.2f, y + half * 0.9f)
                    close()
                },
                Palette.Ink,
                Ink.THIN,
            )
        }

        Mark.Diamond -> {
            inkPath(
                Path().apply {
                    moveTo(x, y - half * 1.2f)
                    lineTo(x + half * 1.1f, y)
                    lineTo(x, y + half * 1.2f)
                    lineTo(x - half * 1.1f, y)
                    close()
                },
                Palette.Ink,
                Ink.THIN,
            )
        }
    }
}

fun markColor(mark: Mark): Color =
    when (mark) {
        Mark.Triangle -> Palette.BitsyYellow
        Mark.Circle -> Palette.GlitchPink
        Mark.Square -> Palette.GlitchCyan
        Mark.Diamond -> Palette.KompyLime
    }
