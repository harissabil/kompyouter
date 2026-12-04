package id.harissabil.kompyouter.core.microgames

import id.harissabil.kompyouter.core.game.Level
import id.harissabil.kompyouter.core.game.Tempo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlansTest {
    @Test
    fun aBossNeverAppearsAmongTheNormalGames() {
        Microgames.plans.values.forEach { plan ->
            assertTrue(plan.boss !in plan.pool, "${plan.district}")
        }
    }

    @Test
    fun everyDistrictHasFourGamesFromItsOwnDistrict() {
        Microgames.plans.forEach { (district, plan) ->
            assertEquals(4, plan.pool.toSet().size)
            (plan.pool + plan.boss).forEach { id ->
                assertEquals(
                    district,
                    Microgames.start(id, 1, Tempo.forCleared(0), Level.One).microgame.district,
                    "$id",
                )
            }
        }
    }
}
