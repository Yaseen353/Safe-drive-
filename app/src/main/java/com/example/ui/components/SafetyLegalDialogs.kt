package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class LegalDocType(val title: String) {
    PRIVACY("Privacy Policy"),
    TERMS("Terms & Conditions"),
    SAFETY("Child & Passenger Safety Guidelines")
}

@Composable
fun SafetyLegalDialog(
    docType: LegalDocType,
    onDismiss: () -> Unit
) {
    val icon = when (docType) {
        LegalDocType.PRIVACY -> Icons.Rounded.PrivacyTip
        LegalDocType.TERMS -> Icons.Rounded.Gavel
        LegalDocType.SAFETY -> Icons.Rounded.Security
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = {
            Text(docType.title, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "SafeRide Pakistan • Google Play Compliant • Last Updated: December 2026",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(8.dp)
                    )
                }

                when (docType) {
                    LegalDocType.PRIVACY -> {
                        LegalSection(
                            "1. Information We Collect",
                            "• Account Info: Name, Email, Phone Number, and Role (Passenger, Driver, or Restaurant Owner).\n" +
                                "• Driver & Vehicle Verification: CNIC, Driving License, and Vehicle Registration — collected strictly to protect passenger and student safety.\n" +
                                "• Live Location / GPS Data: Used only during active rides and School Pick & Drop trips so passengers and enrolled parents can view live tracking.\n" +
                                "• Camera & Photos: Used only for Driver identity verification and School Pick & Drop child safe arrival/departure photo confirmation shared privately with the enrolled parent."
                        )
                        LegalSection(
                            "2. Encryption & Data Protection",
                            "SafeRide encrypts sensitive fields using Android Keystore AES-256-GCM encryption, salted PBKDF2-SHA256 password hashing, and a SHA-256 tamper-evident wallet ledger. We NEVER sell personal data to third parties or advertisers."
                        )
                        LegalSection(
                            "3. Zero-Permission Photo Picker",
                            "SafeRide uses the system Android Photo Picker for image uploads and does not request broad access to your personal photo gallery."
                        )
                        LegalSection(
                            "4. Account & Data Deletion",
                            "You may request complete deletion of your account and stored records anytime by emailing support@saferidepk.com with your registered email address."
                        )
                    }
                    LegalDocType.TERMS -> {
                        LegalSection(
                            "1. Automatic 30-Day Free Trial (0% Commission)",
                            "Every newly registered Passenger, Driver, and Restaurant Owner receives a 30-day Free Trial with 0% platform commission. During this period, Drivers and Restaurants may accept rides and orders even with a PKR 0 wallet balance."
                        )
                        LegalSection(
                            "2. Low 2% Community-First Commission",
                            "After the 30-day Free Trial ends, SafeRide deducts only a 2% platform commission from the Driver or Restaurant wallet on completed rides and food orders. A minimum balance of PKR 50 is required to accept new requests after the trial."
                        )
                        LegalSection(
                            "3. Wallet Top-Ups & Sponsored Promotions",
                            "JazzCash, EasyPaisa, and Bank Transfer top-up requests are verified by Admin and sealed into the SHA-256 hash-chained ledger. Restaurant owners may boost their listing with a featured top banner for PKR 1,000 per 7 days."
                        )
                        LegalSection(
                            "4. Zero-Tolerance Policy",
                            "Harassment, fraudulent documents, fake payment receipts, or unsafe driving result in immediate permanent account suspension."
                        )
                    }
                    LegalDocType.SAFETY -> {
                        LegalSection(
                            "1. Mandatory 4-Digit Ride Start OTP",
                            "Before any trip begins, Passengers receive a unique 4-digit Security OTP with the Driver's photo, name, and vehicle number. Never board until the Driver enters the correct OTP and the Verified Safe Ride badge appears."
                        )
                        LegalSection(
                            "2. School Pick & Drop Child Verification",
                            "School vans and rickshaws must upload timestamped Picked Up / Reached School / Dropped Home confirmation photos visible only to enrolled parents, alongside active GPS tracking."
                        )
                        LegalSection(
                            "3. SOS Emergency Shield & Family Sharing",
                            "Use the red SOS Emergency button during any active ride for 1-tap calls to Police (15) and Rescue (1122), instant WhatsApp location alerts with Driver CNIC & vehicle details to your saved guardian, and red-flag Admin escalation."
                        )
                        LegalSection(
                            "4. Support Contact",
                            "Need help? Use the Help & Report Issue button inside the app or email support@saferidepk.com."
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.testTag("legal_dialog_close_button")
            ) {
                Text("I Understand")
            }
        }
    )
}

@Composable
private fun LegalSection(title: String, body: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun LegalFooterLinks(
    onOpenDoc: (LegalDocType) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = { onOpenDoc(LegalDocType.PRIVACY) },
            modifier = Modifier.testTag("footer_privacy_link")
        ) {
            Text("Privacy Policy", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0D47A1))
        }
        Text("•", style = MaterialTheme.typography.labelSmall)
        TextButton(
            onClick = { onOpenDoc(LegalDocType.TERMS) },
            modifier = Modifier.testTag("footer_terms_link")
        ) {
            Text("Terms", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0D47A1))
        }
        Text("•", style = MaterialTheme.typography.labelSmall)
        TextButton(
            onClick = { onOpenDoc(LegalDocType.SAFETY) },
            modifier = Modifier.testTag("footer_safety_link")
        ) {
            Text("Safety Policy", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0D47A1))
        }
    }
}
