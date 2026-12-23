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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.GateStatus
import com.example.data.UserPrefsState
import com.example.ui.LocalAppStrings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.EmailOtpAuthService
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsModalSheet(
    userPrefs: UserPrefsState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSwitchOrVerifyAccount: () -> Unit,
    onLoginExistingAccount: () -> Unit = onSwitchOrVerifyAccount,
    onSignOutAndLock: () -> Unit = onSwitchOrVerifyAccount,
    onEditProfile: () -> Unit = {},
    onExportPdfNow: () -> Unit,
    onUpdatePrivacyConsents: (shareLocation: Boolean, shareAnalytics: Boolean) -> Unit = { _, _ -> },
    onDownloadMyData: () -> Unit = {},
    onDeleteMyAccount: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var shareLocationState = androidx.compose.runtime.remember(userPrefs.shareLocationConsent) {
        androidx.compose.runtime.mutableStateOf(userPrefs.shareLocationConsent)
    }
    var shareAnalyticsState = androidx.compose.runtime.remember(userPrefs.shareAnalyticsConsent) {
        androidx.compose.runtime.mutableStateOf(userPrefs.shareAnalyticsConsent)
    }
    var showDeleteConfirm = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isVerified = userPrefs.gateStatus == GateStatus.VERIFIED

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_settings_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = s.close)
                }
            }

            // Language Switcher Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = s.languageLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = lang == userPrefs.language
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectLanguage(lang) },
                                label = { Text(lang.displayName, fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_lang_${lang.code}")
                            )
                        }
                    }
                }
            }

            // Account Status Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = if (isVerified) EmeraldContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, if (isVerified) Emerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DriverAvatar(
                            name = userPrefs.userName.ifBlank { "SR" },
                            isVerified = isVerified,
                            photoPath = userPrefs.userPhotoPath
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (isVerified) {
                                    when (userPrefs.userRole) {
                                        "DRIVER" -> "Driver Profile"
                                        "OWNER" -> "Van Owner Profile"
                                        "HOTEL" -> "Hotel / Restaurant Profile"
                                        else -> "Passenger / Parent Profile"
                                    }
                                } else {
                                    s.guestModeLabel
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isVerified) OnEmeraldContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isVerified) {
                                    "${userPrefs.userName.ifBlank { "Unnamed" }} • ${userPrefs.userEmail.ifBlank { userPrefs.userPhone }}"
                                } else {
                                    s.guestDesc
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (isVerified && (userPrefs.userRole == "DRIVER" || userPrefs.userRole == "OWNER") && userPrefs.ownerVehicleLabel.isNotBlank()) {
                                Text(
                                    text = userPrefs.ownerVehicleLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = OnEmeraldContainer
                                )
                            }
                            if (isVerified && userPrefs.userRole == "PARENT" && userPrefs.passengerVerificationStatus.isNotBlank()) {
                                val (statusText, statusColor) = when (userPrefs.passengerVerificationStatus) {
                                    "APPROVED" -> "Admin Verified" to Emerald
                                    "REJECTED" -> "Admin Rejected — Resubmit" to MaterialTheme.colorScheme.error
                                    else -> "Pending Admin Review (Not sent to drivers)" to AmberWarning
                                }
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor
                                )
                            }
                            if (isVerified && userPrefs.isEmailOtpVerified) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MarkEmailRead,
                                        contentDescription = "Email OTP verified",
                                        tint = Emerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Protected by Email OTP 2FA" + if (userPrefs.userEmail.isNotBlank()) " • ${EmailOtpAuthService.maskEmail(userPrefs.userEmail)}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Emerald
                                    )
                                }
                            }
                            if (isVerified && userPrefs.lastLoginAt > 0L) {
                                val lastLoginText = SimpleDateFormat("dd MMM, h:mm a", Locale.US).format(Date(userPrefs.lastLoginAt))
                                Text(
                                    text = "Last verified login: $lastLoginText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (isVerified) {
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onEditProfile()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_edit_profile_button")
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Profile Settings (Email OTP Guarded)",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSignOutAndLock()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_signout_lock_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lock & Sign Out Profile",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                onDismiss()
                                onLoginExistingAccount()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_login_button")
                        ) {
                            Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Login to Existing Account",
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onSwitchOrVerifyAccount()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_switch_account_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Create Protected Account",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // 30-Day Retention & Email PDF Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = AmberContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoDelete, contentDescription = null, tint = AmberWarning)
                        Text(
                            text = s.archiveTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberWarning
                        )
                    }
                    Text(
                        text = s.archiveSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarning
                    )
                    if (userPrefs.lastArchiveSummary.isNotBlank()) {
                        Text(
                            text = "Last Archive: ${userPrefs.lastArchiveSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = {
                            onDismiss()
                            onExportPdfNow()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_export_pdf_button")
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(s.exportPdfEmail, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Data & Privacy Permissions + Download My Data + Delete Account
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Data & Privacy Permissions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Share Live Location During Rides", style = MaterialTheme.typography.labelLarge)
                            Text("Hidden automatically once ride ends.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        androidx.compose.material3.Switch(
                            checked = shareLocationState.value,
                            onCheckedChange = {
                                shareLocationState.value = it
                                onUpdatePrivacyConsents(it, shareAnalyticsState.value)
                            },
                            modifier = Modifier.testTag("privacy_location_toggle")
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Anonymous Safety Analytics", style = MaterialTheme.typography.labelLarge)
                            Text("Helps improve route safety across FairGo.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        androidx.compose.material3.Switch(
                            checked = shareAnalyticsState.value,
                            onCheckedChange = {
                                shareAnalyticsState.value = it
                                onUpdatePrivacyConsents(shareLocationState.value, it)
                            },
                            modifier = Modifier.testTag("privacy_analytics_toggle")
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onDownloadMyData()
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("download_my_data_button")
                    ) {
                        Text("Download My Data", fontWeight = FontWeight.SemiBold)
                    }
                    if (isVerified) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm.value = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("delete_my_account_button")
                        ) {
                            Text(
                                text = "Delete My Account & Data",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm.value) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDeleteConfirm.value = false },
            title = { Text("Delete Account Permanently?", fontWeight = FontWeight.Bold) },
            text = {
                Text("This will permanently remove your FairGo profile and personal data from this device. This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm.value = false
                        onDismiss()
                        onDeleteMyAccount()
                    },
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("Delete Forever", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showDeleteConfirm.value = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
