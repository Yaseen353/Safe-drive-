package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.data.local.FoodOrderEntity
import com.example.data.local.MessageLogEntity
import com.example.data.local.SafetyMediaEntity
import com.example.ui.theme.FairGoAmberContainer
import com.example.ui.theme.FairGoAmberDark
import com.example.ui.theme.FairGoBorder
import com.example.ui.theme.FairGoCoralContainer
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoInkMuted
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintDark
import com.example.ui.theme.FairGoMintTint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.theme.FairGoWhite
import com.example.ui.theme.OnFairGoMintContainer
import com.example.ui.util.FairGoMessageRouter
import com.example.ui.util.FairGoPrivacyUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Super Admin-Only tab content ("Messages & Vault").
 * Strictly hidden when Sub-Admin Mod View is active.
 * Contains:
 * 1. Unmasked Identity Lookup by Invoice Number or Captain ID (ONLY place full CNIC/phone/address appear)
 * 2. TextBee Android SMS Gateway & WhatsApp Webhook config + live `/api/messages/webhook` tester
 * 3. Live Incoming/Outgoing SMS & WhatsApp Message & Invoice Logs
 * 4. Safety Media & SOS Vault (10s videos, voice notes, silent SOS) searchable by Invoice Number
 * 5. 6-Month Hisab-Kitab & Accounting Ledger filtered by Invoice No, PAX-, FG-CAP-, or RES-
 */
