package com.thakaan.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RideCrashTest {
    /** Runs a 1 Hz GPS track ([speeds], m/s, null = no fix) with an optional impact at [impactAtSec]; returns the seconds it fired. */
    private fun run(speeds: List<Double?>, impactAtSec: Int?, impactMs2: Double = 40.0, d: RideCrashDetector = RideCrashDetector()): List<Int> {
        val fired = ArrayList<Int>()
        speeds.forEachIndexed { i, v ->
            val t = i * 1000L
            if (impactAtSec == i) d.onAccel(t + 500, impactMs2)
            d.onAccel(t + 100, 10.5)
            d.onSpeed(t, v)
            if (d.poll(t + 900)) fired += i
        }
        return fired
    }

    private fun riding(n: Int, v: Double = 8.0) = List(n) { v }
    private fun stopped(n: Int) = List(n) { 0.2 }

    @Test fun impactAtSpeedThenStoppedFiresOnce() {
        val fired = run(riding(10) + stopped(20), impactAtSec = 10)
        assertEquals(listOf(18), fired)
    }

    @Test fun riderWhoIsHurtButMovingStillCountsBecauseOnlySpeedMatters() {
        // walking pace around the bike after the crash: under the resume speed
        val fired = run(riding(10) + stopped(3) + List(15) { 1.4 }, impactAtSec = 10)
        assertEquals(1, fired.size)
    }

    @Test fun potholeAtSpeedDoesNotFire() {
        assertTrue(run(riding(30), impactAtSec = 10).isEmpty())
    }

    @Test fun shortStopThenRidingOnDoesNotFire() {
        // a hard stop at a speed breaker with a jolt, then away again within the hold time
        assertTrue(run(riding(10) + stopped(4) + riding(20), impactAtSec = 10).isEmpty())
    }

    @Test fun hardBrakingWithoutAnImpactDoesNotFire() {
        assertTrue(run(riding(10) + stopped(20), impactAtSec = 10, impactMs2 = 14.0).isEmpty())
    }

    @Test fun phoneDroppedWhileParkedDoesNotFire() {
        assertTrue(run(stopped(30), impactAtSec = 10).isEmpty())
    }

    @Test fun lostGpsAfterTheImpactStillFires() {
        // fail-safe: a phone face down under the bike loses its fix; missing speed is not read as "rode on"
        assertEquals(1, run(riding(10) + List<Double?>(20) { null }, impactAtSec = 10).size)
    }

    @Test fun secondImpactInsideTheCooldownIsIgnored() {
        val d = RideCrashDetector()
        val first = run(riding(10) + stopped(15), impactAtSec = 10, d = d)
        assertEquals(1, first.size)
        // the next track's clock restarts at 0, which is before the last firing: still inside the cooldown
        assertFalse(run(riding(10) + stopped(15), impactAtSec = 10, d = d).isNotEmpty())
    }
}
