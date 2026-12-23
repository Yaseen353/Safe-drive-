package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AdminPaymentAccount
import com.example.data.AdminSecurityVaultInfo
import com.example.data.ManagedPaymentAccount
import com.example.data.PendingPaymentProof
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.components.AcBadge
import com.example.ui.components.AdminAdsAndTicketsSection
import com.example.ui.components.AdminPaymentAccountsSection
import com.example.ui.components.AdminSecurityAlertsSection
import com.example.ui.components.AdminSecurityDialog
import com.example.ui.components.AdminWalletsAndTrialsSection
import com.example.ui.components.DriverAvatar
import com.example.ui.components.EditDriverAdminDialog
import com.example.ui.components.PendingVerificationBadge
import com.example.ui.components.PlateNumberChip
import com.example.ui.components.VerificationReviewSheet
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.driverTrialDaysLeft
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.AiFaceMatchResult
import com.example.ui.util.AiKycState
import com.example.ui.util.ContactActions
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPanelScreen(
    allDrivers: List<DriverEntity>,
    aiKycState: AiKycState,
    onApproveDriver: (DriverEntity) -> Unit,
    onToggleVerifiedBadge: (DriverEntity, Boolean) -> Unit,
    onEditDriver: (
        driver: DriverEntity,
        fullName: String,
        phoneNumber: String,
        email: String,
        vehicleType: String,
        vehicleModel: String,
        registrationNumber: String,
        primaryArea: String,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String,
        totalSeats: Int,
        availableSeats: Int,
        monthlyFeePkr: Int,
        isAc: Boolean,
        cnicNumber: String,
        licenseNumber: String,
        homeAddress: String
    ) -> Unit,
    onDeleteDriver: (DriverEntity) -> Unit,
    onRunAiKyc: (DriverEntity) -> Unit,
    onResetAiKyc: () -> Unit,
    adminReportEmail: String = "",
    onSaveAdminReportEmail: (String) -> Unit = {},
    adminPaymentAccount: AdminPaymentAccount = AdminPaymentAccount(),
    onSaveAdminPaymentAccount: (AdminPaymentAccount) -> Unit = {},
    onApprovePayment: (DriverEntity) -> Unit = {},
    onRejectPayment: (DriverEntity) -> Unit = {},
    onRerunPaymentAiCheck: (DriverEntity, AdminPaymentAccount) -> Unit = { _, _ -> },
    vaultInfo: AdminSecurityVaultInfo = AdminSecurityVaultInfo(),
    onSaveVault: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraHint: String,
        extraAnswer: String,
        faceReferencePath: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onVerifyAnswers: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraAnswer: String
    ) -> Boolean = { _, _, _, _, _, _ -> false },
    onVerifyFaceMatch: suspend (referencePath: String, liveSelfiePath: String) -> AiFaceMatchResult = { _, _ ->
        AiFaceMatchResult(false, false, 0, "Not available")
    },
    onUpdateAdminPin: (String) -> Unit = {},
    allWalletTransactions: List<WalletTransactionEntity> = emptyList(),
    allUserAccounts: List<UserAccountEntity> = emptyList(),
    allSponsoredBanners: List<SponsoredBannerEntity> = emptyList(),
    allSupportTickets: List<SupportTicketEntity> = emptyList(),
    sosBookings: List<BookingInquiryEntity> = emptyList(),
    totalCommissionPkr: Int = 0,
    onApproveTopUp: (WalletTransactionEntity) -> Unit = {},
    onRejectTopUp: (WalletTransactionEntity) -> Unit = {},
    onExtendTrial: (UserAccountEntity, Int) -> Unit = { _, _ -> },
    onToggleTrial: (UserAccountEntity, Boolean) -> Unit = { _, _ -> },
    onAddBanner: (title: String, subtitle: String, imageUrl: String, placement: String, targetType: String, targetValue: String) -> Unit = { _, _, _, _, _, _ -> },
    onApproveBanner: (SponsoredBannerEntity) -> Unit = {},
    onToggleBanner: (SponsoredBannerEntity, Boolean) -> Unit = { _, _ -> },
    onDeleteBanner: (SponsoredBannerEntity) -> Unit = {},
    onResolveTicket: (SupportTicketEntity) -> Unit = {},
    onClearSos: (BookingInquiryEntity) -> Unit = {},
    allSecurityAlerts: List<com.example.data.local.SecurityAlertEntity> = emptyList(),
    onBulkApproveValid: () -> Unit = {},
    managedPaymentAccounts: List<ManagedPaymentAccount> = emptyList(),
    onSaveManagedPaymentAccounts: (List<ManagedPaymentAccount>) -> Unit = {},
    paymentProofs: List<PendingPaymentProof> = emptyList(),
    onApprovePaymentProof: (PendingPaymentProof) -> Unit = {},
    onRejectPaymentProof: (PendingPaymentProof) -> Unit = {},
    onResolveSecurityAlert: (com.example.data.local.SecurityAlertEntity) -> Unit = {},
    onToggleAccountFreeze: (email: String, name: String, freeze: Boolean) -> Unit = { _, _, _ -> },
    allInquiries: List<BookingInquiryEntity> = emptyList(),
    allFoodOrders: List<com.example.data.local.FoodOrderEntity> = emptyList(),
    allMessageLogs: List<com.example.data.local.MessageLogEntity> = emptyList(),
    allSafetyMedia: List<com.example.data.local.SafetyMediaEntity> = emptyList(),
    smsGatewayUrl: String = "",
    smsGatewayDeviceId: String = "",
    smsGatewayApiKey: String = "",
    whatsappWebhookUrl: String = "",
    onSaveGatewayConfig: (smsUrl: String, deviceId: String, apiKey: String, whatsappUrl: String) -> Unit = { _, _, _, _ -> },
    onProcessWebhookCommand: (rawMessage: String, channel: String) -> Unit = { _, _ -> },
    onUpdateMediaDecision: (com.example.data.local.SafetyMediaEntity, String, String) -> Unit = { _, _, _ -> },
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onLogout)
    val context = LocalContext.current

    val manualReviewDrivers = remember(allDrivers) { allDrivers.filter { it.approvalStatus == "PENDING" } }
    val aiAutoVerifiedDrivers = remember(allDrivers) {
        allDrivers.filter {
            it.approvalStatus == "APPROVED" &&
                it.verificationTier == com.example.ui.util.LicensePolicy.TIER_AI_PRE_VERIFIED
        }
    }
    val pendingDrivers = manualReviewDrivers
    val approvedDrivers = remember(allDrivers) { allDrivers.filter { it.approvalStatus == "APPROVED" } }
    var isSubAdminMode by remember { mutableStateOf(false) }
    val unresolvedAlertsCount = remember(allSecurityAlerts) { allSecurityAlerts.count { !it.isResolved } }
    val paymentQueueDrivers = remember(allDrivers) {
        allDrivers.sortedWith(
            compareByDescending<DriverEntity> { it.subscriptionStatus == "PAYMENT_PENDING" }
                .thenByDescending { it.paymentSubmittedAt }
        )
    }
    val pendingPaymentsCount = remember(allDrivers) {
        allDrivers.count { it.subscriptionStatus == "PAYMENT_PENDING" }
    }
    val verifiedCount = remember(allDrivers) { allDrivers.count { it.isVerified } }
    val aiRealCount = remember(allDrivers) { allDrivers.count { it.aiAuthenticityStatus == "LIKELY_REAL" } }
    val pendingTopUpCount = remember(allWalletTransactions) {
        allWalletTransactions.count { it.txType == "TOP_UP" && it.status == "PENDING" }
    }
    val openTicketCount = remember(allSupportTickets) {
        allSupportTickets.count { it.status == "OPEN" }
    }
    val aiFakeOrSuspiciousCount = remember(allDrivers) {
        allDrivers.count { it.aiAuthenticityStatus == "LIKELY_FAKE" || it.aiAuthenticityStatus == "SUSPICIOUS" }
    }

    var selectedTab by remember {
        mutableIntStateOf(
            when {
                sosBookings.isNotEmpty() -> 4
                pendingDrivers.isNotEmpty() -> 0
                pendingTopUpCount > 0 -> 3
                else -> 1
            }
        )
    } // 0 = Pending, 1 = Approved, 2 = Payments, 3 = Wallets & Trials, 4 = Ads & Tickets
    var editingDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var deletingDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var reviewingDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    var emailDraft by remember(adminReportEmail) { mutableStateOf(adminReportEmail) }
    var emailSavedNotice by remember { mutableStateOf(false) }

    var payBankDraft by remember(adminPaymentAccount) { mutableStateOf(adminPaymentAccount.bankOrWalletName) }
    var payTitleDraft by remember(adminPaymentAccount) { mutableStateOf(adminPaymentAccount.accountTitle) }
    var payNumberDraft by remember(adminPaymentAccount) { mutableStateOf(adminPaymentAccount.accountNumber) }
    var payFeeDraft by remember(adminPaymentAccount) { mutableStateOf(adminPaymentAccount.monthlyFeePkr.toString()) }
    var paySavedNotice by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header with Security & Logout Buttons
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = DeepBlue,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = "Admin Panel",
                            tint = Color.White,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Admin Panel",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "Private owner console",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        onClick = {
                            isSubAdminMode = !isSubAdminMode
                            if (isSubAdminMode && selectedTab > 2) selectedTab = 0
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSubAdminMode) AmberContainer else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.testTag("sub_admin_mode_toggle")
                    ) {
                        Text(
                            text = if (isSubAdminMode) "Mod View" else "Owner",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSubAdminMode) AmberWarning else DeepBlue,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    if (!isSubAdminMode) {
                        IconButton(
                            onClick = { showSecurityDialog = true },
                            modifier = Modifier.testTag("admin_security_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = "Change Admin Password & Security Vault",
                                tint = if (vaultInfo.isConfigured) Emerald else AmberWarning
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onLogout,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Logout from Admin Panel",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Logout", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary Counters
            item(key = "admin_counters") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminSummaryCounter(
                        label = "Total Drivers",
                        count = allDrivers.size,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    AdminSummaryCounter(
                        label = "Pending",
                        count = pendingDrivers.size,
                        containerColor = AmberContainer,
                        contentColor = AmberWarning,
                        modifier = Modifier.weight(1f)
                    )
                    AdminSummaryCounter(
                        label = "Verified",
                        count = verifiedCount,
                        containerColor = EmeraldContainer,
                        contentColor = OnEmeraldContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Security Vault Setup Banner if not yet configured
            if (!vaultInfo.isConfigured) {
                item(key = "admin_security_setup_prompt") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AmberContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = AmberWarning)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Protect Your Admin Password",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberWarning
                                )
                                Text(
                                    text = "Save your Face Photo, DOB, grandfather & mother passing details to lock password changes.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            TextButton(
                                onClick = { showSecurityDialog = true },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Setup", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Live AI Triage & Admin Report Email Settings
            item(key = "admin_ai_email_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Live AI Reports (Real: $aiRealCount • Flagged: $aiFakeOrSuspiciousCount • Payments: $pendingPaymentsCount)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = emailDraft,
                                onValueChange = { emailDraft = it; emailSavedNotice = false },
                                label = { Text("Admin Report Email") },
                                placeholder = { Text("you@example.com") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("admin_report_email_input")
                            )
                            Button(
                                onClick = {
                                    onSaveAdminReportEmail(emailDraft)
                                    emailSavedNotice = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(52.dp).testTag("admin_report_email_save_button")
                            ) {
                                Text(if (emailSavedNotice) "Saved" else "Save", maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Tabs: Pending | Approved | Payments | Wallets & Trials | Ads & Tickets
            item(key = "admin_tabs") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    PrimaryScrollableTabRow(
                        selectedTabIndex = selectedTab.coerceAtMost(if (isSubAdminMode) 2 else 7),
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        edgePadding = 8.dp
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            text = { Text("Needs Review (${manualReviewDrivers.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.height(48.dp).testTag("admin_tab_pending")
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            text = { Text("AI Verified (${aiAutoVerifiedDrivers.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.height(48.dp).testTag("admin_tab_ai_verified")
                        )
                        Tab(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            text = { Text("Approved (${approvedDrivers.size})", maxLines = 1, style = MaterialTheme.typography.labelMedium) },
                            modifier = Modifier.height(48.dp).testTag("admin_tab_approved")
                        )
                        if (!isSubAdminMode) {
                            Tab(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                text = {
                                    Text(
                                        text = if (pendingPaymentsCount > 0) "Payments • $pendingPaymentsCount" else "Payments",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("admin_tab_payments")
                            )
                            Tab(
                                selected = selectedTab == 4,
                                onClick = { selectedTab = 4 },
                                text = {
                                    Text(
                                        text = if (pendingTopUpCount > 0) "Wallets • $pendingTopUpCount" else "Wallets & Trials",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("admin_tab_wallets")
                            )
                            Tab(
                                selected = selectedTab == 5,
                                onClick = { selectedTab = 5 },
                                text = {
                                    val badge = if (sosBookings.isNotEmpty()) {
                                        "SOS (${sosBookings.size})"
                                    } else if (openTicketCount > 0) {
                                        "Ads & Tickets • $openTicketCount"
                                    } else {
                                        "Ads & Tickets"
                                    }
                                    Text(
                                        text = badge,
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (sosBookings.isNotEmpty()) DangerRed else Color.Unspecified
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("admin_tab_ads_tickets")
                            )
                            Tab(
                                selected = selectedTab == 6,
                                onClick = { selectedTab = 6 },
                                text = {
                                    Text(
                                        text = if (unresolvedAlertsCount > 0) "Security • $unresolvedAlertsCount" else "Security",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (unresolvedAlertsCount > 0) DangerRed else Color.Unspecified
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("admin_tab_security")
                            )
                            Tab(
                                selected = selectedTab == 7,
                                onClick = { selectedTab = 7 },
                                text = {
                                    Text(
                                        text = if (allMessageLogs.isNotEmpty()) "Vault (${allMessageLogs.size})" else "Messages & Vault",
                                        maxLines = 1,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                modifier = Modifier.height(48.dp).testTag("admin_tab_messages_vault")
                            )
                        }
                    }
                }
            }

            if (selectedTab == 7 && !isSubAdminMode) {
                item(key = "admin_messages_and_vault_section") {
                    com.example.ui.components.AdminMessageLogsSection(
                        drivers = allDrivers,
                        inquiries = allInquiries,
                        foodOrders = allFoodOrders,
                        messageLogs = allMessageLogs,
                        safetyMedia = allSafetyMedia,
                        smsGatewayUrl = smsGatewayUrl,
                        smsGatewayDeviceId = smsGatewayDeviceId,
                        smsGatewayApiKey = smsGatewayApiKey,
                        whatsappWebhookUrl = whatsappWebhookUrl,
                        onSaveGatewayConfig = onSaveGatewayConfig,
                        onProcessWebhookCommand = onProcessWebhookCommand,
                        onUpdateMediaDecision = onUpdateMediaDecision
                    )
                }
            }

            if (selectedTab == 6 && !isSubAdminMode) {
                item(key = "admin_security_alerts_center") {
                    AdminSecurityAlertsSection(
                        alerts = allSecurityAlerts,
                        accounts = allUserAccounts,
                        onResolveAlert = onResolveSecurityAlert,
                        onToggleFreeze = onToggleAccountFreeze
                    )
                }
            } else if (selectedTab == 4 && !isSubAdminMode) {
                item(key = "admin_wallets_and_trials") {
                    AdminWalletsAndTrialsSection(
                        allTransactions = allWalletTransactions,
                        allUserAccounts = allUserAccounts,
                        totalCommissionPkr = totalCommissionPkr,
                        onApproveTopUp = onApproveTopUp,
                        onRejectTopUp = onRejectTopUp,
                        onExtendTrial = onExtendTrial,
                        onToggleTrial = onToggleTrial
                    )
                }
            } else if (selectedTab == 5 && !isSubAdminMode) {
                item(key = "admin_ads_and_tickets") {
                    AdminAdsAndTicketsSection(
                        banners = allSponsoredBanners,
                        tickets = allSupportTickets,
                        sosBookings = sosBookings,
                        onAddBanner = onAddBanner,
                        onApproveBanner = onApproveBanner,
                        onToggleBanner = onToggleBanner,
                        onDeleteBanner = onDeleteBanner,
                        onResolveTicket = onResolveTicket,
                        onClearSos = onClearSos
                    )
                }
            } else if (selectedTab == 3 && !isSubAdminMode) {
                item(key = "admin_managed_payment_accounts_and_proofs") {
                    AdminPaymentAccountsSection(
                        accounts = managedPaymentAccounts,
                        proofs = paymentProofs,
                        onSaveAccounts = onSaveManagedPaymentAccounts,
                        onApproveProof = onApprovePaymentProof,
                        onRejectProof = onRejectPaymentProof
                    )
                }
                // Admin Receiving Payment Account Settings
                item(key = "admin_payment_account_settings") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Emerald.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Emerald)
                                Text(
                                    text = "Your Payment Receiving Account",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Every new driver gets 1 month (30 days) FREE trial. After that they pay here and upload the screenshot.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = payBankDraft,
                                onValueChange = { payBankDraft = it; paySavedNotice = false },
                                label = { Text("Bank / Wallet (e.g. EasyPaisa, JazzCash)") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = payTitleDraft,
                                onValueChange = { payTitleDraft = it; paySavedNotice = false },
                                label = { Text("Account Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = payNumberDraft,
                                    onValueChange = { payNumberDraft = it; paySavedNotice = false },
                                    label = { Text("Account / Phone #") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.3f)
                                )
                                OutlinedTextField(
                                    value = payFeeDraft,
                                    onValueChange = { payFeeDraft = it.filter { ch -> ch.isDigit() }; paySavedNotice = false },
                                    label = { Text("Fee (PKR)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(0.7f)
                                )
                            }
                            Button(
                                onClick = {
                                    onSaveAdminPaymentAccount(
                                        adminPaymentAccount.copy(
                                            bankOrWalletName = payBankDraft,
                                            accountTitle = payTitleDraft,
                                            accountNumber = payNumberDraft,
                                            monthlyFeePkr = payFeeDraft.toIntOrNull() ?: adminPaymentAccount.monthlyFeePkr
                                        )
                                    )
                                    paySavedNotice = true
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_save_payment_account_button")
                            ) {
                                Text(if (paySavedNotice) "Account Details Saved" else "Save Payment Account Details", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                items(paymentQueueDrivers, key = { "pay_drv_${it.id}" }) { driver ->
                    AdminPaymentReviewCard(
                        driver = driver,
                        onApprovePayment = { onApprovePayment(driver) },
                        onRejectPayment = { onRejectPayment(driver) },
                        onRerunAiCheck = { onRerunPaymentAiCheck(driver, adminPaymentAccount) },
                        onEmailReport = {
                            ContactActions.sendEmailForAdminAiReport(
                                context = context,
                                adminEmail = emailDraft.ifBlank { adminReportEmail },
                                driver = driver,
                                reportText = driver.paymentAiReportText.ifBlank { driver.aiReportText }
                            )
                        }
                    )
                }
            } else {
                val displayedDrivers = when (selectedTab) {
                    0 -> manualReviewDrivers
                    1 -> aiAutoVerifiedDrivers
                    else -> approvedDrivers
                }
                if (selectedTab == 0 && manualReviewDrivers.isNotEmpty()) {
                    item(key = "admin_bulk_approve_bar") {
                        Button(
                            onClick = onBulkApproveValid,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_bulk_approve_btn")
                        ) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Bulk Approve All Valid (${manualReviewDrivers.size})", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (displayedDrivers.isEmpty()) {
                    item(key = "admin_empty_state") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (selectedTab == 0) Icons.Rounded.HourglassTop else Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = if (selectedTab == 0) AmberWarning else Emerald,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = if (selectedTab == 0) "No Pending Listings" else "No Approved Listings Yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    items(displayedDrivers, key = { "admin_drv_${it.id}" }) { driver ->
                        AdminDriverCard(
                            driver = driver,
                            onApprove = { onApproveDriver(driver) },
                            onToggleVerified = { onToggleVerifiedBadge(driver, !driver.isVerified) },
                            onReviewDocs = { reviewingDriver = driver },
                            onEmailAiReport = {
                                ContactActions.sendEmailForAdminAiReport(
                                    context = context,
                                    adminEmail = emailDraft.ifBlank { adminReportEmail },
                                    driver = driver,
                                    reportText = driver.aiReportText
                                )
                            },
                            onEdit = { editingDriver = driver },
                            onDelete = { deletingDriver = driver }
                        )
                    }
                }
            }
        }
    }

    val activeReview = reviewingDriver
    if (activeReview != null) {
        val freshDriver = allDrivers.find { it.id == activeReview.id } ?: activeReview
        VerificationReviewSheet(
            driver = freshDriver,
            aiKycState = aiKycState,
            onRunAiKyc = { onRunAiKyc(freshDriver) },
            onEmailAiReport = {
                ContactActions.sendEmailForAdminAiReport(
                    context = context,
                    adminEmail = emailDraft.ifBlank { adminReportEmail },
                    driver = freshDriver,
                    reportText = freshDriver.aiReportText
                )
            },
            onDismiss = {
                onResetAiKyc()
                reviewingDriver = null
            },
            onSetVerified = { approved -> onToggleVerifiedBadge(freshDriver, approved) }
        )
    }

    val editTarget = editingDriver
    if (editTarget != null) {
        EditDriverAdminDialog(
            driver = editTarget,
            onDismiss = { editingDriver = null },
            onSave = { fullName, phone, email, type, model, plate, area, route, fromCity, toCity, morning, afternoon, totalSeats, openSeats, fee, isAc, cnic, license, address ->
                onEditDriver(editTarget, fullName, phone, email, type, model, plate, area, route, fromCity, toCity, morning, afternoon, totalSeats, openSeats, fee, isAc, cnic, license, address)
                editingDriver = null
            }
        )
    }

    val deleteTarget = deletingDriver
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { deletingDriver = null },
            title = { Text("Delete Driver Listing?", fontWeight = FontWeight.Bold) },
            text = { Text("Remove ${deleteTarget.fullName} (${deleteTarget.registrationNumber}) permanently?") },
            confirmButton = {
                Button(
                    onClick = { onDeleteDriver(deleteTarget); deletingDriver = null },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                    modifier = Modifier.testTag("admin_confirm_delete_driver")
                ) { Text("Delete", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { deletingDriver = null }) { Text("Cancel") } }
        )
    }

    if (showSecurityDialog) {
        AdminSecurityDialog(
            vaultInfo = vaultInfo,
            onSaveVault = onSaveVault,
            onVerifyAnswers = onVerifyAnswers,
            onVerifyFaceMatch = onVerifyFaceMatch,
            onUpdateAdminPin = onUpdateAdminPin,
            onDismiss = { showSecurityDialog = false }
        )
    }
}

@Composable
private fun AdminPaymentReviewCard(
    driver: DriverEntity,
    onApprovePayment: () -> Unit,
    onRejectPayment: () -> Unit,
    onRerunAiCheck: () -> Unit,
    onEmailReport: () -> Unit
) {
    val daysLeft = driverTrialDaysLeft(driver)
    val hasScreenshot = driver.paymentScreenshotPath.isNotBlank() && File(driver.paymentScreenshotPath).exists()
    val statusColors = when {
        driver.paymentAiStatus == "LIKELY_REAL" -> Emerald to EmeraldContainer.copy(alpha = 0.65f)
        driver.paymentAiStatus == "LIKELY_FAKE" -> DangerRed to DangerRed.copy(alpha = 0.12f)
        driver.paymentAiStatus == "ERROR" -> DangerRed to DangerRed.copy(alpha = 0.1f)
        driver.paymentAiStatus == "CHECKING" -> DeepBlue to MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        driver.paymentAiStatus == "SUSPICIOUS" -> AmberWarning to AmberContainer.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerLow
    }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("admin_payment_card_${driver.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (driver.subscriptionStatus == "PAYMENT_PENDING") AmberWarning.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(driver.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("${driver.registrationNumber} • ${driver.phoneNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val subBadge = when (driver.subscriptionStatus) {
                    "ACTIVE_PAID" -> "PAID"
                    "PAYMENT_PENDING" -> "PENDING"
                    "EXPIRED" -> "EXPIRED"
                    else -> "TRIAL ${daysLeft}d"
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = when (driver.subscriptionStatus) {
                        "ACTIVE_PAID" -> EmeraldContainer
                        "PAYMENT_PENDING" -> AmberContainer
                        "EXPIRED" -> DangerRed.copy(alpha = 0.15f)
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = subBadge,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (driver.paidUntilAt > System.currentTimeMillis()) {
                val untilStr = SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(driver.paidUntilAt))
                Text("Paid Active Until: $untilStr", style = MaterialTheme.typography.labelSmall, color = Emerald, fontWeight = FontWeight.SemiBold)
            }

            if (hasScreenshot) {
                AsyncImage(
                    model = File(driver.paymentScreenshotPath),
                    contentDescription = "Driver payment screenshot",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            if (driver.paymentAiStatus.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = statusColors.second,
                    border = BorderStroke(1.dp, statusColors.first.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "AI Payment Check: ${driver.paymentAiStatus.replace("_", " ")} (${driver.paymentAiConfidence}%)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = statusColors.first
                        )
                        if (driver.paymentTxId.isNotBlank() || driver.paymentAmountPkr > 0) {
                            Text(
                                text = "TID: ${driver.paymentTxId.ifBlank { "—" }} • Amount: Rs. ${driver.paymentAmountPkr}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (driver.paymentAiSummary.isNotBlank()) {
                            Text(driver.paymentAiSummary, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (hasScreenshot) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onApprovePayment,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("admin_approve_payment_${driver.id}")
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Approve (+30d)", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onRejectPayment,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        modifier = Modifier.weight(0.8f).height(48.dp).testTag("admin_reject_payment_${driver.id}")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reject", maxLines = 1, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onRerunAiCheck,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Re-run AI", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onEmailReport,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Email Report", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                    }
                }
            } else {
                Text(
                    text = "No payment screenshot uploaded yet (First 30 days are Free Trial).",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AdminSummaryCounter(
    label: String,
    count: Int,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = containerColor) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(count.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = contentColor)
            Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = contentColor.copy(alpha = 0.9f), maxLines = 1)
        }
    }
}

@Composable
private fun AdminDriverCard(
    driver: DriverEntity,
    onApprove: () -> Unit,
    onToggleVerified: () -> Unit,
    onReviewDocs: () -> Unit,
    onEmailAiReport: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isPending = driver.approvalStatus == "PENDING"
    val daysLeft = driverTrialDaysLeft(driver)
    val uploadedCount = listOf(
        driver.driverPhotoPath,
        if (driver.livenessVideoPath.isNotBlank()) driver.livenessVideoPath else driver.livenessPhotoPath,
        driver.cnicPhotoPath,
        driver.licensePhotoPath
    ).count { it.isNotBlank() && File(it).exists() }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("admin_driver_card_${driver.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPending) AmberContainer.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isPending || driver.isVerified) 1.3.dp else 1.dp,
            color = when {
                isPending -> AmberWarning.copy(alpha = 0.5f)
                driver.isVerified -> Emerald.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DriverAvatar(name = driver.fullName, isVerified = driver.isVerified, photoPath = driver.driverPhotoPath)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(driver.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${driver.vehicleType} • ${driver.vehicleModel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlateNumberChip(plate = driver.registrationNumber)
                        AcBadge(isAc = driver.isAc)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(shape = RoundedCornerShape(50), color = if (isPending) AmberContainer else EmeraldContainer) {
                    Text(
                        text = if (isPending) "Pending" else "Live",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isPending) AmberWarning else OnEmeraldContainer
                    )
                }
                if (driver.isVerified) VerifiedBadge() else PendingVerificationBadge(label = "Not Verified")
                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                    Text(
                        text = when (driver.subscriptionStatus) {
                            "ACTIVE_PAID" -> "Paid"
                            "PAYMENT_PENDING" -> "Pay Pending"
                            else -> "Trial ${daysLeft}d"
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("Phone: ${driver.phoneNumber}  •  Fare: ${ContactActions.formatPkr(driver.monthlyFeePkr)}/${driver.pricingUnit.ifBlank { "month" }}", style = MaterialTheme.typography.bodySmall)
                Text("Seats: ${driver.availableSeats}/${driver.totalSeats}  •  Area: ${driver.primaryArea}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Live AI Real-vs-Fake Report Banner
            val aiBannerColors = when {
                driver.aiAuthenticityStatus == "LIKELY_REAL" -> Emerald to EmeraldContainer.copy(alpha = 0.65f)
                driver.aiAuthenticityStatus == "LIKELY_FAKE" -> DangerRed to DangerRed.copy(alpha = 0.12f)
                driver.aiVerificationStatus == "ERROR" -> DangerRed to DangerRed.copy(alpha = 0.1f)
                driver.aiVerificationStatus == "CHECKING" -> DeepBlue to MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                driver.aiAuthenticityStatus == "SUSPICIOUS" -> AmberWarning to AmberContainer.copy(alpha = 0.65f)
                else -> MaterialTheme.colorScheme.onSurfaceVariant to MaterialTheme.colorScheme.surfaceContainerLow
            }
            val aiTitle = when {
                driver.aiVerificationStatus == "CHECKING" -> "AI Checking Real vs Fake..."
                driver.aiVerificationStatus == "ERROR" -> "AI Check Failed (Tap AI & Docs)"
                driver.aiAuthenticityStatus == "LIKELY_REAL" -> "AI: LIKELY REAL (${driver.aiConfidenceScore}%)"
                driver.aiAuthenticityStatus == "LIKELY_FAKE" -> "AI: LIKELY FAKE (${driver.aiConfidenceScore}%)"
                driver.aiAuthenticityStatus == "SUSPICIOUS" -> "AI: SUSPICIOUS (${driver.aiConfidenceScore}%)"
                driver.aiVerificationStatus.isNotBlank() -> "AI: ${driver.aiVerificationStatus} (${driver.aiConfidenceScore}%)"
                else -> "AI Report: Not Checked Yet"
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = aiBannerColors.second,
                border = BorderStroke(1.dp, aiBannerColors.first.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = aiBannerColors.first, modifier = Modifier.size(15.dp))
                            Text(aiTitle, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = aiBannerColors.first, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (driver.aiRecommendation.isNotBlank()) {
                            Text(driver.aiRecommendation.replace("_", " "), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = aiBannerColors.first)
                        }
                    }
                    if (driver.aiVerificationSummary.isNotBlank()) {
                        Text(driver.aiVerificationSummary, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            if (isPending) {
                Button(
                    onClick = onApprove,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_approve_button_${driver.id}")
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Approve (Make Live on Home Page)", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onToggleVerified,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, if (driver.isVerified) AmberWarning else Emerald),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (driver.isVerified) AmberWarning else Emerald),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(1.2f).height(48.dp).testTag("admin_toggle_verified_${driver.id}")
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (driver.isVerified) "Remove Verified" else "Toggle Verified", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onReviewDocs,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    modifier = Modifier.weight(0.95f).height(48.dp).testTag("admin_review_docs_${driver.id}")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("AI & Docs ($uploadedCount/4)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }

            OutlinedButton(
                onClick = onEmailAiReport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_email_report_${driver.id}")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send AI Report to Admin Email", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_edit_button_${driver.id}")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onDelete,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("admin_delete_button_${driver.id}")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Delete", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
