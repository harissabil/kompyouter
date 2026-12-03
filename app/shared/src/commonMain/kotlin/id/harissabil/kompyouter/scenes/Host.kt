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
import id.harissabil.kompyouter.art.GARY_WIDTH
import id.harissabil.kompyouter.art.GaryMood
import id.harissabil.kompyouter.art.INTER_WIDTH
import id.harissabil.kompyouter.art.InterMood
import id.harissabil.kompyouter.art.PAX_WIDTH
import id.harissabil.kompyouter.art.PaxFace
import id.harissabil.kompyouter.art.SCHED_FOOT_Y
import id.harissabil.kompyouter.art.SCHED_WIDTH
import id.harissabil.kompyouter.art.SchedMood
import id.harissabil.kompyouter.art.drawBitsy
import id.harissabil.kompyouter.art.drawBitsyIcon
import id.harissabil.kompyouter.art.drawGaryAt
import id.harissabil.kompyouter.art.drawGaryIcon
import id.harissabil.kompyouter.art.drawInterAt
import id.harissabil.kompyouter.art.drawInterIcon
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
import id.harissabil.kompyouter.theme.inkStroke
import id.harissabil.kompyouter.theme.svgPath

enum class Host { Bitsy, Sched, Pax, Gary, Inter }

enum class HostMood { Ready, Happy, Panicked, Speedy }

data class HostColors(
    val back: Color,
    val backDot: Color,
    val backDeep: Color,
    val card: Color,
    val cardDot: Color,
)

private val hosts =
    mapOf(
        District.SiliconStreet to Host.Bitsy,
        District.OsDiner to Host.Sched,
        District.NetworkDocks to Host.Pax,
        District.MemoryLane to Host.Gary,
        District.CodeLibrary to Host.Inter,
    )

fun hostOf(district: District): Host = hosts.getValue(district)

