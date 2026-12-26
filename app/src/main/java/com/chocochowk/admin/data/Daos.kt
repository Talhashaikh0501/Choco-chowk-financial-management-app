package com.chocochowk.admin.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events")
    suspend fun getAll(): List<EventEntity>

    @Query("DELETE FROM events")
    suspend fun clearAll()

    @Insert
    suspend fun insertAll(items: List<EventEntity>)

    @Query("SELECT * FROM events ORDER BY isCompleted ASC, startDate DESC, createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<EventEntity>>

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    fun observeById(eventId: String): Flow<EventEntity?>

    @Query("SELECT * FROM events WHERE id = :eventId LIMIT 1")
    suspend fun findById(eventId: String): EventEntity?

    @Insert
    suspend fun insert(event: EventEntity)

    @Update
    suspend fun update(event: EventEntity)

    @Query("UPDATE events SET isCompleted = 1, completedAtEpochMillis = :completedAt WHERE id = :eventId")
    suspend fun complete(eventId: String, completedAt: Long)

    @Query("SELECT COUNT(*) FROM events WHERE isCompleted = 0")
    fun observeActiveCount(): Flow<Int>
}

@Dao
interface DailyAccountDao {
    @Query("SELECT * FROM daily_accounts")
    suspend fun getAll(): List<DailyAccountEntity>

    @Query("DELETE FROM daily_accounts")
    suspend fun clearAll()

    @Insert
    suspend fun insertAll(items: List<DailyAccountEntity>)

    @Query("SELECT * FROM daily_accounts ORDER BY date DESC")
    fun observeAll(): Flow<List<DailyAccountEntity>>

    @Query("SELECT * FROM daily_accounts WHERE eventId = :eventId ORDER BY date DESC")
    fun observeForEvent(eventId: String): Flow<List<DailyAccountEntity>>

    @Query("SELECT * FROM daily_accounts WHERE eventId = :eventId AND date = :date LIMIT 1")
    suspend fun findForDate(eventId: String, date: String): DailyAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(account: DailyAccountEntity)

    @Query("SELECT COALESCE(SUM(cashSalesPaise + upiSalesPaise), 0) FROM daily_accounts WHERE eventId = :eventId")
    fun observeIncomeTotal(eventId: String): Flow<Long>

    @Query("SELECT COALESCE(SUM(cashSalesPaise), 0) FROM daily_accounts WHERE eventId = :eventId")
    fun observeCashTotal(eventId: String): Flow<Long>

    @Query("SELECT COALESCE(SUM(upiSalesPaise), 0) FROM daily_accounts WHERE eventId = :eventId")
    fun observeUpiTotal(eventId: String): Flow<Long>
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses")
    suspend fun getAll(): List<ExpenseEntity>

    @Query("DELETE FROM expenses")
    suspend fun clearAll()

    @Insert
    suspend fun insertAll(items: List<ExpenseEntity>)

