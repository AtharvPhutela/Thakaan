package com.thakaan.chhaya

import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telephony.PhoneStateListener
import android.telephony.SignalStrength
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager

/**
 * The phone's own mobile-signal level (0 = no service to 4 = full bars), kept in memory for [RiderMapFeed]. It needs no extra
 * permission: it listens to signal strength only, not to calls, cells or the phone number. If the phone refuses (or has no SIM)
 * the level stays null and nothing is logged, which is the honest "unknown", never a made-up zero.
 */
object SignalWatcher {
    @Volatile var level: Int? = null; private set
    private var started = false
    private var callback: Any? = null // TelephonyCallback on Android 12+, PhoneStateListener before; kept so it is not collected

    @Synchronized fun start(ctx: Context) {
        if (started) return
        try {
            val tm = ctx.applicationContext.getSystemService(TelephonyManager::class.java) ?: return
            // no SIM means no signal to measure: unknown (stays grey on the map), not "no service"
            fun onLevel(ss: SignalStrength) { level = if (tm.simState == TelephonyManager.SIM_STATE_READY) ss.level.coerceIn(0, 4) else null }
            if (Build.VERSION.SDK_INT >= 31) {
                val cb = object : TelephonyCallback(), TelephonyCallback.SignalStrengthsListener {
                    override fun onSignalStrengthsChanged(signalStrength: SignalStrength) = onLevel(signalStrength)
                }
                tm.registerTelephonyCallback(ctx.applicationContext.mainExecutor, cb)
                callback = cb
            } else {
                // The older listener must be created on a thread with a Looper; signal strength needs no permission here either.
                Handler(Looper.getMainLooper()).post {
                    @Suppress("DEPRECATION")
                    val l = object : PhoneStateListener() {
                        @Deprecated("Android 12 replaced it with TelephonyCallback")
                        override fun onSignalStrengthsChanged(signalStrength: SignalStrength) = onLevel(signalStrength)
                    }
                    @Suppress("DEPRECATION")
                    try { tm.listen(l, PhoneStateListener.LISTEN_SIGNAL_STRENGTHS); callback = l } catch (_: Throwable) { level = null }
                }
            }
            started = true
        } catch (_: Throwable) { level = null } // SecurityException or no telephony: stay unknown
    }
}
