package com.thakaan.chhaya

import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WrongWayTest {
    /**
     * A small block, about 1.1 km a side:
     *   n2 (12.97, 77.59) ---- n3 (12.97, 77.60)
     *    |                      |
     *   n0 (12.96, 77.59) ---- n1 (12.96, 77.60)
     * n0 -> n2 is one-way north (oneway 1); n1 -> n3 is one-way south, stored v->u (oneway -1); the rest are two-way.
     */
    private fun geom(a: Pair<Double, Double>, b: Pair<Double, Double>) = "[${(a.first * 1e6).toInt()},${(a.second * 1e6).toInt()},${(b.first * 1e6).toInt()},${(b.second * 1e6).toInt()}]"
    private val p = listOf(12.96 to 77.59, 12.96 to 77.60, 12.97 to 77.59, 12.97 to 77.60)
    private val g = RoadGraph(
        """{"nodes":[${p.joinToString(",") { "[${it.first},${it.second}]" }}],"edges":[
          [0,2,1113,20,1,${geom(p[0], p[2])}],
          [1,3,1113,20,-1,${geom(p[1], p[3])}],
          [0,1,1085,20,0,${geom(p[0], p[1])}],
          [2,3,1085,20,0,${geom(p[2], p[3])}]],"pois":[]}""",
    )
    private val west = 77.59
    private fun ride(d: WrongWayDetector, heading: Double, lon: Double = west, from: Int = 0, to: Int = 30, speed: Double = 6.0) =
        (from..to).map { t -> d.onTick(t.toDouble(), 12.962 + (t - from) * 0.00005, lon, heading, speed) }

    @Test fun headingAgainstAOneWayIsWrong() {
        val d = WrongWayDetector(g)
        assertTrue(d.isWrongWay(12.965, west, 180.0))
        assertTrue("within 45 degrees of the forbidden way", d.isWrongWay(12.965, west, 220.0))
        assertFalse(d.isWrongWay(12.965, west, 0.0))
        assertFalse("crossing the road", d.isWrongWay(12.965, west, 90.0))
    }

    @Test fun reverseStoredOneWayIsHandled() {
        val d = WrongWayDetector(g)
        assertTrue("n1-n3 runs south only", d.isWrongWay(12.965, 77.60, 0.0))
        assertFalse(d.isWrongWay(12.965, 77.60, 180.0))
    }

    @Test fun twoWayRoadsAndFarFromRoadsAreNeverWrong() {
        val d = WrongWayDetector(g)
        assertFalse(d.isWrongWay(12.96, 77.595, 270.0))
        assertFalse(d.isWrongWay(12.96, 77.595, 90.0))
        assertFalse("40 m from any road", d.isWrongWay(12.965, 77.5904, 180.0))
    }

    @Test fun warnsOnceAfterFortyMetresAndCountsTheStretch() {
        val d = WrongWayDetector(g)
        val said = ride(d, 180.0).withIndex().filter { it.value }.map { it.index }
        assertEquals(listOf(7), said) // 6 m/s: 42 m after 7 s
        assertEquals(1, d.stretches)
        assertEquals(180.0, d.wrongM, 1e-6)
    }

    @Test fun aSecondStretchSoonAfterIsCountedButNotRepeatedAloud() {
        val d = WrongWayDetector(g)
        ride(d, 180.0, from = 0, to = 10)
        ride(d, 0.0, from = 11, to = 40)           // back the right way for 30 s: the stretch ends
        val again = ride(d, 180.0, from = 41, to = 60)
        assertTrue("quiet within 2 minutes", again.none { it })
        assertEquals(2, d.stretches)
        ride(d, 0.0, from = 61, to = 90)
        assertTrue(ride(d, 180.0, from = 200, to = 220).any { it })
    }

    @Test fun noHeadingNoSpeedOrStoppedSaysNothing() {
        val d = WrongWayDetector(g)
        assertTrue((0..30).none { d.onTick(it.toDouble(), 12.965, west, null, 6.0) })
        assertTrue((0..30).none { d.onTick(it.toDouble(), 12.965, west, 180.0, null) })
        assertTrue((0..30).none { d.onTick(it.toDouble(), 12.965, west, 180.0, 0.5) })
        assertEquals(0, d.stretches)
    }

    @Test fun legalWayPricesTheDetour() {
        val w = LegalWay(g)
        // n2 to n0: one-way north forbids the direct 1113 m (200 s at 20 km/h); legal is n2-n3-n1-n0, 3283 m (591 s)
        assertEquals(391, w.extraSec(p[2], p[0]))
        assertEquals(0, w.extraSec(p[0], p[2]))
    }

    @Test fun everyLanguageStatesTheCost() {
        for (l in Lang.values()) {
            assertTrue(WrongWayLines.line(391, l).contains("391"))
            assertTrue(WrongWayLines.line(null, l).isNotBlank())
            assertTrue(WrongWayLines.line(0, l).isNotBlank())
        }
        assertNull(null)
    }

    @Test fun aDividedRoadNeverWarnsTheRiderOnTheCorrectSide() {
        // two one-way carriageways 10 m apart: east lane runs north, west lane runs south
        val a = 12.96 to 77.6000; val b = 12.97 to 77.6000
        val c = 12.96 to 77.59991; val d = 12.97 to 77.59991
        val dual = RoadGraph("""{"nodes":[[${a.first},${a.second}],[${b.first},${b.second}],[${c.first},${c.second}],[${d.first},${d.second}]],"edges":[
          [0,1,1113,30,1,${geom(a, b)}],[3,2,1113,30,1,${geom(d, c)}]],"pois":[]}""")
        val w = WrongWayDetector(dual)
        for (lon in listOf(77.6000, 77.59995, 77.59991)) {
            assertFalse("north at $lon", w.isWrongWay(12.965, lon, 0.0))
            assertFalse("south at $lon", w.isWrongWay(12.965, lon, 180.0))
        }
        // across the road is never wrong either
        assertFalse(w.isWrongWay(12.965, 77.59995, 90.0))
    }
}
