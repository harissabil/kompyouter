package id.harissabil.kompyouter.scenes

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextMeasurer
import id.harissabil.kompyouter.art.KompyFace
import id.harissabil.kompyouter.core.story.PanelArt
import id.harissabil.kompyouter.theme.GameType
import id.harissabil.kompyouter.theme.bob

const val CAPTION_LEFT = 48f
const val CAPTION_TOP = 40f
const val CAPTION_STEP = 70f
val insetSpot = Rect(40f, 470f, 210f, 640f)

private fun spot(
    x: Float,
    y: Float,
    width: Float,
    fontSize: Float,
    tail: TailSpot,
) = BubbleSpot(Offset(x, y), width, fontSize, tail)

fun bubbleSpots(art: PanelArt): List<BubbleSpot> =
    when (art) {
        PanelArt.CityAsleep -> {
            emptyList()
        }

        PanelArt.KompyAsleep -> {
            listOf(spot(790f, 300f, 430f, 34f, TailSpot.Left(60f)))
        }

        PanelArt.Yoink -> {
            listOf(spot(820f, 530f, 420f, 38f, TailSpot.None))
        }

        PanelArt.KompyCrash -> {
            listOf(spot(800f, 200f, 420f, 40f, TailSpot.Left(60f)))
        }

        PanelArt.SafeMode -> {
            listOf(
                spot(760f, 150f, 470f, 32f, TailSpot.Left(60f)),
                spot(800f, 380f, 400f, 40f, TailSpot.Left(40f)),
            )
        }

        PanelArt.PartsPile -> {
            listOf(
                spot(60f, 70f, 470f, 32f, TailSpot.Down(220f)),
                spot(640f, 200f, 380f, 40f, TailSpot.Down(30f)),
            )
        }

        PanelArt.YouBuilt -> {
            listOf(spot(240f, 510f, 500f, 30f, TailSpot.Left(30f)))
        }

        PanelArt.KompyClose -> {
            listOf(
                spot(820f, 90f, 420f, 32f, TailSpot.Left(80f)),
                spot(790f, 330f, 450f, 30f, TailSpot.Left(60f)),
            )
        }

        PanelArt.CityMapReveal -> {
            listOf(
                spot(30f, 60f, 380f, 25f, TailSpot.Down(120f)),
                spot(30f, 220f, 380f, 25f, TailSpot.Down(140f)),
            )
        }

        PanelArt.SiliconNight -> {
            listOf(spot(790f, 360f, 330f, 44f, TailSpot.Left(40f)))
        }

        PanelArt.CoveredEars -> {
            listOf(spot(380f, 70f, 440f, 34f, TailSpot.Down(40f)), spot(960f, 270f, 200f, 40f, TailSpot.Down(30f)))
        }

        PanelArt.GlitchedSign -> {
            listOf(spot(820f, 110f, 420f, 42f, TailSpot.None))
        }

        PanelArt.BitsyGrabsYou -> {
            listOf(spot(280f, 120f, 330f, 42f, TailSpot.Down(220f)), spot(240f, 500f, 360f, 30f, TailSpot.Left(30f)))
        }

        PanelArt.SignsFixed -> {
            listOf(spot(800f, 360f, 270f, 46f, TailSpot.Left(40f)))
        }

        PanelArt.ChipShard -> {
            listOf(spot(240f, 500f, 390f, 30f, TailSpot.Left(30f)), spot(520f, 140f, 200f, 44f, TailSpot.Down(40f)))
        }

        PanelArt.BuzzingStreetlight -> {
            listOf(spot(120f, 140f, 500f, 42f, TailSpot.None))
        }

        PanelArt.DinerSwamped -> {
            listOf(spot(300f, 250f, 480f, 30f, TailSpot.Down(400f)))
        }

        PanelArt.JammedRail -> {
            listOf(spot(760f, 320f, 460f, 32f, TailSpot.Left(60f)))
        }

        PanelArt.MilkshakeBooth -> {
            listOf(spot(860f, 230f, 380f, 44f, TailSpot.None))
        }

        PanelArt.NameTagTicket -> {
            listOf(spot(380f, 70f, 520f, 32f, TailSpot.Down(60f)), spot(240f, 540f, 380f, 30f, TailSpot.Left(20f)))
        }

        PanelArt.TuesdayTrays -> {
            listOf(spot(870f, 270f, 340f, 40f, TailSpot.Left(40f)))
        }

        PanelArt.StovesSizzling -> {
            listOf(spot(330f, 250f, 420f, 32f, TailSpot.Down(330f)))
        }

        PanelArt.AlmostSat -> {
            listOf(spot(820f, 220f, 400f, 34f, TailSpot.Left(60f)))
        }

        PanelArt.NapkinFragment -> {
            listOf(spot(420f, 70f, 400f, 34f, TailSpot.Down(60f)), spot(240f, 540f, 450f, 30f, TailSpot.Left(20f)))
        }

        PanelArt.DocksNight -> {
            listOf(spot(700f, 170f, 470f, 34f, TailSpot.Down(40f)))
        }

        PanelArt.ScribbledLabel -> {
            listOf(spot(330f, 520f, 520f, 32f, TailSpot.Right(40f)))
        }

        PanelArt.GlitchPostman -> {
            listOf(spot(780f, 250f, 440f, 46f, TailSpot.None))
        }

        PanelArt.PaxOffersBoard -> {
            listOf(
                spot(60f, 110f, 560f, 32f, TailSpot.Down(220f)),
                spot(470f, 290f, 540f, 30f, TailSpot.Down(40f)),
            )
        }

        PanelArt.MailInLines -> {
            listOf(
                spot(560f, 110f, 430f, 34f, TailSpot.Down(40f)),
                spot(240f, 520f, 360f, 30f, TailSpot.Left(40f)),
            )
        }

        PanelArt.FragmentToss -> {
            listOf(spot(60f, 90f, 500f, 34f, TailSpot.Down(200f)))
        }

        PanelArt.PinkFootprints -> {
            listOf(spot(60f, 100f, 540f, 34f, TailSpot.Down(220f)))
        }

        PanelArt.BuriedWarehouse -> {
            listOf(spot(620f, 90f, 470f, 36f, TailSpot.Down(40f)))
        }

        PanelArt.GaryClimbsOut -> {
            listOf(
                spot(760f, 110f, 430f, 34f, TailSpot.Left(60f)),
                spot(760f, 330f, 430f, 34f, TailSpot.Left(50f)),
            )
        }

        PanelArt.GlitchFakeArrows -> {
            listOf(spot(820f, 470f, 420f, 40f, TailSpot.None))
        }

        PanelArt.BigBroom -> {
            listOf(
                spot(330f, 60f, 480f, 32f, TailSpot.Down(60f)),
                spot(520f, 230f, 500f, 30f, TailSpot.Down(30f)),
            )
        }

        PanelArt.GaryGlares -> {
            listOf(spot(240f, 540f, 340f, 30f, TailSpot.Left(20f)), spot(860f, 170f, 330f, 40f, TailSpot.Left(50f)))
        }

        PanelArt.SpotlessWarehouse -> {
            listOf(spot(640f, 140f, 320f, 40f, TailSpot.Down(220f)))
        }

        PanelArt.FragmentSlide -> {
            listOf(spot(340f, 70f, 440f, 32f, TailSpot.Down(60f)), spot(240f, 540f, 460f, 28f, TailSpot.Left(20f)))
        }

        PanelArt.GaryArmsFolded -> {
            listOf(spot(860f, 240f, 300f, 44f, TailSpot.Left(40f)))
        }

        PanelArt.BroomAtLibrary -> {
            listOf(spot(60f, 80f, 560f, 30f, TailSpot.Down(260f)))
        }

        PanelArt.FlappingBooks -> {
            listOf(spot(620f, 400f, 600f, 28f, TailSpot.Left(40f)))
        }

        PanelArt.PinkScribbles -> {
            listOf(spot(700f, 70f, 540f, 30f, TailSpot.Down(60f)), spot(820f, 250f, 420f, 28f, TailSpot.Left(40f)))
        }

        PanelArt.GlitchCrayon -> {
            listOf(spot(860f, 160f, 360f, 44f, TailSpot.None))
        }

        PanelArt.InterPeers -> {
            listOf(spot(640f, 70f, 560f, 30f, TailSpot.Down(60f)), spot(700f, 250f, 460f, 30f, TailSpot.Down(40f)))
        }

        PanelArt.BooksShelved -> {
            listOf(spot(560f, 400f, 480f, 30f, TailSpot.Left(40f)))
        }

        PanelArt.BookmarkFragment -> {
            listOf(spot(520f, 70f, 480f, 32f, TailSpot.Down(60f)))
        }

        PanelArt.KernelKey -> {
            listOf(spot(240f, 380f, 460f, 28f, TailSpot.Left(110f)), spot(240f, 560f, 260f, 30f, TailSpot.Left(20f)))
        }

        PanelArt.KernelStairs -> {
            listOf(spot(240f, 520f, 560f, 28f, TailSpot.Left(30f)))
        }

        PanelArt.GlitchNest -> {
            listOf(spot(240f, 540f, 380f, 36f, TailSpot.Left(20f)))
        }

        PanelArt.GlitchRising -> {
            listOf(spot(840f, 150f, 400f, 40f, TailSpot.None), spot(840f, 330f, 400f, 40f, TailSpot.None))
        }

        PanelArt.GlitchPatched -> {
            listOf(spot(860f, 460f, 380f, 40f, TailSpot.None))
        }

        PanelArt.JarCracks -> {
            emptyList()
        }

        PanelArt.YouFliesHome -> {
            listOf(spot(420f, 70f, 420f, 40f, TailSpot.Down(40f)))
        }

        PanelArt.YouStill -> {
            listOf(spot(700f, 80f, 520f, 34f, TailSpot.Down(40f)))
        }

        PanelArt.KompyLooksOut -> {
            listOf(spot(70f, 90f, 170f, 44f, TailSpot.Down(80f)), spot(760f, 90f, 470f, 30f, TailSpot.Down(60f)))
        }

        PanelArt.KompyWarm -> {
            listOf(spot(50f, 80f, 480f, 36f, TailSpot.Down(330f)), spot(820f, 110f, 360f, 34f, TailSpot.Down(60f)))
        }

        PanelArt.Sunrise -> {
            emptyList()
        }

        PanelArt.PinkPixel -> {
            listOf(spot(820f, 470f, 220f, 40f, TailSpot.None))
        }

        PanelArt.RemixBooth -> {
            listOf(spot(860f, 260f, 380f, 40f, TailSpot.None))
        }

        PanelArt.RemixUpsideDown -> {
            listOf(spot(860f, 120f, 380f, 40f, TailSpot.None), spot(250f, 540f, 450f, 28f, TailSpot.Left(30f)))
        }
    }

