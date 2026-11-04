package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R
import com.example.model.SoundscapeMode

class WwdwsRadioService : Service() {

  private val binder = LocalBinder()

  companion object {
    const val CHANNEL_ID = "wwdws_radio_channel"
    const val NOTIFICATION_ID = 1042

    const val ACTION_START = "com.example.wwdws.ACTION_START"
    const val ACTION_STOP = "com.example.wwdws.ACTION_STOP"
    const val ACTION_PLAY_PAUSE = "com.example.wwdws.ACTION_PLAY_PAUSE"

    // Global shared engine instance for seamless in-app and background audio
    val sharedEngine = OceanAudioEngine()

    fun startService(context: Context) {
      val intent = Intent(context, WwdwsRadioService::class.java).apply {
        action = ACTION_START
      }
      try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          context.startForegroundService(intent)
        } else {
          context.startService(intent)
        }
      } catch (_: Exception) {}
    }

    fun stopService(context: Context) {
      val intent = Intent(context, WwdwsRadioService::class.java).apply {
        action = ACTION_STOP
      }
      try {
        context.stopService(intent)
      } catch (_: Exception) {}
    }
  }

  inner class LocalBinder : Binder() {
    fun getService(): WwdwsRadioService = this@WwdwsRadioService
    fun getAudioEngine(): OceanAudioEngine = sharedEngine
  }

  override fun onBind(intent: Intent?): IBinder {
    return binder
  }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_STOP -> {
        sharedEngine.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
        return START_NOT_STICKY
      }
      ACTION_PLAY_PAUSE -> {
        sharedEngine.togglePlay()
        updateNotification()
      }
      else -> {
        // Start foreground notification and audio
        val notification = buildNotification(sharedEngine.currentMode.value, sharedEngine.isPlaying.value)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
          )
        } else {
          startForeground(NOTIFICATION_ID, notification)
        }
      }
    }
    return START_STICKY
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "WWDWS Radio Broadcast",
        NotificationManager.IMPORTANCE_LOW
      ).apply {
        description = "Background streaming of WWDWS deep wave soundscapes"
        setShowBadge(false)
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  fun updateNotification() {
    val notification = buildNotification(sharedEngine.currentMode.value, sharedEngine.isPlaying.value)
    val manager = getSystemService(NotificationManager::class.java)
    manager?.notify(NOTIFICATION_ID, notification)
  }

  private fun buildNotification(mode: SoundscapeMode, isPlaying: Boolean): Notification {
    val contentIntent = PendingIntent.getActivity(
      this,
      0,
      Intent(this, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
      },
      PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setContentTitle("WWDWS Radio • ${mode.frequencyChannel}")
      .setContentText("${mode.title} • ${if (isPlaying) "On Air (Playing in Background)" else "Paused"}")
      .setSmallIcon(R.mipmap.ic_launcher)
      .setContentIntent(contentIntent)
      .setOngoing(isPlaying)
      .setPriority(NotificationCompat.PRIORITY_LOW)
      .build()
  }

  override fun onDestroy() {
    super.onDestroy()
    sharedEngine.release()
  }
}
