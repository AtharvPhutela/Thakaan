package com.thakaan.wear

import android.content.Context
import com.google.android.gms.wearable.Wearable

/**
 * Sends wrist summaries to the paired phone over the Wear OS message link (Bluetooth, no internet). Payloads are tiny text:
 * "bpm,quality" for a pulse summary and the event time for a suspected fall. Nothing is stored on the watch.
 */
class WristLink(private val ctx: Context) {
    private fun send(path: String, payload: String) {
        val nodes = Wearable.getNodeClient(ctx).connectedNodes
        nodes.addOnSuccessListener { list ->
            val bytes = payload.toByteArray(Charsets.UTF_8)
            list.forEach { Wearable.getMessageClient(ctx).sendMessage(it.id, path, bytes) }
        }
    }

    fun pulse(s: WristPulseSummary) = send(PATH_PULSE, "%.1f,%.2f".format(java.util.Locale.ROOT, s.bpm, s.quality))
    fun fall(tMs: Long) = send(PATH_FALL, tMs.toString())

    companion object {
        const val PATH_PULSE = "/thakaan/wrist/pulse"
        const val PATH_FALL = "/thakaan/wrist/fall"
    }
}
