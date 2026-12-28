package com.chocochowk.admin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.chocochowk.admin.ai.AiSettings
import com.chocochowk.admin.ai.AiSavedMessage
import com.chocochowk.admin.ui.ChocoChowkAiViewModel
import kotlinx.coroutines.launch

private data class ChatMessage(val role: String, val content: String)

@Composable
fun ChocoChowkAiScreen(viewModel: ChocoChowkAiViewModel) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val messages = remember {
        mutableStateListOf<ChatMessage>().apply {
            val saved = viewModel.loadConversation()
            if (saved.isNotEmpty()) {
                addAll(saved.map { ChatMessage(it.role, it.content) })
            } else {
                add(
                    ChatMessage(
                        "assistant",
                        "I'm Choco Chowk AI. I can analyse the sales, expenses, events, inventory and shopping records saved on this phone. Ask me a business question to get started."
                    )
                )
            }
        }
    }
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSettings by remember { mutableStateOf(false) }
    var showMemory by remember { mutableStateOf(false) }
    var learnedFacts by remember { mutableStateOf(viewModel.loadLearnedFacts()) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = colors.primaryContainer,
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    Icons.Outlined.AutoAwesome,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.padding(11.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f).padding(start = 11.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text("Choco Chowk AI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Business intelligence · Read-only", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
            }
            TextButton(onClick = { learnedFacts = viewModel.loadLearnedFacts(); showMemory = true }) {
                Text("Memory")
            }
            IconButton(onClick = { showSettings = true }) {
                Icon(Icons.Outlined.Settings, contentDescription = "AI settings")
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = colors.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                "Your saved chat history and preferences stay on this phone. Your question, relevant chat context, saved preferences and selected business records are sent to Groq to generate each response.",
                modifier = Modifier.padding(12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(messages) { _, message ->
                val isUser = message.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        color = if (isUser) colors.primaryContainer else colors.surface,
                        shape = RoundedCornerShape(
                            topStart = 17.dp,
                            topEnd = 17.dp,
                            bottomEnd = if (isUser) 4.dp else 17.dp,
                            bottomStart = if (isUser) 17.dp else 4.dp
                        ),
                        tonalElevation = if (isUser) 0.dp else 1.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(0.88f).padding(13.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                if (isUser) message.content else formatAiResponse(message.content),
                                color = if (isUser) colors.onPrimaryContainer else colors.onSurface,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (!isUser) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            clipboardManager.setText(AnnotatedString(formatAiResponse(message.content)))
                                            Toast.makeText(context, "Response copied", Toast.LENGTH_SHORT).show()
                                        }
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = null)
                                        Text("Copy")
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (isLoading) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        CircularProgressIndicator(modifier = Modifier.height(20.dp), strokeWidth = 2.dp)
                        Text("Analysing your business records…", color = colors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        error?.let {
            Text(it, color = colors.error, style = MaterialTheme.typography.bodySmall)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Ask about sales, expenses…") },
                maxLines = 4,
                enabled = !isLoading
            )
            IconButton(
                onClick = {
                    val question = input.trim()
                    if (question.isNotEmpty() && !isLoading) {
                        input = ""
                        error = null
                        messages.add(ChatMessage("user", question))
                        viewModel.learnFromUserMessage(question)
                        learnedFacts = viewModel.loadLearnedFacts()
                        viewModel.saveConversation(messages.map { AiSavedMessage(it.role, it.content) })
                        isLoading = true
                        scope.launch {
                            runCatching {
                                val history = messages.dropLast(1)
                                    .map { it.role to it.content }
                                viewModel.ask(question, history)
                            }.onSuccess {
                                messages.add(ChatMessage("assistant", it))
                                viewModel.saveConversation(messages.map { message -> AiSavedMessage(message.role, message.content) })
                            }.onFailure {
                                error = it.message ?: "Unable to contact Groq. Check your connection and AI settings."
                            }
                            isLoading = false
                        }
                    }
                },
                enabled = input.isNotBlank() && !isLoading
            ) {
                Icon(Icons.Outlined.Send, contentDescription = "Send message", tint = colors.primary)
            }
        }
    }

    if (showMemory) {
        AlertDialog(
            onDismissRequest = { showMemory = false },
            title = { Text("Choco Chowk AI memory") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Conversation history and explicitly stated preferences are saved on this phone and used in future chats.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text("Saved preferences", fontWeight = FontWeight.SemiBold)
                    if (learnedFacts.isEmpty()) {
                        Text("No saved preferences yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        learnedFacts.forEach { fact ->
                            Text("• $fact", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Text(
                        "Preferences are saved when you say phrases such as “remember that”, “from now on”, “I prefer” or “we usually”.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAiMemory()
                    messages.clear()
                    messages.add(ChatMessage("assistant", "Memory cleared. We can start fresh."))
                    learnedFacts = emptyList()
                    showMemory = false
                }) { Text("Clear all memory") }
            },
            dismissButton = {
                TextButton(onClick = { showMemory = false }) { Text("Close") }
            }
        )
    }

    if (showSettings) {
        AiSettingsDialog(
            initial = viewModel.getSettings(),
            onDismiss = { showSettings = false },
            onSave = { viewModel.saveSettings(it) },
            onTest = { viewModel.testConnection() }
        )
    }
}

@Composable
private fun AiSettingsDialog(
    initial: AiSettings,
    onDismiss: () -> Unit,
    onSave: (AiSettings) -> Unit,
    onTest: suspend () -> String
) {
    val scope = rememberCoroutineScope()
    var apiKey by remember { mutableStateOf(initial.apiKey) }
    var model by remember { mutableStateOf(initial.model) }
    var baseUrl by remember { mutableStateOf(initial.baseUrl) }
    var testing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Groq API settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Your API key is encrypted with Android Keystore and saved on this phone.", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("Groq API key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model ID") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("API base URL") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                status?.let { Text(it, color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.bodySmall) }
                Text("Default endpoint: https://api.groq.com/openai/v1", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                TextButton(
                    enabled = !testing && apiKey.isNotBlank() && model.isNotBlank() && baseUrl.startsWith("https://"),
                    onClick = {
                        testing = true
                        status = "Testing connection…"
                        onSave(AiSettings(apiKey, model, baseUrl))
                        scope.launch {
                            runCatching { onTest() }
                                .onSuccess { status = "Connection successful." }
                                .onFailure { status = it.message ?: "Connection failed." }
                            testing = false
                        }
                    }
                ) { Text(if (testing) "Testing…" else "Test connection") }
                Button(
                    onClick = {
                        onSave(AiSettings(apiKey, model, baseUrl))
                        onDismiss()
                    },
                    enabled = apiKey.isNotBlank() && model.isNotBlank() && baseUrl.startsWith("https://")
                ) { Text("Save") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatAiResponse(response: String): String {
    return response
        .replace("\r\n", "\n")
        .lines()
        .map { originalLine ->
            var line = originalLine.trim()
            line = line.replace(Regex("^#{1,6}\\s*"), "")
            line = line.replace(Regex("^\\*{1,3}\\s*"), "")
            line = line.replace(Regex("^[-*]\\s+"), "• ")
            line = line.replace("**", "").replace("__", "").replace("`", "")
            line = line.replace("*", "")
            line = line.trim().trimEnd('-', ' ')
            line
        }
        .joinToString("\n")
        .replace(Regex("\n{3,}"), "\n\n")
        .trim()
}
