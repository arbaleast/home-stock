package com.homestock.data.widget

interface WidgetUpdater {
    fun onSyncCompleted()
    fun onInventoryChanged()
}
