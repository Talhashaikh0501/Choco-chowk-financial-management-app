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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.ui.theme.BrandRed
import com.chocochowk.admin.ui.theme.Ink
import com.chocochowk.admin.ui.theme.MutedInk
import com.chocochowk.admin.ui.theme.PureWhite

@Composable
fun DashboardScreen(
    eventCount: Int,
    activeEventCount: Int,
    cashIncomePaise: Long,
    upiIncomePaise: Long,
    expenseTotalPaise: Long,
    onOpenEvents: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenShopping: () -> Unit,
    onOpenReports: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val incomeTotalPaise = cashIncomePaise + upiIncomePaise
    val netTotalPaise = incomeTotalPaise - expenseTotalPaise

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(16.dp),
                color = colors.primary
            ) {
                BoxCenter {
                    Text(
                        text = "CC",
                        color = Ink,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CHOCO CHOWK",
                    color = Ink,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "EVENT OPERATIONS",
                    color = MutedInk,
                    letterSpacing = 1.3.sp,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = colors.surfaceVariant
            ) {
                Text(
                    text = "ON-DEVICE DATA",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = MutedInk,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(
                text = "Your business overview",
                color = colors.onBackground,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "A clear view of every Choco Chowk event.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = "EVENTS AT A GLANCE",
                    color = BrandRed,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = eventCount.toString() + " events recorded",
                    color = Ink,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = activeEventCount.toString() + " currently active",
                    color = Ink.copy(alpha = 0.76f),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Financial snapshot",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    DashboardMetric("Cash sales", MoneyFormatter.formatPaise(cashIncomePaise))
                    DashboardMetric("UPI sales", MoneyFormatter.formatPaise(upiIncomePaise))
                    DashboardMetric("Total income", MoneyFormatter.formatPaise(incomeTotalPaise), true)
                    DashboardMetric("Total expenses", MoneyFormatter.formatPaise(expenseTotalPaise))
                    DashboardMetric("Net profit / loss", MoneyFormatter.formatPaise(netTotalPaise), true)
                    Text(
                        text = "Totals include all events and are calculated from saved records.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Your workspace",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (eventCount == 0) "READY FOR YOUR FIRST EVENT" else "YOUR EVENT RECORDS",
                        color = BrandRed,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = if (eventCount == 0) "Start by creating an event." else "Your saved events stay on this phone.",
                        color = colors.onSurface,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Open an event to record daily cash and UPI sales, expenses and its net result.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Quick access",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Events",
                    subtitle = "Create and track",
                    icon = Icons.Outlined.EventNote,
                    onClick = onOpenEvents
                )
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Inventory",
                    subtitle = "Items and suppliers",
                    icon = Icons.Outlined.Inventory2,
                    onClick = onOpenInventory
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Shopping",
                    subtitle = "Purchase planning",
                    icon = Icons.Outlined.ShoppingCart,
                    onClick = onOpenShopping
                )
                QuickAccessCard(
                    modifier = Modifier.weight(1f),
                    title = "Reports",
                    subtitle = "Financial history",
                    icon = Icons.Outlined.Assessment,
                    onClick = onOpenReports
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "C.C. ADMIN  •  CHOCO CHOWK",
            color = MutedInk,
            letterSpacing = 1.1.sp,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun BoxCenter(content: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun QuickAccessCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = BrandRed,
                modifier = Modifier.size(25.dp)
            )
            Text(
                text = title,
                color = Ink,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                color = MutedInk,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun DashboardMetric(
    label: String,
    amount: String,
    emphasized: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal)
        Text(amount, fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold)
    }
}
