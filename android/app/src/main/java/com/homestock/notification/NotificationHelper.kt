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
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    companion object {
        const val CHANNEL_ID = "homestock_expiry"
        const val CHANNEL_NAME = "保质期提醒"
        const val NOTIFICATION_ID = 1001
    }

    init {
        createChannel()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "库存物品保质期到期提醒"
                enableVibration(true)
            }
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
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

        val notification = NotificationCompat.Builder(ctx, CHANNEL_ID)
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
            NotificationManagerCompat.from(ctx).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Notification permission not granted
        }
    }

    fun cancelNotification() {
        NotificationManagerCompat.from(ctx).cancel(NOTIFICATION_ID)
    }
}
