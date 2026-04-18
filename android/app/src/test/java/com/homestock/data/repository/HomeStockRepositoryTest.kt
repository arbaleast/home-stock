package com.homestock.data.repository

import com.homestock.data.local.CategoryEntity
import com.homestock.data.local.ItemWithInventoryEntity
import com.homestock.data.local.ItemEntity
import com.homestock.data.model.Category
import com.homestock.data.model.CreateItemRequest
import com.homestock.data.model.ForecastItem
import com.homestock.data.model.ShoppingItem
import com.homestock.data.model.ShoppingListResponse
import com.homestock.data.sync.SyncManager
import com.homestock.data.sync.SyncState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.*

/**
 * Tests for HomeStockRepository.
 *
 * All remote/network operations are delegated to SyncManager.
 * Repository methods either:
 *   - Return local flows (categories, inventory)
 *   - Wrap SyncManager results in Result/flow wrappers
 *   - Pass through to SyncManager directly (sync, stats, shopping list)
 *
 * We mock SyncManager and verify correct delegation.
 */
class HomeStockRepositoryTest {

    private lateinit var syncManager: SyncManager
    private lateinit var repository: HomeStockRepository

    @Before
    fun setup() {
        syncManager = mock<SyncManager>()
        repository = HomeStockRepository(syncManager)
    }

    // --- getCategories ---

    @Test
    fun `getCategories returns mapped Flow from SyncManager`() = runBlocking {
        // Given
        val categories = listOf(
            CategoryEntity(1, "食品", "2024-01-01"),
            CategoryEntity(2, "饮料", "2024-01-01")
        )
        whenever(syncManager.getCategoriesLocalFlow()).thenReturn(flowOf(categories))

        // When
        val result = repository.getCategories().first()

        // Then
        assertEquals(2, result.size)
        assertEquals("食品", result[0].name)
        assertEquals("饮料", result[1].name)
        org.mockito.Mockito.verify(syncManager).getCategoriesLocalFlow()
        Unit
    }

    // --- getInventory ---

    @Test
    fun `getInventory returns inventory Flow from SyncManager`() = runBlocking {
        // Given
        val items = listOf(
            ItemWithInventoryEntity(
                item = ItemEntity(1, "123", "矿泉水", null, 1, "瓶", 2, 0, "2024-01-01", "2024-01-01"),
                quantity = 10.0,
                categoryName = "食品",
                lowStock = false
            )
        )
        whenever(syncManager.getInventoryLocal()).thenReturn(flowOf(items))

        // When
        val result = repository.getInventory().first()

        // Then
        assertEquals(1, result.size)
        assertEquals("矿泉水", result[0].item.name)
        assertEquals(10.0, result[0].quantity, 0.0)
        assertFalse(result[0].lowStock)
        org.mockito.Mockito.verify(syncManager).getInventoryLocal()
        Unit
    }

    @Test
    fun `getInventory returns zero when item has no inventory record`() = runBlocking {
        // Given: item without inventory (quantity should be 0 from COALESCE)
        val items = listOf(
            ItemWithInventoryEntity(
                item = ItemEntity(1, "123", "新商品", null, 1, "瓶", 2, 0, "2024-01-01", "2024-01-01"),
                quantity = 0.0,
                categoryName = "食品",
                lowStock = true
            )
        )
        whenever(syncManager.getInventoryLocal()).thenReturn(flowOf(items))

        // When
        val result = repository.getInventory().first()

        // Then: quantity is 0, not null, and lowStock is true (below threshold)
        assertEquals(0.0, result[0].quantity, 0.0)
        assertTrue(result[0].lowStock)
    }

    // --- getLowStock ---

    @Test
    fun `getLowStock delegates to SyncManager`() = runBlocking {
        // Given
        val lowStockItems = listOf(
            ItemWithInventoryEntity(
                item = ItemEntity(1, "123", "低库存商品", null, 1, "瓶", 5, 0, "2024-01-01", "2024-01-01"),
                quantity = 2.0,
                categoryName = "食品",
                lowStock = true
            )
        )
        whenever(syncManager.getLowStockLocal()).thenReturn(flowOf(lowStockItems))

        // When
        val result = repository.getLowStock().first()

        // Then
        assertEquals(1, result.size)
        assertTrue(result[0].lowStock)
        assertEquals(2.0, result[0].quantity, 0.0)
        org.mockito.Mockito.verify(syncManager).getLowStockLocal()
        Unit
    }

    // --- createCategory ---

