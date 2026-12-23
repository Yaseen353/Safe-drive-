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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.DriverEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.AiKycResult
import com.example.ui.util.AiKycState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationReviewSheet(
    driver: DriverEntity,
    aiKycState: AiKycState,
    onRunAiKyc: () -> Unit,
    onDismiss: () -> Unit,
    onSetVerified: (Boolean) -> Unit,
    onEmailAiReport: (() -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val attachedPhotosCount = listOf(
        driver.driverPhotoPath,
        if (driver.livenessVideoPath.isNotBlank()) driver.livenessVideoPath else driver.livenessPhotoPath,
        driver.cnicPhotoPath,
        driver.licensePhotoPath
    ).count { it.isNotBlank() && File(it).exists() }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Verification Documents",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Admin child-safety review for ${driver.fullName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_verification_review")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close verification review")
                }
            }

            // Status & Completeness Summary
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (driver.isVerified) EmeraldContainer.copy(alpha = 0.6f) else AmberContainer.copy(alpha = 0.7f),
                border = BorderStroke(
                    1.dp,
                    if (driver.isVerified) Emerald.copy(alpha = 0.4f) else AmberWarning.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (driver.isVerified) {
                        VerifiedBadge()
                    } else {
                        PendingVerificationBadge()
                    }
                    Text(
                        text = "$attachedPhotosCount / 4 items uploaded",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (driver.isVerified) OnEmeraldContainer else AmberWarning
                    )
                }
            }

            // Van Owner Submission Banner (when owner submitted a hired driver)
            if (driver.isOwnerSubmittingForDriver) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = "Van owner submission",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Submitted by Van Owner (Hired Driver)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Owner: ${driver.ownerName.ifBlank { "Unnamed" }} • ${driver.ownerPhone.ifBlank { "No phone" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // AI KYC Verification Assistant (Gemini Multimodal)
            AiKycAssistantCard(
                driver = driver,
                aiKycState = aiKycState,
                onRunAiKyc = onRunAiKyc,
                onEmailAiReport = onEmailAiReport
            )

            // Personal Info Details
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
                        text = "Personal Details (Admin Only)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    VerificationInfoRow(
                        icon = Icons.Rounded.CreditCard,
                        label = "CNIC Number",
                        value = driver.cnicNumber.ifBlank { "Not provided" }
                    )
                    VerificationInfoRow(
                        icon = Icons.Rounded.Badge,
                        label = "Driving License",
                        value = driver.licenseNumber.ifBlank { "Not provided" }
                    )
                    VerificationInfoRow(
                        icon = Icons.Rounded.Home,
                        label = "Home Address",
                        value = driver.homeAddress.ifBlank { "Not provided" }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Uploaded Document Previews
            Text(
                text = "Submitted Photos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )

            VerificationPhotoPreviewCard(
                label = "Driver Personal Picture",
                icon = Icons.Rounded.Person,
                photoPath = driver.driverPhotoPath
            )
            if (driver.livenessVideoPath.isNotBlank() && File(driver.livenessVideoPath).exists()) {
                LivenessVideoCard(
                    videoPath = driver.livenessVideoPath,
                    thumbnailPath = driver.livenessPhotoPath,
                    title = if (driver.isOwnerSubmittingForDriver) {
                        "Van Owner Liveness Video Check"
                    } else {
                        "Driver Liveness Video Check"
                    },
                    subtitle = if (driver.isOwnerSubmittingForDriver) {
                        "Recorded to verify the Van Owner • Admin review only"
                    } else {
                        "Recorded to verify the Driver • Admin review only"
                    },
                    onRecordVideo = {},
                    readOnly = true
                )
            } else {
                VerificationPhotoPreviewCard(
                    label = if (driver.isOwnerSubmittingForDriver) {
                        "Van Owner Liveness Check"
                    } else {
                        "Driver Liveness Check"
                    },
                    icon = Icons.Rounded.Face,
                    photoPath = driver.livenessPhotoPath
                )
            }
            VerificationPhotoPreviewCard(
                label = "CNIC Picture",
                icon = Icons.Rounded.CreditCard,
                photoPath = driver.cnicPhotoPath
            )
            VerificationPhotoPreviewCard(
                label = "Driving License Picture",
                icon = Icons.Rounded.Badge,
                photoPath = driver.licensePhotoPath
            )

            // Approve / Revoke Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (driver.isVerified) {
                    OutlinedButton(
                        onClick = {
                            onSetVerified(false)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("review_revoke_button")
                    ) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Move to Pending Review")
                    }
                } else {
                    Button(
                        onClick = {
                            onSetVerified(true)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("review_approve_button")
                    ) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Approve & Mark Verified Driver")
                    }
                }
            }
        }
    }
}

