package id.harissabil.kompyouter.scenes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import id.harissabil.kompyouter.core.game.Arcade
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.Tempo
import id.harissabil.kompyouter.core.kompydex.Cards
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.progress.SaveData
import id.harissabil.kompyouter.core.story.Labels
import id.harissabil.kompyouter.input.BackPress
import id.harissabil.kompyouter.microgames.drawMicrogame
import id.harissabil.kompyouter.progress.LocalGameSave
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
import id.harissabil.kompyouter.theme.blinking
import id.harissabil.kompyouter.theme.bob
import id.harissabil.kompyouter.theme.drawDots
import id.harissabil.kompyouter.theme.drawRichParagraph
import id.harissabil.kompyouter.theme.drawSticker
import id.harissabil.kompyouter.theme.inkRect
import id.harissabil.kompyouter.theme.measureSticker
import id.harissabil.kompyouter.theme.onStage
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.rememberSceneMillis

private const val TILE_LEFT = 180f
private const val TILE_TOP = 120f
private const val TILE_WIDTH = 186f
private const val TILE_HEIGHT = 92f
private const val TILE_STEP_X = 204f
private const val TILE_STEP_Y = 112f
private val thumbnail = Rect(40f, 130f, 640f, 530f)
private val detailCard = Rect(690f, 130f, 1240f, 530f)
private val detailPlay = Rect(690f, 590f, 990f, 670f)
private val againBounds = Rect(380f, 610f, 620f, 686f)
private val galleryBounds = Rect(660f, 610f, 900f, 686f)

private fun DrawScope.drawArcadeBackdrop(
    viewport: Viewport,
    idle: Long,
    fill: Color,
) {
    val drift = Motion.DOT_DRIFT_PER_SECOND * idle / 1000f
    drawRect(fill, viewport.screen.topLeft, viewport.screen.size)
    drawDots(viewport.screen, 22f, 2.5f, Palette.Ink.copy(alpha = 0.08f), Offset(drift, drift / 2))
}

private fun DrawScope.drawHeader(
    viewport: Viewport,
    pill: String,
    pillFill: Color,
    pillText: Color,
    measurer: TextMeasurer,
    type: GameType,
) {
    val chip = backChipBounds(viewport)
    val title = Sticker(type.display, 50f, Palette.Cream, outline = 12f, shadow = 6f)
    val titleWidth = measureSticker(measurer, Labels.Menu.ARCADE, title).width
    drawSticker(measurer, Labels.Menu.ARCADE, title, Offset(chip.right + 18f + titleWidth / 2f, chip.center.y))
    val pillSticker = Sticker(type.body, 20f, pillText, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val width = measureSticker(measurer, pill, pillSticker).width + 32f
    val left = chip.right + 18f + titleWidth + 22f
    drawRoundRect(pillFill, Offset(left, chip.center.y - 18f), Size(width, 36f), CornerRadius(18f))
    drawSticker(measurer, pill, pillSticker, Offset(left + width / 2f, chip.center.y))
}

@Composable
fun ArcadeGalleryScene(
    onPick: (MicrogameId) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val save by LocalGameSave.current.data.collectAsState()
    val time by rememberSceneMillis()
    val idle = if (rememberReduceMotion()) 0L else time
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawArcadeBackdrop(viewport, idle, Palette.BitsyYellow)
                    val open =
                        Labels.Arcade.open(
                            Arcade.openCount(save),
                            Arcade.tiles.values
                                .flatten()
                                .size,
                        )
                    drawHeader(viewport, open, Palette.Ink, Palette.Cream, measurer, type)
                    District.entries.forEachIndexed { row, district ->
                        val chip =
                            Rect(
                                40f,
                                TILE_TOP + row * TILE_STEP_Y + 24f,
                                160f,
                                TILE_TOP + row * TILE_STEP_Y + 70f,
                            )
                        inkRect(chip.left, chip.top, chip.width, chip.height, districtFill(district), 6f, radius = 12f)
                        drawSticker(
                            measurer,
                            Labels.Party.district(district),
                            Sticker(
                                type.body,
                                20f,
                                districtText(district),
                                outline = 0f,
                                shadow = 0f,
                                weight = FontWeight.ExtraBold,
                            ),
                            chip.center,
                        )
                    }
                }
            }
            BackChip(backChipBounds(viewport), viewport, onBack)
            Arcade.tiles.entries.forEachIndexed { row, (district, games) ->
                games.forEachIndexed { column, game ->
                    val bounds = tileBounds(row, column)
                    val open = Arcade.open(game, save)
                    StickerTile(
                        bounds = bounds,
                        radius = 16f,
                        viewport = viewport,
                        onClick = { onPick(game) },
                        locked = !open,
                    ) {
                        drawArcadeTile(bounds, district, game, open, save, measurer, type)
                    }
                }
            }
        }
    }
}

