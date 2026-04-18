package com.homestock.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    val id: Long,
    val name: String,
    @SerializedName("created_at") val createdAt: String,
    val version: Long = 0
)

data class CreateCategoryRequest(
    val name: String
)

data class UpdateCategoryRequest(
    val name: String
)

data class Item(
    val id: Long,
    val barcode: String,
    val name: String,
    val brand: String?,
    @SerializedName("category_id") val categoryId: Long,
    val unit: String,
    val threshold: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val version: Long = 0,
    val expiryDays: Int = 0
)

data class ItemWithInventory(
    val id: Long,
    val barcode: String,
    val name: String,
    val brand: String?,
    @SerializedName("category_id") val categoryId: Long,
    val unit: String,
    val threshold: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    @SerializedName("category_name") val categoryName: String,
    val quantity: Double,
    @SerializedName("low_stock") val lowStock: Boolean,
    // Sync: server version timestamp for conflict detection
    val version: Long = 0L,
    @SerializedName("inventory_version") val inventoryVersion: Long = 0L
)

data class CreateItemRequest(
    val barcode: String,
    val name: String,
    val brand: String?,
    @SerializedName("category_id") val categoryId: Long,
    val unit: String,
    val threshold: Int,
    @SerializedName("expiry_days") val expiryDays: Int = 0
)

data class UpdateItemRequest(
    val name: String? = null,
    val brand: String? = null,
    @SerializedName("category_id") val categoryId: Long? = null,
    val unit: String? = null,
    val threshold: Int? = null,
    @SerializedName("expiry_days") val expiryDays: Int? = null
)

data class BarcodeResponse(
    val item: Item,
    val quantity: Double
)

data class AddInventoryRequest(
    val barcode: String,
    val quantity: Int,
    @SerializedName("record_date") val recordDate: String,
    @SerializedName("expiry_date") val expiryDate: String = ""
)

data class AddInventoryByItemRequest(
    @SerializedName("item_id") val itemId: Long,
    val quantity: Int,
    @SerializedName("record_date") val recordDate: String,
    @SerializedName("expiry_date") val expiryDate: String = ""
)

data class ConsumeRequest(
    @SerializedName("item_id") val itemId: Long,
    val quantity: Int,
    @SerializedName("record_date") val recordDate: String
)

data class ConsumptionRecord(
    val id: Long,
    @SerializedName("item_id") val itemId: Long,
    @SerializedName("item_name") val itemName: String?,
    val quantity: Double,
    @SerializedName("record_type") val recordType: String,
    @SerializedName("record_date") val recordDate: String,
    @SerializedName("created_at") val createdAt: String
)

data class ForecastItem(
    @SerializedName("item_id") val itemId: Long,
    val name: String,
    val category: String,
    @SerializedName("current_qty") val currentQty: Double,
    @SerializedName("avg_daily_consume") val avgDailyConsume: Double,
    @SerializedName("days_until_empty") val daysUntilEmpty: Int,
    @SerializedName("estimated_empty_date") val estimatedEmptyDate: String?,
    val status: String
)

data class ForecastResponse(
    val forecasts: List<ForecastItem>
)

data class OkResponse(
    val ok: Boolean
)

data class ErrorResponse(
    val error: String
)

data class ExpiryAlert(
    @SerializedName("item_id") val itemId: Long,
    val name: String,
    val barcode: String,
    val category: String,
    @SerializedName("expiry_date") val expiryDate: String,
    @SerializedName("days_left") val daysLeft: Int,
    val quantity: Double,
    @SerializedName("record_id") val recordId: Long?,
    val status: String
)

data class ExpiryAlertsResponse(
    val alerts: List<ExpiryAlert>
)

// BatchImport
data class BatchItem(
    val barcode: String,
    val name: String,
    val brand: String?,
    @SerializedName("category_id") val categoryId: Long,
    val unit: String,
    val threshold: Int,
    @SerializedName("expiry_days") val expiryDays: Int = 0
)

data class BatchImportRequest(
    val items: List<BatchItem>
)

data class BatchImportResult(
    @SerializedName("imported") val imported: Int,
    @SerializedName("skipped") val skipped: Int,
    val errors: List<String>?,
    @SerializedName("skipped_list") val skippedList: List<String>?
)

// Stats models
data class MonthlyStat(
    val month: String,
    val consumed: Int,
    val added: Int
)

data class MonthlyStatsResponse(
    val series: List<MonthlyStat>
)

