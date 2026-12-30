package com.huseyinkoru.wordlock.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.huseyinkoru.wordlock.R
import com.huseyinkoru.wordlock.ui.MainActivity
import java.util.*
import java.util.concurrent.TimeUnit

class WeeklyQuizWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        sendQuizNotification(applicationContext)
        return Result.success()
    }

    private fun sendQuizNotification(context: Context) {
        val channelId = "weekly_quiz_channel"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Haftalık WordLock Sınavı",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Her hafta öğrendiğin kelimeleri test et"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra("open_quiz", true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("📝 Haftalık WordLock Sınavı!")
            .setContentText("Bu hafta öğrendiğin kelimeleri test etmeye hazır mısın?")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Bu haftanın kelimelerini ne kadar hatırlıyorsun? 5 soruluk kısa bir test seni bekliyor. Başla ve öğrendiklerini pekiştir! 🧠")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(2001, notification)
    }

    companion object {
        fun scheduleWeeklyQuiz(context: Context) {
            // Her Cumartesi sabahı 09:00'da bildirim gönder
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.SATURDAY)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                if (before(now)) add(Calendar.WEEK_OF_YEAR, 1)
            }

            val delayMs = target.timeInMillis - now.timeInMillis

            val request = PeriodicWorkRequestBuilder<WeeklyQuizWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "weekly_quiz_notification",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        /**
         * Her Pazartesi sabahı 7 yeni kelimeyi aktif havuza al
         */
        fun scheduleWeeklyWordActivation(context: Context) {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                set(Calendar.HOUR_OF_DAY, 7)
                set(Calendar.MINUTE, 0)
                if (before(now)) add(Calendar.WEEK_OF_YEAR, 1)
            }

            val delayMs = target.timeInMillis - now.timeInMillis

            val activationRequest = PeriodicWorkRequestBuilder<WordActivationWorker>(7, TimeUnit.DAYS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "weekly_word_activation",
                ExistingPeriodicWorkPolicy.KEEP,
                activationRequest
            )
        }
    }
}

class WordActivationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            val db = com.huseyinkoru.wordlock.data.local.AppDatabase.getInstance(applicationContext)
            val level = com.huseyinkoru.wordlock.data.local.PreferenceHelper(applicationContext).getSelectedLevel()
            db.wordDao().activateNextWords(7, level)
            // Duvar kağıdını da güncelle
            WallpaperWorker.enqueueOneTimeUpdate(applicationContext)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
