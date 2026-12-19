package com.thakaan.ride

import com.thakaan.risk.Lang
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstResponderTest {
    @Test fun everyLanguageHasTheSameStepsAndRights() {
        for (l in Lang.values()) {
            assertEquals("$l steps", FirstResponder.steps(Lang.EN).size, FirstResponder.steps(l).size)
            assertEquals("$l rights", FirstResponder.rights(Lang.EN).size, FirstResponder.rights(l).size)
            assertTrue("$l names section 134A", FirstResponder.rights(l).first().contains("134A"))
            assertTrue("$l says to call 112", FirstResponder.steps(l)[1].contains("112"))
            assertTrue(FirstResponder.rightsTitle(l).isNotBlank())
        }
    }

    @Test fun theRightsSayWhatTheLawSays() {
        val en = FirstResponder.rights(Lang.EN).joinToString(" ")
        assertTrue(en.contains("not liable, civil or criminal"))
        assertTrue(en.contains("name, address"))
        assertTrue(en.contains("witness only if you agree"))
        assertTrue(FirstResponder.SOURCE.contains("594(E)"))
    }

    @Test fun placeAndDistanceRead() {
        assertEquals("12.96550, 77.59000", FirstResponder.place(12.9655, 77.59))
        assertEquals("nearby", FirstResponder.distance(null))
        assertEquals("less than 100 m away", FirstResponder.distance(40.0))
        assertEquals("about 600 m away", FirstResponder.distance(570.0))
        assertEquals("about 1.4 km away", FirstResponder.distance(1420.0))
    }
}
