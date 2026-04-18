package com.homestock.data.sync;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import com.homestock.data.api.HomeStockApi;
import com.homestock.data.local.*;
import com.homestock.data.model.*;
import com.homestock.widget.WidgetUpdater;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.flow.Flow;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.inject.Inject;
import javax.inject.Singleton;

@javax.inject.Singleton
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u00fa\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\b\u0007\u0018\u00002\u00020\u0001B)\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ4\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b!\u0010\"J*\u0010#\u001a\b\u0012\u0004\u0012\u00020$0\u00192\f\u0010%\u001a\b\u0012\u0004\u0012\u00020\'0&H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b(\u0010)J4\u0010*\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b+\u0010\"J$\u0010,\u001a\b\u0012\u0004\u0012\u00020-0\u00192\u0006\u0010.\u001a\u00020/H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b0\u00101J$\u00102\u001a\b\u0012\u0004\u0012\u0002030\u00192\u0006\u0010.\u001a\u000204H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b5\u00106J$\u00107\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u00108\u001a\u00020\u001cH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b9\u0010:J\u000e\u0010;\u001a\u00020<H\u0086@\u00a2\u0006\u0002\u0010=J2\u0010>\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020?0&0\u00192\u0006\u0010@\u001a\u00020 2\u0006\u0010A\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bB\u0010CJ4\u0010D\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0006\u0012\u0004\u0018\u00010F\u0012\u0006\u0012\u0004\u0018\u00010G0E0\u00192\u0006\u0010H\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bI\u0010JJ\u0012\u0010K\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020-0&0LJ$\u0010M\u001a\b\u0012\u0004\u0012\u00020N0\u00192\u0006\u0010O\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bP\u0010QJ*\u0010R\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020S0&0\u00192\u0006\u0010T\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bU\u0010QJ\u001a\u0010V\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020W0&0L2\u0006\u0010X\u001a\u00020\u001cJ\u0012\u0010Y\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020W0&0LJ\u0010\u0010Z\u001a\u0004\u0018\u00010 H\u0086@\u00a2\u0006\u0002\u0010=J\u0012\u0010[\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020W0&0LJ$\u0010\\\u001a\b\u0012\u0004\u0012\u00020]0\u00192\u0006\u0010O\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b^\u0010QJ$\u0010_\u001a\b\u0012\u0004\u0012\u00020`0\u00192\u0006\u0010T\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\ba\u0010QJ,\u0010b\u001a\b\u0012\u0004\u0012\u00020c0\u00192\u0006\u0010O\u001a\u00020\u001e2\u0006\u0010d\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\be\u0010fJ\u000e\u0010g\u001a\u00020hH\u0086@\u00a2\u0006\u0002\u0010=J\u0006\u0010i\u001a\u00020hJ\u0018\u0010j\u001a\u0004\u0018\u00010k2\u0006\u0010H\u001a\u00020 H\u0086@\u00a2\u0006\u0002\u0010JJ\u000e\u0010l\u001a\u00020\u001aH\u0082@\u00a2\u0006\u0002\u0010=J,\u0010m\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u00108\u001a\u00020\u001c2\u0006\u0010n\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bo\u0010pR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\n \u0011*\u0004\u0018\u00010\u00100\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006q"}, d2 = {"Lcom/homestock/data/sync/SyncManager;", "", "ctx", "Landroid/content/Context;", "api", "Lcom/homestock/data/api/HomeStockApi;", "db", "Lcom/homestock/data/local/AppDatabase;", "widgetUpdater", "Lcom/homestock/widget/WidgetUpdater;", "(Landroid/content/Context;Lcom/homestock/data/api/HomeStockApi;Lcom/homestock/data/local/AppDatabase;Lcom/homestock/widget/WidgetUpdater;)V", "categoryDao", "Lcom/homestock/data/local/CategoryDao;", "consumptionDao", "Lcom/homestock/data/local/ConsumptionRecordDao;", "dateFormatter", "Ljava/time/format/DateTimeFormatter;", "kotlin.jvm.PlatformType", "inventoryDao", "Lcom/homestock/data/local/InventoryDao;", "itemDao", "Lcom/homestock/data/local/ItemDao;", "syncMetaDao", "Lcom/homestock/data/local/SyncMetaDao;", "addInventoryLocal", "Lkotlin/Result;", "", "itemId", "", "quantity", "", "recordDate", "", "addInventoryLocal-BWLJW6A", "(JILjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "batchImportItems", "Lcom/homestock/data/model/BatchImportResult;", "items", "", "Lcom/homestock/data/model/BatchItem;", "batchImportItems-gIAlu-s", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "consumeInventoryLocal", "consumeInventoryLocal-BWLJW6A", "createCategoryRemote", "Lcom/homestock/data/local/CategoryEntity;", "req", "Lcom/homestock/data/model/CreateCategoryRequest;", "createCategoryRemote-gIAlu-s", "(Lcom/homestock/data/model/CreateCategoryRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createItem", "Lcom/homestock/data/model/Item;", "Lcom/homestock/data/model/CreateItemRequest;", "createItem-gIAlu-s", "(Lcom/homestock/data/model/CreateItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteCategory", "id", "deleteCategory-gIAlu-s", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "fullSync", "Lcom/homestock/data/sync/SyncState;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllConsumption", "Lcom/homestock/data/model/ConsumptionRecord;", "from", "to", "getAllConsumption-0E7RQCE", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getBarcodeItem", "Lkotlin/Pair;", "Lcom/homestock/data/local/ItemEntity;", "", "barcode", "getBarcodeItem-gIAlu-s", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getCategoriesLocalFlow", "Lkotlinx/coroutines/flow/Flow;", "getCategoryStats", "Lcom/homestock/data/model/CategoryStatsResponse;", "months", "getCategoryStats-gIAlu-s", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getForecast", "Lcom/homestock/data/model/ForecastItem;", "days", "getForecast-gIAlu-s", "getInventoryByCategoryLocal", "Lcom/homestock/data/local/ItemWithInventoryEntity;", "categoryId", "getInventoryLocal", "getLastSyncTime", "getLowStockLocal", "getMonthlyStats", "Lcom/homestock/data/model/MonthlyStatsResponse;", "getMonthlyStats-gIAlu-s", "getShoppingList", "Lcom/homestock/data/model/ShoppingListResponse;", "getShoppingList-gIAlu-s", "getTopItems", "Lcom/homestock/data/model/TopItemsStatsResponse;", "limit", "getTopItems-0E7RQCE", "(IILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "hasPendingSync", "", "isOnline", "lookupProduct", "Lcom/homestock/data/model/ProductLookupResult;", "pushPendingConsumptions", "updateCategory", "name", "updateCategory-0E7RQCE", "(JLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class SyncManager {
    @org.jetbrains.annotations.NotNull
    private final android.content.Context ctx = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.api.HomeStockApi api = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.AppDatabase db = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.widget.WidgetUpdater widgetUpdater = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.CategoryDao categoryDao = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.ItemDao itemDao = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.InventoryDao inventoryDao = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.ConsumptionRecordDao consumptionDao = null;
    @org.jetbrains.annotations.NotNull
    private final com.homestock.data.local.SyncMetaDao syncMetaDao = null;
    private final java.time.format.DateTimeFormatter dateFormatter = null;
    
    @javax.inject.Inject
    public SyncManager(@dagger.hilt.android.qualifiers.ApplicationContext
    @org.jetbrains.annotations.NotNull
    android.content.Context ctx, @org.jetbrains.annotations.NotNull
    com.homestock.data.api.HomeStockApi api, @org.jetbrains.annotations.NotNull
    com.homestock.data.local.AppDatabase db, @org.jetbrains.annotations.NotNull
    com.homestock.widget.WidgetUpdater widgetUpdater) {
        super();
    }
    
    public final boolean isOnline() {
        return false;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object fullSync(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.sync.SyncState> $completion) {
        return null;
    }
    
    private final java.lang.Object pushPendingConsumptions(kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.CategoryEntity>> getCategoriesLocalFlow() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getInventoryLocal() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getLowStockLocal() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.homestock.data.local.ItemWithInventoryEntity>> getInventoryByCategoryLocal(long categoryId) {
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
}