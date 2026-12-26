package com.chocochowk.admin.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chocochowk.admin.data.InventoryItemEntity
import com.chocochowk.admin.data.MoneyFormatter
import com.chocochowk.admin.ui.CCAdminViewModel

@Composable
fun InventoryScreen(viewModel: CCAdminViewModel) {
    val items by viewModel.inventoryItems.collectAsStateWithLifecycle()
    var selected by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Raw materials") }
    var unit by remember { mutableStateOf("kg") }
    var price by remember { mutableStateOf("") }
    var shop by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    fun resetForm() {
        selected = null
        name = ""
        category = "Raw materials"
        unit = "kg"
        price = ""
        shop = ""
        location = ""
        supplier = ""
        notes = ""
    }

    fun loadItem(item: InventoryItemEntity) {
        selected = item
        name = item.name
        category = item.category
        unit = item.unit
        price = MoneyFormatter.formatPaise(item.currentPricePaise).removePrefix("₹")
        shop = item.shopName
        location = item.shopLocation
        supplier = item.supplierContact
        notes = item.notes
        message = "Editing " + item.name
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        ScreenHeading(
            eyebrow = "STOCK MANAGEMENT",
            title = "Inventory",
            subtitle = "Keep reusable ingredients, packaging and supplier prices in one place."
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(
                    text = if (selected == null) "ADD INVENTORY ITEM" else "EDIT INVENTORY ITEM",
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Item name *") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Category") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Unit (kg, litre, packet...)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Estimated current price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = shop,
                    onValueChange = { shop = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Shop / supplier name") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Shop location") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Supplier contact") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Notes") },
                    minLines = 2
                )
                Button(
                    onClick = {
                        viewModel.saveInventoryItem(
                            selected, name, category, unit, price,
                            shop, location, supplier, notes
                        ) { result ->
                            message = result ?: "Inventory item saved."
                            if (result == null) resetForm()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (selected == null) "Save item" else "Update item")
                }
                if (selected != null) {
                    TextButton(
                        onClick = {
                            resetForm()
                            message = null
                        }
                    ) { Text("Cancel editing") }
                }
                message?.let { Text(it, color = MaterialTheme.colorScheme.onSurface) }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            Text(
                text = "Saved items",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = items.size.toString(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (items.isEmpty()) {
            Text(
                text = "No inventory items yet. Add ingredients, packaging and supplies above.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            items.forEach { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { loadItem(item) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(item.name, fontWeight = FontWeight.Bold)
                            Text(
                                item.category + " · " + item.unit,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                MoneyFormatter.formatPaise(item.currentPricePaise),
                                fontWeight = FontWeight.SemiBold
                            )
                            if (item.shopName.isNotBlank()) Text("Shop: " + item.shopName)
                            if (item.supplierContact.isNotBlank()) Text("Contact: " + item.supplierContact)
                        }
                        IconButton(onClick = { viewModel.deleteInventoryItem(item.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete " + item.name
                            )
                        }
                    }
                }
            }
        }
    }
}