fun insetFace(art: PanelArt): KompyFace =
    when (art) {
        PanelArt.YouBuilt, PanelArt.ChipShard, PanelArt.NapkinFragment, PanelArt.FragmentSlide, PanelArt.KernelKey,
        -> KompyFace.Happy

        PanelArt.NameTagTicket, PanelArt.GlitchNest -> KompyFace.Shocked

        PanelArt.BitsyGrabsYou, PanelArt.RemixUpsideDown -> KompyFace.Unsure

        PanelArt.CityAsleep, PanelArt.KompyAsleep, PanelArt.Yoink, PanelArt.KompyCrash, PanelArt.SafeMode,
        PanelArt.PartsPile, PanelArt.KompyClose, PanelArt.CityMapReveal, PanelArt.SiliconNight,
        PanelArt.CoveredEars, PanelArt.GlitchedSign, PanelArt.SignsFixed, PanelArt.BuzzingStreetlight,
        PanelArt.DinerSwamped, PanelArt.JammedRail, PanelArt.MilkshakeBooth, PanelArt.TuesdayTrays,
        PanelArt.StovesSizzling, PanelArt.AlmostSat, PanelArt.DocksNight,
        PanelArt.ScribbledLabel, PanelArt.GlitchPostman, PanelArt.PaxOffersBoard, PanelArt.MailInLines,
        PanelArt.FragmentToss, PanelArt.PinkFootprints, PanelArt.BuriedWarehouse, PanelArt.GaryClimbsOut,
        PanelArt.GlitchFakeArrows, PanelArt.BigBroom, PanelArt.GaryGlares, PanelArt.SpotlessWarehouse,
        PanelArt.GaryArmsFolded, PanelArt.BroomAtLibrary, PanelArt.FlappingBooks, PanelArt.PinkScribbles,
        PanelArt.GlitchCrayon, PanelArt.InterPeers, PanelArt.BooksShelved, PanelArt.BookmarkFragment,
        PanelArt.KernelStairs, PanelArt.GlitchRising, PanelArt.GlitchPatched, PanelArt.JarCracks, PanelArt.YouFliesHome,
        PanelArt.YouStill, PanelArt.KompyLooksOut, PanelArt.KompyWarm, PanelArt.Sunrise, PanelArt.PinkPixel,
        PanelArt.RemixBooth,
        -> KompyFace.Smirk
    }

