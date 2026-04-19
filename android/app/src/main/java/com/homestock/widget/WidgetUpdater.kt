package com.homestock.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.homestock.data.local.AppDatabase
import com.homestock.data.local.ItemWithInventoryEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Writes widget data to SharedPreferences and triggers widget updates.
 * Called after inventory changes and after sync operations.
 */
@Singleton
class WidgetUpdater @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: AppDatabase
) : com.homestock.data.widget.WidgetUpdater {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
    private val dateFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm")

    fun triggerWidgetUpdate() {
        val intent = Intent(context, StockWidgetProvider::class.java).apply {
            action = StockWidgetProvider.ACTION_REFRESH
        }
        context.sendBroadcast(intent)
    }

    /**
     * Call this after fullSync() completes.
     */
    override fun onSyncCompleted() {
        scope.launch {
            updateWidgetData()
        }
    }

    /**
     * Call this after inventory operations (add/consume).
     */
    override fun onInventoryChanged() {
        scope.launch {
            updateWidgetData()
        }
    }

    private suspend fun updateWidgetData() {
        try {
            val inventoryDao = db.inventoryDao()
            val lowStockItems: List<ItemWithInventoryEntity> = inventoryDao.getLowStock().first()
            val count = lowStockItems.size

            // Build top items string (itemId|name|quantity|threshold|||...)
            val topItemsStr = lowStockItems.take(5).joinToString("|||") { item ->
                "${item.item.id}|${item.item.name}|${item.quantity.toInt()}|${item.item.threshold}"
            }

            val now = LocalDateTime.now().format(dateFormatter)

            prefs.edit().apply {
                putInt("low_stock_count", count)
                putString("top_items", topItemsStr)
                putString("last_sync", now)
                apply()
            }

            triggerWidgetUpdate()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
