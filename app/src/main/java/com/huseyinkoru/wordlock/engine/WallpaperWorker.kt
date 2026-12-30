package com.huseyinkoru.wordlock.engine

import android.content.Context
import androidx.work.*
import com.huseyinkoru.wordlock.data.local.PreferenceHelper
import com.huseyinkoru.wordlock.data.repository.WordRepository
import java.util.concurrent.TimeUnit

class WallpaperWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = PreferenceHelper(applicationContext)
        val repository = WordRepository(applicationContext)
        val helper = WallpaperHelper(applicationContext)
        val forceApply = inputData.getBoolean("force_apply", false)

        val switched = repository.checkAndSwitchIfDue(prefs.getSelectedLevel())
        if (switched || forceApply || !prefs.isInitialWallpaperApplied()) {
            val success = helper.updateLockScreenWallpaper()
            if (success) {
                prefs.setInitialWallpaperApplied(true)
            }
            return if (success) Result.success() else Result.retry()
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "word_lock_wallpaper_update"

        /**
         * İnternet şartı OLMADAN (NOT_REQUIRED) çalışır ki
         * internet yokken de yerel hafızadaki kelimeler kilit ekranını güncellesin.
         */
        fun enqueueOneTimeUpdate(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val request = OneTimeWorkRequestBuilder<WallpaperWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf("force_apply" to true))
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                UNIQUE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }

        /**
         * Her 15 dakikada bir süre veya tekrar vakti gelen kelime var mı kontrol eder ve duvar kâğıdını günceller.
         */
        fun schedulePeriodicSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build()

            val periodicRequest = PeriodicWorkRequestBuilder<WallpaperWorker>(
                repeatInterval = 15,
                repeatIntervalTimeUnit = TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "periodic_word_lock_sync",
                ExistingPeriodicWorkPolicy.UPDATE,
                periodicRequest
            )
        }
    }
}
