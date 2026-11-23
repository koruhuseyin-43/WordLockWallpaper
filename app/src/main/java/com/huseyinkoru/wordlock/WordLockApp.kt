package com.huseyinkoru.wordlock

import android.app.Application
import android.content.Intent
import android.os.Build
import com.huseyinkoru.wordlock.data.local.AppDatabase
import com.huseyinkoru.wordlock.data.local.populateInitialWords
import com.huseyinkoru.wordlock.engine.LockScreenMonitorService
import com.huseyinkoru.wordlock.engine.WallpaperWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WordLockApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Veritabanını ve ilk kelimeleri hazırla
        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.getInstance(this@WordLockApp)
            populateInitialWords(this@WordLockApp)
        }

        // Kilit takip servisini başlat
        val serviceIntent = Intent(this, LockScreenMonitorService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        // Periyodik arka plan senkronizasyonunu başlat
        WallpaperWorker.schedulePeriodicSync(this)
    }
}
