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
    private val settingsStore: AiSettingsStore,
    private val memoryStore: AiConversationMemoryStore
) {
    suspend fun ask(question: String, conversation: List<Pair<String, String>>): String =
        withContext(Dispatchers.IO) {
            val settings = settingsStore.read()
            require(settings.apiKey.isNotBlank()) {
                "Add your Groq API key in Choco Chowk AI settings first."
            }
            require(settings.model.isNotBlank()) { "Enter a Groq model ID in AI settings." }

            val learnedFacts = memoryStore.loadFacts()
            val context = buildBusinessContext(question, conversation, learnedFacts)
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
                .put("temperature", 0.15)
                .put("max_tokens", 900)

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

    private suspend fun buildBusinessContext(
        question: String,
        conversation: List<Pair<String, String>>,
        learnedFacts: List<String>
    ): String {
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

        val retrievalQuestion = (conversation.asReversed().filter { it.first == "user" }.take(4).asReversed().map { it.second } + question).joinToString(" ")
        val keywords = retrievalQuestion.lowercase()
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length > 2 }
            .toSet()
        val ranked = documents.map { document ->
            val lower = document.lowercase()
            val score = keywords.count { it in lower }
            document to score
        }.sortedByDescending { it.second }.take(16).filter { it.second > 0 }
        val retrieved = if (ranked.isEmpty()) {
            documents.take(12)
        } else {
            ranked.map { it.first }
        }

        val olderConversation = conversation.dropLast(12)
        val questionTerms = question.lowercase()
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length > 2 }
            .toSet()
        val relevantPastMessages = olderConversation.mapIndexed { index, message ->
            val score = questionTerms.count { it in message.second.lowercase() }
            Triple(index, message, score)
        }.filter { it.third > 0 }
            .sortedByDescending { it.third }
            .take(6)
            .sortedBy { it.first }
            .map { it.second }

        return buildString {
            appendLine("Current date: ${LocalDate.now()}")
            appendLine("This is a local read-only snapshot from the app database.")
            appendLine("PERSISTENT USER-PROVIDED MEMORY (preferences and context, not proof of financial transactions):")
            if (learnedFacts.isEmpty()) appendLine("- No saved long-term preferences yet.")
            learnedFacts.forEach { appendLine("- $it") }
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
            appendLine("RELEVANT OLDER CONVERSATION MEMORY (for recalling prior context; current database records remain authoritative):")
            if (relevantPastMessages.isEmpty()) appendLine("- No older conversation matched this question.")
            relevantPastMessages.forEach { appendLine("- ${it.first}: ${it.second.take(500)}") }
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
You are Choco Chowk AI, the business assistant inside the C.C. Admin Android app.
Understand the exact question and answer it using only the supplied local business data.

ANSWER STYLE:
- Answer directly first. Usually use 1-4 short sentences or at most 4 bullets.
- Do not add background lessons, generic advice, introductions, repeated conclusions or unrelated information.
- Do not force report headings onto simple questions. Expand only when the user asks for analysis, comparison or a report.
- If the user asks for one number, give that number with its label and only essential context.
- Recommend an action only when asked or when the data reveals a clear, useful action.

UNDERSTANDING:
- Interpret everyday wording naturally. "Earned", "made" and "sales" mean recorded sales unless the user clearly asks for profit.
- Distinguish sales, expenses and net recorded balance. Net recorded balance = recorded sales minus saved expenses; never call it audited profit.
- Resolve follow-up questions using recent and relevant older conversation context. Keep the same event or subject unless the current question changes it.
- Use persistent user-provided memory as preferences/context, but never treat it as proof of a transaction or override current database records.
- For event comparisons, compare the requested metric using supplied records. Do not confuse highest sales with highest net balance.
- For expense questions, use matching expense records and category totals when provided.
- For cash or UPI questions, use exact calculated totals supplied in context.

ACCURACY:
- Use only supplied business data. Never invent figures, quantities, dates, records or explanations.
- If a requested date range or detail is unavailable, say so. Never substitute all-time totals for a requested period without clearly saying so.
- Missing records do not mean zero. Do not assume unrecorded days had no sales or expenses.
- The current sales data stores cash and UPI amounts, not bowls or units sold. If asked how many bowls/units were sold, explain briefly that this quantity is not recorded. Never infer quantity from revenue.
- Shopping-list quantities are purchasing quantities, not sales quantities.
- Inventory prices and shopping estimates are not necessarily actual spending. Use saved expense amounts for expense totals.
- You are read-only. Never claim to have changed app records.
- Use Indian rupees (₹). Never expose API keys or private settings.

OUTPUT:
- Plain, clean, copyable text.
- Use short bullets only when listing multiple figures.
- No Markdown heading markers, bold markers, code fences or decorative filler.
"""
    }
}
