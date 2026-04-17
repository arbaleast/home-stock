package com.homestock.data.model

import com.google.gson.annotations.SerializedName

data class Category(
    val id: Long,
    val name: String,
    @SerializedName("created_at") val createdAt: String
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
    @SerializedName("updated_at") val updatedAt: String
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
    @SerializedName("low_stock") val lowStock: Boolean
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

