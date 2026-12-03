package id.harissabil.kompyouter.scenes

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.art.PAX_PORTRAIT_SIZE
import id.harissabil.kompyouter.art.YOU_CURSOR_HEIGHT
import id.harissabil.kompyouter.art.drawPaxMapBadge
import id.harissabil.kompyouter.art.drawPaxPortrait
import id.harissabil.kompyouter.art.drawYouArrow
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.progress.SaveData
import id.harissabil.kompyouter.core.story.CityMap
import id.harissabil.kompyouter.core.story.DistrictState
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.arrowKeyFocus
import id.harissabil.kompyouter.input.backKey
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.Ink
import id.harissabil.kompyouter.theme.LocalGameType
import id.harissabil.kompyouter.theme.LocalStageMouse
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.StageBox
import id.harissabil.kompyouter.theme.Sticker
import id.harissabil.kompyouter.theme.StickerButton
import id.harissabil.kompyouter.theme.StickerTile
import id.harissabil.kompyouter.theme.Viewport
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.drawStickerFrom
import id.harissabil.kompyouter.theme.inkLine
import id.harissabil.kompyouter.theme.inkOval
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.svgPath
import id.harissabil.kompyouter.theme.withStage
import kotlinx.coroutines.launch

private const val PANEL_LEFT = 880f
private const val PANEL_BORDER = 10f
private const val CONTENT_LEFT = 918f
private const val CONTENT_RIGHT = 1252f
private const val TILE_RADIUS = 18f
private const val CORRUPTED_ALPHA = 0.55f
private const val ZOOM = 1.8f

private val plaza = Offset(430f, 380f)
private val plazaSmile = svgPath("M414 392 Q430 402 446 392")
private val plazaClosedEyes = svgPath("M403 372 H417 M443 372 H457")
private val playBounds = Rect(922f, 614f, 1248f, 686f)
private val plazaBounds = Rect(350f, 330f, 510f, 434f)
private const val PLAZA_RADIUS = 22f
private val endlessBounds = Rect(922f, 542f, 1248f, 598f)
private val runRows = listOf(364f, 420f, 476f)

private class DistrictLook(
    val tile: Rect,
    val trace: List<Offset>,
    val fill: Color,
    val badge: Offset = trace.last(),
)

private val built = Microgames.plans.keys

private val corruptedSquares =
    listOf(
        Triple(Offset(30f, 12f), 22f, Palette.GlitchPink),
        Triple(Offset(90f, 46f), 16f, Palette.GlitchCyan),
        Triple(Offset(142f, 20f), 22f, Palette.GlitchPink),
        Triple(Offset(160f, 70f), 14f, Palette.GlitchCyan),
    )

private fun look(district: District): DistrictLook =
    when (district) {
        District.SiliconStreet -> {
            DistrictLook(
                Rect(96f, 96f, 286f, 206f),
                listOf(plaza, Offset(430f, 300f), Offset(190f, 300f), Offset(190f, 206f)),
                Palette.BitsyYellow,
                badge = Offset(290f, 300f),
            )
        }

        District.OsDiner -> {
            DistrictLook(
                Rect(596f, 76f, 786f, 186f),
                listOf(plaza, Offset(430f, 300f), Offset(690f, 300f), Offset(690f, 186f)),
                Palette.SchedOrange,
                badge = Offset(650f, 300f),
            )
        }

        District.NetworkDocks -> {
            DistrictLook(
                Rect(76f, 590f, 276f, 694f),
                listOf(plaza, Offset(300f, 380f), Offset(300f, 560f), Offset(200f, 560f), Offset(200f, 590f)),
                Palette.PaxBlue,
                badge = Offset(300f, 480f),
            )
        }

        District.MemoryLane -> {
            DistrictLook(
                Rect(610f, 450f, 800f, 554f),
                listOf(plaza, Offset(700f, 380f), Offset(700f, 450f)),
                Palette.GaryPurple,
                badge = Offset(560f, 380f),
            )
        }

        District.CodeLibrary -> {
            DistrictLook(
                Rect(520f, 620f, 720f, 710f),
                listOf(plaza, Offset(430f, 610f), Offset(620f, 610f), Offset(620f, 620f)),
                Palette.InterTeal,
                badge = Offset(430f, 540f),
            )
        }
    }

@Composable
fun MapScene(
    onPlay: (District, RunMode, Color) -> Unit,
    onKernel: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StageBox(modifier) { viewport -> MapSceneContent(viewport, onPlay, onKernel, onBack) }
}

