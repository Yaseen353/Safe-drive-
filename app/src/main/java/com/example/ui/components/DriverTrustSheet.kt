package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.SentimentSatisfied
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ComplaintEntity
import com.example.data.local.DriverEntity
import com.example.data.local.DriverReviewEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.FairGoPrivacyUtils
import java.util.Locale

data class DriverRatingSummary(
    val reviewCount: Int = 0,
    val overallAvg: Float = 0f,
    val behaviorAvg: Float = 0f,
    val goodnessAvg: Float = 0f,
    val safetyAvg: Float = 0f
)

private val complaintCategories = listOf(
    "Rude Behavior",
    "Reckless Driving",
    "Late Pick / Drop",
    "Wrong Drop-Off Spot",
    "Fare Issue",
    "Child Safety Concern",
    "Other"
)

private val complaintSeverities = listOf("Low", "Medium", "Urgent")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverTrustSheet(
    driver: DriverEntity,
    reviews: List<DriverReviewEntity>,
    complaints: List<ComplaintEntity>,
    initialTab: Int, // 0 = Rate & Reviews, 1 = Report Complaint
    defaultUserName: String,
    defaultUserEmail: String,
    onSubmitReview: (reviewerName: String, overall: Int, behavior: Int, goodness: Int, safety: Int, comment: String) -> Unit,
    onSubmitComplaint: (reporterName: String, reporterEmail: String, category: String, severity: String, description: String) -> Unit,
    onEmailComplaintCopy: (reporterName: String, reporterEmail: String, category: String, severity: String, description: String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    val summary = remember(reviews) {
        if (reviews.isEmpty()) {
            DriverRatingSummary()
        } else {
            DriverRatingSummary(
                reviewCount = reviews.size,
                overallAvg = reviews.map { it.overallRating }.average().toFloat(),
                behaviorAvg = reviews.map { it.behaviorRating }.average().toFloat(),
                goodnessAvg = reviews.map { it.goodnessRating }.average().toFloat(),
                safetyAvg = reviews.map { it.safetyRating }.average().toFloat()
            )
        }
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeTab == 0) "Ratings & Goodness" else "Report Complaint",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${FairGoPrivacyUtils.maskedCaptainLabel(driver.id, driver.fullName)} • ${driver.vehicleModel} (${driver.registrationNumber})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_driver_trust_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close ratings and complaints sheet")
                }
            }

            // Tab Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("Rate (${reviews.size})", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = Color(0xFFFBBF24)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("trust_tab_rate")
                )
                FilterChip(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    leadingIcon = { Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    label = { Text("Complaint (${complaints.size})", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DangerRed,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("trust_tab_complaint")
                )
            }

            if (activeTab == 0) {
                RatingsSection(
                    summary = summary,
                    reviews = reviews,
                    defaultUserName = defaultUserName,
                    onSubmitReview = onSubmitReview
                )
            } else {
                ComplaintSection(
                    complaints = complaints,
                    defaultUserName = defaultUserName,
                    defaultUserEmail = defaultUserEmail,
                    onSubmitComplaint = onSubmitComplaint,
                    onEmailComplaintCopy = onEmailComplaintCopy
                )
            }
        }
    }
}

