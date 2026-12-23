package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DriverEntity
import com.example.data.local.RideOtpEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.FairGoPrivacyUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SafetyOtpSheet(
    driver: DriverEntity,
    otps: List<RideOtpEntity>,
    defaultPassengerName: String,
    onGenerateOtp: (phase: String, passengerName: String) -> Unit,
    onVerifyOtp: (otp: RideOtpEntity, enteredCode: String) -> Unit,
    onShareStatusToChat: (message: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedPhase by remember { mutableStateOf("BOARDING") }
    var passengerName by remember(defaultPassengerName) {
        mutableStateOf(defaultPassengerName.ifBlank { "Parent / Passenger" })
    }
    var enteredCode by remember { mutableStateOf("") }
    var feedbackError by remember { mutableStateOf<String?>(null) }

    val activeOtp = otps.firstOrNull {
        it.phase == selectedPhase && it.status == "ACTIVE" && it.expiresAt > System.currentTimeMillis()
    }
    val recentVerified = otps.firstOrNull {
        it.phase == selectedPhase && it.status == "VERIFIED"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = EmeraldContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = "In-app ride safety OTP",
                                tint = Emerald
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "In-App Safety OTP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${FairGoPrivacyUtils.maskedCaptainLabel(driver.id, driver.fullName)} • ${driver.registrationNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_safety_otp_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close safety OTP sheet")
                }
            }

            // In-App Only Notice Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "App-Only Safety OTP (No SMS). Generate here so both driver and passenger verify safe pickup & safe drop-off inside SafeRide.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Phase selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedPhase == "BOARDING",
                    onClick = {
                        selectedPhase = "BOARDING"
                        enteredCode = ""
                        feedbackError = null
                    },
                    label = { Text("Boarding OTP (Start)", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("otp_phase_boarding")
                )
                FilterChip(
                    selected = selectedPhase == "DROP_OFF",
                    onClick = {
                        selectedPhase = "DROP_OFF"
                        enteredCode = ""
                        feedbackError = null
                    },
                    label = { Text("Drop-Off OTP (Safe)", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("otp_phase_drop_off")
                )
            }

            // Passenger Section: Generate & View Active OTP
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Passenger / Parent: Generate OTP",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = passengerName,
                        onValueChange = { passengerName = it },
                        label = { Text("Passenger / Child Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("otp_passenger_name_input")
                    )

                    if (activeOtp != null) {
                        val minutesLeft = ((activeOtp.expiresAt - System.currentTimeMillis()) / 60_000L).coerceAtLeast(1)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("active_otp_display_card"),
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldContainer.copy(alpha = 0.7f),
                            border = BorderStroke(1.5.dp, Emerald.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (selectedPhase == "BOARDING") "ACTIVE BOARDING CODE (APP ONLY)" else "ACTIVE DROP-OFF CODE (APP ONLY)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                                Text(
                                    text = activeOtp.otpCode.toCharArray().joinToString("  "),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("active_otp_code_text")
                                )
                                Text(
                                    text = "For ${activeOtp.passengerName} • Expires in ~${minutesLeft}m • Attempts: ${activeOtp.attempts}/5",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnEmeraldContainer.copy(alpha = 0.85f)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val phaseLabel = if (selectedPhase == "BOARDING") "Boarding" else "Drop-Off"
                                onShareStatusToChat(
                                    "Safety OTP ready in app for $phaseLabel (${activeOtp.passengerName}). Please ask passenger/parent for the 4-digit app code to verify."
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("otp_notify_chat_button")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Alert Driver in In-App Chat")
                        }
                    }

                    Button(
                        onClick = {
                            enteredCode = ""
                            feedbackError = null
                            onGenerateOtp(selectedPhase, passengerName.ifBlank { "Passenger" })
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_safety_otp_button")
                    ) {
                        Icon(
                            imageVector = if (activeOtp != null) Icons.Rounded.Refresh else Icons.Rounded.Pin,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (activeOtp != null) "Regenerate New 4-Digit OTP" else "Generate 4-Digit Safety OTP"
                        )
                    }
                }
            }

            // Driver Section: Verify OTP
            if (activeOtp != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Driver: Enter Passenger OTP to Confirm Safety",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald
                        )

                        OutlinedTextField(
                            value = enteredCode,
                            onValueChange = { input ->
                                enteredCode = input.filter { it.isDigit() }.take(4)
                                feedbackError = null
                            },
                            label = { Text("Enter 4-Digit App OTP") },
                            placeholder = { Text("e.g., 4829") },
                            leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null) },
                            singleLine = true,
                            isError = feedbackError != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("driver_otp_verify_input")
                        )

                        if (feedbackError != null) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DangerContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = feedbackError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DangerRed
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = {
                                if (enteredCode.length != 4) {
                                    feedbackError = "Please enter all 4 digits from the passenger's SafeRide app."
                                } else if (activeOtp.attempts >= 5) {
                                    feedbackError = "Too many wrong attempts. Please generate a new OTP."
                                } else if (enteredCode != activeOtp.otpCode) {
                                    feedbackError = "Wrong OTP code. Ask passenger/parent to confirm the 4-digit app code."
                                    onVerifyOtp(activeOtp, enteredCode)
                                } else {
                                    feedbackError = null
                                    onVerifyOtp(activeOtp, enteredCode)
                                    enteredCode = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Emerald,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("verify_safety_otp_button")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (selectedPhase == "BOARDING") "Verify Safe Boarding" else "Verify Safe Drop-Off"
                            )
                        }
                    }
                }
            }

            if (recentVerified != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Emerald, modifier = Modifier.size(20.dp))
                        Text(
                            text = "Last verified ${if (selectedPhase == "BOARDING") "boarding" else "drop-off"} for ${recentVerified.passengerName} • ${ContactActions.formatRelativeTime(recentVerified.verifiedAt ?: recentVerified.createdAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OnEmeraldContainer
                        )
                    }
                }
            }

            if (otps.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Recent Safety OTP History",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                otps.take(6).forEach { record ->
                    val statusColor = when (record.status) {
                        "VERIFIED" -> Emerald
                        "EXPIRED" -> DangerRed
                        else -> AmberWarning
                    }
                    val statusBg = when (record.status) {
                        "VERIFIED" -> EmeraldContainer
                        "EXPIRED" -> DangerContainer
                        else -> AmberContainer
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${if (record.phase == "BOARDING") "Boarding" else "Drop-Off"} • ${record.passengerName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = ContactActions.formatRelativeTime(record.createdAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = statusBg
                            ) {
                                Text(
                                    text = record.status,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