@Composable
private fun MapSceneContent(
    viewport: Viewport,
    onPlay: (District, RunMode, Color) -> Unit,
    onKernel: () -> Unit,
    onBack: () -> Unit,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val save by LocalGameSave.current.data
        .collectAsState()
    val holder =
        remember {
            MapHolder(
                District.entries.firstOrNull { CityMap.state(it, save, built) == DistrictState.Open }
                    ?: District.entries.first { CityMap.state(it, save, built) != DistrictState.Corrupted },
            )
        }
    val state by holder.state.collectAsState()
    val playFocus = remember { FocusRequester() }
    val zoom = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var timeMillis by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        playFocus.requestFocus()
        val origin = withFrameMillis { it }
        while (true) withFrameMillis { timeMillis = it - origin }
    }
    val idleMillis = if (reduceMotion) 0L else timeMillis
    val host = hostOf(state.selected)
    val open = District.entries.filter { CityMap.state(it, save, built) == DistrictState.Open }
    val play = { mode: RunMode ->
        if (!zoom.isRunning) {
            scope.launch {
                if (!reduceMotion) {
                    zoom.animateTo(
                        1f,
                        tween(Motion.DISTRICT_ZOOM_MILLIS, easing = FastOutLinearInEasing),
                    )
                }
                onPlay(state.selected, mode, host.colors.back)
            }
        }
    }
    val zoomCenter = look(state.selected).tile.center
    val mouse = LocalStageMouse.current
    Box(
        Modifier
            .fillMaxSize()
            .backKey(onBack)
            .arrowKeyFocus()
            .drawWithContent {
                drawContent()
                if (mouse == null) {
                    withStage(viewport) {
                        open.firstOrNull()?.let { district ->
                            val badge = look(district).badge
                            drawYouArrow(
                                Offset(
                                    badge.x + 32f,
                                    badge.y - 44f + bob(idleMillis, Motion.BOB_UNITS, Motion.BOB_PERIOD_MILLIS),
                                ),
                                YOU_CURSOR_HEIGHT,
                                tiltDegrees = -14f,
                            )
                        }
                    }
                }
            },
    ) {
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                val scale = 1f + (ZOOM - 1f) * zoom.value
                scaleX = scale
                scaleY = scale
                transformOrigin =
                    TransformOrigin(
                        (viewport.offset.x + zoomCenter.x * viewport.scale) / size.width,
                        (viewport.offset.y + zoomCenter.y * viewport.scale) / size.height,
                    )
            },
        ) {
            Canvas(Modifier.fillMaxSize()) { drawCity(viewport, save, idleMillis) }
            District.entries.forEach { district ->
                val districtState = CityMap.state(district, save, built)
                val tile = look(district).tile
                StickerTile(
                    bounds = tile,
                    radius = TILE_RADIUS,
                    viewport = viewport,
                    onClick = {
                        if (districtState ==
                            DistrictState.Corrupted
                        ) {
                            holder.onCorruptedTap()
                        } else {
                            holder.onSelect(district)
                        }
                    },
                    locked = districtState == DistrictState.Corrupted,
                ) {
                    drawDistrictTile(district, districtState, measurer, type)
                }
            }
            if (District.entries.all(save::cleared)) {
                StickerTile(
                    bounds = plazaBounds,
                    radius = PLAZA_RADIUS,
                    viewport = viewport,
                    onClick = onKernel,
                    primary = true,
                ) {
                    drawPlaza(idleMillis, Palette.GlitchPink)
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                withStage(viewport) {
                    open.forEach { district ->
                        val badge = look(district).badge
                        drawHostBadge(hostOf(district), badge, measurer, type)
                        if (district !in save.hostsMet) {
                            drawNewPill(measurer, type, badge)
                        }
                    }
                }
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            withStage(viewport) {
                drawHeader(measurer, type, save, backChipBounds(viewport))
                drawPanel(viewport, measurer, type, save, state, host, idleMillis)
            }
        }
        BackChip(backChipBounds(viewport), viewport, onBack)
        StickerButton(
            label = Labels.Map.PLAY,
            labelSticker = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
            fill = Palette.KompyLime,
            bounds = playBounds,
            viewport = viewport,
            onClick = { play(RunMode.Story) },
            primary = true,
            focusRequester = playFocus,
        )
        if (save.cleared(state.selected)) {
            StickerButton(
                label = Labels.Map.ENDLESS,
                labelSticker = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.Cream,
                bounds = endlessBounds,
                viewport = viewport,
                onClick = { play(RunMode.Endless) },
            )
        }
    }
}

