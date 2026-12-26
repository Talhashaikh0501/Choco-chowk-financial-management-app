package com.chocochowk.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chocochowk.admin.ui.theme.CCAdminTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CCAdminTheme {
                AdminHomeScreen()
            }
        }
    }
}

@Composable
private fun AdminHomeScreen() {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(shape = CircleShape, color = colors.primary) {
                    Text(
                        text = "CC",
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                        color = colors.onPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "CHOCO CHOWK",
                        color = colors.onBackground,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = "EVENT MANAGEMENT",
                        color = colors.onSurfaceVariant,
                        letterSpacing = 1.5.sp,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "C.C. Admin",
                    color = colors.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    text = "Your event business, clearly in control.",
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.titleLarge
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = colors.primaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ONE WORKSPACE FOR EVERY EVENT",
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Keep sales, expenses and profit organized event by event.",
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "A focused workspace for the numbers behind your business.",
                        color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = colors.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "PROJECT FOUNDATION",
                        color = colors.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = "Phase 1 app shell",
                        color = colors.onSecondaryContainer,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "The Android foundation is in place. Event records, daily accounting, inventory, shopping lists, bill photos and reports will be added in the upcoming phases.",
                        color = colors.onSecondaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "MADE FOR CHOCO CHOWK",
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
