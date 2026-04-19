package com.homestock.feature.additem.ui.screens.additem

import com.homestock.data.model.Category
import com.homestock.data.repository.HomeStockRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

/**
 * Unit tests for AddItemViewModel input validation.
 * Bug fixed: threshold and expiryDays can no longer be negative.
 */
@RunWith(JUnit4::class)
class AddItemViewModelValidationTest {

    private fun createViewModel(): AddItemViewModel {
        val repository = mockk<HomeStockRepository>(relaxed = true)
        every { repository.getCategories() } returns flowOf(listOf(
            Category(id = 1, name = "食品", createdAt = "2024-01-01"),
            Category(id = 2, name = "饮料", createdAt = "2024-01-01")
        ))
        coEvery { repository.createItem(any()) } returns Result.success(mockk(relaxed = true))
        return AddItemViewModel(repository)
    }

    @Test
    fun `updateThreshold rejects negative values`() {
        val vm = createViewModel()
        vm.updateThreshold(-5)
        assertEquals(2, vm.uiState.value.threshold)
    }

    @Test
    fun `updateThreshold accepts zero`() {
        val vm = createViewModel()
        vm.updateThreshold(0)
        assertEquals(0, vm.uiState.value.threshold)
    }

    @Test
    fun `updateThreshold accepts positive values`() {
        val vm = createViewModel()
        vm.updateThreshold(10)
        assertEquals(10, vm.uiState.value.threshold)
    }

    @Test
    fun `updateExpiryDays rejects negative values`() {
        val vm = createViewModel()
        vm.updateExpiryDays(-30)
        assertEquals(0, vm.uiState.value.expiryDays)
    }

    @Test
    fun `updateExpiryDays accepts zero`() {
        val vm = createViewModel()
        vm.updateExpiryDays(0)
        assertEquals(0, vm.uiState.value.expiryDays)
    }

    @Test
    fun `updateExpiryDays accepts valid positive values`() {
        val vm = createViewModel()
        vm.updateExpiryDays(365)
        assertEquals(365, vm.uiState.value.expiryDays)
    }

    @Test
    fun `submit requires barcode name and categoryId`() {
        val vm = createViewModel()
        vm.submit()
        assertFalse(vm.uiState.value.isLoading)
        assertEquals("请填写必填项", vm.uiState.value.error)
    }

    @Test
    fun `submit requires categoryId even with barcode and name`() {
        val vm = createViewModel()
        vm.updateBarcode("1234567890")
        vm.updateName("矿泉水")
        vm.submit()
        assertEquals("请填写必填项", vm.uiState.value.error)
    }
}
