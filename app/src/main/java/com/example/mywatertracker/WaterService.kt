package com.example.mywatertracker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.*
import androidx.core.app.NotificationCompat

class WaterService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var waterLevel = 0.0

    companion object {
        const val NOTIF_ID = 1
        const val CHANNEL_ID = "water_channel"
        const val EXTRA_ADD_WATER = "ADD_WATER"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification("Water Level: $waterLevel ml"))
        startWaterLossLoop()
    }

    private fun startWaterLossLoop() {
        handler.postDelayed(object : Runnable {
            override fun run() {
                waterLevel -= 0.144
                if (waterLevel < 0) waterLevel = 0.0
                updateNotification()
                handler.postDelayed(this, 5000)
            }
        }, 5000)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.hasExtra(EXTRA_ADD_WATER) == true) {
            val added = intent.getIntExtra(EXTRA_ADD_WATER, 0)
            waterLevel += added
            updateNotification()
        }
        return START_STICKY
    }

    private fun updateNotification() {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification("Water Level: %.2f ml".format(waterLevel)))
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.notif_title))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Water Tracker Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }


    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?) = null
}
