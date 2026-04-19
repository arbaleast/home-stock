package com.homestock.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY name ASC")
    fun getAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY name ASC")
    suspend fun getAllOnce(): List<CategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: CategoryEntity)

    @Delete
    suspend fun delete(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM categories")
    suspend fun deleteAll()

    @Query("UPDATE categories SET name = :name WHERE id = :id")
    suspend fun updateName(id: Long, name: String)
}

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAll(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items ORDER BY name ASC")
    suspend fun getAllOnce(): List<ItemEntity>

    @Query("SELECT * FROM items WHERE id = :id")
    suspend fun getById(id: Long): ItemEntity?

    @Query("SELECT * FROM items WHERE barcode = :barcode")
    suspend fun getByBarcode(barcode: String): ItemEntity?

    @Query("SELECT * FROM items WHERE categoryId = :categoryId ORDER BY name ASC")
    fun getByCategory(categoryId: Long): Flow<List<ItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemEntity): Long

    @Update
    suspend fun update(item: ItemEntity)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM items")
    suspend fun deleteAll()

    @Query("UPDATE items SET expiryDays = :expiryDays WHERE id = :itemId")
    suspend fun updateExpiryDays(itemId: Long, expiryDays: Int)
}

@Dao
interface InventoryDao {
    @Query("SELECT i.*, COALESCE(inv.quantity, 0) as quantity, c.name as categoryName, " +
            "CASE WHEN COALESCE(inv.quantity, 0) <= i.threshold THEN 1 ELSE 0 END as lowStock " +
            "FROM items i " +
            "LEFT JOIN inventory inv ON i.id = inv.itemId " +
            "LEFT JOIN categories c ON i.categoryId = c.id " +
            "ORDER BY i.name ASC")
    fun getAllWithInventory(): Flow<List<ItemWithInventoryEntity>>

    @Query("SELECT i.*, COALESCE(inv.quantity, 0) as quantity, c.name as categoryName, " +
            "CASE WHEN COALESCE(inv.quantity, 0) <= i.threshold THEN 1 ELSE 0 END as lowStock " +
            "FROM items i " +
            "LEFT JOIN inventory inv ON i.id = inv.itemId " +
            "LEFT JOIN categories c ON i.categoryId = c.id " +
            "WHERE i.categoryId = :categoryId " +
            "ORDER BY i.name ASC")
    fun getByCategory(categoryId: Long): Flow<List<ItemWithInventoryEntity>>

    @Query("SELECT i.*, COALESCE(inv.quantity, 0) as quantity, c.name as categoryName, " +
            "CASE WHEN COALESCE(inv.quantity, 0) <= i.threshold THEN 1 ELSE 0 END as lowStock " +
            "FROM items i " +
            "LEFT JOIN inventory inv ON i.id = inv.itemId " +
            "LEFT JOIN categories c ON i.categoryId = c.id " +
            "WHERE COALESCE(inv.quantity, 0) <= i.threshold " +
            "ORDER BY i.name ASC")
    fun getLowStock(): Flow<List<ItemWithInventoryEntity>>

    @Query("SELECT * FROM inventory WHERE itemId = :itemId")
    suspend fun getByItemId(itemId: Long): InventoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(inventory: InventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(inventories: List<InventoryEntity>)

    @Query("DELETE FROM inventory WHERE itemId = :itemId")
    suspend fun deleteByItemId(itemId: Long)

    @Query("DELETE FROM inventory")
    suspend fun deleteAll()
}

@Dao
interface ConsumptionRecordDao {
    @Query("SELECT * FROM consumption_records WHERE itemId = :itemId ORDER BY recordDate DESC")
    fun getByItem(itemId: Long): Flow<List<ConsumptionRecordEntity>>

    @Query("SELECT * FROM consumption_records WHERE recordDate BETWEEN :from AND :to ORDER BY recordDate DESC")
    fun getByDateRange(from: String, to: String): Flow<List<ConsumptionRecordEntity>>

    @Query("SELECT * FROM consumption_records WHERE recordDate BETWEEN :from AND :to ORDER BY recordDate DESC")
    suspend fun getByDateRangeOnce(from: String, to: String): List<ConsumptionRecordEntity>

    @Query("SELECT * FROM consumption_records WHERE pendingSync = 1")
    suspend fun getPendingSync(): List<ConsumptionRecordEntity>

    @Insert
    suspend fun insert(record: ConsumptionRecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<ConsumptionRecordEntity>)

    @Query("UPDATE consumption_records SET pendingSync = 0 WHERE id = :id")
    suspend fun markSynced(id: Long)

    @Query("DELETE FROM consumption_records")
    suspend fun deleteAll()
}

@Dao
interface SyncMetaDao {
    @Query("SELECT * FROM sync_meta WHERE `key` = :key")
    suspend fun get(key: String): SyncMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(meta: SyncMetaEntity)

    @Query("DELETE FROM sync_meta")
    suspend fun deleteAll()
}