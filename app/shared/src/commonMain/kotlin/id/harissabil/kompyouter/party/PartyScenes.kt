package id.harissabil.kompyouter.party

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.art.drawKompyFront
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.audio.districtTracks
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.party.PartySpeed
import id.harissabil.kompyouter.core.party.ServerMessage
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.core.story.PartyLines
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawMicrogame
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.scenes.BackChip
import id.harissabil.kompyouter.scenes.backChipBounds
import id.harissabil.kompyouter.scenes.districtFill
import id.harissabil.kompyouter.scenes.districtText
import id.harissabil.kompyouter.scenes.drawHostIcon
import id.harissabil.kompyouter.scenes.hostOf
import id.harissabil.kompyouter.scenes.posed
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureParagraph
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis
import id.harissabil.kompyouter.theme.stageBounds
import id.harissabil.kompyouter.theme.svgPath
import kotlinx.coroutines.delay
import kotlin.random.Random

private val cursorShape = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val cursorEyes = svgPath("M44 92 L44 104 M78 108 L78 120")
private val cursorSmile = svgPath("M40 140 Q60 156 84 146")
private const val PHONE_HEIGHT_DP = 500f
private val choiceHost = Rect(120f, 190f, 610f, 560f)
private val choiceJoin = Rect(670f, 190f, 1160f, 560f)
private val startBounds = Rect(1000f, 600f, 1240f, 680f)
private val playAgainBounds = Rect(760f, 620f, 1050f, 690f)
private val leaveBounds = Rect(1070f, 620f, 1250f, 690f)
private const val SEGMENT_LEFT = 180f
private val speedWidths = mapOf(PartySpeed.Chill to 78f, PartySpeed.Normal to 96f, PartySpeed.Spicy to 82f)
private val chipWidths =
    mapOf(
        District.SiliconStreet to 82f,
        District.OsDiner to 46f,
        District.NetworkDocks to 96f,
        District.MemoryLane to 94f,
        District.CodeLibrary to 66f,
    )
private val codeRow = Rect(100f, 200f, 640f, 330f)
private val nameField = Rect(100f, 370f, 640f, 440f)
private val joinBounds = Rect(100f, 590f, 380f, 666f)
private val diceBounds = Rect(656f, 370f, 726f, 440f)
private val diePips = listOf(Offset(18f, 18f), Offset(52f, 18f), Offset(35f, 35f), Offset(18f, 52f), Offset(52f, 52f))
private val readyBounds = Rect(300f, 468f, 640f, 548f)
private const val NOTICE_Y = 360f
private const val NOTICE_ABOVE_BUTTONS_Y = 310f
private val menuBounds = Rect(500f, 372f, 780f, 448f)
private val rejoinBounds = Rect(350f, 372f, 630f, 448f)
private val lostMenuBounds = Rect(650f, 372f, 930f, 448f)

fun CursorColor.fill(): Color =
    when (this) {
        CursorColor.Lime -> Palette.KompyLime
        CursorColor.Pink -> Palette.GlitchPink
        CursorColor.Blue -> Palette.PaxBlue
        CursorColor.Yellow -> Palette.BitsyYellow
        CursorColor.Orange -> Palette.SchedOrange
        CursorColor.Purple -> Palette.GaryPurple
        CursorColor.Teal -> Palette.InterTeal
        CursorColor.Cream -> Palette.Cream
    }

private fun DrawScope.drawPartyCursor(
    at: Offset,
    size: Float,
    color: CursorColor,
    face: Boolean,
) {
    translate(at.x, at.y) {
        scale(size / 254f, Offset.Zero) {
            inkPath(cursorShape, color.fill(), 18f)
            if (face) {
                drawPath(cursorEyes, Palette.Ink, style = Stroke(14f, cap = StrokeCap.Round))
                drawPath(cursorSmile, Palette.Ink, style = Stroke(10f, cap = StrokeCap.Round))
            }
        }
    }
}

private fun DrawScope.drawLeftText(
    measurer: TextMeasurer,
    text: String,
    sticker: Sticker,
    left: Float,
    centerY: Float,
) {
    val width = measureSticker(measurer, text, sticker).width
    drawSticker(measurer, text, sticker, Offset(left + width / 2f, centerY))
}

private fun DrawScope.drawPartyBackdrop(
    viewport: Viewport,
    idle: Long,
    fill: Color,
) {
    val drift = Motion.DOT_DRIFT_PER_SECOND * idle / 1000f
    drawRect(fill, viewport.screen.topLeft, viewport.screen.size)
    drawDots(viewport.screen, 22f, 2.5f, Palette.Ink.copy(alpha = 0.08f), Offset(drift, drift / 2))
}