data class CategoryStatBreakdown(
    @SerializedName("category_id") val categoryId: Long,
    @SerializedName("category_name") val categoryName: String,
    val consumed: Double
)

data class CategoryStatsResponse(
    val breakdown: List<CategoryStatBreakdown>
)

data class TopItemStat(
    @SerializedName("item_id") val itemId: Long,
    val name: String,
    val brand: String?,
    @SerializedName("category_name") val categoryName: String,
    val unit: String,
    @SerializedName("total_consumed") val totalConsumed: Double
)

data class TopItemsStatsResponse(
    val top: List<TopItemStat>
)

data class ShoppingItem(
    @SerializedName("item_id") val itemId: Long,
    val name: String,
    val brand: String?,
    @SerializedName("category_name") val categoryName: String,
    val unit: String,
    @SerializedName("current_qty") val currentQty: Double,
    val threshold: Int,
    @SerializedName("avg_daily_consume") val avgDailyConsume: Double,
    @SerializedName("recommended_qty") val recommendedQty: Double,
    @SerializedName("days_until_empty") val daysUntilEmpty: Int,
    val priority: String,
    @SerializedName("is_manual") val isManual: Boolean = false,
    val notes: String = ""
)

data class ShoppingListResponse(
    @SerializedName("shopping_list") val shoppingList: List<ShoppingItem>
)

// Product knowledge base lookup result (from /products/lookup)
data class ProductLookupResult(
    val barcode: String,
    val name: String,
    val brand: String?,
    val category: String,
    val unit: String,
    @SerializedName("expiry_days") val expiryDays: Int,
    @SerializedName("common_names") val commonNames: List<String>?
)

// --- Sync conflict models ---

// Conflict resolution strategy
enum class ConflictStrategy { LWW, MANUAL }

// Represents a detected sync conflict
data class SyncConflict(
    val entityType: String,   // "category" | "item" | "inventory"
    val entityId: Long,
    val localValue: String,   // JSON of local state
    val remoteValue: String,  // JSON of remote state
    val localVersion: Long,   // local version timestamp
    val remoteVersion: Long,  // server version timestamp
    val detectedAt: Long = System.currentTimeMillis()
)

// Delta-sync response: only records changed since `since` cursor
data class DeltaSyncResponse(
    @SerializedName("server_time") val serverTime: Long,          // new cursor to persist
    @SerializedName("categories") val categories: List<CategoryDelta>,
    @SerializedName("items") val items: List<ItemDelta>,
    @SerializedName("inventory") val inventory: List<InventoryDelta>,
    @SerializedName("conflicts") val conflicts: List<ConflictRecord>?
)

data class CategoryDelta(
    val id: Long,
    val name: String,
    @SerializedName("created_at") val createdAt: String,
    val version: Long  // server unix-ms timestamp of last modification
)

data class ItemDelta(
    val id: Long,
    val barcode: String,
    val name: String,
    val brand: String?,
    @SerializedName("category_id") val categoryId: Long,
    val unit: String,
    val threshold: Int,
    @SerializedName("expiry_days") val expiryDays: Int,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("updated_at") val updatedAt: String,
    val version: Long
)

data class InventoryDelta(
    val id: Long,
    @SerializedName("item_id") val itemId: Long,
    val quantity: Double,
    @SerializedName("updated_at") val updatedAt: String,
    val version: Long
)

data class ConflictRecord(
    @SerializedName("entity_type") val entityType: String,  // "category" | "item" | "inventory"
    @SerializedName("entity_id") val entityId: Long,
    @SerializedName("local_version") val localVersion: Long,
    @SerializedName("remote_version") val remoteVersion: Long,
    val resolution: String  // "remote_wins" | "local_wins" | "conflict"
)

// Request to resolve a conflict manually
data class ConflictResolveRequest(
    @SerializedName("entity_type") val entityType: String,
    @SerializedName("entity_id") val entityId: Long,
    val resolution: String  // "accept_local" | "accept_remote"
)

// Health check response (from /health endpoint)
data class HealthInfo(
    val ts: String,
    val status: String,
    @SerializedName("db_ok") val dbOk: Boolean,
    @SerializedName("response_time_ms") val responseTimeMs: Long,
    val version: String,
    val uptime: String,
    @SerializedName("go_version") val goVersion: String,
    @SerializedName("goroutines") val goroutines: Int,
    @SerializedName("mem_alloc_mb") val memAllocMb: Long
)

