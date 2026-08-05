package com.dicelock.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.dicelock.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun scheduleDailyNotifications() {
        createChannels()
        val morningRequest = PeriodicWorkRequestBuilder<MorningNotificationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(hoursUntil(8), TimeUnit.MILLISECONDS)
            .build()
        val nightRequest = PeriodicWorkRequestBuilder<NightNotificationWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(hoursUntil(21), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "morning_notification",
            ExistingPeriodicWorkPolicy.UPDATE,
            morningRequest,
        )
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "night_notification",
            ExistingPeriodicWorkPolicy.UPDATE,
            nightRequest,
        )
    }

    private fun createChannels() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "DiceLock Reminders",
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        manager.createNotificationChannel(channel)
    }

    private fun hoursUntil(hour: Int): Long {
        val now = java.util.Calendar.getInstance()
        val target = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            if (before(now)) add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        return target.timeInMillis - now.timeInMillis
    }

    companion object {
        const val CHANNEL_ID = "dicelock_reminders"
    }
}

class MorningNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {
    override fun doWork(): Result {
        val notification = NotificationCompat.Builder(applicationContext, NotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Good luck!")
            .setContentText("Let's keep screen time under control.")
            .build()
        NotificationManagerCompat.from(applicationContext).notify(1001, notification)
        return Result.success()
    }
}

class NightNotificationWorker(
    context: Context,
    params: WorkerParameters,
) : Worker(context, params) {
    override fun doWork(): Result {
        val notification = NotificationCompat.Builder(applicationContext, NotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("You saved time today!")
            .setContentText("Nice work staying mindful with DiceLock.")
            .build()
        NotificationManagerCompat.from(applicationContext).notify(1002, notification)
        return Result.success()
    }
}
