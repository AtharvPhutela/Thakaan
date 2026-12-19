package com.thakaan.wear

import kotlin.math.sqrt

/** One wrist pulse summary: the median of the clean samples in a window, and the share of samples that were clean. */
class WristPulseSummary(val bpm: Double, val quality: Double, val tMs: Long)

/**
 * Summarises the watch's heart-rate sensor into one reading per window. Wrist optical pulse in heat and sweat is noisy, so
 * only samples the sensor itself rates medium or high accuracy count, and a window with too few of them sends nothing.
 * Sending nothing is safe: on the phone a missing reading never lowers the level.
 */
class WristPulse(private val windowMs: Long = 30_000, private val minClean: Int = 5) {
    private val clean = ArrayList<Double>()
    private var total = 0
    private var start: Long? = null

    /** [accuracy] is the Android sensor accuracy (0 unreliable, 1 low, 2 medium, 3 high). */
    fun onSample(tMs: Long, bpm: Double, accuracy: Int): WristPulseSummary? {
        val s = start ?: tMs.also { start = it }
        total++
        if (accuracy >= 2 && bpm in 30.0..220.0) clean += bpm
        if (tMs - s < windowMs) return null
        val out = if (clean.size >= minClean) WristPulseSummary(median(clean), clean.size.toDouble() / total, tMs) else null
        clean.clear(); total = 0; start = tMs
        return out
    }

    private fun median(xs: List<Double>): Double {
        val v = xs.sorted(); val n = v.size
        return if (n % 2 == 1) v[n / 2] else (v[n / 2 - 1] + v[n / 2]) / 2.0
    }
}

/**
 * A second fall signal from the wrist: a hard impact, then a few seconds without big arm movement. It only ever starts the
 * phone's spoken countdown; the phone's Get-Up Vote and escalation ladder decide everything after that. A wrist moves even
 * when the body is down (the moving-arm case), so the stillness test here is looser than the phone's.
 */
class WristFall(
    private val impactMs2: Double = 28.0,
    private val settleMs: Long = 1_500,
    private val calmMs: Long = 6_000,
    private val calmStd: Double = 1.2,
    private val cooldownMs: Long = 60_000,
) {
    private var impactAt: Long? = null
    private var lastEvent = Long.MIN_VALUE / 2
    private val window = ArrayDeque<Pair<Long, Double>>()

    /** Returns true exactly once per suspected fall. */
    fun onAccel(tMs: Long, ax: Double, ay: Double, az: Double): Boolean {
        val mag = sqrt(ax * ax + ay * ay + az * az)
        val at = impactAt
        if (at == null) {
            if (mag >= impactMs2 && tMs - lastEvent >= cooldownMs) { impactAt = tMs; window.clear() }
            return false
        }
        if (tMs - at < settleMs) return false
        window.addLast(tMs to mag)
        while (window.isNotEmpty() && tMs - window.first().first > calmMs) window.removeFirst()
        val span = window.last().first - window.first().first
        val mean = window.sumOf { it.second } / window.size
        val std = sqrt(window.sumOf { (it.second - mean) * (it.second - mean) } / window.size)
        if (std > calmStd * 2.5) { impactAt = null; return false } // walking or working on: not a fall
        if (span >= calmMs - 100 && std <= calmStd) { impactAt = null; lastEvent = tMs; return true }
        return false
    }
}
