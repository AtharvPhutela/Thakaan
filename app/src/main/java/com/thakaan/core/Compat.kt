package com.thakaan.core

import android.content.Context
import android.os.Build
import android.os.PowerManager
import android.os.Vibrator
import android.os.VibratorManager

/** The phone's vibrator on every Android version the app supports (8.0 and up). */
fun Context.vibratorCompat(): Vibrator =
    if (Build.VERSION.SDK_INT >= 31) getSystemService(VibratorManager::class.java).defaultVibrator
    else @Suppress("DEPRECATION") getSystemService(Vibrator::class.java)

/**
 * The thermal status, or 0 (none) before Android 10, which has no such reading. Treating "unknown" as cool is safe here:
 * the status only throttles camera work to protect the phone; it never feeds the rider's level.
 */
fun PowerManager.thermalStatusCompat(): Int = if (Build.VERSION.SDK_INT >= 29) currentThermalStatus else 0

/** Thermal headroom 10 s ahead, or null where Android (before 11) or the phone cannot say. */
fun PowerManager.thermalHeadroomCompat(): Float? =
    if (Build.VERSION.SDK_INT >= 30) getThermalHeadroom(10).takeIf { !it.isNaN() } else null
