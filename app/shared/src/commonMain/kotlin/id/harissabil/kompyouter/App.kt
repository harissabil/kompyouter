package id.harissabil.kompyouter

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import id.harissabil.kompyouter.audio.LocalSoundPlayer
import id.harissabil.kompyouter.audio.PlayMusic
import id.harissabil.kompyouter.audio.RenderMusicAhead
import id.harissabil.kompyouter.audio.SoundId
import id.harissabil.kompyouter.audio.SoundPlayer
import id.harissabil.kompyouter.audio.Track
import id.harissabil.kompyouter.audio.Volumes
import id.harissabil.kompyouter.audio.rememberAudioOut
import id.harissabil.kompyouter.core.game.Arcade
import id.harissabil.kompyouter.core.game.Checkpoint
import id.harissabil.kompyouter.core.game.District
import id.harissabil.kompyouter.core.game.Lineup
import id.harissabil.kompyouter.core.game.MicrogameId
import id.harissabil.kompyouter.core.game.QuitTarget
import id.harissabil.kompyouter.core.game.RunMode
import id.harissabil.kompyouter.core.game.StartPoint
import id.harissabil.kompyouter.core.microgames.Microgames
import id.harissabil.kompyouter.core.story.CityMap
import id.harissabil.kompyouter.core.story.DistrictState
import id.harissabil.kompyouter.core.story.Panel
import id.harissabil.kompyouter.core.story.Script
import id.harissabil.kompyouter.party.PartyChoiceScene
import id.harissabil.kompyouter.party.PartyHostScene
import id.harissabil.kompyouter.party.PartyPhoneScene
import id.harissabil.kompyouter.progress.GameSave
import id.harissabil.kompyouter.progress.LocalGameSave
import id.harissabil.kompyouter.progress.MemorySaveStore
import id.harissabil.kompyouter.progress.rememberSaveStore
import id.harissabil.kompyouter.scenes.ArcadeDetailScene
import id.harissabil.kompyouter.scenes.ArcadeGalleryScene
import id.harissabil.kompyouter.scenes.ArcadeOverScene
import id.harissabil.kompyouter.scenes.CreditsScene
import id.harissabil.kompyouter.scenes.CutsceneScene
import id.harissabil.kompyouter.scenes.GuidedBitFlipScene
import id.harissabil.kompyouter.scenes.IntroCardScene
import id.harissabil.kompyouter.scenes.KernelScene
import id.harissabil.kompyouter.scenes.KompydexScene
import id.harissabil.kompyouter.scenes.MapScene
import id.harissabil.kompyouter.scenes.MenuScene
import id.harissabil.kompyouter.scenes.RecapScene
import id.harissabil.kompyouter.scenes.RemixHomeScene
import id.harissabil.kompyouter.scenes.RemixOverScene
import id.harissabil.kompyouter.scenes.ResultsScene
import id.harissabil.kompyouter.scenes.RotateDeviceScene
import id.harissabil.kompyouter.scenes.RunSummary
import id.harissabil.kompyouter.scenes.SettingsScene
import id.harissabil.kompyouter.scenes.StageScene
import id.harissabil.kompyouter.scenes.TitleScene
import id.harissabil.kompyouter.scenes.hostOf
import id.harissabil.kompyouter.theme.InputMode
import id.harissabil.kompyouter.theme.KompyouterTheme
import id.harissabil.kompyouter.theme.LocalInputMode
import id.harissabil.kompyouter.theme.Motion
import id.harissabil.kompyouter.theme.Palette
import id.harissabil.kompyouter.theme.STAGE_HEIGHT
import id.harissabil.kompyouter.theme.STAGE_WIDTH
import id.harissabil.kompyouter.theme.drawStripeWipe
import id.harissabil.kompyouter.theme.easeIn
import id.harissabil.kompyouter.theme.easeOut
import id.harissabil.kompyouter.theme.rememberReduceMotion
import id.harissabil.kompyouter.theme.stageScale
import id.harissabil.kompyouter.theme.tracksInputMode
import kotlinx.coroutines.launch
import kotlin.random.Random

private sealed interface Scene {
    data object Title : Scene

    data object Menu : Scene

    data object Map : Scene

    data class IntroCard(
        val district: District,
    ) : Scene

    data class Cutscene(
        val panels: List<Panel>,
        val then: Scene,
        val pageOffset: Int = 0,
        val pageCount: Int = panels.size,
        val track: Track = Track.Map,
        val reached: Milestone? = null,
    ) : Scene

