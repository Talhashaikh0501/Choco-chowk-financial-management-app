package com.chocochowk.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chocochowk.admin.ui.theme.BrandRed

@Composable
fun EventsScreen() {
    ModulePage(
        title = "Events",
        subtitle = "Manage each food expo and keep its accounts separate.",
        icon = Icons.Outlined.EventNote,
        phase = "EVENT CREATION · PHASE 5",
        description = "Create an event, record daily cash and UPI sales, add expenses, and review completed events.",
        sections = listOf(
            "Live events" to "Your running events and their daily activity will appear here.",
            "Completed events" to "Finished events will remain available for review and editing."
        )
    )
}

@Composable
fun InventoryScreen() {
    ModulePage(
        title = "Inventory",
        subtitle = "Keep your products, supplies and supplier details together.",
        icon = Icons.Outlined.Inventory2,
        phase = "INVENTORY · PHASE 8",
        description = "Build a reusable catalogue of ingredients, packaging, units, prices, shops and supplier contacts.",
        sections = listOf(
            "Item catalogue" to "Your saved items and latest known prices will appear here.",
            "Supplier details" to "Shop locations, supplier contacts and notes will be stored with each item."
        )
    )
}

@Composable
fun ShoppingScreen() {
    ModulePage(
        title = "Shopping lists",
        subtitle = "Plan purchases for the next event day.",
        icon = Icons.Outlined.ShoppingCart,
        phase = "SHOPPING LISTS · PHASE 7",
        description = "Prepare tomorrow's shopping list, estimate costs, mark purchases and record actual prices without double-counting expenses.",
        sections = listOf(
            "Planned purchases" to "Items and estimated costs will be shown separately from actual spending.",
            "Purchase history" to "Purchased items and their linked event expenses will remain traceable."
        )
    )
}

@Composable
fun ReportsScreen() {
    ModulePage(
        title = "Reports",
        subtitle = "Understand how each event performs.",
        icon = Icons.Outlined.Assessment,
        phase = "REPORTS & EXPORTS · PHASE 11",
        description = "Review income, expenses, cash versus UPI, category spending and event-wise profit or loss.",
        sections = listOf(
            "Financial history" to "Daily and event-level summaries will be generated from saved accounting records.",
            "Export reports" to "PDF and Excel exports will be added with the reporting module."
        )
    )
}

@Composable
private fun ModulePage(
    title: String,
    subtitle: String,
    icon: ImageVector,
    phase: String,
    description: String,
    sections: List<Pair<String, String>>
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = colors.secondaryContainer)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.padding(15.dp).size(30.dp),
                    tint = BrandRed
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    color = colors.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = phase,
                    color = BrandRed,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = description,
                    color = colors.onPrimaryContainer,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Text(
            text = "What belongs here",
            color = colors.onBackground,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )

        sections.forEach { (heading, body) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = heading,
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = body,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "This workspace is a navigation and design foundation. No records are being stored on this screen yet.",
            color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