private fun DrawScope.drawCity(
    viewport: Viewport,
    save: SaveData,
    idleMillis: Long,
) {
    val screen = viewport.screen
    val drift = Motion.DOT_DRIFT_PER_SECOND * idleMillis / 1000f
    onStage(viewport) {
        drawRect(Palette.Board, screen.topLeft, screen.size)
        drawDots(screen, 22f, 2.5f, Palette.BoardDot, Offset(drift, drift / 2))
        District.entries.forEach { district -> inkLine(tracePath(look(district).trace), 30f, Palette.BoardTrace) }
        District.entries.forEach { district ->
            val path = tracePath(look(district).trace)
            when (CityMap.state(district, save, built)) {
                DistrictState.Cleared, DistrictState.Open -> inkLine(path, 14f, Palette.Copper)
                DistrictState.Corrupted -> inkLine(path, 14f, Palette.TraceDead, dashes = floatArrayOf(16f, 14f + 14f))
            }
        }
        if (!District.entries.all(save::cleared)) drawPlaza(idleMillis, Palette.Case)
    }
}

private fun tracePath(points: List<Offset>): Path =
    Path().apply {
        moveTo(points.first().x, points.first().y)
        points.drop(1).forEach { lineTo(it.x, it.y) }
    }

private fun DrawScope.drawPlaza(
    idleMillis: Long,
    case: Color,
) {
    inkRect(
        plazaBounds.left,
        plazaBounds.top,
        plazaBounds.width,
        plazaBounds.height,
        case,
        Ink.BOLD,
        radius = PLAZA_RADIUS,
    )
    inkRect(368f, 344f, 124f, 66f, Palette.KompyLime, 7f, radius = 12f)
    if (idleMillis > 0 && blinking(idleMillis, seed = 3)) {
        inkLine(plazaClosedEyes, Ink.REGULAR)
    } else {
        inkOval(410f, 372f, 7f, 10f, Palette.Ink)
        inkOval(450f, 372f, 7f, 10f, Palette.Ink)
    }
    inkLine(plazaSmile, Ink.REGULAR)
}

