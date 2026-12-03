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
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Outcome
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.party.CursorColor
import id.harissabil.kompyouter.core.party.Party
import id.harissabil.kompyouter.core.party.PartyPlayer
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.input.sceneGestures
import id.harissabil.kompyouter.microgames.Drag
import id.harissabil.kompyouter.microgames.FrameState
import id.harissabil.kompyouter.microgames.drawMicrogame
import id.harissabil.kompyouter.microgames.drawMicrogameFrame
import id.harissabil.kompyouter.scenes.BackChip
import id.harissabil.kompyouter.scenes.backChipBounds
import id.harissabil.kompyouter.scenes.drawHostIcon
import id.harissabil.kompyouter.scenes.hostOf
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkCircle
import id.harissabil.kompyouter.theme.inkPath
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.stageBounds
import id.harissabil.kompyouter.theme.svgPath

private val cursorShape = svgPath("M0 0 L0 220 L54 172 L92 254 L136 234 L98 154 L170 154 Z")
private val cursorEyes = svgPath("M44 92 L44 104 M78 108 L78 120")
private val cursorSmile = svgPath("M40 140 Q60 156 84 146")
private val choiceHost = Rect(120f, 190f, 610f, 560f)
private val choiceJoin = Rect(670f, 190f, 1160f, 560f)
private val startBounds = Rect(1046f, 600f, 1246f, 680f)
private val codeRow = Rect(100f, 200f, 640f, 330f)
private val nameField = Rect(100f, 370f, 640f, 440f)
private val joinBounds = Rect(100f, 590f, 380f, 666f)
private val readyBounds = Rect(300f, 468f, 640f, 548f)
private val menuBounds = Rect(500f, 430f, 780f, 506f)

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
    fill: Color,
) {
    drawRect(fill, viewport.screen.topLeft, viewport.screen.size)
    drawDots(viewport.screen, 22f, 2.5f, Palette.Ink.copy(alpha = 0.08f), Offset.Zero)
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
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawPartyBackdrop(viewport, Palette.SchedOrange)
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
            listOf(
                Triple(choiceHost, Labels.Party.BIG_SCREEN to Labels.Party.BIG_SCREEN_LINE, onHost),
                Triple(choiceJoin, Labels.Party.JOIN to Labels.Party.JOIN_LINE, onJoin),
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
    districts: List<District>,
    runKey: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val holder = viewModel(key = "party-host-$runKey") { PartyHostHolder(districts) }
    val state by holder.state.collectAsStateWithLifecycle()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    LaunchedEffect(holder) { while (true) withFrameMillis(holder::onFrame) }
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    when (val view = state.view) {
                        HostView.Connecting -> {
                            drawNotice(viewport, Labels.Party.CONNECTING, measurer, type)
                        }

                        HostView.Lost -> {
                            drawNotice(viewport, Labels.Party.LOST, measurer, type)
                        }

                        is HostView.Lobby -> {
                            drawHostLobby(viewport, view, districts.size, measurer, type)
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
                            drawHostResults(viewport, view, measurer, type)
                        }
                    }
                }
            }
            val view = state.view
            if (view is HostView.Lobby) {
                StickerButton(
                    label = Labels.Party.START,
                    labelSticker = Sticker(type.display, 44f, Palette.Ink, outline = 0f, shadow = 0f),
                    fill = Palette.KompyLime,
                    bounds = startBounds,
                    viewport = viewport,
                    onClick = holder::onStart,
                    primary = view.lobby.players.any { it.connected },
                )
            }
            if (view is HostView.Lobby || view == HostView.Lost) BackChip(backChipBounds(viewport), viewport, onBack)
        }
    }
}

private fun DrawScope.drawNotice(
    viewport: Viewport,
    text: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, Palette.SchedOrange)
    drawSticker(
        measurer,
        text,
        Sticker(type.display, 56f, Palette.Cream, outline = 12f, shadow = 6f),
        Offset(640f, 340f),
    )
}

