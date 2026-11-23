package com.huseyinkoru.wordlock.engine

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.huseyinkoru.wordlock.R
import com.huseyinkoru.wordlock.data.repository.WordRepository
import com.huseyinkoru.wordlock.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LockScreenMonitorService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.IO)
    private lateinit var repository: WordRepository
    private var isReceiverRegistered = false

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_USER_PRESENT -> {
                    // Kullanıcı telefon kilidini açtığında sayaç işlenir
                    serviceScope.launch {
                        val switchedToNewWord = repository.recordExposureAndCheckProgression()
                        if (switchedToNewWord) {
                            // Yeni kelimeye geçildi! Duvar kağıdını güncelle
                            WallpaperWorker.enqueueOneTimeUpdate(context)
                        }
                    }
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        repository = WordRepository(this)
        startAsForeground()
        registerScreenReceiver()
    }

    private fun registerScreenReceiver() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_USER_PRESENT)
            }
            registerReceiver(screenReceiver, filter)
            isReceiverRegistered = true
        }
    }

    private fun startAsForeground() {
        val channelId = "word_lock_monitor_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Kelime Takip Servisi",
                NotificationManager.IMPORTANCE_MIN
            ).apply {
                description = "Kilit ekranı kelime ezber sayacını arka planda takip eder"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("WordLock Aktif")
            .setContentText("Kilit ekranı kelime ezberleme asistanı devrede")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .build()

        startForeground(1001, notification)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onDestroy() {
        if (isReceiverRegistered) {
            unregisterReceiver(screenReceiver)
            isReceiverRegistered = false
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