@Composable
fun PartyChoiceScene(
    onHost: () -> Unit,
    onJoin: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val time by rememberSceneMillis()
    val idle = if (rememberReduceMotion()) 0L else time
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawPartyBackdrop(viewport, idle, Palette.SchedOrange)
                    val title = Sticker(type.display, 50f, Palette.Cream, outline = 12f, shadow = 6f)
                    drawLeftText(
                        measurer,
                        Labels.Party.TITLE,
                        title,
                        backChipBounds(viewport).right + 18f,
                        backChipBounds(viewport).center.y,
                    )
                }
            }
            BackChip(backChipBounds(viewport), viewport, onBack)
            val phoneSized = viewport.screen.height * viewport.scale / LocalDensity.current.density < PHONE_HEIGHT_DP
            val (hostTile, joinTile) = if (phoneSized) choiceJoin to choiceHost else choiceHost to choiceJoin
            listOf(
                Triple(hostTile, Labels.Party.BIG_SCREEN to Labels.Party.BIG_SCREEN_LINE, onHost),
                Triple(joinTile, Labels.Party.JOIN to Labels.Party.JOIN_LINE, onJoin),
            ).forEachIndexed { index, (bounds, words, onClick) ->
                StickerTile(
                    bounds = bounds,
                    radius = 28f,
                    viewport = viewport,
                    onClick = onClick,
                    primary = index == 1,
                ) {
                    inkRect(
                        bounds.left,
                        bounds.top,
                        bounds.width,
                        bounds.height,
                        if (index ==
                            0
                        ) {
                            Palette.Cream
                        } else {
                            Palette.KompyLime
                        },
                        Ink.BOLD,
                        radius = 28f,
                    )
                    drawSticker(
                        measurer,
                        words.first,
                        Sticker(type.display, 54f, Palette.Ink, outline = 0f, shadow = 0f),
                        Offset(
                            bounds.center.x,
                            bounds.top + 70f,
                        ),
                    )
                    drawSticker(
                        measurer,
                        words.second,
                        Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                        Offset(bounds.center.x, bounds.top + 130f),
                    )
                    val note = if (index == 0) Labels.Party.BIG_SCREEN_NOTE else Labels.Party.JOIN_NOTE
                    drawSticker(
                        measurer,
                        note,
                        Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.SemiBold),
                        Offset(
                            bounds.center.x,
                            bounds.bottom - 40f,
                        ),
                    )
                    if (index == 0) {
                        inkRect(
                            bounds.center.x - 110f,
                            bounds.top + 170f,
                            220f,
                            120f,
                            Palette.Ink,
                            Ink.BOLD,
                            radius = 14f,
                        )
                        inkRect(bounds.center.x - 30f, bounds.top + 290f, 60f, 20f, Palette.Ink, 0f)
                    } else {
                        drawPartyCursor(
                            Offset(bounds.center.x - 50f, bounds.top + 165f),
                            140f,
                            CursorColor.Pink,
                            face = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PartyHostScene(
    unlocked: List<District>,
    runKey: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder = viewModel(key = "party-host-$runKey") { PartyHostHolder(unlocked) }
    val state by holder.state.collectAsStateWithLifecycle()
    val leave = {
        holder.onLeave()
        onBack()
    }
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val idle = if (reduceMotion) 0L else time
    LaunchedEffect(holder) { while (true) withFrameMillis(holder::onFrame) }
    KeepScreenOn()
    when (val view = state.view) {
        is HostView.Round -> {
            val start = view.start
            PlayMusic(
                districtTracks(Microgames.districtOf(start.game)).first,
                Party.tempo(start.settings.speed, start.round).speed,
            )
        }

        is HostView.Podium -> {
            PlayMusic(Track.Party, fromStart = true)
        }

        HostView.Connecting, HostView.Lost, is HostView.Lobby, is HostView.Results -> {
            PlayMusic(Track.Party)
        }
    }
    BackPress(leave)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    when (val view = state.view) {
                        HostView.Connecting -> {
                            drawNotice(viewport, idle, Labels.Party.CONNECTING, measurer, type)
                        }

                        HostView.Lost -> {
                            drawNotice(viewport, idle, Labels.Party.LOST, measurer, type)
                        }

                        is HostView.Lobby -> {
                            drawHostLobby(viewport, idle, view.lobby, measurer, type)
                        }

                        is HostView.Round -> {
                            drawHostRound(
                                viewport,
                                view,
                                state.nowMillis,
                                measurer,
                                type,
                                reduceMotion,
                            )
                        }

                        is HostView.Results -> {
                            drawHostResults(viewport, idle, view, state.nowMillis, measurer, type)
                        }

                        is HostView.Podium -> {
                            drawHostPodium(viewport, idle, view.players, measurer, type)
                        }
                    }
                }
            }
            when (val view = state.view) {
                is HostView.Lobby -> {
                    LobbySettings(viewport, view.lobby, holder, type)
                    StickerButton(
                        label = Labels.Party.START,
                        labelSticker = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.KompyLime,
                        bounds = startBounds,
                        viewport = viewport,
                        onClick = holder::onStart,
                        primary = view.lobby.players.any { it.connected },
                    )
                    BackChip(backChipBounds(viewport), viewport, leave)
                }

                is HostView.Podium -> {
                    StickerButton(
                        label = Labels.Party.PLAY_AGAIN,
                        labelSticker = Sticker(type.display, 38f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.KompyLime,
                        bounds = playAgainBounds,
                        viewport = viewport,
                        onClick = holder::onPlayAgain,
                        primary = true,
                    )
                    StickerButton(
                        label = Labels.Party.LEAVE,
                        labelSticker = Sticker(type.display, 38f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.Cream,
                        bounds = leaveBounds,
                        viewport = viewport,
                        onClick = leave,
                    )
                }

                HostView.Lost -> {
                    BackChip(backChipBounds(viewport), viewport, leave)
                }

                HostView.Connecting, is HostView.Round, is HostView.Results -> {
                    Unit
                }
            }
        }
    }
}

@Composable
private fun LobbySettings(
    viewport: Viewport,
    lobby: ServerMessage.Lobby,
    holder: PartyHostHolder,
    type: GameType,
) {
    val settings = lobby.settings
    val measurer = rememberTextMeasurer()
    val label = Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    Party.roundChoices.forEachIndexed { index, rounds ->
        val bounds = Rect(SEGMENT_LEFT + index * 56f, 378f, SEGMENT_LEFT + 50f + index * 56f, 418f)
        StickerTile(bounds = bounds, radius = 12f, viewport = viewport, onClick = { holder.onRounds(rounds) }) {
            drawSegment(bounds, rounds.toString(), rounds == settings.rounds, label, measurer)
        }
    }
    var left = SEGMENT_LEFT
    PartySpeed.entries.forEach { speed ->
        val width = speedWidths.getValue(speed)
        val bounds = Rect(left, 426f, left + width, 466f)
        StickerTile(bounds = bounds, radius = 12f, viewport = viewport, onClick = { holder.onSpeed(speed) }) {
            drawSegment(bounds, Labels.Party.speed(speed), speed == settings.speed, label, measurer)
        }
        left += width + 6f
    }
    left = SEGMENT_LEFT
    District.entries.forEach { district ->
        val width = chipWidths.getValue(district)
        val bounds = Rect(left, 474f, left + width, 514f)
        val open = district in lobby.unlocked
        StickerTile(bounds = bounds, radius = 10f, viewport = viewport, onClick = {
            holder.onDistrict(district)
        }, locked = !open) {
            drawDistrictChip(bounds, district, open, district in settings.districts, label, measurer)
        }
        left += width + 9f
    }
}

private fun DrawScope.drawSegment(
    bounds: Rect,
    text: String,
    chosen: Boolean,
    label: Sticker,
    measurer: TextMeasurer,
) {
    inkRect(
        bounds.left,
        bounds.top,
        bounds.width,
        bounds.height,
        if (chosen) Palette.Ink else Palette.Paper,
        4f,
        radius = 10f,
    )
    drawSticker(measurer, text, label.copy(fill = if (chosen) Palette.Cream else Palette.Ink), bounds.center)
}

private fun DrawScope.drawDistrictChip(
    bounds: Rect,
    district: District,
    open: Boolean,
    on: Boolean,
    label: Sticker,
    measurer: TextMeasurer,
) {
    val text = Labels.Party.district(district)
    when {
        !open -> {
            inkRect(
                bounds.left,
                bounds.top,
                bounds.width,
                bounds.height,
                Palette.Paper,
                4f,
                radius = 10f,
                dashes = floatArrayOf(8f, 6f),
            )
            drawSticker(measurer, text, label.copy(fill = Palette.TraceDead, fontSize = 17f), bounds.center)
        }

        on -> {
            inkRect(bounds.left, bounds.top, bounds.width, bounds.height, districtFill(district), 5f, radius = 10f)
            drawSticker(measurer, text, label.copy(fill = districtText(district), fontSize = 17f), bounds.center)
        }

        else -> {
            inkRect(bounds.left, bounds.top, bounds.width, bounds.height, Palette.Paper, 5f, radius = 10f)
            drawSticker(measurer, text, label.copy(fill = Palette.TraceDead, fontSize = 17f), bounds.center)
        }
    }
}

private fun DrawScope.drawNotice(
    viewport: Viewport,
    idle: Long,
    text: String,
    measurer: TextMeasurer,
    type: GameType,
    centerY: Float = NOTICE_Y,
) {
    drawPartyBackdrop(viewport, idle, Palette.SchedOrange)
    drawSticker(
        measurer,
        text,
        Sticker(type.display, 56f, Palette.Cream, outline = 12f, shadow = 6f),
        Offset(640f, centerY),
    )
}

private fun DrawScope.drawKompyFigure(
    feet: Offset,
    size: Float,
    face: KompyFace,
) = posed(feet, 0f, size, size, Offset(152f, 282f)) { drawKompyFront(face) }

private fun DrawScope.drawBubble(
    measurer: TextMeasurer,
    text: String,
    sticker: Sticker,
    left: Float,
    top: Float,
    maxWidth: Float,
    tailX: Float?,
) {
    val size = measureParagraph(measurer, text, sticker, maxWidth - 48f, lineHeight = 1.2f)
    val box = Rect(left, top, left + size.width + 48f, top + size.height + 40f)
    drawRoundRect(Palette.Ink, box.topLeft + Offset(0f, 8f), box.size, CornerRadius(24f))
    inkRect(box.left, box.top, box.width, box.height, Palette.Cream, 7f, radius = 24f)
    tailX?.let { x ->
        val tail =
            Path().apply {
                moveTo(x - 18f, box.bottom - 4f)
                lineTo(x + 18f, box.bottom - 4f)
                lineTo(x - 4f, box.bottom + 34f)
                close()
            }
        inkPath(tail, Palette.Cream, 6f)
        drawRect(Palette.Cream, Offset(x - 15f, box.bottom - 9f), Size(30f, 8f))
    }
    drawRichParagraph(measurer, text, sticker, Offset(box.left + 24f, box.top + 20f), maxWidth - 48f, lineHeight = 1.2f)
}

private fun DrawScope.drawHostLobby(
    viewport: Viewport,
    idle: Long,
    lobby: ServerMessage.Lobby,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, idle, Palette.SchedOrange)
    val chip = backChipBounds(viewport)
    drawLeftText(
        measurer,
        Labels.Party.HOST_TITLE,
        Sticker(type.display, 64f, Palette.Cream, outline = 14f, shadow = 8f),
        chip.right + 18f,
        chip.center.y + 6f,
    )
    val bold = Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawRichParagraph(measurer, Labels.Party.HOST_HINT, bold, Offset(46f, 112f), 560f, lineHeight = 1.25f)
    lobby.code.forEachIndexed { index, letter ->
        val center = Offset(102f + index * 131f, 255f)
        rotate(if (index % 2 == 0) -3f else 2f, center) {
            drawRoundRect(Palette.Ink, Offset(center.x - 56f, center.y - 52f), Size(112f, 125f), CornerRadius(16f))
            inkRect(center.x - 56f, center.y - 62f, 112f, 125f, Palette.Cream, Ink.BOLD, radius = 16f)
            drawSticker(
                measurer,
                letter.toString(),
                Sticker(type.display, 76f, Palette.Ink, outline = 0f, shadow = 0f),
                center,
            )
        }
    }
    val settingsPanel = Rect(40f, 350f, 620f, 560f)
    drawRoundRect(Palette.Ink, settingsPanel.topLeft + Offset(10f, 12f), settingsPanel.size, CornerRadius(24f))
    inkRect(
        settingsPanel.left,
        settingsPanel.top,
        settingsPanel.width,
        settingsPanel.height,
        Palette.Paper,
        8f,
        radius = 24f,
    )
    listOf(Labels.Party.ROUNDS to 398f, Labels.Party.SPEED to 446f, Labels.Party.GAMES to 494f).forEach { (text, y) ->
        drawLeftText(measurer, text, bold.copy(fontSize = 20f), 64f, y)
    }
    if (lobby.unlocked.size < District.entries.size) {
        drawLeftText(
            measurer,
            Labels.Party.LOCKED_HINT,
            bold.copy(fontSize = 15f, fill = Palette.TraceDead, weight = FontWeight.Bold),
            SEGMENT_LEFT,
            532f,
        )
    }
    val panel = Rect(690f, 50f, 1240f, 560f)
    drawRoundRect(Palette.Ink, panel.topLeft + Offset(10f, 14f), panel.size, CornerRadius(28f))
    inkRect(panel.left, panel.top, panel.width, panel.height, Palette.Paper, 9f, radius = 28f)
    repeat(Party.MAX_PLAYERS) { index ->
        val slot =
            Rect(
                712f + (index % 2) * 262f,
                72f + (index / 2) * 120f,
                712f + (index % 2) * 262f + 242f,
                72f + (index / 2) * 120f + 104f,
            )
        val player = lobby.players.getOrNull(index)
        if (player == null) {
            inkRect(
                slot.left,
                slot.top,
                slot.width,
                slot.height,
                Palette.Paper,
                5f,
                radius = 20f,
                dashes = floatArrayOf(12f, 9f),
            )
            drawSticker(measurer, Labels.Party.OPEN_SLOT, bold.copy(fill = Palette.TraceDead), slot.center)
        } else {
            drawPlayerSlot(slot, player, measurer, type)
        }
    }
    drawKompyFigure(Offset(92f, 700f), 0.4f, KompyFace.Happy)
    drawBubble(measurer, PartyLines.lobbyLine(lobby.players.size), bold, 170f, 600f, 440f, tailX = null)
}

