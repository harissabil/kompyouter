package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.BITSY_FOOT_Y
import id.harissabil.kompyouter.art.BITSY_WIDTH
import id.harissabil.kompyouter.art.BitsyMood
import id.harissabil.kompyouter.art.PAX_WIDTH
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.SCHED_FOOT_Y
import id.harissabil.kompyouter.art.SCHED_WIDTH
import id.harissabil.kompyouter.art.SchedMood
import id.harissabil.kompyouter.art.drawBitsy
import id.harissabil.kompyouter.art.drawBitsyIcon
import id.harissabil.kompyouter.art.drawPaxHero
import id.harissabil.kompyouter.art.drawPaxIcon
import id.harissabil.kompyouter.art.drawPaxMapBadge
import id.harissabil.kompyouter.art.drawPaxOnSkateboard
import id.harissabil.kompyouter.art.drawPaxPortrait
import id.harissabil.kompyouter.art.drawSched
import id.harissabil.kompyouter.art.drawSchedIcon
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.Speaker
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.svgPath

enum class Host { Bitsy, Sched, Pax }

enum class HostMood { Ready, Happy, Panicked, Speedy }

data class HostColors(
    val back: Color,
    val backDot: Color,
    val backDeep: Color,
    val card: Color,
    val cardDot: Color,
)

private val hosts =
    mapOf(District.SiliconStreet to Host.Bitsy, District.OsDiner to Host.Sched, District.NetworkDocks to Host.Pax)

fun hostOf(district: District): Host = hosts.getValue(district)

val Host.speaker: Speaker
    get() =
        when (this) {
            Host.Bitsy -> Speaker.Bitsy
            Host.Sched -> Speaker.Sched
            Host.Pax -> Speaker.Pax
        }

val Host.colors: HostColors
    get() =
        when (this) {
            Host.Bitsy -> {
                HostColors(
                    Palette.SiliconBack,
                    Palette.SiliconStripe,
                    Palette.Screw,
                    Palette.KompyLime,
                    Palette.LimeRay,
                )
            }

            Host.Sched -> {
                HostColors(
                    Palette.DinerMint,
                    Palette.DinerMintDot,
                    Palette.Stove,
                    Palette.SchedOrangeLight,
                    Palette.SchedOrange,
                )
            }

            Host.Pax -> {
                HostColors(
                    Palette.PaxBlue,
                    Palette.PaxBlueLight,
                    Palette.PaxBlueDeep,
                    Palette.BitsyYellow,
                    Palette.YellowDot,
                )
            }
        }

private val lifeFlap = svgPath("M7 8 L32 26 L57 8")
private val chipPins = svgPath("M20 4 V12 M32 4 V12 M44 4 V12 M20 36 V44 M32 36 V44 M44 36 V44")
private val chipOne = svgPath("M28 20 L34 16 V32")
private val ticketLines = svgPath("M20 16 H44 M20 26 H38")

private fun schedMood(mood: HostMood): SchedMood =
    when (mood) {
        HostMood.Ready, HostMood.Speedy -> SchedMood.OnIt
        HostMood.Happy -> SchedMood.Happy
        HostMood.Panicked -> SchedMood.Starving
    }

private fun DrawScope.drawSchedFeetAt(
    feet: Offset,
    scale: Float,
    mood: SchedMood,
    blink: Boolean,
) {
    translate(feet.x, feet.y) {
        scale(scale, Offset.Zero) { translate(-SCHED_WIDTH / 2, -SCHED_FOOT_Y) { drawSched(mood, blink) } }
    }
}

private fun bitsyMood(mood: HostMood): BitsyMood =
    when (mood) {
        HostMood.Ready -> BitsyMood.On
        HostMood.Happy -> BitsyMood.Cheer
        HostMood.Panicked -> BitsyMood.Overflow
        HostMood.Speedy -> BitsyMood.Grin
    }

private fun paxFace(mood: HostMood): PaxFace =
    when (mood) {
        HostMood.Ready, HostMood.Speedy -> PaxFace.Speedy
        HostMood.Happy -> PaxFace.Delivered
        HostMood.Panicked -> PaxFace.Lost
    }