val Host.speaker: Speaker
    get() =
        when (this) {
            Host.Bitsy -> Speaker.Bitsy
            Host.Sched -> Speaker.Sched
            Host.Pax -> Speaker.Pax
            Host.Gary -> Speaker.Gary
            Host.Inter -> Speaker.Inter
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

            Host.Inter -> {
                HostColors(
                    Palette.RowHighlight,
                    Palette.TealLight,
                    Palette.InterTealDeep,
                    Palette.Paper,
                    Palette.PaperRule,
                )
            }

            Host.Gary -> {
                HostColors(
                    Palette.GaryLid,
                    Palette.GaryPurple,
                    Palette.GaryStripe,
                    Palette.Cream,
                    Palette.CaseShade,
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

internal fun DrawScope.drawSchedFeetAt(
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

private fun garyMood(mood: HostMood): GaryMood =
    when (mood) {
        HostMood.Ready, HostMood.Speedy -> GaryMood.Grumpy
        HostMood.Happy -> GaryMood.Smile
        HostMood.Panicked -> GaryMood.StillInUse
    }

private fun interMood(mood: HostMood): InterMood =
    when (mood) {
        HostMood.Ready, HostMood.Speedy -> InterMood.Reading
        HostMood.Happy -> InterMood.Smug
        HostMood.Panicked -> InterMood.Confused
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

        Host.Inter -> {
            val unit = size / PAX_WIDTH
            val feet = Offset(topLeft.x + size / 2, topLeft.y + 330f * unit)
            val interScale = size * 0.74f / INTER_WIDTH
            rotate(wobbleDegrees, feet) {
                scale(2f - squash, squash, feet) {
                    drawInterAt(feet, interScale, interMood(mood), blink, arms = true, measurer = measurer, type = type)
                }
            }
        }

        Host.Gary -> {
            val unit = size / PAX_WIDTH
            val feet = Offset(topLeft.x + size / 2, topLeft.y + 330f * unit)
            val garyScale = size * 0.74f / GARY_WIDTH
            rotate(wobbleDegrees, feet) {
                scale(2f - squash, squash, feet) { drawGaryAt(feet, garyScale, garyMood(mood), blink, broom = true) }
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
        Host.Gary -> drawGaryIcon(center)
        Host.Inter -> drawInterIcon(center)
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
                inkRect(9f, 0f, 46f, 46f, host.colors.backDeep, 5f, radius = 23f, dashes = floatArrayOf(4f, 10f))
            } else {
                drawPlate(Offset(32f, 23f), 23f, Palette.White, 5f)
            }
        }

        Host.Inter -> {
            if (lost) {
                inkRect(16f, 2f, 32f, 42f, host.colors.backDeep, 5f, radius = 6f, dashes = floatArrayOf(4f, 10f))
            } else {
                inkRect(16f, 2f, 32f, 42f, Palette.InterTeal, 5f, radius = 6f)
                drawLine(Palette.Ink, Offset(24f, 4f), Offset(24f, 42f), strokeWidth = 4f)
            }
        }

        Host.Gary -> {
            if (lost) {
                inkRect(12f, 4f, 40f, 40f, host.colors.backDeep, 5f, radius = 8f, dashes = floatArrayOf(4f, 10f))
            } else {
                inkRect(12f, 4f, 40f, 40f, Palette.GaryLid, 5f, radius = 8f)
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

private fun DrawScope.drawPlate(
    center: Offset,
    radius: Float,
    fill: Color,
    strokeWidth: Float,
) {
    inkCircle(center.x, center.y, radius, fill, strokeWidth)
    drawCircle(Palette.Ink, radius * 0.58f, center, style = inkStroke(strokeWidth * 0.6f))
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
            drawPlate(center, 38f, if (index % 2 == 0) Palette.White else Palette.Cream, Ink.REGULAR)
        }

        Host.Inter -> {
            val books = listOf(Palette.InterTeal, Palette.SchedOrange, Palette.GaryPurple)
            rotate(if (index % 2 == 0) -12f else 10f, center) {
                inkRect(center.x - 24f, center.y - 36f, 48f, 72f, books[index % books.size], Ink.REGULAR, 6f)
            }
        }

        Host.Gary -> {
            val junk = listOf(Palette.BitsyYellow, Palette.GlitchCyan, Palette.GlitchPink)
            rotate(if (index % 2 == 0) -14f else 12f, center) {
                inkRect(center.x - 30f, center.y - 30f, 60f, 60f, junk[index % junk.size], Ink.REGULAR, 10f)
            }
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

        Host.Gary -> {
            drawGaryAt(Offset(130f, 300f), 0.95f, GaryMood.StillInUse, false, broom = false)
        }

        Host.Inter -> {
            drawInterAt(
                Offset(130f, 300f),
                0.95f,
                InterMood.Confused,
                false,
                arms = false,
                measurer = measurer,
                type = type,
            )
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

        Host.Inter -> {
            val feet = topLeft + Offset(230f, 520f)
            rotate(tiltDegrees + waveDegrees * 0.2f, feet) {
                drawInterAt(feet, 1.5f, InterMood.Smug, blink, arms = true, measurer = measurer, type = type)
            }
        }

        Host.Gary -> {
            val feet = topLeft + Offset(230f, 520f)
            rotate(
                tiltDegrees + waveDegrees * 0.2f,
                feet,
            ) { drawGaryAt(feet, 1.5f, GaryMood.Smile, blink, broom = true) }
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

        Host.Inter -> {
            inkCircle(topLeft.x + 52f, topLeft.y + 52f, 46f, Palette.RowHighlight, 7f)
            drawInterAt(
                topLeft + Offset(52f, 96f),
                0.27f,
                InterMood.Reading,
                blink,
                arms = false,
                measurer = measurer,
                type = type,
            )
        }

        Host.Gary -> {
            inkCircle(topLeft.x + 52f, topLeft.y + 52f, 46f, Palette.GaryLid, 7f)
            drawGaryAt(topLeft + Offset(52f, 96f), 0.27f, GaryMood.Grumpy, blink, broom = false)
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

        Host.Inter -> {
            inkCircle(center.x, center.y, 40f, Palette.Cream, 7f)
            drawInterAt(
                center + Offset(0f, 34f),
                0.22f,
                InterMood.Reading,
                false,
                arms = false,
                measurer = measurer,
                type = type,
            )
        }

        Host.Gary -> {
            inkCircle(center.x, center.y, 40f, Palette.Cream, 7f)
            drawGaryAt(center + Offset(0f, 34f), 0.22f, GaryMood.Grumpy, false, broom = false)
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

        Host.Inter -> {
            rotate(-16f, Offset(102f, 102f)) { inkRect(72f, 58f, 60f, 84f, Palette.InterTeal, 7f, radius = 8f) }
        }

        Host.Gary -> {
            rotate(-16f, Offset(102f, 102f)) { inkRect(66f, 66f, 72f, 72f, Palette.BitsyYellow, 7f, radius = 12f) }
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

fun districtFill(district: District): Color =
    when (district) {
        District.SiliconStreet -> Palette.BitsyYellow
        District.OsDiner -> Palette.SchedOrange
        District.NetworkDocks -> Palette.PaxBlue
        District.MemoryLane -> Palette.GaryPurple
        District.CodeLibrary -> Palette.InterTeal
    }

fun districtText(district: District): Color =
    when (district) {
        District.SiliconStreet, District.OsDiner, District.CodeLibrary -> Palette.Ink
        District.NetworkDocks, District.MemoryLane -> Palette.Cream
    }