@Composable
fun AdminMessageLogsSection(
    drivers: List<DriverEntity>,
    inquiries: List<BookingInquiryEntity>,
    foodOrders: List<FoodOrderEntity>,
    messageLogs: List<MessageLogEntity>,
    safetyMedia: List<SafetyMediaEntity>,
    smsGatewayUrl: String,
    smsGatewayDeviceId: String,
    smsGatewayApiKey: String,
    whatsappWebhookUrl: String,
    onSaveGatewayConfig: (smsUrl: String, deviceId: String, apiKey: String, whatsappUrl: String) -> Unit,
    onProcessWebhookCommand: (rawMessage: String, channel: String) -> Unit,
    onUpdateMediaDecision: (SafetyMediaEntity, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    val sixMonthsAgoMs = remember { System.currentTimeMillis() - 180L * 24L * 60L * 60L * 1000L }

    var vaultQuery by remember { mutableStateOf("") }
    var smsUrl by remember(smsGatewayUrl) { mutableStateOf(smsGatewayUrl) }
    var deviceId by remember(smsGatewayDeviceId) { mutableStateOf(smsGatewayDeviceId) }
    var apiKey by remember(smsGatewayApiKey) { mutableStateOf(smsGatewayApiKey) }
    var waUrl by remember(whatsappWebhookUrl) { mutableStateOf(whatsappWebhookUrl) }
    var webhookCommand by remember { mutableStateOf("") }
    var webhookChannel by remember { mutableStateOf("SMS_TEXTBEE") }

    val q = vaultQuery.trim().uppercase()

    // 1. Unmasked Identity Lookup match (Owner-only!)
    val lookupRide = remember(inquiries, q) {
        if (q.isEmpty()) null else inquiries.firstOrNull {
            it.invoiceNumber.equals(q, true) ||
                FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt).equals(q, true) ||
                it.captainCode.equals(q, true) ||
                FairGoPrivacyUtils.captainId(it.driverId).equals(q, true)
        }
    }
    val lookupDriver = remember(drivers, lookupRide, q) {
        if (q.isEmpty()) null else drivers.firstOrNull { d ->
            FairGoPrivacyUtils.captainId(d.id).equals(q, true) ||
                FairGoPrivacyUtils.shortCaptainToken(d.id).equals(q, true) ||
                (lookupRide != null && d.id == lookupRide.driverId)
        }
    }

    // Strict 20-item pagination for zero UI hang on large 6-month histories & SMS logs
    val pageSize = 20
    var logsLimit by remember(q) { mutableIntStateOf(pageSize) }
    var mediaLimit by remember(q) { mutableIntStateOf(pageSize) }
    var invoiceLimit by remember(q) { mutableIntStateOf(pageSize) }
    var isHydrating by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(120L)
        isHydrating = false
    }

    // Filtered logs & media
    val allFilteredLogs = remember(messageLogs, q) {
        if (q.isEmpty()) messageLogs
        else messageLogs.filter {
            it.invoiceNumber.contains(q, true) ||
                it.maskedTargetId.contains(q, true) ||
                it.eventType.contains(q, true) ||
                it.messageBody.contains(q, true)
        }
    }
    val filteredLogs = remember(allFilteredLogs, logsLimit) {
        allFilteredLogs.take(logsLimit)
    }
    val allFilteredMedia = remember(safetyMedia, q) {
        if (q.isEmpty()) safetyMedia
        else safetyMedia.filter {
            it.invoiceNumber.contains(q, true) ||
                it.captainCode.contains(q, true) ||
                it.passengerCode.contains(q, true) ||
                it.mediaType.contains(q, true)
        }
    }
    val filteredMedia = remember(allFilteredMedia, mediaLimit) {
        allFilteredMedia.take(mediaLimit)
    }

    // 6-Month Hisab-Kitab totals
    val sixMonthRides = remember(inquiries, q, sixMonthsAgoMs) {
        inquiries.filter { it.createdAt >= sixMonthsAgoMs }.filter {
            if (q.isEmpty()) true else {
                it.invoiceNumber.contains(q, true) ||
                    FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt).contains(q, true) ||
                    it.captainCode.contains(q, true) ||
                    it.passengerCode.contains(q, true)
            }
        }
    }
    val sixMonthFood = remember(foodOrders, q, sixMonthsAgoMs) {
        foodOrders.filter { it.createdAt >= sixMonthsAgoMs }.filter {
            if (q.isEmpty()) true else {
                it.invoiceNumber.contains(q, true) ||
                    FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt, true).contains(q, true) ||
                    it.captainCode.contains(q, true) ||
                    it.restaurantCode.contains(q, true) ||
                    it.pickupToken.contains(q, true)
            }
        }
    }
    val pagedRideInvoices = remember(sixMonthRides, invoiceLimit) {
        sixMonthRides.take(invoiceLimit)
    }
    val rideGrossPkr = sixMonthRides.sumOf { it.completedFarePkr }
    val rideCommPkr = sixMonthRides.sumOf { it.commissionPkr }
    val foodGrossPkr = sixMonthFood.sumOf { it.totalAmountPkr }
    val foodCommPkr = sixMonthFood.sumOf { it.commissionPkr }

    if (isHydrating) {
        FairGoSkeletonList(count = 4, modifier = modifier.padding(vertical = 8.dp))
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Universal search bar for Invoice No, Captain ID, Passenger Token, Restaurant Code
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FairGoSlateDeep),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, tint = FairGoMint)
                    Column {
                        Text(
                            text = "Super Admin Identity Vault & Router",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FairGoWhite
                        )
                        Text(
                            text = "Endpoint: ${FairGoMessageRouter.WEBHOOK_ROUTE} • Full PII unlocked for Owner ONLY",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoMint.copy(alpha = 0.85f)
                        )
                    }
                }
                OutlinedTextField(
                    value = vaultQuery,
                    onValueChange = { vaultQuery = it },
                    placeholder = { Text("Search FG-2026-..., FG-CAP-..., PAX-..., RES-...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_vault_search_input")
                )

                if (lookupDriver != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FairGoAmberContainer,
                        border = BorderStroke(1.dp, FairGoAmberDark.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "UNMASKED OWNER RECORD • ${FairGoPrivacyUtils.captainId(lookupDriver.id)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = FairGoAmberDark
                            )
                            Text("Full Legal Name: ${lookupDriver.fullName}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = FairGoSlate)
                            Text("Unmasked CNIC: ${lookupDriver.cnicNumber.ifBlank { "Not supplied" }}", style = MaterialTheme.typography.bodySmall, color = FairGoSlate)
                            Text("Personal Phone: ${lookupDriver.phoneNumber}", style = MaterialTheme.typography.bodySmall, color = FairGoSlate)
                            Text("Home Address: ${lookupDriver.homeAddress.ifBlank { "Not supplied" }}", style = MaterialTheme.typography.bodySmall, color = FairGoSlate)
                            if (lookupRide != null) {
                                Text("Matched Invoice: ${lookupRide.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(lookupRide.id, lookupRide.createdAt) }} • Parent Phone: ${lookupRide.contactNumber}", style = MaterialTheme.typography.labelSmall, color = FairGoSlate)
                            }
                        }
                    }
                }
            }
        }

        // 2. 6-Month Hisab-Kitab & Accounting Vault
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FairGoWhite),
            border = BorderStroke(1.dp, FairGoBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_six_month_hisab_card")
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = FairGoMintDark)
                    Text("6-Month Hisab-Kitab & History", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FairGoSlate)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = RoundedCornerShape(12.dp), color = FairGoMintTint, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Rides (${sixMonthRides.size})", style = MaterialTheme.typography.labelSmall, color = OnFairGoMintContainer)
                            Text("PKR $rideGrossPkr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = FairGoSlate)
                            Text("Comm: PKR $rideCommPkr", style = MaterialTheme.typography.labelSmall, color = FairGoMintDark)
                        }
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = FairGoSoftGrey, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text("Food Orders (${sixMonthFood.size})", style = MaterialTheme.typography.labelSmall, color = FairGoInkMuted)
                            Text("PKR $foodGrossPkr", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = FairGoSlate)
                            Text("Comm: PKR $foodCommPkr", style = MaterialTheme.typography.labelSmall, color = FairGoInkMuted)
                        }
                    }
                }
                if (pagedRideInvoices.isNotEmpty()) {
                    HorizontalDivider(color = FairGoBorder)
                    Text(
                        text = "Recent Invoices (20/page)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = FairGoInkMuted
                    )
                    pagedRideInvoices.forEach { ride ->
                        val inv = ride.invoiceNumber.ifBlank {
                            FairGoPrivacyUtils.invoiceNumber(ride.id, ride.createdAt)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$inv • ${ride.captainCode.ifBlank { "CAP" }}",
                                style = MaterialTheme.typography.labelSmall,
                                color = FairGoSlate
                            )
                            Text(
                                text = "PKR ${ride.completedFarePkr} (comm ${ride.commissionPkr})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = FairGoMintDark
                            )
                        }
                    }
                    FairGoLoadMoreButton(
                        shownCount = pagedRideInvoices.size,
                        totalCount = sixMonthRides.size,
                        labelPrefix = "Load More Invoices",
                        pageSize = pageSize,
                        tag = "load_more_invoices_btn",
                        onLoadMore = { invoiceLimit += pageSize }
                    )
                }
            }
        }

        // 3. TextBee SMS & WhatsApp Gateway config + Live Webhook Tester
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FairGoWhite),
            border = BorderStroke(1.dp, FairGoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Hub, contentDescription = null, tint = FairGoMintDark)
                    Text("TextBee SMS & WhatsApp Gateway", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FairGoSlate)
                }
                OutlinedTextField(
                    value = smsUrl,
                    onValueChange = { smsUrl = it },
                    label = { Text("TextBee SMS Gateway URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = deviceId,
                        onValueChange = { deviceId = it },
                        label = { Text("Device ID") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("Runtime API Key") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = waUrl,
                    onValueChange = { waUrl = it },
                    label = { Text("WhatsApp Webhook URL (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { onSaveGatewayConfig(smsUrl, deviceId, apiKey, waUrl) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("save_gateway_config_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Gateway Settings")
                }

                HorizontalDivider(color = FairGoBorder)

                Text(
                    text = "Test Incoming Command (${FairGoMessageRouter.WEBHOOK_ROUTE})",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = FairGoSlate
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = webhookChannel == "SMS_TEXTBEE",
                        onClick = { webhookChannel = "SMS_TEXTBEE" },
                        label = { Text("TextBee SMS") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                    FilterChip(
                        selected = webhookChannel == "WHATSAPP",
                        onClick = { webhookChannel = "WHATSAPP" },
                        label = { Text("WhatsApp") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
                OutlinedTextField(
                    value = webhookCommand,
                    onValueChange = { webhookCommand = it },
                    placeholder = { Text("RIDE Qasimabad TO Saddar | STATUS FG-... | STOP FG-... | SOS FG-...") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_webhook_command_input")
                )
                Button(
                    onClick = {
                        onProcessWebhookCommand(webhookCommand, webhookChannel)
                        webhookCommand = ""
                    },
                    enabled = webhookCommand.isNotBlank(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("admin_run_webhook_command_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = FairGoMint, contentColor = FairGoSlateDeep),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Process Webhook Command", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 4. Safety Media & SOS Vault
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FairGoWhite),
            border = BorderStroke(1.dp, FairGoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = FairGoCoralSos)
                    Text("Safety Media & SOS Vault (${allFilteredMedia.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FairGoSlate)
                }
                if (filteredMedia.isEmpty()) {
                    Text("No 10s videos, voice notes, or silent SOS records yet.", style = MaterialTheme.typography.bodySmall, color = FairGoInkMuted)
                } else {
                    filteredMedia.forEach { media ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (media.status == "SOS_ACTIVE") FairGoCoralContainer else FairGoSoftGrey,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${media.mediaType} • ${media.invoiceNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (media.status == "SOS_ACTIVE") FairGoCoralSos else FairGoSlate
                                    )
                                    Text(media.status, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = FairGoMintDark)
                                }
                                Text(
                                    text = "${media.captainCode} • ${media.passengerCode} • ${dateFmt.format(Date(media.createdAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FairGoInkMuted
                                )
                                if (media.notes.isNotBlank()) {
                                    Text(media.notes, style = MaterialTheme.typography.bodySmall, color = FairGoSlate)
                                }
                                if (media.status == "SOS_ACTIVE") {
                                    OutlinedButton(
                                        onClick = { onUpdateMediaDecision(media, "RESOLVED", "Reviewed by Admin Safety Team") },
                                        modifier = Modifier.heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Mark SOS Reviewed")
                                    }
                                }
                            }
                        }
                    }
                    FairGoLoadMoreButton(
                        shownCount = filteredMedia.size,
                        totalCount = allFilteredMedia.size,
                        labelPrefix = "Load More Media",
                        pageSize = pageSize,
                        tag = "load_more_media_btn",
                        onLoadMore = { mediaLimit += pageSize }
                    )
                }
            }
        }

        // 5. Live Privacy-Shielded SMS & WhatsApp Logs
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = FairGoWhite),
            border = BorderStroke(1.dp, FairGoBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, tint = FairGoMintDark)
                    Text("Live Messages & Invoices (${allFilteredLogs.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = FairGoSlate)
                }
                if (filteredLogs.isEmpty()) {
                    Text("Automated SMS/WhatsApp alerts will appear here as rides and food orders run.", style = MaterialTheme.typography.bodySmall, color = FairGoInkMuted)
                } else {
                    filteredLogs.forEach { log ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = FairGoSoftGrey,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${log.direction} • ${log.channel} • ${log.recipientRole}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = FairGoSlate
                                    )
                                    Text(
                                        text = log.deliveryStatus,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (log.deliveryStatus == "FAILED") FairGoCoralSos else FairGoMintDark
                                    )
                                }
                                Text(
                                    text = "${log.invoiceNumber} → ${log.maskedTargetId} • OTP: ${log.otpStatus}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnFairGoMintContainer
                                )
                                Text(
                                    text = log.messageBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = FairGoSlate,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dateFmt.format(Date(log.createdAt)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FairGoInkMuted
                                )
                            }
                        }
                    }
                    FairGoLoadMoreButton(
                        shownCount = filteredLogs.size,
                        totalCount = allFilteredLogs.size,
                        labelPrefix = "Load More Logs",
                        pageSize = pageSize,
                        tag = "load_more_sms_logs_btn",
                        onLoadMore = { logsLimit += pageSize }
                    )
                }
            }
        }
    }
}