private fun DrawScope.drawPlayerSlot(
    slot: Rect,
    player: PartyPlayer,
    measurer: TextMeasurer,
    type: GameType,
) = greyedWhen(!player.connected, slot) {
    val tint = player.color.fill().copy(alpha = 0.22f)
    inkRect(slot.left, slot.top, slot.width, slot.height, Palette.Paper, 6f, radius = 20f)
    drawRoundRect(tint, slot.topLeft, slot.size, CornerRadius(20f))
    drawPartyCursor(Offset(slot.left + 20f, slot.top + 18f), 66f, player.color, face = false)
    drawLeftText(
        measurer,
        player.name,
        Sticker(type.body, 28f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        slot.left + 76f,
        slot.top + 42f,
    )
    val status =
        when {
            !player.connected -> Labels.Party.AWAY
            player.ready -> Labels.Party.READY
            else -> Labels.Party.NOT_READY
        }
    drawLeftText(
        measurer,
        status,
        Sticker(type.body, 18f, Palette.Board, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        slot.left + 76f,
        slot.top + 72f,
    )
}

private const val NAME_FONT = 34f
private const val AWAY_ALPHA = 0.45f
private const val HOST_LEFT_RETURN_MILLIS = 5_000L

private val awayPaint =
    Paint().apply {
        alpha = AWAY_ALPHA
        colorFilter = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }

private fun DrawScope.greyedWhen(
    away: Boolean,
    bounds: Rect,
    block: DrawScope.() -> Unit,
) {
    if (!away) return block()
    drawContext.canvas.saveLayer(bounds, awayPaint)
    block()
    drawContext.canvas.restore()
}

private fun hostIconFor(game: MicrogameId) =
    hostOf(
        Microgames.plans.entries
            .first { game in it.value.pool }
            .key,
    )

private fun DrawScope.drawHostRound(
    viewport: Viewport,
    view: HostView.Round,
    nowMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val start = view.start
    val play =
        Microgames.start(
            start.game,
            start.seed,
            Party.tempo(start.settings.speed, start.round),
            Party.level(start.settings.speed, start.round, start.settings.rounds),
        )
    val sinceStart = (nowMillis - view.startsAtMillis).coerceAtLeast(0)
    drawMicrogame(play, viewport, sinceStart, null, measurer, type, reduceMotion, hud = true)
    if (nowMillis >= view.startsAtMillis) {
        val left = (play.durationMillis - sinceStart).coerceAtLeast(0)
        val frame =
            FrameState(Labels.command(play), sinceStart, left.toFloat() / play.durationMillis, left, result = null)
        drawMicrogameFrame(frame, viewport, measurer, type, reduceMotion) { drawHostIcon(hostIconFor(start.game), it) }
    }
    drawRect(Palette.Ink, viewport.screen.topLeft, Size(viewport.screen.width, 96f - viewport.screen.top))
    view.players.forEachIndexed { index, player ->
        val x = 40f + index * 150f
        greyedWhen(!player.connected, Rect(x - 10f, 0f, x + 140f, 96f)) {
            drawPartyCursor(Offset(x, 22f), 52f, player.color, face = false)
            drawLeftText(
                measurer,
                player.name,
                Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                x + 44f,
                38f,
            )
            val (status, color) =
                when (view.finished[player.id]) {
                    Outcome.Won -> {
                        Labels.Party.DONE to Palette.KompyLime
                    }

                    Outcome.Lost -> {
                        Labels.Party.FAILED to Palette.GlitchPink
                    }

                    null -> {
                        (if (player.connected) Labels.Party.PLAYING else Labels.Party.AWAY_IN_ROUND) to
                            Palette.Cream
                    }
                }
            drawLeftText(
                measurer,
                status,
                Sticker(type.body, 18f, color, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                x + 44f,
                62f,
            )
        }
    }
}

private fun DrawScope.drawHostResults(
    viewport: Viewport,
    idle: Long,
    view: HostView.Results,
    nowMillis: Long,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, idle, Palette.SchedOrange)
    val results = view.results
    val bold = Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val title = Labels.Party.roundTitle(results.round + 1)
    val titleSticker = Sticker(type.display, 70f, Palette.Cream, outline = 14f, shadow = 8f)
    val titleWidth = measureSticker(measurer, title, titleSticker).width
    drawLeftText(measurer, title, titleSticker, 34f, 64f)
    val district =
        Microgames.plans.entries
            .first { results.game in it.value.pool }
            .key
    val gameName = Labels.microgame(results.game)
    val gameSticker = bold.copy(fontSize = 22f, fill = districtText(district))
    val gameWidth = measureSticker(measurer, gameName, gameSticker).width + 36f
    val pillLeft = 34f + titleWidth + 22f
    drawRoundRect(Palette.Ink, Offset(pillLeft, 40f), Size(gameWidth, 50f), CornerRadius(12f))
    inkRect(pillLeft, 34f, gameWidth, 50f, districtFill(district), 5f, radius = 12f)
    drawSticker(measurer, gameName, gameSticker, Offset(pillLeft + gameWidth / 2f, 59f))
    drawLeftText(
        measurer,
        Labels.Party.ofRounds(results.rounds),
        bold.copy(fontSize = 22f),
        pillLeft + gameWidth + 18f,
        61f,
    )
    val panel = Rect(40f, 130f, 800f, 550f)
    drawRoundRect(Palette.Ink, panel.topLeft + Offset(10f, 14f), panel.size, CornerRadius(28f))
    inkRect(panel.left, panel.top, panel.width, panel.height, Palette.Paper, 9f, radius = 28f)
    val places = Party.places(results.players)
    val step = minOf(92f, 380f / results.players.size.coerceAtLeast(1))
    val bestGain = (results.gains.maxOfOrNull { it.points } ?: 0).coerceAtLeast(1)
    val big = Sticker(type.display, if (step < 70f) 30f else 40f, Palette.Ink, outline = 0f, shadow = 0f)
    results.players.forEachIndexed { index, player ->
        val y = panel.top + 30f + step / 2f + index * step
        greyedWhen(!player.connected, Rect(panel.left, y - step / 2f, panel.right, y + step / 2f)) {
            val place = places.getValue(player.id)
            drawSticker(measurer, place.toString(), big, Offset(92f, y))
            drawPartyCursor(Offset(132f, y - 26f), 52f, player.color, face = false)
            drawLeftText(measurer, player.name, bold, 185f, y)
            val gain = results.gains.firstOrNull { it.playerId == player.id }?.points ?: 0
            val barWidth = 60f + 210f * gain / bestGain
            inkRect(320f, y - 20f, barWidth, 40f, player.color.fill(), 5f, radius = 12f)
            drawLeftText(measurer, Labels.Party.roundPoints(gain), bold.copy(fontSize = 18f), 334f, y)
            val total = Labels.Party.total(player.score)
            val totalWidth = measureSticker(measurer, total, big).width
            drawSticker(measurer, total, big, Offset(733f - totalWidth / 2f, y))
            val before = view.placesBefore[player.id]
            if (results.round > 0 && before != null && before != place) {
                val up = before > place
                val arrow =
                    Path().apply {
                        if (up) {
                            moveTo(755f, y - 6f)
                            lineTo(763f, y + 6f)
                            lineTo(747f, y + 6f)
                        } else {
                            moveTo(755f, y + 6f)
                            lineTo(763f, y - 6f)
                            lineTo(747f, y - 6f)
                        }
                        close()
                    }
                drawPath(arrow, if (up) Palette.Board else Palette.GlitchPink)
            }
        }
    }
    val failed = results.gains.none { it.outcome == Outcome.Won }
    drawKompyFigure(Offset(1065f, 560f), 0.82f, if (failed) KompyFace.Shocked else KompyFace.Cheer)
    drawBubble(measurer, view.comment, bold, 843f, 150f, 400f, tailX = 1020f)
    val seconds = ((view.nextAtMillis - nowMillis + 999) / 1000).coerceIn(1, 5).toInt()
    val countdown = if (results.last) Labels.Party.finalResults(seconds) else Labels.Party.nextRound(seconds)
    val pill = Sticker(type.display, 30f, Palette.Cream, outline = 0f, shadow = 0f)
    val width = measureSticker(measurer, countdown, pill).width + 48f
    drawRoundRect(Palette.Ink, Offset(40f, 600f), Size(width, 56f), CornerRadius(28f))
    drawSticker(measurer, countdown, pill, Offset(40f + width / 2f, 628f))
}

private fun DrawScope.drawHostPodium(
    viewport: Viewport,
    idle: Long,
    players: List<PartyPlayer>,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, idle, Palette.BitsyYellow)
    val places = Party.places(players)
    val ranked = players.sortedByDescending { it.score }
    val winner = ranked.firstOrNull()?.name.orEmpty()
    drawSticker(
        measurer,
        Labels.Party.wins(winner),
        Sticker(type.display, 96f, Palette.Cream, outline = 18f, shadow = 10f),
        Offset(640f, 78f),
    )
    val bold = Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val blocks =
        listOf(
            Rect(470f, 320f, 710f, 580f) to Palette.KompyLime,
            Rect(230f, 380f, 470f, 580f) to Palette.Case,
            Rect(710f, 440f, 950f, 580f) to Palette.SchedOrange,
        )
    ranked.take(3).forEachIndexed { index, player ->
        val (block, fill) = blocks[index]
        inkRect(block.left, block.top, block.width, block.height, fill, 9f)
        val place = places.getValue(player.id)
        drawSticker(
            measurer,
            place.toString(),
            Sticker(type.display, 96f, Palette.Ink, outline = 0f, shadow = 0f),
            Offset(
                block.center.x,
                block.top + 80f,
            ),
        )
        drawPartyCursor(Offset(block.center.x - 28f, block.top - 175f), 80f, player.color, face = false)
        drawSticker(measurer, player.name, bold, Offset(block.center.x, block.top - 66f))
        drawSticker(measurer, Labels.Party.total(player.score), bold, Offset(block.center.x, block.top - 30f))
    }
    val others = ranked.drop(3)
    if (others.isNotEmpty()) {
        val list = Rect(990f, 200f, 1240f, 220f + 60f + others.size * 44f)
        drawRoundRect(Palette.Ink, list.topLeft + Offset(10f, 12f), list.size, CornerRadius(24f))
        inkRect(list.left, list.top, list.width, list.height, Palette.Paper, 8f, radius = 24f)
        drawLeftText(
            measurer,
            Labels.Party.EVERYONE_ELSE,
            bold.copy(fontSize = 18f, fill = Palette.TraceDead),
            1014f,
            240f,
        )
        others.forEachIndexed { index, player ->
            val y = 285f + index * 44f
            drawPartyCursor(Offset(1014f, y - 18f), 32f, player.color, face = false)
            drawLeftText(
                measurer,
                Labels.Party.everyoneElse(places.getValue(player.id), player.name),
                bold.copy(fontSize = 20f),
                1054f,
                y,
            )
            val total = Labels.Party.total(player.score)
            drawSticker(
                measurer,
                total,
                bold.copy(fontSize = 20f),
                Offset(1216f - measureSticker(measurer, total, bold.copy(fontSize = 20f)).width / 2f, y),
            )
        }
    }
    drawKompyFigure(Offset(115f, 440f), 0.5f, KompyFace.Cheer)
    drawBubble(measurer, PartyLines.podiumLine(winner), bold.copy(fontSize = 20f), 30f, 150f, 260f, tailX = null)
}

@Composable
fun PartyPhoneScene(
    playerId: String,
    name: String,
    runKey: Int,
    onName: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder = viewModel(key = "party-phone-$runKey") { PartyPhoneHolder(playerId, name, Random.Default) }
    val state by holder.state.collectAsStateWithLifecycle()
    val leave = {
        holder.onLeave()
        onBack()
    }
    val hostLeft = state.view == PhoneView.HostLeft
    LaunchedEffect(hostLeft) {
        if (hostLeft) {
            delay(HOST_LEFT_RETURN_MILLIS)
            leave()
        }
    }
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var drag by remember { mutableStateOf<Drag?>(null) }
    val time by rememberSceneMillis()
    val idle = if (reduceMotion) 0L else time
    LaunchedEffect(holder) { while (true) withFrameMillis(holder::onFrame) }
    KeepScreenOn()
    BackPress(leave)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            val view = state.view
            Canvas(
                if (view is PhoneView.Playing) {
                    Modifier.fillMaxSize().sceneGestures(viewport, onGesture = holder::onGesture, onDrag = { from, at ->
                        drag =
                            at?.let { Drag(from, it) }
                    })
                } else {
                    Modifier.fillMaxSize()
                },
            ) {
                onStage(viewport) {
                    when (view) {
                        is PhoneView.Form -> {
                            drawJoinForm(viewport, idle, view, measurer, type)
                        }

                        PhoneView.Connecting -> {
                            drawNotice(viewport, idle, Labels.Party.CONNECTING, measurer, type)
                        }

                        PhoneView.Lost -> {
                            drawNotice(viewport, idle, Labels.Party.LOST, measurer, type, NOTICE_ABOVE_BUTTONS_Y)
                        }

                        PhoneView.HostLeft -> {
                            drawNotice(viewport, idle, Labels.Party.HOST_LEFT, measurer, type, NOTICE_ABOVE_BUTTONS_Y)
                        }

                        is PhoneView.Lobby -> {
                            drawPhoneCard(
                                viewport,
                                idle,
                                me(view.players, playerId),
                                Labels.Party.lobbyRounds(view.settings.rounds),
                                null,
                                measurer,
                                type,
                            )
                        }

                        is PhoneView.Playing -> {
                            drawPhoneRound(
                                viewport,
                                view,
                                me(view.players, playerId),
                                state.nowMillis,
                                drag,
                                measurer,
                                type,
                                reduceMotion,
                            )
                        }

                        is PhoneView.Results -> {
                            drawPhoneResults(viewport, view, playerId, measurer, type)
                        }

                        is PhoneView.Podium -> {
                            drawPhonePodium(viewport, idle, view.players, playerId, measurer, type)
                        }
                    }
                }
            }
            when (view) {
                is PhoneView.Form -> {
                    JoinFields(viewport, view, holder, onName, type)
                }

                is PhoneView.Lobby -> {
                    if (me(view.players, playerId)?.ready == false) {
                        StickerButton(
                            label = Labels.Party.IM_READY,
                            labelSticker = Sticker(type.display, 40f, Palette.Cream, outline = 0f, shadow = 0f),
                            fill = Palette.GlitchPink,
                            bounds = readyBounds,
                            viewport = viewport,
                            onClick = holder::onReady,
                            primary = true,
                        )
                    }
                }

                PhoneView.Lost -> {
                    StickerButton(
                        label = Labels.Party.REJOIN,
                        labelSticker = Sticker(type.display, 36f, Palette.Cream, outline = 0f, shadow = 0f),
                        fill = Palette.GlitchPink,
                        bounds = rejoinBounds,
                        viewport = viewport,
                        onClick = holder::onRejoin,
                        primary = true,
                    )
                    StickerButton(
                        label = Labels.Party.MENU,
                        labelSticker = Sticker(type.display, 36f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.Cream,
                        bounds = lostMenuBounds,
                        viewport = viewport,
                        onClick = leave,
                    )
                }

                PhoneView.HostLeft -> {
                    StickerButton(
                        label = Labels.Party.OK,
                        labelSticker = Sticker(type.display, 36f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.Cream,
                        bounds = menuBounds,
                        viewport = viewport,
                        onClick = leave,
                        primary = true,
                    )
                }

                PhoneView.Connecting, is PhoneView.Playing, is PhoneView.Results, is PhoneView.Podium -> {
                    Unit
                }
            }
            if (view is PhoneView.Form) BackChip(backChipBounds(viewport), viewport, leave)
        }
    }
}

private fun me(
    players: List<PartyPlayer>,
    playerId: String,
): PartyPlayer? = players.firstOrNull { it.id == playerId }

@Composable
private fun JoinFields(
    viewport: Viewport,
    form: PhoneView.Form,
    holder: PartyPhoneHolder,
    onName: (String) -> Unit,
    type: GameType,
) {
    val invisible = TextStyle(color = Color.Transparent, fontSize = 1.sp)
    val nameSize = with(LocalDensity.current) { (NAME_FONT * viewport.scale).toSp() }
    BasicTextField(
        value = form.code,
        onValueChange = holder::onCode,
        modifier = Modifier.stageBounds(viewport, codeRow),
        textStyle = invisible,
        cursorBrush = SolidColor(Color.Transparent),
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                capitalization = KeyboardCapitalization.Characters,
                imeAction = ImeAction.Next,
            ),
    )
    BasicTextField(
        value = form.name,
        onValueChange = {
            holder.onName(it)
            onName(it)
        },
        modifier = Modifier.stageBounds(viewport, nameField.deflate(14f)),
        textStyle =
            TextStyle(
                color = Palette.Ink,
                fontFamily = type.body,
                fontWeight = FontWeight.ExtraBold,
                fontSize = nameSize,
            ),
        cursorBrush = SolidColor(Palette.Ink),
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
    )
    CursorColor.entries.forEachIndexed { index, color ->
        val dot = Rect(100f + index * 66f, 470f, 156f + index * 66f, 526f)
        StickerTile(bounds = dot, radius = 28f, viewport = viewport, onClick = { holder.onColor(color) }) {
            inkCircle(
                dot.center.x,
                dot.center.y,
                26f,
                color.fill(),
                if (color ==
                    form.color
                ) {
                    7f
                } else {
                    4f
                },
                if (color == form.color) Palette.Cream else Palette.Ink,
            )
        }
    }
    StickerButton(
        label = Labels.Party.JOIN_BUTTON,
        labelSticker = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
        fill = Palette.KompyLime,
        bounds = joinBounds,
        viewport = viewport,
        onClick = holder::onJoin,
        primary = form.code.length == 4 && form.name.isNotBlank(),
    )
    StickerTile(bounds = diceBounds, radius = 14f, viewport = viewport, onClick = { onName(holder.onDice()) }) {
        inkRect(
            diceBounds.left,
            diceBounds.top,
            diceBounds.width,
            diceBounds.height,
            Palette.Cream,
            Ink.BOLD,
            radius = 14f,
        )
        diePips.forEach { pip -> drawCircle(Palette.Ink, 6f, diceBounds.topLeft + pip) }
    }
}