    data class Kernel(
        val replay: Boolean,
        val startPhase: Int?,
        val runKey: Int,
    ) : Scene

    data object Credits : Scene

    data object Settings : Scene

    data object Kompydex : Scene

    data object PartyChoice : Scene

    data object ArcadeGallery : Scene

    data object RemixHome : Scene

    data class RemixOver(
        val summary: RunSummary,
    ) : Scene

    data class ArcadeDetail(
        val game: MicrogameId,
    ) : Scene

    data class ArcadeOver(
        val summary: RunSummary,
        val game: MicrogameId,
    ) : Scene

    data class PartyHost(
        val runKey: Int,
    ) : Scene

    data class PartyPhone(
        val runKey: Int,
    ) : Scene

    data class Guided(
        val then: Scene,
    ) : Scene

    data class Stage(
        val lineup: Lineup,
        val mode: RunMode,
        val runKey: Int,
        val checkpoint: Checkpoint?,
    ) : Scene

    data class Results(
        val summary: RunSummary,
    ) : Scene

    data class Recap(
        val played: List<MicrogameId>,
        val then: Scene,
    ) : Scene
}

private enum class Milestone { Prologue, Tutorial }

private const val PARTY_ID_RADIX = 36

private fun tutorial(): Scene {
    val pages = Script.tutorialStart.size + Script.tutorialEnd.size
    val tutorialEnd =
        Scene.Cutscene(
            Script.tutorialEnd,
            Scene.Map,
            Script.tutorialStart.size,
            pages,
            reached = Milestone.Tutorial,
        )
    return Scene.Cutscene(Script.tutorialStart, Scene.Guided(tutorialEnd), 0, pages)
}

private fun storyOpening(): Scene = Scene.Cutscene(Script.prologue, tutorial(), reached = Milestone.Prologue)

private fun ending(): Scene = Scene.Cutscene(Script.ending, Scene.Credits, track = Track.Ending)

private fun kernelEnd(): Scene = Scene.Cutscene(Script.kernelEnd, ending(), track = Track.Ending)

private fun openingAt(start: StartPoint): Scene? =
    when (start) {
        StartPoint.Prologue -> {
            storyOpening()
        }

        StartPoint.Tutorial -> {
            tutorial()
        }

        is StartPoint.Intro -> {
            Scene.IntroCard(start.district).takeIf { start.district in Microgames.plans }
        }

        is StartPoint.Boss -> {
            Microgames.plans[start.district]?.let { plan ->
                Scene.Stage(Lineup.Home(plan), RunMode.Story, 0, Checkpoint.Boss)
            }
        }

        is StartPoint.Outro -> {
            Script.districts[start.district]?.let { Scene.Cutscene(it.outro, Scene.Map) }
        }

        is StartPoint.Kernel -> {
            val kernel = Scene.Kernel(replay = false, startPhase = start.phase, runKey = 0)
            if (start.phase == null) Scene.Cutscene(Script.kernelIntro, kernel, track = Track.Dungeon) else kernel
        }

        StartPoint.Ending -> {
            ending()
        }

        StartPoint.Credits -> {
            Scene.Credits
        }

        StartPoint.Remix -> {
            Scene.Cutscene(Script.remixIntro, Scene.RemixHome, track = Track.Kernel)
        }
    }

private sealed interface Transition {
    val millis: Int

    data class Stripe(
        val color: Color,
        override val millis: Int = Motion.SCENE_WIPE_MILLIS,
    ) : Transition

    data object Cut : Transition {
        override val millis = 0
    }

    data class Iris(
        val center: Offset,
    ) : Transition {
        override val millis = Motion.IRIS_MILLIS
    }
}

