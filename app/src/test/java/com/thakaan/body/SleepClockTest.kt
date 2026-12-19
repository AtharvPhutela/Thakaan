package com.thakaan.body

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepClockTest {
    @Test fun eightHoursOfSleepGivesThePapersWakingValue() {
        assertEquals(14.0, SleepClock.sOnWaking(8.0), 0.01) // Åkerstedt et al. 2004: Sa = 14
        assertTrue("less sleep, less recovery", SleepClock.sOnWaking(4.0) < SleepClock.sOnWaking(6.0))
    }

    @Test fun theBodyClockPeaksLateAfternoonAndBottomsOutBeforeDawn() {
        assertEquals(2.5, SleepClock.c(16.8), 1e-9)
        assertEquals(-2.5, SleepClock.c(4.8), 1e-9)
    }

    @Test fun wellRestedRiderIsAlertAfterLunchAndSleepyAtThreeInTheMorning() {
        // woke 07:00 after 8 h
        assertEquals(13.3, SleepClock.alertness(8.0, 7.0, 14.0), 0.05)
        assertEquals(5.9, SleepClock.alertness(8.0, 20.0, 3.0), 0.05)
        assertTrue(SleepClock.alertness(8.0, 20.0, 3.0) < SleepClock.RISK)
    }

    @Test fun riskLineIsCrossedAroundOneInTheMorningAfterANormalNight() {
        val m = SleepClock.minutesUntilRisk(8.0, 7.0, 14.0)!!   // from 14:00
        assertTrue("about 01:15, got +$m min", m in 640..700)
    }

    @Test fun shortSleepBringsTheRiskLineForward() {
        val rested = SleepClock.minutesUntilRisk(8.0, 7.0, 14.0)!!
        val short = SleepClock.minutesUntilRisk(4.0, 7.0, 14.0)!!
        assertTrue("$short < $rested", short < rested)
    }

    @Test fun nightRiderIsAtRiskBeforeDawn() {
        val s = SleepState(sleptHours = 7.0, wokeAtMin = 14 * 60)
        assertFalse(s.atRisk(22 * 60))
        assertTrue(s.atRisk(4 * 60))
        assertEquals(14.0, s.hoursAwake(4 * 60), 1e-9)
    }

    @Test fun lineSaysWhenTheRiskStarts() {
        val s = SleepState(8.0, 7 * 60)
        assertTrue(s.line(14 * 60), s.line(14 * 60).startsWith("Sleep clock: alert until about 01:"))
        assertEquals("Sleep clock: in the sleepy zone now", s.line(3 * 60))
    }

    @Test fun aRiderJustUpIsNotAtRiskForHours() {
        assertNull(SleepClock.minutesUntilRisk(8.0, 0.5, 7.5, horizonMin = 6 * 60))
        assertNotNull(SleepClock.minutesUntilRisk(8.0, 0.5, 7.5))
    }
}
