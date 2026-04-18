package com.homestock.data.repository

import com.homestock.data.local.*
import com.homestock.data.model.*
import com.homestock.data.sync.SyncManager
import com.homestock.data.sync.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeStockRepository @Inject constructor(
    private val syncManager: SyncManager
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // Categories
    fun getCategories(): Flow<List<Category>> = syncManager.getCategoriesLocalFlow().map { list -> list.map { it.toModel() } }

    suspend fun createCategory(name: String): Result<CategoryEntity> =
        syncManager.createCategoryRemote(CreateCategoryRequest(name))

    suspend fun deleteCategory(id: Long): Result<Unit> =
        syncManager.deleteCategory(id)

    suspend fun updateCategory(id: Long, name: String): Result<Unit> =
        syncManager.updateCategory(id, name)

    suspend fun createItem(req: CreateItemRequest): Result<Item> =
        syncManager.createItem(req)

    // Inventory
    fun getInventory(): Flow<List<ItemWithInventoryEntity>> = syncManager.getInventoryLocal()

    fun getLowStock(): Flow<List<ItemWithInventoryEntity>> = syncManager.getLowStockLocal()

    fun getInventoryByCategory(categoryId: Long): Flow<List<ItemWithInventoryEntity>> =
        syncManager.getInventoryByCategoryLocal(categoryId)

    suspend fun addInventory(itemId: Long, quantity: Int, recordDate: String): Result<Unit> =
        syncManager.addInventoryLocal(itemId, quantity, recordDate)

    suspend fun consumeInventory(itemId: Long, quantity: Int, recordDate: String): Result<Unit> =
        syncManager.consumeInventoryLocal(itemId, quantity, recordDate)

    suspend fun getBarcodeItem(barcode: String): Result<Pair<ItemEntity?, Double?>> =
        syncManager.getBarcodeItem(barcode)

    // Forecast
    fun getForecast(days: Int = 30): Flow<Result<List<ForecastItem>>> = flow {
        if (!syncManager.isOnline()) {
            emit(Result.failure(Exception("离线模式")))
            return@flow
        }
        try {
            val resp = syncManager.getForecast(days)
            if (resp.isSuccess) emit(Result.success(resp.getOrNull() ?: emptyList()))
            else emit(Result.failure(resp.exceptionOrNull() ?: Exception("获取预测失败")))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Consumption history
    fun getAllConsumption(from: String, to: String): Flow<Result<List<ConsumptionRecord>>> = flow {
        if (!syncManager.isOnline()) {
            emit(Result.failure(Exception("\u79bb\u7ebf\u6a21\u5f0f\u6682\u4e0d\u652f\u6301\u6d88\u8d39\u5386\u53f2")))
            return@flow
        }
        try {
            val resp = syncManager.getAllConsumption(from, to)
            if (resp.isSuccess) emit(Result.success(resp.getOrNull() ?: emptyList()))
            else emit(Result.failure(resp.exceptionOrNull() ?: Exception("\u83b7\u53d6\u6d88\u8d39\u5386\u53f2\u5931\u8d25")))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    // Sync
    suspend fun sync(): SyncState = syncManager.fullSync()

    suspend fun incrementalSync(): SyncState = syncManager.incrementalSync()

    suspend fun resolveConflict(conflict: SyncConflict, acceptLocal: Boolean): Result<Unit> =
        syncManager.resolveConflictLocally(conflict, acceptLocal)

    suspend fun setConflictModeLWW(lww: Boolean) = syncManager.setConflictMode(lww)

    suspend fun getConflictMode(): String = syncManager.getConflictMode()

    suspend fun isOnline(): Boolean = syncManager.isOnline()

    suspend fun getLastSyncTime(): String? = syncManager.getLastSyncTime()

    suspend fun hasPendingSync(): Boolean = syncManager.hasPendingSync()

    // Stats (online-only)
    suspend fun getMonthlyStats(months: Int = 6): Result<MonthlyStatsResponse> =
        syncManager.getMonthlyStats(months)

    suspend fun getCategoryStats(months: Int = 6): Result<CategoryStatsResponse> =
        syncManager.getCategoryStats(months)

    suspend fun getTopItems(months: Int = 6, limit: Int = 10): Result<TopItemsStatsResponse> =
        syncManager.getTopItems(months, limit)

    // Shopping list (online-only)
    suspend fun getShoppingList(days: Int = 30): Result<ShoppingListResponse> =
        syncManager.getShoppingList(days)

    // Batch import (online-only)
    suspend fun batchImportItems(items: List<BatchItem>): Result<BatchImportResult> =
        syncManager.batchImportItems(items)

    // Product knowledge base lookup (online-only, null if not found or offline)
    suspend fun lookupProduct(barcode: String): ProductLookupResult? =
        syncManager.lookupProduct(barcode)

    // External barcode lookup via /barcode/lookup (91shops + Open Food Facts)
    suspend fun lookupBarcode(barcode: String): ProductLookupResult? =
        syncManager.lookupBarcode(barcode)
}
