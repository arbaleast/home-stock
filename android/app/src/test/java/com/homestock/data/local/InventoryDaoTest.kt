package com.homestock.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Tests for InventoryDao SQL queries.
 *
 * Key scenario tested: items without inventory records (LEFT JOIN returning NULL).
 * Before COALESCE fix, quantity would be NULL which crashes on non-null Double field.
 */
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class InventoryDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var inventoryDao: InventoryDao
    private lateinit var itemDao: ItemDao
    private lateinit var categoryDao: CategoryDao

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()  // for tests only
            .build()
        inventoryDao = db.inventoryDao()
        itemDao = db.itemDao()
        categoryDao = db.categoryDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun getAllWithInventory_itemWithoutInventory_returnsZeroQuantity() = runBlocking {
        // Given: a category and an item WITHOUT any inventory record
        categoryDao.insert(CategoryEntity(1, "食品", "2024-01-01"))
        itemDao.insert(ItemEntity(
            id = 1,
            barcode = "123456",
            name = "矿泉水",
            brand = "农夫山泉",
            categoryId = 1,
            unit = "瓶",
            threshold = 2,
            expiryDays = 0,
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01"
        ))

        // When: querying all inventory (the item has no inventory row)
        val result = inventoryDao.getAllWithInventory().first()

        // Then: quantity should be 0.0, NOT NULL (COALESCE fix)
        assertEquals(1, result.size)
        assertEquals(0.0, result[0].quantity, 0.0)
        assertEquals("矿泉水", result[0].item.name)
        // qty=0, threshold=2 => lowStock=true
        assertTrue(result[0].lowStock)
    }

    @Test
    fun getAllWithInventory_itemWithInventory_returnsCorrectQuantity() = runBlocking {
        // Given: category + item + inventory
        categoryDao.insert(CategoryEntity(1, "食品", "2024-01-01"))
        itemDao.insert(ItemEntity(
            id = 1,
            barcode = "123456",
            name = "矿泉水",
            brand = "农夫山泉",
            categoryId = 1,
            unit = "瓶",
            threshold = 2,
            expiryDays = 0,
            createdAt = "2024-01-01",
            updatedAt = "2024-01-01"
        ))
        inventoryDao.upsert(InventoryEntity(itemId = 1, quantity = 10.0, updatedAt = "2024-01-01"))

        // When
        val result = inventoryDao.getAllWithInventory().first()

        // Then
        assertEquals(1, result.size)
        assertEquals(10.0, result[0].quantity, 0.0)
        // qty=10, threshold=2 => not lowStock
        assertFalse(result[0].lowStock)
    }

    @Test
    fun getLowStock_onlyReturnsItemsAtOrBelowThreshold() = runBlocking {
        // Given: 3 items - above/at/below threshold
        categoryDao.insert(CategoryEntity(1, "食品", "2024-01-01"))
        itemDao.insert(ItemEntity(id = 1, barcode = "111", name = "充足商品", brand = "", categoryId = 1, unit = "瓶", threshold = 5, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))
        itemDao.insert(ItemEntity(id = 2, barcode = "222", name = "临界商品", brand = "", categoryId = 1, unit = "瓶", threshold = 5, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))
        itemDao.insert(ItemEntity(id = 3, barcode = "333", name = "低库存商品", brand = "", categoryId = 1, unit = "瓶", threshold = 5, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))
        // item 4: no inventory at all (also low stock)
        itemDao.insert(ItemEntity(id = 4, barcode = "444", name = "新商品", brand = "", categoryId = 1, unit = "瓶", threshold = 2, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))

        inventoryDao.upsert(InventoryEntity(itemId = 1, quantity = 10.0, updatedAt = "2024-01-01"))
        inventoryDao.upsert(InventoryEntity(itemId = 2, quantity = 5.0, updatedAt = "2024-01-01"))  // exactly at threshold
        inventoryDao.upsert(InventoryEntity(itemId = 3, quantity = 2.0, updatedAt = "2024-01-01"))  // below threshold

        // When
        val result = inventoryDao.getLowStock().first()

        // Then: items 2, 3, and 4 should be returned (at or below threshold)
        assertEquals(3, result.size)
        val names = result.map { it.item.name }
        assertTrue(names.contains("临界商品"))   // qty=5, threshold=5 => <=
        assertTrue(names.contains("低库存商品")) // qty=2, threshold=5 => <
        assertTrue(names.contains("新商品"))     // qty=0, threshold=2 => <=
        assertFalse(names.contains("充足商品"))  // qty=10, threshold=5 => >
    }

    @Test
    fun getByCategory_returnsOnlyItemsInCategory() = runBlocking {
        // Given
        categoryDao.insertAll(listOf(
            CategoryEntity(1, "食品", "2024-01-01"),
            CategoryEntity(2, "饮料", "2024-01-01")
        ))
        itemDao.insert(ItemEntity(id = 1, barcode = "111", name = "矿泉水", brand = "", categoryId = 1, unit = "瓶", threshold = 2, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))
        itemDao.insert(ItemEntity(id = 2, barcode = "222", name = "可乐", brand = "", categoryId = 2, unit = "瓶", threshold = 2, expiryDays = 0, createdAt = "2024-01-01", updatedAt = "2024-01-01"))

        // When: filter by category 1 (食品)
        val result = inventoryDao.getByCategory(1).first()

        // Then: only 食品 items
        assertEquals(1, result.size)
        assertEquals("矿泉水", result[0].item.name)
    }
}
