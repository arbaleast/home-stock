package com.homestock.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.*
import com.homestock.data.model.*
import com.homestock.widget.WidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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
    private val widgetUpdater: WidgetUpdater
) {
    private val categoryDao = db.categoryDao()
    private val itemDao = db.itemDao()
    private val inventoryDao = db.inventoryDao()
    private val consumptionDao = db.consumptionRecordDao()
    private val syncMetaDao = db.syncMetaDao()

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun isOnline(): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun fullSync(): SyncState = withContext(Dispatchers.IO) {
        // Skip network check for development
        // if (!isOnline()) return@withContext SyncState.Error("网络不可用")

        try {
            // 1. Push pending local records first
            pushPendingConsumptions()

            // 2. Pull categories
            val categoriesResp = api.getCategories()
            if (categoriesResp.isSuccessful) {
                val categories = categoriesResp.body() ?: emptyList()
                categoryDao.insertAll(categories.map {
                    CategoryEntity(it.id, it.name, it.createdAt)
                })
            }

            // 3. Pull items
            val itemsResp = api.getItems()
            if (itemsResp.isSuccessful) {
                val items = itemsResp.body() ?: emptyList()
                itemDao.insertAll(items.map {
                    ItemEntity(it.id, it.barcode, it.name, it.brand, it.categoryId,
                        it.unit, it.threshold, 0, it.createdAt, it.updatedAt)
                })
            }

            // 4. Pull inventory
            val invResp = api.getInventory(null, false)
            if (invResp.isSuccessful) {
                inventoryDao.deleteAll()
                invResp.body()?.forEach { iwi ->
                    inventoryDao.upsert(InventoryEntity(
                        id = 0,
                        itemId = iwi.id,
                        quantity = iwi.quantity,
                        updatedAt = iwi.updatedAt
                    ))
                }
            }

            // 5. Record sync time
            val now = LocalDate.now().format(dateFormatter)
            syncMetaDao.upsert(SyncMetaEntity("last_sync", now))
            // Update widget data after successful sync
            widgetUpdater.onSyncCompleted()
            SyncState.Success(now)
        } catch (e: Exception) {
            SyncState.Error("${e.message}")
        }
    }

    private suspend fun pushPendingConsumptions() {
        val pending = consumptionDao.getPendingSync()
        for (record in pending) {
            try {
                val req = ConsumeRequest(
                    itemId = record.itemId,
                    quantity = record.quantity.toInt(),
                    recordDate = record.recordDate
                )
                val resp = api.consumeInventory(req)
                if (resp.isSuccessful) {
                    consumptionDao.markSynced(record.id)
                }
            } catch (_: Exception) {
                // Will retry next sync
            }
        }
    }

    // --- Local-first wrappers for repository ---

    fun getCategoriesLocalFlow(): Flow<List<CategoryEntity>> = categoryDao.getAll()

    suspend fun createCategoryRemote(req: CreateCategoryRequest): Result<CategoryEntity> {
        return try {
            val resp = api.createCategory(req)
            if (resp.isSuccessful) {
                val c = resp.body()!!
                categoryDao.insert(CategoryEntity(c.id, c.name, c.createdAt))
                Result.success(CategoryEntity(c.id, c.name, c.createdAt))
            } else Result.failure(Exception("创建品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: Long): Result<Unit> {
        return try {
            val resp = api.deleteCategory(id)
            if (resp.isSuccessful) {
                categoryDao.deleteById(id)
                Result.success(Unit)
            } else Result.failure(Exception("删除品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCategory(id: Long, name: String): Result<Unit> {
        return try {
            val resp = api.updateCategory(id, UpdateCategoryRequest(name))
            if (resp.isSuccessful) {
                categoryDao.updateName(id, name)
                Result.success(Unit)
            } else Result.failure(Exception("更新品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createItem(req: CreateItemRequest): Result<Item> {
        return try {
            val resp = api.createItem(req)
            if (resp.isSuccessful) {
                val item = resp.body()!!
                itemDao.insert(ItemEntity(
                    id = item.id,
                    barcode = item.barcode,
                    name = item.name,
                    brand = item.brand,
                    categoryId = item.categoryId,
                    unit = item.unit,
                    threshold = item.threshold,
                    expiryDays = 0,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt
                ))
                Result.success(item)
            } else Result.failure(Exception("创建商品失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getInventoryLocal(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getAllWithInventory()

    fun getLowStockLocal(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getLowStock()

    fun getInventoryByCategoryLocal(categoryId: Long): Flow<List<ItemWithInventoryEntity>> =
        inventoryDao.getByCategory(categoryId)

    suspend fun addInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        // Update local inventory
        val existing = inventoryDao.getByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        if (existing != null) {
            inventoryDao.upsert(existing.copy(quantity = existing.quantity + quantity, updatedAt = now))
        } else {
            inventoryDao.upsert(InventoryEntity(itemId = itemId, quantity = quantity.toDouble(), updatedAt = now))
        }

        // Record consumption (local, marked pending sync)
        consumptionDao.insert(ConsumptionRecordEntity(
            itemId = itemId,
            quantity = quantity.toDouble(),
            recordType = "purchase",
            recordDate = recordDate,
            expiryDate = null,
            createdAt = now,
            pendingSync = 1
        ))

        // Try to sync immediately if online
        if (isOnline()) {
            try {
                val req = AddInventoryByItemRequest(itemId = itemId, quantity = quantity, recordDate = recordDate)
                api.addInventoryByItem(req)
            } catch (_: Exception) {}
        }
        // Update widget data after inventory change
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun consumeInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        val existing = inventoryDao.getByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        if (existing != null) {
            val newQty = (existing.quantity - quantity).coerceAtLeast(0.0)
            inventoryDao.upsert(existing.copy(quantity = newQty, updatedAt = now))
        }

        consumptionDao.insert(ConsumptionRecordEntity(
            itemId = itemId,
            quantity = quantity.toDouble(),
            recordType = "consume",
            recordDate = recordDate,
            expiryDate = null,
            createdAt = now,
            pendingSync = 1
        ))

        if (isOnline()) {
            try {
                val req = ConsumeRequest(itemId = itemId, quantity = quantity, recordDate = recordDate)
                api.consumeInventory(req)
            } catch (_: Exception) {}
        }
        // Update widget data after inventory change
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun getBarcodeItem(barcode: String): Result<Pair<ItemEntity?, Double?>> {
        return try {
            val resp = api.getItemByBarcode(barcode)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
                    val entity = ItemEntity(
                        id = body.item.id,
                        barcode = body.item.barcode,
                        name = body.item.name,
                        brand = body.item.brand,
                        categoryId = body.item.categoryId,
                        unit = body.item.unit,
                        threshold = body.item.threshold,
                        expiryDays = 0,
                        createdAt = body.item.createdAt,
                        updatedAt = body.item.updatedAt
                    )
                    Result.success(Pair(entity, body.quantity))
                } else {
                    // Try local
                    val local = itemDao.getByBarcode(barcode)
                    val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                    Result.success(Pair(local, qty))
                }
            } else if (resp.code() == 204) {
                val local = itemDao.getByBarcode(barcode)
                val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                Result.success(Pair(local, qty))
            } else {
                val local = itemDao.getByBarcode(barcode)
                val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                Result.success(Pair(local, qty))
            }
        } catch (e: Exception) {
            // Offline: try local
            val local = itemDao.getByBarcode(barcode)
            val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
            Result.success(Pair(local, qty))
        }
    }

    suspend fun getLastSyncTime(): String? = syncMetaDao.get("last_sync")?.lastSyncAt

    suspend fun hasPendingSync(): Boolean = consumptionDao.getPendingSync().isNotEmpty()

    // --- Stats & ShoppingList (online-only) ---

    suspend fun getMonthlyStats(months: Int): Result<MonthlyStatsResponse> {
        return try {
            val resp = api.getMonthlyStats(months)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取月度统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getCategoryStats(months: Int): Result<CategoryStatsResponse> {
        return try {
            val resp = api.getCategoryStats(months)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取类目统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getTopItems(months: Int, limit: Int): Result<TopItemsStatsResponse> {
        return try {
            val resp = api.getTopItems(months, limit)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取TOP统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getShoppingList(days: Int): Result<ShoppingListResponse> {
        return try {
            val resp = api.getShoppingList(days)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取采购清单失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun batchImportItems(items: List<BatchItem>): Result<BatchImportResult> {
        return try {
            val resp = api.batchImportItems(BatchImportRequest(items))
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("批量导入失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAllConsumption(from: String, to: String): Result<List<ConsumptionRecord>> {
        return try {
            val resp = api.getAllConsumption(from, to)
            if (resp.isSuccessful) Result.success(resp.body() ?: emptyList())
            else Result.failure(Exception("获取历史记录失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getForecast(days: Int): Result<List<ForecastItem>> {
        return try {
            val resp = api.getForecast(days)
            if (resp.isSuccessful) Result.success(resp.body()?.forecasts ?: emptyList())
            else Result.failure(Exception("获取预测失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Product knowledge base lookup (online-only, returns null if not found or offline)
    suspend fun lookupProduct(barcode: String): ProductLookupResult? {
        return try {
            val resp = api.lookupProduct(barcode)
            if (resp.isSuccessful) resp.body() else null
        } catch (e: Exception) { null }
    }
}
