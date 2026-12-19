package com.thakaan.ride

import com.thakaan.risk.Lang
import com.thakaan.risk.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RideGuardTest {
    private val moving = 8.0
    private val still = 0.0

    @Test fun coolAndAlertRiderHearsNothing() {
        val g = RideGuard()
        repeat(300) { assertNull(g.onTick(it.toDouble(), moving, Level.WARMING, false)) }
    }

    @Test fun drowsyWhileMovingIsToldToPullOverThenRemindedEveryMinute() {
        val g = RideGuard()
        val said = (0..130).mapNotNull { t -> g.onTick(t.toDouble(), moving, Level.COOL, t == 5)?.let { t to it.kind } }
        assertEquals(listOf(5 to GuardSayKind.PULL_OVER, 65 to GuardSayKind.PULL_OVER_AGAIN, 125 to GuardSayKind.PULL_OVER_AGAIN), said)
        assertEquals(2, g.ignored)
    }

    @Test fun stoppingIsAcknowledgedOnceAndClearsDrowsiness() {
        val g = RideGuard()
        g.onTick(0.0, moving, Level.COOL, true)
        val said = (1..40).mapNotNull { t -> g.onTick(t.toDouble(), still, Level.COOL, false)?.kind }
        assertEquals(listOf(GuardSayKind.STOPPED), said)
        // riding off again after the rest: drowsiness was cleared, so no warning
        repeat(100) { assertNull(g.onTick(41.0 + it, moving, Level.COOL, false)) }
    }

    @Test fun moreUrgentReasonIsSaidAtOnce() {
        val g = RideGuard()
        assertEquals(PullOverReason.STRAINED, g.onTick(0.0, moving, Level.STRAINED, false)!!.reason)
        val s = g.onTick(5.0, moving, Level.DANGER, false)!!
        assertEquals(GuardSayKind.PULL_OVER, s.kind); assertEquals(PullOverReason.DANGER, s.reason)
    }

    @Test fun noSpeedReadingCountsAsMoving() {
        val g = RideGuard()
        assertEquals(GuardSayKind.PULL_OVER, g.onTick(0.0, null, Level.DANGER, false)!!.kind)
    }

    @Test fun everyLineInEveryLanguageExistsAndPullOverLinesStateTheirTimeCost() {
        for (lang in Lang.entries) for (r in PullOverReason.entries) {
            val line = RideLines.line(GuardSay(GuardSayKind.PULL_OVER, r), lang)
            val minutes = when (r) { PullOverReason.DANGER -> RideFitness.REST_DANGER_MIN; PullOverReason.SLEEP_CLOCK -> RideFitness.NAP_MIN; else -> RideFitness.REST_MIN }
            assertTrue("$lang $r states its minutes", line.contains(minutes.toString()))
            assertTrue(RideLines.line(GuardSay(GuardSayKind.PULL_OVER_AGAIN, r), lang).length > line.length)
        }
        for (lang in Lang.entries) assertTrue(RideLines.line(GuardSay(GuardSayKind.STOPPED, null), lang).isNotBlank())
    }

    @Test fun sleepClockAsksForANapAndRepeatsOnlyEveryFifteenMinutes() {
        val g = RideGuard()
        val said = (0..1000).mapNotNull { t -> g.onTick(t.toDouble(), moving, Level.COOL, false, sleepClockRisk = true)?.let { t to it.kind } }
        assertEquals(listOf(0 to GuardSayKind.PULL_OVER, 900 to GuardSayKind.PULL_OVER_AGAIN), said)
        assertEquals(1, g.ignored)
        assertTrue(RideLines.line(GuardSay(GuardSayKind.PULL_OVER, PullOverReason.SLEEP_CLOCK), Lang.EN).contains("${RideFitness.NAP_MIN} minutes"))
    }

    @Test fun sleepClockDoesNotNagAfterEveryStop() {
        val g = RideGuard()
        assertEquals(PullOverReason.SLEEP_CLOCK, g.onTick(0.0, moving, Level.COOL, false, true)!!.reason)
        (1..20).forEach { g.onTick(it.toDouble(), still, Level.COOL, false, true) }
        repeat(100) { assertNull(g.onTick(30.0 + it, moving, Level.COOL, false, true)) }
    }

    @Test fun cameraDrowsinessOutranksTheSleepClock() {
        val g = RideGuard()
        g.onTick(0.0, moving, Level.COOL, false, true)
        val s = g.onTick(5.0, moving, Level.COOL, true, true)!!
        assertEquals(GuardSayKind.PULL_OVER, s.kind); assertEquals(PullOverReason.DROWSY, s.reason)
    }

    @Test fun everyLanguageHasASleepClockLine() {
        for (l in Lang.values()) assertTrue(RideLines.line(GuardSay(GuardSayKind.PULL_OVER, PullOverReason.SLEEP_CLOCK), l).isNotBlank())
    }
}