private fun DrawScope.drawHostLobby(
    viewport: Viewport,
    view: HostView.Lobby,
    districtCount: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, Palette.SchedOrange)
    val chip = backChipBounds(viewport)
    drawLeftText(
        measurer,
        Labels.Party.HOST_TITLE,
        Sticker(type.display, 70f, Palette.Cream, outline = 14f, shadow = 8f),
        chip.right + 18f,
        70f,
    )
    drawRichParagraph(
        measurer,
        Labels.Party.HOST_HINT,
        Sticker(type.body, 24f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(48f, 140f),
        540f,
        lineHeight = 1.25f,
    )
    view.lobby.code.forEachIndexed { index, letter ->
        val center = Offset(108f + index * 135f, 290f)
        rotate(if (index % 2 == 0) -3f else 2f, center) {
            drawRoundRect(Palette.Ink, Offset(center.x - 60f, center.y - 62f), Size(120f, 140f), CornerRadius(16f))
            inkRect(center.x - 60f, center.y - 72f, 120f, 140f, Palette.Cream, Ink.BOLD, radius = 16f)
            drawSticker(
                measurer,
                letter.toString(),
                Sticker(type.display, 84f, Palette.Ink, outline = 0f, shadow = 0f),
                center,
            )
        }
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
        val player = view.lobby.players.getOrNull(index)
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
            drawSticker(
                measurer,
                Labels.Party.OPEN_SLOT,
                Sticker(type.body, 22f, Palette.TraceDead, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                slot.center,
            )
        } else {
            drawPlayerSlot(slot, player, measurer, type)
        }
    }
    val pill = Labels.Party.rounds(view.lobby.rounds, districtCount)
    val pillSticker = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, pill, pillSticker).width + 40f
    drawRoundRect(Palette.Ink, Offset(680f, 614f), Size(width, 50f), CornerRadius(25f))
    drawSticker(measurer, pill, pillSticker, Offset(680f + width / 2f, 639f))
}

