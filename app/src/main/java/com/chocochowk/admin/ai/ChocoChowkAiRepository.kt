package com.chocochowk.admin.ai

import com.chocochowk.admin.data.CCAdminDatabase
import com.chocochowk.admin.data.MoneyFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDate

class ChocoChowkAiRepository(
    private val database: CCAdminDatabase,
    private val settingsStore: AiSettingsStore
) {
    suspend fun ask(question: String, conversation: List<Pair<String, String>>): String =
        withContext(Dispatchers.IO) {
            val settings = settingsStore.read()
            require(settings.apiKey.isNotBlank()) {
                "Add your Groq API key in Choco Chowk AI settings first."
            }
            require(settings.model.isNotBlank()) { "Enter a Groq model ID in AI settings." }

            val context = buildBusinessContext(question)
            val messages = JSONArray()
                .put(
                    JSONObject()
                        .put("role", "system")
                        .put("content", SYSTEM_PROMPT + "\n\nBUSINESS DATA CONTEXT:\n" + context)
                )

            conversation.takeLast(12).forEach { (role, content) ->
                messages.put(JSONObject().put("role", role).put("content", content))
            }
            messages.put(JSONObject().put("role", "user").put("content", question))

            val payload = JSONObject()
                .put("model", settings.model)
                .put("messages", messages)
                .put("temperature", 0.25)
                .put("max_tokens", 1400)

            val connection = (URL(settings.baseUrl.trimEnd('/') + "/chat/completions")
                .openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Authorization", "Bearer ${settings.apiKey}")
                setRequestProperty("Content-Type", "application/json")
            }

            try {
                connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val responseText = stream.bufferedReader().use { it.readText() }
                val response = JSONObject(responseText)
                if (status !in 200..299) {
                    val message = response.optJSONObject("error")?.optString("message")
                    error(message?.takeIf { it.isNotBlank() } ?: "Groq request failed (HTTP $status). Check your API settings.")
                }
                response.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .optString("content")
                    .takeIf { it.isNotBlank() }
                    ?: "The AI returned an empty response."
            } finally {
                connection.disconnect()
            }
        }

    suspend fun testConnection(): String = ask(
        "Reply with exactly: Choco Chowk AI connection successful.",
        emptyList()
    )

    private suspend fun buildBusinessContext(question: String): String {
        val events = database.eventDao().getAll()
        val accounts = database.dailyAccountDao().getAll()
        val expenses = database.expenseDao().getAll()
        val inventory = database.inventoryDao().getAll()
        val shoppingLists = database.shoppingDao().getAllLists()
        val shoppingItems = database.shoppingDao().getAllItems()

        val totalCash = accounts.sumOf { it.cashSalesPaise }
        val totalUpi = accounts.sumOf { it.upiSalesPaise }
        val totalExpenses = expenses.sumOf { it.amountPaise }
        val totalIncome = totalCash + totalUpi
        val net = totalIncome - totalExpenses

        val documents = mutableListOf<String>()
        events.forEach { event ->
            documents += "EVENT | ${event.name} | venue=${event.venue} | dates=${event.startDate} to ${event.endDate} | status=${if (event.isCompleted) "completed" else "active"} | description=${event.description}"
        }
        accounts.forEach { account ->
            val eventName = events.firstOrNull { it.id == account.eventId }?.name ?: "Unknown event"
            documents += "DAILY SALES | date=${account.date} | event=$eventName | cash=${MoneyFormatter.formatPaise(account.cashSalesPaise)} | UPI=${MoneyFormatter.formatPaise(account.upiSalesPaise)} | remarks=${account.remarks}"
        }
        expenses.forEach { expense ->
            val eventName = events.firstOrNull { it.id == expense.eventId }?.name ?: "Unknown event"
            documents += "EXPENSE | date=${expense.expenseDate} | event=$eventName | title=${expense.title} | category=${expense.category} | amount=${MoneyFormatter.formatPaise(expense.amountPaise)} | oneTime=${expense.isOneTime} | notes=${expense.notes}"
        }
        inventory.forEach { item ->
            documents += "INVENTORY | ${item.name} | category=${item.category} | unit=${item.unit} | current price=${MoneyFormatter.formatPaise(item.currentPricePaise)} | supplier=${item.shopName} | notes=${item.notes}"
        }
        shoppingLists.forEach { list ->
            val eventName = events.firstOrNull { it.id == list.eventId }?.name ?: "Unknown event"
            val items = shoppingItems.filter { it.shoppingListId == list.id }
            documents += "SHOPPING LIST | event=$eventName | date=${list.intendedDate} | items=" +
                items.joinToString("; ") { "${it.itemName} qty ${it.quantity}, purchased=${it.isPurchased}, actual=${it.actualPricePaise?.let(MoneyFormatter::formatPaise) ?: "not recorded"}" }
        }

        val keywords = question.lowercase()
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length > 2 }
            .toSet()
        val ranked = documents.map { document ->
            val lower = document.lowercase()
            val score = keywords.count { it in lower }
            document to score
        }.sortedByDescending { it.second }.take(16).filter { it.second > 0 }
        val retrieved = if (ranked.isEmpty()) {
            documents.takeLast(12)
        } else {
            ranked.map { it.first }
        }

        return buildString {
            appendLine("Current date: ${LocalDate.now()}")
            appendLine("This is a local read-only snapshot from the app database.")
            appendLine("Overall recorded totals (all saved events):")
            appendLine("Events: ${events.size} (${events.count { !it.isCompleted }} active, ${events.count { it.isCompleted }} completed)")
            appendLine("Cash sales: ${MoneyFormatter.formatPaise(totalCash)}")
            appendLine("UPI sales: ${MoneyFormatter.formatPaise(totalUpi)}")
            appendLine("Total recorded sales: ${MoneyFormatter.formatPaise(totalIncome)}")
            appendLine("Recorded expenses: ${MoneyFormatter.formatPaise(totalExpenses)}")
            appendLine("Net recorded balance (sales minus expenses): ${MoneyFormatter.formatPaise(net)}")
            appendLine()
            appendLine("CALCULATED TOTALS BY EVENT (exact sums of saved records):")
            events.forEach { event ->
                val eventAccounts = accounts.filter { it.eventId == event.id }
                val eventExpenses = expenses.filter { it.eventId == event.id }
                val eventCash = eventAccounts.sumOf { it.cashSalesPaise }
                val eventUpi = eventAccounts.sumOf { it.upiSalesPaise }
                val eventSales = eventCash + eventUpi
                val eventCost = eventExpenses.sumOf { it.amountPaise }
                appendLine("${event.name}: cash=${MoneyFormatter.formatPaise(eventCash)}, UPI=${MoneyFormatter.formatPaise(eventUpi)}, sales=${MoneyFormatter.formatPaise(eventSales)}, expenses=${MoneyFormatter.formatPaise(eventCost)}, net recorded balance=${MoneyFormatter.formatPaise(eventSales - eventCost)}; sales entries=${eventAccounts.size}, expense records=${eventExpenses.size}")
            }
            if (question.contains("expense", ignoreCase = true) || question.contains("spent", ignoreCase = true) || question.contains("cost", ignoreCase = true)) {
                appendLine("EXPENSE TOTALS BY CATEGORY (all saved events):")
                expenses.groupBy { it.category.ifBlank { "Uncategorised" } }
                    .mapValues { (_, rows) -> rows.sumOf { it.amountPaise } }
                    .toList().sortedByDescending { it.second }
                    .forEach { (category, amount) -> appendLine("$category: ${MoneyFormatter.formatPaise(amount)}") }
            }
            if (question.contains("bowl", ignoreCase = true) || question.contains("quantity sold", ignoreCase = true)) {
                appendLine("QUANTITY LIMITATION: Sales records store cash and UPI amounts, not bowls or units sold. Never estimate quantities from revenue.")
            }
            appendLine("Inventory items: ${inventory.size}; shopping lists: ${shoppingLists.size}")
            appendLine()
            appendLine("Relevant retrieved records (keyword-based local retrieval; not vector embeddings):")
            retrieved.forEach { appendLine("- $it") }
            if (retrieved.isEmpty()) appendLine("- No matching detailed records were found.")
            appendLine()
            appendLine("Data coverage: ${documents.size} local record summaries were available; ${retrieved.size} were included as relevant context.")
        }
    }

    companion object {
        private const val SYSTEM_PROMPT = """
You are Choco Chowk AI, the private business intelligence assistant inside the C.C. Admin Android app.
Be analytical, clear, practical and honest. Use Indian rupees (INR).
Use only the supplied business data for claims about this business. Never invent sales, expenses, quantities, dates or profit.
The app stores money in paise; all amounts in the supplied context are already formatted as rupees.
Net recorded balance means recorded sales minus recorded expenses; do not call it audited profit.
If a question requires a calculation, show the formula and calculate from the provided values. If required records are missing, say so.
Distinguish actual historical figures from estimates and forecasts. State limitations clearly.
You are read-only: never claim to have added, edited or deleted an app record. You may suggest an action for the owner to perform.
When comparing periods, verify the date coverage in the supplied records. Do not assume missing days had zero sales.
FORMAT EVERY RESPONSE CONSISTENTLY.
Use these plain-text sections for business analysis, in this order, omitting only genuinely irrelevant sections:
TITLE: short, clear title
SUMMARY: direct answer in 1-3 sentences
KEY FIGURES: relevant amounts, dates, counts and calculations, with formulas when useful
ANALYSIS: explain what the figures mean in short, clearly separated points
RECOMMENDED ACTION: practical next steps when useful
DATA LIMITATIONS: missing records or uncertainty when applicable
For simple questions, use TITLE and SUMMARY, then only relevant extra sections.
Use readable spacing and short paragraphs. Use • for bullets. Do not use Markdown markers such as **, __, # or backticks. Never start headings with asterisks or produce malformed formatting.
Do not invent figures to fill sections. Use Indian rupees (₹). Do not expose API keys or private settings.
"""
    }
}
