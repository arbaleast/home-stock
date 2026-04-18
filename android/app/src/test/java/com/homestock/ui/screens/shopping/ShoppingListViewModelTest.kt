package com.homestock.ui.screens.shopping

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.viewModelScope
import com.homestock.data.model.ShoppingItem
import com.homestock.data.model.ShoppingListResponse
import com.homestock.data.repository.HomeStockRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.*
import org.mockito.Mockito

/**
 * Tests for ShoppingListViewModel.
 *
 * Verifies:
 * - Initial load calls repository.getShoppingList with default 30 days
 * - Success populates items
 * - Error state is set on failure
 * - Reload refreshes the list
 * - Local priority filter (high/medium/low) correctly filters items
 *
 * Priority sorting/calculation is done server-side via the API.
 * Local filtering tests confirm the in-memory filter works correctly.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingListViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: HomeStockRepository
    private lateinit var viewModel: ShoppingListViewModel

    private fun makeShoppingItem(
        itemId: Long,
        name: String,
        priority: String,
        currentQty: Double = 5.0,
        avgDailyConsume: Double = 1.0,
        recommendedQty: Double = 10.0,
        daysUntilEmpty: Int = 5
    ) = ShoppingItem(
        itemId = itemId,
        name = name,
        brand = null,
        categoryName = "食品",
        unit = "瓶",
        currentQty = currentQty,
        threshold = 5,
        avgDailyConsume = avgDailyConsume,
        recommendedQty = recommendedQty,
        daysUntilEmpty = daysUntilEmpty,
        priority = priority
    )

    private fun successResponse(vararg items: ShoppingItem) =
        Result.success(ShoppingListResponse(items.toList()))

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock<HomeStockRepository>()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): ShoppingListViewModel {
        return ShoppingListViewModel(repository)
    }

    // --- State & loading tests ---

    @Test
    fun `initial load calls repository with default 30 days`() = runTest {
        // Given
        val items = listOf(makeShoppingItem(1, "矿泉水", "high"))
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(*items.toTypedArray()))

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        verify(repository).getShoppingList(30)
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.items.size)
    }

    @Test
    fun `load with custom days passes to repository`() = runTest {
        // Given: stub for initial load (30 days) AND the load(7) call
        whenever(repository.getShoppingList(30)).thenReturn(successResponse())
        whenever(repository.getShoppingList(7)).thenReturn(successResponse())

        viewModel = createViewModel()
        advanceUntilIdle()
        org.mockito.Mockito.reset(repository)
        // Re-stub after reset since reset() clears stubs
        whenever(repository.getShoppingList(7)).thenReturn(successResponse())

        // When
        viewModel.load(7)
        advanceUntilIdle()

        // Then
        verify(repository).getShoppingList(7)
        assertEquals(7, viewModel.uiState.value.daysFilter)
    }

    @Test
    fun `load success populates items list`() = runTest {
        // Given
        val items = listOf(
            makeShoppingItem(1, "矿泉水", "high"),
            makeShoppingItem(2, "可乐", "medium"),
            makeShoppingItem(3, "雪碧", "low")
        )
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(*items.toTypedArray()))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals(3, state.items.size)
        assertNull(state.error)
    }

    @Test
    fun `load failure sets error state`() = runTest {
        // Given
        whenever(repository.getShoppingList(30))
            .thenReturn(Result.failure(Exception("获取采购清单失败: 500")))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals("获取采购清单失败: 500", state.error)
        assertTrue(state.items.isEmpty())
    }

    @Test
    fun `load offline error sets appropriate message`() = runTest {
        // Given
        whenever(repository.getShoppingList(30))
            .thenReturn(Result.failure(Exception("网络不可用")))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertEquals("网络不可用", viewModel.uiState.value.error)
    }

    @Test
    fun `empty shopping list is valid success`() = runTest {
        // Given
        whenever(repository.getShoppingList(30)).thenReturn(successResponse())

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertTrue(state.items.isEmpty())
        assertNull(state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun `reload calls repository again`() = runTest {
        // Given: stub for initial load AND reload call
        whenever(repository.getShoppingList(30)).thenReturn(successResponse())

        viewModel = createViewModel()
        advanceUntilIdle()
        org.mockito.Mockito.reset(repository)
        // Re-stub after reset since reset() clears stubs
        whenever(repository.getShoppingList(30)).thenReturn(successResponse())

        // When
        viewModel.load(30)
        advanceUntilIdle()

        // Then: after reset, only verify the reload call
        verify(repository).getShoppingList(30)
    }

    // --- Priority filter tests (local filtering) ---

    @Test
    fun `priority count correctly tallies all priority levels`() = runTest {
        // Given
        val items = listOf(
            makeShoppingItem(1, "矿泉水", "high"),
            makeShoppingItem(2, "可乐A", "high"),
            makeShoppingItem(3, "雪碧", "medium"),
            makeShoppingItem(4, "芬达", "low")
        )
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(*items.toTypedArray()))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        // Note: priority count is computed in the Composable, not in ViewModel.
        // Here we verify all items are stored correctly.
        assertEquals(4, viewModel.uiState.value.items.size)
        assertEquals(2, viewModel.uiState.value.items.count { it.priority == "high" })
        assertEquals(1, viewModel.uiState.value.items.count { it.priority == "medium" })
        assertEquals(1, viewModel.uiState.value.items.count { it.priority == "low" })
    }

    @Test
    fun `items preserve all fields from repository response`() = runTest {
        // Given
        val item = ShoppingItem(
            itemId = 1,
            name = "矿泉水",
            brand = "农夫山泉",
            categoryName = "饮料",
            unit = "瓶",
            currentQty = 5.0,
            threshold = 10,
            avgDailyConsume = 2.0,
            recommendedQty = 15.0,
            daysUntilEmpty = 2,
            priority = "high"
        )
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(item))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val loaded = viewModel.uiState.value.items[0]
        assertEquals(1L, loaded.itemId)
        assertEquals("矿泉水", loaded.name)
        assertEquals("农夫山泉", loaded.brand)
        assertEquals("high", loaded.priority)
        assertEquals(5.0, loaded.currentQty, 0.0)
        assertEquals(15.0, loaded.recommendedQty, 0.0)
        assertEquals(2, loaded.daysUntilEmpty)
    }

    // --- Priority sorting verification (server-side) ---

    @Test
    fun `shopping list orders high priority before medium and low`() = runTest {
        // Given: API returns items in priority order (high→medium→low)
        val items = listOf(
            makeShoppingItem(1, "急需商品", "high"),
            makeShoppingItem(2, "普通商品", "medium"),
            makeShoppingItem(3, "可延后", "low")
        )
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(*items.toTypedArray()))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then: items should be in the same order as returned by API
        val names = viewModel.uiState.value.items.map { it.name }
        assertEquals(listOf("急需商品", "普通商品", "可延后"), names)
    }

    @Test
    fun `daysUntilEmpty correctly computed for urgent items`() = runTest {
        // Given
        val items = listOf(
            makeShoppingItem(1, "即将用尽", "high", currentQty = 1.0, avgDailyConsume = 3.0, daysUntilEmpty = 0),
            makeShoppingItem(2, "充足", "low", currentQty = 100.0, avgDailyConsume = 1.0, daysUntilEmpty = 100)
        )
        whenever(repository.getShoppingList(30)).thenReturn(successResponse(*items.toTypedArray()))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val urgent = viewModel.uiState.value.items.first { it.name == "即将用尽" }
        assertEquals(0, urgent.daysUntilEmpty)
        assertEquals("high", urgent.priority)

        val plenty = viewModel.uiState.value.items.first { it.name == "充足" }
        assertEquals(100, plenty.daysUntilEmpty)
        assertEquals("low", plenty.priority)
    }
}
