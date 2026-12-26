package com.chocochowk.admin.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.data.ReportExporter
import com.chocochowk.admin.ui.CCAdminViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ReportsScreen(viewModel: CCAdminViewModel) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val allDailyAccounts by viewModel.allDailyAccounts.collectAsStateWithLifecycle()
    val allExpenses by viewModel.allExpenses.collectAsStateWithLifecycle()
    var selectedEventId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        if (selectedEventId == null || events.none { it.id == selectedEventId }) {
            selectedEventId = events.firstOrNull()?.id
        }
    }

    val selectedEvent = events.firstOrNull { it.id == selectedEventId }
    val accounts by remember(selectedEventId) {
        viewModel.observeDailyAccounts(selectedEventId.orEmpty())
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val expenses by remember(selectedEventId) {
        viewModel.observeExpenses(selectedEventId.orEmpty())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var exportMessage by remember { mutableStateOf<String?>(null) }
    var backupMessage by remember { mutableStateOf<String?>(null) }
    var pendingRestoreUri by remember { mutableStateOf<Uri?>(null) }
    var showRestoreConfirmation by remember { mutableStateOf(false) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val exportEvent = selectedEvent
        if (uri != null && exportEvent != null) {
            val accountSnapshot = accounts.toList()
            val expenseSnapshot = expenses.toList()
            scope.launch {
                exportMessage = try {
                    withContext(Dispatchers.IO) {
                        ReportExporter.exportPdf(
                            context, uri, exportEvent, accountSnapshot, expenseSnapshot
                        )
                    }
                    "PDF report saved."
                } catch (exception: Exception) {
                    "PDF export failed: " + (exception.message ?: "Unknown error.")
                }
            }
        }
    }

    val excelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { uri ->
        val exportEvent = selectedEvent
        if (uri != null && exportEvent != null) {
            val accountSnapshot = accounts.toList()
            val expenseSnapshot = expenses.toList()
            scope.launch {
                exportMessage = try {
                    withContext(Dispatchers.IO) {
                        ReportExporter.exportXlsx(
                            context, uri, exportEvent, accountSnapshot, expenseSnapshot
                        )
                    }
                    "Excel workbook saved."
                } catch (exception: Exception) {
                    "Excel export failed: " + (exception.message ?: "Unknown error.")
                }
            }
        }
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackup(uri) { backupMessage = it }
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pendingRestoreUri = uri
            showRestoreConfirmation = true
        }
    }

    val cashTotal = accounts.sumOf { it.cashSalesPaise }
    val upiTotal = accounts.sumOf { it.upiSalesPaise }
    val incomeTotal = cashTotal + upiTotal
    val expenseTotal = expenses.sumOf { it.amountPaise }
    val dailyExpenseTotal = expenses.filter { !it.isOneTime }.sumOf { it.amountPaise }
    val oneTimeExpenseTotal = expenses.filter { it.isOneTime }.sumOf { it.amountPaise }
    val net = incomeTotal - expenseTotal
    val categoryTotals = expenses.groupBy { it.category }
        .mapValues { (_, rows) -> rows.sumOf { it.amountPaise } }
        .toList()
        .sortedByDescending { it.second }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeading(
            eyebrow = "BUSINESS PERFORMANCE",
            title = "Financial reports",
            subtitle = "Clear summaries from your saved sales and expense records."
        )

        Text(
            text = "All events",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        val allCash = allDailyAccounts.sumOf { it.cashSalesPaise }
        val allUpi = allDailyAccounts.sumOf { it.upiSalesPaise }
        val allIncome = allCash + allUpi
        val allExpenseTotal = allExpenses.sumOf { it.amountPaise }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(17.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                ReportLine("Cash sales", MoneyFormatter.formatPaise(allCash))
                ReportLine("UPI sales", MoneyFormatter.formatPaise(allUpi))
                ReportLine("Total income", MoneyFormatter.formatPaise(allIncome), true)
                ReportLine("Total expenses", MoneyFormatter.formatPaise(allExpenseTotal))
                ReportLine(
                    "Overall net profit / loss",
                    MoneyFormatter.formatPaise(allIncome - allExpenseTotal),
                    true
                )
            }
        }
        if (events.isNotEmpty()) {
            Text(
                text = "Event comparison",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            events.forEach { event ->
                EventComparisonCard(event = event, viewModel = viewModel)
            }
        }

        if (events.isEmpty()) {
            ReportHint("Create an event and enter its daily accounts and expenses to see financial reports.")
        } else {
            Text("Select event", fontWeight = FontWeight.Bold)
            events.forEach { event ->
                AssistChip(
                    onClick = { selectedEventId = event.id },
                    label = {
                        Text(event.name + if (event.isCompleted) " · Completed" else " · Live")
                    }
                )
            }
        }

        if (selectedEvent != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        text = selectedEvent.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    ReportLine("Cash sales", MoneyFormatter.formatPaise(cashTotal))
                    ReportLine("UPI sales", MoneyFormatter.formatPaise(upiTotal))
                    ReportLine("Total income", MoneyFormatter.formatPaise(incomeTotal), true)
                    ReportLine("Daily expenses", MoneyFormatter.formatPaise(dailyExpenseTotal))
                    ReportLine("One-time expenses", MoneyFormatter.formatPaise(oneTimeExpenseTotal))
                    ReportLine("Total expenses", MoneyFormatter.formatPaise(expenseTotal), true)
                    ReportLine("Net profit / loss", MoneyFormatter.formatPaise(net), true)
                }
            }

            Text(
                text = "Daily accounting",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            val dailyDates = (
                accounts.map { it.date } +
                    expenses.filter { !it.isOneTime }.map { it.expenseDate }
                ).distinct().sortedDescending()
            if (dailyDates.isEmpty()) {
                ReportHint("No daily sales or daily expenses recorded for this event yet.")
            } else {
                dailyDates.forEach { date ->
                    val account = accounts.firstOrNull { it.date == date }
                    val dayCash = account?.cashSalesPaise ?: 0L
                    val dayUpi = account?.upiSalesPaise ?: 0L
                    val dayIncome = dayCash + dayUpi
                    val dayExpenseTotal = expenses
                        .filter { !it.isOneTime && it.expenseDate == date }
                        .sumOf { it.amountPaise }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(date, fontWeight = FontWeight.Bold)
                            ReportLine("Cash", MoneyFormatter.formatPaise(dayCash))
                            ReportLine("UPI", MoneyFormatter.formatPaise(dayUpi))
                            ReportLine("Income", MoneyFormatter.formatPaise(dayIncome), true)
                            ReportLine("Daily expenses", MoneyFormatter.formatPaise(dayExpenseTotal))
                            ReportLine(
                                "Daily net",
                                MoneyFormatter.formatPaise(dayIncome - dayExpenseTotal),
                                true
                            )
                            account?.remarks?.takeIf { it.isNotBlank() }?.let {
                                Text(
                                    it,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Expense categories",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (categoryTotals.isEmpty()) {
                ReportHint("No expenses recorded for this event yet.")
            } else {
                categoryTotals.forEach { (category, amount) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(15.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        ReportLine(
                            category,
                            MoneyFormatter.formatPaise(amount),
                            modifier = Modifier.padding(15.dp)
                        )
                    }
                }
            }

            Text(
                text = "Report export",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            ReportHint("Export a PDF report or an Excel workbook for the selected event.")
            Button(
                onClick = {
                    selectedEvent?.let {
                        pdfLauncher.launch("CC Admin - " + it.name + ".pdf")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedEvent != null
            ) {
                Text("Export PDF")
            }
            Button(
                onClick = {
                    selectedEvent?.let {
                        excelLauncher.launch("CC Admin - " + it.name + ".xlsx")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedEvent != null
            ) {
                Text("Export Excel")
            }
            exportMessage?.let { ReportHint(it) }
        }

        Text(
            text = "Backup & recovery",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        ReportHint(
            "Create a ZIP backup containing events, accounting, inventory, shopping data and bill photos. Restoring replaces all current on-device records."
        )
        Button(
            onClick = {
                backupLauncher.launch("cc-admin-backup-" + System.currentTimeMillis() + ".zip")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back up all app data")
        }
        Button(
            onClick = {
                restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Restore from backup")
        }
        backupMessage?.let { ReportHint(it) }
    }

    if (showRestoreConfirmation) {
        AlertDialog(
            onDismissRequest = {
                showRestoreConfirmation = false
                pendingRestoreUri = null
            },
            title = { Text("Replace all app data?") },
            text = {
                Text(
                    "Restoring this backup replaces all events, daily sales, expenses, inventory and shopping lists currently stored on this phone. The backup also contains the bill photos. This action cannot be undone. Create a backup of your current data first if you may need it."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selectedUri = pendingRestoreUri
                        showRestoreConfirmation = false
                        pendingRestoreUri = null
                        if (selectedUri != null) {
                            viewModel.restoreBackup(selectedUri) {
                                backupMessage = it
                            }
                        }
                    }
                ) {
                    Text("Replace local data")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showRestoreConfirmation = false
                        pendingRestoreUri = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}


@Composable
private fun EventComparisonCard(
    event: com.chocochowk.admin.data.EventEntity,
    viewModel: CCAdminViewModel
) {
    val accounts by remember(event.id) {
        viewModel.observeDailyAccounts(event.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())
    val expenses by remember(event.id) {
        viewModel.observeExpenses(event.id)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val income = accounts.sumOf { it.cashSalesPaise + it.upiSalesPaise }
    val expenseTotal = expenses.sumOf { it.amountPaise }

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
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = event.name,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (event.isCompleted) "COMPLETED" else "LIVE",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = event.startDate + " — " + event.endDate,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
            ReportLine("Income", MoneyFormatter.formatPaise(income))
            ReportLine("Expenses", MoneyFormatter.formatPaise(expenseTotal))
            ReportLine(
                "Net result",
                MoneyFormatter.formatPaise(income - expenseTotal),
                true
            )
        }
    }
}

@Composable
private fun ReportLine(
    label: String,
    value: String,
    emphasized: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold)
    }
}

@Composable
private fun ReportHint(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(15.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
