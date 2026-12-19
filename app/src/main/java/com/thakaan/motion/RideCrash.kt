package com.thakaan.motion

/**
 * Starting thresholds for a two-wheeler crash. Design values, not tuned on real crashes: they need staged drops of a mounted
 * phone and logged rides over potholes and speed breakers before anyone quotes an accuracy.
 */
data class RideCrashRules(
    val ridingMs: Double = 4.2,        // 15 km/h: below this a fall is a tip-over at a stop, which CollapseDetector covers
    val ridingLookbackMs: Long = 5_000,
    val impactMs2: Double = 29.4,      // 3 g: hard braking stays well under 1 g; potholes can pass it, so the stop rule decides
    val stoppedMs: Double = 1.0,
    val stopWithinMs: Long = 5_000,    // a crashed bike is still within a few seconds of the impact
    val resumeMs: Double = 2.5,        // a fix at or above this after the stop window means the rider rode on (pothole)
    val holdMs: Long = 8_000,          // how long after the impact the rider must still not be riding
    val cooldownMs: Long = 60_000,
)

/**
 * Detects a likely crash while riding: the rider was moving at riding speed, the phone felt a hard impact, and the rider then
 * stopped and stayed stopped. Unlike [CollapseDetector] it does not wait for the body to lie still: a conscious rider who is
 * hurt still moves, and that rider needs the question most.
 *
 * It only starts the spoken "are you OK" countdown; it never raises the alarm by itself, so a false trigger costs one tap.
 * Fail-safe: if GPS goes quiet after the impact (a phone face down under the bike often loses its fix), missing speed is not
 * read as "rode on". The only thing that cancels a candidate is a fresh fix showing riding speed again.
 *
 * Known false triggers: the phone falling off its mount at speed and landing on the road (impact, then the phone's own speed is
 * zero). Known misses: a crash below 15 km/h, and a crash with no GPS fix in the seconds before it.
 */
class RideCrashDetector(private val rules: RideCrashRules = RideCrashRules()) {
    private var lastRidingAtMs: Long? = null
    private var impactAtMs: Long? = null
    private var stoppedSeen = false
    private var lastFiredMs: Long? = null

    /** Feed each GPS fix: its time and speed in m/s (null when the fix has no speed). */
    fun onSpeed(tMs: Long, speedMs: Double?) {
        if (speedMs == null) return
        val impact = impactAtMs
        if (impact == null) {
            if (speedMs >= rules.ridingMs) lastRidingAtMs = tMs
            return
        }
        val since = tMs - impact
        if (since < 0) return
        if (speedMs <= rules.stoppedMs) stoppedSeen = true
        // riding speed after the stop window: the bike carried on, so it was a pothole or a speed breaker
        if (since > rules.stopWithinMs && speedMs >= rules.resumeMs) clear(tMs, speedMs)
        else if (since <= rules.stopWithinMs && speedMs >= rules.ridingMs && !stoppedSeen && since > 2_000) clear(tMs, speedMs)
    }

    /** Feed accelerometer magnitude (m/s², gravity included). */
    fun onAccel(tMs: Long, magnitudeMs2: Double) {
        if (impactAtMs != null || magnitudeMs2 < rules.impactMs2) return
        val riding = lastRidingAtMs?.let { tMs - it in 0..rules.ridingLookbackMs } == true
        val cooled = lastFiredMs?.let { tMs - it >= rules.cooldownMs } ?: true
        if (riding && cooled) { impactAtMs = tMs; stoppedSeen = false }
    }

    /** Call about once a second. True exactly once per detected crash. */
    fun poll(nowMs: Long): Boolean {
        val impact = impactAtMs ?: return false
        if (nowMs - impact < rules.holdMs) return false
        impactAtMs = null; lastRidingAtMs = null; stoppedSeen = false
        lastFiredMs = nowMs
        return true
    }

    /** True while an impact is being watched. */
    val watching: Boolean get() = impactAtMs != null

    private fun clear(tMs: Long, speedMs: Double) {
        impactAtMs = null; stoppedSeen = false
        lastRidingAtMs = if (speedMs >= rules.ridingMs) tMs else null
    }
}
