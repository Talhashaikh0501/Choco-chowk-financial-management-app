package com.chocochowk.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.chocochowk.admin.navigation.CCAdminApp
import com.chocochowk.admin.ui.CCAdminViewModel
import com.chocochowk.admin.ui.ChocoChowkAiViewModel
import com.chocochowk.admin.ui.theme.CCAdminTheme

class MainActivity : ComponentActivity() {
    private val adminViewModel: CCAdminViewModel by viewModels()
    private val aiViewModel: ChocoChowkAiViewModel by viewModels()
    private var isDarkTheme by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val preferences = getSharedPreferences("cc_admin_preferences", MODE_PRIVATE)
        isDarkTheme = preferences.getBoolean("dark_theme_enabled", false)

        setContent {
            CCAdminTheme(darkTheme = isDarkTheme) {
                CCAdminApp(
                    viewModel = adminViewModel,
                    aiViewModel = aiViewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        isDarkTheme = !isDarkTheme
                        preferences.edit()
                            .putBoolean("dark_theme_enabled", isDarkTheme)
                            .apply()
                    }
                )
            }
        }
    }
}
