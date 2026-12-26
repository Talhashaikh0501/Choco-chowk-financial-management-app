package com.chocochowk.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.ui.theme.BrandRed
import com.chocochowk.admin.ui.theme.BrandYellow
import java.util.Locale

@Composable
fun DashboardScreen(
    eventCount: Int,
    activeEventCount: Int,
    cashIncomePaise: Long,
    upiIncomePaise: Long,
    expenseTotalPaise: Long,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenShopping: () -> Unit,
    onOpenReports: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val incomeTotalPaise = cashIncomePaise + upiIncomePaise
    val netTotalPaise = incomeTotalPaise - expenseTotalPaise
    val positiveNet = netTotalPaise >= 0L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(15.dp),
                color = colors.primary
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "CC",
                        color = colors.onPrimary,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "CHOCO CHOWK",
                    color = colors.onBackground,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.2.sp,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "C.C. ADMIN  ·  EVENT OPERATIONS",
                    color = colors.onSurfaceVariant,
                    letterSpacing = 0.6.sp,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                    contentDescription = if (isDarkTheme) "Switch to light theme" else "Switch to dark theme",
                    tint = colors.onSurface
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "Business overview",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Your events and finances, all in one place.",
                color = colors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF252520))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    text = "TOTAL NET BALANCE",
                    color = Color(0xFFD4D0C5),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.1.sp,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = MoneyFormatter.formatPaise(netTotalPaise),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.headlineLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FinancialHeroMetric(
                        modifier = Modifier.weight(1f),
                        label = "Total income",
                        amount = MoneyFormatter.formatPaise(incomeTotalPaise)
                    )
                    FinancialHeroMetric(
                        modifier = Modifier.weight(1f),
                        label = "Total expenses",
                        amount = MoneyFormatter.formatPaise(expenseTotalPaise)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (positiveNet) Color(0xFF365B43) else Color(0xFF66372F)
                ) {
                    Text(
                        text = if (positiveNet) "Positive net balance" else "Net loss",
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        val bowlEquivalent = incomeTotalPaise / 10_000.0
        val bowlCountLabel = if (bowlEquivalent % 1.0 == 0.0) {
            String.format(Locale.US, "%,.0f", bowlEquivalent)
        } else {
            String.format(Locale.US, "%,.1f", bowlEquivalent)
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "100",
                            color = colors.onPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "CHOCOLATE BOWLS SOLD",
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        style = MaterialTheme.typography.labelMedium
                    )
                    Text(
                        text = bowlCountLabel,
                        color = colors.onPrimaryContainer,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Estimated bowl equivalents · ₹100 per bowl",
                        color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Event activity",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = eventCount.toString().padStart(2, '0'),
                    label = "Total events",
                    accent = BrandYellow
                )
                SummaryCard(
                    modifier = Modifier.weight(1f),
                    value = activeEventCount.toString().padStart(2, '0'),
                    label = "Active now",
                    accent = BrandRed
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Income breakdown",
                color = colors.onBackground,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surface)
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {
                    DashboardMetric("Cash sales", MoneyFormatter.formatPaise(cashIncomePaise))
                    DashboardMetric("UPI sales", MoneyFormatter.formatPaise(upiIncomePaise))
                    DashboardMetric("Total income", MoneyFormatter.formatPaise(incomeTotalPaise), true)
                    Text(
                        text = "All figures are calculated from saved records across every event.",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(
                text = "Quick actions",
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

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "CHOCO CHOWK  ·  BUSINESS MANAGEMENT",
            color = colors.onSurfaceVariant,
            letterSpacing = 0.8.sp,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun FinancialHeroMetric(
    modifier: Modifier = Modifier,
    label: String,
    amount: String
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = label,
            color = Color(0xFFC2BDB1),
            style = MaterialTheme.typography.labelSmall
        )
        Text(
            text = amount,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun SummaryCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(17.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = value,
                color = accent,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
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
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = amount,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.SemiBold
        )
    }
}
