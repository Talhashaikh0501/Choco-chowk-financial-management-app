package com.chocochowk.admin.ai

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AiSavedMessage(
    val role: String,
    val content: String
)

class AiConversationMemoryStore(context: Context) {
    private val preferences = context.applicationContext
        .getSharedPreferences("choco_chowk_ai_memory", Context.MODE_PRIVATE)

    @Synchronized
    fun loadConversation(): List<AiSavedMessage> {
        val raw = preferences.getString(KEY_CONVERSATION, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val role = item.optString("role")
                    val content = item.optString("content")
                    if ((role == "user" || role == "assistant") && content.isNotBlank()) {
                        add(AiSavedMessage(role, content))
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun saveConversation(messages: List<AiSavedMessage>) {
        val array = JSONArray()
        messages.takeLast(MAX_MESSAGES).forEach { message ->
            array.put(JSONObject().put("role", message.role).put("content", message.content))
        }
        preferences.edit().putString(KEY_CONVERSATION, array.toString()).apply()
    }

    @Synchronized
    fun loadFacts(): List<String> {
        val raw = preferences.getString(KEY_FACTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val fact = array.optString(index).trim()
                    if (fact.isNotBlank()) add(fact)
                }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun learnFromUserMessage(message: String) {
        val normalized = message.trim()
        val lower = normalized.lowercase()
        val explicitMemoryPhrases = listOf(
            "remember that", "remember this", "don't forget", "do not forget",
            "from now on", "always ", "our usual ", "we usually ", "i prefer ",
            "our business "
        )
        if (explicitMemoryPhrases.none { lower.contains(it) }) return

        val fact = normalized
            .removePrefix("Remember that").removePrefix("remember that")
            .removePrefix("Remember this").removePrefix("remember this")
            .trim()
            .take(MAX_FACT_LENGTH)
        if (fact.length < 5) return

        val facts = loadFacts().toMutableList()
        if (facts.none { it.equals(fact, ignoreCase = true) }) {
            facts.add(fact)
            preferences.edit().putString(
                KEY_FACTS,
                JSONArray(facts.takeLast(MAX_FACTS)).toString()
            ).apply()
        }
    }

    @Synchronized
    fun clearMemory() {
        preferences.edit().remove(KEY_CONVERSATION).remove(KEY_FACTS).apply()
    }

    companion object {
        private const val KEY_CONVERSATION = "saved_conversation"
        private const val KEY_FACTS = "learned_facts"
        private const val MAX_MESSAGES = 100
        private const val MAX_FACTS = 40
        private const val MAX_FACT_LENGTH = 300
    }
}
