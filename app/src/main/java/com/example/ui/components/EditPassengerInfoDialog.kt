package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Emerald

@Composable
fun EditPassengerInfoDialog(
    title: String = "Edit Passenger Information",
    initialName: String,
    initialPhone: String,
    initialEmail: String,
    initialCnic: String,
    initialAddress: String,
    showAddress: Boolean = true,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        phone: String,
        email: String,
        cnic: String,
        address: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(initialPhone, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)) }
    var email by remember { mutableStateOf(initialEmail) }
    var cnic by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(initialCnic, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)) }
    var address by remember { mutableStateOf(initialAddress) }
    var showError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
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
                    value = name,
                    onValueChange = { name = it; showError = false },
                    label = { Text("Full Name *") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_passenger_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                        if (digits != phone) { phone = digits; showError = false }
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("0315-1234567") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_passenger_phone_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it != email) { email = it; showError = false } },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_passenger_email_input")
                )
                OutlinedTextField(
                    value = cnic,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)
                        if (digits != cnic) { cnic = digits; showError = false }
                    },
                    label = { Text("CNIC Number") },
                    placeholder = { Text("41304-1234567-1") },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkCnicVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_passenger_cnic_input")
                )
                if (showAddress) {
                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; showError = false },
                        label = { Text("Home Address / Area") },
                        leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                        minLines = 1,
                        maxLines = 2,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_passenger_address_input")
                    )
                }
                if (showError) {
                    Text(
                        text = "Please enter a valid full name and phone number.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isBlank() || phone.filter { it.isDigit() }.length < 10) {
                        showError = true
                    } else {
                        onSave(
                            name,
                            com.example.ui.util.InputFormatters.formatPkPhone(phone),
                            email,
                            if (cnic.isNotBlank()) com.example.ui.util.InputFormatters.formatPkCnic(cnic) else "",
                            address
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Emerald,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("save_passenger_info_button")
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
