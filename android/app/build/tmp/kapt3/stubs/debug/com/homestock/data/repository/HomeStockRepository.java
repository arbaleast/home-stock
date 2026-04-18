package com.homestock.data.repository;

import com.homestock.data.local.*;
import com.homestock.data.model.*;
import com.homestock.data.sync.SyncManager;
import com.homestock.data.sync.SyncState;
import kotlinx.coroutines.flow.Flow;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00d0\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000b\b\u0007\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J4\u0010\b\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0011\u0010\u0012J*\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00140\t2\f\u0010\u0015\u001a\b\u0012\u0004\u0012\u00020\u00170\u0016H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0018\u0010\u0019J4\u0010\u001a\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u001b\u0010\u0012J$\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u001d0\t2\u0006\u0010\u001e\u001a\u00020\u0010H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u001f\u0010 J$\u0010!\u001a\b\u0012\u0004\u0012\u00020\"0\t2\u0006\u0010#\u001a\u00020$H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b%\u0010&J$\u0010\'\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010(\u001a\u00020\fH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b)\u0010*J(\u0010+\u001a\u0014\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020-0\u00160\t0,2\u0006\u0010.\u001a\u00020\u00102\u0006\u0010/\u001a\u00020\u0010J4\u00100\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0006\u0012\u0004\u0018\u000102\u0012\u0006\u0012\u0004\u0018\u000103010\t2\u0006\u00104\u001a\u00020\u0010H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b5\u0010 J\u0012\u00106\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002070\u00160,J&\u00108\u001a\b\u0012\u0004\u0012\u0002090\t2\b\b\u0002\u0010:\u001a\u00020\u000eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b;\u0010<J\u000e\u0010=\u001a\u00020\u0010H\u0086@\u00a2\u0006\u0002\u0010>J\"\u0010?\u001a\u0014\u0012\u0010\u0012\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020@0\u00160\t0,2\b\b\u0002\u0010A\u001a\u00020\u000eJ\u0012\u0010B\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020C0\u00160,J\u001a\u0010D\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020C0\u00160,2\u0006\u0010E\u001a\u00020\fJ\u0010\u0010F\u001a\u0004\u0018\u00010\u0010H\u0086@\u00a2\u0006\u0002\u0010>J\u0012\u0010G\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020C0\u00160,J&\u0010H\u001a\b\u0012\u0004\u0012\u00020I0\t2\b\b\u0002\u0010:\u001a\u00020\u000eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bJ\u0010<J&\u0010K\u001a\b\u0012\u0004\u0012\u00020L0\t2\b\b\u0002\u0010A\u001a\u00020\u000eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bM\u0010<J0\u0010N\u001a\b\u0012\u0004\u0012\u00020O0\t2\b\b\u0002\u0010:\u001a\u00020\u000e2\b\b\u0002\u0010P\u001a\u00020\u000eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bQ\u0010RJ\u000e\u0010S\u001a\u00020TH\u0086@\u00a2\u0006\u0002\u0010>J\u000e\u0010U\u001a\u00020VH\u0086@\u00a2\u0006\u0002\u0010>J\u000e\u0010W\u001a\u00020TH\u0086@\u00a2\u0006\u0002\u0010>J\u0018\u0010X\u001a\u0004\u0018\u00010Y2\u0006\u00104\u001a\u00020\u0010H\u0086@\u00a2\u0006\u0002\u0010 J\u0018\u0010Z\u001a\u0004\u0018\u00010Y2\u0006\u00104\u001a\u00020\u0010H\u0086@\u00a2\u0006\u0002\u0010 J,\u0010[\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010\\\u001a\u00020]2\u0006\u0010^\u001a\u00020TH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b_\u0010`J\u0016\u0010a\u001a\u00020\n2\u0006\u0010b\u001a\u00020TH\u0086@\u00a2\u0006\u0002\u0010cJ\u000e\u0010d\u001a\u00020VH\u0086@\u00a2\u0006\u0002\u0010>J,\u0010e\u001a\b\u0012\u0004\u0012\u00020\n0\t2\u0006\u0010(\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u0010H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bf\u0010gR\u0016\u0010\u0005\u001a\n \u0007*\u0004\u0018\u00010\u00060\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006h"}, d2 = {"Lcom/homestock/data/repository/HomeStockRepository;", "", "syncManager", "Lcom/homestock/data/sync/SyncManager;", "(Lcom/homestock/data/sync/SyncManager;)V", "dateFormatter", "Ljava/time/format/DateTimeFormatter;", "kotlin.jvm.PlatformType", "addInventory", "Lkotlin/Result;", "", "itemId", "", "quantity", "", "recordDate", "", "addInventory-BWLJW6A", "(JILjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "batchImportItems", "Lcom/homestock/data/model/BatchImportResult;", "items", "", "Lcom/homestock/data/model/BatchItem;", "batchImportItems-gIAlu-s", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "consumeInventory", "consumeInventory-BWLJW6A", "createCategory", "Lcom/homestock/data/local/CategoryEntity;", "name", "createCategory-gIAlu-s", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createItem", "Lcom/homestock/data/model/Item;", "req", "Lcom/homestock/data/model/CreateItemRequest;", "createItem-gIAlu-s", "(Lcom/homestock/data/model/CreateItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteCategory", "id", "deleteCategory-gIAlu-s", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllConsumption", "Lkotlinx/coroutines/flow/Flow;", "Lcom/homestock/data/model/ConsumptionRecord;", "from", "to", "getBarcodeItem", "Lkotlin/Pair;", "Lcom/homestock/data/local/ItemEntity;", "", "barcode", "getBarcodeItem-gIAlu-s", "getCategories", "Lcom/homestock/data/model/Category;", "getCategoryStats", "Lcom/homestock/data/model/CategoryStatsResponse;", "months", "getCategoryStats-gIAlu-s", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getConflictMode", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getForecast", "Lcom/homestock/data/model/ForecastItem;", "days", "getInventory", "Lcom/homestock/data/local/ItemWithInventoryEntity;", "getInventoryByCategory", "categoryId", "getLastSyncTime", "getLowStock", "getMonthlyStats", "Lcom/homestock/data/model/MonthlyStatsResponse;", "getMonthlyStats-gIAlu-s", "getShoppingList", "Lcom/homestock/data/model/ShoppingListResponse;", "getShoppingList-gIAlu-s", "getTopItems", "Lcom/homestock/data/model/TopItemsStatsResponse;", "limit", "getTopItems-0E7RQCE", "(IILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "hasPendingSync", "", "incrementalSync", "Lcom/homestock/data/sync/SyncState;", "isOnline", "lookupBarcode", "Lcom/homestock/data/model/ProductLookupResult;", "lookupProduct", "resolveConflict", "conflict", "Lcom/homestock/data/model/SyncConflict;", "acceptLocal", "resolveConflict-0E7RQCE", "(Lcom/homestock/data/model/SyncConflict;ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "setConflictModeLWW", "lww", "(ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "sync", "updateCategory", "updateCategory-0E7RQCE", "(JLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class HomeStockRepository {
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.sync.SyncManager syncManager = null;
    private final java.time.format.DateTimeFormatter dateFormatter = null;
    
    @javax.inject.Inject
    public HomeStockRepository(@org.jetbrains.annotations.NotNull
    com.homestock.data.sync.SyncManager syncManager) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.model.Category>> getCategories() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getInventory() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getLowStock() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getInventoryByCategory(long categoryId) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<kotlin.Result<java.util.List<com.homestock.data.model.ForecastItem>>> getForecast(int days) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<kotlin.Result<java.util.List<com.homestock.data.model.ConsumptionRecord>>> getAllConsumption(@org.jetbrains.annotations.NotNull
    java.lang.String from, @org.jetbrains.annotations.NotNull
    java.lang.String to) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object sync(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.sync.SyncState> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object incrementalSync(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.sync.SyncState> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object setConflictModeLWW(boolean lww, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object getConflictMode(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.String> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object isOnline(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object getLastSyncTime(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.String> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object hasPendingSync(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.Boolean> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object lookupProduct(@org.jetbrains.annotations.NotNull
    java.lang.String barcode, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.model.ProductLookupResult> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object lookupBarcode(@org.jetbrains.annotations.NotNull
    java.lang.String barcode, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.model.ProductLookupResult> $completion) {
        return null;
    }
}