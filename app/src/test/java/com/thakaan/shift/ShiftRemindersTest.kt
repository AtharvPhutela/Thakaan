package com.thakaan.shift

import com.thakaan.motion.Activity
import com.thakaan.risk.Level
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShiftRemindersTest {
    private fun inputs(
        now: Long = 10_000, level: Level = Level.WARMING, activity: Activity = Activity.WALKING, sinceRest: Double = 10.0,
        drink: Boolean = false, busy: Boolean = false, shiftSec: Long = 3_600, checkedIn: Boolean = true,
    ) = ReminderInputs(now, level, activity, sinceRest, drink, busy, shiftSec, checkedIn)

    @Test fun checkInComesFirstButNotInTheFirstSeconds() {
        val p = ReminderPlanner()
        assertNull(p.next(inputs(shiftSec = 30, checkedIn = false)))
        assertEquals(ReminderKind.CHECK_IN, p.next(inputs(shiftSec = 200, checkedIn = false))?.kind)
    }

    @Test fun drinkWhenTheLedgerSaysSo() {
        assertEquals(ReminderKind.DRINK, ReminderPlanner().next(inputs(drink = true))?.kind)
    }

    @Test fun restLimitTightensWithTheLevel() {
        assertNull(ReminderPlanner().next(inputs(level = Level.COOL, sinceRest = 60.0)))
        assertEquals(ReminderKind.REST, ReminderPlanner().next(inputs(level = Level.STRAINED, sinceRest = 60.0))?.kind)
    }

    @Test fun neverWhileRidingNeverDuringACollapseNeverAtDanger() {
        assertNull(ReminderPlanner().next(inputs(drink = true, activity = Activity.RIDING)))
        assertNull(ReminderPlanner().next(inputs(drink = true, busy = true)))
        assertNull(ReminderPlanner().next(inputs(drink = true, level = Level.DANGER)))
    }

    @Test fun remindersAreSpacedOut() {
        val p = ReminderPlanner()
        assertEquals(ReminderKind.DRINK, p.next(inputs(now = 0, drink = true, sinceRest = 200.0))?.kind)
        assertNull("too soon after the last one", p.next(inputs(now = 300, drink = true, sinceRest = 200.0)))
        assertEquals("a different kind after the gap", ReminderKind.REST, p.next(inputs(now = 700, drink = true, sinceRest = 200.0))?.kind)
        assertNull("same kind needs the longer gap", p.next(inputs(now = 1_400, drink = true, sinceRest = 10.0)))
        assertEquals(ReminderKind.DRINK, p.next(inputs(now = 1_900, drink = true, sinceRest = 10.0))?.kind)
    }

    @Test fun everyReminderActionHasASpokenLineInEveryLanguage() {
        for (lang in com.thakaan.risk.Lang.entries) for (a in com.thakaan.risk.AlertAction.entries) {
            val line = com.thakaan.risk.AlertLadder.actionLine(a, lang)
            org.junit.Assert.assertTrue("$lang $a: $line", line.isNotBlank() && "{n}" !in line && a.minutes.toString() in line)
        }
    }

    @Test fun checkInIsAskedOnlyOnce() {
        val p = ReminderPlanner()
        assertEquals(ReminderKind.CHECK_IN, p.next(inputs(now = 0, checkedIn = false))?.kind)
        assertNull(p.next(inputs(now = 10_000, checkedIn = false)))
    }
}
