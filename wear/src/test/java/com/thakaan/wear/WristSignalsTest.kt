package com.thakaan.wear

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class WristSignalsTest {

    @Test fun pulseSendsTheMedianOfCleanSamplesOnly() {
        val p = WristPulse(windowMs = 10_000, minClean = 3)
        var out: WristPulseSummary? = null
        val samples = listOf(100.0 to 3, 104.0 to 3, 250.0 to 3, 60.0 to 0, 102.0 to 2)
        samples.forEachIndexed { i, (bpm, acc) -> out = p.onSample(i * 2_500L, bpm, acc) ?: out }
        assertNotNull(out)
        assertEquals(102.0, out!!.bpm, 1e-9)
        assertEquals(3.0 / 5.0, out!!.quality, 1e-9)
    }

    @Test fun aNoisyWindowSendsNothing() {
        val p = WristPulse(windowMs = 10_000, minClean = 5)
        var out: WristPulseSummary? = null
        for (i in 0..10) out = p.onSample(i * 1_000L, 90.0, if (i % 3 == 0) 2 else 0) ?: out
        assertNull(out)
    }

    @Test fun impactThenStillnessIsAFall() {
        val f = WristFall()
        var fired = 0
        assertFalse(f.onAccel(0, 0.0, 0.0, 9.8))
        if (f.onAccel(100, 20.0, 20.0, 9.8)) fired++
        var t = 200L
        while (t < 12_000) { if (f.onAccel(t, 0.1, 0.2, 9.8 + 0.3 * sin(t / 300.0))) fired++; t += 20 }
        assertEquals(1, fired)
    }

    @Test fun clappingOrHammeringAndCarryingOnIsNotAFall() {
        val f = WristFall()
        var fired = false
        var t = 0L
        while (t < 30_000) {
            val hit = if (t % 1_000 == 0L) 35.0 else 0.0
            if (f.onAccel(t, hit, 6.0 * sin(2 * PI * 1.5 * t / 1000.0), 9.8)) fired = true
            t += 20
        }
        assertFalse(fired)
    }

    @Test fun oneFallFiresOnceThenCoolsDown() {
        val f = WristFall(cooldownMs = 60_000)
        var count = 0
        var t = 0L
        repeat(2) {
            if (f.onAccel(t, 30.0, 0.0, 9.8)) count++
            t += 100
            val end = t + 10_000
            while (t < end) { if (f.onAccel(t, 0.0, 0.0, 9.8)) count++; t += 20 }
        }
        assertTrue(count == 1)
    }
}
