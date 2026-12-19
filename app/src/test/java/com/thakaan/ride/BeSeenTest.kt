package com.thakaan.ride

import com.thakaan.exposure.Sun
import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BeSeenTest {
    private fun sun(el: Double) = Sun(270.0, el)

    @Test fun lightFollowsTheSunsElevation() {
        assertEquals(Light.DAY, BeSeen.light(sun(30.0)))
        assertEquals(Light.LOW, BeSeen.light(sun(3.0)))
        assertEquals(Light.LOW, BeSeen.light(sun(-4.0)))
        assertEquals(Light.DARK, BeSeen.light(sun(-10.0)))
    }

    @Test fun saysOnceAtDuskAndOnceMoreWhenItGetsDark() {
        val a = BeSeenAdvisor()
        assertNull(a.onTick(8.0, sun(20.0)))
        assertEquals(Light.LOW, a.onTick(8.0, sun(4.0)))
        assertNull(a.onTick(8.0, sun(2.0)))
        assertNull(a.onTick(8.0, sun(5.0)))
        assertEquals(Light.DARK, a.onTick(8.0, sun(-7.0)))
        assertNull(a.onTick(8.0, sun(-20.0)))
    }

    @Test fun startingInTheDarkSaysTheDarkLineOnly() {
        val a = BeSeenAdvisor()
        assertEquals(Light.DARK, a.onTick(8.0, sun(-30.0)))
        assertNull(a.onTick(8.0, sun(-2.0)))
    }

    @Test fun silentWhenStoppedOrWithoutGps() {
        val a = BeSeenAdvisor()
        assertNull(a.onTick(0.0, sun(-30.0)))
        assertNull(a.onTick(null, sun(-30.0)))
        assertNull(a.onTick(8.0, null))
        assertEquals(Light.DARK, a.onTick(8.0, sun(-30.0)))
    }

    @Test fun everyLanguageHasBothLines() {
        for (l in Lang.values()) for (x in listOf(Light.LOW, Light.DARK)) assertTrue(BeSeenLines.line(x, l).isNotBlank())
        assertTrue(BeSeenLines.CARD.contains("37%"))
    }
}
