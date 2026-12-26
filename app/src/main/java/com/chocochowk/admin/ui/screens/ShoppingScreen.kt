package com.chocochowk.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.data.ShoppingItemEntity
import com.chocochowk.admin.ui.CCAdminViewModel
import java.time.LocalDate

@Composable
fun ShoppingScreen(viewModel: CCAdminViewModel) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val inventoryItems by viewModel.inventoryItems.collectAsStateWithLifecycle()
    var selectedEventId by remember { mutableStateOf<String?>(null) }
    var listDate by remember { mutableStateOf(LocalDate.now().toString()) }
    var selectedListId by remember { mutableStateOf<String?>(null) }
    var listMessage by remember { mutableStateOf<String?>(null) }
    var itemName by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var estimate by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var itemMessage by remember { mutableStateOf<String?>(null) }
    var editingShoppingItemId by remember { mutableStateOf<String?>(null) }
    var inventoryMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(events) {
        if (selectedEventId == null || events.none { it.id == selectedEventId }) {
            selectedEventId = events.firstOrNull()?.id
            selectedListId = null
        }
    }

    val selectedEvent = events.firstOrNull { it.id == selectedEventId }
    val shoppingItems by remember(selectedListId) {
        viewModel.observeShoppingItems(selectedListId.orEmpty())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val estimateTotal = shoppingItems.sumOf { it.estimatedPricePaise }
    val actualTotal = shoppingItems.filter { it.isPurchased }.sumOf { it.actualPricePaise ?: 0L }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeading(
            eyebrow = "PURCHASE PLANNING",
            title = "Shopping lists",
            subtitle = "Plan what to buy and record each completed purchase as an event expense."
        )

        SectionTitle("Choose event")
        if (events.isEmpty()) {
            Text(
                "Create an event first in the Events tab.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                events.forEach { event ->
                    AssistChip(
                        onClick = {
                            selectedEventId = event.id
                            selectedListId = null
                            listMessage = null
                        },
                        label = {
                            Text(
                                event.name + if (event.isCompleted) " · Completed" else " · Live"
                            )
                        }
                    )
                }
            }
        }

        if (selectedEvent != null) {
            OutlinedTextField(
                value = listDate,
                onValueChange = { listDate = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("List intended date (yyyy-MM-dd)") },
                singleLine = true
            )
            Button(
                onClick = {
                    viewModel.createOrOpenShoppingList(
                        selectedEvent.id,
                        listDate,
                        ""
                    ) { listId, error ->
                        if (error == null && listId != null) {
                            selectedListId = listId
                            listMessage = "Shopping list opened."
                        } else {
                            listMessage = error
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create / open list")
            }
            listMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }

        if (selectedListId != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(17.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text("SHOPPING ESTIMATE VS ACTUAL", fontWeight = FontWeight.Bold)
                    ShoppingTotalLine("Estimated list", MoneyFormatter.formatPaise(estimateTotal))
                    ShoppingTotalLine("Actual purchased", MoneyFormatter.formatPaise(actualTotal))
                    Text(
                        text = "Estimates are not expenses. Only marking an item purchased records its actual price as an event expense.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text("Add item", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Item name") },
                singleLine = true
            )
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Quantity / unit") },
                singleLine = true
            )
            OutlinedTextField(
                value = estimate,
                onValueChange = { estimate = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Estimated total price (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Shop / location") },
                singleLine = true
            )
            Button(
                onClick = {
                    val currentItemId = editingShoppingItemId
                    val result: (String?) -> Unit = { error ->
                        itemMessage = error ?: if (currentItemId == null) "Item added." else "Item updated."
                        if (error == null) {
                            editingShoppingItemId = null
                            itemName = ""
                            quantity = "1"
                            estimate = ""
                            shopName = ""
                        }
                    }
                    if (currentItemId == null) {
                        viewModel.addShoppingItem(
                            selectedListId.orEmpty(),
                            itemName,
                            quantity,
                            estimate,
                            shopName,
                            result
                        )
                    } else {
                        viewModel.updateShoppingItem(
                            currentItemId,
                            itemName,
                            quantity,
                            estimate,
                            shopName,
                            result
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (editingShoppingItemId == null) "Add to list" else "Update item")
            }
            if (editingShoppingItemId != null) {
                TextButton(
                    onClick = {
                        editingShoppingItemId = null
                        itemName = ""
                        quantity = "1"
                        estimate = ""
                        shopName = ""
                    }
                ) {
                    Text("Cancel editing")
                }
            }
            itemMessage?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }

            SectionTitle("Add from inventory")
            if (inventoryItems.isEmpty()) {
                EmptyHint("Your inventory is empty. Add reusable items in the Stock tab first.")
            } else {
                inventoryItems.forEach { inventoryItem ->
                    AssistChip(
                        onClick = {
                            viewModel.addInventoryItemToShoppingList(
                                selectedListId.orEmpty(),
                                inventoryItem.id,
                                "1 " + inventoryItem.unit
                            ) { error ->
                                inventoryMessage = error
                                    ?: (inventoryItem.name + " added from inventory.")
                            }
                        },
                        label = {
                            Text(
                                inventoryItem.name + " · " +
                                    MoneyFormatter.formatPaise(inventoryItem.currentPricePaise)
                            )
                        }
                    )
                }
            }
            inventoryMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            SectionTitle("List items")
            if (shoppingItems.isEmpty()) {
                EmptyHint("This list is empty. Add the items you need to buy.")
            } else {
                shoppingItems.forEach { item ->
                    ShoppingItemCard(
                        item = item,
                        onEdit = {
                            editingShoppingItemId = item.id
                            itemName = item.itemName
                            quantity = item.quantity
                            estimate = MoneyFormatter.formatPaise(item.estimatedPricePaise).removePrefix("₹")
                            shopName = item.shopName
                            itemMessage = "Editing " + item.itemName
                        },
                        onDelete = {
                            viewModel.deleteShoppingItem(item.id) { error ->
                                itemMessage = error ?: (item.itemName + " removed from the list.")
                            }
                        },
                        onPurchase = { actualPrice, purchaseDate, callback ->
                            viewModel.markShoppingItemPurchased(
                                item.id,
                                actualPrice,
                                purchaseDate,
                                callback
                            )
                        }
                    )
                }
            }
        } else if (selectedEvent != null) {
            EmptyHint("Create or open a list for the selected event and date.")
        }

        Spacer(modifier = Modifier.height(5.dp))
    }
}

@Composable
private fun ShoppingItemCard(
    item: ShoppingItemEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPurchase: (String, String, (String?) -> Unit) -> Unit
) {
    var actualPrice by remember(item.id) { mutableStateOf("") }
    var purchaseDate by remember(item.id) { mutableStateOf(LocalDate.now().toString()) }
    var message by remember(item.id) { mutableStateOf<String?>(null) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.itemName, fontWeight = FontWeight.Bold)
                    Text(
                        "Quantity: " + item.quantity +
                            if (item.shopName.isBlank()) "" else " · " + item.shopName,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    if (item.isPurchased) "PURCHASED" else "PLANNED",
                    color = if (item.isPurchased) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelSmall
                )
                if (!item.isPurchased) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Edit " + item.itemName
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete " + item.itemName
                        )
                    }
                }
            }
            ShoppingTotalLine(
                "Estimate",
                MoneyFormatter.formatPaise(item.estimatedPricePaise)
            )
            if (item.isPurchased) {
                ShoppingTotalLine(
                    "Actual paid",
                    MoneyFormatter.formatPaise(item.actualPricePaise ?: 0L)
                )
                Text(
                    "The linked event expense has already been recorded.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                OutlinedTextField(
                    value = actualPrice,
                    onValueChange = { actualPrice = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Actual paid (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = purchaseDate,
                    onValueChange = { purchaseDate = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Purchase date (yyyy-MM-dd)") },
                    singleLine = true
                )
                Button(
                    onClick = {
                        onPurchase(actualPrice, purchaseDate) { error ->
                            message = error ?: "Purchase recorded as one event expense."
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mark purchased")
                }
                message?.let {
                    Text(
                        it,
                        color = if (it.startsWith("Purchase recorded")) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.error
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingTotalLine(label: String, amount: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label)
        Text(amount, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold
    )
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}
