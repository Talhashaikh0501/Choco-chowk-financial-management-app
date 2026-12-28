package com.chocochowk.admin.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.chocochowk.admin.ai.AiSettings
import com.chocochowk.admin.ai.AiSettingsStore
import com.chocochowk.admin.ai.ChocoChowkAiRepository
import com.chocochowk.admin.data.CCAdminDatabase

class ChocoChowkAiViewModel(application: Application) : AndroidViewModel(application) {
    private val settingsStore = AiSettingsStore(application)
    private val repository = ChocoChowkAiRepository(
        CCAdminDatabase.getInstance(application),
        settingsStore
    )

    fun getSettings(): AiSettings = settingsStore.read()

    fun saveSettings(settings: AiSettings) = settingsStore.save(settings)

    suspend fun ask(
        question: String,
        conversation: List<Pair<String, String>>
    ): String = repository.ask(question, conversation)

    suspend fun testConnection(): String = repository.testConnection()
}