@Composable
fun App(
    rotateInPortrait: Boolean,
    onStart: () -> Unit,
    start: StartPoint? = null,
) {
    val inputMode = remember { InputMode() }
    val saveStore = if (start == null) rememberSaveStore() else remember { MemorySaveStore() }
    val save = remember(saveStore) { GameSave(saveStore) }
    val audioOut = rememberAudioOut()
    val player =
        remember(audioOut, save) {
            SoundPlayer(audioOut) {
                save.data.value.settings
                    .let { Volumes(effects = it.effectsVolume, music = it.musicVolume) }
            }
        }
    CompositionLocalProvider(
        LocalInputMode provides inputMode,
        LocalGameSave provides save,
        LocalSoundPlayer provides player,
    ) {
        KompyouterTheme {
            BoxWithConstraints(Modifier.fillMaxSize().tracksInputMode(inputMode)) {
                var scene by remember { mutableStateOf(start?.let(::openingAt) ?: Scene.Title) }
                var runs by remember { mutableIntStateOf(0) }
                var transition by remember { mutableStateOf<Transition>(Transition.Stripe(Palette.KompyLime)) }
                val wipe = remember { Animatable(0f) }
                val scope = rememberCoroutineScope()
                val go = { next: Scene, how: Transition ->
                    transition = how
                    if (how == Transition.Cut) {
                        scene = next
                    } else {
                        player.play(SoundId.UiWhoosh)
                        scope.launch {
                            val half = tween<Float>(how.millis / 2, easing = LinearEasing)
                            wipe.snapTo(0f)
                            wipe.animateTo(1f, half)
                            scene = next
                            wipe.animateTo(2f, half)
                            wipe.snapTo(0f)
                        }
                    }
                }
                val back = Transition.Stripe(Palette.KompyLime)
                val stageFor = { district: District, mode: RunMode ->
                    runs += 1
                    Scene.Stage(Lineup.Home(Microgames.plans.getValue(district)), mode, runs, checkpoint = null)
                }
                val remixStage = {
                    runs += 1
                    Scene.Stage(Lineup.Remix, RunMode.Remix, runs, checkpoint = null)
                }
                RenderMusicAhead(player)
                val musicVolume =
                    save.data
                        .collectAsState()
                        .value.settings.musicVolume
                LaunchedEffect(musicVolume) { player.applyMusicVolume() }
                LifecycleEventEffect(Lifecycle.Event.ON_STOP) { player.hideApp(true) }
                LifecycleEventEffect(Lifecycle.Event.ON_START) { player.hideApp(false) }
                when (val playing = scene) {
                    Scene.Title -> {
                        PlayMusic(Track.Title)
                    }

                    is Scene.Stage, is Scene.Kernel -> {
                        Unit
                    }

                    is Scene.Cutscene -> {
                        PlayMusic(playing.track)
                    }

                    Scene.Credits -> {
                        PlayMusic(Track.Credits)
                    }

                    Scene.RemixHome, is Scene.RemixOver -> {
                        PlayMusic(Track.Kernel)
                    }

                    is Scene.PartyHost -> {
                        Unit
                    }

                    is Scene.PartyPhone -> {
                        PlayMusic(null)
                    }

                    Scene.Menu, Scene.Settings, Scene.Map, Scene.Kompydex, Scene.PartyChoice,
                    Scene.ArcadeGallery, is Scene.ArcadeDetail, is Scene.ArcadeOver,
                    is Scene.IntroCard, is Scene.Guided, is Scene.Results,
                    is Scene.Recap,
                    -> {
                        PlayMusic(
                            Track.Map,
                        )
                    }
                }
                if (rotateInPortrait && maxHeight > maxWidth && scene !is Scene.PartyPhone) {
                    RotateDeviceScene()
                } else {
                    when (val current = scene) {
                        Scene.Title -> {
                            TitleScene(
                                onStart = {
                                    onStart()
                                    go(Scene.Menu, Transition.Stripe(Palette.KompyLime))
                                },
                            )
                        }

                        Scene.Menu -> {
                            MenuScene(
                                onStory = { tileCenter ->
                                    val started = save.data.value.storyStarted
                                    save.update { it.startStory() }
                                    go(if (started) Scene.Map else storyOpening(), Transition.Iris(tileCenter))
                                },
                                onParty = { tileCenter -> go(Scene.PartyChoice, Transition.Iris(tileCenter)) },
                                onArcade = { tileCenter -> go(Scene.ArcadeGallery, Transition.Iris(tileCenter)) },
                                onRemix = { buttonCenter ->
                                    val intro = Scene.Cutscene(Script.remixIntro, Scene.RemixHome, track = Track.Kernel)
                                    go(
                                        if (save.data.value.remixIntroSeen) Scene.RemixHome else intro,
                                        Transition.Iris(buttonCenter),
                                    )
                                },
                                onKompydex = { tileCenter -> go(Scene.Kompydex, Transition.Iris(tileCenter)) },
                                onSettings = { go(Scene.Settings, back) },
                                onBack = { go(Scene.Title, back) },
                            )
                        }

                        Scene.Kompydex -> {
                            KompydexScene(onBack = { go(Scene.Menu, back) })
                        }

                        Scene.PartyChoice -> {
                            PartyChoiceScene(
                                onHost = {
                                    runs += 1
                                    go(Scene.PartyHost(runs), back)
                                },
                                onJoin = {
                                    runs += 1
                                    if (save.data.value.partyPlayerId
                                            .isEmpty()
                                    ) {
                                        save.update {
                                            it.partyIdentity(
                                                Random.nextLong().toULong().toString(PARTY_ID_RADIX),
                                                it.partyName,
                                            )
                                        }
                                    }
                                    go(Scene.PartyPhone(runs), back)
                                },
                                onBack = { go(Scene.Menu, back) },
                            )
                        }

                        is Scene.PartyHost -> {
                            val unlocked =
                                District.entries.filter {
                                    CityMap.state(it, save.data.value, Microgames.plans.keys) !=
                                        DistrictState.Corrupted
                                }
                            PartyHostScene(
                                unlocked = unlocked,
                                runKey = current.runKey,
                                onBack = { go(Scene.PartyChoice, back) },
                            )
                        }

                        is Scene.PartyPhone -> {
                            val identity = save.data.value
                            PartyPhoneScene(
                                playerId = identity.partyPlayerId,
                                name = identity.partyName,
                                runKey = current.runKey,
                                onName = { name -> save.update { it.partyIdentity(it.partyPlayerId, name) } },
                                onBack = { go(Scene.PartyChoice, back) },
                            )
                        }

                        Scene.Map -> {
                            MapScene(
                                onPlay = { district, mode, hostColor ->
                                    val met = district in save.data.value.hostsMet
                                    val next = if (met) stageFor(district, mode) else Scene.IntroCard(district)
                                    go(next, Transition.Stripe(hostColor, Motion.DISTRICT_WIPE_MILLIS))
                                },
                                onKernel = {
                                    val replay = save.data.value.kernelCleared
                                    save.update { it.reachKernel() }
                                    runs += 1
                                    val kernel = Scene.Kernel(replay, startPhase = null, runKey = runs)
                                    go(
                                        if (replay) {
                                            kernel
                                        } else {
                                            Scene.Cutscene(
                                                Script.kernelIntro,
                                                kernel,
                                                track = Track.Dungeon,
                                            )
                                        },
                                        back,
                                    )
                                },
                                onBack = { go(Scene.Menu, back) },
                            )
                        }

                        is Scene.IntroCard -> {
                            val script = Script.districts.getValue(current.district)
                            IntroCardScene(
                                card = script.introCard,
                                host = hostOf(current.district),
                                onNext = {
                                    save.update { it.meetHost(current.district) }
                                    go(Scene.Cutscene(script.intro, stageFor(current.district, RunMode.Story)), back)
                                },
                            )
                        }

                        is Scene.Cutscene -> {
                            key(current) {
                                CutsceneScene(
                                    panels = current.panels,
                                    onDone = {
                                        when (current.reached) {
                                            Milestone.Prologue -> save.update { it.finishPrologue() }
                                            Milestone.Tutorial -> save.update { it.finishTutorial() }
                                            null -> Unit
                                        }
                                        go(current.then, back)
                                    },
                                    pageOffset = current.pageOffset,
                                    pageCount = current.pageCount,
                                )
                            }
                        }

                        is Scene.Guided -> {
                            GuidedBitFlipScene(onDone = { go(current.then, back) })
                        }

                        is Scene.Stage -> {
                            StageScene(
                                lineup = current.lineup,
                                mode = current.mode,
                                runKey = current.runKey,
                                checkpoint = current.checkpoint,
                                onFinished = { summary ->
                                    val mode = summary.mode
                                    if (mode is RunMode.Arcade) {
                                        go(Scene.ArcadeOver(summary, mode.game), Transition.Cut)
                                        return@StageScene
                                    }
                                    if (mode == RunMode.Remix) {
                                        go(Scene.RemixOver(summary), Transition.Cut)
                                        return@StageScene
                                    }
                                    val results = Scene.Results(summary)
                                    val outro = Script.districts.getValue(summary.district).outro
                                    val clearedStory = summary.stageCleared && summary.mode == RunMode.Story
                                    go(if (clearedStory) Scene.Cutscene(outro, results) else results, Transition.Cut)
                                },
                                onQuit = {
                                    val target =
                                        when (current.mode.quitTarget) {
                                            QuitTarget.Map -> Scene.Map
                                            QuitTarget.Gallery -> Scene.ArcadeGallery
                                            QuitTarget.Remix -> Scene.RemixHome
                                        }
                                    go(target, back)
                                },
                            )
                        }

                        Scene.RemixHome -> {
                            RemixHomeScene(
                                onPlay = { go(remixStage(), back) },
                                onBack = { go(Scene.Menu, back) },
                            )
                        }

                        is Scene.RemixOver -> {
                            val summary = current.summary
                            RemixOverScene(
                                summary = summary,
                                onContinue = { go(Scene.Recap(summary.played, Scene.RemixHome), back) },
                            )
                        }

                        Scene.ArcadeGallery -> {
                            ArcadeGalleryScene(
                                onPick = { game -> go(Scene.ArcadeDetail(game), back) },
                                onBack = { go(Scene.Menu, back) },
                            )
                        }

                        is Scene.ArcadeDetail -> {
                            ArcadeDetailScene(
                                game = current.game,
                                onPlay = {
                                    go(
                                        stageFor(Microgames.districtOf(current.game), RunMode.Arcade(current.game)),
                                        back,
                                    )
                                },
                                onBack = { go(Scene.ArcadeGallery, back) },
                            )
                        }

                        is Scene.ArcadeOver -> {
                            val summary = current.summary
                            ArcadeOverScene(
                                summary = summary,
                                game = current.game,
                                onAgain = { go(stageFor(summary.district, summary.mode), back) },
                                onGallery = { go(Scene.ArcadeGallery, back) },
                            )
                        }

                        is Scene.Results -> {
                            val summary = current.summary
                            ResultsScene(
                                summary = summary,
                                onReplay = {
                                    go(Scene.Recap(summary.played, stageFor(summary.district, summary.mode)), back)
                                },
                                onCity = { go(Scene.Recap(summary.played, Scene.Map), back) },
                            )
                        }

                        is Scene.Recap -> {
                            RecapScene(played = current.played, onDone = { go(current.then, back) })
                        }

                        is Scene.Kernel -> {
                            KernelScene(
                                replay = current.replay,
                                startPhase = current.startPhase,
                                runKey = current.runKey,
                                onDefeated = {
                                    save.update { it.clearKernel() }
                                    go(kernelEnd(), Transition.Cut)
                                },
                                onQuit = { go(Scene.Map, back) },
                            )
                        }

                        Scene.Credits -> {
                            CreditsScene(onDone = { go(Scene.Title, back) })
                        }

                        Scene.Settings -> {
                            SettingsScene(
                                onBack = { go(Scene.Menu, back) },
                                onCredits = { go(Scene.Credits, back) },
                                onErased = { go(Scene.Title, back) },
                            )
                        }
                    }
                }
                SceneWipe(wipe.value, transition)
            }
        }
    }
}

