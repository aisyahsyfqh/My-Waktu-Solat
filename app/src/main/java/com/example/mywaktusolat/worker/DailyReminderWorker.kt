package com.example.mywaktusolat.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mywaktusolat.R
import java.util.concurrent.TimeUnit

/**
 * WorkManager CoroutineWorker responsible for triggering daily prayer reminder notifications.
 */
class DailyReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    /**
     * Background execution entry point invoked by WorkManager service.
     */
    override suspend fun doWork(): Result {
        sendNotification()
        return Result.success()
    }

    /**
     * Creates notification channel (Android 8.0+) and fires prayer notification.
     */
    private fun sendNotification() {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "WAKTU_SOLAT_CHANNEL"

        // Create notification channel for Android O and above
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }

            notificationManager.createNotificationChannel(channel)
        }

        // Build notification
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(context.getString(R.string.notification_title))
            .setContentText(context.getString(R.string.notification_content))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    companion object {

        const val NOTIFICATION_ID = 1001
        private const val WORK_NAME = "DailyPrayerReminderWork"

        /**
         * Schedules a 24-hour periodic worker task via WorkManager.
         */
        fun schedule(context: Context) {
            val workRequest =
                PeriodicWorkRequestBuilder<DailyReminderWorker>(
                    24, TimeUnit.HOURS
                ).build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }

        /**
         * Cancels scheduled WorkManager daily reminder worker.
         */
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        /**
         * Runs a one-time worker for testing notification.
         */
        fun testNow(context: Context) {
            val testRequest =
                OneTimeWorkRequestBuilder<DailyReminderWorker>()
                    .build()

            WorkManager.getInstance(context).enqueue(testRequest)
        }
    }
}
