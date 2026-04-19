package com.homestock.data.remote

import com.homestock.data.api.BackupData
import com.homestock.data.api.BackupResult
import com.homestock.data.api.HomeStockApi
import com.homestock.data.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteDataSource @Inject constructor(
    private val api: HomeStockApi
) {
    // --- Category ---
    suspend fun createCategory(req: CreateCategoryRequest): Result<Category> = safeApi {
        val resp = api.createCategory(req)
        if (resp.isSuccessful) resp.body()!! else throw Exception("创建品类失败: ${resp.code()}")
    }

    suspend fun updateCategory(id: Long, req: UpdateCategoryRequest): Result<Unit> = safeApi {
        val resp = api.updateCategory(id, req)
        if (resp.isSuccessful) Unit else throw Exception("更新品类失败: ${resp.code()}")
    }

    suspend fun deleteCategory(id: Long): Result<Unit> = safeApi {
        val resp = api.deleteCategory(id)
        if (resp.isSuccessful) Unit else throw Exception("删除品类失败: ${resp.code()}")
    }

    suspend fun getCategories(since: String? = null): List<Category> = api.getCategories(since).body() ?: emptyList()

    // --- Item ---
    suspend fun createItem(req: CreateItemRequest): Result<Item> = safeApi {
        val resp = api.createItem(req)
        if (resp.isSuccessful) resp.body()!! else throw Exception("创建商品失败: ${resp.code()}")
    }

    suspend fun getItems(since: String? = null): List<Item> = api.getItems(since = since).body() ?: emptyList()

    // --- Inventory ---
    suspend fun getInventory(itemId: Long?, withZero: Boolean, since: String? = null): List<ItemWithInventory> {
        val resp = api.getInventory(itemId, withZero, since)
        return if (resp.isSuccessful) resp.body() ?: emptyList() else emptyList()
    }

    suspend fun addInventoryByItem(req: AddInventoryByItemRequest): Result<Unit> = safeApi {
        val resp = api.addInventoryByItem(req)
        if (resp.isSuccessful) Unit else throw Exception("入库失败: ${resp.code()}")
    }

    suspend fun consumeInventory(req: ConsumeRequest): Result<Unit> = safeApi {
        val resp = api.consumeInventory(req)
        if (resp.isSuccessful) Unit else throw Exception("消费失败: ${resp.code()}")
    }

    suspend fun pushPendingConsumption(req: ConsumeRequest): Boolean {
        return try {
            api.consumeInventory(req).isSuccessful
        } catch (_: Exception) { false }
    }

    // --- Barcode / Product ---
    suspend fun getItemByBarcode(barcode: String): Pair<Item?, Double?>? {
        return try {
            val resp = api.getItemByBarcode(barcode)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) Pair(body.item, body.quantity) else null
            } else null
        } catch (_: Exception) { null }
    }

    suspend fun lookupProduct(barcode: String): ProductLookupResult? {
        return try {
            val resp = api.lookupProduct(barcode)
            if (resp.isSuccessful) resp.body() else null
        } catch (_: Exception) { null }
    }

    // --- Stats ---
    suspend fun getMonthlyStats(months: Int): MonthlyStatsResponse? {
        val resp = api.getMonthlyStats(months)
        return if (resp.isSuccessful) resp.body() else null
    }

    suspend fun getCategoryStats(months: Int): CategoryStatsResponse? {
        val resp = api.getCategoryStats(months)
        return if (resp.isSuccessful) resp.body() else null
    }

    suspend fun getTopItems(months: Int, limit: Int): TopItemsStatsResponse? {
        val resp = api.getTopItems(months, limit)
        return if (resp.isSuccessful) resp.body() else null
    }

    // --- Shopping & History ---
    suspend fun getShoppingList(days: Int): ShoppingListResponse? {
        val resp = api.getShoppingList(days)
        return if (resp.isSuccessful) resp.body() else null
    }

    suspend fun getAllConsumption(from: String, to: String): List<ConsumptionRecord> {
        val resp = api.getAllConsumption(from, to)
        return if (resp.isSuccessful) resp.body() ?: emptyList() else emptyList()
    }

    suspend fun getForecast(days: Int): List<ForecastItem>? {
        val resp = api.getForecast(days)
        return if (resp.isSuccessful) resp.body()?.forecasts else null
    }

    // --- Batch ---
    suspend fun batchImportItems(req: BatchImportRequest): BatchImportResult? {
        val resp = api.batchImportItems(req)
        return if (resp.isSuccessful) resp.body() else null
    }

    // --- Backup & Restore ---
    suspend fun exportBackup(): Result<BackupData> = safeApi {
        val resp = api.exportBackup()
        if (resp.isSuccessful) resp.body()!! else throw Exception("导出失败: ${resp.code()}")
    }

    suspend fun importBackup(data: BackupData): Result<BackupResult> = safeApi {
        val resp = api.importBackup(data)
        if (resp.isSuccessful) resp.body()!! else throw Exception("导入失败: ${resp.code()}")
    }

    private suspend fun <T> safeApi(block: suspend () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
