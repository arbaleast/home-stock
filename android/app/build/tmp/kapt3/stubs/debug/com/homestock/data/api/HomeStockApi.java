package com.homestock.data.api;

import com.homestock.data.model.*;
import retrofit2.Response;
import retrofit2.http.*;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00c8\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\bf\u0018\u00002\u00020\u0001J\u001e\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0006H\u00a7@\u00a2\u0006\u0002\u0010\u0007J\u001e\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\u0005\u001a\u00020\tH\u00a7@\u00a2\u0006\u0002\u0010\nJ\u001e\u0010\u000b\u001a\b\u0012\u0004\u0012\u00020\f0\u00032\b\b\u0001\u0010\u0005\u001a\u00020\rH\u00a7@\u00a2\u0006\u0002\u0010\u000eJ\u001e\u0010\u000f\u001a\b\u0012\u0004\u0012\u00020\f0\u00032\b\b\u0001\u0010\u0005\u001a\u00020\rH\u00a7@\u00a2\u0006\u0002\u0010\u000eJ\u001e\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0012H\u00a7@\u00a2\u0006\u0002\u0010\u0013J\u001e\u0010\u0014\u001a\b\u0012\u0004\u0012\u00020\u00150\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0016H\u00a7@\u00a2\u0006\u0002\u0010\u0017J\u001e\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\b\u0001\u0010\u0005\u001a\u00020\u0019H\u00a7@\u00a2\u0006\u0002\u0010\u001aJ\u001e\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00110\u00032\b\b\u0001\u0010\u001c\u001a\u00020\u001dH\u00a7@\u00a2\u0006\u0002\u0010\u001eJ\u001e\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020\u00110\u00032\b\b\u0001\u0010\u001c\u001a\u00020\u001dH\u00a7@\u00a2\u0006\u0002\u0010\u001eJ.\u0010 \u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\"0!0\u00032\b\b\u0001\u0010#\u001a\u00020$2\b\b\u0001\u0010%\u001a\u00020$H\u00a7@\u00a2\u0006\u0002\u0010&J\u001a\u0010\'\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00150!0\u0003H\u00a7@\u00a2\u0006\u0002\u0010(J\u001e\u0010)\u001a\b\u0012\u0004\u0012\u00020*0\u00032\b\b\u0003\u0010+\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010-J8\u0010.\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\"0!0\u00032\b\b\u0001\u0010/\u001a\u00020\u001d2\b\b\u0001\u0010#\u001a\u00020$2\b\b\u0001\u0010%\u001a\u00020$H\u00a7@\u00a2\u0006\u0002\u00100J\u001e\u00101\u001a\b\u0012\u0004\u0012\u0002020\u00032\b\b\u0003\u00103\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010-J\u001e\u00104\u001a\b\u0012\u0004\u0012\u0002050\u00032\b\b\u0003\u00103\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010-J0\u00106\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002070!0\u00032\n\b\u0003\u00108\u001a\u0004\u0018\u00010\u001d2\b\b\u0003\u00109\u001a\u00020:H\u00a7@\u00a2\u0006\u0002\u0010;J\u001e\u0010<\u001a\b\u0012\u0004\u0012\u00020=0\u00032\b\b\u0001\u0010>\u001a\u00020$H\u00a7@\u00a2\u0006\u0002\u0010?J&\u0010@\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040!0\u00032\n\b\u0003\u00108\u001a\u0004\u0018\u00010\u001dH\u00a7@\u00a2\u0006\u0002\u0010AJ\u001e\u0010B\u001a\b\u0012\u0004\u0012\u00020C0\u00032\b\b\u0003\u0010+\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010-J\u001e\u0010D\u001a\b\u0012\u0004\u0012\u00020E0\u00032\b\b\u0003\u00103\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010-J(\u0010F\u001a\b\u0012\u0004\u0012\u00020G0\u00032\b\b\u0003\u0010+\u001a\u00020,2\b\b\u0003\u0010H\u001a\u00020,H\u00a7@\u00a2\u0006\u0002\u0010IJ\u001e\u0010J\u001a\b\u0012\u0004\u0012\u00020K0\u00032\b\b\u0001\u0010>\u001a\u00020$H\u00a7@\u00a2\u0006\u0002\u0010?J(\u0010L\u001a\b\u0012\u0004\u0012\u00020\u00150\u00032\b\b\u0001\u0010\u001c\u001a\u00020\u001d2\b\b\u0001\u0010\u0005\u001a\u00020MH\u00a7@\u00a2\u0006\u0002\u0010NJ(\u0010O\u001a\b\u0012\u0004\u0012\u00020\u00110\u00032\b\b\u0001\u0010\u001c\u001a\u00020\u001d2\b\b\u0001\u0010\u0005\u001a\u00020PH\u00a7@\u00a2\u0006\u0002\u0010Q\u00a8\u0006R"}, d2 = {"Lcom/homestock/data/api/HomeStockApi;", "", "addInventory", "Lretrofit2/Response;", "Lcom/homestock/data/model/Item;", "req", "Lcom/homestock/data/model/AddInventoryRequest;", "(Lcom/homestock/data/model/AddInventoryRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "addInventoryByItem", "Lcom/homestock/data/model/AddInventoryByItemRequest;", "(Lcom/homestock/data/model/AddInventoryByItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "batchImport", "Lcom/homestock/data/model/BatchImportResult;", "Lcom/homestock/data/model/BatchImportRequest;", "(Lcom/homestock/data/model/BatchImportRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "batchImportItems", "consumeInventory", "Lcom/homestock/data/model/OkResponse;", "Lcom/homestock/data/model/ConsumeRequest;", "(Lcom/homestock/data/model/ConsumeRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createCategory", "Lcom/homestock/data/model/Category;", "Lcom/homestock/data/model/CreateCategoryRequest;", "(Lcom/homestock/data/model/CreateCategoryRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createItem", "Lcom/homestock/data/model/CreateItemRequest;", "(Lcom/homestock/data/model/CreateItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteCategory", "id", "", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteItem", "getAllConsumption", "", "Lcom/homestock/data/model/ConsumptionRecord;", "from", "", "to", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getCategories", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getCategoryStats", "Lcom/homestock/data/model/CategoryStatsResponse;", "months", "", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getConsumption", "itemId", "(JLjava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getExpiryAlerts", "Lcom/homestock/data/model/ExpiryAlertsResponse;", "days", "getForecast", "Lcom/homestock/data/model/ForecastResponse;", "getInventory", "Lcom/homestock/data/model/ItemWithInventory;", "categoryId", "lowStock", "", "(Ljava/lang/Long;ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getItemByBarcode", "Lcom/homestock/data/model/BarcodeResponse;", "barcode", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getItems", "(Ljava/lang/Long;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getMonthlyStats", "Lcom/homestock/data/model/MonthlyStatsResponse;", "getShoppingList", "Lcom/homestock/data/model/ShoppingListResponse;", "getTopItems", "Lcom/homestock/data/model/TopItemsStatsResponse;", "limit", "(IILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "lookupProduct", "Lcom/homestock/data/model/ProductLookupResult;", "updateCategory", "Lcom/homestock/data/model/UpdateCategoryRequest;", "(JLcom/homestock/data/model/UpdateCategoryRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateItem", "Lcom/homestock/data/model/UpdateItemRequest;", "(JLcom/homestock/data/model/UpdateItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public abstract interface HomeStockApi {
    
    @retrofit2.http.GET(value = "categories")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getCategories(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.homestock.data.model.Category>>> $completion);
    
    @retrofit2.http.POST(value = "categories")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object createCategory(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.CreateCategoryRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.Category>> $completion);
    
    @retrofit2.http.HTTP(method = "PUT", path = "categories/{id}", hasBody = true)
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object updateCategory(@retrofit2.http.Path(value = "id")
    long id, @retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.UpdateCategoryRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.Category>> $completion);
    
    @retrofit2.http.DELETE(value = "categories/{id}")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object deleteCategory(@retrofit2.http.Path(value = "id")
    long id, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.OkResponse>> $completion);
    
    @retrofit2.http.GET(value = "items")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getItems(@retrofit2.http.Query(value = "category_id")
    @org.jetbrains.annotations.Nullable
    java.lang.Long categoryId, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.homestock.data.model.Item>>> $completion);
    
    @retrofit2.http.GET(value = "items/barcode/{barcode}")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getItemByBarcode(@retrofit2.http.Path(value = "barcode")
    @org.jetbrains.annotations.NotNull
    java.lang.String barcode, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.BarcodeResponse>> $completion);
    
    @retrofit2.http.POST(value = "items")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object createItem(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.CreateItemRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.Item>> $completion);
    
    @retrofit2.http.PUT(value = "items/{id}")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object updateItem(@retrofit2.http.Path(value = "id")
    long id, @retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.UpdateItemRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.OkResponse>> $completion);
    
    @retrofit2.http.DELETE(value = "items/{id}")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object deleteItem(@retrofit2.http.Path(value = "id")
    long id, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.OkResponse>> $completion);
    
    @retrofit2.http.POST(value = "items/batch-import")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object batchImportItems(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.BatchImportRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.BatchImportResult>> $completion);
    
    @retrofit2.http.GET(value = "inventory")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getInventory(@retrofit2.http.Query(value = "category_id")
    @org.jetbrains.annotations.Nullable
    java.lang.Long categoryId, @retrofit2.http.Query(value = "low_stock")
    boolean lowStock, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.homestock.data.model.ItemWithInventory>>> $completion);
    
    @retrofit2.http.POST(value = "inventory/add")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object addInventory(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.AddInventoryRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.Item>> $completion);
    
    @retrofit2.http.POST(value = "inventory/add-by-item")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object addInventoryByItem(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.AddInventoryByItemRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.Item>> $completion);
    
    @retrofit2.http.POST(value = "inventory/consume")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object consumeInventory(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.ConsumeRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.OkResponse>> $completion);
    
    @retrofit2.http.GET(value = "forecast")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getForecast(@retrofit2.http.Query(value = "days")
    int days, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.ForecastResponse>> $completion);
    
    @retrofit2.http.GET(value = "consumption")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getConsumption(@retrofit2.http.Query(value = "item_id")
    long itemId, @retrofit2.http.Query(value = "from")
    @org.jetbrains.annotations.NotNull
    java.lang.String from, @retrofit2.http.Query(value = "to")
    @org.jetbrains.annotations.NotNull
    java.lang.String to, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.homestock.data.model.ConsumptionRecord>>> $completion);
    
    @retrofit2.http.GET(value = "consumption/all")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getAllConsumption(@retrofit2.http.Query(value = "from")
    @org.jetbrains.annotations.NotNull
    java.lang.String from, @retrofit2.http.Query(value = "to")
    @org.jetbrains.annotations.NotNull
    java.lang.String to, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<java.util.List<com.homestock.data.model.ConsumptionRecord>>> $completion);
    
    @retrofit2.http.GET(value = "expiry/alerts")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getExpiryAlerts(@retrofit2.http.Query(value = "days")
    int days, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.ExpiryAlertsResponse>> $completion);
    
    @retrofit2.http.POST(value = "items/batch-import")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object batchImport(@retrofit2.http.Body
    @org.jetbrains.annotations.NotNull
    com.homestock.data.model.BatchImportRequest req, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.BatchImportResult>> $completion);
    
    @retrofit2.http.GET(value = "stats/monthly")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getMonthlyStats(@retrofit2.http.Query(value = "months")
    int months, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.MonthlyStatsResponse>> $completion);
    
    @retrofit2.http.GET(value = "stats/categories")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getCategoryStats(@retrofit2.http.Query(value = "months")
    int months, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.CategoryStatsResponse>> $completion);
    
    @retrofit2.http.GET(value = "stats/top")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getTopItems(@retrofit2.http.Query(value = "months")
    int months, @retrofit2.http.Query(value = "limit")
    int limit, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.TopItemsStatsResponse>> $completion);
    
    @retrofit2.http.GET(value = "shopping-list")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object getShoppingList(@retrofit2.http.Query(value = "days")
    int days, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.ShoppingListResponse>> $completion);
    
    @retrofit2.http.GET(value = "products/lookup")
    @org.jetbrains.annotations.Nullable
    public abstract java.lang.Object lookupProduct(@retrofit2.http.Query(value = "barcode")
    @org.jetbrains.annotations.NotNull
    java.lang.String barcode, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super retrofit2.Response<com.homestock.data.model.ProductLookupResult>> $completion);
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 3, xi = 48)
    public static final class DefaultImpls {
    }
}