package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.UserPrefsState
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.DriverEntity
import com.example.data.local.InquiryStatus
import com.example.data.local.PassengerVerificationEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.LocalAppStrings
import com.example.ui.SafeRideUiState
import com.example.ui.components.AcBadge
import com.example.ui.components.AdminComplaintCard
import com.example.ui.components.AdminPassengerPrivacyBanner
import com.example.ui.components.AdminPassengerVerificationCard
import com.example.ui.components.ComplaintFilterHeader
import com.example.ui.components.DailyChildCountCard
import com.example.ui.components.DailyReminderCard
import com.example.ui.components.DriverAvatar
import com.example.ui.components.EditDriverRouteDialog
import com.example.ui.components.EditPassengerInfoDialog
import com.example.ui.components.EmptyComplaintsCard
import com.example.ui.components.EmptyPassengerVerificationsCard
import com.example.ui.components.InquiryStatusPill
import com.example.ui.components.LegalDocType
import com.example.ui.components.LegalFooterLinks
import com.example.ui.components.MonthlyArchiveCard
import com.example.ui.components.PassengerVerificationFilterHeader
import com.example.ui.components.PendingVerificationBadge
import com.example.ui.components.PlateNumberChip
import com.example.ui.components.SafetyLogHistoryCard
import com.example.ui.components.SponsoredBannerCarousel
import com.example.data.AdminPaymentAccount
import com.example.ui.components.DriverPaymentDialog
import com.example.ui.components.driverTrialDaysLeft
import com.example.ui.components.SeatAvailabilityPill
import com.example.ui.components.VerificationReviewSheet
import com.example.ui.components.VerifiedBadge
import com.example.ui.components.vehicleIconFor
import kotlinx.coroutines.launch
import java.io.File
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.AiKycState
import com.example.ui.util.ContactActions
import com.example.ui.util.TrialPolicy
import com.example.ui.util.VerificationMediaStorage