    @Test
    fun `createCategory delegates to SyncManager and returns entity on success`() = runBlocking {
        // Given
        val created = CategoryEntity(3, "服装", "2024-01-15")
        whenever(syncManager.createCategoryRemote(com.homestock.data.model.CreateCategoryRequest("服装")))
            .thenReturn(Result.success(created))

        // When
        val result = repository.createCategory("服装")

        // Then
        assertTrue(result.isSuccess)
        assertEquals(3, result.getOrNull()!!.id)
        assertEquals("服装", result.getOrNull()!!.name)
    }

    @Test
    fun `createCategory returns failure when SyncManager fails`() = runBlocking {
        // Given
        whenever(syncManager.createCategoryRemote(org.mockito.kotlin.any()))
            .thenReturn(Result.failure(Exception("网络错误")))

        // When
        val result = repository.createCategory("服装")

        // Then
        assertTrue(result.isFailure)
        assertEquals("网络错误", result.exceptionOrNull()!!.message)
    }

    // --- getForecast ---

    @Test
    fun `getForecast emits failure when offline`() = runBlocking {
        // Given: SyncManager reports offline
        whenever(syncManager.isOnline()).thenReturn(false)

        // When
        var caughtError: Throwable? = null
        repository.getForecast().collect { result ->
            if (result.isFailure) {
                caughtError = result.exceptionOrNull()
            }
        }

        // Then
        assertEquals("离线模式", caughtError?.message)
    }

    @Test
    fun `getForecast wraps SyncManager Result in flow`() = runBlocking {
        // Given: online, SyncManager returns forecast data
        whenever(syncManager.isOnline()).thenReturn(true)
        val forecastItems = listOf(
            ForecastItem(
                itemId = 1,
                name = "矿泉水",
                category = "饮料",
                currentQty = 5.0,
                avgDailyConsume = 2.0,
                daysUntilEmpty = 2,
                estimatedEmptyDate = "2024-01-20",
                status = "warning"
            )
        )
        val syncResult = Result.success(forecastItems)
        whenever(syncManager.getForecast(30)).thenReturn(syncResult)

        // When
        val result = repository.getForecast(30).first()

        // Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()!!.size)
        assertEquals("矿泉水", result.getOrNull()!![0].name)
    }

    // --- getShoppingList ---

    @Test
    fun `getShoppingList delegates to SyncManager`() = runBlocking {
        // Given
        val shoppingItems = listOf(
            ShoppingItem(
                itemId = 1,
                name = "矿泉水",
                brand = null,
                categoryName = "饮料",
                unit = "瓶",
                currentQty = 5.0,
                threshold = 10,
                avgDailyConsume = 2.0,
                recommendedQty = 15.0,
                daysUntilEmpty = 2,
                priority = "high"
            )
        )
        val response = ShoppingListResponse(shoppingItems)
        whenever(syncManager.getShoppingList(30)).thenReturn(Result.success(response))

        // When
        val result = repository.getShoppingList(30)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()!!.shoppingList.size)
        assertEquals("high", result.getOrNull()!!.shoppingList[0].priority)
    }

    @Test
    fun `getShoppingList returns failure when offline or API fails`() = runBlocking {
        // Given
        whenever(syncManager.getShoppingList(30))
            .thenReturn(Result.failure(Exception("获取采购清单失败: 500")))

        // When
        val result = repository.getShoppingList(30)

        // Then
        assertTrue(result.isFailure)
    }

    // --- sync ---

    @Test
    fun `sync delegates to SyncManager`() = runBlocking {
        // Given
        whenever(syncManager.fullSync()).thenReturn(SyncState.Success("2024-01-15"))

        // When
        val result = repository.sync()

        // Then
        assertTrue(result is SyncState.Success)
        assertEquals("2024-01-15", (result as SyncState.Success).ts)
        org.mockito.Mockito.verify(syncManager).fullSync()
        Unit
    }

    @Test
    fun `sync returns error state when SyncManager fails`() = runBlocking {
        // Given
        whenever(syncManager.fullSync()).thenReturn(SyncState.Error("网络不可用"))

        // When
        val result = repository.sync()

        // Then
        assertTrue(result is SyncState.Error)
        assertEquals("网络不可用", (result as SyncState.Error).msg)
    }

    // --- isOnline ---

    @Test
    fun `isOnline delegates to SyncManager`() = runBlocking {
        // Given
        whenever(syncManager.isOnline()).thenReturn(true).thenReturn(false)

        // When & Then
        assertTrue(repository.isOnline())
        assertFalse(repository.isOnline())
        org.mockito.Mockito.verify(syncManager, org.mockito.Mockito.times(2)).isOnline()
        Unit
    }
}
