package com.thakaan.shift

import com.thakaan.motion.Activity
import com.thakaan.risk.AlertAction
import com.thakaan.risk.Level

/** What the reminder planner reads each minute. Built from the shift snapshot; nothing here is new sensing. */
class ReminderInputs(
    val nowSec: Long,
    val level: Level,
    val activity: Activity,
    val minutesSinceRest: Double,
    val needsDrink: Boolean,
    /** The collapse countdown, Get-Up Vote or an escalation is running: reminders stay quiet. */
    val collapseBusy: Boolean,
    /** Seconds since the shift started (live) or the replay began. */
    val shiftSec: Long,
    val checkInDoneToday: Boolean,
)

enum class ReminderKind { CHECK_IN, DRINK, REST }

class Reminder(val kind: ReminderKind, val action: AlertAction?, val text: String)

data class ReminderRules(
    /** Minutes between rests that each level tolerates before a reminder. */
    val restCool: Double = 120.0,
    val restWarming: Double = 75.0,
    val restStrained: Double = 40.0,
    /** No two reminders closer than this, so they never become noise the worker learns to swipe away. */
    val minGapSec: Long = 600,
    /** The same kind again only after this long. */
    val sameKindGapSec: Long = 1_800,
    /** Ask for the daily check-in this long after the shift starts, not in the first seconds of opening the app. */
    val checkInAfterSec: Long = 120,
)

/**
 * Proactive reminders between level alerts: the daily check-in at the start of a shift, a drink when the sweat ledger says
 * so, a rest when time since the last real rest passes what the current level tolerates.
 *
 * It never speaks while the worker is riding (it waits for the next stop, invariant 8), never during a collapse, never
 * twice inside [ReminderRules.minGapSec], and never at Danger, where the level alert already names the action. It can only
 * add a prompt; it never changes a level.
 */
class ReminderPlanner(private val rules: ReminderRules = ReminderRules()) {
    private var lastAnySec = Long.MIN_VALUE / 2
    private val lastBy = HashMap<ReminderKind, Long>()

    fun next(i: ReminderInputs): Reminder? {
        if (i.collapseBusy || i.level >= Level.DANGER) return null
        if (i.activity == Activity.RIDING) return null
        if (i.nowSec - lastAnySec < rules.minGapSec) return null

        val restLimit = when (i.level) { Level.COOL -> rules.restCool; Level.WARMING -> rules.restWarming; else -> rules.restStrained }
        val candidates = buildList {
            if (!i.checkInDoneToday && i.shiftSec >= rules.checkInAfterSec)
                add(Reminder(ReminderKind.CHECK_IN, null, "Before you start: did you sleep well and eat today? Tap to answer."))
            if (i.needsDrink) add(Reminder(ReminderKind.DRINK, AlertAction.DRINK, "You have been sweating a lot. Drink some water now."))
            if (i.minutesSinceRest >= restLimit)
                add(Reminder(ReminderKind.REST, AlertAction.SHADE_AND_DRINK, "No real rest for ${i.minutesSinceRest.toInt()} minutes. Stop in the shade for a few minutes."))
        }
        // The first one, in priority order, that has not been said too recently. The check-in is asked once a shift.
        val pick = candidates.firstOrNull { c ->
            val last = lastBy[c.kind] ?: return@firstOrNull true
            c.kind != ReminderKind.CHECK_IN && i.nowSec - last >= rules.sameKindGapSec
        } ?: return null
        lastAnySec = i.nowSec; lastBy[pick.kind] = i.nowSec
        return pick
    }
}
