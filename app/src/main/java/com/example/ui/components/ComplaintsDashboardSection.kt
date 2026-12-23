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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.ComplaintEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions

@Composable
fun ComplaintFilterHeader(
    selectedFilter: String,
    complaints: List<ComplaintEntity>,
    onSelectFilter: (String) -> Unit
) {
    val filters = listOf("All", "OPEN", "IN_REVIEW", "RESOLVED")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        filters.forEach { status ->
            val label = when (status) {
                "OPEN" -> "Open (${complaints.count { it.status == "OPEN" }})"
                "IN_REVIEW" -> "In Review (${complaints.count { it.status == "IN_REVIEW" }})"
                "RESOLVED" -> "Resolved (${complaints.count { it.status == "RESOLVED" }})"
                else -> "All (${complaints.size})"
            }
            FilterChip(
                selected = selectedFilter == status,
                onClick = { onSelectFilter(status) },
                label = { Text(label, maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = if (status == "OPEN") DangerRed else MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("complaint_filter_${status.lowercase()}")
            )
        }
    }
}

@Composable
fun EmptyComplaintsCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = Emerald,
                modifier = Modifier.size(40.dp)
            )
            Text(
                text = "No safety complaints here",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "When parents or passengers report behavior, fare, or safety concerns from any driver card, they appear here for admin follow-up.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun AdminComplaintCard(
    complaint: ComplaintEntity,
    onUpdateStatus: (status: String, adminNote: String) -> Unit
) {
    var noteInput by remember(complaint.id, complaint.adminNote) { mutableStateOf(complaint.adminNote) }
    val (statusBg, statusFg) = when (complaint.status) {
        "RESOLVED" -> EmeraldContainer to OnEmeraldContainer
        "IN_REVIEW" -> AmberContainer to AmberWarning
        else -> DangerContainer to DangerRed
    }
    val severityColor = when (complaint.severity) {
        "Urgent" -> DangerRed
        "Medium" -> AmberWarning
        else -> Emerald
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_complaint_card_${complaint.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (complaint.status == "OPEN" && complaint.severity == "Urgent") 1.5.dp else 1.dp,
            color = if (complaint.status == "OPEN" && complaint.severity == "Urgent") DangerRed else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReportProblem,
                            contentDescription = complaint.category,
                            tint = severityColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = complaint.category,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Driver: ${complaint.driverName} • ${ContactActions.formatRelativeTime(complaint.createdAt)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = statusBg) {
                    Text(
                        text = complaint.status.replace("_", " "),
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusFg
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = severityColor.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "Severity: ${complaint.severity} • Reported by ${complaint.reporterName}",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = severityColor
                )
            }

            Text(
                text = complaint.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("Admin Resolution Note") },
                placeholder = { Text("e.g., Called driver & warned, refunded fare, verified CCTV.") },
                minLines = 1,
                maxLines = 3,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("complaint_admin_note_${complaint.id}")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (complaint.status != "IN_REVIEW") {
                    OutlinedButton(
                        onClick = { onUpdateStatus("IN_REVIEW", noteInput.trim()) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("complaint_mark_review_${complaint.id}")
                    ) {
                        Icon(Icons.Rounded.HourglassTop, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("In Review", maxLines = 1)
                    }
                }
                if (complaint.status != "RESOLVED") {
                    Button(
                        onClick = { onUpdateStatus("RESOLVED", noteInput.trim()) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("complaint_mark_resolved_${complaint.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resolve", maxLines = 1)
                    }
                }
            }
        }
    }
}