@Composable
fun DriverDashboardScreen(
    uiState: SafeRideUiState,
    userPrefs: UserPrefsState,
    onBack: () -> Unit,
    onSelectStatusFilter: (String) -> Unit,
    onConfirmInquiry: (BookingInquiryEntity) -> Unit,
    onDeclineInquiry: (BookingInquiryEntity) -> Unit,
    onReopenInquiry: (BookingInquiryEntity) -> Unit,
    onOpenInquiryRouteMap: (BookingInquiryEntity) -> Unit,
    onEmailParent: (BookingInquiryEntity) -> Unit,
    onCallParent: (BookingInquiryEntity) -> Unit,
    onAdjustSeats: (Long, Int) -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onToggleDriverVerified: (DriverEntity, Boolean) -> Unit,
    onRemoveDriver: (DriverEntity) -> Unit,
    onAddNewVehicle: () -> Unit,
    onSaveReminderSettings: (Boolean, Int, Int, Int, Int) -> Unit,
    onTestReminder: (String, String) -> Unit,
    onLogChildSafety: (DriverEntity, String, String, Int, Int, String, String) -> Unit,
    onParentArchiveEmailChange: (String) -> Unit,
    onDriverArchiveEmailChange: (String) -> Unit,
    onExportPdfNow: () -> Unit,
    onRunCleanupNow: () -> Unit,
    aiKycState: AiKycState = AiKycState.Idle,
    onRunAiKyc: (DriverEntity) -> Unit = {},
    onResetAiKyc: () -> Unit = {},
    onOpenOtpForInquiry: (BookingInquiryEntity) -> Unit = {},
    onUpdateComplaintStatus: (ComplaintEntity, String, String) -> Unit = { _, _, _ -> },
    onUpdateDriverRoute: (DriverEntity, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateDriverProfilePhoto: (DriverEntity, String) -> Unit = { _, _ -> },
    onUpdatePassengerVerificationStatus: (PassengerVerificationEntity, String, String) -> Unit = { _, _, _ -> },
    onUpdatePassengerVerificationInfo: (PassengerVerificationEntity, String, String, String, String, String) -> Unit = { _, _, _, _, _, _ -> },
    onDeletePassengerVerification: (PassengerVerificationEntity) -> Unit = {},
    onOpenGpsTracker: (DriverEntity) -> Unit = {},
    onOpenSettings: () -> Unit = {},
    adminPaymentAccount: AdminPaymentAccount = AdminPaymentAccount(),
    onSubmitDriverPayment: (DriverEntity, String, String, Int) -> Unit = { _, _, _, _ -> },
    account: UserAccountEntity? = null,
    onOpenHelp: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    onOpenLegal: (LegalDocType) -> Unit = {},
    onVerifyRideOtp: (BookingInquiryEntity, String) -> Unit = { _, _ -> },
    onCompleteRideWithCommission: (BookingInquiryEntity, Int) -> Unit = { _, _ -> },
    onBannerView: (Long) -> Unit = {},
    onBannerClick: (SponsoredBannerEntity) -> Unit = {},
    onDriverSelfieVerified: (DriverEntity) -> Unit = {},
    onDriverGoOffline: (DriverEntity) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSection by remember { mutableIntStateOf(if (uiState.isAdminMode) 2 else 0) } // 0 = Inquiries, 1 = Safety, 2 = Vehicles, 3 = Complaints, 4 = Passengers (Admin Only)
    var complaintStatusFilter by remember { mutableStateOf("All") }
    var passengerVerifyFilter by remember { mutableStateOf("All") }
    var reviewingDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var editingRouteDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var photoPickerDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var paymentDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var editingPassenger by remember { mutableStateOf<PassengerVerificationEntity?>(null) }
    var pendingDriverCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingDriverCameraTarget by remember { mutableStateOf<DriverEntity?>(null) }
    var completingInquiry by remember { mutableStateOf<BookingInquiryEntity?>(null) }
    var selfieCheckDriver by remember { mutableStateOf<DriverEntity?>(null) }
    val walletBalancePkr = account?.walletBalancePkr ?: 0
    val trialActive = account?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
    val trialDaysLeft = account?.let { TrialPolicy.daysRemaining(it.trialEndsAt, it.trialEnabled) } ?: 30
    val primaryDriverRecord = remember(uiState.allDrivers, userPrefs.userEmail) {
        uiState.allDrivers.firstOrNull {
            userPrefs.userEmail.isNotBlank() && it.email.equals(userPrefs.userEmail, ignoreCase = true)
        } ?: uiState.allDrivers.firstOrNull()
    }

    val driverGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = photoPickerDriver
        if (uri != null && target != null) {
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "driver_profile")
                if (saved != null) {
                    onUpdateDriverProfilePhoto(target, saved)
                }
            }
        }
        photoPickerDriver = null
    }

    val driverCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val target = pendingDriverCameraTarget
        val file = pendingDriverCameraFile
        if (saved && target != null && file != null && file.exists() && file.length() > 0L) {
            onUpdateDriverProfilePhoto(target, file.absolutePath)
        }
        pendingDriverCameraTarget = null
        pendingDriverCameraFile = null
    }

    fun launchDriverCamera(target: DriverEntity) {
        val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "driver_profile")
        pendingDriverCameraTarget = target
        pendingDriverCameraFile = file
        driverCameraLauncher.launch(uri)
    }

    val driverCameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingDriverCameraTarget
        if (granted && target != null) {
            launchDriverCamera(target)
        } else {
            pendingDriverCameraTarget = null
        }
    }

    val statuses = listOf("All", "Pending", "Confirmed", "Declined")
    val effectiveSection = if (selectedSection == 4 && !uiState.isAdminMode) 0 else selectedSection

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("driver_dashboard_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.dashboardTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = s.dashboardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("dashboard_help_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Help & Report Issue",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("dashboard_open_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Profile & Settings",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Button(
                    onClick = onAddNewVehicle,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("dashboard_add_vehicle_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.addVehicle, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }

        // Enterprise Safety: Go Online / Offline gated by Live Driver Identity Selfie Check
        if (primaryDriverRecord != null && !uiState.isAdminMode) {
            item(key = "driver_online_selfie_card") {
                val needsRecheck = primaryDriverRecord.ridesSinceSelfieCheck >= TrialPolicy.SELFIE_RECHECK_EVERY_RIDES
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (primaryDriverRecord.isOnline && !needsRecheck) Color(0xFFF0FDFA) else Color.White,
                    border = BorderStroke(
                        1.5.dp,
                        if (primaryDriverRecord.isOnline && !needsRecheck) Emerald else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (primaryDriverRecord.isOnline && !needsRecheck) {
                                        "You Are ONLINE — Receiving Offers"
                                    } else if (needsRecheck) {
                                        "Identity Re-Check Required (${primaryDriverRecord.ridesSinceSelfieCheck} Rides)"
                                    } else {
                                        "Offline — Verify Selfie to Go Online"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                val lastCheck = primaryDriverRecord.lastSelfieCheckAt
                                Text(
                                    text = if (lastCheck > 0L) {
                                        "Last selfie verified: ${java.text.SimpleDateFormat("dd MMM, hh:mm a", java.util.Locale.US).format(java.util.Date(lastCheck))}"
                                    } else {
                                        "Anti-impersonation check protects FairGo passengers."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = {
                                    if (primaryDriverRecord.isOnline && !needsRecheck) {
                                        onDriverGoOffline(primaryDriverRecord)
                                    } else {
                                        selfieCheckDriver = primaryDriverRecord
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (primaryDriverRecord.isOnline && !needsRecheck) DeepBlue else Emerald
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("driver_online_toggle_btn")
                            ) {
                                Text(
                                    text = if (primaryDriverRecord.isOnline && !needsRecheck) "Go Offline" else "Verify & Online",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                        com.example.ui.components.AudioBlackboxButton(
                            onClipSaved = {},
                            onStatusMessage = {},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Hidden from normal users — Admin Panel is accessed privately via Owner Verification.

        // KPI Summary Cards
        item(key = "stats") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    label = "Inquiries",
                    value = uiState.pendingInquiryCount.toString(),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    label = "Verified",
                    value = uiState.verifiedDriverCount.toString(),
                    containerColor = EmeraldContainer,
                    contentColor = OnEmeraldContainer,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    label = "To Approve",
                    value = uiState.pendingApprovalCount.toString(),
                    containerColor = AmberContainer,
                    contentColor = AmberWarning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Free Trial & Low 2% Commission Wallet Banner
        item(key = "trial_wallet_banner") {
            Surface(
                onClick = onOpenWallet,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_wallet_banner"),
                shape = RoundedCornerShape(16.dp),
                color = if (trialActive) AmberContainer.copy(alpha = 0.85f) else EmeraldContainer.copy(alpha = 0.75f),
                border = BorderStroke(
                    1.dp,
                    if (trialActive) AmberWarning.copy(alpha = 0.5f) else Emerald.copy(alpha = 0.5f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        tint = if (trialActive) AmberWarning else Emerald
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (trialActive) {
                                "Free Trial Active: $trialDaysLeft Days Left (0% Commission)"
                            } else {
                                "Low 2% Commission • Built for Local Drivers"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (trialActive) AmberWarning else OnEmeraldContainer
                        )
                        Text(
                            text = "Wallet Balance: PKR $walletBalancePkr • Tap to top up via JazzCash/EasyPaisa",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Section Switcher Tabs (Passengers tab is strictly Admin-Only)
        item(key = "switcher") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DashboardSegmentButton(
                        title = "${s.tabInquiries} (${uiState.allInquiries.size})",
                        selected = effectiveSection == 0,
                        onClick = { selectedSection = 0 },
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .testTag("dashboard_tab_inquiries")
                    )
                    DashboardSegmentButton(
                        title = s.tabSafetyTime,
                        selected = effectiveSection == 1,
                        onClick = { selectedSection = 1 },
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .testTag("dashboard_tab_safety")
                    )
                    DashboardSegmentButton(
                        title = if (uiState.pendingApprovalCount > 0) {
                            "${s.tabVehicles} • ${uiState.pendingApprovalCount}"
                        } else {
                            s.tabVehicles
                        },
                        selected = effectiveSection == 2,
                        onClick = { selectedSection = 2 },
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .testTag("dashboard_tab_vehicles")
                    )
                    DashboardSegmentButton(
                        title = if (uiState.openComplaintCount > 0) {
                            "Issues • ${uiState.openComplaintCount}"
                        } else {
                            "Issues"
                        },
                        selected = effectiveSection == 3,
                        onClick = { selectedSection = 3 },
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .testTag("dashboard_tab_complaints")
                    )
                    if (uiState.isAdminMode) {
                        DashboardSegmentButton(
                            title = if (uiState.pendingPassengerVerificationCount > 0) {
                                "${s.tabPassengers} • ${uiState.pendingPassengerVerificationCount}"
                            } else {
                                s.tabPassengers
                            },
                            selected = effectiveSection == 4,
                            onClick = { selectedSection = 4 },
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .testTag("dashboard_tab_passengers")
                        )
                    }
                }
            }
        }

        if (effectiveSection == 0) {
            // Status Filter Chips
            item(key = "status_filters") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    statuses.forEach { status ->
                        val selected = uiState.dashboardStatusFilter.equals(status, ignoreCase = true)
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectStatusFilter(status) },
                            label = { Text(status) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier.testTag("inquiry_filter_${status.lowercase()}")
                        )
                    }
                }
            }

            if (uiState.filteredInquiries.isEmpty()) {
                item(key = "empty_inquiries") {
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
                                imageVector = Icons.Rounded.Inbox,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "No booking inquiries here yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "When parents tap Book Seat on any driver card, their structured inquiry appears right here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(uiState.filteredInquiries, key = { it.id }) { inquiry ->
                    InquiryCard(
                        inquiry = inquiry,
                        trialActive = trialActive,
                        onConfirm = { onConfirmInquiry(inquiry) },
                        onDecline = { onDeclineInquiry(inquiry) },
                        onReopen = { onReopenInquiry(inquiry) },
                        onVerifyOtp = { code -> onVerifyRideOtp(inquiry, code) },
                        onCompleteRide = { completingInquiry = inquiry },
                        onOpenRouteMap = { onOpenInquiryRouteMap(inquiry) },
                        onOpenSafetyOtp = { onOpenOtpForInquiry(inquiry) },
                        onEmailParent = { onEmailParent(inquiry) },
                        onCallParent = { onCallParent(inquiry) }
                    )
                }
            }
        } else if (effectiveSection == 1) {
            item(key = "daily_reminders") {
                DailyReminderCard(
                    userPrefs = userPrefs,
                    onSaveReminderSettings = onSaveReminderSettings,
                    onTestReminder = onTestReminder
                )
            }
            item(key = "child_safety_form") {
                DailyChildCountCard(
                    drivers = uiState.allDrivers,
                    userPrefs = userPrefs,
                    onSubmitLog = onLogChildSafety
                )
            }
            item(key = "monthly_archive") {
                MonthlyArchiveCard(
                    userPrefs = userPrefs,
                    messageCount = uiState.allChatMessages.size,
                    safetyLogCount = uiState.allSafetyLogs.size,
                    onParentEmailChange = onParentArchiveEmailChange,
                    onDriverEmailChange = onDriverArchiveEmailChange,
                    onExportPdfNow = onExportPdfNow,
                    onRunCleanupNow = onRunCleanupNow
                )
            }
            if (uiState.allSafetyLogs.isNotEmpty()) {
                item(key = "safety_logs_heading") {
                    Text(
                        text = "${s.recentSafetyLogs} (${uiState.allSafetyLogs.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                items(uiState.allSafetyLogs, key = { "safety_${it.id}" }) { log ->
                    SafetyLogHistoryCard(log = log)
                }
            }
        } else if (effectiveSection == 2) {
            // Listed Vehicles Management (Pending approvals sorted first in Admin Mode)
            val orderedDrivers = if (uiState.isAdminMode) {
                uiState.allDrivers.sortedBy { it.isVerified }
            } else {
                uiState.allDrivers
            }
            items(orderedDrivers, key = { "veh_${it.id}" }) { driver ->
                DashboardVehicleCard(
                    driver = driver,
                    isAdminMode = uiState.isAdminMode,
                    onAdjustSeats = { newSeats -> onAdjustSeats(driver.id, newSeats) },
                    onEditRoute = { editingRouteDriver = driver },
                    onChangePhoto = { photoPickerDriver = driver },
                    onOpenGpsTracker = { onOpenGpsTracker(driver) },
                    onOpenPayment = { paymentDriver = driver },
                    onReviewDocs = { reviewingDriver = driver },
                    onToggleVerified = { approved -> onToggleDriverVerified(driver, approved) },
                    onRemove = { onRemoveDriver(driver) }
                )
            }
        } else if (effectiveSection == 3) {
            item(key = "complaint_filters") {
                ComplaintFilterHeader(
                    selectedFilter = complaintStatusFilter,
                    complaints = uiState.allComplaints,
                    onSelectFilter = { complaintStatusFilter = it }
                )
            }
            val filteredComplaints = if (complaintStatusFilter == "All") {
                uiState.allComplaints
            } else {
                uiState.allComplaints.filter { it.status == complaintStatusFilter }
            }
            if (filteredComplaints.isEmpty()) {
                item(key = "empty_complaints") {
                    EmptyComplaintsCard()
                }
            } else {
                items(filteredComplaints, key = { "complaint_${it.id}" }) { complaint ->
                    AdminComplaintCard(
                        complaint = complaint,
                        onUpdateStatus = { newStatus, note ->
                            onUpdateComplaintStatus(complaint, newStatus, note)
                        }
                    )
                }
            }
        } else {
            // Admin-Only Passenger Verification Queue (hidden from drivers)
            item(key = "passenger_verify_privacy") {
                AdminPassengerPrivacyBanner()
            }
            item(key = "passenger_verify_filters") {
                PassengerVerificationFilterHeader(
                    selectedFilter = passengerVerifyFilter,
                    requests = uiState.allPassengerVerifications,
                    onSelectFilter = { passengerVerifyFilter = it }
                )
            }
            val filteredRequests = if (passengerVerifyFilter == "All") {
                uiState.allPassengerVerifications
            } else {
                uiState.allPassengerVerifications.filter { it.status == passengerVerifyFilter }
            }
            if (filteredRequests.isEmpty()) {
                item(key = "empty_passenger_verifications") {
                    EmptyPassengerVerificationsCard()
                }
            } else {
                items(filteredRequests, key = { "pax_verify_${it.id}" }) { request ->
                    AdminPassengerVerificationCard(
                        request = request,
                        onEdit = { editingPassenger = request },
                        onApprove = { note -> onUpdatePassengerVerificationStatus(request, "APPROVED", note) },
                        onReject = { note -> onUpdatePassengerVerificationStatus(request, "REJECTED", note) },
                        onDelete = { onDeletePassengerVerification(request) }
                    )
                }
            }
        }

        // Compact Driver Offers & Fuel/Service Deals Banner
        if (uiState.allSponsoredBanners.isNotEmpty()) {
            item(key = "driver_sponsored_banners") {
                SponsoredBannerCarousel(
                    banners = uiState.allSponsoredBanners,
                    placement = "DRIVER_DASHBOARD",
                    sectionTitle = "Driver Offers & Fuel/Service Deals",
                    onBannerView = onBannerView,
                    onBannerClick = onBannerClick
                )
            }
        }

        item(key = "dashboard_legal_footer") {
            LegalFooterLinks(onOpenDoc = onOpenLegal)
        }
    }

    val activeReviewDriver = reviewingDriver
    if (activeReviewDriver != null && uiState.isAdminMode) {
        val freshDriver = uiState.allDrivers.find { it.id == activeReviewDriver.id } ?: activeReviewDriver
        VerificationReviewSheet(
            driver = freshDriver,
            aiKycState = aiKycState,
            onRunAiKyc = { onRunAiKyc(freshDriver) },
            onDismiss = {
                onResetAiKyc()
                reviewingDriver = null
            },
            onSetVerified = { approved -> onToggleDriverVerified(freshDriver, approved) }
        )
    }

    val activePayDriver = paymentDriver
    if (activePayDriver != null) {
        val freshPayDriver = uiState.allDrivers.find { it.id == activePayDriver.id } ?: activePayDriver
        DriverPaymentDialog(
            driver = freshPayDriver,
            adminAccount = adminPaymentAccount,
            onSubmitScreenshot = { path, txId, amount ->
                onSubmitDriverPayment(freshPayDriver, path, txId, amount)
            },
            onDismiss = { paymentDriver = null }
        )
    }

    val routeTargetDriver = editingRouteDriver
    if (routeTargetDriver != null) {
        val freshDriver = uiState.allDrivers.find { it.id == routeTargetDriver.id } ?: routeTargetDriver
        EditDriverRouteDialog(
            driver = freshDriver,
            onDismiss = { editingRouteDriver = null },
            onSaveRoute = { routeDesc, fromCity, toCity, morning, afternoon ->
                onUpdateDriverRoute(freshDriver, routeDesc, fromCity, toCity, morning, afternoon)
                editingRouteDriver = null
            }
        )
    }

    val photoTarget = photoPickerDriver
    if (photoTarget != null) {
        AlertDialog(
            onDismissRequest = { photoPickerDriver = null },
            title = { Text("Driver Profile Picture", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose how to update ${photoTarget.fullName}'s profile picture:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val target = photoTarget
                            photoPickerDriver = null
                            val hasPerm = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPerm) {
                                launchDriverCamera(target)
                            } else {
                                pendingDriverCameraTarget = target
                                driverCameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("driver_photo_camera_option")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Click Photo (Camera)")
                    }
                    OutlinedButton(
                        onClick = {
                            driverGalleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("driver_photo_gallery_option")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pick from Gallery")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { photoPickerDriver = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    val passengerToEdit = editingPassenger
    if (passengerToEdit != null) {
        EditPassengerInfoDialog(
            title = "Edit Passenger Information",
            initialName = passengerToEdit.fullName,
            initialPhone = passengerToEdit.phoneNumber,
            initialEmail = passengerToEdit.email,
            initialCnic = passengerToEdit.cnicNumber,
            initialAddress = passengerToEdit.homeAddress,
            showAddress = true,
            onDismiss = { editingPassenger = null },
            onSave = { name, phone, email, cnic, address ->
                onUpdatePassengerVerificationInfo(passengerToEdit, name, phone, email, cnic, address)
                editingPassenger = null
            }
        )
    }

    completingInquiry?.let { target ->
        val defaultFare = uiState.allDrivers.find { it.id == target.driverId }?.monthlyFeePkr?.takeIf { it > 0 } ?: 500
        var fareText by remember(target.id) { mutableStateOf(defaultFare.toString()) }
        val fareValue = fareText.toIntOrNull() ?: 0
        val commPreview = TrialPolicy.commissionForAmount(fareValue, trialActive)
        AlertDialog(
            onDismissRequest = { completingInquiry = null },
            title = { Text("Complete Ride & Seal Ledger", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (trialActive) {
                            "30-Day Free Trial Active: 0% commission will be deducted!"
                        } else {
                            "Low 2% community commission (PKR $commPreview) will be deducted & SHA-256 sealed."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (trialActive) Emerald else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = fareText,
                        onValueChange = { raw -> fareText = raw.filter { it.isDigit() }.take(6) },
                        label = { Text("Total Fare (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCompleteRideWithCommission(target, fareValue)
                        completingInquiry = null
                    },
                    enabled = fareValue > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White)
                ) { Text("Complete Ride") }
            },
            dismissButton = {
                TextButton(onClick = { completingInquiry = null }) { Text("Cancel") }
            }
        )
    }

    val checkTarget = selfieCheckDriver
    if (checkTarget != null) {
        com.example.ui.components.DriverSelfieCheckDialog(
            driver = checkTarget,
            onDismiss = { selfieCheckDriver = null },
            onVerified = {
                onDriverSelfieVerified(checkTarget)
                selfieCheckDriver = null
            }
        )
    }
}

@Composable
private fun AdminVerificationCard(
    isAdminMode: Boolean,
    pendingApprovalCount: Int,
    onToggleAdminMode: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_verification_card"),
        shape = RoundedCornerShape(18.dp),
        color = if (isAdminMode) {
            EmeraldContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (isAdminMode) 1.5.dp else 1.dp,
            color = if (isAdminMode) Emerald else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = if (isAdminMode) Emerald else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Admin verification mode",
                        tint = if (isAdminMode) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Admin Approval Mode",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isAdminMode) OnEmeraldContainer else MaterialTheme.colorScheme.onSurface
                    )
                    if (pendingApprovalCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = AmberContainer
                        ) {
                            Text(
                                text = "$pendingApprovalCount Pending",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Text(
                    text = if (isAdminMode) {
                        "ON — open Passengers or Vehicles tab to review & edit"
                    } else {
                        "Turn ON to open private Passengers tab & approve Drivers"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAdminMode) {
                        OnEmeraldContainer.copy(alpha = 0.85f)
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            Switch(
                checked = isAdminMode,
                onCheckedChange = onToggleAdminMode,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Emerald
                ),
                modifier = Modifier.testTag("admin_mode_switch")
            )
        }
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    value: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun DashboardSegmentButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.surface else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun InquiryCard(
    inquiry: BookingInquiryEntity,
    trialActive: Boolean = true,
    onConfirm: () -> Unit,
    onDecline: () -> Unit,
    onReopen: () -> Unit,
    onVerifyOtp: (String) -> Unit = {},
    onCompleteRide: () -> Unit = {},
    onOpenRouteMap: () -> Unit,
    onOpenSafetyOtp: () -> Unit,
    onEmailParent: () -> Unit,
    onCallParent: () -> Unit
) {
    var otpInput by remember(inquiry.id) { mutableStateOf("") }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inquiry_card_${inquiry.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Row: Parent Name + Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = inquiry.parentName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${ContactActions.formatRelativeTime(inquiry.createdAt)} • For ${inquiry.driverName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                InquiryStatusPill(status = inquiry.status)
            }

            // Vehicle chip
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = inquiry.vehicleLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Structured Inquiry Fields
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                InquiryDetailRow(Icons.Rounded.LocationOn, "Pickup", inquiry.pickupLocation)
                InquiryDetailRow(Icons.Rounded.School, "School / Office", inquiry.schoolName)
                if (inquiry.childName.isNotBlank()) {
                    InquiryDetailRow(Icons.Rounded.Person, "Student", inquiry.childName)
                }
                InquiryDetailRow(
                    Icons.Rounded.EventSeat,
                    "Request",
                    "${inquiry.seatsRequested} seat(s) • ${inquiry.preferredShift}"
                )
                InquiryDetailRow(Icons.Rounded.Phone, "Contact", com.example.ui.util.DataPrivacyMasker.maskPhone(inquiry.contactNumber))
            }

            if (inquiry.notes.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Text(
                        text = "Note: ${inquiry.notes}",
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Driver Actions
            if (inquiry.status == InquiryStatus.PENDING.name) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onConfirm,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_inquiry_${inquiry.id}")
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirm Seat")
                    }
                    OutlinedButton(
                        onClick = onDecline,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("decline_inquiry_${inquiry.id}")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Decline")
                    }
                }
            } else {
                // Ride Start 4-Digit Security OTP Verification Gate
                if (inquiry.status == InquiryStatus.CONFIRMED.name) {
                    if (inquiry.isOtpVerified) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = EmeraldContainer,
                            border = BorderStroke(1.dp, Emerald.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = Emerald)
                                Text(
                                    text = "Verified Safe Ride • OTP matched",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = OnEmeraldContainer
                                )
                            }
                        }
                    } else if (inquiry.rideOtpCode.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = AmberContainer.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Ask Passenger for 4-Digit Start OTP",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = AmberWarning
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = { raw -> otpInput = raw.filter { it.isDigit() }.take(4) },
                                        label = { Text("4-Digit OTP") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("driver_otp_input_${inquiry.id}")
                                    )
                                    Button(
                                        onClick = { onVerifyOtp(otpInput) },
                                        enabled = otpInput.length == 4,
                                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("driver_verify_otp_${inquiry.id}")
                                    ) {
                                        Text("Verify", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (inquiry.completedFarePkr == 0) {
                        Button(
                            onClick = onCompleteRide,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("complete_ride_${inquiry.id}")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (trialActive) "Complete Ride (0% Trial)" else "Complete Ride (2% Fee)", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Completed • Fare: PKR ${inquiry.completedFarePkr} • Fee: PKR ${inquiry.commissionPkr}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Emerald
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onReopen,
                        modifier = Modifier.testTag("reopen_inquiry_${inquiry.id}")
                    ) {
                        Text("Move to Pending")
                    }
                }
            }

            // Quick Parent Contact, OTP & Drop-Off Route Map Guide Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenRouteMap,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(48.dp)
                        .testTag("inquiry_route_map_${inquiry.id}")
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Route Map", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenSafetyOtp,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Emerald.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("inquiry_safety_otp_${inquiry.id}")
                ) {
                    Icon(Icons.Rounded.Pin, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Safety OTP", maxLines = 1)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onEmailParent,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("inquiry_email_parent_${inquiry.id}")
                ) {
                    Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email Parent", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onCallParent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Masked Call", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun InquiryDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun DashboardVehicleCard(
    driver: DriverEntity,
    isAdminMode: Boolean,
    onAdjustSeats: (Int) -> Unit,
    onEditRoute: () -> Unit,
    onChangePhoto: () -> Unit,
    onOpenGpsTracker: () -> Unit,
    onOpenPayment: () -> Unit,
    onReviewDocs: () -> Unit,
    onToggleVerified: (Boolean) -> Unit,
    onRemove: () -> Unit
) {
    val highlightPending = isAdminMode && !driver.isVerified
    val uploadedCount = listOf(
        driver.driverPhotoPath,
        if (driver.livenessVideoPath.isNotBlank()) driver.livenessVideoPath else driver.livenessPhotoPath,
        driver.cnicPhotoPath,
        driver.licensePhotoPath
    ).count { it.isNotBlank() && File(it).exists() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_vehicle_card_${driver.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlightPending) {
                AmberContainer.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (highlightPending || driver.isVerified) 1.2.dp else 1.dp,
            color = when {
                highlightPending -> AmberWarning.copy(alpha = 0.5f)
                driver.isVerified -> Emerald.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.outlineVariant
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DriverAvatar(
                    name = driver.fullName,
                    isVerified = driver.isVerified,
                    photoPath = driver.driverPhotoPath
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${driver.fullName} • ${driver.vehicleModel}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlateNumberChip(plate = driver.registrationNumber)
                        AcBadge(isAc = driver.isAc)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (driver.isVerified) {
                            VerifiedBadge()
                        } else {
                            PendingVerificationBadge()
                        }
                        if (driver.aiVerificationStatus.isNotBlank()) {
                            val chipColor = when (driver.aiVerificationStatus.uppercase()) {
                                "PASS" -> Emerald
                                "FAIL" -> DangerRed
                                else -> AmberWarning
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = chipColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "AI: ${driver.aiVerificationStatus} ${driver.aiConfidenceScore}%",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = chipColor
                                )
                            }
                        }
                    }
                    if (driver.isOwnerSubmittingForDriver) {
                        Text(
                            text = "Submitted by Owner: ${driver.ownerName.ifBlank { "Van Owner" }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.testTag("remove_driver_${driver.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove listing",
                        tint = DangerRed
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SeatAvailabilityPill(availableSeats = driver.availableSeats)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onAdjustSeats(driver.availableSeats - 1) },
                        enabled = driver.availableSeats > 0
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease open seats")
                    }
                    Text(
                        text = "${driver.availableSeats}/${driver.totalSeats}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { onAdjustSeats(driver.availableSeats + 1) },
                        enabled = driver.availableSeats < driver.totalSeats
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase open seats")
                    }
                }
            }

            // Profile Picture + Route status actions
            OutlinedButton(
                onClick = onChangePhoto,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("change_driver_photo_${driver.id}")
            ) {
                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (driver.driverPhotoPath.isNotBlank() && File(driver.driverPhotoPath).exists()) {
                        "Change Driver Profile Picture"
                    } else {
                        "Add Driver Profile Picture"
                    },
                    maxLines = 1
                )
            }

            // Free Trial / Subscription & Payment Screenshot Action
            val daysLeft = driverTrialDaysLeft(driver)
            val payButtonLabel = when {
                driver.subscriptionStatus == "ACTIVE_PAID" -> "Plan Active • Renew / View Proof"
                driver.subscriptionStatus == "PAYMENT_PENDING" -> "Payment Pending • AI: ${driver.paymentAiStatus.ifBlank { "Checking" }}"
                daysLeft > 0 -> "Free Trial ($daysLeft d left) • Pay / Proof"
                else -> "Trial Ended • Upload Payment Proof"
            }
            OutlinedButton(
                onClick = onOpenPayment,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (driver.subscriptionStatus == "PAYMENT_PENDING") AmberWarning else Emerald
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (driver.subscriptionStatus == "PAYMENT_PENDING") AmberWarning else Emerald
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("driver_payment_button_${driver.id}")
            ) {
                Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(payButtonLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }

            // School Pick & Drop GPS Tracker control for all vehicles
            val isGpsLive = driver.gpsStatus == "PICK_ACTIVE" || driver.gpsStatus == "DROP_ACTIVE"
            val gpsButtonLabel = when (driver.gpsStatus) {
                "PICK_ACTIVE" -> "GPS ON • Pick Time (Manage / Turn Off)"
                "DROP_ACTIVE" -> "GPS ON • Drop Time (Manage / Turn Off)"
                "OFF_AFTER_DROP" -> "GPS OFF • All Dropped Safely"
                else -> "Start / Manage Vehicle GPS Tracker"
            }
            OutlinedButton(
                onClick = onOpenGpsTracker,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = if (isGpsLive) 1.5.dp else 1.dp,
                    color = if (isGpsLive) Emerald else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isGpsLive) Emerald.copy(alpha = 0.1f) else Color.Transparent,
                    contentColor = if (isGpsLive) Emerald else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("dashboard_gps_button_${driver.id}")
            ) {
                Icon(
                    imageVector = if (isGpsLive) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                    contentDescription = "Manage GPS tracker for vehicle",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = gpsButtonLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (isGpsLive) FontWeight.Bold else FontWeight.SemiBold
                )
            }

            // Route status + Add/Edit School Route action (for new drivers without route yet)
            OutlinedButton(
                onClick = onEditRoute,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (!driver.hasRouteAssigned) Emerald else MaterialTheme.colorScheme.outlineVariant
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = if (!driver.hasRouteAssigned) Emerald else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("edit_driver_route_button_${driver.id}")
            ) {
                Icon(Icons.Rounded.EditLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!driver.hasRouteAssigned) {
                        "No Route Yet — Add School Route"
                    } else {
                        "Edit School Route & Timings"
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(visible = isAdminMode) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onReviewDocs,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("review_docs_button_${driver.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (driver.isOwnerSubmittingForDriver) {
                                "Admin Review ($uploadedCount/4 • Van Owner Liveness)"
                            } else {
                                "Admin Review ($uploadedCount/4 • CNIC & Liveness)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = if (driver.isVerified) {
                            EmeraldContainer.copy(alpha = 0.6f)
                        } else {
                            AmberContainer.copy(alpha = 0.7f)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (driver.isVerified) "Listing Approved" else "Awaiting Approval",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (driver.isVerified) OnEmeraldContainer else AmberWarning
                                )
                                Text(
                                    text = if (driver.isVerified) {
                                        "Prominent verified badge shown to parents"
                                    } else {
                                        "Toggle on to verify this driver listing"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (driver.isVerified) {
                                        OnEmeraldContainer.copy(alpha = 0.85f)
                                    } else {
                                        AmberWarning.copy(alpha = 0.85f)
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = driver.isVerified,
                                onCheckedChange = onToggleVerified,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = Emerald
                                ),
                                modifier = Modifier.testTag("admin_verify_switch_${driver.id}")
                            )
                        }
                    }
                }
            }
        }
    }
}
