package com.homestock.data.local

import com.homestock.data.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocalDataSource @Inject constructor(
    private val db: AppDatabase
) {
    private val categoryDao = db.categoryDao()
    private val itemDao = db.itemDao()
    private val inventoryDao = db.inventoryDao()
    private val consumptionDao = db.consumptionRecordDao()
    private val syncMetaDao = db.syncMetaDao()

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    // --- Category ---
    fun getCategoriesFlow(): Flow<List<CategoryEntity>> = categoryDao.getAll()

    suspend fun insertCategory(entity: CategoryEntity) = categoryDao.insert(entity)
    suspend fun insertCategories(entities: List<CategoryEntity>) = categoryDao.insertAll(entities)
    suspend fun deleteCategoryById(id: Long) = categoryDao.deleteById(id)
    suspend fun updateCategoryName(id: Long, name: String) = categoryDao.updateName(id, name)

    // --- Item ---
    suspend fun insertItem(entity: ItemEntity) = itemDao.insert(entity)
    suspend fun insertItems(entities: List<ItemEntity>) = itemDao.insertAll(entities)
    suspend fun getItemByBarcode(barcode: String): ItemEntity? = itemDao.getByBarcode(barcode)

    // --- Inventory ---
    fun getInventoryFlow(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getAllWithInventory()
    fun getLowStockFlow(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getLowStock()
    fun getInventoryByCategoryFlow(categoryId: Long): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getByCategory(categoryId)
    suspend fun getInventoryByItemId(itemId: Long): InventoryEntity? = inventoryDao.getByItemId(itemId)
    suspend fun upsertInventory(entity: InventoryEntity) = inventoryDao.upsert(entity)
    suspend fun upsertInventories(entities: List<InventoryEntity>) = inventoryDao.upsertAll(entities)
    suspend fun deleteAllInventory() = inventoryDao.deleteAll()
    suspend fun upsertInventory(itemId: Long, quantity: Double, updatedAt: String) {
        val existing = inventoryDao.getByItemId(itemId)
        if (existing != null) {
            inventoryDao.upsert(existing.copy(quantity = quantity, updatedAt = updatedAt))
        } else {
            inventoryDao.upsert(InventoryEntity(itemId = itemId, quantity = quantity, updatedAt = updatedAt))
        }
    }

    // --- Consumption ---
    suspend fun insertConsumptionRecord(entity: ConsumptionRecordEntity) = consumptionDao.insert(entity)
    suspend fun getPendingSyncRecords() = consumptionDao.getPendingSync()
    suspend fun markConsumptionSynced(id: Long) = consumptionDao.markSynced(id)

    // --- Sync Meta ---
    suspend fun getLastSyncTime(): String? = syncMetaDao.get("last_sync")?.lastSyncAt
    suspend fun setLastSyncTime(time: String) = syncMetaDao.upsert(SyncMetaEntity("last_sync", time))
    suspend fun hasPendingSync(): Boolean = consumptionDao.getPendingSync().isNotEmpty()
}