@Composable
private fun RatingsSection(
    summary: DriverRatingSummary,
    reviews: List<DriverReviewEntity>,
    defaultUserName: String,
    onSubmitReview: (String, Int, Int, Int, Int, String) -> Unit
) {
    var reviewerName by remember(defaultUserName) { mutableStateOf(defaultUserName) }
    var overall by remember { mutableIntStateOf(5) }
    var behavior by remember { mutableIntStateOf(5) }
    var goodness by remember { mutableIntStateOf(5) }
    var safety by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    // Summary Card
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = AmberContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (summary.reviewCount == 0) {
                Text(
                    text = "No ratings yet — be the first parent or passenger to rate this driver's behavior & goodness.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberWarning, modifier = Modifier.size(26.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f / 5.0", summary.overallAvg),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${summary.reviewCount} review${if (summary.reviewCount == 1) "" else "s"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                RatingBreakdownBar("Behavior & Respect", summary.behaviorAvg, Emerald)
                RatingBreakdownBar("Goodness & Care", summary.goodnessAvg, Color(0xFFEC4899))
                RatingBreakdownBar("Safe Driving", summary.safetyAvg, MaterialTheme.colorScheme.primary)
            }
        }
    }

    // Add Rating Form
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
                text = "Rate This Driver",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            StarRatingRow(
                label = "Overall Experience",
                rating = overall,
                onSelect = { overall = it },
                tagPrefix = "rate_overall"
            )
            StarRatingRow(
                label = "Driver Behavior (Polite & Respectful)",
                rating = behavior,
                onSelect = { behavior = it },
                tagPrefix = "rate_behavior"
            )
            StarRatingRow(
                label = "Goodness & Care (Kind to Kids & Family)",
                rating = goodness,
                onSelect = { goodness = it },
                tagPrefix = "rate_goodness"
            )
            StarRatingRow(
                label = "Safe Driving & On-Time",
                rating = safety,
                onSelect = { safety = it },
                tagPrefix = "rate_safety"
            )

            OutlinedTextField(
                value = reviewerName,
                onValueChange = { reviewerName = it },
                label = { Text("Your Name (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("review_name_input")
            )

            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                label = { Text("Share feedback on behavior or goodness") },
                placeholder = { Text("e.g., Very polite uncle, drives carefully and waits patiently at pickup.") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("review_comment_input")
            )

            Button(
                onClick = {
                    onSubmitReview(
                        reviewerName.ifBlank { "Verified Parent / Passenger" },
                        overall,
                        behavior,
                        goodness,
                        safety,
                        comment
                    )
                    comment = ""
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_driver_review_button")
            ) {
                Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit Rating & Feedback")
            }
        }
    }

    if (reviews.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = "Parent & Passenger Reviews (${reviews.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        reviews.forEach { review ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            text = review.reviewerName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "★ ${review.overallRating}.0 • ${ContactActions.formatRelativeTime(review.createdAt)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = AmberWarning
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        MiniTraitBadge(Icons.Rounded.SentimentSatisfied, "Behavior ${review.behaviorRating}/5")
                        MiniTraitBadge(Icons.Rounded.Favorite, "Goodness ${review.goodnessRating}/5")
                        MiniTraitBadge(Icons.Rounded.Shield, "Safety ${review.safetyRating}/5")
                    }
                    if (review.comment.isNotBlank()) {
                        Text(
                            text = review.comment,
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
private fun ComplaintSection(
    complaints: List<ComplaintEntity>,
    defaultUserName: String,
    defaultUserEmail: String,
    onSubmitComplaint: (String, String, String, String, String) -> Unit,
    onEmailComplaintCopy: (String, String, String, String, String) -> Unit
) {
    var reporterName by remember(defaultUserName) { mutableStateOf(defaultUserName) }
    var reporterEmail by remember(defaultUserEmail) { mutableStateOf(defaultUserEmail) }
    var selectedCategory by remember { mutableStateOf(complaintCategories.first()) }
    var selectedSeverity by remember { mutableStateOf("Medium") }
    var description by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DangerContainer.copy(alpha = 0.4f),
        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "File a Safety or Behavior Complaint",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = DangerRed
            )
            Text(
                text = "Complaints are saved immediately to the Admin Dashboard for action and follow-up.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text("Issue Category", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                complaintCategories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DangerRed,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text("Severity", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                complaintSeverities.forEach { sev ->
                    val sevColor = when (sev) {
                        "Urgent" -> DangerRed
                        "Medium" -> AmberWarning
                        else -> Emerald
                    }
                    FilterChip(
                        selected = selectedSeverity == sev,
                        onClick = { selectedSeverity = sev },
                        label = { Text(sev) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = sevColor,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            OutlinedTextField(
                value = reporterName,
                onValueChange = { reporterName = it },
                label = { Text("Your Name") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("complaint_name_input")
            )

            OutlinedTextField(
                value = reporterEmail,
                onValueChange = { reporterEmail = it },
                label = { Text("Your Email (optional for follow-up)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("complaint_email_input")
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    showError = false
                },
                label = { Text("Describe what happened *") },
                placeholder = { Text("Include date, time, route, and details so admin can take action.") },
                isError = showError && description.isBlank(),
                supportingText = if (showError && description.isBlank()) {
                    { Text("Please describe the complaint") }
                } else null,
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("complaint_description_input")
            )

            Button(
                onClick = {
                    if (description.isBlank()) {
                        showError = true
                    } else {
                        onSubmitComplaint(
                            reporterName.ifBlank { "Anonymous Reporter" },
                            reporterEmail.trim(),
                            selectedCategory,
                            selectedSeverity,
                            description.trim()
                        )
                        description = ""
                        showError = false
                    }
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("submit_complaint_button")
            ) {
                Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Submit Complaint to Admin")
            }

            OutlinedButton(
                onClick = {
                    if (description.isBlank()) {
                        showError = true
                    } else {
                        onEmailComplaintCopy(
                            reporterName.ifBlank { "Anonymous Reporter" },
                            reporterEmail.trim(),
                            selectedCategory,
                            selectedSeverity,
                            description.trim()
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("email_complaint_copy_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Email Copy of Complaint")
            }
        }
    }

    if (complaints.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            text = "Complaints History (${complaints.size})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        complaints.forEach { item ->
            val (statusBg, statusFg) = when (item.status) {
                "RESOLVED" -> EmeraldContainer to OnEmeraldContainer
                "IN_REVIEW" -> AmberContainer to AmberWarning
                else -> DangerContainer to DangerRed
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
                            text = "${item.category} (${item.severity})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(shape = RoundedCornerShape(50), color = statusBg) {
                            Text(
                                text = item.status.replace("_", " "),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusFg
                            )
                        }
                    }
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (item.adminNote.isNotBlank()) {
                        Text(
                            text = "Admin Note: ${item.adminNote}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Emerald
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RatingBreakdownBar(label: String, avg: Float, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
            Text(
                text = String.format(Locale.US, "%.1f / 5", avg),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
        LinearProgressIndicator(
            progress = { (avg / 5f).coerceIn(0f, 1f) },
            color = color,
            trackColor = color.copy(alpha = 0.18f),
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun StarRatingRow(
    label: String,
    rating: Int,
    onSelect: (Int) -> Unit,
    tagPrefix: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(text = "$rating/5", style = MaterialTheme.typography.labelSmall, color = AmberWarning, fontWeight = FontWeight.Bold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (star in 1..5) {
                IconButton(
                    onClick = { onSelect(star) },
                    modifier = Modifier.testTag("${tagPrefix}_$star")
                ) {
                    Icon(
                        imageVector = if (star <= rating) Icons.Rounded.Star else Icons.Outlined.StarOutline,
                        contentDescription = "$label $star stars",
                        tint = if (star <= rating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniTraitBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Emerald, modifier = Modifier.size(13.dp))
            Text(text = text, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium)
        }
    }
}
