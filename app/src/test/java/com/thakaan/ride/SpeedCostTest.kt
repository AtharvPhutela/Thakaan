package com.thakaan.ride

import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedCostTest {
    private fun ms(kmh: Double) = kmh / 3.6

    @Test fun onePercentFasterIsAboutFourPercentMoreFatalRisk() {
        assertEquals(1.04, SpeedCost.fatalRiskRatio(50.5), 0.001) // WHO: 1% more speed, 4% more fatal crash risk
        assertEquals(2.07, SpeedCost.fatalRiskRatio(60.0), 0.01)
        assertEquals(1.0, SpeedCost.fatalRiskRatio(50.0), 1e-9)
    }

    @Test fun speedingSavesFewSeconds() {
        // 4 km at 60 instead of 50: 288 s against 240 s
        assertEquals(48.0, SpeedCost.secondsSaved(4000.0, 60.0), 1e-6)
        assertEquals(0.0, SpeedCost.secondsSaved(4000.0, 45.0), 0.0)
    }

    @Test fun coachSpeaksAfterEightSecondsAboveFiftyFiveThenWaitsFiveMinutes() {
        val c = SpeedCoach()
        val said = (0..400).mapNotNull { t -> c.onTick(t.toDouble(), ms(62.0), 4000.0)?.let { t to it } }
        assertEquals(listOf(8, 308), said.map { it.first })
        val s = said.first().second
        assertEquals(62, s.kmh); assertEquals(56, s.secondsCost); assertEquals(2.36, s.riskRatio, 0.01)
    }

    @Test fun briefBurstsNearTheDropOrWithoutGpsSayNothing() {
        val c = SpeedCoach()
        (0..100).forEach { t -> assertNull(c.onTick(t.toDouble(), ms(if (t % 6 == 0) 40.0 else 62.0), 4000.0)) }
        val near = SpeedCoach()
        (0..100).forEach { t -> assertNull(near.onTick(t.toDouble(), ms(62.0), 300.0)) }
        val blind = SpeedCoach()
        (0..100).forEach { t -> assertNull(blind.onTick(t.toDouble(), null, 4000.0)) }
        assertEquals(0.0, blind.savedSec, 0.0)
    }

    @Test fun rideSummaryAddsUpSecondsActuallySaved() {
        val c = SpeedCoach()
        (0..600).forEach { c.onTick(it.toDouble(), ms(60.0), 10_000.0) } // 600 s at 60: the same distance at 50 takes 720 s
        assertEquals(100.0, c.savedSec, 0.5)
        val slow = SpeedCoach()
        (0..600).forEach { slow.onTick(it.toDouble(), ms(45.0), 10_000.0) }
        assertEquals(0.0, slow.savedSec, 0.0)
    }

    @Test fun everyLanguageStatesTheTimeCostAndTheRisk() {
        val s = SpeedSay(62, 56, 2.36, 4.0)
        for (l in Lang.values()) {
            val line = SpeedLines.line(s, l)
            assertTrue("$l time", line.contains("56")); assertTrue("$l risk", line.contains("2.4"))
        }
    }
}