fun DrawScope.drawHostStage(
    host: Host,
    mood: HostMood,
    topLeft: Offset,
    size: Float,
    squash: Float,
    blink: Boolean,
    wobbleDegrees: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (host) {
        Host.Pax -> {
            drawPaxOnSkateboard(paxFace(mood), topLeft, size, squash, blink, wobbleDegrees)
        }

        Host.Sched -> {
            val unit = size / PAX_WIDTH
            val feet = Offset(topLeft.x + size / 2, topLeft.y + 330f * unit)
            val schedScale = size * 0.78f / SCHED_WIDTH
            rotate(wobbleDegrees, feet) {
                scale(2f - squash, squash, feet) { drawSchedFeetAt(feet, schedScale, schedMood(mood), blink) }
            }
        }

        Host.Bitsy -> {
            val unit = size / PAX_WIDTH
            val feet = Offset(topLeft.x + size / 2, topLeft.y + 330f * unit)
            val bitsyScale = size * 0.92f / BITSY_WIDTH
            rotate(wobbleDegrees, feet) {
                scale(bitsyScale * (2f - squash), bitsyScale * squash, feet) {
                    translate(
                        feet.x - BITSY_WIDTH / 2,
                        feet.y - BITSY_FOOT_Y,
                    ) { drawBitsy(bitsyMood(mood), blink, measurer, type) }
                }
            }
        }
    }
}

fun DrawScope.drawHostIcon(
    host: Host,
    center: Offset,
) {
    when (host) {
        Host.Bitsy -> drawBitsyIcon(center)
        Host.Sched -> drawSchedIcon(center)
        Host.Pax -> drawPaxIcon(center)
    }
}

fun DrawScope.drawLifeIcon(
    host: Host,
    lost: Boolean,
) {
    when (host) {
        Host.Pax -> {
            if (lost) {
                inkRect(4f, 4f, 56f, 38f, host.colors.backDeep, 5f, radius = 7f, dashes = floatArrayOf(4f, 10f))
            } else {
                inkRect(4f, 4f, 56f, 38f, Palette.Cream, 5f, radius = 7f)
                inkLine(lifeFlap, 5f)
            }
        }

        Host.Sched -> {
            if (lost) {
                inkRect(14f, 0f, 36f, 46f, host.colors.backDeep, 5f, radius = 6f, dashes = floatArrayOf(4f, 10f))
            } else {
                inkRect(14f, 0f, 36f, 46f, Palette.White, 5f, radius = 6f)
                inkLine(ticketLines, 4f)
            }
        }

        Host.Bitsy -> {
            if (lost) {
                inkRect(12f, 8f, 40f, 30f, host.colors.backDeep, 5f, radius = 6f, dashes = floatArrayOf(4f, 10f))
            } else {
                inkLine(chipPins, 5f, Palette.Copper)
                inkRect(12f, 8f, 40f, 30f, Palette.BitsyYellow, 5f, radius = 6f)
                inkLine(chipOne, 4f, Palette.Ink)
            }
        }
    }
}

fun DrawScope.drawHostFlyer(
    host: Host,
    index: Int,
    center: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (host) {
        Host.Pax -> {
            inkRect(center.x - 35f, center.y - 24f, 70f, 48f, Palette.Cream, Ink.REGULAR, 8f)
        }

        Host.Sched -> {
            inkRect(
                center.x - 30f,
                center.y - 38f,
                60f,
                76f,
                if (index % 2 ==
                    0
                ) {
                    Palette.White
                } else {
                    Palette.TicketWorried
                },
                Ink.REGULAR,
                8f,
            )
            translate(center.x - 32f, center.y - 30f) { inkLine(ticketLines, 4f) }
        }

        Host.Bitsy -> {
            drawSticker(
                measurer,
                if (index % 2 == 0) Labels.Art.BIT_ONE else Labels.Art.BIT_ZERO,
                Sticker(type.display, 64f, Palette.BitsyYellow, outline = 10f, shadow = 6f),
                center,
            )
        }
    }
}

