package com.homestock.data.local

import androidx.room.*

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val createdAt: String
)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: Long,
    val barcode: String,
    val name: String,
    val brand: String?,
    val categoryId: Long,
    val unit: String,
    val threshold: Int,
    val expiryDays: Int = 0,
    val createdAt: String,
    val updatedAt: String
)

@Entity(tableName = "inventory",
    foreignKeys = [ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("itemId", unique = true)]
)
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val quantity: Double,
    val updatedAt: String
)

@Entity(tableName = "consumption_records",
    foreignKeys = [ForeignKey(entity = ItemEntity::class, parentColumns = ["id"], childColumns = ["itemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("itemId")]
)
data class ConsumptionRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val quantity: Double,
    val recordType: String, // "purchase" or "consume"
    val recordDate: String,
    val expiryDate: String?,
    val createdAt: String,
    // Pending sync flag: 0=synced, 1=pending upload
    val pendingSync: Int = 0
)

// Lightweight view for inventory list
data class ItemWithInventoryEntity(
    @Embedded val item: ItemEntity,
    val quantity: Double,
    val categoryName: String,
    val lowStock: Boolean
)

fun CategoryEntity.toModel() = com.homestock.data.model.Category(
    id = id,
    name = name,
    createdAt = createdAt
)

@Entity(tableName = "sync_meta")
data class SyncMetaEntity(
    @PrimaryKey val key: String,
    val lastSyncAt: String
)

fun ItemWithInventoryEntity.toModel() = com.homestock.data.model.ItemWithInventory(
    id = item.id,
    barcode = item.barcode,
    name = item.name,
    brand = item.brand,
    categoryId = item.categoryId,
    unit = item.unit,
    threshold = item.threshold,
    createdAt = item.createdAt,
    updatedAt = item.updatedAt,
    categoryName = categoryName,
    quantity = quantity,
    lowStock = lowStock
)
