package com.homestock.data.repository

import com.homestock.data.api.BackupData
import com.homestock.data.api.BackupResult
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
    private val syncManager: SyncManager,
    private val remoteDataSource: com.homestock.data.remote.RemoteDataSource
) {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // Backup & Restore (bypass normal sync)
    suspend fun exportBackup(): Result<BackupData> = remoteDataSource.exportBackup()

    suspend fun importBackup(data: BackupData): Result<BackupResult> {
        val result = remoteDataSource.importBackup(data)
        if (result.isSuccess) {
            // After import, force a full sync to pull the new data
            syncManager.fullSync()
        }
        return result
    }

    fun getCategories(): Flow<List<Category>> = syncManager.getCategoriesLocalFlow().map { list -> list.map { it.toModel() } }

    suspend fun createCategory(name: String): Result<CategoryEntity> =
        syncManager.createCategoryRemote(CreateCategoryRequest(name))

    suspend fun deleteCategory(id: Long): Result<Unit> =
        syncManager.deleteCategory(id)

    suspend fun updateCategory(id: Long, name: String): Result<Unit> =
        syncManager.updateCategory(id, name)

    suspend fun createItem(req: CreateItemRequest): Result<Item> =
        syncManager.createItem(req)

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

    fun getAllConsumption(from: String, to: String): Flow<Result<List<ConsumptionRecord>>> = flow {
        if (!syncManager.isOnline()) {
            emit(Result.failure(Exception("离线模式暂不支持消费历史")))
            return@flow
        }
        try {
            val resp = syncManager.getAllConsumption(from, to)
            if (resp.isSuccess) emit(Result.success(resp.getOrNull() ?: emptyList()))
            else emit(Result.failure(resp.exceptionOrNull() ?: Exception("获取消费历史失败")))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }

    suspend fun sync(): SyncState = syncManager.deltaSync()

    suspend fun isOnline(): Boolean = syncManager.isOnline()

    suspend fun getLastSyncTime(): String? = syncManager.getLastSyncTime()

    suspend fun hasPendingSync(): Boolean = syncManager.hasPendingSync()

    suspend fun getMonthlyStats(months: Int = 6): Result<MonthlyStatsResponse> =
        syncManager.getMonthlyStats(months)

    suspend fun getCategoryStats(months: Int = 6): Result<CategoryStatsResponse> =
        syncManager.getCategoryStats(months)

    suspend fun getTopItems(months: Int = 6, limit: Int = 10): Result<TopItemsStatsResponse> =
        syncManager.getTopItems(months, limit)

    suspend fun getShoppingList(days: Int = 30): Result<ShoppingListResponse> =
        syncManager.getShoppingList(days)

    suspend fun batchImportItems(items: List<BatchItem>): Result<BatchImportResult> =
        syncManager.batchImportItems(items)

    suspend fun lookupProduct(barcode: String): ProductLookupResult? =
        syncManager.lookupProduct(barcode)
}