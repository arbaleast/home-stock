package com.homestock.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.homestock.R
import com.homestock.data.model.ExpiryAlert
import com.homestock.data.model.ForecastItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    companion object {
        const val CHANNEL_ID_EXPIRY = "homestock_expiry"
        const val CHANNEL_NAME_EXPIRY = "保质期提醒"
        const val NOTIFICATION_ID_EXPIRY = 1001

        const val CHANNEL_ID_CONSUMPTION = "homestock_consumption"
        const val CHANNEL_NAME_CONSUMPTION = "库存消耗提醒"
        const val NOTIFICATION_ID_CONSUMPTION = 1002
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Expiry channel
            val expiryChannel = NotificationChannel(
                CHANNEL_ID_EXPIRY,
                CHANNEL_NAME_EXPIRY,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "库存物品保质期到期提醒"
                enableVibration(true)
            }
            nm.createNotificationChannel(expiryChannel)

            // Consumption forecast channel
            val consumptionChannel = NotificationChannel(
                CHANNEL_ID_CONSUMPTION,
                CHANNEL_NAME_CONSUMPTION,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "库存消耗预测提醒 - 物品即将用完"
                enableVibration(true)
            }
            nm.createNotificationChannel(consumptionChannel)
        }
    }

    fun showExpiryNotification(alerts: List<ExpiryAlert>) {
        if (alerts.isEmpty()) return

        val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            alerts.any { it.status == "expired" } -> "⚠️ 有物品已过期！"
            alerts.any { it.status == "critical" } -> "🔴 有物品即将过期（≤3天）"
            else -> "🟡 有物品即将到期"
        }

        val summary = "${alerts.size} 个物品需要注意"

        val style = NotificationCompat.InboxStyle()
            .setBigContentTitle(title)
            .setSummaryText(summary)

        alerts.take(5).forEach { alert ->
            val line = when (alert.status) {
                "expired" -> "❌ ${alert.name} 已过期${kotlin.math.abs(alert.daysLeft)}天"
                "critical" -> "🔴 ${alert.name} 剩余${alert.daysLeft}天"
                else -> "🟡 ${alert.name} 剩余${alert.daysLeft}天" // already positive
            }
            style.addLine(line)
        }
        if (alerts.size > 5) {
            style.addLine("...还有${alerts.size - 5}个")
        }

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID_EXPIRY)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(style)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        try {
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID_EXPIRY, notification)
        } catch (_: SecurityException) {
            // Notification permission not granted
        }
    }

    fun showConsumptionNotification(forecasts: List<ForecastItem>) {
        if (forecasts.isEmpty()) return

        val intent = ctx.packageManager.getLaunchIntentForPackage(ctx.packageName)?.apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            ctx, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val criticalCount = forecasts.count { it.status == "critical" }
        val warningCount = forecasts.count { it.status == "warning" }

        val title = when {
            criticalCount > 0 -> "🔴 $criticalCount 个物品即将用完！"
            warningCount > 0 -> "🟠 $warningCount 个物品库存不足"
            else -> "🟡 库存提醒"
        }

        val summary = "${forecasts.size} 个物品需要注意"

        val style = NotificationCompat.InboxStyle()
            .setBigContentTitle(title)
            .setSummaryText(summary)

        forecasts.take(5).forEach { forecast ->
            val line = when (forecast.status) {
                "critical" -> "🔴 ${forecast.name} 预计${forecast.daysUntilEmpty}天后用完"
                "warning" -> "🟠 ${forecast.name} 库存不足（剩余${forecast.currentQty.toInt()}）"
                else -> "🟡 ${forecast.name} 预计${forecast.daysUntilEmpty}天后用完"
            }
            style.addLine(line)
        }
        if (forecasts.size > 5) {
            style.addLine("...还有${forecasts.size - 5}个")
        }

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID_CONSUMPTION)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(summary)
            .setStyle(style)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        try {
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID_CONSUMPTION, notification)
        } catch (_: SecurityException) {
            // Notification permission not granted
        }
    }

    fun cancelNotification() {
        NotificationManagerCompat.from(ctx).cancel(NOTIFICATION_ID_EXPIRY)
    }

    fun cancelConsumptionNotification() {
        NotificationManagerCompat.from(ctx).cancel(NOTIFICATION_ID_CONSUMPTION)
    }
}
