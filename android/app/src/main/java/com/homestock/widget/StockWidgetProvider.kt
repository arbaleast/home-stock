package com.homestock.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.homestock.MainActivity
import com.homestock.R

class StockWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH -> {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val thisWidget = ComponentName(context, StockWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
                onUpdate(context, appWidgetManager, appWidgetIds)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.homestock.widget.ACTION_REFRESH"
        const val EXTRA_WIDGET_ID = "widget_id"

        fun getCategoryId(prefs: android.content.SharedPreferences, widgetId: Int): Long {
            return prefs.getLong("category_$widgetId", -1L)
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val lowStockCount = prefs.getInt("low_stock_count", 0)
            val lastSync = prefs.getString("last_sync", "--") ?: "--"
            val topItemsStr = prefs.getString("top_items", null)

            val views = RemoteViews(context.packageName, R.layout.widget_stock)

            views.setTextViewText(R.id.widget_low_stock, "低库存: $lowStockCount 件")
            views.setTextViewText(R.id.widget_last_sync, "同步: $lastSync")

            // Build item list text (format: "itemId|name|qty|threshold|||...")
            val listText = if (!topItemsStr.isNullOrBlank()) {
                topItemsStr.split("|||").filter { it.isNotBlank() }.mapIndexed { index, itemStr ->
                    val parts = itemStr.split("|")
                    if (parts.size >= 4) "${index + 1}. ${parts[1]} (${parts[2]}/${parts[3]})"
                    else if (parts.isNotEmpty()) "${index + 1}. ${parts[0]}"
                    else ""
                }.joinToString("\n")
            } else "无低库存商品"
            views.setTextViewText(R.id.widget_list, listText)

            // Title click → MainActivity
            val mainIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val mainPendingIntent = PendingIntent.getActivity(
                context, 0, mainIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, mainPendingIntent)
            views.setOnClickPendingIntent(R.id.widget_low_stock, mainPendingIntent)

            // List click → MainActivity Inventory tab
            val listClickIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("target", "inventory")
            }
            val listPendingIntent = PendingIntent.getActivity(
                context, 2, listClickIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_list, listPendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun triggerUpdate(context: Context) {
            val intent = Intent(context, StockWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            context.sendBroadcast(intent)
        }
    }
}
