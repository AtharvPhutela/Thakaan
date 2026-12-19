package com.thakaan.wear

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** One screen: start or stop sending wrist pulse and falls to the phone. */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var toggle: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        status = TextView(this).apply { gravity = Gravity.CENTER; textSize = 14f }
        toggle = Button(this).apply { setOnClickListener { flip() } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(24, 24, 24, 24)
            addView(status); addView(toggle)
        })
        refresh()
    }

    private fun flip() {
        if (WristService.running) { stopService(Intent(this, WristService::class.java)); toggle.postDelayed({ refresh() }, 300); return }
        // POST_NOTIFICATIONS only exists from API 33 and the heart-rate permission moved in API 36; asking for one the watch
        // does not know is refused for ever, and the Start button would never work on Wear OS 3 and 4.
        val wanted = buildList {
            add(if (android.os.Build.VERSION.SDK_INT >= 36) "android.permission.health.READ_HEART_RATE" else Manifest.permission.BODY_SENSORS)
            if (android.os.Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val need = wanted.filter { checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }
        if (need.isNotEmpty()) { requestPermissions(need.toTypedArray(), 1); return }
        startForegroundService(Intent(this, WristService::class.java))
        toggle.postDelayed({ refresh() }, 300)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }) flip() else status.text = "Pulse sensor permission is needed"
    }

    private fun refresh() {
        val on = WristService.running
        status.text = if (on) "Sending to your phone" else "Off. Your phone works without the watch."
        toggle.text = if (on) "Stop" else "Start"
    }
}
