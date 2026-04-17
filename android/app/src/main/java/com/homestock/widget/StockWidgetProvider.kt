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
        if (intent.action == ACTION_REFRESH) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val thisWidget = ComponentName(context, StockWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(thisWidget)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.homestock.widget.ACTION_REFRESH"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_stock)

            // Click opens app
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_low_stock, pendingIntent)
            views.setOnClickPendingIntent(R.id.widget_list, pendingIntent)

            // Read data from SharedPreferences
            val prefs = context.getSharedPreferences("widget_prefs", Context.MODE_PRIVATE)
            val lowStockCount = prefs.getInt("low_stock_count", -1)
            val lastSync = prefs.getString("last_sync", null)
            val topItemsJson = prefs.getString("top_items", null)

            if (lowStockCount >= 0) {
                views.setTextViewText(R.id.widget_low_stock, "低库存: $lowStockCount 件")
            } else {
                views.setTextViewText(R.id.widget_low_stock, "低库存: --")
            }

            if (lastSync != null) {
                views.setTextViewText(R.id.widget_last_sync, "同步: $lastSync")
            } else {
                views.setTextViewText(R.id.widget_last_sync, "同步: --")
            }

            // Parse and display top low-stock items (format: "name|qty|threshold|||...")
            val listText = if (!topItemsJson.isNullOrEmpty()) {
                topItemsJson.split("|||").filter { it.isNotEmpty() }.mapIndexed { index, itemStr ->
                    val parts = itemStr.split("|")
                    if (parts.size >= 3) {
                        "${index + 1}. ${parts[0]} (${parts[1]}/${parts[2]})"
                    } else if (parts.isNotEmpty()) {
                        "${index + 1}. ${parts[0]}"
                    } else ""
                }.joinToString("\n")
            } else ""

            views.setTextViewText(R.id.widget_list, if (listText.isNotEmpty()) listText else "无低库存物品")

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
