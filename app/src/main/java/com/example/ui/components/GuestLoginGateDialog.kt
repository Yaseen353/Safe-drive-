package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSlateLight
import com.example.ui.util.FairGoPrivacyUtils

/**
 * Mandatory "Login First to Continue" modal triggered when a Guest tries to
 * Request Ride, Send Offer, Book Seat, or Order Food.
 *
 * Privacy-First Passenger Onboarding:
 * - Requests ONLY Display Name + Mobile Number (4-digit OTP verified)
 * - Optional Trusted Guardian Number (for Child/Women safety)
 * - NEVER asks passengers for CNIC or Home Address
 * - Immediately assigns a masked Passenger ID (`PAX-XXX`)
 */
@Composable
fun GuestLoginGateDialog(
    actionLabel: String = "continue",
    onDismiss: () -> Unit,
    onVerified: (displayName: String, phone: String, guardianPhone: String, paxToken: String) -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var guardianPhone by remember { mutableStateOf("") }
    var generatedOtp by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("guest_login_gate_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = FairGoSlateDeep,
            border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.45f)),
            tonalElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FairGoMint.copy(alpha = 0.16f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = FairGoMint,
                            modifier = Modifier
                                .padding(10.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Login First to Continue",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Verify your mobile with 4-digit OTP to $actionLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoMint.copy(alpha = 0.9f)
                        )
                    }
                }

                // Minimal Privacy Guarantee Banner
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FairGoSlate,
                    border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = FairGoMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "No CNIC or home address required for passengers. You receive a masked ID (PAX-XXX) so your real phone stays private.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                }

                val darkFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = FairGoMint,
                    unfocusedBorderColor = FairGoSlateLight,
                    focusedLabelColor = FairGoMint,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
                    focusedPlaceholderColor = Color.White.copy(alpha = 0.45f),
                    unfocusedPlaceholderColor = Color.White.copy(alpha = 0.45f),
                    focusedLeadingIconColor = FairGoMint,
                    unfocusedLeadingIconColor = Color.White.copy(alpha = 0.65f),
                    cursorColor = FairGoMint
                )

                if (!otpSent) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40); errorMsg = null },
                        label = { Text("Display Name") },
                        placeholder = { Text("e.g., Ayesha") },
                        leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                        singleLine = true,
                        colors = darkFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_gate_name_input")
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.filter { c -> c.isDigit() || c == '+' || c == '-' }.take(14); errorMsg = null },
                        label = { Text("Mobile Number (PK)") },
                        placeholder = { Text("03XX-XXXXXXX") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = darkFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_gate_phone_input")
                    )
                    OutlinedTextField(
                        value = guardianPhone,
                        onValueChange = { guardianPhone = it.filter { c -> c.isDigit() || c == '+' || c == '-' }.take(14) },
                        label = { Text("Trusted Guardian # (Optional)") },
                        placeholder = { Text("For Child / Women Safety Alerts") },
                        leadingIcon = { Icon(Icons.Rounded.Security, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        colors = darkFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_gate_guardian_input")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = FairGoMint.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "4-Digit OTP Sent (Preview)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = generatedOtp,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = FairGoMint,
                                letterSpacing = androidx.compose.ui.unit.TextUnit(6f, androidx.compose.ui.unit.TextUnitType.Sp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { otpInput = it; errorMsg = null } },
                        label = { Text("Enter 4-Digit OTP") },
                        placeholder = { Text("e.g., 4829") },
                        leadingIcon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        colors = darkFieldColors,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("guest_gate_otp_input")
                    )
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFCA5A5),
                        textAlign = TextAlign.Start
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = if (otpSent) { { otpSent = false; errorMsg = null } } else onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (otpSent) "Edit Number" else "Keep Browsing",
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            if (!otpSent) {
                                val digits = phone.filter(Char::isDigit)
                                when {
                                    displayName.trim().length < 2 -> errorMsg = "Please enter your display name."
                                    digits.length < 10 -> errorMsg = "Enter a valid Pakistani mobile number."
                                    else -> {
                                        generatedOtp = FairGoPrivacyUtils.generateFourDigitPin()
                                        otpInput = ""
                                        otpSent = true
                                        errorMsg = null
                                    }
                                }
                            } else {
                                if (otpInput.trim() != generatedOtp) {
                                    errorMsg = "OTP does not match. Please enter the 4-digit code shown above."
                                } else {
                                    val paxToken = FairGoPrivacyUtils.passengerToken(phone.trim() + displayName.trim())
                                    onVerified(
                                        displayName.trim(),
                                        phone.trim(),
                                        guardianPhone.trim(),
                                        paxToken
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoMint,
                            contentColor = FairGoSlateDeep
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("guest_gate_submit_button")
                    ) {
                        Text(
                            text = if (otpSent) "Verify & Continue" else "Send 4-Digit OTP",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}