private fun DrawScope.drawJoinForm(
    viewport: Viewport,
    idle: Long,
    form: PhoneView.Form,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, idle, Palette.SchedOrange)
    val chip = backChipBounds(viewport)
    drawLeftText(
        measurer,
        Labels.Party.JOIN_TITLE,
        Sticker(type.display, 60f, Palette.Cream, outline = 12f, shadow = 6f),
        chip.right + 18f,
        chip.center.y + 6f,
    )
    repeat(4) { index ->
        val box = Rect(codeRow.left + index * 140f, codeRow.top, codeRow.left + index * 140f + 120f, codeRow.bottom)
        val letter = form.code.getOrNull(index)
        if (letter == null) {
            inkRect(
                box.left,
                box.top,
                box.width,
                box.height,
                Palette.Case,
                6f,
                radius = 16f,
                dashes = floatArrayOf(12f, 9f),
            )
        } else {
            inkRect(box.left, box.top, box.width, box.height, Palette.Cream, Ink.BOLD, radius = 16f)
            drawSticker(
                measurer,
                letter.toString(),
                Sticker(type.display, 80f, Palette.Ink, outline = 0f, shadow = 0f),
                box.center,
            )
        }
    }
    inkRect(nameField.left, nameField.top, nameField.width, nameField.height, Palette.Cream, Ink.BOLD, radius = 16f)
    if (form.name.isEmpty()) {
        drawLeftText(
            measurer,
            Labels.Party.NAME,
            Sticker(type.body, 30f, Palette.TraceDead, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            nameField.left + 18f,
            nameField.center.y,
        )
    }
    drawPartyCursor(Offset(840f, 200f), 300f, form.color, face = true)
    form.refusal?.let {
        drawLeftText(
            measurer,
            Labels.Party.refusal(it),
            Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            420f,
            joinBounds.center.y,
        )
    }
}

