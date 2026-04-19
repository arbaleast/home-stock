package com.homestock.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import com.homestock.R
import com.homestock.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WidgetConfigActivity : Activity() {

    private var selectedCategoryId: Long = -1L
    private var categoryMap: List<Pair<Long, String>> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        setContentView(R.layout.widget_config)

        val appWidgetId = intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID)
            ?: run {
                finish()
                return
            }

        loadCategories(appWidgetId)
    }

    private fun loadCategories(appWidgetId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getInstance(this@WidgetConfigActivity)
                val categories = db.categoryDao().getAllOnce()
                categoryMap = categories.map { it.id to it.name }

                withContext(Dispatchers.Main) {
                    setupSpinner(appWidgetId)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    setupSpinner(appWidgetId)
                }
            }
        }
    }

    private fun setupSpinner(appWidgetId: Int) {
        val spinner = findViewById<Spinner>(R.id.config_category_spinner)
        val displayList = listOf("全部") + categoryMap.map { it.second }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, displayList)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter

        // Load saved category
        val prefs = getSharedPreferences("widget_prefs", MODE_PRIVATE)
        val savedCategoryId = prefs.getLong("category_$appWidgetId", -1L)
        val savedPosition = if (savedCategoryId == -1L) 0 else {
            categoryMap.indexOfFirst { it.first == savedCategoryId }.takeIf { it >= 0 }?.let { it + 1 } ?: 0
        }
        spinner.setSelection(savedPosition)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategoryId = if (position == 0) -1L else categoryMap[position - 1].first
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                selectedCategoryId = -1L
            }
        }

        findViewById<View>(R.id.config_save_btn).setOnClickListener {
            saveAndFinish(appWidgetId)
        }
    }

    private fun saveAndFinish(appWidgetId: Int) {
        val prefs = getSharedPreferences("widget_prefs", MODE_PRIVATE)
        prefs.edit().putLong("category_$appWidgetId", selectedCategoryId).apply()

        val appWidgetManager = AppWidgetManager.getInstance(this)
        StockWidgetProvider.updateAppWidget(this, appWidgetManager, appWidgetId)

        val resultValue = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
        setResult(RESULT_OK, resultValue)
        finish()
    }
}