@Composable
private fun SceneWipe(
    progress: Float,
    transition: Transition,
) {
    if (progress <= 0f || progress >= 2f) return
    val reduceMotion = rememberReduceMotion()
    Canvas(Modifier.fillMaxSize()) {
        when (transition) {
            is Transition.Stripe -> {
                val unit = size.height / STAGE_HEIGHT
                scale(unit, Offset.Zero) {
                    drawStripeWipe(
                        Rect(0f, 0f, size.width / unit, STAGE_HEIGHT),
                        progress,
                        transition.color,
                        reduceMotion,
                    )
                }
            }

            is Transition.Iris -> {
                drawIris(transition.center, progress, reduceMotion)
            }

            Transition.Cut -> {
                Unit
            }
        }
    }
}

private fun DrawScope.drawIris(
    stageCenter: Offset,
    progress: Float,
    reduceMotion: Boolean,
) {
    val closed = if (progress < 1f) easeIn(progress) else easeOut(2f - progress)
    if (reduceMotion) {
        drawRect(Palette.Ink, alpha = closed)
        return
    }
    val scale = stageScale(size)
    val offset = Offset((size.width - STAGE_WIDTH * scale) / 2, (size.height - STAGE_HEIGHT * scale) / 2)
    val center = offset + stageCenter * scale
    val farthest =
        listOf(Offset.Zero, Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height))
            .maxOf { (it - center).getDistance() }
    val hole =
        Path().apply {
            fillType = PathFillType.EvenOdd
            addRect(Rect(Offset.Zero, size))
            addOval(Rect(center, farthest * (1f - closed)))
        }
    drawPath(hole, Palette.Ink)
}
