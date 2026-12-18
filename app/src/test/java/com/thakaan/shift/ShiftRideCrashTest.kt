package com.thakaan.shift

import com.thakaan.core.Provenance
import com.thakaan.exposure.Wbgt
import com.thakaan.exposure.WeatherCache
import com.thakaan.motion.CollapseKind
import com.thakaan.motion.ImuBuilder
import com.thakaan.sensorhub.Reading
import com.thakaan.sensorhub.Stream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset

/** A road crash through the real shift engine: riding at speed, an impact, then stopped. */
class ShiftRideCrashTest {
    private val weather = WeatherCache.fromOpenMeteoJson(File("../assets/weather/bengaluru_open-meteo.json").readText())
    private val start = LocalDateTime.of(2026, 10, 10, 11, 0).toEpochSecond(ZoneOffset.ofHoursMinutes(5, 30))
    private fun engine() = ShiftEngine(ShiftConfig(start), weather, Wbgt { doubleArrayOf(0.0, 29.0, 44.0, 25.0, 1.5) })
    private val upright = doubleArrayOf(0.0, 1.0, 0.0)

    /** Feeds IMU samples with a 1 Hz GPS fix whose speed comes from [speedAt] (seconds since start). */
    private fun ride(e: ShiftEngine, b: ImuBuilder, speedAt: (Double) -> Double): List<ShiftSnapshot> {
        val out = ArrayList<ShiftSnapshot>()
        val t0 = b.samples.first().tNanos
        var nextFix = t0
        for (s in b.samples) {
            if (s.tNanos >= nextFix) {
                val sec = (s.tNanos - t0) / 1e9
                e.onReading(Reading(Stream.GNSS, s.tNanos, floatArrayOf(12.9716f, 77.5946f, 5f, speedAt(sec).toFloat()), Provenance.REAL))
                nextFix += 1_000_000_000L
            }
            e.onReading(Reading(Stream.GYRO, s.tNanos, floatArrayOf(s.gx.toFloat(), s.gy.toFloat(), s.gz.toFloat()), Provenance.REAL))
            e.onReading(Reading(Stream.ACCEL, s.tNanos, floatArrayOf(s.ax.toFloat(), s.ay.toFloat(), s.az.toFloat()), Provenance.REAL))?.let { out += it }
        }
        return out
    }

    @Test fun crashAtSpeedThenWalkingAboutStartsTheCountdownAsACrash() {
        val e = engine()
        // ride 20 s at 30 km/h, crash, then the rider moves about (so the lie-still collapse rule cannot fire)
        val b = ImuBuilder().also { it.dir = upright }.riding(20.0).fall(upright, impact = 45.0).walking(20.0, amp = 1.5)
        val snaps = ride(e, b) { sec -> if (sec < 20.2) 8.3 else 0.4 }
        assertTrue("the countdown started", snaps.any { it.collapseSecondsLeft > 0 })
        assertEquals(CollapseKind.CRASH, e.countdown.trigger)
    }

    @Test fun potholeWhileRidingOnDoesNotStartTheCountdown() {
        val e = engine()
        val b = ImuBuilder().also { it.dir = upright }.riding(15.0).fall(upright, impact = 45.0).riding(25.0)
        val snaps = ride(e, b) { 8.3 }
        assertTrue(snaps.none { it.collapseSecondsLeft > 0 })
    }
}
