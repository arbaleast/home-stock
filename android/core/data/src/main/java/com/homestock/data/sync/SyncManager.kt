package com.homestock.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.AppDatabase
import com.homestock.data.local.CategoryEntity
import com.homestock.data.local.ConsumptionRecordEntity
import com.homestock.data.local.InventoryEntity
import com.homestock.data.local.ItemEntity
import com.homestock.data.local.ItemWithInventoryEntity
import com.homestock.data.local.LocalDataSource
import com.homestock.data.model.*
import com.homestock.data.remote.RemoteDataSource
import com.homestock.data.widget.WidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
    data class Success(val ts: String) : SyncState()
    data class Error(val msg: String) : SyncState()
}

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val api: HomeStockApi,
    private val db: AppDatabase,
    private val local: LocalDataSource,
    private val remote: RemoteDataSource,
    private val widgetUpdater: WidgetUpdater
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun isOnline(): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun deltaSync(): SyncState = withContext(Dispatchers.IO) {
        try {
            pushPendingConsumptions()
            val since = local.getLastSyncTime()
            // Delta: only fetch records updated since last sync
            val categories = remote.getCategories(since)
            local.insertCategories(categories.map {
                CategoryEntity(it.id, it.name, it.createdAt)
            })
            val items = remote.getItems(since)
            local.insertItems(items.map {
                ItemEntity(it.id, it.barcode, it.name, it.brand, it.categoryId,
                    it.unit, it.threshold, 0, it.createdAt, it.updatedAt)
            })
            val invList = remote.getInventory(null, false, since)
            local.upsertInventories(invList.map { iwi ->
                InventoryEntity(id = 0, itemId = iwi.id, quantity = iwi.quantity, updatedAt = iwi.updatedAt)
            })
            val now = LocalDate.now().format(dateFormatter)
            local.setLastSyncTime(now)
            widgetUpdater.onSyncCompleted()
            SyncState.Success(now)
        } catch (e: Exception) {
            // Delta failed, fall back to full sync
            fullSync()
        }
    }

    // Full sync: re-downloads everything (fallback or initial sync)
    suspend fun fullSync(): SyncState = withContext(Dispatchers.IO) {
        try {
            pushPendingConsumptions()
            val categories = remote.getCategories(null)
            local.insertCategories(categories.map {
                CategoryEntity(it.id, it.name, it.createdAt)
            })
            val items = remote.getItems(null)
            local.insertItems(items.map {
                ItemEntity(it.id, it.barcode, it.name, it.brand, it.categoryId,
                    it.unit, it.threshold, 0, it.createdAt, it.updatedAt)
            })
            val invList = remote.getInventory(null, false, null)
            local.deleteAllInventory()
            invList.forEach { iwi ->
                local.upsertInventory(InventoryEntity(
                    id = 0, itemId = iwi.id, quantity = iwi.quantity, updatedAt = iwi.updatedAt
                ))
            }
            val now = LocalDate.now().format(dateFormatter)
            local.setLastSyncTime(now)
            widgetUpdater.onSyncCompleted()
            SyncState.Success(now)
        } catch (e: Exception) {
            SyncState.Error("${e.message}")
        }
    }

    private suspend fun pushPendingConsumptions() {
        val pending = local.getPendingSyncRecords()
        for (record in pending) {
            val req = ConsumeRequest(itemId = record.itemId, quantity = record.quantity.toInt(), recordDate = record.recordDate)
            if (remote.pushPendingConsumption(req)) {
                local.markConsumptionSynced(record.id)
            }
        }
    }

    // --- Category ---
    fun getCategoriesLocalFlow(): Flow<List<CategoryEntity>> = local.getCategoriesFlow()

    suspend fun createCategoryRemote(req: CreateCategoryRequest): Result<CategoryEntity> {
        return remote.createCategory(req).map { c ->
            val entity = CategoryEntity(c.id, c.name, c.createdAt)
            local.insertCategory(entity)
            entity
        }
    }

    suspend fun deleteCategory(id: Long): Result<Unit> {
        return remote.deleteCategory(id).onSuccess { local.deleteCategoryById(id) }
    }

    suspend fun updateCategory(id: Long, name: String): Result<Unit> {
        return remote.updateCategory(id, UpdateCategoryRequest(name)).onSuccess { local.updateCategoryName(id, name) }
    }

    // --- Item ---
    suspend fun createItem(req: CreateItemRequest): Result<Item> {
        return remote.createItem(req).onSuccess { item ->
            local.insertItem(ItemEntity(
                id = item.id, barcode = item.barcode, name = item.name, brand = item.brand,
                categoryId = item.categoryId, unit = item.unit, threshold = item.threshold,
                expiryDays = 0, createdAt = item.createdAt, updatedAt = item.updatedAt
            ))
        }
    }

    // --- Inventory ---
    fun getInventoryLocal(): Flow<List<ItemWithInventoryEntity>> = local.getInventoryFlow()
    fun getLowStockLocal(): Flow<List<ItemWithInventoryEntity>> = local.getLowStockFlow()
    fun getInventoryByCategoryLocal(categoryId: Long): Flow<List<ItemWithInventoryEntity>> =
        local.getInventoryByCategoryFlow(categoryId)

    suspend fun addInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        val existing = local.getInventoryByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        local.upsertInventory(itemId, (existing?.quantity ?: 0.0) + quantity, now)
        local.insertConsumptionRecord(ConsumptionRecordEntity(
            itemId = itemId, quantity = quantity.toDouble(), recordType = "purchase",
            recordDate = recordDate, expiryDate = null, createdAt = now, pendingSync = 1
        ))
        if (isOnline()) {
            try {
                remote.addInventoryByItem(AddInventoryByItemRequest(itemId = itemId, quantity = quantity, recordDate = recordDate))
            } catch (e: Exception) {
                // 网络失败，本地已记录 pendingSync=1，下次 sync() 会自动推送
            }
        }
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun consumeInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        val existing = local.getInventoryByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        if (existing != null) {
            local.upsertInventory(itemId, (existing.quantity - quantity).coerceAtLeast(0.0), now)
        }
        local.insertConsumptionRecord(ConsumptionRecordEntity(
            itemId = itemId, quantity = quantity.toDouble(), recordType = "consume",
            recordDate = recordDate, expiryDate = null, createdAt = now, pendingSync = 1
        ))
        if (isOnline()) {
            try {
                remote.consumeInventory(ConsumeRequest(itemId = itemId, quantity = quantity, recordDate = recordDate))
            } catch (e: Exception) {
                // 网络失败，本地已记录 pendingSync=1，下次 sync() 会自动推送
            }
        }
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun getBarcodeItem(barcode: String): Result<Pair<ItemEntity?, Double?>> {
        val remoteResult = remote.getItemByBarcode(barcode)
        if (remoteResult != null) {
            val (item, qty) = remoteResult
            if (item != null) {
                val entity = ItemEntity(
                    id = item.id, barcode = item.barcode, name = item.name, brand = item.brand,
                    categoryId = item.categoryId, unit = item.unit, threshold = item.threshold,
                    expiryDays = 0, createdAt = item.createdAt, updatedAt = item.updatedAt
                )
                return Result.success(Pair(entity, qty))
            }
        }
        val localItem = local.getItemByBarcode(barcode)
        val qty = localItem?.let { local.getInventoryByItemId(it.id)?.quantity }
        return Result.success(Pair(localItem, qty))
    }

    // --- Sync Meta ---
    suspend fun getLastSyncTime(): String? = local.getLastSyncTime()
    suspend fun hasPendingSync(): Boolean = local.hasPendingSync()

    // --- Stats ---
    suspend fun getMonthlyStats(months: Int): Result<MonthlyStatsResponse> =
        remote.getMonthlyStats(months)?.let { Result.success(it) } ?: Result.failure(Exception("获取月度统计失败"))

    suspend fun getCategoryStats(months: Int): Result<CategoryStatsResponse> =
        remote.getCategoryStats(months)?.let { Result.success(it) } ?: Result.failure(Exception("获取类目统计失败"))

    suspend fun getTopItems(months: Int, limit: Int): Result<TopItemsStatsResponse> =
        remote.getTopItems(months, limit)?.let { Result.success(it) } ?: Result.failure(Exception("获取TOP统计失败"))

    // --- Shopping ---
    suspend fun getShoppingList(days: Int): Result<ShoppingListResponse> =
        remote.getShoppingList(days)?.let { Result.success(it) } ?: Result.failure(Exception("获取采购清单失败"))

    // --- Consumption History ---
    suspend fun getAllConsumption(from: String, to: String): Result<List<ConsumptionRecord>> =
        try { Result.success(remote.getAllConsumption(from, to)) } catch (e: Exception) { Result.failure(e) }

    // --- Forecast ---
    suspend fun getForecast(days: Int): Result<List<ForecastItem>> =
        remote.getForecast(days)?.let { Result.success(it) } ?: Result.failure(Exception("获取预测失败"))

    // --- Batch ---
    suspend fun batchImportItems(items: List<BatchItem>): Result<BatchImportResult> =
        remote.batchImportItems(BatchImportRequest(items))?.let { Result.success(it) } ?: Result.failure(Exception("批量导入失败"))

    // --- Product Lookup ---
    suspend fun lookupProduct(barcode: String): ProductLookupResult? = remote.lookupProduct(barcode)
}
