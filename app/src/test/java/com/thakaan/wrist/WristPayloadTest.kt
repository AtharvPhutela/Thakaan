package com.thakaan.wrist

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WristPayloadTest {
    @Test fun aWellFormedPulseIsRead() {
        assertEquals(96.5 to 0.8, WristPayload.pulse("96.5,0.80".toByteArray()))
    }

    @Test fun anythingMalformedOrImpossibleIsDropped() {
        for (bad in listOf("", "96", "96,0.8,1", "abc,0.8", "96,x", "400,0.9", "20,0.9", "96,1.5", "96,-0.1")) {
            assertNull(bad, WristPayload.pulse(bad.toByteArray()))
        }
    }

    @Test fun phoneAndWatchAgreeOnThePaths() {
        assertEquals("/thakaan/wrist/pulse", WristListener.PATH_PULSE)
        assertEquals("/thakaan/wrist/fall", WristListener.PATH_FALL)
    }
}
