package com.homestock.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.AppDatabase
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
                val criticalAlerts = alerts.filter { it.status == "expired" || it.status == "critical" }
                notificationHelper.showExpiryNotification(criticalAlerts)
            }
        } catch (_: Exception) {
            // Network error
        }

        try {
            // Check consumption forecast alerts
            val forecastResp = api.getForecast(30)
            if (forecastResp.isSuccessful) {
                val forecasts = forecastResp.body()?.forecasts ?: emptyList()
                val alertForecasts = forecasts.filter { it.status == "critical" || it.status == "warning" }
                notificationHelper.showConsumptionNotification(alertForecasts)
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
    }
}