private fun DrawScope.drawPlayerSlot(
    slot: Rect,
    player: PartyPlayer,
    measurer: TextMeasurer,
    type: GameType,
) {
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
    val status = if (player.ready) Labels.Party.READY else Labels.Party.NOT_READY
    drawLeftText(
        measurer,
        status,
        Sticker(type.body, 18f, Palette.Board, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        slot.left + 76f,
        slot.top + 72f,
    )
}

private const val NAME_FONT = 34f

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
            Party.tempo(start.round),
            Party.level(start.round, start.rounds),
        )
    val sinceStart = (nowMillis - view.startsAtMillis).coerceAtLeast(0)
    drawMicrogame(play, viewport, sinceStart, null, measurer, type, reduceMotion)
    val left = (play.durationMillis - sinceStart).coerceAtLeast(0)
    val frame = FrameState(Labels.command(play), sinceStart, left.toFloat() / play.durationMillis, left, result = null)
    drawMicrogameFrame(frame, viewport, measurer, type, reduceMotion) { drawHostIcon(hostIconFor(start.game), it) }
    drawRect(Palette.Ink, viewport.screen.topLeft, Size(viewport.screen.width, 96f - viewport.screen.top))
    view.players.forEachIndexed { index, player ->
        val x = 40f + index * 150f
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
                Outcome.Won -> Labels.Party.DONE to Palette.KompyLime
                Outcome.Lost -> Labels.Party.FAILED to Palette.GlitchPink
                null -> Labels.Party.PLAYING to Palette.Cream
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

private fun DrawScope.drawHostResults(
    viewport: Viewport,
    view: HostView.Results,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, Palette.SchedOrange)
    val results = view.results
    drawLeftText(
        measurer,
        Labels.Party.roundTitle(results.round + 1),
        Sticker(type.display, 70f, Palette.Cream, outline = 14f, shadow = 8f),
        60f,
        80f,
    )
    val best = (results.gains.maxOfOrNull { it.points } ?: 0).coerceAtLeast(1)
    results.gains.forEachIndexed { index, gain ->
        val player = results.players.first { it.id == gain.playerId }
        val width = 220f + 440f * gain.points / best
        val top = 150f + index * 66f
        inkRect(60f, top, width, 52f, player.color.fill(), 6f, radius = 12f)
        drawLeftText(
            measurer,
            Labels.Party.gain(player.name, gain.points),
            Sticker(type.body, 26f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
            80f,
            top + 27f,
        )
    }
    val bubble = Rect(820f, 190f, 1220f, 420f)
    drawRoundRect(Palette.Ink, bubble.topLeft + Offset(0f, 10f), bubble.size, CornerRadius(26f))
    inkRect(bubble.left, bubble.top, bubble.width, bubble.height, Palette.Cream, 7f, radius = 26f)
    drawRichParagraph(
        measurer,
        view.comment,
        Sticker(type.body, 28f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(bubble.left + 28f, bubble.top + 26f),
        bubble.width - 56f,
        lineHeight = 1.2f,
    )
    inkRect(940f, 450f, 150f, 120f, Palette.Case, Ink.BOLD, radius = 20f)
    inkRect(958f, 466f, 114f, 76f, Palette.KompyLime, 6f, radius = 12f)
    inkCircle(996f, 498f, 7f, Palette.Ink, 0f)
    inkCircle(1034f, 498f, 7f, Palette.Ink, 0f)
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
    val holder = viewModel(key = "party-phone-$runKey") { PartyPhoneHolder(playerId, name) }
    val state by holder.state.collectAsStateWithLifecycle()
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    var drag by remember { mutableStateOf<Drag?>(null) }
    LaunchedEffect(holder) { while (true) withFrameMillis(holder::onFrame) }
    BackPress(onBack)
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
                            drawJoinForm(viewport, view, measurer, type)
                        }

                        PhoneView.Connecting -> {
                            drawNotice(viewport, Labels.Party.CONNECTING, measurer, type)
                        }

                        PhoneView.Lost -> {
                            drawNotice(viewport, Labels.Party.LOST, measurer, type)
                        }

                        PhoneView.HostLeft -> {
                            drawNotice(viewport, Labels.Party.HOST_LEFT, measurer, type)
                        }

                        is PhoneView.Lobby -> {
                            drawPhoneCard(
                                viewport,
                                me(view.players, playerId),
                                Labels.Party.lobbyRounds(view.rounds),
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

                PhoneView.Lost, PhoneView.HostLeft -> {
                    StickerButton(
                        label = Labels.Party.MENU,
                        labelSticker = Sticker(type.display, 36f, Palette.Ink, outline = 0f, shadow = 0f),
                        fill = Palette.Cream,
                        bounds = menuBounds,
                        viewport = viewport,
                        onClick = onBack,
                    )
                }

                PhoneView.Connecting, is PhoneView.Playing, is PhoneView.Results -> {
                    Unit
                }
            }
            if (view is PhoneView.Form) BackChip(backChipBounds(viewport), viewport, onBack)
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
}

private fun DrawScope.drawJoinForm(
    viewport: Viewport,
    form: PhoneView.Form,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawPartyBackdrop(viewport, Palette.SchedOrange)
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
    me: PartyPlayer?,
    pill: String,
    standing: String?,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRect(Palette.KompyLime, viewport.screen.topLeft, viewport.screen.size)
    val color = me?.color ?: CursorColor.Lime
    drawPartyCursor(Offset(40f, 90f), 330f, color, face = true)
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
    drawMicrogame(play, viewport, play.elapsedMillis, drag, measurer, type, reduceMotion)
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

private fun DrawScope.drawPhoneResults(
    viewport: Viewport,
    view: PhoneView.Results,
    playerId: String,
    measurer: TextMeasurer,
    type: GameType,
) {
    val results = view.results
    val ranked = results.players.sortedByDescending { it.score }
    val me = results.players.firstOrNull { it.id == playerId }
    val place = ranked.indexOfFirst { it.id == playerId } + 1
    val standing = me?.let { Labels.Party.standing(place, it.score) }
    drawPhoneCard(viewport, me, Labels.Party.round(results.round + 1, results.rounds), standing, measurer, type)
}
