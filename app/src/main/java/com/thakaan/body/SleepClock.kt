package com.thakaan.body

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp

/**
 * The sleep clock: predicted alertness from when the rider woke and how long they slept, with the Three-Process Model of
 * Alertness (Åkerstedt, Folkard and Portin, Aviation, Space, and Environmental Medicine 75(3), 2004). The same model is used to
 * check the shift plans of train drivers and airline crews. It needs no sensor, so it still works at night, under a helmet visor
 * and in rain, where the camera cannot see the eyes.
 *
 * Alertness = S + C on the model's 1 to 21 scale:
 * - S, sleep pressure, falls while awake: S = (Sa - L) e^(-0.0353 t) + L, with L = 2.4 and t hours awake.
 *   Sa, its value on waking, comes from the night's sleep: S' = U - (U - Sr) e^(-0.381 t), with U = 14.3, Sr = 7.96 at bedtime
 *   and t hours asleep (8 hours gives Sa = 14.0, the paper's default).
 * - C, the body clock: C = 2.5 cos((h - 16.8) pi / 12), h the hour of the day; it peaks in the late afternoon and bottoms out
 *   around 05:00. The 16.8 h phase is the model's default (Ingre et al., PLoS ONE 2014, e108679).
 * - Below [RISK] (7) the paper marks a sleepiness threshold: EEG alpha activity sharply increases there, sometimes doubling,
 *   and at 3 it describes extreme sleepiness, fighting sleep.
 *
 * Group-average parameters, not fitted to this rider; the model leaves out sleep inertia (W) and the afternoon dip (U).
 * A missing answer means no prediction, and the clock can only add a warning, never remove one.
 */
object SleepClock {
    const val LOWER = 2.4
    const val UPPER = 14.3
    const val S_AT_BEDTIME = 7.96
    const val WAKE_RATE = 0.0353
    const val SLEEP_RATE = 0.381
    const val C_AMPLITUDE = 2.5
    const val ACROPHASE_H = 16.8
    const val RISK = 7.0

    /** Sleep pressure on waking after [sleptHours] of sleep. */
    fun sOnWaking(sleptHours: Double): Double = UPPER - (UPPER - S_AT_BEDTIME) * exp(-SLEEP_RATE * sleptHours.coerceIn(0.0, 14.0))

    fun s(sleptHours: Double, hoursAwake: Double): Double = (sOnWaking(sleptHours) - LOWER) * exp(-WAKE_RATE * hoursAwake.coerceAtLeast(0.0)) + LOWER

    fun c(hourOfDay: Double): Double = C_AMPLITUDE * cos((hourOfDay - ACROPHASE_H) * PI / 12.0)

    fun alertness(sleptHours: Double, hoursAwake: Double, hourOfDay: Double): Double = s(sleptHours, hoursAwake) + c(hourOfDay)

    /**
     * Minutes from now until alertness first falls below [RISK], looking [horizonMin] ahead in 5-minute steps; 0 if it is below
     * already, null if it stays above for the whole horizon.
     */
    fun minutesUntilRisk(sleptHours: Double, hoursAwake: Double, hourOfDay: Double, horizonMin: Int = 18 * 60): Int? {
        var m = 0
        while (m <= horizonMin) {
            if (alertness(sleptHours, hoursAwake + m / 60.0, (hourOfDay + m / 60.0) % 24.0) < RISK) return m
            m += 5
        }
        return null
    }
}

/** One rider's sleep clock for today, from the check-in answers. */
class SleepState(val sleptHours: Double, val wokeAtMin: Int) {
    /** Hours since waking at [nowMinOfDay] (minutes after midnight). A wake time later than now means yesterday. */
    fun hoursAwake(nowMinOfDay: Int): Double {
        val d = nowMinOfDay - wokeAtMin
        return (if (d >= 0) d else d + 24 * 60) / 60.0
    }

    fun alertness(nowMinOfDay: Int): Double = SleepClock.alertness(sleptHours, hoursAwake(nowMinOfDay), nowMinOfDay / 60.0)

    fun atRisk(nowMinOfDay: Int): Boolean = alertness(nowMinOfDay) < SleepClock.RISK

    fun minutesUntilRisk(nowMinOfDay: Int): Int? = SleepClock.minutesUntilRisk(sleptHours, hoursAwake(nowMinOfDay), nowMinOfDay / 60.0)

    /** A short line for the screen, for example "Sleep clock: alert until about 23:40" or "Sleep clock: in the sleepy zone now". */
    fun line(nowMinOfDay: Int): String = when (val m = minutesUntilRisk(nowMinOfDay)) {
        0 -> "Sleep clock: in the sleepy zone now"
        null -> "Sleep clock: alert for the rest of the day"
        else -> {
            val at = ((nowMinOfDay + m) % (24 * 60))
            "Sleep clock: alert until about %02d:%02d".format(at / 60, at % 60)
        }
    }
}
