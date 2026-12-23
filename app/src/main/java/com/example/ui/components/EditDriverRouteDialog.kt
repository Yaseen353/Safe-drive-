package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DriverEntity
import com.example.ui.theme.Emerald

@Composable
fun EditDriverRouteDialog(
    driver: DriverEntity,
    onDismiss: () -> Unit,
    onSaveRoute: (
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String
    ) -> Unit
) {
    var routeDescription by remember(driver.id) {
        mutableStateOf(if (driver.hasRouteAssigned) driver.routeDescription else "")
    }
    var fromCity by remember(driver.id) { mutableStateOf(driver.fromCity) }
    var toCity by remember(driver.id) { mutableStateOf(driver.toCity) }
    var morningTime by remember(driver.id) {
        mutableStateOf(if (driver.hasRouteAssigned) driver.morningTime else "7:30 AM")
    }
    var afternoonTime by remember(driver.id) {
        mutableStateOf(if (driver.hasRouteAssigned) driver.afternoonTime else "2:00 PM")
    }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (driver.hasRouteAssigned) "Update Route" else "Add School Route",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${driver.fullName} • ${driver.vehicleModel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Add the neighborhoods, school name, and timings once you have passengers booked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = routeDescription,
                    onValueChange = {
                        routeDescription = it
                        showError = false
                    },
                    label = { Text("Route / School & Areas *") },
                    placeholder = { Text("e.g., Qasimabad → City School & Saddar") },
                    leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
                    isError = showError && routeDescription.isBlank(),
                    supportingText = if (showError && routeDescription.isBlank()) {
                        { Text("Enter route or school details") }
                    } else null,
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_route_description_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = fromCity,
                        onValueChange = { fromCity = it },
                        label = { Text("From") },
                        placeholder = { Text("Area/City") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toCity,
                        onValueChange = { toCity = it },
                        label = { Text("To") },
                        placeholder = { Text("School/City") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = morningTime,
                        onValueChange = { morningTime = it },
                        label = { Text("Morning") },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = afternoonTime,
                        onValueChange = { afternoonTime = it },
                        label = { Text("Afternoon") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (routeDescription.isBlank()) {
                        showError = true
                    } else {
                        onSaveRoute(
                            routeDescription.trim(),
                            fromCity.trim(),
                            toCity.trim(),
                            morningTime.trim().ifBlank { "Flexible" },
                            afternoonTime.trim().ifBlank { "Flexible" }
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_driver_route_button")
            ) {
                Text("Save Route")
            }
        }
    )
}
