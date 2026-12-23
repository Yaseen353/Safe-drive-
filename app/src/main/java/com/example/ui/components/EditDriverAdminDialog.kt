package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SampleData
import com.example.data.local.DriverEntity
import com.example.ui.theme.Emerald

@Composable
fun EditDriverAdminDialog(
    driver: DriverEntity,
    onDismiss: () -> Unit,
    onSave: (
        fullName: String,
        phoneNumber: String,
        email: String,
        vehicleType: String,
        vehicleModel: String,
        registrationNumber: String,
        primaryArea: String,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String,
        totalSeats: Int,
        availableSeats: Int,
        monthlyFeePkr: Int,
        isAc: Boolean,
        cnicNumber: String,
        licenseNumber: String,
        homeAddress: String
    ) -> Unit
) {
    var fullName by remember { mutableStateOf(driver.fullName) }
    var phoneNumber by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(driver.phoneNumber, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)) }
    var email by remember { mutableStateOf(driver.email) }
    var vehicleType by remember { mutableStateOf(driver.vehicleType) }
    var vehicleModel by remember { mutableStateOf(driver.vehicleModel) }
    var registrationNumber by remember { mutableStateOf(driver.registrationNumber) }
    var primaryArea by remember { mutableStateOf(driver.primaryArea) }
    var routeDescription by remember { mutableStateOf(driver.routeDescription) }
    var fromCity by remember { mutableStateOf(driver.fromCity) }
    var toCity by remember { mutableStateOf(driver.toCity) }
    var morningTime by remember { mutableStateOf(driver.morningTime) }
    var afternoonTime by remember { mutableStateOf(driver.afternoonTime) }
    var totalSeatsText by remember { mutableStateOf(driver.totalSeats.toString()) }
    var availableSeatsText by remember { mutableStateOf(driver.availableSeats.toString()) }
    var feeText by remember { mutableStateOf(driver.monthlyFeePkr.toString()) }
    var isAc by remember { mutableStateOf(driver.isAc) }
    var cnicNumber by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(driver.cnicNumber, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)) }
    var licenseNumber by remember { mutableStateOf(driver.licenseNumber) }
    var homeAddress by remember { mutableStateOf(driver.homeAddress) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Driver Listing",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; showError = false },
                    label = { Text("Driver Full Name *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_driver_name")
                )
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                        if (digits != phoneNumber) { phoneNumber = digits; showError = false }
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("0315-1234567") },
                    visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_driver_phone")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Vehicle Type",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    SampleData.vehicleTypes.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { type ->
                                FilterChip(
                                    selected = vehicleType == type,
                                    onClick = { vehicleType = type },
                                    label = { Text(type, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = vehicleModel,
                    onValueChange = { vehicleModel = it; showError = false },
                    label = { Text("Vehicle Model *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_driver_model")
                )
                OutlinedTextField(
                    value = registrationNumber,
                    onValueChange = { registrationNumber = it; showError = false },
                    label = { Text("Plate Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_edit_driver_plate")
                )
                OutlinedTextField(
                    value = primaryArea,
                    onValueChange = { primaryArea = it },
                    label = { Text("Primary Area / City") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = fromCity,
                        onValueChange = { fromCity = it },
                        label = { Text("From") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = toCity,
                        onValueChange = { toCity = it },
                        label = { Text("To") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = routeDescription,
                    onValueChange = { routeDescription = it },
                    label = { Text("Route Description") },
                    minLines = 2,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = morningTime,
                        onValueChange = { morningTime = it },
                        label = { Text("Pick Time") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = afternoonTime,
                        onValueChange = { afternoonTime = it },
                        label = { Text("Drop Time") },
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
                        value = totalSeatsText,
                        onValueChange = { totalSeatsText = it.filter(Char::isDigit) },
                        label = { Text("Total Seats") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = availableSeatsText,
                        onValueChange = { availableSeatsText = it.filter(Char::isDigit) },
                        label = { Text("Open Seats") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = feeText,
                    onValueChange = { feeText = it.filter(Char::isDigit) },
                    label = { Text("Fare (PKR)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Air Conditioned (AC)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = isAc,
                        onCheckedChange = { isAc = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Emerald)
                    )
                }
                OutlinedTextField(
                    value = cnicNumber,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)
                        if (digits != cnicNumber) cnicNumber = digits
                    },
                    label = { Text("CNIC Number") },
                    placeholder = { Text("41304-1234567-1") },
                    visualTransformation = com.example.ui.util.InputFormatters.pkCnicVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it },
                    label = { Text("Driving License Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = homeAddress,
                    onValueChange = { homeAddress = it },
                    label = { Text("Home Address") },
                    minLines = 1,
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text(
                        text = "Name, phone, vehicle model, and plate number are required.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (fullName.isBlank() || phoneNumber.isBlank() || vehicleModel.isBlank() || registrationNumber.isBlank()) {
                        showError = true
                    } else {
                        val totalSeats = (totalSeatsText.toIntOrNull() ?: driver.totalSeats).coerceAtLeast(1)
                        val availableSeats = (availableSeatsText.toIntOrNull() ?: driver.availableSeats).coerceIn(0, totalSeats)
                        val fee = (feeText.toIntOrNull() ?: driver.monthlyFeePkr).coerceAtLeast(0)
                        onSave(
                            fullName,
                            com.example.ui.util.InputFormatters.formatPkPhone(phoneNumber),
                            email,
                            vehicleType,
                            vehicleModel,
                            registrationNumber,
                            primaryArea,
                            routeDescription,
                            fromCity,
                            toCity,
                            morningTime,
                            afternoonTime,
                            totalSeats,
                            availableSeats,
                            fee,
                            isAc,
                            if (cnicNumber.isNotBlank()) com.example.ui.util.InputFormatters.formatPkCnic(cnicNumber) else "",
                            licenseNumber,
                            homeAddress
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                modifier = Modifier.testTag("admin_edit_driver_save_button")
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
