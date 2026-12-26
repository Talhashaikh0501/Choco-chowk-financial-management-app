package com.chocochowk.admin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.chocochowk.admin.data.CCAdminDatabase
import com.chocochowk.admin.data.DailyAccountEntity
import com.chocochowk.admin.data.EventEntity
import com.chocochowk.admin.data.ExpenseEntity
import com.chocochowk.admin.data.MoneyFormatter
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

    fun observeEvent(eventId: String) = database.eventDao().observeById(eventId)

    fun observeDailyAccounts(eventId: String) =
        database.dailyAccountDao().observeForEvent(eventId)

    fun observeExpenses(eventId: String) =
        database.expenseDao().observeForEvent(eventId)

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

    fun deleteExpense(expenseId: String) {
        viewModelScope.launch {
            database.expenseDao().delete(expenseId)
        }
    }

    fun completeEvent(eventId: String) {
        viewModelScope.launch {
            database.eventDao().complete(eventId, System.currentTimeMillis())
        }
    }
}