fun DrawScope.drawHostBossFace(
    host: Host,
    measurer: TextMeasurer,
    type: GameType,
    drawPaxFace: DrawScope.() -> Unit,
) {
    when (host) {
        Host.Pax -> {
            drawPaxFace()
        }

        Host.Bitsy -> {
            translate(10f, 0f) { drawBitsy(BitsyMood.Overflow, false, measurer, type) }
        }

        Host.Sched -> {
            drawSchedFeetAt(Offset(130f, 300f), 0.95f, SchedMood.Starving, false)
        }
    }
}

fun DrawScope.drawHostHero(
    host: Host,
    topLeft: Offset,
    tiltDegrees: Float,
    waveDegrees: Float,
    blink: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (host) {
        Host.Pax -> {
            drawPaxHero(topLeft, tiltDegrees, waveDegrees, blink)
        }

        Host.Sched -> {
            val feet = topLeft + Offset(230f, 520f)
            rotate(tiltDegrees + waveDegrees * 0.2f, feet) { drawSchedFeetAt(feet, 1.5f, SchedMood.Happy, blink) }
        }

        Host.Bitsy -> {
            val anchor = topLeft + Offset(260f, 140f)
            rotate(tiltDegrees + waveDegrees * 0.3f, anchor) {
                translate(topLeft.x + 50f, topLeft.y + 110f) {
                    scale(1.75f, Offset.Zero) { drawBitsy(BitsyMood.Cheer, blink, measurer, type) }
                }
            }
        }
    }
}

fun DrawScope.drawHostPortrait(
    host: Host,
    topLeft: Offset,
    blink: Boolean,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (host) {
        Host.Pax -> {
            drawPaxPortrait(topLeft, blink)
        }

        Host.Sched -> {
            inkCircle(topLeft.x + 52f, topLeft.y + 52f, 46f, Palette.DinerMint, 7f)
            drawSchedFeetAt(topLeft + Offset(52f, 100f), 0.26f, SchedMood.OnIt, blink)
        }

        Host.Bitsy -> {
            inkCircle(topLeft.x + 52f, topLeft.y + 52f, 46f, Palette.KompyLime, 7f)
            translate(topLeft.x + 52f - 120f * 0.3f, topLeft.y + 18f) {
                scale(0.3f, Offset.Zero) { drawBitsy(BitsyMood.On, blink, measurer, type) }
            }
        }
    }
}

fun DrawScope.drawHostBadge(
    host: Host,
    center: Offset,
    measurer: TextMeasurer,
    type: GameType,
) {
    when (host) {
        Host.Pax -> {
            drawPaxMapBadge(center)
        }

        Host.Sched -> {
            inkCircle(center.x, center.y, 40f, Palette.Cream, 7f)
            drawSchedFeetAt(center + Offset(0f, 36f), 0.21f, SchedMood.OnIt, false)
        }

        Host.Bitsy -> {
            inkCircle(center.x, center.y, 40f, Palette.Cream, 7f)
            translate(center.x - 120f * 0.24f, center.y - 34f) {
                scale(0.24f, Offset.Zero) { drawBitsy(BitsyMood.On, false, measurer, type) }
            }
        }
    }
}

fun DrawScope.drawHostCardDecor(
    host: Host,
    measurer: TextMeasurer,
    type: GameType,
    drawLetter: DrawScope.() -> Unit,
) {
    when (host) {
        Host.Pax -> {
            drawLetter()
        }

        Host.Sched -> {
            rotate(-16f, Offset(102f, 102f)) {
                inkRect(72f, 62f, 60f, 76f, Palette.White, 7f, radius = 8f)
                translate(70f, 70f) { inkLine(ticketLines, 5f) }
            }
        }

        Host.Bitsy -> {
            drawSticker(
                measurer,
                Labels.Art.BIT_ONE,
                Sticker(type.display, 80f, Palette.BitsyYellow, outline = 12f, shadow = 6f),
                Offset(102f, 102f),
                rotationDegrees = -16f,
            )
        }
    }
}
