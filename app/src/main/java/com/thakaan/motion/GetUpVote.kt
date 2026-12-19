package com.thakaan.motion

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * What a "haan" after a collapse turns into once the body has had its say.
 *  CLEAR   - the worker said fine and enough body votes agree: nobody is told.
 *  CHECK   - the worker said fine but the body did not confirm it: ask a crew buddy to look (the third exit).
 *  HELP    - the worker asked for help: straight to the alarm.
 *  UNKNOWN - the phone was put down or dropped, so the body cannot be read: nobody is alerted, the worker is asked again.
 */
enum class GetUpTier { CLEAR, CHECK, HELP, UNKNOWN }

enum class BodyVote { UP, DOWN, ABSTAIN }

data class GetUpRules(
    val windowMs: Long = 60_000,
    /** Steps after the answer that count as walking away. */
    val minSteps: Int = 6,
    /** The phone's long axis must stay within this angle of vertical (pocket or hand, upright body) ... */
    val uprightMaxTiltDeg: Double = 35.0,
    /** ... for this long without a break. */
    val uprightHoldMs: Long = 15_000,
    /** An answer this fast after the prompt reads as alert. Heat slows replies before it stops them. */
    val quickReplyMs: Long = 4_000,
    /** Lying flat and motionless this long: the phone is on a surface, not on a person. */
    val flatStillMs: Long = 20_000,
    val flatMaxTiltFromFaceDeg: Double = 10.0,
    val stillStd: Double = 0.05,
    /** A step is an accelerometer peak above this after a dip below [stepLow], at most one every [stepMinGapMs]. */
    val stepHigh: Double = 11.3,
    val stepLow: Double = 9.6,
    val stepMinGapMs: Long = 280,
)

/**
 * The Get-Up Vote. The worker's words are one vote; three body voters decide whether to believe them.
 *  V1 steps    - at least [GetUpRules.minSteps] steps inside the window.
 *  V2 upright  - the phone held near vertical for [GetUpRules.uprightHoldMs], as it is in a pocket of someone standing.
 *  V3 reply    - the answer came within [GetUpRules.quickReplyMs] of the prompt.
 * A voter with no data abstains, and an abstention counts as "not up". At Strained or Danger ([strict]) two votes are
 * needed to clear; otherwise one. Pure logic, no Android types, so it runs the same in a replay and in a unit test.
 */
class GetUpVote(
    private val startMs: Long,
    private val replyLatencyMs: Long?,
    private val strict: Boolean,
    private val rules: GetUpRules = GetUpRules(),
) {
    private var saidHurt = false
    private var steps = 0
    private var armed = true
    private var lastStepMs = Long.MIN_VALUE / 2
    private var uprightSince: Long? = null
    private var uprightHeld = false
    private var flatSince: Long? = null
    private var flatLong = false
    private val recent = ArrayDeque<Double>() // last second or so of magnitudes, for the stillness test

    /** "Madad", "help", a pain word, or the "I need help" button: overrides every body vote. */
    fun reportHurt() { saidHurt = true }

    /** A step from the platform step detector, when one is available; counted alongside the accelerometer peaks. */
    fun onStep(tMs: Long) { if (tMs >= startMs) steps++ }

    fun onAccel(tMs: Long, ax: Double, ay: Double, az: Double) {
        if (tMs < startMs || tMs > startMs + rules.windowMs) return
        val mag = sqrt(ax * ax + ay * ay + az * az)

        if (armed && mag > rules.stepHigh && tMs - lastStepMs >= rules.stepMinGapMs) { steps++; lastStepMs = tMs; armed = false }
        if (mag < rules.stepLow) armed = true

        recent.addLast(mag); while (recent.size > 50) recent.removeFirst()
        val still = recent.size >= 20 && std(recent) <= rules.stillStd
        if (mag < 1e-6) return

        val tiltFromVertical = Math.toDegrees(kotlin.math.acos((abs(ay) / mag).coerceIn(0.0, 1.0)))
        if (tiltFromVertical <= rules.uprightMaxTiltDeg && !still) {
            val since = uprightSince ?: tMs.also { uprightSince = it }
            if (tMs - since >= rules.uprightHoldMs) uprightHeld = true
        } else uprightSince = null

        val tiltFromFace = Math.toDegrees(kotlin.math.acos((abs(az) / mag).coerceIn(0.0, 1.0)))
        if (tiltFromFace <= rules.flatMaxTiltFromFaceDeg && still) {
            val since = flatSince ?: tMs.also { flatSince = it }
            if (tMs - since >= rules.flatStillMs) flatLong = true
        } else flatSince = null
    }

    fun votes(): List<BodyVote> = listOf(
        if (steps >= rules.minSteps) BodyVote.UP else if (steps > 0) BodyVote.DOWN else BodyVote.ABSTAIN,
        if (uprightHeld) BodyVote.UP else BodyVote.ABSTAIN,
        when { replyLatencyMs == null -> BodyVote.ABSTAIN; replyLatencyMs <= rules.quickReplyMs -> BodyVote.UP; else -> BodyVote.DOWN },
    )

    /** Null while the window is still open, unless the answer is already certain (hurt, or enough votes). */
    fun result(nowMs: Long): GetUpTier? {
        if (saidHurt) return GetUpTier.HELP
        val ups = votes().count { it == BodyVote.UP }
        val need = if (strict) 2 else 1
        if (ups >= need) return GetUpTier.CLEAR
        if (nowMs - startMs < rules.windowMs) return null
        return if (flatLong && steps == 0) GetUpTier.UNKNOWN else GetUpTier.CHECK
    }

    private fun std(xs: Collection<Double>): Double {
        val m = xs.average()
        return sqrt(xs.sumOf { (it - m) * (it - m) } / xs.size)
    }
}
