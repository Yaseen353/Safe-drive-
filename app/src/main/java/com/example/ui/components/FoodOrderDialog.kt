package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.MenuItemEntity
import com.example.ui.util.TrialPolicy

@Composable
fun FoodOrderDialog(
    hotel: HotelRestaurantEntity,
    menuItem: MenuItemEntity?,
    defaultName: String,
    defaultPhone: String,
    defaultAddress: String,
    onSubmitOrder: (customerName: String, customerPhone: String, address: String, itemsSummary: String, totalPkr: Int, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var address by remember { mutableStateOf(defaultAddress) }
    var items by remember { mutableStateOf(menuItem?.let { "1x ${it.name}" } ?: "") }
    var amountText by remember { mutableStateOf(menuItem?.pricePkr?.toString() ?: "") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text("Order from ${hotel.name}", fontWeight = FontWeight.Bold)
                Text(
                    text = "Cash on Delivery • Low 2% community fee supports local restaurants",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = items, onValueChange = { items = it }, label = { Text("Items (e.g. 2x Chicken Biryani)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(6) },
                    label = { Text("Order Total (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Your Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Delivery Address") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Note (spicy, extra raita, etc.)") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toIntOrNull() ?: 0
                    onSubmitOrder(name, phone, address, items, amt, notes)
                    onDismiss()
                },
                enabled = items.isNotBlank() && address.isNotBlank() && (amountText.toIntOrNull() ?: 0) > 0
            ) {
                Text("Place Order")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BoostRestaurantDialog(
    hotel: HotelRestaurantEntity,
    walletBalancePkr: Int,
    onConfirmBoost: (title: String, subtitle: String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("${hotel.name} — Special Deal!") }
    var subtitle by remember { mutableStateOf("${hotel.city} • Fresh & hot delivery via SafeRide") }
    val hasEnough = walletBalancePkr >= TrialPolicy.PROMOTION_FEE_PKR

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Promote My Restaurant", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Get a Featured Top Banner slot on Passenger Home for ${TrialPolicy.PROMOTION_DAYS} days.\nCost: PKR ${TrialPolicy.PROMOTION_FEE_PKR} (your Wallet: PKR $walletBalancePkr).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!hasEnough) {
                    Text(
                        text = "Please top up your SafeRide Wallet first to request a Featured Banner boost.",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                OutlinedTextField(value = title, onValueChange = { title = it.take(70) }, label = { Text("Banner Headline") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it.take(120) }, label = { Text("Offer Subtitle") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmBoost(title, subtitle)
                    onDismiss()
                },
                enabled = hasEnough && title.trim().length >= 3
            ) {
                Text("Pay PKR ${TrialPolicy.PROMOTION_FEE_PKR} & Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
