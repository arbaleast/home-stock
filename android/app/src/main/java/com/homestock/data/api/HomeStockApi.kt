package com.homestock.data.api

import com.homestock.data.model.HealthInfo
import com.homestock.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface HomeStockApi {

    // Categories
    @GET("categories")
    suspend fun getCategories(): Response<List<Category>>

    @POST("categories")
    suspend fun createCategory(@Body req: CreateCategoryRequest): Response<Category>

    @HTTP(method = "PUT", path = "categories/{id}", hasBody = true)
    suspend fun updateCategory(@Path("id") id: Long, @Body req: UpdateCategoryRequest): Response<Category>

    @DELETE("categories/{id}")
    suspend fun deleteCategory(@Path("id") id: Long): Response<OkResponse>

    // Items
    @GET("items")
    suspend fun getItems(@Query("category_id") categoryId: Long? = null): Response<List<Item>>

    @GET("items/barcode/{barcode}")
    suspend fun getItemByBarcode(@Path("barcode") barcode: String): Response<BarcodeResponse>

    @POST("items")
    suspend fun createItem(@Body req: CreateItemRequest): Response<Item>

    @PUT("items/{id}")
    suspend fun updateItem(@Path("id") id: Long, @Body req: UpdateItemRequest): Response<OkResponse>

    @DELETE("items/{id}")
    suspend fun deleteItem(@Path("id") id: Long): Response<OkResponse>

    @POST("items/batch-import")
    suspend fun batchImportItems(@Body req: BatchImportRequest): Response<BatchImportResult>

    // Inventory
    @GET("inventory")
    suspend fun getInventory(
        @Query("category_id") categoryId: Long? = null,
        @Query("low_stock") lowStock: Boolean = false
    ): Response<List<ItemWithInventory>>

    @POST("inventory/add")
    suspend fun addInventory(@Body req: AddInventoryRequest): Response<Item>

    @POST("inventory/add-by-item")
    suspend fun addInventoryByItem(@Body req: AddInventoryByItemRequest): Response<Item>

    @POST("inventory/consume")
    suspend fun consumeInventory(@Body req: ConsumeRequest): Response<OkResponse>

    // Delta sync: fetch only records modified since `since` (unix ms)
    // Returns server_time as new cursor + any conflicts detected server-side
    @GET("sync/delta")
    suspend fun deltaSync(@Query("since") since: Long): Response<DeltaSyncResponse>

    // Resolve a manual conflict
    @POST("sync/conflicts/resolve")
    suspend fun resolveConflict(@Body req: ConflictResolveRequest): Response<OkResponse>

    // Forecast
    @GET("forecast")
    suspend fun getForecast(@Query("days") days: Int = 30): Response<ForecastResponse>

    // Consumption history
    @GET("consumption")
    suspend fun getConsumption(
        @Query("item_id") itemId: Long,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<List<ConsumptionRecord>>

    @GET("consumption/all")
    suspend fun getAllConsumption(
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<List<ConsumptionRecord>>

// Expiry alerts
    @GET("expiry/alerts")
    suspend fun getExpiryAlerts(@Query("days") days: Int = 7): Response<ExpiryAlertsResponse>

    // Batch import
    @POST("items/batch-import")
    suspend fun batchImport(@Body req: BatchImportRequest): Response<BatchImportResult>

    // Stats
    @GET("stats/monthly")
    suspend fun getMonthlyStats(@Query("months") months: Int = 6): Response<MonthlyStatsResponse>

    @GET("stats/categories")
    suspend fun getCategoryStats(@Query("months") months: Int = 6): Response<CategoryStatsResponse>

    @GET("stats/top")
    suspend fun getTopItems(@Query("months") months: Int = 6, @Query("limit") limit: Int = 10): Response<TopItemsStatsResponse>

    // Shopping list
    @GET("shopping-list")
    suspend fun getShoppingList(@Query("days") days: Int = 30): Response<ShoppingListResponse>

    // Barcode external lookup (queries 91shops + Open Food Facts when local DB has no match)
    @GET("barcode/lookup")
    suspend fun lookupBarcode(@Query("barcode") barcode: String): Response<ProductLookupResult>

    // Product knowledge base lookup
    @GET("products/lookup")
    suspend fun lookupProduct(@Query("barcode") barcode: String): Response<ProductLookupResult>

    // Health check (returns server version for update detection)
    @GET("health")
    suspend fun healthCheck(): Response<HealthInfo>
}
