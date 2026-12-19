package com.thakaan.risk

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EscalationLadderTest {

    @Test fun checkAsksTheCrewFirstThenTheSupervisorThenOffersSms() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        assertEquals(listOf(Rung.CREW), l.tick(0))
        assertEquals(emptyList<Rung>(), l.tick(60_000))
        assertEquals(listOf(Rung.SUPERVISOR), l.tick(120_000))
        assertFalse(l.smsReady)
        assertEquals(listOf(Rung.SMS), l.tick(300_000))
        assertTrue(l.smsReady)
    }

    @Test fun alarmAsksCrewAndSupervisorTogether() {
        val l = EscalationLadder(EscalationReason.ALARM, 0)
        assertEquals(listOf(Rung.CREW, Rung.SUPERVISOR), l.tick(0))
        assertEquals(listOf(Rung.SMS), l.tick(60_000))
    }

    @Test fun eachRungIsAskedOnce() {
        val l = EscalationLadder(EscalationReason.ALARM, 0)
        val all = (0..20).flatMap { l.tick(it * 30_000L) }
        assertEquals(all.distinct(), all)
    }

    @Test fun someoneComingStopsTheClimb() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        l.tick(0)
        l.onAnswer(Rung.CREW, Answer.COMING, 30_000)
        assertEquals(emptyList<Rung>(), l.tick(300_000))
        assertEquals(Rung.CREW, l.coming)
        assertEquals("A crew mate is coming", l.view().text)
    }

    @Test fun aPromiseThatNeverArrivesMovesToTheNextRung() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        l.tick(0)
        l.onAnswer(Rung.CREW, Answer.COMING, 10_000)
        // Ten minutes have passed by now, so the SMS is offered along with the supervisor.
        assertEquals(listOf(Rung.SUPERVISOR, Rung.SMS), l.tick(610_000))
        assertNull(l.coming)
    }

    @Test fun cannotMovesOnAtOnce() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        l.tick(0)
        l.onAnswer(Rung.CREW, Answer.CANNOT, 5_000)
        assertEquals(listOf(Rung.SUPERVISOR), l.tick(6_000))
        l.onAnswer(Rung.SUPERVISOR, Answer.CANNOT, 7_000)
        assertEquals(listOf(Rung.SMS), l.tick(8_000))
    }

    @Test fun anAnswerFromSomeoneNotAskedIsIgnored() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        l.tick(0)
        l.onAnswer(Rung.SUPERVISOR, Answer.COMING, 1_000)
        assertNull(l.coming)
    }

    @Test fun silenceNeverEndsAsAllClear() {
        val l = EscalationLadder(EscalationReason.CHECK, 0)
        for (t in 0..3_600_000L step 10_000) l.tick(t)
        assertTrue(l.smsReady)
        assertTrue(l.view().text.contains("112"))
    }
}