@Composable
private fun AiKycAssistantCard(
    driver: DriverEntity,
    aiKycState: AiKycState,
    onRunAiKyc: () -> Unit,
    onEmailAiReport: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_kyc_card"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "AI KYC verification",
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Real-vs-Fake Approval Report",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Checks CNIC, license, liveness, vehicle details & duplicates",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Last saved DB result when idle
            if (aiKycState is AiKycState.Idle && driver.aiVerificationStatus.isNotBlank()) {
                val (badgeColor, badgeBg) = if (driver.aiAuthenticityStatus.isNotBlank()) {
                    authenticityColors(driver.aiAuthenticityStatus)
                } else {
                    verdictColors(driver.aiVerificationStatus)
                }
                val headlineLabel = when {
                    driver.aiVerificationStatus == "CHECKING" -> "Live AI Check Running..."
                    driver.aiVerificationStatus == "ERROR" -> "AI Check Needs Retry"
                    driver.aiAuthenticityStatus.isNotBlank() ->
                        "${driver.aiAuthenticityStatus.replace("_", " ")} (${driver.aiConfidenceScore}%)"
                    else -> "AI Review: ${driver.aiVerificationStatus} (${driver.aiConfidenceScore}%)"
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = headlineLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = badgeColor
                            )
                            if (driver.aiRecommendation.isNotBlank()) {
                                Text(
                                    text = "Rec: ${driver.aiRecommendation.replace("_", " ")}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = badgeColor
                                )
                            }
                        }
                        if (driver.aiCheckedAt > 0L) {
                            val timeStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
                                .format(Date(driver.aiCheckedAt))
                            Text(
                                text = if (driver.aiReportSentToAdmin) {
                                    "Sent to Admin • $timeStr"
                                } else {
                                    "Checked • $timeStr"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (driver.aiVerificationSummary.isNotBlank()) {
                            Text(
                                text = driver.aiVerificationSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (driver.aiReportText.isNotBlank()) {
                            HorizontalDivider(color = badgeColor.copy(alpha = 0.25f))
                            Text(
                                text = driver.aiReportText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            when (aiKycState) {
                is AiKycState.Loading -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Text(
                            text = "Analyzing real-vs-fake cues, CNIC, license, liveness & duplicates...",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                is AiKycState.Error -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DangerRed.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "AI verification error",
                                tint = DangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = aiKycState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = DangerRed
                            )
                        }
                    }
                }

                is AiKycState.Success -> {
                    AiKycResultReport(result = aiKycState.result)
                }

                is AiKycState.Idle -> Unit
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRunAiKyc,
                    enabled = aiKycState !is AiKycState.Loading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("run_ai_kyc_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (aiKycState is AiKycState.Success || driver.aiVerificationStatus.isNotBlank()) {
                            "Re-run AI Check"
                        } else {
                            "Run AI Check"
                        },
                        maxLines = 1
                    )
                }

                if (onEmailAiReport != null) {
                    OutlinedButton(
                        onClick = onEmailAiReport,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("email_ai_report_button")
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Report", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiKycResultReport(result: AiKycResult) {
    val (verdictColor, verdictBg) = authenticityColors(result.authenticityStatus)
    val authLabel = result.authenticityStatus.replace("_", " ")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = verdictBg,
            border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$authLabel • ${result.verdict}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = verdictColor
                    )
                    Text(
                        text = "${result.confidenceScore}% conf.",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = verdictColor
                    )
                }
                Text(
                    text = "Recommended Action: ${result.recommendation.replace("_", " ")}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = verdictColor
                )
                LinearProgressIndicator(
                    progress = { result.confidenceScore / 100f },
                    color = verdictColor,
                    trackColor = verdictColor.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                )
                if (result.summary.isNotBlank()) {
                    Text(
                        text = result.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        AiCheckRow("CNIC Card Check", result.cnicValid, result.cnicNotes)
        AiCheckRow("Driving License Check", result.licenseValid, result.licenseNotes)
        AiCheckRow("Liveness & Face Match", result.livenessPassed, result.livenessNotes)
        AiCheckRow("Vehicle, Plate & Route Check", result.vehicleDetailsValid, result.vehicleDetailsNotes)
        AiCheckRow("Duplicate & Spam Scan", !result.duplicateRiskDetected, result.duplicateNotes)

        if (result.ownerDriverNote.isNotBlank()) {
            Text(
                text = "Owner / Driver Note: ${result.ownerDriverNote}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (result.checklistPassed.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = EmeraldContainer.copy(alpha = 0.5f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Checks Passed:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnEmeraldContainer
                    )
                    result.checklistPassed.forEach { item ->
                        Text(
                            text = "✓ $item",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (result.redFlags.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = AmberContainer.copy(alpha = 0.6f)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Red Flags / Missing Items:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AmberWarning
                    )
                    result.redFlags.forEach { flag ->
                        Text(
                            text = "• $flag",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiCheckRow(title: String, passed: Boolean, notes: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (passed) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                contentDescription = if (passed) "Passed" else "Needs review",
                tint = if (passed) Emerald else AmberWarning,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                if (notes.isNotBlank()) {
                    Text(
                        text = notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun verdictColors(verdict: String): Pair<Color, Color> = when (verdict.uppercase()) {
    "PASS", "LIKELY_REAL" -> Emerald to EmeraldContainer.copy(alpha = 0.7f)
    "FAIL", "LIKELY_FAKE", "ERROR" -> DangerRed to DangerRed.copy(alpha = 0.12f)
    else -> AmberWarning to AmberContainer.copy(alpha = 0.7f)
}

private fun authenticityColors(authenticity: String): Pair<Color, Color> = when (authenticity.uppercase()) {
    "LIKELY_REAL" -> Emerald to EmeraldContainer.copy(alpha = 0.75f)
    "LIKELY_FAKE" -> DangerRed to DangerRed.copy(alpha = 0.14f)
    else -> AmberWarning to AmberContainer.copy(alpha = 0.75f)
}

@Composable
private fun VerificationInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun VerificationPhotoPreviewCard(
    label: String,
    icon: ImageVector,
    photoPath: String
) {
    val file = if (photoPath.isNotBlank()) File(photoPath) else null
    val exists = file != null && file.exists()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            if (exists) Emerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (exists) Emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (exists) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Attached",
                            tint = Emerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Attached",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Text(
                        text = "Not uploaded",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarning,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (exists && file != null) {
                AsyncImage(
                    model = file,
                    contentDescription = "$label uploaded photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No photo file attached for this record",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
