package com.huseyinkoru.wordlock

import android.app.Application
import com.huseyinkoru.wordlock.data.local.AppDatabase
import com.huseyinkoru.wordlock.data.local.populateAndActivateWords
import com.huseyinkoru.wordlock.engine.LockScreenMonitorService
import com.huseyinkoru.wordlock.engine.WallpaperWorker
import com.huseyinkoru.wordlock.engine.WeeklyQuizWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WordLockApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Veritabanını, ilk kelimeleri ve 7 kelimelik başlangıç havuzunu hazırla
        CoroutineScope(Dispatchers.IO).launch {
            AppDatabase.getInstance(this@WordLockApp)
            populateAndActivateWords(this@WordLockApp)
        }

        // Kilit takip servisini başlat
        LockScreenMonitorService.ensureRunning(this)

        // Periyodik otomatik kelime duvar kağıdı kontrolü (15 dakikada bir, internetsiz de çalışır)
        WallpaperWorker.schedulePeriodicSync(this)

        // Haftalık sınav bildirimi (Cumartesi 09:00) ve yeni 7 kelime açılışı (Pazartesi 07:00)
        WeeklyQuizWorker.scheduleWeeklyQuiz(this)
        WeeklyQuizWorker.scheduleWeeklyWordActivation(this)
    }
}
