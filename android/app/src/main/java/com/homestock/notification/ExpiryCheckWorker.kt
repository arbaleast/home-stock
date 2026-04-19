package com.homestock.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.AppDatabase
import com.homestock.data.model.ForecastItem
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class ExpiryCheckWorker @AssistedInject constructor(
    @Assisted private val ctx: Context,
    @Assisted workerParams: WorkerParameters,
    private val api: HomeStockApi,
    private val notificationHelper: NotificationHelper,
    private val db: AppDatabase
) : CoroutineWorker(ctx, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // Try online first
            if (isNetworkAvailable()) {
                fetchAndNotify()
            } else {
                // Offline: check local inventory for expiring items
                checkLocalExpiringItems()
            }
            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    private suspend fun fetchAndNotify() {
        try {
            // Check expiry alerts
            val expiryResp = api.getExpiryAlerts(7)
            if (expiryResp.isSuccessful) {
                val alerts = expiryResp.body()?.alerts ?: emptyList()
                val criticalAlerts = alerts.filter { alert ->
                    !isAlreadyNotified(ctx, alert.itemId)
                }.filter { it.status == "expired" || it.status == "critical" }
                if (criticalAlerts.isNotEmpty()) {
                    notificationHelper.showExpiryNotification(criticalAlerts)
                    criticalAlerts.forEach { alert -> markNotified(ctx, alert.itemId) }
                }
            }
        } catch (_: Exception) {
            // Network error
        }

        try {
            // Check low stock alerts via inventory endpoint (quantity <= threshold)
            val inventoryResp = api.getInventory(lowStock = true)
            if (inventoryResp.isSuccessful) {
                val items = inventoryResp.body() ?: emptyList()
                if (items.isNotEmpty()) {
                    // Adapt to ForecastItem for reuse of existing notification
                    val forecasts = items.map { item ->
                        ForecastItem(
                            itemId = item.id,
                            name = item.name,
                            category = "",
                            status = if (item.quantity <= 0) "critical" else "warning",
                            daysUntilEmpty = 0,
                            currentQty = item.quantity,
                            avgDailyConsume = 0.0,
                            estimatedEmptyDate = null
                        )
                    }
                    notificationHelper.showConsumptionNotification(forecasts)
                }
            }
        } catch (_: Exception) {
            // Low stock check failed, skip
        }

        try {
            // Check consumption forecast via forecast endpoint (days until empty)
            val forecastResp = api.getForecast(30)
            if (forecastResp.isSuccessful) {
                val resp = forecastResp.body()
                val forecasts = resp?.forecasts?.filter { it.status == "critical" || it.status == "warning" }
                    ?: emptyList()
                if (forecasts.isNotEmpty()) {
                    notificationHelper.showConsumptionNotification(forecasts)
                }
            }
        } catch (_: Exception) {
            // Forecast check failed, skip
        }
    }

    private suspend fun checkLocalExpiringItems() {
        // For offline mode, we check inventory with expiry_days
        // This requires inventory records with expiry info
        // Since our local DB tracks consumption records with expiry dates,
        // we can query locally if available
        // For now, skip local check (requires expiry tracking in local DB)
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        return cap.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    companion object {
        const val WORK_NAME = "expiry_check"
        private const val PREFS = "expiry_notified"
        private const val KEY_PREFIX = "notified_"
        private const val NOTIFY_INTERVAL_MS = 24 * 60 * 60 * 1000L // 24 hours

        fun schedule(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = PeriodicWorkRequestBuilder<ExpiryCheckWorker>(
                6, TimeUnit.HOURS,
                15, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 30, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun runOnce(context: Context) {
            val request = OneTimeWorkRequestBuilder<ExpiryCheckWorker>()
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }

        /**
         * Check if item was already notified within the last 24 hours.
         * Returns true if should skip notification (already notified recently).
         */
        fun isAlreadyNotified(context: Context, itemId: Long): Boolean {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val timestamp = prefs.getLong("$KEY_PREFIX$itemId", 0L)
            val now = System.currentTimeMillis()
            if (timestamp > 0 && now - timestamp < NOTIFY_INTERVAL_MS) {
                return true
            }
            // Clean up stale entry
            if (timestamp > 0) prefs.edit().remove("$KEY_PREFIX$itemId").apply()
            return false
        }

        /**
         * Record that an item was notified now.
         */
        fun markNotified(context: Context, itemId: Long) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putLong("$KEY_PREFIX$itemId", System.currentTimeMillis())
                .apply()
        }
    }
}
