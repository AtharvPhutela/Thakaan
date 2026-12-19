package com.thakaan.chhaya

import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar

class PedZonesTest {
    private val zones = PedZones(
        """{"zones":[
          {"t":"school","lat":12.9700,"lon":77.6000,"r":100,"name":"Test School"},
          {"t":"crossing","lat":12.9700,"lon":77.6005,"r":25},
          {"t":"bus_stop","lat":12.9750,"lon":77.6000,"r":35},
          {"t":"market","lat":12.9800,"lon":77.6000,"r":30},
          {"t":"park","lat":12.9900,"lon":77.6000,"r":30}]}""",
    )
    private val tue = Calendar.TUESDAY
    private val sun = Calendar.SUNDAY
    private val ms = { kmh: Double -> kmh / 3.6 }

    @Test fun schoolZonesCountOnlyOnSchoolDaysAtSchoolRunTimes() {
        assertTrue(PedZones.schoolRun(8 * 60, tue))
        assertTrue(PedZones.schoolRun(15 * 60, Calendar.SATURDAY))
        assertFalse(PedZones.schoolRun(11 * 60, tue))
        assertFalse(PedZones.schoolRun(20 * 60, tue))
        assertFalse(PedZones.schoolRun(8 * 60, sun))
    }

    @Test fun theHighestPriorityZoneWins() {
        assertEquals(ZoneKind.SCHOOL, zones.at(12.9700, 77.6005, 8 * 60, tue)!!.kind)
        assertEquals("outside school hours the crossing still counts", ZoneKind.CROSSING, zones.at(12.9700, 77.6005, 11 * 60, tue)!!.kind)
        assertEquals(ZoneKind.BUS_STOP, zones.at(12.9752, 77.6000, 11 * 60, tue)!!.kind)
        assertEquals(ZoneKind.MARKET, zones.at(12.9800, 77.6000, 22 * 60, sun)!!.kind)
        assertNull(zones.at(12.9700, 77.6000, 11 * 60, tue))
        assertNull("unknown kinds are ignored", zones.at(12.9900, 77.6000, 11 * 60, tue))
        assertNull(zones.at(12.9650, 77.6000, 8 * 60, tue))
    }

    @Test fun coachSpeaksOncePerPassAfterThreeSecondsAboveThirtyFive() {
        val c = PedZoneCoach()
        val z = zones.at(12.9700, 77.6000, 8 * 60, tue)
        val said = (0..20).mapNotNull { t -> c.onTick(t.toDouble(), ms(45.0), z, 200.0)?.let { t to it } }
        assertEquals(listOf(3), said.map { it.first })
        val s = said.first().second
        assertEquals(ZoneKind.SCHOOL, s.kind); assertEquals(45, s.kmh)
        assertEquals(8, s.secondsCost) // 200 m: 24 s at 30, 16 s at 45
        assertEquals(5.06, s.riskRatio, 0.01)
        assertEquals(1, c.fastPasses)
    }

    @Test fun aNewPassAfterLeavingTheZoneCanSpeakAgainAfterTheQuietMinute() {
        val c = PedZoneCoach()
        val z = zones.at(12.9752, 77.6000, 11 * 60, tue)
        (0..10).forEach { c.onTick(it.toDouble(), ms(45.0), z, 100.0) }
        (11..40).forEach { c.onTick(it.toDouble(), ms(45.0), null, 0.0) }
        assertTrue("second pass within a minute is counted but quiet", (41..50).none { c.onTick(it.toDouble(), ms(45.0), z, 100.0) != null })
        assertEquals(2, c.fastPasses)
        (51..80).forEach { c.onTick(it.toDouble(), ms(45.0), null, 0.0) }
        assertNotNull((81..90).firstNotNullOfOrNull { c.onTick(it.toDouble(), ms(45.0), z, 100.0) })
    }

    @Test fun slowOrUnknownSpeedOrNoZoneIsSilent() {
        val c = PedZoneCoach()
        val z = zones.at(12.9752, 77.6000, 11 * 60, tue)
        assertTrue((0..30).none { c.onTick(it.toDouble(), ms(30.0), z, 100.0) != null })
        assertTrue((31..60).none { c.onTick(it.toDouble(), null, z, 100.0) != null })
        assertTrue((61..90).none { c.onTick(it.toDouble(), ms(60.0), null, 0.0) != null })
        assertEquals(0, c.fastPasses)
    }

    @Test fun aheadInZoneWalksTheRoute() {
        // a straight route north through the school zone (r 100 round 12.9700): from 12.9692 about 190 m stay inside
        val nav = NavRoute(listOf(12.9690 to 77.6000, 12.9750 to 77.6000))
        val m = PedZoneCoach.aheadInZone(nav, 20.0, zones, 8 * 60, tue)
        assertTrue("got $m", m in 170.0..200.0)
        assertEquals(0.0, PedZoneCoach.aheadInZone(nav, 20.0, zones, 11 * 60, tue), 0.0)
    }

    @Test fun everyLanguageNamesThePlaceTheCostAndTheRisk() {
        for (k in ZoneKind.values()) for (l in Lang.values()) {
            val line = PedLines.line(PedSay(k, 45, 8, 5.06), l)
            assertTrue("$k $l", line.contains("8") && line.contains("5") && line.contains("30"))
        }
    }

    @Test fun theRealZonesLoadAndCoverTheDemoArea() {
        val real = PedZones(File("src/main/assets/chhaya/zones.json").readText())
        val by = real.zones.groupingBy { it.kind }.eachCount()
        for (k in ZoneKind.values()) assertTrue("$k: ${by[k]}", (by[k] ?: 0) >= 5)
        assertTrue(real.zones.all { it.lat in 12.958..12.992 && it.lon in 77.583..77.617 && it.radiusM in 20.0..150.0 })
    }
}
