package com.thakaan.mesh

import android.content.Context
import com.thakaan.risk.Level
import com.thakaan.shift.ShiftRuntime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

/** [ask] is set when the buddy is asking for help ([MeshCodec.ASK_CHECK] or [MeshCodec.ASK_ALARM]) or answering one. */
class BuddyEvent(val tag: String, val level: Level, val atSec: Long, val ask: Int? = null)

/** Someone reported hurt on the road by a nearby Thakaan phone. [distanceM] is null when this phone has no position. */
class HurtNearby(val lat: Double, val lon: Double, val atSec: Long, val distanceM: Double?)

class CrewMeshState(
    val enabled: Boolean = false,
    val status: String = "Off",
    val paired: Boolean = false,
    val heard: Int = 0,
    val lastHeardSec: Long? = null,
    val buddy: List<BuddyEvent> = emptyList(),
    /** Goes up each time a flood report arrives, so the map knows to look in [CrewMesh.drainFloods]. */
    val floodVersion: Int = 0,
    /** Hurt reports within [CrewMesh.HURT_SHOW_M] heard in the last half hour, newest first. */
    val hurt: List<HurtNearby> = emptyList(),
)

/**
 * The crew mesh on this phone: off until the worker turns it on, then flood reports and buddy level alerts hop between nearby
 * phones over Bluetooth LE with no internet. What goes out: where a flood was reported (anonymous), and, only to phones that
 * share the pairing code, that this member reached Strained or Danger (level only, never heart rate or scores; invariant 7).
 * What comes in is limited by [MeshNode]. The pairing code is a shared secret kept in private preferences.
 */
object CrewMesh {
    private val _state = MutableStateFlow(CrewMeshState())
    val state: StateFlow<CrewMeshState> = _state

    private var node: MeshNode? = null
    private var ble: BleMesh? = null
    private var key: ByteArray? = null
    private var memberId: String = ""
    private val floodInbox = ArrayList<FloodNotice>()
    /** Lay responders are dispatched within 500 m in the Stockholm trial (Ringh et al., NEJM 2015); a rider covers 2 km in minutes. */
    const val HURT_SHOW_M = 2_000.0

    private fun prefs(ctx: Context) = ctx.getSharedPreferences("thakaan_crew", Context.MODE_PRIVATE)

    /** Loads the saved pairing code and member id (the mesh itself stays off until [enable]). */
    @Synchronized fun init(ctx: Context) {
        val p = prefs(ctx)
        memberId = p.getString("member", null) ?: UUID.randomUUID().toString().also { p.edit().putString("member", it).apply() }
        key = p.getString("code", null)?.let { MeshCodec.keyFromCode(it) }
        if (_state.value.paired != (key != null)) _state.value = copy(paired = key != null)
    }

    @Synchronized fun pair(ctx: Context, code: String): Boolean {
        val c = code.trim()
        if (c.length < 4 || c.length > 12) return false
        prefs(ctx).edit().putString("code", c).apply()
        key = MeshCodec.keyFromCode(c)
        _state.value = copy(paired = true)
        return true
    }

    @Synchronized fun unpair(ctx: Context) {
        prefs(ctx).edit().remove("code").apply()
        key = null
        _state.value = copy(paired = false, buddy = emptyList())
    }

    /** Starts the mesh. Returns null on success, or why it could not start. */
    @Synchronized fun enable(ctx: Context): String? {
        if (memberId.isEmpty()) init(ctx)
        if (ble != null) return null
        val n = MeshNode(
            nowSec = { System.currentTimeMillis() / 1000 },
            position = { ShiftRuntime.engine?.position },
            buddyKey = { key },
            ownTag = { key?.let { MeshCodec.memberTag(it, memberId) } },
        )
        val b = BleMesh(ctx.applicationContext, n) { onReceived(it) }
        val err = b.start()
        if (err != null) { _state.value = copy(enabled = false, status = err); return err }
        node = n; ble = b
        _state.value = copy(enabled = true, status = "On: listening for crew phones nearby")
        return null
    }

    @Synchronized fun disable() {
        ble?.stop(); ble = null; node = null
        _state.value = copy(enabled = false, status = "Off")
    }

    /** A flood report made on this phone goes out to the crew. No-op while the mesh is off. */
    fun publishFlood(lat: Double, lon: Double) {
        node?.originateFlood(lat, lon, System.currentTimeMillis() / 1000)
    }