private fun tileBounds(
    row: Int,
    column: Int,
): Rect {
    val left = TILE_LEFT + column * TILE_STEP_X
    val top = TILE_TOP + row * TILE_STEP_Y
    return Rect(left, top, left + TILE_WIDTH, top + TILE_HEIGHT)
}

private fun DrawScope.drawArcadeTile(
    bounds: Rect,
    district: District,
    game: MicrogameId,
    open: Boolean,
    save: SaveData,
    measurer: TextMeasurer,
    type: GameType,
) {
    if (!open) {
        inkRect(
            bounds.left,
            bounds.top,
            bounds.width,
            bounds.height,
            Palette.Case,
            6f,
            radius = 16f,
            dashes = floatArrayOf(12f, 9f),
        )
        drawSticker(
            measurer,
            Labels.Art.QUESTION,
            Sticker(type.display, 48f, Palette.TraceDead, outline = 0f, shadow = 0f),
            bounds.center,
        )
        return
    }
    val boss = game in Microgames.bosses
    val fill = if (boss) Palette.GlitchPink else districtFill(district)
    val ink = if (boss) Palette.Cream else districtText(district)
    inkRect(bounds.left, bounds.top, bounds.width, bounds.height, fill, 7f, radius = 16f)
    val name = Sticker(type.body, 20f, ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    val label = Labels.microgame(game)
    val nameWidth = measureSticker(measurer, label, name).width
    drawSticker(measurer, label, name, Offset(bounds.left + 14f + nameWidth / 2f, bounds.bottom - 22f))
    val best = Arcade.best(game, save).toString()
    val score = Sticker(type.display, 34f, ink, outline = 0f, shadow = 0f)
    drawSticker(
        measurer,
        best,
        score,
        Offset(
            bounds.right - 16f - measureSticker(measurer, best, score).width / 2f,
            bounds.top + 26f,
        ),
    )
    if (boss) {
        val tag = Rect(bounds.left + 12f, bounds.top + 10f, bounds.left + 66f, bounds.top + 36f)
        drawRoundRect(Palette.Ink, tag.topLeft, tag.size, CornerRadius(8f))
        drawSticker(
            measurer,
            Labels.Stage.BOSS_TAG,
            Sticker(type.display, 18f, Palette.Cream, outline = 0f, shadow = 0f),
            tag.center,
        )
    }
}

@Composable
fun ArcadeDetailScene(
    game: MicrogameId,
    onPlay: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val save by LocalGameSave.current.data.collectAsState()
    val district = Microgames.districtOf(game)
    val preview = Microgames.start(game, PREVIEW_SEED, Tempo.Slowest, Level.One)
    val time by rememberSceneMillis()
    val idle = if (reduceMotion) 0L else time
    BackPress(onBack)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    drawArcadeBackdrop(viewport, idle, Palette.BitsyYellow)
                    drawHeader(
                        viewport,
                        Labels.district(district),
                        districtFill(district),
                        districtText(district),
                        measurer,
                        type,
                    )
                    drawRoundRect(Palette.Ink, thumbnail.topLeft + Offset(10f, 12f), thumbnail.size, CornerRadius(26f))
                    clipPath(Path().apply { addRoundRect(RoundRect(thumbnail, CornerRadius(26f))) }) {
                        translate(thumbnail.left + (thumbnail.width - 1280f * THUMB_SCALE) / 2f, thumbnail.top) {
                            scale(THUMB_SCALE, Offset.Zero) {
                                val stage = Rect(0f, 0f, 1280f, 720f)
                                drawMicrogame(
                                    preview,
                                    Viewport(1f, Offset.Zero, stage, stage),
                                    0L,
                                    null,
                                    measurer,
                                    type,
                                    reduceMotion,
                                    hud = false,
                                )
                            }
                        }
                    }
                    inkRect(
                        thumbnail.left,
                        thumbnail.top,
                        thumbnail.width,
                        thumbnail.height,
                        Color.Transparent,
                        9f,
                        radius = 26f,
                    )
                    drawSticker(
                        measurer,
                        Labels.command(preview),
                        Sticker(type.display, 66f, Palette.Cream, outline = 14f, shadow = 8f),
                        Offset(thumbnail.center.x, thumbnail.top + 74f),
                    )
                    drawDetailCard(game, save, measurer, type)
                }
            }
            BackChip(backChipBounds(viewport), viewport, onBack)
            StickerButton(
                label = Labels.Map.PLAY,
                labelSticker = Sticker(type.display, 48f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.KompyLime,
                bounds = detailPlay,
                viewport = viewport,
                onClick = onPlay,
                primary = true,
            )
        }
    }
}

