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

/**
 * SyncManager — Offline-first sync with conflict detection.
 *
 * Conflict detection strategy:
 * - Each entity carries a `version` field (server unix-ms timestamp of last modification).
 * - On delta-sync pull, we compare local `version` vs remote `version`.
 * - If both changed since last sync: CONFLICT detected.
 *
 * Conflict resolution modes:
 * - LWW (Last-Write-Wins): entity with higher version wins; the other is discarded.
 * - MANUAL: conflict is surfaced to the UI; user chooses which version to keep.
 *
 * Incremental sync (network recovery):
 * - Uses a persistent sync cursor (server unix-ms of last successful sync).
 * - On next sync, we call deltaSync(since=cursor) — server returns only changed records.
 * - After successful delta pull, cursor is updated.
 *
 * Sync state persistence:
 * - sync_meta table stores: lastSyncAt, syncCursor (server unix-ms), conflictMode.
 * - On app restart, we read cursor and resume from where we left off.
 */
@javax.inject.Singleton
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u008e\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0006\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0011\b\u0007\u0018\u0000 \u0086\u00012\u00020\u0001:\u0002\u0086\u0001B)\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u00a2\u0006\u0002\u0010\nJ4\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b!\u0010\"J,\u0010#\u001a\u00020\u001a2\u0006\u0010$\u001a\u00020%2\u0006\u0010&\u001a\u00020 2\f\u0010\'\u001a\b\u0012\u0004\u0012\u00020)0(H\u0082@\u00a2\u0006\u0002\u0010*J*\u0010+\u001a\b\u0012\u0004\u0012\u00020,0\u00192\f\u0010-\u001a\b\u0012\u0004\u0012\u00020/0.H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b0\u00101J4\u00102\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b3\u0010\"J$\u00104\u001a\b\u0012\u0004\u0012\u0002050\u00192\u0006\u00106\u001a\u000207H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b8\u00109J$\u0010:\u001a\b\u0012\u0004\u0012\u00020;0\u00192\u0006\u00106\u001a\u00020<H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b=\u0010>J$\u0010?\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010@\u001a\u00020\u001cH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bA\u0010BJ\u000e\u0010C\u001a\u00020DH\u0086@\u00a2\u0006\u0002\u0010EJ2\u0010F\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020G0.0\u00192\u0006\u0010H\u001a\u00020 2\u0006\u0010I\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bJ\u0010KJ4\u0010L\u001a\u0018\u0012\u0014\u0012\u0012\u0012\u0006\u0012\u0004\u0018\u00010N\u0012\u0006\u0012\u0004\u0018\u00010O0M0\u00192\u0006\u0010P\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bQ\u0010RJ\u0012\u0010S\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002050.0TJ$\u0010U\u001a\b\u0012\u0004\u0012\u00020V0\u00192\u0006\u0010W\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bX\u0010YJ\u000e\u0010Z\u001a\u00020 H\u0086@\u00a2\u0006\u0002\u0010EJ*\u0010[\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\\0.0\u00192\u0006\u0010]\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b^\u0010YJ\u001a\u0010_\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020`0.0T2\u0006\u0010a\u001a\u00020\u001cJ\u0012\u0010b\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020`0.0TJ\u0010\u0010c\u001a\u0004\u0018\u00010 H\u0086@\u00a2\u0006\u0002\u0010EJ\u0012\u0010d\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020`0.0TJ$\u0010e\u001a\b\u0012\u0004\u0012\u00020f0\u00192\u0006\u0010W\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bg\u0010YJ$\u0010h\u001a\b\u0012\u0004\u0012\u00020i0\u00192\u0006\u0010]\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bj\u0010YJ\u000e\u0010k\u001a\u00020\u001cH\u0086@\u00a2\u0006\u0002\u0010EJ,\u0010l\u001a\b\u0012\u0004\u0012\u00020m0\u00192\u0006\u0010W\u001a\u00020\u001e2\u0006\u0010n\u001a\u00020\u001eH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\bo\u0010pJ\u000e\u0010q\u001a\u00020rH\u0086@\u00a2\u0006\u0002\u0010EJ\u000e\u0010s\u001a\u00020DH\u0086@\u00a2\u0006\u0002\u0010EJ\u0006\u0010t\u001a\u00020rJ\u0018\u0010u\u001a\u0004\u0018\u00010v2\u0006\u0010P\u001a\u00020 H\u0086@\u00a2\u0006\u0002\u0010RJ\u0018\u0010w\u001a\u0004\u0018\u00010v2\u0006\u0010P\u001a\u00020 H\u0086@\u00a2\u0006\u0002\u0010RJ\u000e\u0010x\u001a\u00020\u001aH\u0082@\u00a2\u0006\u0002\u0010EJ\u0014\u0010y\u001a\b\u0012\u0004\u0012\u00020)0.H\u0082@\u00a2\u0006\u0002\u0010EJ,\u0010z\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010{\u001a\u00020)2\u0006\u0010|\u001a\u00020rH\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b}\u0010~J\u0018\u0010\u007f\u001a\u00020\u001a2\u0007\u0010\u0080\u0001\u001a\u00020rH\u0086@\u00a2\u0006\u0003\u0010\u0081\u0001J0\u0010\u0082\u0001\u001a\b\u0012\u0004\u0012\u00020\u001a0\u00192\u0006\u0010@\u001a\u00020\u001c2\u0007\u0010\u0083\u0001\u001a\u00020 H\u0086@\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0006\b\u0084\u0001\u0010\u0085\u0001R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0016\u0010\u000f\u001a\n \u0011*\u0004\u0018\u00010\u00100\u0010X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0017X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u0082\u0002\u000b\n\u0002\b!\n\u0005\b\u00a1\u001e0\u0001\u00a8\u0006\u0087\u0001"}, d2 = {"Lcom/homestock/data/sync/SyncManager;", "", "ctx", "Landroid/content/Context;", "api", "Lcom/homestock/data/api/HomeStockApi;", "db", "Lcom/homestock/data/local/AppDatabase;", "widgetUpdater", "Lcom/homestock/widget/WidgetUpdater;", "(Landroid/content/Context;Lcom/homestock/data/api/HomeStockApi;Lcom/homestock/data/local/AppDatabase;Lcom/homestock/widget/WidgetUpdater;)V", "categoryDao", "Lcom/homestock/data/local/CategoryDao;", "consumptionDao", "Lcom/homestock/data/local/ConsumptionRecordDao;", "dateFormatter", "Ljava/time/format/DateTimeFormatter;", "kotlin.jvm.PlatformType", "inventoryDao", "Lcom/homestock/data/local/InventoryDao;", "itemDao", "Lcom/homestock/data/local/ItemDao;", "syncMetaDao", "Lcom/homestock/data/local/SyncMetaDao;", "addInventoryLocal", "Lkotlin/Result;", "", "itemId", "", "quantity", "", "recordDate", "", "addInventoryLocal-BWLJW6A", "(JILjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "applyDeltaWithConflictDetection", "delta", "Lcom/homestock/data/model/DeltaSyncResponse;", "conflictMode", "conflicts", "", "Lcom/homestock/data/model/SyncConflict;", "(Lcom/homestock/data/model/DeltaSyncResponse;Ljava/lang/String;Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "batchImportItems", "Lcom/homestock/data/model/BatchImportResult;", "items", "", "Lcom/homestock/data/model/BatchItem;", "batchImportItems-gIAlu-s", "(Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "consumeInventoryLocal", "consumeInventoryLocal-BWLJW6A", "createCategoryRemote", "Lcom/homestock/data/local/CategoryEntity;", "req", "Lcom/homestock/data/model/CreateCategoryRequest;", "createCategoryRemote-gIAlu-s", "(Lcom/homestock/data/model/CreateCategoryRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "createItem", "Lcom/homestock/data/model/Item;", "Lcom/homestock/data/model/CreateItemRequest;", "createItem-gIAlu-s", "(Lcom/homestock/data/model/CreateItemRequest;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteCategory", "id", "deleteCategory-gIAlu-s", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "fullSync", "Lcom/homestock/data/sync/SyncState;", "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getAllConsumption", "Lcom/homestock/data/model/ConsumptionRecord;", "from", "to", "getAllConsumption-0E7RQCE", "(Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getBarcodeItem", "Lkotlin/Pair;", "Lcom/homestock/data/local/ItemEntity;", "", "barcode", "getBarcodeItem-gIAlu-s", "(Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getCategoriesLocalFlow", "Lkotlinx/coroutines/flow/Flow;", "getCategoryStats", "Lcom/homestock/data/model/CategoryStatsResponse;", "months", "getCategoryStats-gIAlu-s", "(ILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getConflictMode", "getForecast", "Lcom/homestock/data/model/ForecastItem;", "days", "getForecast-gIAlu-s", "getInventoryByCategoryLocal", "Lcom/homestock/data/local/ItemWithInventoryEntity;", "categoryId", "getInventoryLocal", "getLastSyncTime", "getLowStockLocal", "getMonthlyStats", "Lcom/homestock/data/model/MonthlyStatsResponse;", "getMonthlyStats-gIAlu-s", "getShoppingList", "Lcom/homestock/data/model/ShoppingListResponse;", "getShoppingList-gIAlu-s", "getSyncCursor", "getTopItems", "Lcom/homestock/data/model/TopItemsStatsResponse;", "limit", "getTopItems-0E7RQCE", "(IILkotlin/coroutines/Continuation;)Ljava/lang/Object;", "hasPendingSync", "", "incrementalSync", "isOnline", "lookupBarcode", "Lcom/homestock/data/model/ProductLookupResult;", "lookupProduct", "pushPendingConsumptions", "pushPendingWithConflictCheck", "resolveConflictLocally", "conflict", "acceptLocal", "resolveConflictLocally-0E7RQCE", "(Lcom/homestock/data/model/SyncConflict;ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "setConflictMode", "lww", "(ZLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "updateCategory", "name", "updateCategory-0E7RQCE", "(JLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "Companion", "app_debug"})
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
    @org.jetbrains.annotations.NotNull
    private static final java.lang.String SYNC_KEY = "main";
    @org.jetbrains.annotations.NotNull
    private static final java.lang.String MODE_LWW = "lww";
    @org.jetbrains.annotations.NotNull
    private static final java.lang.String MODE_MANUAL = "manual";
    @org.jetbrains.annotations.NotNull
    public static final com.homestock.data.sync.SyncManager.Companion Companion = null;
    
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
    
    /**
     * Incremental sync using persistent cursor.
     * 1. Push pending local consumption records (with version check).
     * 2. Pull delta from server since stored cursor.
     * 3. Detect conflicts (same entity modified both sides since last sync).
     * 4. Apply LWW or surface to MANUAL queue.
     * 5. Update cursor.
     */
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object incrementalSync(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super com.homestock.data.sync.SyncState> $completion) {
        return null;
    }
    
    /**
     * Detect conflicts during push: for each pending consumption record,
     * check if the item/inventory was also modified server-side since last sync.
     * If so, use LWW to resolve (higher version wins).
     * Returns any unresolved conflicts for manual mode.
     *
     * BUG FIX: previously called api.deltaSync(cursor) inside the loop (N+1 problem).
     * Now fetches delta ONCE outside the loop and reuses server version data.
     */
    private final java.lang.Object pushPendingWithConflictCheck(kotlin.coroutines.Continuation<? super java.util.List<com.homestock.data.model.SyncConflict>> $completion) {
        return null;
    }
    
    /**
     * Apply delta records to local DB with conflict detection.
     *
     * For each entity type:
     * - If local version == 0 (never synced from server): just insert.
     * - If local version >= remote version: local is newer or same — skip remote.
     * - If local version < remote version: remote is newer — update local.
     * - If local version > 0 AND remote is also newer AND both changed: CONFLICT.
     *
     * In LWW mode: higher version wins automatically.
     * In MANUAL mode: conflict is added to list for UI to resolve.
     */
    private final java.lang.Object applyDeltaWithConflictDetection(com.homestock.data.model.DeltaSyncResponse delta, java.lang.String conflictMode, java.util.List<com.homestock.data.model.SyncConflict> conflicts, kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object setConflictMode(boolean lww, @org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable
    public final java.lang.Object getConflictMode(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.String> $completion) {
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
    public final java.lang.Object getSyncCursor(@org.jetbrains.annotations.NotNull
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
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
    
    @kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0007"}, d2 = {"Lcom/homestock/data/sync/SyncManager$Companion;", "", "()V", "MODE_LWW", "", "MODE_MANUAL", "SYNC_KEY", "app_debug"})
    public static final class Companion {
        
        private Companion() {
            super();
        }
    }
}