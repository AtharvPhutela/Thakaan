package com.thakaan.wear

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.os.SystemClock

/**
 * Foreground service on the watch: reads the heart-rate sensor and the accelerometer, and passes one pulse summary every
 * 30 s and any suspected fall to the phone. The phone decides what they mean; the watch never alarms on its own.
 */
class WristService : Service(), SensorEventListener {
    private lateinit var sensors: SensorManager
    private lateinit var link: WristLink
    private val pulse = WristPulse()
    private val fall = WristFall()
    private var hrAccuracy = 0

    override fun onCreate() {
        super.onCreate()
        sensors = getSystemService(SensorManager::class.java)
        link = WristLink(this)
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("wrist", "Wrist sensing", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "wrist").setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Thakaan").setContentText("Sending pulse and falls to your phone").setOngoing(true).build()
        if (android.os.Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH) else startForeground(1, n)
        sensors.getDefaultSensor(Sensor.TYPE_HEART_RATE)?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL) }
        sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sensors.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        running = true
    }

    override fun onSensorChanged(e: SensorEvent) {
        val tMs = SystemClock.elapsedRealtime()
        when (e.sensor.type) {
            Sensor.TYPE_HEART_RATE -> pulse.onSample(tMs, e.values[0].toDouble(), maxOf(hrAccuracy, e.accuracy))?.let(link::pulse)
            Sensor.TYPE_ACCELEROMETER -> if (fall.onAccel(tMs, e.values[0].toDouble(), e.values[1].toDouble(), e.values[2].toDouble())) link.fall(System.currentTimeMillis())
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) { if (sensor.type == Sensor.TYPE_HEART_RATE) hrAccuracy = accuracy }

    override fun onDestroy() { sensors.unregisterListener(this); running = false; super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object { @Volatile var running = false; private set }
}
