package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SampleData

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HelpSupportDialog(
    userEmail: String,
    userName: String,
    userRole: String,
    onSubmitTicket: (issueType: String, message: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var selectedType by remember { mutableStateOf(SampleData.supportIssueTypes.first()) }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Help & Report Issue", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Select the issue type and send a short message. Our Admin team reviews every report directly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SampleData.supportIssueTypes.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type) }
                        )
                    }
                }
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it.take(360) },
                    label = { Text("Describe your issue or suggestion") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("support_message_input")
                )
                OutlinedButton(
                    onClick = {
                        val prefilled = Uri.encode(
                            "Assalam-o-Alaikum SafeRide Support!\nRole: $userRole\nName: ${userName.ifBlank { "User" }}\nEmail: ${userEmail.ifBlank { "N/A" }}\nIssue: $selectedType\nDetails: ${message.ifBlank { "Need help with SafeRide app." }}"
                        )
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://wa.me/923000000000?text=$prefilled")
                        )
                        runCatching { context.startActivity(intent) }
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF047857)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("whatsapp_support_button")
                ) {
                    Icon(Icons.Rounded.Chat, contentDescription = null, tint = Color(0xFF059669))
                    Spacer(Modifier.width(8.dp))
                    Text("WhatsApp Support (Fast Help)", fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmitTicket(selectedType, message)
                    onDismiss()
                },
                enabled = message.trim().length >= 5,
                modifier = Modifier.testTag("submit_support_ticket_button")
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
