package com.sericulture.reshmenammapride.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.*
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_ID = "reshme_channel"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(CHANNEL_ID, "Reshme Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Silkworm farming alerts"
        }
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .createNotificationChannel(channel)
    }

    fun showNotification(context: Context, title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager)
            .notify(System.currentTimeMillis().toInt(), notification)
    }

    fun scheduleHarvestReminder(context: Context, daysFromNow: Long) {
        val request = OneTimeWorkRequestBuilder<HarvestWorker>()
            .setInitialDelay(daysFromNow, TimeUnit.DAYS)
            .build()
        WorkManager.getInstance(context).enqueue(request)
    }
}

class HarvestWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        NotificationHelper.showNotification(
            applicationContext,
            "🎉 ಕೊಯ್ಲು ಸಮಯ!",
            "Your silkworm batch is ready — prepare the spinning trays!"
        )
        return Result.success()
    }
}