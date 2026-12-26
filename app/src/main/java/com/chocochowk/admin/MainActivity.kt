package com.chocochowk.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.chocochowk.admin.navigation.CCAdminApp
import com.chocochowk.admin.ui.theme.CCAdminTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CCAdminTheme {
                CCAdminApp()
            }
        }
    }
}
