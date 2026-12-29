package com.adawat.app.subs

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.adawat.app.MainActivity
import com.adawat.app.R
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Checks once a day for subscriptions renewing within the next 3 days and
 * posts a local notification. No network needed.
 */
class RenewalWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    @SuppressLint("MissingPermission")
    override suspend fun doWork(): Result {
        return try {
            val context = applicationContext
            if (!SubscriptionStore.remindersEnabled(context)) return Result.success()
            if (!hasNotificationPermission(context)) return Result.success()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                ensureChannel(context)
            }

            val strings = com.adawat.app.i18n.AppStrings(
                com.adawat.app.i18n.LanguageStore.getLanguage(context)
            )
            val today = LocalDate.now()
            val todayEpoch = today.toEpochDay()
            val subscriptions = SubscriptionStore.loadNormalized(context)
            val manager = NotificationManagerCompat.from(context)

            subscriptions.forEach { sub ->
                val days = sub.daysUntilRenewal(today)
                if (days in 0..REMINDER_DAYS_BEFORE &&
                    SubscriptionStore.lastNotifiedDay(context, sub.id) != todayEpoch
                ) {
                    val price = formatMoney(sub.price, sub.currency)
                    val text = strings.reminderNotificationText(days, price)
                    val intent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(MainActivity.EXTRA_ROUTE, "subscriptions")
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        context,
                        sub.id.hashCode(),
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                    )
                    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_stat_notification)
                        .setContentTitle(strings.reminderNotificationTitle(sub.name))
                        .setContentText(text)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent)
                        .build()
                    try {
                        manager.notify(sub.id.hashCode(), notification)
                        SubscriptionStore.setLastNotifiedDay(context, sub.id, todayEpoch)
                    } catch (_: SecurityException) {
                        // Permission was revoked between the check and notify.
                    }
                }
            }
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }

    companion object {
        const val REMINDER_DAYS_BEFORE = 3L
        const val CHANNEL_ID = "renewal_reminders"
        private const val WORK_NAME = "renewal_daily_check"

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                val strings = com.adawat.app.i18n.AppStrings(
                    com.adawat.app.i18n.LanguageStore.getLanguage(context)
                )
                // Recreate (same id) so the channel name follows the app language.
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    strings.channelName,
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = strings.channelDescription
                }
                manager?.createNotificationChannel(channel)
            }
        }

        fun schedule(context: Context) {
            ensureChannel(context)
            val now = LocalDateTime.now()
            var nextRun = now.toLocalDate().atTime(LocalTime.of(9, 0))
            if (!nextRun.isAfter(now)) {
                nextRun = nextRun.plusDays(1)
            }
            val initialDelay = Duration.between(now, nextRun).toMillis().coerceAtLeast(0L)

            val request = PeriodicWorkRequestBuilder<RenewalWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        }
    }
}

fun hasNotificationPermission(context: Context): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
}