    /** Called when this phone's level rises. Only Strained and Danger go to buddies, and only when paired. */
    fun onLevelRise(level: Level) {
        if (level < Level.STRAINED) return
        if (!com.thakaan.settings.SharingStore.current.allows(com.thakaan.settings.Audience.CREW, com.thakaan.settings.Shared.LEVEL)) return
        node?.originateBuddy(level.ordinal, System.currentTimeMillis() / 1000)
    }

    /** Ask paired crew to come and check (Get-Up Vote CHECK) or to come now (collapse alarm). Level-sized: no position,
     *  no physiology; the crew mate finds the worker through the supervisor or by calling. No-op while off or unpaired. */
    fun requestHelp(alarm: Boolean) {
        node?.originateBuddy(if (alarm) MeshCodec.ASK_ALARM else MeshCodec.ASK_CHECK, System.currentTimeMillis() / 1000)
    }

    /** Answer a crew mate's request: on the way, or cannot come (which moves their ladder on at once). */
    fun answer(coming: Boolean) {
        node?.originateBuddy(if (coming) MeshCodec.ASK_COMING else MeshCodec.ASK_CANNOT, System.currentTimeMillis() / 1000)
    }

    /** Tell nearby Thakaan phones someone is hurt here. False while the mesh is off (nothing is sent). */
    fun reportHurt(lat: Double, lon: Double): Boolean {
        val n = node ?: return false
        n.originateHurt(lat, lon, System.currentTimeMillis() / 1000)
        return true
    }

    /** Flood reports heard since the last call; the map applies them to its road graph. */
    @Synchronized fun drainFloods(): List<FloodNotice> = floodInbox.toList().also { floodInbox.clear() }

    @Synchronized private fun onReceived(r: Received) {
        val now = System.currentTimeMillis() / 1000
        when (r) {
            is Received.Flood -> {
                if (r.applied) floodInbox += r.notice
                _state.value = copy(heard = _state.value.heard + 1, lastHeardSec = now, floodVersion = _state.value.floodVersion + (if (r.applied) 1 else 0))
            }
            is Received.Buddy -> if (!r.mine) {
                val code = r.alert.levelOrdinal
                val ask = code.takeIf { it in MeshCodec.ASK_CODES }
                when (ask) {
                    MeshCodec.ASK_COMING -> ShiftRuntime.engine?.onHelperAnswer(com.thakaan.risk.Rung.CREW, com.thakaan.risk.Answer.COMING)
                    MeshCodec.ASK_CANNOT -> ShiftRuntime.engine?.onHelperAnswer(com.thakaan.risk.Rung.CREW, com.thakaan.risk.Answer.CANNOT)
                }
                val level = when (ask) { null -> Level.entries[code.coerceIn(0, 3)]; MeshCodec.ASK_ALARM -> Level.DANGER; else -> Level.STRAINED }
                val ev = BuddyEvent("%04X".format(r.alert.memberTag and 0xFFFF), level, r.alert.atSec, ask)
                _state.value = copy(heard = _state.value.heard + 1, lastHeardSec = now, buddy = (listOf(ev) + _state.value.buddy).take(8))
            }
            is Received.Hurt -> {
                val d = r.distanceM
                val list = if (d != null && d > HURT_SHOW_M) _state.value.hurt
                else (listOf(HurtNearby(r.notice.lat, r.notice.lon, r.notice.reportedAtSec, d)) + _state.value.hurt)
                    .filter { now - it.atSec < MeshCodec.HURT_TTL_MIN * 60L }.take(5)
                _state.value = copy(heard = _state.value.heard + 1, lastHeardSec = now, hurt = list)
            }
            is Received.Ignored -> Unit
        }
    }

    private fun copy(
        enabled: Boolean = _state.value.enabled, status: String = _state.value.status, paired: Boolean = _state.value.paired,
        heard: Int = _state.value.heard, lastHeardSec: Long? = _state.value.lastHeardSec, buddy: List<BuddyEvent> = _state.value.buddy,
        floodVersion: Int = _state.value.floodVersion, hurt: List<HurtNearby> = _state.value.hurt,
    ) = CrewMeshState(enabled, status, paired, heard, lastHeardSec, buddy, floodVersion, hurt)
}
