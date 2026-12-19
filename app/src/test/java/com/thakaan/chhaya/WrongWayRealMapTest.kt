package com.thakaan.chhaya

import com.thakaan.risk.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The wrong-way detector on the real Bengaluru graph: a legal ride never trips it, and riding a real one-way street backwards does. */
class WrongWayRealMapTest {
    private val dir = File("src/main/assets/chhaya")
    private val g = RoadGraph(File(dir, "graph.json").readText())
    private val router = ChhayaRouter(g, ShadeLayer(File(dir, "shade.json").readText()))

    private fun drive(d: WrongWayDetector, nav: NavRoute): Int {
        val sim = RideSim(nav)
        var t = 0.0; var said = 0
        var last = nav.points.first(); var heading: Double? = null
        while (t < 3600) {
            t += 1.0
            val st = sim.step(1.0)
            val p = st.lat to st.lon
            if (NavRoute.metres(last, p) > 3.0) { heading = NavRoute.bearing(last, p); last = p }
            if (d.onTick(t, st.lat, st.lon, heading, st.speedMs)) said++
            if (st.arrived) break
        }
        return said
    }

    @Test fun legalRoutesAcrossTheDemoAreaNeverWarn() {
        val trips = listOf(
            (12.9655 to 77.5900) to (12.9850 to 77.6100),
            (12.9850 to 77.6100) to (12.9655 to 77.5900),
            (12.9620 to 77.6100) to (12.9880 to 77.5880),
            (12.9750 to 77.5870) to (12.9750 to 77.6130),
        )
        for ((a, b) in trips) {
            val r = router.route(a.first, a.second, b.first, b.second, Level.COOL, 0, 12 * 60, nowMs = 0L, sunUp = false)!!
            val pts = ArrayList<Pair<Double, Double>>(); r.arcs.forEach { pts += g.arcPolyline(it) }
            val d = WrongWayDetector(g)
            assertEquals("trip $a -> $b", 0, drive(d, NavRoute(pts)))
            assertTrue("trip $a -> $b wrong metres ${d.wrongM}", d.wrongM < 40.0)
        }
    }

    @Test fun ridingALongOneWayBackwardsWarns() {
        // the longest one-way street with no parallel road beside it, ridden against its direction
        fun mid(e: Int): Pair<Double, Double> { val q = g.edgeGeom[e]; val i = (q.size / 4) * 2; return q[i] / 1e6 to q[i + 1] / 1e6 }
        val single = (0 until g.edgeCount).filter { g.edgeOneway[it] != 0 && g.edgeLenM[it] > 120.0 }
            .filter { val m = mid(it); g.edgeHitsWithin(m.first, m.second, WrongWayDetector.MATCH_M).size == 1 }
        val all = (0 until g.edgeCount).count { g.edgeOneway[it] != 0 && g.edgeLenM[it] > 120.0 }
        File("build/wrong_way_coverage.txt").writeText("one-way edges over 120 m: $all, with no parallel road: ${single.size}\n")
        val e = single.maxBy { g.edgeLenM[it] }
        val geo = g.edgeGeom[e]
        var pts = (0 until geo.size step 2).map { geo[it] / 1e6 to geo[it + 1] / 1e6 }
        if (g.edgeOneway[e] > 0) pts = pts.reversed()
        val d = WrongWayDetector(g)
        assertTrue("edge $e, ${g.edgeLenM[e]} m", g.edgeLenM[e] > 120.0)
        assertEquals(1, drive(d, NavRoute(pts)))
        assertEquals(1, d.stretches)
    }

    @Test fun mostOneWayLengthCanWarn() {
        // walk every one-way edge backwards in 10 m steps and count the length where the warning would fire
        val d = WrongWayDetector(g)
        var total = 0.0; var warnable = 0.0
        for (e in 0 until g.edgeCount) {
            if (g.edgeOneway[e] == 0) continue
            val q = g.edgeGeom[e]
            for (i in 0 until q.size - 2 step 2) {
                val a = q[i] / 1e6 to q[i + 1] / 1e6; val b = q[i + 2] / 1e6 to q[i + 3] / 1e6
                val len = NavRoute.metres(a, b); if (len < 1.0) continue
                val back = (NavRoute.bearing(a, b) + if (g.edgeOneway[e] > 0) 180.0 else 0.0) % 360.0
                val n = maxOf(1, (len / 10.0).toInt())
                for (k in 0 until n) {
                    val f = (k + 0.5) / n
                    total += len / n
                    if (d.isWrongWay(a.first + (b.first - a.first) * f, a.second + (b.second - a.second) * f, back)) warnable += len / n
                }
            }
        }
        File("build/wrong_way_length.txt").writeText("one-way length %.1f km, warnable %.1f km (%.0f%%)\n".format(total / 1000, warnable / 1000, 100 * warnable / total))
        assertTrue(warnable / total > 0.3)
    }
}
