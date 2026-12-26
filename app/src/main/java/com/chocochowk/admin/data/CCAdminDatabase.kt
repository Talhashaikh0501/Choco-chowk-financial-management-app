package com.chocochowk.admin.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        EventEntity::class,
        DailyAccountEntity::class,
        ExpenseEntity::class,
        ExpensePhotoEntity::class,
        InventoryItemEntity::class,
        ShoppingListEntity::class,
        ShoppingItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class CCAdminDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao
    abstract fun dailyAccountDao(): DailyAccountDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun expensePhotoDao(): ExpensePhotoDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun shoppingDao(): ShoppingDao

    companion object {
        @Volatile
        private var instance: CCAdminDatabase? = null

        fun getInstance(context: Context): CCAdminDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CCAdminDatabase::class.java,
                    "cc-admin-local.db"
                ).build().also { instance = it }
            }
    }
}
