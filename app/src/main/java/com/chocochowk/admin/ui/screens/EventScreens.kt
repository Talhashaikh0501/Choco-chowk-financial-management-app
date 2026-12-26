package com.chocochowk.admin.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.produceState
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chocochowk.admin.data.EventEntity
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.ui.CCAdminViewModel
import com.chocochowk.admin.ui.theme.BrandRed
import java.time.LocalDate

@Composable
fun EventsScreen(
    viewModel: CCAdminViewModel,
    onOpenEvent: (String) -> Unit
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    var showCreateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ScreenHeading(
                    eyebrow = "CHOCOLATE CHOWK · WORKSPACE",
                    title = "Your events",
                    subtitle = "Each event keeps its own sales and expenses."
                )
            }
            Button(onClick = { showCreateDialog = true }) {
                Text("New event")
            }
        }

        if (events.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Event,
                        contentDescription = null,
                        tint = BrandRed
                    )
                    Text(
                        text = "No events created",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Create your first food expo or event. It will be saved on this phone and remain available after you close the app.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            Text(
                text = events.size.toString() + " event(s)",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge
            )
            events.forEach { event ->
                EventListCard(event = event, onClick = { onOpenEvent(event.id) })
            }
        }
    }

    if (showCreateDialog) {
        CreateEventDialog(
            viewModel = viewModel,
            onDismiss = { showCreateDialog = false }
        )
    }
}