private fun DrawScope.drawDetailCard(
    game: MicrogameId,
    save: SaveData,
    measurer: TextMeasurer,
    type: GameType,
) {
    drawRoundRect(Palette.Ink, detailCard.topLeft + Offset(10f, 12f), detailCard.size, CornerRadius(26f))
    inkRect(detailCard.left, detailCard.top, detailCard.width, detailCard.height, Palette.Paper, 9f, radius = 26f)
    val name = Labels.microgame(game)
    val title = Sticker(type.display, 56f, Palette.Ink, outline = 0f, shadow = 0f)
    drawSticker(measurer, name, title, Offset(726f + measureSticker(measurer, name, title).width / 2f, 196f))
    val body = Sticker(type.body, 22f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
    Cards.conceptLine(game)?.let { (concept, line) ->
        drawRichParagraph(measurer, "**$concept:** $line", body, Offset(726f, 236f), 470f, lineHeight = 1.3f)
    }
    val best = Rect(726f, 350f, 846f, 476f)
    drawRoundRect(Palette.Ink, best.topLeft, best.size, CornerRadius(16f))
    val label = body.copy(fontSize = 18f, fill = Palette.BitsyYellow)
    drawSticker(
        measurer,
        Labels.Arcade.BEST,
        label,
        Offset(best.left + 22f + measureSticker(measurer, Labels.Arcade.BEST, label).width / 2f, best.top + 28f),
    )
    drawSticker(
        measurer,
        Arcade.best(game, save).toString(),
        Sticker(type.display, 60f, Palette.KompyLime, outline = 0f, shadow = 0f),
        Offset(
            best.center.x,
            best.top + 80f,
        ),
    )
    drawRichParagraph(
        measurer,
        Labels.Arcade.RULES,
        body.copy(fontSize = 19f, fill = Palette.TraceDead),
        Offset(866f, 388f),
        205f,
        lineHeight = 1.4f,
    )
}

@Composable
fun ArcadeOverScene(
    summary: RunSummary,
    game: MicrogameId,
    onAgain: () -> Unit,
    onGallery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val measurer = rememberTextMeasurer()
    val type = LocalGameType.current
    val reduceMotion = rememberReduceMotion()
    val time by rememberSceneMillis()
    val save by LocalGameSave.current.data.collectAsState()
    BackPress(onGallery)
    StageBox(modifier) { viewport ->
        Box(Modifier.fillMaxSize()) {
            Canvas(Modifier.fillMaxSize()) {
                onStage(viewport) {
                    val host = hostOf(summary.district)
                    val idle = if (reduceMotion) 0L else time
                    drawArcadeBackdrop(viewport, idle, districtFill(summary.district))
                    drawSticker(
                        measurer,
                        Labels.Arcade.GAME_OVER,
                        Sticker(type.display, 96f, Palette.Cream, outline = 18f, shadow = 10f),
                        Offset(640f, 90f),
                    )
                    drawScoreCard(summary, Arcade.best(game, save), measurer, type)
                    drawHostStage(
                        host,
                        HostMood.Panicked,
                        Offset(515f, 300f + bob(idle, 8f, 900)),
                        250f,
                        1f,
                        idle > 0 && blinking(idle, seed = 4),
                        0f,
                        measurer,
                        type,
                    )
                    drawWhatHappened(game, measurer, type)
                }
            }
            StickerButton(
                label = Labels.Arcade.AGAIN,
                labelSticker = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.KompyLime,
                bounds = againBounds,
                viewport = viewport,
                onClick = onAgain,
                primary = true,
            )
            StickerButton(
                label = Labels.Arcade.GALLERY,
                labelSticker = Sticker(type.display, 40f, Palette.Ink, outline = 0f, shadow = 0f),
                fill = Palette.Cream,
                bounds = galleryBounds,
                viewport = viewport,
                onClick = onGallery,
            )
        }
    }
}

private fun DrawScope.drawScoreCard(
    summary: RunSummary,
    best: Int,
    measurer: TextMeasurer,
    type: GameType,
) {
    val card = Rect(60f, 230f, 450f, 470f)
    rotate(-3f, card.center) {
        drawRoundRect(Palette.Ink, card.topLeft + Offset(8f, 12f), card.size, CornerRadius(22f))
        inkRect(card.left, card.top, card.width, card.height, Palette.Ink, 6f, radius = 22f)
        val label = Sticker(type.body, 22f, Palette.Cream, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold)
        drawSticker(
            measurer,
            Labels.Arcade.SCORE,
            label,
            Offset(card.left + 30f + measureSticker(measurer, Labels.Arcade.SCORE, label).width / 2f, card.top + 46f),
        )
        val score = summary.cleared.toString()
        val big = Sticker(type.display, 96f, Palette.KompyLime, outline = 0f, shadow = 0f)
        drawSticker(
            measurer,
            score,
            big,
            Offset(
                card.left + 30f + measureSticker(measurer, score, big).width / 2f,
                card.top + 126f,
            ),
        )
        val bestText = Labels.Arcade.best(best)
        val bestSticker = label.copy(fill = Palette.BitsyYellow)
        drawSticker(
            measurer,
            bestText,
            bestSticker,
            Offset(card.left + 30f + measureSticker(measurer, bestText, bestSticker).width / 2f, card.bottom - 40f),
        )
    }
    if (summary.newBest) {
        val tag = Rect(240f, 196f, 410f, 244f)
        rotate(6f, tag.center) {
            inkRect(tag.left, tag.top, tag.width, tag.height, Palette.GlitchPink, 6f, radius = 12f)
            drawSticker(
                measurer,
                Labels.Arcade.NEW_BEST,
                Sticker(type.display, 30f, Palette.Cream, outline = 0f, shadow = 0f),
                tag.center,
            )
        }
    }
}

private fun DrawScope.drawWhatHappened(
    game: MicrogameId,
    measurer: TextMeasurer,
    type: GameType,
) {
    val card = Rect(870f, 220f, 1220f, 460f)
    rotate(3f, card.center) {
        drawRoundRect(Palette.Ink, card.topLeft + Offset(8f, 12f), card.size, CornerRadius(20f))
        inkRect(card.left, card.top, card.width, card.height, Palette.Cream, 7f, radius = 20f)
        val title = Sticker(type.display, 30f, Palette.Ink, outline = 0f, shadow = 0f)
        drawSticker(measurer, Labels.Story.WHAT_JUST_HAPPENED, title, Offset(card.center.x, card.top + 40f))
        Cards.whatJustHappened[game]?.let { line ->
            drawRichParagraph(
                measurer,
                line,
                Sticker(type.body, 20f, Palette.Ink, outline = 0f, shadow = 0f, weight = FontWeight.ExtraBold),
                Offset(card.left + 26f, card.top + 70f),
                card.width - 52f,
                lineHeight = 1.25f,
            )
        }
    }
}

private const val PREVIEW_SEED = 7L
private const val THUMB_SCALE = 400f / 720f
