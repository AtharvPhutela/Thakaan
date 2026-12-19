package com.thakaan.motion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class GetUpVoteTest {
    private val g = 9.81

    /** Upright in a pocket, walking: gravity along the phone's y axis with a step bounce at ~1.8 Hz. */
    private fun walk(v: GetUpVote, fromMs: Long, toMs: Long) {
        var t = fromMs
        while (t <= toMs) { v.onAccel(t, 0.3, g + 2.5 * sin(2 * PI * 1.8 * t / 1000.0), 0.4); t += 20 }
    }

    /** Lying on the ground, phone in a pocket: gravity across the phone, tiny breathing movement. */
    private fun lieStill(v: GetUpVote, fromMs: Long, toMs: Long) {
        var t = fromMs
        while (t <= toMs) { v.onAccel(t, g + 0.01 * sin(t / 700.0), 0.2, 0.3); t += 20 }
    }

    /** Face up on a table: gravity along z, no movement at all. */
    private fun onTable(v: GetUpVote, fromMs: Long, toMs: Long) {
        var t = fromMs
        while (t <= toMs) { v.onAccel(t, 0.0, 0.0, g); t += 20 }
    }

    @Test fun quickHaanAndWalkingAwayClearsEvenWhenStrict() {
        val v = GetUpVote(0, replyLatencyMs = 2_000, strict = true)
        walk(v, 0, 20_000)
        assertEquals(GetUpTier.CLEAR, v.result(20_000))
        assertTrue(v.votes().count { it == BodyVote.UP } >= 2)
    }

    @Test fun haanWhileStillLyingDownBecomesABuddyCheck() {
        val v = GetUpVote(0, replyLatencyMs = 9_000, strict = true)
        lieStill(v, 0, 60_000)
        assertEquals(GetUpTier.CHECK, v.result(60_000))
    }

    @Test fun aQuickReplyAloneIsNotEnoughAtStrained() {
        val v = GetUpVote(0, replyLatencyMs = 1_500, strict = true)
        lieStill(v, 0, 30_000)
        assertNull("still deciding inside the window", v.result(30_000))
        lieStill(v, 30_000, 60_000)
        assertEquals(GetUpTier.CHECK, v.result(60_000))
    }

    @Test fun aQuickReplyIsEnoughAtCool() {
        val v = GetUpVote(0, replyLatencyMs = 1_500, strict = false)
        assertEquals(GetUpTier.CLEAR, v.result(1_000))
    }

    @Test fun askingForHelpOverridesEveryBodyVote() {
        val v = GetUpVote(0, replyLatencyMs = 1_000, strict = false)
        walk(v, 0, 20_000)
        v.reportHurt()
        assertEquals(GetUpTier.HELP, v.result(20_000))
    }

    @Test fun aPhoneLeftOnATableIsUnknownNotSafe() {
        val v = GetUpVote(0, replyLatencyMs = null, strict = true)
        onTable(v, 0, 60_000)
        assertEquals(GetUpTier.UNKNOWN, v.result(60_000))
    }

    @Test fun abstainingVotersNeverCountAsUp() {
        val v = GetUpVote(0, replyLatencyMs = null, strict = false)
        assertTrue(v.votes().none { it == BodyVote.UP })
        assertEquals(GetUpTier.CHECK, v.result(60_000))
    }

    @Test fun platformStepsCountToo() {
        val v = GetUpVote(0, replyLatencyMs = null, strict = false)
        repeat(6) { v.onStep(1_000L + it * 500) }
        assertEquals(GetUpTier.CLEAR, v.result(5_000))
    }

    // ------------------------------------------------------------ the vote inside the countdown machine

    @Test fun bodyThatDisagreesMovesTheMachineToBuddyCheck() {
        val c = CountdownMachine(15_000)
        c.strict = true
        c.start(0, CollapseKind.SLUMP)
        c.confirmSafe(10_000)
        var t = 10_000L
        while (t <= 70_000) { c.onAccel(t, g, 0.2, 0.3); assertFalse(c.tick(t)); t += 20 }
        assertEquals(CountdownState.BUDDY_CHECK, c.state)
        assertEquals(GetUpTier.CHECK, c.lastTier)
        c.resolve()
        assertEquals(CountdownState.IDLE, c.state)
    }

    @Test fun helpDuringTheVoteRaisesTheAlarm() {
        val c = CountdownMachine(15_000)
        c.start(0, CollapseKind.FALL)
        c.confirmSafe(5_000)
        c.reportHurt()
        assertTrue(c.tick(6_000))
        assertEquals(CountdownState.ALARM, c.state)
    }

    @Test fun walkingAwayClearsTheMachine() {
        val c = CountdownMachine(15_000)
        c.strict = true
        c.start(0, CollapseKind.FALL)
        c.confirmSafe(3_000)
        var t = 3_000L
        while (t <= 30_000) { c.onAccel(t, 0.3, g + 2.5 * sin(2 * PI * 1.8 * t / 1000.0), 0.4); c.tick(t); t += 20 }
        assertEquals(CountdownState.IDLE, c.state)
        assertEquals(GetUpTier.CLEAR, c.lastTier)
    }
}