private fun DrawScope.drawPhoneCard(
    viewport: Viewport,
    idle: Long,
    me: PartyPlayer?,
    pill: String,
    standing: String?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.KompyLime, viewport.screen.topLeft, viewport.screen.size)
    val color = me?.color ?: CursorColor.Lime
    drawPartyCursor(Offset(40f, 90f + bob(idle, 6f, 900)), 330f, color, face = true)
    val pillSticker = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, pill, pillSticker).width + 40f
    drawRoundRect(Palette.Ink, Offset(300f, 160f), Size(width, 48f), CornerRadius(24f))
    drawSticker(measurer, pill, pillSticker, Offset(300f + width / 2f, 184f))
    drawLeftText(
        measurer,
        me?.name.orEmpty(),
        Sticker(type.display, 76f, Palette.Cream, outline = 14f, shadow = 8f),
        300f,
        270f,
    )
    drawRichParagraph(
        measurer,
        Labels.Party.EYES,
        Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(300f, 320f),
        640f,
        lineHeight = 1.25f,
    )
    if (me?.ready == true && standing == null) {
        drawLeftText(
            measurer,
            Labels.Party.READY,
            Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
            300f,
            readyBounds.center.y,
        )
    }
    standing?.let {
        drawLeftText(
            measurer,
            it,
            Sticker(type.body, 30f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            300f,
            readyBounds.center.y,
        )
    }
}

