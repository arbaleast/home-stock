package com.homestock.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        CategoryEntity::class,
        ItemEntity::class,
        InventoryEntity::class,
        ConsumptionRecordEntity::class,
        SyncMetaEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun itemDao(): ItemDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun consumptionRecordDao(): ConsumptionRecordDao
    abstract fun syncMetaDao(): SyncMetaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration from v1 (no version fields) to v2 (with version fields for conflict detection)
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add version column to categories
                db.execSQL("ALTER TABLE categories ADD COLUMN version INTEGER NOT NULL DEFAULT 0")
                // Add version column to items
                db.execSQL("ALTER TABLE items ADD COLUMN version INTEGER NOT NULL DEFAULT 0")
                // Add version column to inventory
                db.execSQL("ALTER TABLE inventory ADD COLUMN version INTEGER NOT NULL DEFAULT 0")
                // Add localVersion and serverVersion to consumption_records
                db.execSQL("ALTER TABLE consumption_records ADD COLUMN localVersion INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE consumption_records ADD COLUMN serverVersion INTEGER NOT NULL DEFAULT 0")
                // Add syncCursor and conflictMode to sync_meta
                db.execSQL("ALTER TABLE sync_meta ADD COLUMN syncCursor INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE sync_meta ADD COLUMN conflictMode TEXT NOT NULL DEFAULT 'lww'")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "homestock.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
