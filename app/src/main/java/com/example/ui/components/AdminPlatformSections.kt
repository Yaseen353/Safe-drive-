package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.util.AdminCryptoVault
import com.example.ui.util.TrialPolicy

@Composable
fun AdminWalletsAndTrialsSection(
    allTransactions: List<WalletTransactionEntity>,
    allUserAccounts: List<UserAccountEntity>,
    totalCommissionPkr: Int,
    onApproveTopUp: (WalletTransactionEntity) -> Unit,
    onRejectTopUp: (WalletTransactionEntity) -> Unit,
    onExtendTrial: (UserAccountEntity, Int) -> Unit,
    onToggleTrial: (UserAccountEntity, Boolean) -> Unit
) {
    val pendingTopUps = allTransactions.filter { it.txType == "TOP_UP" && it.status == "PENDING" }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Summary card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
            border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Platform 2% Commission Earned",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF065F46)
                    )
                    Text(
                        text = "${pendingTopUps.size} pending top-up(s) • ${allUserAccounts.size} registered accounts",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF047857)
                    )
                }
                Text(
                    text = "PKR %,d".format(totalCommissionPkr),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF047857)
                )
            }
        }

        Text("Pending Wallet Top-Ups (${pendingTopUps.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (pendingTopUps.isEmpty()) {
            Text(
                text = "No pending JazzCash, EasyPaisa, or Bank top-up requests right now.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            pendingTopUps.forEach { tx ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = "${tx.userName.ifBlank { tx.userEmail }} (${tx.userRole})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "PKR ${tx.amountPkr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF047857)
                            )
                        }
                        Text(
                            text = "${tx.paymentMethod} • Tx ID: ${tx.referenceCode}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Hash: ${AdminCryptoVault.formatShortHash(tx.txHash)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApproveTopUp(tx) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve & Seal")
                            }
                            OutlinedButton(
                                onClick = { onRejectTopUp(tx) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }

        Text("User 30-Day Free Trials (${allUserAccounts.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        if (allUserAccounts.isEmpty()) {
            Text(
                text = "Newly signed up Passengers, Drivers, and Restaurant Owners appear here automatically with 30 days FREE (0% commission).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            allUserAccounts.forEach { acct ->
                val active = TrialPolicy.isTrialActive(acct.trialEndsAt, acct.trialEnabled)
                val daysLeft = TrialPolicy.daysRemaining(acct.trialEndsAt, acct.trialEnabled)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${acct.fullName} (${acct.role})",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${acct.email} • Wallet: PKR ${acct.walletBalancePkr}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = acct.trialEnabled,
                                onCheckedChange = { onToggleTrial(acct, it) }
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = if (active) Color(0xFFFEF3C7) else Color(0xFFF3F4F6),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (active) "Free Trial: $daysLeft days left (0%)" else "2% Standard Plan",
                                    color = if (active) Color(0xFF92400E) else Color(0xFF374151),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            TextButton(onClick = { onExtendTrial(acct, 30) }) {
                                Text("+30 Days Free")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAdsAndTicketsSection(
    banners: List<SponsoredBannerEntity>,
    tickets: List<SupportTicketEntity>,
    sosBookings: List<BookingInquiryEntity>,
    onAddBanner: (title: String, subtitle: String, imageUrl: String, placement: String, targetType: String, targetValue: String) -> Unit,
    onApproveBanner: (SponsoredBannerEntity) -> Unit,
    onToggleBanner: (SponsoredBannerEntity, Boolean) -> Unit,
    onDeleteBanner: (SponsoredBannerEntity) -> Unit,
    onResolveTicket: (SupportTicketEntity) -> Unit,
    onClearSos: (BookingInquiryEntity) -> Unit
) {
    var showAddBanner by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Red-Flagged SOS Alerts
        if (sosBookings.isNotEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = BorderStroke(2.dp, Color(0xFFDC2626)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFDC2626))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ACTIVE SOS EMERGENCY ALERTS (${sosBookings.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF991B1B)
                        )
                    }
                    sosBookings.forEach { booking ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${booking.parentName} — Driver: ${booking.driverName}",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF7F1D1D),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "${booking.vehicleLabel} • ${booking.pickupLocation} → ${booking.schoolName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF991B1B)
                                )
                            }
                            TextButton(onClick = { onClearSos(booking) }) {
                                Text("Clear", color = Color(0xFFDC2626))
                            }
                        }
                    }
                }
            }
        }

        // Sponsored Banners Manager
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ads & Sponsored Banners (${banners.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Button(onClick = { showAddBanner = true }) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Add Banner")
            }
        }

        banners.forEach { banner ->
            Card(
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    1.dp,
                    if (banner.approvalStatus == "PENDING") Color(0xFFD97706) else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(banner.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                            Text(
                                text = "${banner.placement} • Views: ${banner.viewsCount} • Clicks: ${banner.clicksCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = banner.isActive,
                            onCheckedChange = { onToggleBanner(banner, it) }
                        )
                        IconButton(onClick = { onDeleteBanner(banner) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete banner", tint = Color(0xFFDC2626))
                        }
                    }
                    if (banner.approvalStatus == "PENDING") {
                        Button(
                            onClick = { onApproveBanner(banner) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Approve Restaurant Boost (Paid PKR ${banner.feePaidPkr})")
                        }
                    }
                }
            }
        }

        // User Support Tickets ("Help & Report Issue")
        val openTickets = tickets.count { it.status == "OPEN" }
        Text(
            text = "Help & Issue Tickets ($openTickets Open / ${tickets.size} Total)",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
        if (tickets.isEmpty()) {
            Text(
                text = "No support tickets submitted yet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            tickets.forEach { ticket ->
                val resolved = ticket.status == "RESOLVED"
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (resolved) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${ticket.issueType} • ${ticket.userName} (${ticket.userRole})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = if (resolved) Color(0xFFECFDF5) else Color(0xFFFEF3C7),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = ticket.status,
                                    color = if (resolved) Color(0xFF047857) else Color(0xFF92400E),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(ticket.message, style = MaterialTheme.typography.bodySmall)
                        if (!resolved) {
                            OutlinedButton(
                                onClick = { onResolveTicket(ticket) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Mark as Resolved")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddBanner) {
        var title by remember { mutableStateOf("") }
        var subtitle by remember { mutableStateOf("") }
        var imageUrl by remember { mutableStateOf("") }
        var targetValue by remember { mutableStateOf("") }
        var placement by remember { mutableStateOf("PASSENGER_HOME") }

        AlertDialog(
            onDismissRequest = { showAddBanner = false },
            title = { Text("Add Sponsored Banner", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Ad Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Short Offer Text") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Banner Image URL (optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = targetValue, onValueChange = { targetValue = it }, label = { Text("Target Restaurant ID or Link") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("PASSENGER_HOME" to "Home", "DRIVER_DASHBOARD" to "Driver", "RESTAURANT_TAB" to "Food").forEach { (key, label) ->
                            FilterChip(
                                selected = placement == key,
                                onClick = { placement = key },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddBanner(title, subtitle, imageUrl, placement, if (targetValue.startsWith("http")) "LINK" else "RESTAURANT", targetValue)
                        showAddBanner = false
                    },
                    enabled = title.trim().length >= 3
                ) {
                    Text("Publish Banner")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddBanner = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AdminSecurityAlertsSection(
    alerts: List<com.example.data.local.SecurityAlertEntity>,
    accounts: List<UserAccountEntity>,
    onResolveAlert: (com.example.data.local.SecurityAlertEntity) -> Unit,
    onToggleFreeze: (email: String, name: String, freeze: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Security & Fraud Alerts (${alerts.count { !it.isResolved }} Active)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (alerts.isEmpty()) {
            Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "All clear! No suspicious logins, lockouts, or tampered wallet alerts recorded.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            alerts.forEach { alert ->
                val isHigh = alert.severity == "HIGH"
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when {
                            alert.isResolved -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                            isHigh -> Color(0xFFFEF2F2)
                            else -> Color(0xFFFEF3C7).copy(alpha = 0.65f)
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (!alert.isResolved && isHigh) Color(0xFFEF4444) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = alert.alertType.replace("_", " "),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isHigh && !alert.isResolved) Color(0xFF991B1B) else Color(0xFF1E293B)
                            )
                            Text(
                                text = if (alert.isResolved) "Resolved" else alert.severity,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (alert.isResolved) Color(0xFF009E8B) else Color(0xFFDC2626)
                            )
                        }
                        if (alert.targetEmail.isNotBlank() || alert.targetName.isNotBlank()) {
                            Text(
                                text = "${alert.targetName.ifBlank { "User" }} • ${alert.targetEmail}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(alert.message, style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (!alert.isResolved) {
                                OutlinedButton(
                                    onClick = { onResolveAlert(alert) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Mark Resolved")
                                }
                            }
                            if (alert.targetEmail.isNotBlank()) {
                                val matchingAcct = accounts.firstOrNull { it.email.equals(alert.targetEmail, ignoreCase = true) }
                                if (matchingAcct != null) {
                                    Button(
                                        onClick = {
                                            onToggleFreeze(matchingAcct.email, matchingAcct.fullName, !matchingAcct.isFrozen)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (matchingAcct.isFrozen) Color(0xFF00BFA6) else Color(0xFFEF4444)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (matchingAcct.isFrozen) "Unfreeze" else "Freeze Account",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Account Freeze Controls
        if (accounts.isNotEmpty()) {
            Text(
                text = "Registered Accounts (${accounts.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            accounts.forEach { acct ->
                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${acct.fullName} (${acct.role})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = acct.email + if (acct.isFrozen) " • FROZEN" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (acct.isFrozen) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleFreeze(acct.email, acct.fullName, !acct.isFrozen) }
                        ) {
                            Text(if (acct.isFrozen) "Unfreeze" else "Freeze")
                        }
                    }
                }
            }
        }
    }
}

