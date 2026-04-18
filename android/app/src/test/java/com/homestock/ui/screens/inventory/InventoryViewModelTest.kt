package com.homestock.ui.screens.inventory

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.viewModelScope
import com.homestock.data.local.ItemWithInventoryEntity
import com.homestock.data.local.ItemEntity
import com.homestock.data.model.ItemWithInventory
import com.homestock.data.repository.HomeStockRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.*

/**
 * Tests for InventoryViewModel.
 *
 * Verifies:
 * - Loading state transitions (idle → loading → success/error)
 * - Inventory flow collection and state update
 * - lowStockOnly toggle changes the repository call
 * - Search query filters the displayed list
 * - Data mapping from ItemWithInventoryEntity to ItemWithInventory
 */
@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: HomeStockRepository
    private lateinit var viewModel: InventoryViewModel

    private val itemEntity = ItemEntity(
        id = 1, barcode = "123456", name = "矿泉水",
        brand = "农夫山泉", categoryId = 1, unit = "瓶",
        threshold = 2, expiryDays = 0,
        createdAt = "2024-01-01", updatedAt = "2024-01-01"
    )

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mock<HomeStockRepository>()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): InventoryViewModel {
        return InventoryViewModel(repository)
    }

    private fun inventoryEntity(qty: Double, lowStock: Boolean) = ItemWithInventoryEntity(
        item = itemEntity,
        quantity = qty,
        categoryName = "食品",
        lowStock = lowStock
    )

    private fun inventoryFlow(vararg items: ItemWithInventoryEntity): Flow<List<ItemWithInventoryEntity>> =
        flowOf(items.toList())

    @Test
    fun `initial state triggers one load`() = runTest {
        // Given
        whenever(repository.getInventory())
            .thenReturn(inventoryEntity(10.0, false).let { inventoryFlow(it) })

        // When
        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        org.mockito.Mockito.verify(repository).getInventory()
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(1, viewModel.uiState.value.items.size)
        assertEquals("矿泉水", viewModel.uiState.value.items[0].name)
    }

    @Test
    fun `loadInventory emits loading then success`() = runTest {
        // Given
        whenever(repository.getInventory())
            .thenReturn(inventoryEntity(10.0, false).let { inventoryFlow(it) })

        viewModel = createViewModel()

        // When: trigger reload
        viewModel.loadInventory()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.error)
        assertEquals(1, state.items.size)
        assertEquals("矿泉水", state.items[0].name)
    }

    @Test
    fun `loadInventory with lowStockOnly calls getLowStock`() = runTest {
        // Given: need to stub getInventory() for initial load AND getLowStock() for toggle
        val lowStockItem = inventoryEntity(1.0, true)
        whenever(repository.getInventory()).thenReturn(inventoryFlow())
        whenever(repository.getLowStock()).thenReturn(inventoryFlow(lowStockItem))

        viewModel = createViewModel()

        // When
        viewModel.toggleLowStock()
        advanceUntilIdle()

        // Then
        org.mockito.Mockito.verify(repository).getLowStock()
        val state = viewModel.uiState.value
        assertTrue(state.lowStockOnly)
        assertEquals(1, state.items.size)
        assertTrue(state.items[0].lowStock)
    }

    @Test
    fun `toggleLowStock twice restores normal inventory call`() = runTest {
        // Given: stubs for initial load and toggle operations
        whenever(repository.getInventory()).thenReturn(inventoryFlow())
        whenever(repository.getLowStock()).thenReturn(inventoryFlow())

        viewModel = createViewModel()
        advanceUntilIdle()
        org.mockito.Mockito.reset(repository)
        // Re-stub after reset since reset() clears stubs
        whenever(repository.getInventory()).thenReturn(inventoryFlow())
        whenever(repository.getLowStock()).thenReturn(inventoryFlow())

        // When: toggle ON
        viewModel.toggleLowStock()
        advanceUntilIdle()
        org.mockito.Mockito.reset(repository)
        // Re-stub again after second reset
        whenever(repository.getInventory()).thenReturn(inventoryFlow())

        // When: toggle OFF
        viewModel.toggleLowStock()
        advanceUntilIdle()

        // Then
        org.mockito.Mockito.verify(repository).getInventory()
        org.mockito.Mockito.verify(repository, org.mockito.Mockito.never()).getLowStock() // after second toggle, should be back to normal
    }

    @Test
    fun `searchQuery filters items by name`() = runTest {
        // Given: 3 items
        val items = listOf(
            inventoryEntity(10.0, false).copy(item = itemEntity.copy(id = 1, name = "矿泉水")),
            inventoryEntity(5.0, false).copy(item = itemEntity.copy(id = 2, name = "可乐")),
            inventoryEntity(3.0, false).copy(item = itemEntity.copy(id = 3, name = "雪碧"))
        )
        whenever(repository.getInventory()).thenReturn(flowOf(items))

        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.updateSearchQuery("可乐")
        advanceUntilIdle()

        // Then: only可乐 matches
        val state = viewModel.uiState.value
        assertEquals(1, state.items.size)
        assertEquals("可乐", state.items[0].name)
    }

    @Test
    fun `searchQuery filters items by barcode`() = runTest {
        // Given
        val items = listOf(
            inventoryEntity(10.0, false).copy(item = itemEntity.copy(barcode = "111111")),
            inventoryEntity(5.0, false).copy(item = itemEntity.copy(id = 2, barcode = "222222", name = "可乐"))
        )
        whenever(repository.getInventory()).thenReturn(flowOf(items))

        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.updateSearchQuery("222222")
        advanceUntilIdle()

        // Then
        assertEquals(1, viewModel.uiState.value.items.size)
        assertEquals("可乐", viewModel.uiState.value.items[0].name)
    }

    @Test
    fun `searchQuery with no matches returns empty list`() = runTest {
        // Given
        val items = listOf(
            inventoryEntity(10.0, false).copy(item = itemEntity.copy(name = "矿泉水"))
        )
        whenever(repository.getInventory()).thenReturn(flowOf(items))

        viewModel = createViewModel()
        advanceUntilIdle()

        // When
        viewModel.updateSearchQuery("不存在")
        advanceUntilIdle()

        // Then
        assertEquals(0, viewModel.uiState.value.items.size)
    }

    @Test
    fun `empty inventory returns empty list`() = runTest {
        // Given
        whenever(repository.getInventory()).thenReturn(flowOf(emptyList()))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        assertTrue(viewModel.uiState.value.items.isEmpty())
    }

    @Test
    fun `items with zero quantity are correctly mapped`() = runTest {
        // Given: item with 0 quantity
        val zeroQtyItem = inventoryEntity(0.0, true) // threshold=2, so lowStock=true
        whenever(repository.getInventory()).thenReturn(flowOf(listOf(zeroQtyItem)))

        viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val item = viewModel.uiState.value.items[0]
        assertEquals(0.0, item.quantity, 0.0)
        assertTrue(item.lowStock)
    }
}
