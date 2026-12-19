package com.thakaan.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SharingRulesTest {

    @Test fun hindiRuleHidesLocationFromTheSupervisor() {
        val p = SharingRules.parse("Supervisor ko meri location mat dikhao")!!
        assertEquals(SharingRule(Audience.SUPERVISOR, Shared.LOCATION), p.rule)
        assertFalse(p.allow)
        assertTrue("the alarm exception is read back", p.confirmText.contains("collapse alarm"))
    }

    @Test fun englishRuleHidesLevelFromTheCrew() {
        val p = SharingRules.parse("Don't share my level with the crew")!!
        assertEquals(SharingRule(Audience.CREW, Shared.LEVEL), p.rule)
        assertFalse(p.allow)
    }

    @Test fun aRuleCanBeTakenBack() {
        val r = SharingRules()
        r.apply(SharingRules.parse("stop sharing my location with my boss")!!)
        assertFalse(r.allows(Audience.SUPERVISOR, Shared.LOCATION))
        val back = SharingRules.parse("supervisor can see my location, share again")!!
        assertTrue(back.allow)
        r.apply(back)
        assertTrue(r.allows(Audience.SUPERVISOR, Shared.LOCATION))
    }

    @Test fun unclearWordsAreNotGuessed() {
        assertNull(SharingRules.parse("hide it"))
        assertNull(SharingRules.parse("supervisor"))
        assertNull(SharingRules.parse("my location and the supervisor"))
    }

    @Test fun aCollapseAlarmStillSendsLevelAndLocationButNeverReasons() {
        val r = SharingRules(setOf(SharingRule(Audience.SUPERVISOR, Shared.LOCATION), SharingRule(Audience.SUPERVISOR, Shared.REASONS)))
        assertFalse(r.allows(Audience.SUPERVISOR, Shared.LOCATION))
        assertTrue(r.allows(Audience.SUPERVISOR, Shared.LOCATION, alarm = true))
        assertFalse(r.allows(Audience.SUPERVISOR, Shared.REASONS, alarm = true))
    }

    @Test fun everyDecisionIsLoggedForTheWorker() {
        val r = SharingRules(setOf(SharingRule(Audience.CREW, Shared.LEVEL)))
        r.allows(Audience.CREW, Shared.LEVEL, nowMillis = 1)
        r.allows(Audience.SUPERVISOR, Shared.LEVEL, nowMillis = 2)
        assertEquals(listOf(false, true), r.decisions.map { it.allowed })
        assertEquals("your rule", r.decisions.first().why)
    }

    @Test fun rulesSurviveARoundTrip() {
        val set = setOf(SharingRule(Audience.CREW, Shared.LOCATION), SharingRule(Audience.SUPERVISOR, Shared.REASONS))
        assertEquals(set, SharingRules.fromJson(SharingRules.toJson(set)))
        assertNotNull(SharingRules.fromJson("not json"))
        assertTrue(SharingRules.fromJson(null).isEmpty())
    }
}
