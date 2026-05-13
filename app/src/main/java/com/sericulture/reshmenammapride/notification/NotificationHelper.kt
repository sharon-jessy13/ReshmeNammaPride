package com.sericulture.reshmenammapride.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

object NotificationHelper {
    const val CHANNEL_ID = "reshme_channel"
    const val CHANNEL_NAME = "Reshme Alerts"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Silkworm farming alerts and reminders"
            enableVibration(true)
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun showNotification(context: Context, title: String, message: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        manager.notify(System.currentTimeMillis().toInt(), notification)
    }

    // ─────────────────────────────────────────────
    // REAL harvest notification — fires on day 28
    // automatically, even if app is closed
    // ─────────────────────────────────────────────
    fun scheduleHarvestReminder(context: Context, batchStartMillis: Long) {
        val daysPassed = ((System.currentTimeMillis() - batchStartMillis)
                / (1000 * 60 * 60 * 24)).toInt()
        val daysUntilHarvest = (28 - daysPassed).toLong()

        if (daysUntilHarvest <= 0) return  // batch already past day 28

        val data = Data.Builder()
            .putString("title", "ಕೊಯ್ಲು ಸಮಯ! Harvest Time!")
            .putString("message",
                "ನಿಮ್ಮ ರೇಷ್ಮೆ ಬ್ಯಾಚ್ ಸಿದ್ಧವಾಗಿದೆ! " +
                        "Your silkworm batch is ready — prepare the spinning trays now!")
            .build()

        // ── PRODUCTION: fires after 28 days ──────────────────
        val request = OneTimeWorkRequestBuilder<HarvestWorker>()
            .setInitialDelay(daysUntilHarvest, TimeUnit.DAYS)
            .setInputData(data)
            .addTag("harvest_reminder")
            .build()

        // ── TESTING: uncomment below to test in 10 seconds ───
        // val request = OneTimeWorkRequestBuilder<HarvestWorker>()
        //     .setInitialDelay(10, TimeUnit.SECONDS)
        //     .setInputData(data)
        //     .addTag("harvest_reminder")
        //     .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "harvest_reminder_${batchStartMillis}",
                ExistingWorkPolicy.REPLACE,
                request
            )
    }

    // FR-06: Instar progression reminder every 3 days
    fun scheduleInstarReminder(context: Context, currentInstar: Int) {
        if (currentInstar >= 5) return

        val data = Data.Builder()
            .putString("title", "ಇನ್ಸ್ಟಾರ್ ಬದಲಾವಣೆ ಸಮಯ! Check Instar Stage")
            .putString("message",
                "ನಿಮ್ಮ ರೇಷ್ಮೆ ಹುಳುಗಳು ಮುಂದಿನ ಹಂತಕ್ಕೆ ಹೋಗಿರಬಹುದು! " +
                        "Your silkworms may have progressed to the next stage. Please confirm in the app.")
            .build()

        val request = OneTimeWorkRequestBuilder<InstarReminderWorker>()
            .setInitialDelay(3, TimeUnit.DAYS)
            .setInputData(data)
            .addTag("instar_reminder_$currentInstar")
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "instar_reminder_$currentInstar",
                ExistingWorkPolicy.REPLACE,
                request
            )
    }
}

// Harvest notification worker
class HarvestWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "Harvest Time!"
        val message = inputData.getString("message")
            ?: "Your silkworm batch is ready — prepare the spinning trays!"
        NotificationHelper.showNotification(applicationContext, title, message)
        return Result.success()
    }
}

// Instar progression reminder worker
class InstarReminderWorker(ctx: Context, params: WorkerParameters) : Worker(ctx, params) {
    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "Check Instar Stage"
        val message = inputData.getString("message")
            ?: "Your silkworms may have progressed. Please confirm in the app."
        NotificationHelper.showNotification(applicationContext, title, message)
        return Result.success()
    }
}