package com.thakaan.wrist

import android.content.Context
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.thakaan.shift.ShiftRuntime

/** Whether the worker turned on the optional watch. Off by default: Thakaan is phone only unless they choose otherwise. */
object WristPrefs {
    private fun prefs(ctx: Context) = ctx.getSharedPreferences("thakaan_wrist", Context.MODE_PRIVATE)
    fun enabled(ctx: Context): Boolean = prefs(ctx).getBoolean("on", false)
    fun setEnabled(ctx: Context, on: Boolean) = prefs(ctx).edit().putBoolean("on", on).apply()
}

/** Parses the watch's tiny text payloads. Anything malformed is dropped, which is safe: a missing reading never lowers the level. */
object WristPayload {
    fun pulse(bytes: ByteArray): Pair<Double, Double>? {
        val parts = String(bytes, Charsets.UTF_8).split(',')
        if (parts.size != 2) return null
        val bpm = parts[0].toDoubleOrNull() ?: return null
        val q = parts[1].toDoubleOrNull() ?: return null
        if (bpm !in 30.0..220.0 || q !in 0.0..1.0) return null
        return bpm to q
    }
}

/**
 * Receives the optional watch's messages over the Wear OS link (Bluetooth, no internet) and hands them to the running shift.
 * Does nothing unless the worker turned the watch on in Settings and a shift is running.
 */
class WristListener : WearableListenerService() {
    override fun onMessageReceived(event: MessageEvent) {
        if (!WristPrefs.enabled(this)) return
        val engine = ShiftRuntime.engine ?: return
        when (event.path) {
            PATH_PULSE -> WristPayload.pulse(event.data)?.let { (bpm, q) -> engine.onWristHeart(bpm, q) }
            PATH_FALL -> engine.onWristFall()
        }
    }

    companion object {
        const val PATH_PULSE = "/thakaan/wrist/pulse"
        const val PATH_FALL = "/thakaan/wrist/fall"
    }
}
