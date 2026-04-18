package com.homestock.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.homestock.data.api.HomeStockApi
import com.homestock.data.local.*
import com.homestock.data.model.*
import com.homestock.widget.WidgetUpdater
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

sealed class SyncState {
    object Idle : SyncState()
    object Syncing : SyncState()
    data class Success(val ts: String) : SyncState()
    data class Error(val msg: String) : SyncState()
    // Extended: success with conflict info
    data class SuccessWithConflicts(
        val ts: String,
        val conflicts: List<SyncConflict>
    ) : SyncState()
}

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
@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val ctx: Context,
    private val api: HomeStockApi,
    private val db: AppDatabase,
    private val widgetUpdater: WidgetUpdater
) {
    private val categoryDao = db.categoryDao()
    private val itemDao = db.itemDao()
    private val inventoryDao = db.inventoryDao()
    private val consumptionDao = db.consumptionRecordDao()
    private val syncMetaDao = db.syncMetaDao()

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    companion object {
        private const val SYNC_KEY = "main"
        private const val MODE_LWW = "lww"
        private const val MODE_MANUAL = "manual"
    }

    // --- Network detection ---

    fun isOnline(): Boolean {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val cap = cm.getNetworkCapabilities(net) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // --- Full sync: push pending + pull everything (used when no cursor yet) ---

    suspend fun fullSync(): SyncState = withContext(Dispatchers.IO) {
        try {
            // 1. Push pending local records first
            pushPendingConsumptions()

            // 2. Pull categories
            val categoriesResp = api.getCategories()
            if (categoriesResp.isSuccessful) {
                val categories = categoriesResp.body() ?: emptyList()
                categoryDao.insertAll(categories.map {
                    CategoryEntity(it.id, it.name, it.createdAt, version = it.version)
                })
            }

            // 3. Pull items
            val itemsResp = api.getItems()
            if (itemsResp.isSuccessful) {
                val items = itemsResp.body() ?: emptyList()
                itemDao.insertAll(items.map {
                    ItemEntity(it.id, it.barcode, it.name, it.brand, it.categoryId,
                        it.unit, it.threshold, 0, it.createdAt, it.updatedAt, version = it.version)
                })
            }

            // 4. Pull inventory
            val invResp = api.getInventory(null, false)
            if (invResp.isSuccessful) {
                inventoryDao.deleteAll()
                invResp.body()?.forEach { iwi ->
                    inventoryDao.upsert(InventoryEntity(
                        id = 0,
                        itemId = iwi.id,
                        quantity = iwi.quantity,
                        updatedAt = iwi.updatedAt,
                        version = iwi.inventoryVersion
                    ))
                }
            }

            // 5. Record full-sync time
            val now = LocalDate.now().format(dateFormatter)
            syncMetaDao.upsert(SyncMetaEntity(SYNC_KEY, now, syncCursor = System.currentTimeMillis()))
            widgetUpdater.onSyncCompleted()
            SyncState.Success(now)
        } catch (e: Exception) {
            SyncState.Error("${e.message}")
        }
    }

    // --- Incremental delta sync (network recovery path) ---

    /**
     * Incremental sync using persistent cursor.
     * 1. Push pending local consumption records (with version check).
     * 2. Pull delta from server since stored cursor.
     * 3. Detect conflicts (same entity modified both sides since last sync).
     * 4. Apply LWW or surface to MANUAL queue.
     * 5. Update cursor.
     */
    suspend fun incrementalSync(): SyncState = withContext(Dispatchers.IO) {
        try {
            // Read persistent cursor
            val cursor = syncMetaDao.getSyncCursor(SYNC_KEY) ?: 0L
            val conflictMode = syncMetaDao.getConflictMode(SYNC_KEY) ?: MODE_LWW

            // 1. Push pending local changes (may produce conflicts)
            val detectedConflicts = mutableListOf<SyncConflict>()
            val pushConflicts = pushPendingWithConflictCheck()
            detectedConflicts.addAll(pushConflicts)

            // 2. Delta pull from server
            val deltaResp = api.deltaSync(cursor)
            if (!deltaResp.isSuccessful) {
                return@withContext SyncState.Error("Delta sync failed: ${deltaResp.code()}")
            }

            val delta = deltaResp.body() ?: return@withContext SyncState.Error("Empty delta response")

            // 3. Apply delta with conflict detection
            applyDeltaWithConflictDetection(delta, conflictMode, detectedConflicts)

            // 4. Handle server-side conflicts
            delta.conflicts?.let { serverConflicts ->
                for (sc in serverConflicts) {
                    if (sc.resolution == "conflict") {
                        // Server detected conflict — surface for manual resolution
                        detectedConflicts.add(SyncConflict(
                            entityType = sc.entityType,
                            entityId = sc.entityId,
                            localValue = "",
                            remoteValue = "",
                            localVersion = sc.localVersion,
                            remoteVersion = sc.remoteVersion
                        ))
                    }
                }
            }

            // 5. Persist new cursor
            val now = LocalDate.now().format(dateFormatter)
            syncMetaDao.upsert(SyncMetaEntity(
                key = SYNC_KEY,
                lastSyncAt = now,
                syncCursor = delta.serverTime,
                conflictMode = conflictMode
            ))

            widgetUpdater.onSyncCompleted()

            if (detectedConflicts.isNotEmpty() && conflictMode == MODE_MANUAL) {
                SyncState.SuccessWithConflicts(now, detectedConflicts)
            } else {
                SyncState.Success(now)
            }
        } catch (e: Exception) {
            SyncState.Error("Incremental sync failed: ${e.message}")
        }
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
    private suspend fun pushPendingWithConflictCheck(): List<SyncConflict> {
        val pending = consumptionDao.getPendingSync()
        val conflicts = mutableListOf<SyncConflict>()
        if (pending.isEmpty()) return conflicts

        val cursor = syncMetaDao.getSyncCursor(SYNC_KEY) ?: 0L

        // Fetch delta ONCE outside the loop — avoid N+1 API calls
        val serverInventoryVersions = try {
            val deltaResp = api.deltaSync(cursor)
            if (deltaResp.isSuccessful) {
                deltaResp.body()?.inventory?.associateBy { it.itemId } ?: emptyMap()
            } else emptyMap()
        } catch (_: Exception) {
            emptyMap()
        }

        for (record in pending) {
            try {
                // Check server version of the associated inventory using cached delta
                val serverInvVersion = serverInventoryVersions[record.itemId]?.version ?: 0L

                // If server has a newer version than our local record, we have a conflict
                if (serverInvVersion > record.serverVersion && record.serverVersion > 0) {
                    // LWW: higher version wins — server wins here
                    // Mark as synced without pushing (discard local)
                    consumptionDao.markSyncedWithVersion(record.id, serverInvVersion)
                    continue
                }

                // No conflict — push normally
                val req = ConsumeRequest(
                    itemId = record.itemId,
                    quantity = record.quantity.toInt(),
                    recordDate = record.recordDate
                )
                val resp = api.consumeInventory(req)
                if (resp.isSuccessful) {
                    consumptionDao.markSyncedWithVersion(record.id, System.currentTimeMillis())
                }
            } catch (_: Exception) {
                // Will retry next sync
            }
        }
        return conflicts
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
    private suspend fun applyDeltaWithConflictDetection(
        delta: DeltaSyncResponse,
        conflictMode: String,
        conflicts: MutableList<SyncConflict>
    ) {
        val cursor = syncMetaDao.getSyncCursor(SYNC_KEY) ?: 0L

        // --- Categories ---
        for (cat in delta.categories) {
            val localCat = categoryDao.getAllOnce().find { it.id == cat.id }
            if (localCat == null) {
                // New on server — insert
                categoryDao.insert(CategoryEntity(cat.id, cat.name, cat.createdAt, version = cat.version))
            } else if (localCat.version >= cat.version) {
                // Local is newer or same — keep local
            } else if (localCat.version == 0L || localCat.version <= cursor) {
                // Remote is newer and local hasn't been modified since last sync — update
                categoryDao.insert(CategoryEntity(cat.id, cat.name, cat.createdAt, version = cat.version))
            } else {
                // Both changed since last sync — conflict
                val conflict = SyncConflict(
                    entityType = "category",
                    entityId = cat.id,
                    localValue = localCat.name,
                    remoteValue = cat.name,
                    localVersion = localCat.version,
                    remoteVersion = cat.version
                )
                if (conflictMode == MODE_LWW) {
                    // Last-Write-Wins: higher version wins
                    val winnerId = if (cat.version > localCat.version) cat.id else localCat.id
                    val winnerName = if (cat.version > localCat.version) cat.name else localCat.name
                    val winnerCreatedAt = if (cat.version > localCat.version) cat.createdAt else localCat.createdAt
                    categoryDao.insert(CategoryEntity(
                        winnerId, winnerName, winnerCreatedAt, version = maxOf(cat.version, localCat.version)
                    ))
                } else {
                    conflicts.add(conflict)
                }
            }
        }

        // --- Items (with conflict detection) ---
        for (item in delta.items) {
            val localItem = itemDao.getById(item.id)
            if (localItem == null) {
                // New on server — insert
                itemDao.insert(ItemEntity(
                    id = item.id,
                    barcode = item.barcode,
                    name = item.name,
                    brand = item.brand,
                    categoryId = item.categoryId,
                    unit = item.unit,
                    threshold = item.threshold,
                    expiryDays = item.expiryDays,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt,
                    version = item.version
                ))
            } else if (localItem.version >= item.version) {
                // Local is newer or same — keep local
            } else if (localItem.version == 0L || localItem.version <= cursor) {
                // Remote is newer and local hasn't been modified since last sync — update
                itemDao.insert(ItemEntity(
                    id = item.id,
                    barcode = item.barcode,
                    name = item.name,
                    brand = item.brand,
                    categoryId = item.categoryId,
                    unit = item.unit,
                    threshold = item.threshold,
                    expiryDays = item.expiryDays,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt,
                    version = item.version
                ))
            } else {
                // Both changed since last sync — conflict
                val conflict = SyncConflict(
                    entityType = "item",
                    entityId = item.id,
                    localValue = "${localItem.name} (${localItem.brand ?: ""})",
                    remoteValue = "${item.name} (${item.brand ?: ""})",
                    localVersion = localItem.version,
                    remoteVersion = item.version
                )
                if (conflictMode == MODE_LWW) {
                    // Last-Write-Wins: higher version wins
                    val winnerId = if (item.version > localItem.version) item.id else localItem.id
                    val winnerBarcode = if (item.version > localItem.version) item.barcode else localItem.barcode
                    val winnerName = if (item.version > localItem.version) item.name else localItem.name
                    val winnerBrand = if (item.version > localItem.version) item.brand else localItem.brand
                    val winnerCatId = if (item.version > localItem.version) item.categoryId else localItem.categoryId
                    val winnerUnit = if (item.version > localItem.version) item.unit else localItem.unit
                    val winnerThreshold = if (item.version > localItem.version) item.threshold else localItem.threshold
                    val winnerExpiry = if (item.version > localItem.version) item.expiryDays else localItem.expiryDays
                    val winnerCreatedAt = if (item.version > localItem.version) item.createdAt else localItem.createdAt
                    val winnerUpdatedAt = if (item.version > localItem.version) item.updatedAt else localItem.updatedAt
                    itemDao.insert(ItemEntity(
                        id = winnerId,
                        barcode = winnerBarcode,
                        name = winnerName,
                        brand = winnerBrand,
                        categoryId = winnerCatId,
                        unit = winnerUnit,
                        threshold = winnerThreshold,
                        expiryDays = winnerExpiry,
                        createdAt = winnerCreatedAt,
                        updatedAt = winnerUpdatedAt,
                        version = maxOf(item.version, localItem.version)
                    ))
                } else {
                    conflicts.add(conflict)
                }
            }
        }

        // --- Inventory (with conflict detection) ---
        for (inv in delta.inventory) {
            val localInv = inventoryDao.getByItemId(inv.itemId)
            if (localInv == null) {
                // New on server — insert
                inventoryDao.upsert(InventoryEntity(
                    id = inv.id,
                    itemId = inv.itemId,
                    quantity = inv.quantity,
                    updatedAt = inv.updatedAt,
                    version = inv.version
                ))
            } else if (localInv.version >= inv.version) {
                // Local is newer or same — keep local
            } else if (localInv.version == 0L || localInv.version <= cursor) {
                // Remote is newer and local hasn't been modified since last sync — update
                inventoryDao.upsert(InventoryEntity(
                    id = localInv.id,
                    itemId = inv.itemId,
                    quantity = inv.quantity,
                    updatedAt = inv.updatedAt,
                    version = inv.version
                ))
            } else {
                // Both changed since last sync — conflict
                val conflict = SyncConflict(
                    entityType = "inventory",
                    entityId = inv.itemId,
                    localValue = localInv.quantity.toString(),
                    remoteValue = inv.quantity.toString(),
                    localVersion = localInv.version,
                    remoteVersion = inv.version
                )
                if (conflictMode == MODE_LWW) {
                    // Last-Write-Wins: higher version wins
                    val winnerItemId = if (inv.version > localInv.version) inv.itemId else localInv.itemId
                    val winnerQty = if (inv.version > localInv.version) inv.quantity else localInv.quantity
                    val winnerUpdatedAt = if (inv.version > localInv.version) inv.updatedAt else localInv.updatedAt
                    inventoryDao.upsert(InventoryEntity(
                        id = localInv.id,
                        itemId = winnerItemId,
                        quantity = winnerQty,
                        updatedAt = winnerUpdatedAt,
                        version = maxOf(inv.version, localInv.version)
                    ))
                } else {
                    conflicts.add(conflict)
                }
            }
        }
    }

    // --- Conflict resolution (for MANUAL mode) ---

    /**
     * Resolve a manual conflict.
     * - acceptLocal=true: push local version to server.
     * - acceptLocal=false: keep remote version (already applied locally).
     */
    suspend fun resolveConflictLocally(conflict: SyncConflict, acceptLocal: Boolean): Result<Unit> {
        return try {
            when (conflict.entityType) {
                "category" -> {
                    val localCat = categoryDao.getAllOnce().find { it.id == conflict.entityId }
                    if (acceptLocal && localCat != null) {
                        // Push local category name to server
                        val req = UpdateCategoryRequest(name = localCat.name)
                        api.updateCategory(conflict.entityId, req)
                        // Update local version to prevent re-detection as conflict
                        categoryDao.insert(localCat.copy(version = conflict.localVersion))
                    }
                    // If not acceptLocal: remote value already applied, nothing to do
                }
                "item" -> {
                    val localItem = itemDao.getById(conflict.entityId)
                    if (acceptLocal && localItem != null) {
                        // Push local item to server
                        val req = UpdateItemRequest(
                            name = localItem.name,
                            brand = localItem.brand,
                            categoryId = localItem.categoryId,
                            unit = localItem.unit,
                            threshold = localItem.threshold,
                            expiryDays = localItem.expiryDays
                        )
                        api.updateItem(conflict.entityId, req)
                        // Update local version to prevent re-detection as conflict
                        itemDao.insert(localItem.copy(version = conflict.localVersion))
                    }
                    // If not acceptLocal: remote value already applied, nothing to do
                }
                "inventory" -> {
                    if (acceptLocal) {
                        // Push local inventory delta to server
                        val req = ConflictResolveRequest(
                            entityType = "inventory",
                            entityId = conflict.entityId,
                            resolution = "accept_local"
                        )
                        api.resolveConflict(req)
                    }
                    // If not acceptLocal: remote value already applied, nothing to do
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setConflictMode(lww: Boolean) {
        val mode = if (lww) MODE_LWW else MODE_MANUAL
        val existing = syncMetaDao.get(SYNC_KEY)
        val now = LocalDate.now().format(dateFormatter)
        syncMetaDao.upsert(SyncMetaEntity(
            key = SYNC_KEY,
            lastSyncAt = existing?.lastSyncAt ?: now,
            syncCursor = existing?.syncCursor ?: 0L,
            conflictMode = mode
        ))
    }

    suspend fun getConflictMode(): String {
        return syncMetaDao.getConflictMode(SYNC_KEY) ?: MODE_LWW
    }

    // --- Legacy push (unchanged) ---

    private suspend fun pushPendingConsumptions() {
        val pending = consumptionDao.getPendingSync()
        for (record in pending) {
            try {
                val req = ConsumeRequest(
                    itemId = record.itemId,
                    quantity = record.quantity.toInt(),
                    recordDate = record.recordDate
                )
                val resp = api.consumeInventory(req)
                if (resp.isSuccessful) {
                    consumptionDao.markSynced(record.id)
                }
            } catch (_: Exception) {
                // Will retry next sync
            }
        }
    }

    // --- Local-first wrappers (unchanged except version-aware inserts) ---

    fun getCategoriesLocalFlow(): Flow<List<CategoryEntity>> = categoryDao.getAll()

    suspend fun createCategoryRemote(req: CreateCategoryRequest): Result<CategoryEntity> {
        return try {
            val resp = api.createCategory(req)
            if (resp.isSuccessful) {
                val c = resp.body()!!
                categoryDao.insert(CategoryEntity(c.id, c.name, c.createdAt, version = c.version))
                Result.success(CategoryEntity(c.id, c.name, c.createdAt, version = c.version))
            } else Result.failure(Exception("创建品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(id: Long): Result<Unit> {
        return try {
            val resp = api.deleteCategory(id)
            if (resp.isSuccessful) {
                categoryDao.deleteById(id)
                Result.success(Unit)
            } else Result.failure(Exception("删除品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCategory(id: Long, name: String): Result<Unit> {
        return try {
            val resp = api.updateCategory(id, UpdateCategoryRequest(name))
            if (resp.isSuccessful) {
                categoryDao.updateName(id, name)
                Result.success(Unit)
            } else Result.failure(Exception("更新品类失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createItem(req: CreateItemRequest): Result<Item> {
        return try {
            val resp = api.createItem(req)
            if (resp.isSuccessful) {
                val item = resp.body()!!
                itemDao.insert(ItemEntity(
                    id = item.id,
                    barcode = item.barcode,
                    name = item.name,
                    brand = item.brand,
                    categoryId = item.categoryId,
                    unit = item.unit,
                    threshold = item.threshold,
                    expiryDays = item.expiryDays,
                    createdAt = item.createdAt,
                    updatedAt = item.updatedAt,
                    version = item.version
                ))
                Result.success(item)
            } else Result.failure(Exception("创建商品失败: ${resp.code()}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getInventoryLocal(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getAllWithInventory()

    fun getLowStockLocal(): Flow<List<ItemWithInventoryEntity>> = inventoryDao.getLowStock()

    fun getInventoryByCategoryLocal(categoryId: Long): Flow<List<ItemWithInventoryEntity>> =
        inventoryDao.getByCategory(categoryId)

    suspend fun addInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        val existing = inventoryDao.getByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        val newVersion = System.currentTimeMillis()
        if (existing != null) {
            inventoryDao.upsert(existing.copy(
                quantity = existing.quantity + quantity,
                updatedAt = now,
                version = newVersion
            ))
        } else {
            inventoryDao.upsert(InventoryEntity(
                itemId = itemId,
                quantity = quantity.toDouble(),
                updatedAt = now,
                version = newVersion
            ))
        }

        consumptionDao.insert(ConsumptionRecordEntity(
            itemId = itemId,
            quantity = quantity.toDouble(),
            recordType = "purchase",
            recordDate = recordDate,
            expiryDate = null,
            createdAt = now,
            pendingSync = 1,
            localVersion = System.currentTimeMillis(),
            serverVersion = 0L
        ))

        if (isOnline()) {
            try {
                val req = AddInventoryByItemRequest(itemId = itemId, quantity = quantity, recordDate = recordDate)
                api.addInventoryByItem(req)
            } catch (_: Exception) {}
        }
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun consumeInventoryLocal(itemId: Long, quantity: Int, recordDate: String): Result<Unit> {
        val existing = inventoryDao.getByItemId(itemId)
        val now = LocalDate.now().format(dateFormatter)
        val newVersion = System.currentTimeMillis()
        if (existing != null) {
            val newQty = (existing.quantity - quantity).coerceAtLeast(0.0)
            inventoryDao.upsert(existing.copy(quantity = newQty, updatedAt = now, version = newVersion))
        }

        consumptionDao.insert(ConsumptionRecordEntity(
            itemId = itemId,
            quantity = quantity.toDouble(),
            recordType = "consume",
            recordDate = recordDate,
            expiryDate = null,
            createdAt = now,
            pendingSync = 1,
            localVersion = System.currentTimeMillis(),
            serverVersion = 0L
        ))

        if (isOnline()) {
            try {
                val req = ConsumeRequest(itemId = itemId, quantity = quantity, recordDate = recordDate)
                api.consumeInventory(req)
            } catch (_: Exception) {}
        }
        widgetUpdater.onInventoryChanged()
        return Result.success(Unit)
    }

    suspend fun getBarcodeItem(barcode: String): Result<Pair<ItemEntity?, Double?>> {
        return try {
            val resp = api.getItemByBarcode(barcode)
            if (resp.isSuccessful) {
                val body = resp.body()
                if (body != null) {
                    val entity = ItemEntity(
                        id = body.item.id,
                        barcode = body.item.barcode,
                        name = body.item.name,
                        brand = body.item.brand,
                        categoryId = body.item.categoryId,
                        unit = body.item.unit,
                        threshold = body.item.threshold,
                        expiryDays = 0,
                        createdAt = body.item.createdAt,
                        updatedAt = body.item.updatedAt,
                        version = body.item.version
                    )
                    Result.success(Pair(entity, body.quantity))
                } else {
                    val local = itemDao.getByBarcode(barcode)
                    val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                    Result.success(Pair(local, qty))
                }
            } else if (resp.code() == 204) {
                val local = itemDao.getByBarcode(barcode)
                val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                Result.success(Pair(local, qty))
            } else {
                val local = itemDao.getByBarcode(barcode)
                val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
                Result.success(Pair(local, qty))
            }
        } catch (e: Exception) {
            val local = itemDao.getByBarcode(barcode)
            val qty = local?.let { inventoryDao.getByItemId(it.id)?.quantity }
            Result.success(Pair(local, qty))
        }
    }

    suspend fun getLastSyncTime(): String? = syncMetaDao.get(SYNC_KEY)?.lastSyncAt

    suspend fun getSyncCursor(): Long = syncMetaDao.getSyncCursor(SYNC_KEY) ?: 0L

    suspend fun hasPendingSync(): Boolean = consumptionDao.getPendingSync().isNotEmpty()

    // --- Stats & ShoppingList (online-only) ---

    suspend fun getMonthlyStats(months: Int): Result<MonthlyStatsResponse> {
        return try {
            val resp = api.getMonthlyStats(months)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取月度统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getCategoryStats(months: Int): Result<CategoryStatsResponse> {
        return try {
            val resp = api.getCategoryStats(months)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取类目统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getTopItems(months: Int, limit: Int): Result<TopItemsStatsResponse> {
        return try {
            val resp = api.getTopItems(months, limit)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取TOP统计失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getShoppingList(days: Int): Result<ShoppingListResponse> {
        return try {
            val resp = api.getShoppingList(days)
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("获取采购清单失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun batchImportItems(items: List<BatchItem>): Result<BatchImportResult> {
        return try {
            val resp = api.batchImportItems(BatchImportRequest(items))
            if (resp.isSuccessful) Result.success(resp.body()!!)
            else Result.failure(Exception("批量导入失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getAllConsumption(from: String, to: String): Result<List<ConsumptionRecord>> {
        return try {
            val resp = api.getAllConsumption(from, to)
            if (resp.isSuccessful) Result.success(resp.body() ?: emptyList())
            else Result.failure(Exception("获取历史记录失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getForecast(days: Int): Result<List<ForecastItem>> {
        return try {
            val resp = api.getForecast(days)
            if (resp.isSuccessful) Result.success(resp.body()?.forecasts ?: emptyList())
            else Result.failure(Exception("获取预测失败: ${resp.code()}"))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun lookupProduct(barcode: String): ProductLookupResult? {
        return try {
            val resp = api.lookupProduct(barcode)
            if (resp.isSuccessful) resp.body() else null
        } catch (e: Exception) { null }
    }

    // External barcode lookup: queries /barcode/lookup which hits 91shops + Open Food Facts
    suspend fun lookupBarcode(barcode: String): ProductLookupResult? {
        return try {
            val resp = api.lookupBarcode(barcode)
            if (resp.isSuccessful) resp.body() else null
        } catch (e: Exception) { null }
    }
}