private fun DrawScope.drawPhoneRound(
    viewport: Viewport,
    view: PhoneView.Playing,
    me: PartyPlayer?,
    nowMillis: Long,
    drag: Drag?,
    measurer: TextMeasurer,
    type: GameType,
    reduceMotion: Boolean,
) {
    val play = view.play
    val sinceStart = (nowMillis - view.startsAtMillis).coerceAtLeast(0)
    drawMicrogame(play, viewport, play.elapsedMillis, drag, measurer, type, reduceMotion, hud = true)
    if (nowMillis >= view.startsAtMillis) {
        val left = (play.durationMillis - play.elapsedMillis).coerceAtLeast(0)
        val frame =
            FrameState(Labels.command(play), sinceStart, left.toFloat() / play.durationMillis, left, view.outcome)
        drawMicrogameFrame(
            frame,
            viewport,
            measurer,
            type,
            reduceMotion,
        ) { drawHostIcon(hostIconFor(view.start.game), it) }
    }
    drawRect((me?.color ?: CursorColor.Lime).fill(), viewport.screen.topLeft, Size(viewport.screen.width, 12f))
    me?.let {
        drawLeftText(
            measurer,
            Labels.Party.playerRound(it.name, view.start.round + 1),
            Sticker(type.body, 22f, Palette.Cream, outline = 6f, shadow = 0f, weight = FontWeight.ExtraBold),
            viewport.safe.left + 24f,
            44f,
        )
    }
}

