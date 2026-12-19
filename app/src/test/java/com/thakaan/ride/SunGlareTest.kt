package com.thakaan.ride

import com.thakaan.exposure.Sun
import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SunGlareTest {
    private val eveningSunWest = Sun(azimuthDeg = 270.0, elevationDeg = 10.0)

    @Test fun ridingWestIntoAnEveningSunIsGlareAhead() {
        assertEquals(10.0, SunGlare.angleDeg(eveningSunWest, 270.0), 1e-6)
        assertEquals(GlareSide.AHEAD, SunGlare.side(eveningSunWest, 270.0))
    }

    @Test fun ridingEastWithTheSunBehindWarnsAboutOncomingDrivers() {
        assertEquals(GlareSide.BEHIND, SunGlare.side(eveningSunWest, 90.0))
    }

    @Test fun crossingTheSunOrAHighSunOrNightIsNoGlare() {
        assertNull(SunGlare.side(eveningSunWest, 0.0))
        assertNull(SunGlare.side(Sun(270.0, 40.0), 270.0))
        assertNull(SunGlare.side(Sun(270.0, -2.0), 270.0))
    }

    @Test fun anglesWrapAroundNorth() {
        val s = Sun(350.0, 5.0)
        assertTrue(SunGlare.angleDeg(s, 10.0) < 21.0)
        assertEquals(GlareSide.AHEAD, SunGlare.side(s, 10.0))
    }

    @Test fun warnsOnceWhenGlareStartsAndStaysQuietForTenMinutes() {
        val w = GlareWarner()
        assertNull(w.onTick(0.0, 8.0, eveningSunWest, 0.0))
        assertEquals(GlareSide.AHEAD, w.onTick(1.0, 8.0, eveningSunWest, 270.0))
        assertNull("same glare, no repeat", w.onTick(2.0, 8.0, eveningSunWest, 270.0))
        assertNull(w.onTick(3.0, 8.0, eveningSunWest, 0.0))
        assertNull("a bend back into the sun within 10 min is quiet", w.onTick(60.0, 8.0, eveningSunWest, 270.0))
        assertNull(w.onTick(700.0, 8.0, eveningSunWest, 0.0))
        assertEquals(GlareSide.AHEAD, w.onTick(701.0, 8.0, eveningSunWest, 270.0))
    }

    @Test fun stoppedOrNoSpeedOrNoHeadingSaysNothing() {
        val w = GlareWarner()
        assertNull(w.onTick(0.0, 0.0, eveningSunWest, 270.0))
        assertNull(w.onTick(1.0, null, eveningSunWest, 270.0))
        assertNull(w.onTick(2.0, 8.0, eveningSunWest, null))
        assertNull(w.onTick(3.0, 8.0, null, 270.0))
    }

    @Test fun everyLanguageHasBothLinesAndEachStatesItsTimeCost() {
        for (l in Lang.values()) for (s in GlareSide.values()) assertTrue(GlareLines.line(s, l).isNotBlank())
        assertTrue(GlareLines.line(GlareSide.AHEAD, Lang.EN).contains("less than a minute"))
    }
}
