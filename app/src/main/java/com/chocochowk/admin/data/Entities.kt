package com.chocochowk.admin.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Financial values are stored as integer paise, never floating-point values.
 * Dates use ISO calendar form (yyyy-MM-dd).
 */
@Entity(
    tableName = "events",
    indices = [Index(value = ["startDate"]), Index(value = ["isCompleted"])]
)
data class EventEntity(
    @PrimaryKey val id: String,
    val name: String,
    val venue: String,
    val startDate: String,
    val endDate: String,
    val description: String,
    val isCompleted: Boolean = false,
    val createdAtEpochMillis: Long,
    val completedAtEpochMillis: Long? = null
)

@Entity(
    tableName = "daily_accounts",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["eventId", "date"], unique = true),
        Index(value = ["date"])
    ]
)
data class DailyAccountEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val date: String,
    val cashSalesPaise: Long = 0L,
    val upiSalesPaise: Long = 0L,
    val remarks: String = "",
    val updatedAtEpochMillis: Long
)

@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["eventId", "expenseDate"]),
        Index(value = ["eventId", "isOneTime"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val expenseDate: String,
    val title: String,
    val category: String,
    val amountPaise: Long,
    val notes: String = "",
    val isOneTime: Boolean = false,
    val createdAtEpochMillis: Long
)

@Entity(
    tableName = "expense_photos",
    foreignKeys = [
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["expenseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["expenseId"])]
)
data class ExpensePhotoEntity(
    @PrimaryKey val id: String,
    val expenseId: String,
    val filePath: String,
    val addedAtEpochMillis: Long
)

@Entity(
    tableName = "inventory_items",
    indices = [Index(value = ["name"]), Index(value = ["category"])]
)
data class InventoryItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val unit: String,
    val currentPricePaise: Long,
    val shopName: String = "",
    val shopLocation: String = "",
    val supplierContact: String = "",
    val notes: String = "",
    val lastUpdatedEpochMillis: Long
)

@Entity(
    tableName = "shopping_lists",
    foreignKeys = [
        ForeignKey(
            entity = EventEntity::class,
            parentColumns = ["id"],
            childColumns = ["eventId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["eventId", "intendedDate"], unique = true)]
)
data class ShoppingListEntity(
    @PrimaryKey val id: String,
    val eventId: String,
    val intendedDate: String,
    val notes: String = "",
    val createdAtEpochMillis: Long
)

@Entity(
    tableName = "shopping_items",
    foreignKeys = [
        ForeignKey(
            entity = ShoppingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["shoppingListId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = InventoryItemEntity::class,
            parentColumns = ["id"],
            childColumns = ["inventoryItemId"],
            onDelete = ForeignKey.SET_NULL
        ),
        ForeignKey(
            entity = ExpenseEntity::class,
            parentColumns = ["id"],
            childColumns = ["generatedExpenseId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["shoppingListId"]),
        Index(value = ["inventoryItemId"]),
        Index(value = ["generatedExpenseId"], unique = true)
    ]
)
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val shoppingListId: String,
    val inventoryItemId: String? = null,
    val itemName: String,
    val quantity: String,
    val estimatedPricePaise: Long = 0L,
    val shopName: String = "",
    val isPurchased: Boolean = false,
    val actualPricePaise: Long? = null,
    val generatedExpenseId: String? = null
)
