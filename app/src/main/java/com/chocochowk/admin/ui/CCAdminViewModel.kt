package com.chocochowk.admin.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import android.net.Uri
import com.chocochowk.admin.data.BackupManager
import com.chocochowk.admin.data.CCAdminDatabase
import com.chocochowk.admin.data.DailyAccountEntity
import com.chocochowk.admin.data.EventEntity
import com.chocochowk.admin.data.ExpenseEntity
import com.chocochowk.admin.data.ExpensePhotoEntity
import com.chocochowk.admin.data.ExpensePhotoStorage
import com.chocochowk.admin.data.InventoryItemEntity
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.data.ShoppingItemEntity
import com.chocochowk.admin.data.ShoppingListEntity
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CCAdminViewModel(application: Application) : AndroidViewModel(application) {
    private val database = CCAdminDatabase.getInstance(application)

    val events = database.eventDao().observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val inventoryItems = database.inventoryDao().observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val allDailyAccounts = database.dailyAccountDao().observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val allExpenses = database.expenseDao().observeAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun observeEvent(eventId: String) = database.eventDao().observeById(eventId)

    fun observeDailyAccounts(eventId: String) =
        database.dailyAccountDao().observeForEvent(eventId)

    fun observeExpenses(eventId: String) =
        database.expenseDao().observeForEvent(eventId)

    fun observeExpensePhotos(expenseId: String) =
        database.expensePhotoDao().observeForExpense(expenseId)

    fun addExpensePhotos(
        expenseId: String,
        selectedUris: List<Uri>,
        onResult: (String?) -> Unit
    ) {
        viewModelScope.launch {
            var savedCount = 0
            var lastError: String? = null
            selectedUris.forEach { uri ->
                runCatching {
                    val path = ExpensePhotoStorage.copyIntoAppStorage(
                        getApplication(),
                        expenseId,
                        uri
                    )
                    database.expensePhotoDao().insert(
                        ExpensePhotoEntity(
                            id = UUID.randomUUID().toString(),
                            expenseId = expenseId,
                            filePath = path,
                            addedAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                }.onSuccess {
                    savedCount++
                }.onFailure {
                    lastError = it.message ?: "Unable to save a selected photo."
                }
            }

            onResult(
                when {
                    savedCount > 0 && lastError == null ->
                        "$savedCount bill photo(s) saved on this phone."
                    savedCount > 0 ->
                        "$savedCount photo(s) saved. One or more photos could not be added: $lastError"
                    else -> lastError ?: "No photos were saved."
                }
            )
        }
    }

    fun deleteExpensePhoto(photoId: String) {
        viewModelScope.launch {
            val photo = database.expensePhotoDao().findById(photoId) ?: return@launch
            database.expensePhotoDao().delete(photoId)
            runCatching {
                ExpensePhotoStorage.deleteFromAppStorage(getApplication(), photo.filePath)
            }
        }
    }

    fun createEvent(
        name: String,
        venue: String,
        startDate: String,
        endDate: String,
        description: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val cleanVenue = venue.trim()
        val start = runCatching { LocalDate.parse(startDate.trim()) }.getOrNull()
        val end = runCatching { LocalDate.parse(endDate.trim()) }.getOrNull()

        when {
            cleanName.isEmpty() -> onResult("Enter an event name.")
            start == null || end == null -> onResult("Enter dates in yyyy-MM-dd format.")
            end.isBefore(start) -> onResult("The end date cannot be before the start date.")
            else -> viewModelScope.launch {
                runCatching {
                    database.eventDao().insert(
                        EventEntity(
                            id = UUID.randomUUID().toString(),
                            name = cleanName,
                            venue = cleanVenue,
                            startDate = start.toString(),
                            endDate = end.toString(),
                            description = description.trim(),
                            createdAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to save event.") }
            }
        }
    }

    fun updateEvent(
        eventId: String,
        name: String,
        venue: String,
        startDate: String,
        endDate: String,
        description: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val start = runCatching { LocalDate.parse(startDate.trim()) }.getOrNull()
        val end = runCatching { LocalDate.parse(endDate.trim()) }.getOrNull()

        when {
            cleanName.isEmpty() -> onResult("Enter an event name.")
            start == null || end == null -> onResult("Enter dates in yyyy-MM-dd format.")
            end.isBefore(start) -> onResult("The end date cannot be before the start date.")
            else -> viewModelScope.launch {
                runCatching {
                    val existing = database.eventDao().findById(eventId)
                        ?: error("This event no longer exists.")
                    database.eventDao().update(
                        existing.copy(
                            name = cleanName,
                            venue = venue.trim(),
                            startDate = start.toString(),
                            endDate = end.toString(),
                            description = description.trim()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to update event.") }
            }
        }
    }

    fun saveDailyAccount(
        eventId: String,
        date: String,
        cashRupees: String,
        upiRupees: String,
        remarks: String,
        onResult: (String?) -> Unit
    ) {
        val parsedDate = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
        val cash = MoneyFormatter.parseRupeesToPaise(cashRupees)
        val upi = MoneyFormatter.parseRupeesToPaise(upiRupees)

        when {
            parsedDate == null -> onResult("Enter the date as yyyy-MM-dd.")
            cash == null || upi == null -> onResult("Enter valid non-negative amounts with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    val existing = database.dailyAccountDao()
                        .findForDate(eventId, parsedDate.toString())
                    database.dailyAccountDao().save(
                        DailyAccountEntity(
                            id = existing?.id ?: UUID.randomUUID().toString(),
                            eventId = eventId,
                            date = parsedDate.toString(),
                            cashSalesPaise = cash,
                            upiSalesPaise = upi,
                            remarks = remarks.trim(),
                            updatedAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to save daily account.") }
            }
        }
    }

    fun addExpense(
        eventId: String,
        date: String,
        title: String,
        category: String,
        amountRupees: String,
        notes: String,
        isOneTime: Boolean,
        onResult: (String?) -> Unit
    ) {
        val parsedDate = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
        val amount = MoneyFormatter.parseRupeesToPaise(amountRupees)

        when {
            title.trim().isEmpty() -> onResult("Enter an expense name.")
            parsedDate == null -> onResult("Enter the expense date as yyyy-MM-dd.")
            amount == null || amount <= 0L -> onResult("Enter an amount greater than zero, with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    database.expenseDao().insert(
                        ExpenseEntity(
                            id = UUID.randomUUID().toString(),
                            eventId = eventId,
                            expenseDate = parsedDate.toString(),
                            title = title.trim(),
                            category = category.trim().ifEmpty { "Miscellaneous" },
                            amountPaise = amount,
                            notes = notes.trim(),
                            isOneTime = isOneTime,
                            createdAtEpochMillis = System.currentTimeMillis()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to save expense.") }
            }
        }
    }

    fun updateExpense(
        expenseId: String,
        date: String,
        title: String,
        category: String,
        amountRupees: String,
        notes: String,
        isOneTime: Boolean,
        onResult: (String?) -> Unit
    ) {
        val parsedDate = runCatching { LocalDate.parse(date.trim()) }.getOrNull()
        val amount = MoneyFormatter.parseRupeesToPaise(amountRupees)

        when {
            title.trim().isEmpty() -> onResult("Enter an expense name.")
            parsedDate == null -> onResult("Enter the expense date as yyyy-MM-dd.")
            amount == null || amount <= 0L -> onResult("Enter an amount greater than zero, with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    val existing = database.expenseDao().findById(expenseId)
                        ?: error("This expense no longer exists.")
                    require(existing.category != "Shopping purchase") {
                        "Shopping purchase amounts must be changed from the shopping list."
                    }
                    database.expenseDao().update(
                        existing.copy(
                            expenseDate = parsedDate.toString(),
                            title = title.trim(),
                            category = category.trim().ifEmpty { "Miscellaneous" },
                            amountPaise = amount,
                            notes = notes.trim(),
                            isOneTime = isOneTime
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to update expense.") }
            }
        }
    }

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            val photos = database.expensePhotoDao().getForExpense(expenseId)
            photos.forEach { photo ->
                runCatching {
                    ExpensePhotoStorage.deleteFromAppStorage(getApplication(), photo.filePath)
                }
            }
            database.withTransaction {
                val purchasedItem = database.shoppingDao()
                    .findItemByGeneratedExpenseId(expenseId)
                if (purchasedItem != null) {
                    database.shoppingDao().updateItem(
                        purchasedItem.copy(
                            isPurchased = false,
                            actualPricePaise = null,
                            generatedExpenseId = null
                        )
                    )
                }
                database.expenseDao().delete(expenseId)
            }
        }
    }


    fun saveInventoryItem(
        existing: InventoryItemEntity?,
        name: String,
        category: String,
        unit: String,
        priceRupees: String,
        shopName: String,
        shopLocation: String,
        supplierContact: String,
        notes: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = name.trim()
        val price = MoneyFormatter.parseRupeesToPaise(priceRupees)
        when {
            cleanName.isEmpty() -> onResult("Enter an item name.")
            price == null -> onResult("Enter a valid non-negative price with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    val item = InventoryItemEntity(
                        id = existing?.id ?: UUID.randomUUID().toString(),
                        name = cleanName,
                        category = category.trim().ifEmpty { "Miscellaneous" },
                        unit = unit.trim().ifEmpty { "unit" },
                        currentPricePaise = price,
                        shopName = shopName.trim(),
                        shopLocation = shopLocation.trim(),
                        supplierContact = supplierContact.trim(),
                        notes = notes.trim(),
                        lastUpdatedEpochMillis = System.currentTimeMillis()
                    )
                    if (existing == null) database.inventoryDao().insert(item)
                    else database.inventoryDao().update(item)
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to save inventory item.") }
            }
        }
    }

    fun deleteInventoryItem(itemId: String) {
        viewModelScope.launch {
            database.inventoryDao().delete(itemId)
        }
    }

    fun exportBackup(destination: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                BackupManager.exportBackup(getApplication(), destination, database)
            }.onSuccess {
                onResult("Backup created. Keep this ZIP file somewhere safe.")
            }.onFailure {
                onResult("Backup failed: " + (it.message ?: "Unknown error."))
            }
        }
    }

    fun restoreBackup(source: Uri, onResult: (String) -> Unit) {
        viewModelScope.launch {
            runCatching {
                BackupManager.restoreBackup(getApplication(), source, database)
            }.onSuccess {
                onResult("Backup restored. Your local records have been replaced with the selected backup.")
            }.onFailure {
                onResult("Restore failed: " + (it.message ?: "Unknown error."))
            }
        }
    }

    fun completeEvent(eventId: String) {
        viewModelScope.launch {
            database.eventDao().complete(eventId, System.currentTimeMillis())
        }
    }
    fun observeShoppingLists(eventId: String) =
        database.shoppingDao().observeListsForEvent(eventId)

    fun observeShoppingItems(listId: String) =
        database.shoppingDao().observeItems(listId)

    fun createOrOpenShoppingList(
        eventId: String,
        intendedDate: String,
        notes: String,
        onResult: (String?, String?) -> Unit
    ) {
        val date = runCatching { LocalDate.parse(intendedDate.trim()) }.getOrNull()
        if (date == null) {
            onResult(null, "Enter the intended date as yyyy-MM-dd.")
            return
        }

        viewModelScope.launch {
            runCatching {
                val dao = database.shoppingDao()
                val existing = dao.findListForDate(eventId, date.toString())
                if (existing != null) {
                    existing.id
                } else {
                    val newList = ShoppingListEntity(
                        id = UUID.randomUUID().toString(),
                        eventId = eventId,
                        intendedDate = date.toString(),
                        notes = notes.trim(),
                        createdAtEpochMillis = System.currentTimeMillis()
                    )
                    dao.insertList(newList)

                    val previousList = dao.findLatestListBeforeDate(
                        eventId,
                        date.toString()
                    )
                    val unpurchasedItems = previousList?.let {
                        dao.findUnpurchasedItems(it.id)
                    }.orEmpty()

                    unpurchasedItems.forEach { previousItem ->
                        dao.insertItem(
                            previousItem.copy(
                                id = UUID.randomUUID().toString(),
                                shoppingListId = newList.id,
                                isPurchased = false,
                                actualPricePaise = null,
                                generatedExpenseId = null
                            )
                        )
                    }

                    newList.id
                }
            }.onSuccess { onResult(it, null) }
                .onFailure { onResult(null, it.message ?: "Unable to open shopping list.") }
        }
    }

    fun addInventoryItemToShoppingList(
        listId: String,
        inventoryItemId: String,
        quantity: String,
        onResult: (String?) -> Unit
    ) {
        if (quantity.trim().isEmpty()) {
            onResult("Enter a quantity.")
            return
        }

        viewModelScope.launch {
            runCatching {
                val item = database.inventoryDao().findById(inventoryItemId)
                    ?: error("This inventory item no longer exists.")
                database.shoppingDao().insertItem(
                    ShoppingItemEntity(
                        id = UUID.randomUUID().toString(),
                        shoppingListId = listId,
                        inventoryItemId = item.id,
                        itemName = item.name,
                        quantity = quantity.trim(),
                        estimatedPricePaise = item.currentPricePaise,
                        shopName = item.shopName
                    )
                )
            }.onSuccess { onResult(null) }
                .onFailure { onResult(it.message ?: "Unable to add inventory item.") }
        }
    }

    fun addShoppingItem(
        listId: String,
        itemName: String,
        quantity: String,
        estimateRupees: String,
        shopName: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = itemName.trim()
        val estimate = MoneyFormatter.parseRupeesToPaise(estimateRupees)
        when {
            cleanName.isEmpty() -> onResult("Enter an item name.")
            quantity.trim().isEmpty() -> onResult("Enter a quantity.")
            estimate == null -> onResult("Enter a valid estimate with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    database.shoppingDao().insertItem(
                        ShoppingItemEntity(
                            id = UUID.randomUUID().toString(),
                            shoppingListId = listId,
                            itemName = cleanName,
                            quantity = quantity.trim(),
                            estimatedPricePaise = estimate,
                            shopName = shopName.trim()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to save shopping item.") }
            }
        }
    }

    fun updateShoppingItem(
        itemId: String,
        itemName: String,
        quantity: String,
        estimateRupees: String,
        shopName: String,
        onResult: (String?) -> Unit
    ) {
        val cleanName = itemName.trim()
        val estimate = MoneyFormatter.parseRupeesToPaise(estimateRupees)
        when {
            cleanName.isEmpty() -> onResult("Enter an item name.")
            quantity.trim().isEmpty() -> onResult("Enter a quantity.")
            estimate == null -> onResult("Enter a valid estimate with up to two decimals.")
            else -> viewModelScope.launch {
                runCatching {
                    val existing = database.shoppingDao().findItemById(itemId)
                        ?: error("This shopping item no longer exists.")
                    require(!existing.isPurchased && existing.generatedExpenseId == null) {
                        "Purchased items cannot be edited. Their actual expense is already recorded."
                    }
                    database.shoppingDao().updateItem(
                        existing.copy(
                            itemName = cleanName,
                            quantity = quantity.trim(),
                            estimatedPricePaise = estimate,
                            shopName = shopName.trim()
                        )
                    )
                }.onSuccess { onResult(null) }
                    .onFailure { onResult(it.message ?: "Unable to update shopping item.") }
            }
        }
    }

    fun deleteShoppingItem(itemId: String, onResult: (String?) -> Unit = {}) {
        viewModelScope.launch {
            runCatching {
                val item = database.shoppingDao().findItemById(itemId)
                    ?: error("This shopping item no longer exists.")
                require(!item.isPurchased && item.generatedExpenseId == null) {
                    "Purchased items cannot be deleted because their expense has already been recorded."
                }
                database.shoppingDao().deleteItem(itemId)
            }.onSuccess { onResult(null) }
                .onFailure { onResult(it.message ?: "Unable to delete shopping item.") }
        }
    }

    fun markShoppingItemPurchased(
        itemId: String,
        actualPriceRupees: String,
        purchaseDate: String,
        onResult: (String?) -> Unit
    ) {
        val actual = MoneyFormatter.parseRupeesToPaise(actualPriceRupees)
        val date = runCatching { LocalDate.parse(purchaseDate.trim()) }.getOrNull()
        when {
            actual == null || actual <= 0L -> onResult("Enter the actual paid amount.")
            date == null -> onResult("Enter the purchase date as yyyy-MM-dd.")
            else -> viewModelScope.launch {
                runCatching {
                    database.shoppingDao().recordPurchase(itemId, actual, date.toString())
                }.onSuccess { recorded ->
                    onResult(
                        if (recorded) null
                        else "This item is already purchased or no longer available. No duplicate expense was added."
                    )
                }.onFailure { onResult(it.message ?: "Unable to record purchase.") }
            }
        }
    }

}