    @Query("SELECT * FROM expenses WHERE id = :expenseId LIMIT 1")
    suspend fun findById(expenseId: String): ExpenseEntity?

    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC, createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE eventId = :eventId ORDER BY expenseDate DESC, createdAtEpochMillis DESC")
    fun observeForEvent(eventId: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE eventId = :eventId AND expenseDate = :date ORDER BY createdAtEpochMillis DESC")
    fun observeForDay(eventId: String, date: String): Flow<List<ExpenseEntity>>

    @Insert
    suspend fun insert(expense: ExpenseEntity)

    @Update
    suspend fun update(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun delete(expenseId: String)

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM expenses WHERE eventId = :eventId")
    fun observeTotal(eventId: String): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM expenses WHERE eventId = :eventId AND isOneTime = 0")
    fun observeDailyExpenseTotal(eventId: String): Flow<Long>

    @Query("SELECT COALESCE(SUM(amountPaise), 0) FROM expenses WHERE eventId = :eventId AND isOneTime = 1")
    fun observeOneTimeExpenseTotal(eventId: String): Flow<Long>
}

@Dao
interface ExpensePhotoDao {
    @Query("SELECT * FROM expense_photos")
    suspend fun getAll(): List<ExpensePhotoEntity>

    @Query("DELETE FROM expense_photos")
    suspend fun clearAll()

    @Insert
    suspend fun insertAll(items: List<ExpensePhotoEntity>)

    @Query("SELECT * FROM expense_photos WHERE expenseId = :expenseId ORDER BY addedAtEpochMillis")
    fun observeForExpense(expenseId: String): Flow<List<ExpensePhotoEntity>>

    @Query("SELECT * FROM expense_photos WHERE expenseId = :expenseId ORDER BY addedAtEpochMillis")
    suspend fun getForExpense(expenseId: String): List<ExpensePhotoEntity>

    @Query("SELECT * FROM expense_photos WHERE id = :photoId LIMIT 1")
    suspend fun findById(photoId: String): ExpensePhotoEntity?

    @Insert
    suspend fun insert(photo: ExpensePhotoEntity)

    @Query("DELETE FROM expense_photos WHERE id = :photoId")
    suspend fun delete(photoId: String)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items")
    suspend fun getAll(): List<InventoryItemEntity>

    @Query("DELETE FROM inventory_items")
    suspend fun clearAll()

    @Insert
    suspend fun insertAll(items: List<InventoryItemEntity>)

    @Query("SELECT * FROM inventory_items WHERE id = :itemId LIMIT 1")
    suspend fun findById(itemId: String): InventoryItemEntity?

    @Query("SELECT * FROM inventory_items ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<InventoryItemEntity>>

    @Insert
    suspend fun insert(item: InventoryItemEntity)

    @Update
    suspend fun update(item: InventoryItemEntity)

    @Query("DELETE FROM inventory_items WHERE id = :itemId")
    suspend fun delete(itemId: String)
}

@Dao
abstract class ShoppingDao {
    @Query("SELECT * FROM shopping_lists")
    abstract suspend fun getAllLists(): List<ShoppingListEntity>

    @Query("SELECT * FROM shopping_items")
    abstract suspend fun getAllItems(): List<ShoppingItemEntity>

    @Query("DELETE FROM shopping_items")
    abstract suspend fun clearAllItems()

    @Query("DELETE FROM shopping_lists")
    abstract suspend fun clearAllLists()

    @Insert
    abstract suspend fun insertLists(items: List<ShoppingListEntity>)

    @Insert
    abstract suspend fun insertItems(items: List<ShoppingItemEntity>)

    @Query("SELECT * FROM shopping_lists WHERE eventId = :eventId ORDER BY intendedDate DESC")
    abstract fun observeListsForEvent(eventId: String): Flow<List<ShoppingListEntity>>

    @Query("SELECT * FROM shopping_items WHERE shoppingListId = :listId ORDER BY itemName COLLATE NOCASE")
    abstract fun observeItems(listId: String): Flow<List<ShoppingItemEntity>>

    @Insert
    abstract suspend fun insertList(list: ShoppingListEntity)

    @Insert
    abstract suspend fun insertItem(item: ShoppingItemEntity)

    @Update
    abstract suspend fun updateItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE id = :itemId")
    abstract suspend fun deleteItem(itemId: String)

    @Query("SELECT * FROM shopping_lists WHERE eventId = :eventId AND intendedDate = :date LIMIT 1")
    abstract suspend fun findListForDate(eventId: String, date: String): ShoppingListEntity?

    @Query("SELECT * FROM shopping_lists WHERE eventId = :eventId AND intendedDate < :date ORDER BY intendedDate DESC LIMIT 1")
    abstract suspend fun findLatestListBeforeDate(eventId: String, date: String): ShoppingListEntity?

    @Query("SELECT * FROM shopping_items WHERE shoppingListId = :listId AND isPurchased = 0 ORDER BY itemName COLLATE NOCASE")
    abstract suspend fun findUnpurchasedItems(listId: String): List<ShoppingItemEntity>

    @Query("SELECT * FROM shopping_lists WHERE id = :listId LIMIT 1")
    abstract suspend fun findListById(listId: String): ShoppingListEntity?

    @Query("SELECT * FROM shopping_items WHERE id = :itemId LIMIT 1")
    abstract suspend fun findItemById(itemId: String): ShoppingItemEntity?

    @Query("SELECT * FROM shopping_items WHERE generatedExpenseId = :expenseId LIMIT 1")
    abstract suspend fun findItemByGeneratedExpenseId(expenseId: String): ShoppingItemEntity?

    @Insert
    abstract suspend fun insertPurchaseExpense(expense: ExpenseEntity)

    @Transaction
    open suspend fun recordPurchase(
        itemId: String,
        actualPricePaise: Long,
        purchaseDate: String
    ): Boolean {
        val item = findItemById(itemId) ?: return false
        if (item.isPurchased || item.generatedExpenseId != null) return false

        val list = findListById(item.shoppingListId) ?: return false
        val expenseId = java.util.UUID.randomUUID().toString()
        insertPurchaseExpense(
            ExpenseEntity(
                id = expenseId,
                eventId = list.eventId,
                expenseDate = purchaseDate,
                title = item.itemName + " purchase",
                category = "Shopping purchase",
                amountPaise = actualPricePaise,
                notes = "Generated from shopping list for " + list.intendedDate,
                isOneTime = false,
                createdAtEpochMillis = System.currentTimeMillis()
            )
        )
        updateItem(
            item.copy(
                isPurchased = true,
                actualPricePaise = actualPricePaise,
                generatedExpenseId = expenseId
            )
        )
        return true
    }
}