private val eyeShape = svgPath("M2 15 Q22 -6 42 15 Q22 36 2 15 Z")
private const val MEDAL_WEDGES = 16
private const val MEDAL_RADIUS = 180f
private const val PORTRAIT_SCALE_LIMIT = 1.85f
private const val RESULT_CARD_WIDTH = 600f
private const val RESULT_CARD_HEIGHT = 400f

private fun DrawScope.drawPhoneResults(
    viewport: Viewport,
    view: PhoneView.Results,
    playerId: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    val screen = viewport.screen
    val results = view.results
    val me = results.players.firstOrNull { it.id == playerId }
    val color = me?.color ?: CursorColor.Lime
    val place = Party.places(results.players)[playerId] ?: results.players.size
    drawRect(Palette.SchedOrange, screen.topLeft, screen.size)
    drawDots(screen, 22f, 3f, Palette.SchedOrangeLight, Offset.Zero)
    drawRect(color.fill(), screen.topLeft, Size(screen.width, 18f - screen.top + viewport.safe.top))
    drawRect(Palette.Ink, Offset(screen.left, 18f + viewport.safe.top), Size(screen.width, 6f))
    val portrait = screen.height > screen.width
    val grow = if (portrait) minOf(PORTRAIT_SCALE_LIMIT, (screen.width - 80f) / RESULT_CARD_WIDTH) else 1f
    val pill = Sticker(type.body, 24f * grow, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawPill(
        Labels.Party.round(results.round + 1, results.rounds),
        pill,
        Offset(
            viewport.safe.left + 40f,
            viewport.safe.top + 44f,
        ),
        measurer,
    )
    val medalCenter: Offset
    val cardTopLeft: Offset
    if (portrait) {
        val height = (MEDAL_RADIUS * 2 + 80f + RESULT_CARD_HEIGHT) * grow
        val top = screen.center.y - height / 2f
        medalCenter = Offset(640f, top + MEDAL_RADIUS * grow)
        cardTopLeft = Offset(640f - RESULT_CARD_WIDTH * grow / 2f, top + (MEDAL_RADIUS * 2 + 80f) * grow)
    } else {
        medalCenter = Offset(270f, 340f)
        cardTopLeft = Offset(600f, 120f)
    }
    scale(grow, medalCenter) { drawMedal(medalCenter, Labels.Party.ordinal(place), color, measurer, type) }
    scale(grow, cardTopLeft) { drawStandingCard(cardTopLeft, view, me, place, playerId, measurer, type) }
    val eyesY = if (portrait) viewport.safe.bottom - 90f * grow else 633f
    drawEyesPill(Offset(640f, eyesY), grow, measurer, type)
}

private fun DrawScope.drawPill(
    text: String,
    sticker: Sticker,
    topLeft: Offset,
    measurer: TextMeasurer,
) {
    val size = measureSticker(measurer, text, sticker)
    val pad = Offset(sticker.fontSize * 0.9f, sticker.fontSize * 0.35f)
    val box = Size(size.width + pad.x * 2, size.height + pad.y * 2)
    drawRoundRect(Palette.Ink, topLeft, box, CornerRadius(box.height / 2f))
    drawSticker(measurer, text, sticker, topLeft + Offset(box.width / 2f, box.height / 2f))
}

private fun DrawScope.drawMedal(
    center: Offset,
    placeText: String,
    color: CursorColor,
    measurer: TextMeasurer,
    type: GameType,
) {
    rotate(-8f, center) {
        repeat(MEDAL_WEDGES) { wedge ->
            drawArc(
                if (wedge % 2 == 0) Palette.MedalLight else Palette.BitsyYellow,
                startAngle = wedge * 360f / MEDAL_WEDGES,
                sweepAngle = 360f / MEDAL_WEDGES,
                useCenter = true,
                topLeft = center - Offset(MEDAL_RADIUS, MEDAL_RADIUS),
                size = Size(MEDAL_RADIUS * 2, MEDAL_RADIUS * 2),
            )
        }
        drawCircle(Palette.Ink, MEDAL_RADIUS, center, style = Stroke(10f))
        inkCircle(center.x, center.y, 128f, Palette.BitsyYellow, 10f)
        drawSticker(measurer, placeText, Sticker(type.display, 120f, Palette.Cream, outline = 16f, shadow = 0f), center)
    }
    rotate(12f, center + Offset(150f, 160f)) { drawPartyCursor(center + Offset(110f, 110f), 117f, color, face = false) }
}

private fun DrawScope.drawStandingCard(
    topLeft: Offset,
    view: PhoneView.Results,
    me: PartyPlayer?,
    place: Int,
    playerId: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    val card = Rect(topLeft, Size(RESULT_CARD_WIDTH, RESULT_CARD_HEIGHT))
    drawRoundRect(Palette.Ink, card.topLeft + Offset(10f, 10f), card.size, CornerRadius(26f))
    inkRect(card.left, card.top, card.width, card.height, Palette.Cream, 8f, radius = 26f)
    val left = card.left + 42f
    val right = card.right - 42f
    val name = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f)
    val nameText = me?.name.orEmpty()
    val nameSize = measureSticker(measurer, nameText, name)
    val chip = Rect(left, card.top + 42f, left + nameSize.width + 32f, card.top + 42f + nameSize.height + 8f)
    inkRect(chip.left, chip.top, chip.width, chip.height, (me?.color ?: CursorColor.Lime).fill(), 5f, radius = 12f)
    drawSticker(measurer, nameText, name, chip.center)
    val change = (view.placesBefore[playerId] ?: place) - place
    if (change != 0) {
        val up = change > 0
        val tone = if (up) Palette.GainGreen else Palette.Brick
        val label = Sticker(type.body, 24f, tone, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        val arrow =
            Path().apply {
                val x = chip.right + 16f
                val y = chip.center.y
                if (up) {
                    moveTo(x, y + 7f)
                    lineTo(x + 14f, y + 7f)
                    lineTo(x + 7f, y - 6f)
                } else {
                    moveTo(x, y - 7f)
                    lineTo(x + 14f, y - 7f)
                    lineTo(x + 7f, y + 6f)
                }
                close()
            }
        drawPath(arrow, tone)
        drawLeftText(measurer, Labels.Party.placeChange(change), label, chip.right + 38f, chip.center.y)
    }
    val label = Sticker(type.body, 28f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val gain =
        view.results.gains
            .firstOrNull { it.playerId == playerId }
            ?.points ?: 0
    drawLeftText(measurer, Labels.Party.THIS_ROUND, label, left, card.top + 180f)
    drawRightText(
        Labels.Party.roundPoints(gain),
        Sticker(type.display, 64f, Palette.GainGreen, outline = 0f, shadow = 0f),
        right,
        card.top + 170f,
        measurer,
    )
    drawLine(
        Palette.DashRule,
        Offset(left, card.top + 226f),
        Offset(right, card.top + 226f),
        strokeWidth = 4f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 9f)),
    )
    drawLeftText(measurer, Labels.Party.TOTAL, label, left, card.top + 286f)
    drawRightText(
        Labels.Party.total(me?.score ?: 0),
        Sticker(type.display, 64f, Palette.Ink, outline = 0f, shadow = 0f),
        right,
        card.top + 276f,
        measurer,
    )
    Party.gap(view.results.players, playerId)?.let { gap ->
        drawLeftText(
            measurer,
            Labels.Party.gap(gap),
            Sticker(type.body, 22f, Palette.MutedBrown, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            left,
            card.top + 336f,
        )
    }
}

private fun DrawScope.drawRightText(
    text: String,
    sticker: Sticker,
    right: Float,
    centerY: Float,
    measurer: TextMeasurer,
) {
    drawSticker(measurer, text, sticker, Offset(right - measureSticker(measurer, text, sticker).width / 2f, centerY))
}

private fun DrawScope.drawEyesPill(
    center: Offset,
    grow: Float,
    measurer: TextMeasurer,
    type: GameType,
) {
    scale(grow, center) {
        val text = Sticker(type.body, 26f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        val size = measureSticker(measurer, Labels.Party.EYES_UP, text)
        val width = 30f + 44f + 14f + size.width + 30f
        val box = Rect(center.x - width / 2f, center.y - 33f, center.x + width / 2f, center.y + 33f)
        drawRoundRect(Palette.Ink, box.topLeft, box.size, CornerRadius(33f))
        translate(box.left + 30f, center.y - 15f) {
            drawPath(eyeShape, Palette.Cream)
            drawPath(eyeShape, Palette.Cream, style = Stroke(3f))
            drawCircle(Palette.Ink, 8f, Offset(22f, 15f))
        }
        drawSticker(measurer, Labels.Party.EYES_UP, text, Offset(box.left + 88f + size.width / 2f, center.y + 2f))
    }
}

private fun DrawScope.drawPhonePodium(
    viewport: Viewport,
    idle: Long,
    players: List<PartyPlayer>,
    playerId: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.BitsyYellow, viewport.screen.topLeft, viewport.screen.size)
    val me = players.firstOrNull { it.id == playerId }
    drawPartyCursor(Offset(40f, 90f + bob(idle, 6f, 900)), 330f, me?.color ?: CursorColor.Lime, face = true)
    drawLeftText(
        measurer,
        me?.name.orEmpty(),
        Sticker(type.display, 60f, Palette.Cream, outline = 12f, shadow = 6f),
        300f,
        190f,
    )
    val place = Party.places(players)[playerId] ?: players.size
    drawLeftText(
        measurer,
        Labels.Party.placed(place),
        Sticker(type.display, 76f, Palette.Ink, outline = 0f, shadow = 0f),
        300f,
        300f,
    )
    drawLeftText(
        measurer,
        Labels.Party.WAITING,
        Sticker(type.body, 28f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        300f,
        390f,
    )
}
