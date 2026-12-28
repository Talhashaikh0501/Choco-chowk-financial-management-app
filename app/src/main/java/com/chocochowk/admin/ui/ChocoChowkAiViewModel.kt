package com.chocochowk.admin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.chocochowk.admin.ai.AiSettings
import com.chocochowk.admin.ai.AiSettingsStore
import com.chocochowk.admin.ai.AiConversationMemoryStore
import com.chocochowk.admin.ai.AiSavedMessage
import com.chocochowk.admin.ai.ChocoChowkAiRepository
import com.chocochowk.admin.data.CCAdminDatabase

class ChocoChowkAiViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsStore = AiSettingsStore(application)
    private val memoryStore = AiConversationMemoryStore(application)
    private val repository = ChocoChowkAiRepository(
        CCAdminDatabase.getInstance(application),
        settingsStore,
        memoryStore
    )

    fun getSettings(): AiSettings = settingsStore.read()

    fun saveSettings(settings: AiSettings) = settingsStore.save(settings)

    fun loadConversation(): List<AiSavedMessage> = memoryStore.loadConversation()

    fun saveConversation(messages: List<AiSavedMessage>) = memoryStore.saveConversation(messages)

    fun loadLearnedFacts(): List<String> = memoryStore.loadFacts()

    fun learnFromUserMessage(message: String) = memoryStore.learnFromUserMessage(message)

    fun clearAiMemory() = memoryStore.clearMemory()

    suspend fun ask(
        question: String,
        conversation: List<Pair<String, String>>
    ): String = repository.ask(question, conversation)

    suspend fun testConnection(): String = repository.testConnection()
}