@Composable
private fun EventListCard(
    event: EventEntity,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.name,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = if (event.isCompleted) {
                        MaterialTheme.colorScheme.surfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = if (event.isCompleted) "COMPLETED" else "LIVE",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
            if (event.venue.isNotBlank()) {
                Text(
                    text = event.venue,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = event.startDate + "  —  " + event.endDate,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "Open event accounts",
                color = BrandRed,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun CreateEventDialog(
    viewModel: CCAdminViewModel,
    onDismiss: () -> Unit
) {
    val today = remember { LocalDate.now().toString() }
    var name by remember { mutableStateOf("") }
    var venue by remember { mutableStateOf("") }
    var startDate by remember { mutableStateOf(today) }
    var endDate by remember { mutableStateOf(today) }
    var description by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create event") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Event name *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    label = { Text("Venue") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start date (yyyy-MM-dd)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    label = { Text("End date (yyyy-MM-dd)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Notes") },
                    minLines = 2
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.createEvent(
                        name, venue, startDate, endDate, description
                    ) { result ->
                        if (result == null) onDismiss() else error = result
                    }
                }
            ) {
                Text("Save event")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EventDetailScreen(
    viewModel: CCAdminViewModel,
    eventId: String,
    onBack: () -> Unit
) {
    val event by remember(eventId) {
        viewModel.observeEvent(eventId)
    }.collectAsStateWithLifecycle(initialValue = null)
    val accounts by remember(eventId) {
        viewModel.observeDailyAccounts(eventId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val expenses by remember(eventId) {
        viewModel.observeExpenses(eventId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var accountDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var cashSales by remember { mutableStateOf("") }
    var upiSales by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var expenseTitle by remember { mutableStateOf("") }
    var expenseCategory by remember { mutableStateOf("Miscellaneous") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseNotes by remember { mutableStateOf("") }
    var isOneTime by remember { mutableStateOf(false) }
    var editingExpenseId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var showEndDialog by remember { mutableStateOf(false) }
    var showEditEventDialog by remember { mutableStateOf(false) }
    var eventEditMessage by remember { mutableStateOf<String?>(null) }

    val currentEvent = event
    if (currentEvent == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onBack) { Text("Back to events") }
            Text("Loading event…")
        }
        return
    }

    val totalCash = accounts.sumOf { it.cashSalesPaise }
    val totalUpi = accounts.sumOf { it.upiSalesPaise }
    val totalIncome = totalCash + totalUpi
    val dailyExpenses = expenses.filter { !it.isOneTime }.sumOf { it.amountPaise }
    val oneTimeExpenses = expenses.filter { it.isOneTime }.sumOf { it.amountPaise }
    val totalExpenses = dailyExpenses + oneTimeExpenses
    val net = totalIncome - totalExpenses

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        TextButton(onClick = onBack) { Text("Back to events") }
        ScreenHeading(
            eyebrow = if (currentEvent.isCompleted) "COMPLETED EVENT" else "LIVE EVENT",
            title = currentEvent.name,
            subtitle = listOf(
                currentEvent.venue,
                currentEvent.startDate + " — " + currentEvent.endDate
            ).filter { it.isNotBlank() }.joinToString("  ·  ")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            eventEditMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { showEditEventDialog = true }) {
                Text("Edit event details")
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("EVENT FINANCIAL SUMMARY", fontWeight = FontWeight.Bold)
                SummaryLine("Cash + UPI income", MoneyFormatter.formatPaise(totalIncome))
                SummaryLine("Expenses", MoneyFormatter.formatPaise(totalExpenses))
                SummaryLine("Net result", MoneyFormatter.formatPaise(net), emphasized = true)
                Text(
                    text = "Totals are calculated from this event's saved records.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SectionTitle("Daily sales")
        OutlinedTextField(
            value = accountDate,
            onValueChange = { accountDate = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Date (yyyy-MM-dd)") },
            singleLine = true
        )
        OutlinedTextField(
            value = cashSales,
            onValueChange = { cashSales = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Cash sales (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )
        OutlinedTextField(
            value = upiSales,
            onValueChange = { upiSales = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("UPI sales (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )
        OutlinedTextField(
            value = remarks,
            onValueChange = { remarks = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Remarks") },
            minLines = 2
        )
        Button(
            onClick = {
                viewModel.saveDailyAccount(
                    eventId, accountDate, cashSales, upiSales, remarks
                ) { result ->
                    message = result ?: "Daily sales saved. Re-saving the same date edits that day's record."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save daily sales")
        }

        SectionTitle("Daily account history")
        if (accounts.isEmpty()) {
            EmptyHint("No daily sales have been entered for this event.")
        } else {
            accounts.forEach { account ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                account.date,
                                modifier = Modifier.weight(1f),
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(
                                onClick = {
                                    accountDate = account.date
                                    cashSales = MoneyFormatter.formatPaise(account.cashSalesPaise)
                                        .removePrefix("₹")
                                    upiSales = MoneyFormatter.formatPaise(account.upiSalesPaise)
                                        .removePrefix("₹")
                                    remarks = account.remarks
                                    message = "Editing daily sales for " + account.date
                                }
                            ) {
                                Text("Edit")
                            }
                        }
                        SummaryLine("Cash", MoneyFormatter.formatPaise(account.cashSalesPaise))
                        SummaryLine("UPI", MoneyFormatter.formatPaise(account.upiSalesPaise))
                        SummaryLine(
                            "Daily income",
                            MoneyFormatter.formatPaise(account.cashSalesPaise + account.upiSalesPaise),
                            emphasized = true
                        )
                        if (account.remarks.isNotBlank()) {
                            Text(account.remarks, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        SectionTitle(if (editingExpenseId == null) "Add an expense" else "Edit expense")
        OutlinedTextField(
            value = expenseDate,
            onValueChange = { expenseDate = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Expense date (yyyy-MM-dd)") },
            singleLine = true
        )
        OutlinedTextField(
            value = expenseTitle,
            onValueChange = { expenseTitle = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Expense name") },
            singleLine = true
        )
        OutlinedTextField(
            value = expenseCategory,
            onValueChange = { expenseCategory = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Category") },
            singleLine = true
        )
        OutlinedTextField(
            value = expenseAmount,
            onValueChange = { expenseAmount = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Amount (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true
        )
        OutlinedTextField(
            value = expenseNotes,
            onValueChange = { expenseNotes = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Description / notes") },
            minLines = 2
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = isOneTime, onCheckedChange = { isOneTime = it })
            Text("One-time event expense")
        }
        Button(
            onClick = {
                val currentExpenseId = editingExpenseId
                val saveResult: (String?) -> Unit = { result ->
                    message = result ?: if (currentExpenseId == null) "Expense saved." else "Expense updated."
                    if (result == null) {
                        expenseTitle = ""
                        expenseAmount = ""
                        expenseNotes = ""
                        expenseCategory = "Miscellaneous"
                        isOneTime = false
                        editingExpenseId = null
                    }
                }
                if (currentExpenseId == null) {
                    viewModel.addExpense(
                        eventId,
                        expenseDate,
                        expenseTitle,
                        expenseCategory,
                        expenseAmount,
                        expenseNotes,
                        isOneTime,
                        saveResult
                    )
                } else {
                    viewModel.updateExpense(
                        currentExpenseId,
                        expenseDate,
                        expenseTitle,
                        expenseCategory,
                        expenseAmount,
                        expenseNotes,
                        isOneTime,
                        saveResult
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editingExpenseId == null) "Save expense" else "Update expense")
        }
        if (editingExpenseId != null) {
            TextButton(
                onClick = {
                    editingExpenseId = null
                    expenseTitle = ""
                    expenseAmount = ""
                    expenseNotes = ""
                    expenseCategory = "Miscellaneous"
                    isOneTime = false
                }
            ) {
                Text("Cancel editing")
            }
        }

        message?.let {
            Text(
                text = it,
                color = if (it.contains("saved", ignoreCase = true)) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
        }

        SectionTitle("Expense history")
        if (expenses.isEmpty()) {
            EmptyHint("No expenses recorded for this event.")
        } else {
            expenses.forEach { expense ->
                ExpenseHistoryCard(
                    expense = expense,
                    viewModel = viewModel,
                    onEdit = {
                        if (expense.category != "Shopping purchase") {
                            editingExpenseId = expense.id
                            expenseDate = expense.expenseDate
                            expenseTitle = expense.title
                            expenseCategory = expense.category
                            expenseAmount = MoneyFormatter.formatPaise(expense.amountPaise).removePrefix("₹")
                            expenseNotes = expense.notes
                            isOneTime = expense.isOneTime
                            message = "Editing " + expense.title
                        }
                    }
                )
            }
        }

        if (!currentEvent.isCompleted) {
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { showEndDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("End event")
            }
        } else {
            Text(
                text = "This event is completed. Its accounts remain available for review and editing.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showEditEventDialog) {
        EditEventDialog(
            event = currentEvent,
            viewModel = viewModel,
            onDismiss = { showEditEventDialog = false },
            onSaved = {
                showEditEventDialog = false
                eventEditMessage = "Event details updated."
            }
        )
    }

    if (showEndDialog) {
        AlertDialog(
            onDismissRequest = { showEndDialog = false },
            title = { Text("End this event?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("Final figures from the saved records:")
                    SummaryLine("Cash sales", MoneyFormatter.formatPaise(totalCash))
                    SummaryLine("UPI sales", MoneyFormatter.formatPaise(totalUpi))
                    SummaryLine("Total income", MoneyFormatter.formatPaise(totalIncome), true)
                    SummaryLine("Daily expenses", MoneyFormatter.formatPaise(dailyExpenses))
                    SummaryLine("One-time expenses", MoneyFormatter.formatPaise(oneTimeExpenses))
                    SummaryLine("Total expenses", MoneyFormatter.formatPaise(totalExpenses), true)
                    SummaryLine("Net profit / loss", MoneyFormatter.formatPaise(net), true)
                    Text(
                        "The completed event and its records will remain available for review and editing.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.completeEvent(eventId)
                    showEndDialog = false
                }) { Text("End event") }
            },
            dismissButton = {
                TextButton(onClick = { showEndDialog = false }) { Text("Cancel") }
            }
        )
    }
}


@Composable
private fun EditEventDialog(
    event: EventEntity,
    viewModel: CCAdminViewModel,
    onDismiss: () -> Unit,
    onSaved: () -> Unit
) {
    var name by remember(event.id) { mutableStateOf(event.name) }
    var venue by remember(event.id) { mutableStateOf(event.venue) }
    var startDate by remember(event.id) { mutableStateOf(event.startDate) }
    var endDate by remember(event.id) { mutableStateOf(event.endDate) }
    var description by remember(event.id) { mutableStateOf(event.description) }
    var error by remember(event.id) { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit event details") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Event name *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = venue,
                    onValueChange = { venue = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Venue") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Start date (yyyy-MM-dd)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = endDate,
                    onValueChange = { endDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("End date (yyyy-MM-dd)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes") },
                    minLines = 2
                )
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.updateEvent(
                        event.id,
                        name,
                        venue,
                        startDate,
                        endDate,
                        description
                    ) { result ->
                        if (result == null) onSaved() else error = result
                    }
                }
            ) {
                Text("Save changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    emphasized: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Surface(
            modifier = Modifier.fillMaxWidth().height(1.dp),
            color = MaterialTheme.colorScheme.outlineVariant,
            content = {}
        )
    }
}

@Composable
private fun EmptyHint(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ExpenseHistoryCard(
    expense: com.chocochowk.admin.data.ExpenseEntity,
    viewModel: CCAdminViewModel,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(expense.title, fontWeight = FontWeight.Bold)
                    Text(
                        expense.category + " · " + expense.expenseDate +
                            if (expense.isOneTime) " · One-time" else " · Daily",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        MoneyFormatter.formatPaise(expense.amountPaise),
                        fontWeight = FontWeight.SemiBold
                    )
                    if (expense.notes.isNotBlank()) {
                        Text(
                            expense.notes,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (expense.category != "Shopping purchase") {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit " + expense.title
                        )
                    }
                }
                IconButton(onClick = { viewModel.deleteExpense(expense.id) }) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete " + expense.title
                    )
                }
            }
            ExpensePhotoAttachments(
                expenseId = expense.id,
                viewModel = viewModel
            )
        }
    }
}

@Composable
private fun ExpensePhotoAttachments(
    expenseId: String,
    viewModel: CCAdminViewModel
) {
    val photos by remember(expenseId) {
        viewModel.observeExpensePhotos(expenseId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    var message by remember(expenseId) { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { selectedUris ->
        if (selectedUris.isNotEmpty()) {
            viewModel.addExpensePhotos(expenseId, selectedUris) { result ->
                message = result
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Bill photos (" + photos.size + ")",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelLarge
            )
            TextButton(
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text("Add photos")
            }
        }

        if (photos.isNotEmpty()) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                photos.forEach { photo ->
                    ExpensePhotoThumbnail(
                        filePath = photo.filePath,
                        onDelete = { viewModel.deleteExpensePhoto(photo.id) }
                    )
                }
            }
        }

        message?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ExpensePhotoThumbnail(
    filePath: String,
    onDelete: () -> Unit
) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = filePath) {
        value = withContext(Dispatchers.IO) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(filePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                null
            } else {
                val sample = (maxOf(bounds.outWidth, bounds.outHeight) / 900).coerceAtLeast(1)
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(filePath, options)
            }
        }
    }
    var showPreview by remember(filePath) { mutableStateOf(false) }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "View bill photo",
                modifier = Modifier.size(92.dp).clickable { showPreview = true },
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "Image unavailable",
                modifier = Modifier.size(92.dp),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelSmall
            )
        }
        TextButton(onClick = onDelete) { Text("Remove") }
    }

    if (showPreview && bitmap != null) {
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text("Bill photo") },
            text = {
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    contentDescription = "Bill photo preview",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                TextButton(onClick = { showPreview = false }) { Text("Close") }
            }
        )
    }
}