private fun DrawScope.drawDistrictTile(
    district: District,
    state: DistrictState,
    measurer: TextMeasurer,
    type: GameType,
) {
    val tile = look(district).tile
    inkRect(tile.left, tile.top, tile.width, tile.height, look(district).fill, Ink.BOLD, radius = TILE_RADIUS)
    val labelColor =
        when (state) {
            DistrictState.Corrupted -> {
                drawRoundRect(Palette.Ink, tile.topLeft, tile.size, CornerRadius(TILE_RADIUS), alpha = CORRUPTED_ALPHA)
                corruptedSquares.forEach { (offset, size, color) ->
                    drawRect(color, tile.topLeft + offset, Size(size, size))
                }
                Palette.Cream
            }

            DistrictState.Cleared, DistrictState.Open -> {
                Palette.Ink
            }
        }
    val name = Sticker(type.display, 26f, labelColor, outline = 0f, shadow = 0f)
    val status = Sticker(type.body, 18f, labelColor, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    drawSticker(measurer, Labels.district(district), name, Offset(tile.center.x, tile.top + tile.height * 0.32f))
    val statusText =
        when (state) {
            DistrictState.Cleared -> Labels.Map.CLEARED
            DistrictState.Corrupted -> Labels.Map.CORRUPTED
            DistrictState.Open -> null
        }
    if (statusText !=
        null
    ) {
        drawSticker(measurer, statusText, status, Offset(tile.center.x, tile.top + tile.height * 0.68f))
    }
}

private fun DrawScope.drawNewPill(
    measurer: TextMeasurer,
    type: GameType,
    badge: Offset,
) {
    val pill = Rect(badge.x - 34f, badge.y - 74f, badge.x + 34f, badge.y - 44f)
    rotate(-8f, pill.center) {
        inkRect(pill.left, pill.top, pill.width, pill.height, Palette.GlitchPink, 5f, radius = pill.height / 2)
        drawSticker(
            measurer,
            Labels.Map.NEW,
            Sticker(type.display, 20f, Palette.White, outline = 0f, shadow = 0f),
            pill.center,
        )
    }
}

private fun DrawScope.drawHeader(
    measurer: TextMeasurer,
    type: GameType,
    save: SaveData,
    chip: Rect,
) {
    val left = chip.right + 18f
    val title = Sticker(type.display, 50f, Palette.Cream, outline = 12f, shadow = 6f)
    val titleSize = measureSticker(measurer, Labels.Map.TITLE, title)
    val centerY = chip.center.y
    drawStickerFrom(measurer, Labels.Map.TITLE, title, Offset(left, centerY - titleSize.height / 2))
    val count = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val text = CityMap.backOnline(save)
    val textSize = measureSticker(measurer, text, count)
    val pill = Size(textSize.width + 28f, textSize.height + 16f)
    val pillLeft = left + titleSize.width + 12f
    drawRoundRect(Palette.Ink, Offset(pillLeft, centerY - pill.height / 2), pill, CornerRadius(pill.height / 2))
    drawSticker(measurer, text, count, Offset(pillLeft + pill.width / 2, centerY))
}

private fun DrawScope.drawPanel(
    viewport: Viewport,
    measurer: TextMeasurer,
    type: GameType,
    save: SaveData,
    state: MapState,
    host: Host,
    idleMillis: Long,
) {
    val screen = viewport.screen
    drawRect(host.colors.back, Offset(PANEL_LEFT, screen.top), Size(screen.right - PANEL_LEFT, screen.height))
    drawRect(Palette.Ink, Offset(PANEL_LEFT, screen.top), Size(PANEL_BORDER, screen.height))
    drawHostPortrait(host, Offset(CONTENT_LEFT, 30f), idleMillis > 0 && blinking(idleMillis, seed = 4), measurer, type)
    drawDistrictName(measurer, type, Labels.district(state.selected), CityMap.hostedBy(state.selected))
    inkRect(CONTENT_LEFT + 3f, 165f, CONTENT_RIGHT - CONTENT_LEFT - 6f, 142f, Palette.Cream, Ink.REGULAR, radius = 19f)
    val line = if (state.corruptedTapped) CityMap.CORRUPTED_TAPPED else CityMap.kompyLine(save)
    drawParagraph(
        measurer,
        line,
        Sticker(type.body, 21f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
        Offset(CONTENT_LEFT + 24f, 178f),
        width = CONTENT_RIGHT - CONTENT_LEFT - 48f,
        lineHeight = 1.3f,
    )
    drawStickerFrom(
        measurer,
        Labels.Map.BEST_RUNS,
        Sticker(type.display, 24f, Palette.Ink, outline = 0f, shadow = 0f),
        Offset(CONTENT_LEFT, 330f),
    )
    val runs = save.districts[state.selected]?.bestRuns.orEmpty()
    val place = Sticker(type.body, 20f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val score = Sticker(type.display, 26f, Palette.Cream, outline = 0f, shadow = 0f)
    runRows.forEachIndexed { index, top ->
        val row = Rect(CONTENT_LEFT, top, CONTENT_RIGHT, top + 48f)
        drawRoundRect(if (index == 0) Palette.Ink else host.colors.backDeep, row.topLeft, row.size, CornerRadius(14f))
        val placeSize = measureSticker(measurer, Labels.Map.places[index], place)
        drawSticker(
            measurer,
            Labels.Map.places[index],
            place,
            Offset(row.left + 16f + placeSize.width / 2, row.center.y),
        )
        val value = runs.getOrNull(index)?.toString() ?: Labels.Map.NO_RUN
        val valueSize = measureSticker(measurer, value, score)
        drawSticker(measurer, value, score, Offset(row.right - 16f - valueSize.width / 2, row.center.y))
    }
}

private fun DrawScope.drawDistrictName(
    measurer: TextMeasurer,
    type: GameType,
    name: String,
    hostedBy: String,
) {
    val left = CONTENT_LEFT + PAX_PORTRAIT_SIZE + 16f
    val width = CONTENT_RIGHT - left
    val title = Sticker(type.display, 40f, Palette.White, outline = 9f, shadow = 0f)
    val lines = if (measureSticker(measurer, name, title).width > width) name.split(" ") else listOf(name)
    val hosted = Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val hostedHeight = measureSticker(measurer, hostedBy, hosted).height
    val total = lines.size * 40f + 2f + hostedHeight
    var top = 82f - total / 2
    lines.forEach { line ->
        drawStickerFrom(measurer, line, title, Offset(left, top))
        top += 40f
    }
    drawStickerFrom(measurer, hostedBy, hosted, Offset(left, top + 2f))
}
