package com.chocochowk.admin.ui.screens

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
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
        Text(
            text = "Financial reports",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "Summaries are calculated from saved local accounting records.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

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
            if (accounts.isEmpty()) {
                ReportHint("No daily sales records for this event yet.")
            } else {
                accounts.forEach { account ->
                    val dayExpenses = expenses.filter {
                        !it.isOneTime && it.expenseDate == account.date
                    }
                    val dayExpenseTotal = dayExpenses.sumOf { it.amountPaise }
                    val dayIncome = account.cashSalesPaise + account.upiSalesPaise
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
                            Text(account.date, fontWeight = FontWeight.Bold)
                            ReportLine("Cash", MoneyFormatter.formatPaise(account.cashSalesPaise))
                            ReportLine("UPI", MoneyFormatter.formatPaise(account.upiSalesPaise))
                            ReportLine("Income", MoneyFormatter.formatPaise(dayIncome), true)
                            ReportLine("Daily expenses", MoneyFormatter.formatPaise(dayExpenseTotal))
                            ReportLine(
                                "Daily net",
                                MoneyFormatter.formatPaise(dayIncome - dayExpenseTotal),
                                true
                            )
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
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}
