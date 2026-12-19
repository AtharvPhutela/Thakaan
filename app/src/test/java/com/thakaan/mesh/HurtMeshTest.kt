package com.thakaan.mesh

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class HurtMeshTest {
    private val now = 1_800_000_000L
    private val here = 12.9655 to 77.5900

    private fun node(clock: LongArray, pos: Pair<Double, Double>? = here, seed: Long = 1) = MeshNode({ clock[0] }, { pos }, { null }, { null }, Random(seed))

    @Test fun hurtReportsRoundTripAndKeepTheirOwnType() {
        val n = FloodNotice(5, 12_965_500, 77_590_000, now, 30)
        val m = MeshCodec.decode(MeshCodec.encodeHurt(n, 3))
        assertTrue(m is MeshMessage.Hurt)
        assertEquals(12.9655, (m as MeshMessage.Hurt).notice.lat, 1e-9)
        assertTrue("a flood stays a flood", MeshCodec.decode(MeshCodec.encodeFlood(n, 3)) is MeshMessage.Flood)
        val long = MeshCodec.encodeFlood(FloodNotice(6, 12_965_500, 77_590_000, now, 120), 3); long[0] = 0x13
        assertNull("a hurt report lives 30 minutes at most", MeshCodec.decode(long))
        val relayed = MeshCodec.decode(MeshCodec.relay(m, null)!!) as MeshMessage.Hurt
        assertEquals(2, relayed.hops)
    }

    @Test fun aHurtReportCrossesThreePhonesWithItsDistance() {
        val clock = longArrayOf(now)
        val origin = node(clock, seed = 1)
        val a = node(clock, 12.9700 to 77.5900, 2)          // about 500 m north
        val b = node(clock, null, 3)                        // no position on this phone
        val sent = origin.originateHurt(here.first, here.second, now)
        val ra = a.receive(sent) as Received.Hurt
        assertEquals(500.0, ra.distanceM!!, 10.0)
        val rb = b.receive(a.pendingForAir().first()) as Received.Hurt
        assertNull(rb.distanceM)
        assertEquals("already seen", (a.receive(sent) as Received.Ignored).reason)
    }

    @Test fun staleFutureAndTooManyHurtReportsAreDropped() {
        val clock = longArrayOf(now)
        val rx = node(clock)
        fun hurt(id: Int, at: Long) = MeshCodec.encodeHurt(FloodNotice(id, 12_965_500, 77_590_000, at, 30), 2)
        assertEquals("expired", (rx.receive(hurt(1, now - 31 * 60)) as Received.Ignored).reason)
        assertEquals("dated in the future", (rx.receive(hurt(2, now + 3600)) as Received.Ignored).reason)
        for (i in 10 until 10 + MeshNode.MAX_HURT_PER_HOUR) assertTrue(rx.receive(hurt(i, now)) is Received.Hurt)
        assertEquals("too many hurt reports this hour", (rx.receive(hurt(99, now)) as Received.Ignored).reason)
        assertTrue("flood reports have their own allowance", rx.receive(MeshCodec.encodeFlood(FloodNotice(500, 12_965_500, 77_590_000, now, 60), 2)) is Received.Flood)
    }
}
