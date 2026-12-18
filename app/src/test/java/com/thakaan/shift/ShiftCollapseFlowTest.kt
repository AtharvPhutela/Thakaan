package com.thakaan.shift

import com.thakaan.core.Provenance
import com.thakaan.exposure.Wbgt
import com.thakaan.exposure.WeatherCache
import com.thakaan.motion.ImuBuilder
import com.thakaan.risk.Answer
import com.thakaan.risk.Rung
import com.thakaan.sensorhub.Reading
import com.thakaan.sensorhub.Stream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset

/** The whole collapse path through the real shift engine: fall, countdown, "I'm OK", Get-Up Vote, escalation ladder. */
class ShiftCollapseFlowTest {
    private val weather = WeatherCache.fromOpenMeteoJson(File("../assets/weather/bengaluru_open-meteo.json").readText())
    private val start = LocalDateTime.of(2026, 10, 10, 11, 0).toEpochSecond(ZoneOffset.ofHoursMinutes(5, 30))
    private fun engine() = ShiftEngine(ShiftConfig(start), weather, Wbgt { doubleArrayOf(0.0, 29.0, 44.0, 25.0, 1.5) })

    private val lying = doubleArrayOf(1.0, 0.0, 0.0)
    private val upright = doubleArrayOf(0.0, 1.0, 0.0)

    /** Feeds a phase and returns its snapshots. [until] stops early (and returns) once it is true for a snapshot. */
    private fun feed(e: ShiftEngine, b: ImuBuilder, until: (ShiftSnapshot) -> Boolean = { false }): List<ShiftSnapshot> {
        val out = ArrayList<ShiftSnapshot>()
        for (s in b.samples) {
            e.onReading(Reading(Stream.GYRO, s.tNanos, floatArrayOf(s.gx.toFloat(), s.gy.toFloat(), s.gz.toFloat()), Provenance.REAL))
            e.onReading(Reading(Stream.ACCEL, s.tNanos, floatArrayOf(s.ax.toFloat(), s.ay.toFloat(), s.az.toFloat()), Provenance.REAL))?.let {
                out += it
                if (until(it)) return out
            }
        }
        return out
    }

    private fun next(prev: List<ShiftSnapshot>, dir: DoubleArray) =
        ImuBuilder(startNanos = prev.last().tNanos + 10_000_000L).also { it.dir = dir }

    /** Walk, fall, lie still until the countdown is down to [answerAtSecondsLeft]. */
    private fun fallAndWait(e: ShiftEngine, answerAtSecondsLeft: Int): List<ShiftSnapshot> {
        val pre = feed(e, ImuBuilder().walking(30.0).fall(lying).idle(40.0, noise = 0.004))
        { it.collapseSecondsLeft in 1..answerAtSecondsLeft }
        assertTrue("the countdown started", pre.any { it.collapseSecondsLeft > 0 })
        return pre
    }

    @Test fun haanButStillLyingDownBecomesABuddyCheckAndAsksTheCrew() {
        val e = engine()
        val pre = fallAndWait(e, answerAtSecondsLeft = 8) // a slow answer: the reply voter says "not up"
        e.confirmSafe()
        val after = feed(e, next(pre, lying).idle(75.0, noise = 0.004))
        assertTrue("verifying while the body votes", after.any { it.collapseStage == "verifying" })
        val last = after.last()
        assertEquals("buddy_check", last.collapseStage)
        assertFalse(last.collapseAlarm)
        assertNotNull(last.escalation)
        assertEquals(listOf(Rung.CREW), e.drainAsks())
        e.onHelperAnswer(Rung.CREW, Answer.COMING)
        val later = feed(e, next(after, lying).idle(3.0, noise = 0.004))
        assertEquals(Rung.CREW, later.last().escalation?.coming)
        e.resolveCollapse()
        assertNull(feed(e, next(later, lying).idle(2.0, noise = 0.004)).last().escalation)
    }

    @Test fun haanAndWalkingAwayClearsWithNobodyAsked() {
        val e = engine()
        val pre = fallAndWait(e, answerAtSecondsLeft = 8)
        e.confirmSafe()
        val after = feed(e, next(pre, upright).walking(40.0))
        assertNull(after.last().collapseStage)
        assertFalse(after.last().collapseAlarm)
        assertTrue(e.drainAsks().isEmpty())
    }

    @Test fun noAnswerRaisesTheAlarmAndAsksCrewAndSupervisorTogether() {
        val e = engine()
        val pre = fallAndWait(e, answerAtSecondsLeft = 15)
        val after = feed(e, next(pre, lying).idle(20.0, noise = 0.004))
        assertTrue(after.last().collapseAlarm)
        assertEquals(listOf(Rung.CREW, Rung.SUPERVISOR), e.drainAsks())
        assertTrue(after.last().driverCodes.contains("collapse") || after.last().level >= com.thakaan.risk.Level.STRAINED)
    }

    @Test fun aWatchFallStartsTheSameCountdown() {
        val e = engine()
        val pre = feed(e, ImuBuilder().walking(20.0))
        e.onWristFall()
        val after = feed(e, next(pre, upright).walking(2.0))
        assertTrue(after.last().collapseSecondsLeft > 0)
    }
}