fun DrawScope.drawPanelArt(
    art: PanelArt,
    screen: Rect,
    idle: Long,
    measurer: TextMeasurer,
    type: GameType,
    look: Offset?,
) {
    val bounce = bob(idle, 5f, 1600)
    when (art) {
        PanelArt.CityAsleep -> drawCityAsleep(screen, idle, measurer, type)
        PanelArt.KompyAsleep -> drawKompyAsleep(screen, bounce, measurer, type)
        PanelArt.Yoink -> drawYoink(screen, idle, bounce)
        PanelArt.KompyCrash -> drawKompyCrash(screen, idle, measurer, type)
        PanelArt.SafeMode -> drawSafeMode(screen, measurer, type)
        PanelArt.PartsPile -> drawPartsPile(screen, bounce)
        PanelArt.YouBuilt -> drawYouBuilt(screen, idle, bounce)
        PanelArt.KompyClose -> drawKompyClose(screen, bounce)
        PanelArt.CityMapReveal -> drawCityMapReveal(screen, idle, bounce, measurer, type)
        PanelArt.SiliconNight -> drawSiliconNight(screen, idle, measurer, type)
        PanelArt.CoveredEars -> drawCoveredEars(screen, bounce, measurer, type)
        PanelArt.GlitchedSign -> drawGlitchedSign(screen, idle, measurer, type)
        PanelArt.BitsyGrabsYou -> drawBitsyGrabsYou(screen, idle, bounce, measurer, type)
        PanelArt.SignsFixed -> drawSignsFixed(screen, bounce, measurer, type)
        PanelArt.ChipShard -> drawChipShard(screen, idle, bounce, measurer, type)
        PanelArt.BuzzingStreetlight -> drawBuzzingStreetlight(screen, idle)
        PanelArt.DinerSwamped -> drawDinerSwamped(screen, idle)
        PanelArt.JammedRail -> drawJammedRail(screen, idle)
        PanelArt.MilkshakeBooth -> drawMilkshakeBooth(screen, idle)
        PanelArt.NameTagTicket -> drawNameTagTicket(screen, idle, bounce)
        PanelArt.TuesdayTrays -> drawTuesdayTrays(screen, bounce)
        PanelArt.StovesSizzling -> drawStovesSizzling(screen, idle, bounce)
        PanelArt.AlmostSat -> drawAlmostSat(screen, idle)
        PanelArt.NapkinFragment -> drawNapkinFragment(screen, idle, bounce)
        PanelArt.DocksNight -> drawArrival(screen, bounce, measurer, type)
        PanelArt.ScribbledLabel -> drawScribbledLabel(screen, bounce, measurer, type)
        PanelArt.GlitchPostman -> drawGlitchPostman(screen, idle, bounce, measurer, type)
        PanelArt.PaxOffersBoard -> drawOffer(screen, bounce)
        PanelArt.MailInLines -> drawMailInLines(screen, bounce, measurer, type)
        PanelArt.FragmentToss -> drawFragmentToss(screen, bounce)
        PanelArt.PinkFootprints -> drawFootprints(screen, bounce, measurer, type)
        PanelArt.BuriedWarehouse -> drawBuriedWarehouse(screen, bounce)
        PanelArt.GaryClimbsOut -> drawGaryClimbsOut(screen, bounce)
        PanelArt.GlitchFakeArrows -> drawGlitchFakeArrows(screen, idle, measurer, type)
        PanelArt.BigBroom -> drawBigBroom(screen, bounce)
        PanelArt.GaryGlares -> drawGaryGlares(screen, bounce)
        PanelArt.SpotlessWarehouse -> drawSpotlessWarehouse(screen, bounce)
        PanelArt.FragmentSlide -> drawFragmentSlide(screen, bounce)
        PanelArt.GaryArmsFolded -> drawGaryArmsFolded(screen, bounce)
        PanelArt.BroomAtLibrary -> drawBroomAtLibrary(screen, idle, bounce, measurer, type)
        PanelArt.FlappingBooks -> drawFlappingBooks(screen, idle, bounce, measurer, type)
        PanelArt.PinkScribbles -> drawPinkScribbles(screen, bounce, measurer, type)
        PanelArt.GlitchCrayon -> drawGlitchCrayon(screen, idle, measurer, type)
        PanelArt.InterPeers -> drawInterPeers(screen, bounce, measurer, type)
        PanelArt.BooksShelved -> drawBooksShelved(screen, bounce, measurer, type)
        PanelArt.BookmarkFragment -> drawBookmarkFragment(screen, bounce, measurer, type)
        PanelArt.KernelKey -> drawKernelKey(screen, bounce)
        PanelArt.KernelStairs -> drawKernelStairs(screen, bounce)
        PanelArt.GlitchNest -> drawGlitchNest(screen, bounce)
        PanelArt.GlitchRising -> drawGlitchRising(screen, idle)
        PanelArt.GlitchPatched -> drawGlitchPatched(screen, idle)
        PanelArt.JarCracks -> drawJarCracks(screen, bounce)
        PanelArt.YouFliesHome -> drawYouFliesHome(screen, bounce, measurer, type)
        PanelArt.YouStill -> drawYouStill(screen, measurer, type)
        PanelArt.KompyLooksOut -> drawKompyLooksOut(screen, idle, look)
        PanelArt.KompyWarm -> drawKompyWarm(screen, idle, look)
        PanelArt.Sunrise -> drawSunrise(screen, bounce, measurer, type)
        PanelArt.PinkPixel -> drawPinkPixel(screen, idle)
        PanelArt.RemixBooth -> drawRemixBooth(screen, idle, measurer, type)
        PanelArt.RemixUpsideDown -> drawRemixUpsideDown(screen, idle, measurer, type)
    }
}
