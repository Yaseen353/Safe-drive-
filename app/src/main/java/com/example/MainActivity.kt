package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppLanguage
import com.example.data.AppPreferences
import com.example.data.GateStatus
import com.example.data.SafeRideRepository
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.data.local.SafeRideDatabase
import com.example.ui.LocalAppStrings
import com.example.ui.SafeRideTab
import com.example.ui.SafeRideUiState
import com.example.ui.SafeRideViewModel
import com.example.data.ManagedPaymentAccount
import com.example.data.PendingPaymentProof
import com.example.ui.components.BookSeatModalSheet
import com.example.ui.components.DriverChatSheet
import com.example.ui.components.DriverTrustSheet
import com.example.ui.components.EditPassengerInfoDialog
import com.example.ui.components.GpsTrackerSheet
import com.example.ui.components.GuestLoginGateDialog
import com.example.ui.components.HelpSupportDialog
import com.example.ui.components.LegalDocType
import com.example.ui.components.NightSafetyCheckInDialog
import com.example.ui.components.ProfileSettingsDialog
import com.example.ui.components.RouteGuideMapSheet
import com.example.ui.components.SafetyLegalDialog
import com.example.ui.components.SafetyOtpSheet
import com.example.ui.components.SettingsModalSheet
import com.example.ui.components.SosEmergencyDialog
import com.example.ui.components.shareLiveTripViaWhatsApp
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.DriverDashboardScreen
import com.example.ui.screens.DriverRegistrationScreen
import com.example.ui.screens.AuthGateMode
import com.example.ui.screens.FindRideScreen
import com.example.ui.screens.HotelsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.screens.WelcomeGateScreen
import com.example.ui.stringsFor
import com.example.ui.theme.Emerald
import com.example.ui.theme.SafeRideTheme
import com.example.ui.util.AiFaceMatchResult
import com.example.ui.util.AiKycState
import com.example.ui.util.ContactActions
import com.example.ui.util.DailyReminderScheduler
import com.example.ui.util.DecryptedFaceResult
import com.example.ui.util.configureAppCheck
import java.util.Calendar

class MainActivity : ComponentActivity() {
    private val viewModel: SafeRideViewModel by viewModels {
        val db = SafeRideDatabase.getInstance(applicationContext)
        SafeRideViewModel.Factory(SafeRideRepository(db.safeRideDao()))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        val initialLegalDoc = when (intent?.data?.path?.lowercase()) {
            "/privacy-policy" -> LegalDocType.PRIVACY
            "/terms" -> LegalDocType.TERMS
            else -> null
        }
        setContent {
            SafeRideTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val aiKycState by viewModel.aiKycState.collectAsStateWithLifecycle()
                SafeRideAppRoot(
                    uiState = uiState,
                    aiKycState = aiKycState,
                    viewModel = viewModel,
                    initialLegalDoc = initialLegalDoc
                )
            }
        }
    }
}

private data class RouteGuideData(
    val driverName: String,
    val driverEmail: String,
    val origin: String,
    val destination: String,
    val tripType: String,
    val fareLabel: String,
    val landmarkNote: String = ""
)

@Composable
private fun SafeRideAppRoot(
    uiState: SafeRideUiState,
    aiKycState: AiKycState,
    viewModel: SafeRideViewModel,
    initialLegalDoc: LegalDocType? = null
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val prefs = remember { AppPreferences(context) }
    var userPrefs by remember { mutableStateOf(prefs.read()) }
    var showSettings by remember { mutableStateOf(false) }
    var showEditProfile by remember { mutableStateOf(false) }
    var authOverlayMode by remember { mutableStateOf<AuthGateMode?>(null) }
    var sessionGuestActive by remember { mutableStateOf(false) }
    var adminRoute by remember { mutableStateOf("NONE") } // NONE, LOGIN, PANEL
    var rootLegalDoc by remember { mutableStateOf<LegalDocType?>(initialLegalDoc) }
    val gateSnackbarHostState = remember { SnackbarHostState() }

    val appStrings = remember(userPrefs.language) { stringsFor(userPrefs.language) }
    val layoutDirection = if (userPrefs.language == AppLanguage.URDU) {
        LayoutDirection.Rtl
    } else {
        LayoutDirection.Ltr
    }

    // Run automatic 30-day chat & photo retention check on startup
    LaunchedEffect(Unit) {
        DailyReminderScheduler.ensureChannel(context)
        viewModel.runThirtyDayAutoCleanup(
            context = context,
            parentEmail = userPrefs.parentArchiveEmail,
            driverEmail = userPrefs.driverArchiveEmail,
            silentIfNothingExpired = true,
            onArchived = { pdfFile, summary ->
                prefs.recordArchive(System.currentTimeMillis(), summary)
                userPrefs = prefs.read()
                if (pdfFile != null) {
                    ContactActions.sharePdfReportViaEmail(
                        context = context,
                        pdfFile = pdfFile,
                        recipients = listOf(userPrefs.parentArchiveEmail, userPrefs.driverArchiveEmail),
                        subject = "SafeRide 30-Day Auto-Archive Report (PDF)",
                        body = "Attached is your automatic 30-day SafeRide PDF report before old chats and safety photos were deleted."
                    )
                }
            }
        )
    }

    CompositionLocalProvider(
        LocalAppStrings provides appStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
        var vaultInfo by remember { mutableStateOf(prefs.getAdminSecurityVaultInfo()) }
        var paymentAccount by remember { mutableStateOf(prefs.getAdminPaymentAccount()) }
        var managedPaymentAccounts by remember { mutableStateOf(prefs.getManagedPaymentAccounts()) }
        var paymentProofs by remember { mutableStateOf(prefs.getPaymentProofs()) }

        val verifyEncryptedFace: suspend (String, String) -> AiFaceMatchResult = { _, liveSelfiePath ->
            val decrypted = withContext(Dispatchers.IO) {
                prefs.decryptAdminFaceForVerification(context)
            }
            when (decrypted) {
                is DecryptedFaceResult.Success -> {
                    try {
                        val match = viewModel.verifyAdminFaceMatch(decrypted.tempFile.absolutePath, liveSelfiePath)
                        if (match.matched && match.isLivePerson && match.confidenceScore >= 65) {
                            withContext(Dispatchers.IO) {
                                prefs.recordAdminFaceVerificationBlock(match.confidenceScore)
                            }
                            vaultInfo = prefs.getAdminSecurityVaultInfo()
                        }
                        match
                    } finally {
                        decrypted.tempFile.delete()
                    }
                }
                is DecryptedFaceResult.TamperDetected -> AiFaceMatchResult(false, false, 0, decrypted.message)
                is DecryptedFaceResult.Error -> AiFaceMatchResult(false, false, 0, decrypted.message)
            }
        }

        if (adminRoute == "LOGIN") {
            AdminLoginScreen(
                onVerifyPin = { pin ->
                    val ok = prefs.verifyAdminPin(pin)
                    vaultInfo = prefs.getAdminSecurityVaultInfo()
                    ok
                },
                onLoginSuccess = { adminRoute = "PANEL" },
                onBack = { adminRoute = "NONE" },
                vaultInfo = vaultInfo,
                onSaveVault = { dob, gfDeath, mMonth, mDate, mYear, extraHint, extraAns, facePath ->
                    val res = prefs.saveAdminSecurityVault(context, dob, gfDeath, mMonth, mDate, mYear, extraHint, extraAns, facePath)
                    res.onFailure { err ->
                        viewModel.showSnackbar(err.localizedMessage ?: "Could not encrypt Admin Vault.")
                    }
                    vaultInfo = prefs.getAdminSecurityVaultInfo()
                },
                onVerifyAnswers = prefs::verifyAdminSecurityAnswers,
                onVerifyFaceMatch = verifyEncryptedFace,
                onUpdateAdminPin = { newPin ->
                    prefs.setAdminPin(newPin)
                    vaultInfo = prefs.getAdminSecurityVaultInfo()
                    viewModel.showSnackbar("Admin password encrypted & sealed to ledger!")
                }
            )
        } else if (adminRoute == "PANEL") {
            AdminPanelScreen(
                allDrivers = uiState.allDrivers,
                aiKycState = aiKycState,
                onApproveDriver = viewModel::approveDriverListing,
                onToggleVerifiedBadge = viewModel::setDriverVerified,
                onEditDriver = viewModel::updateDriverListingAdmin,
                onDeleteDriver = viewModel::removeDriver,
                onRunAiKyc = viewModel::runAiKycVerification,
                onResetAiKyc = viewModel::resetAiKycState,
                adminReportEmail = prefs.getAdminReportEmail(),
                onSaveAdminReportEmail = { email ->
                    prefs.setAdminReportEmail(email)
                    viewModel.showSnackbar("Admin AI report email saved!")
                },
                adminPaymentAccount = paymentAccount,
                onSaveAdminPaymentAccount = { acct ->
                    prefs.saveAdminPaymentAccount(acct)
                    paymentAccount = prefs.getAdminPaymentAccount()
                    viewModel.showSnackbar("Payment receiving account saved!")
                },
                onApprovePayment = viewModel::approveDriverPayment,
                onRejectPayment = viewModel::rejectDriverPayment,
                onRerunPaymentAiCheck = viewModel::rerunPaymentAiCheck,
                vaultInfo = vaultInfo,
                onSaveVault = { dob, gfDeath, mMonth, mDate, mYear, extraHint, extraAns, facePath ->
                    val res = prefs.saveAdminSecurityVault(context, dob, gfDeath, mMonth, mDate, mYear, extraHint, extraAns, facePath)
                    res.onFailure { err ->
                        viewModel.showSnackbar(err.localizedMessage ?: "Could not encrypt Admin Vault.")
                    }
                    vaultInfo = prefs.getAdminSecurityVaultInfo()
                },
                onVerifyAnswers = prefs::verifyAdminSecurityAnswers,
                onVerifyFaceMatch = verifyEncryptedFace,
                onUpdateAdminPin = { newPin ->
                    prefs.setAdminPin(newPin)
                    vaultInfo = prefs.getAdminSecurityVaultInfo()
                    viewModel.showSnackbar("Admin password encrypted & sealed to ledger!")
                },
                allWalletTransactions = uiState.allWalletTransactions,
                allUserAccounts = uiState.allUserAccounts,
                allSponsoredBanners = uiState.allSponsoredBanners,
                allSupportTickets = uiState.allSupportTickets,
                sosBookings = uiState.allInquiries.filter { it.sosTriggered },
                totalCommissionPkr = uiState.totalPlatformCommissionPkr,
                onApproveTopUp = viewModel::approveWalletTopUp,
                onRejectTopUp = viewModel::rejectWalletTopUp,
                onExtendTrial = viewModel::extendUserFreeTrial,
                onToggleTrial = viewModel::toggleUserFreeTrial,
                onAddBanner = { title, subtitle, imageUrl, placement, targetType, targetValue ->
                    viewModel.addSponsoredBanner(title, subtitle, imageUrl, placement, targetType, targetValue)
                },
                onApproveBanner = viewModel::approveSponsoredBanner,
                onToggleBanner = viewModel::toggleBannerActive,
                onDeleteBanner = viewModel::deleteSponsoredBanner,
                onResolveTicket = { ticket -> viewModel.markTicketResolved(ticket) },
                onClearSos = { booking -> viewModel.triggerBookingSos(booking, triggered = false) },
                allSecurityAlerts = uiState.allSecurityAlerts,
                onBulkApproveValid = viewModel::bulkApproveValidDrivers,
                managedPaymentAccounts = managedPaymentAccounts,
                onSaveManagedPaymentAccounts = { updated ->
                    prefs.saveManagedPaymentAccounts(updated)
                    managedPaymentAccounts = prefs.getManagedPaymentAccounts()
                    viewModel.showSnackbar("Payment & bank accounts updated!")
                },
                paymentProofs = paymentProofs,
                onApprovePaymentProof = { proof ->
                    prefs.updatePaymentProofStatus(proof.id, "APPROVED")
                    paymentProofs = prefs.getPaymentProofs()
                    val matchingTx = uiState.allWalletTransactions.firstOrNull { tx ->
                        tx.status == "PENDING" && tx.txType == "TOP_UP" &&
                            tx.referenceCode.equals(proof.tid, ignoreCase = true)
                    }
                    if (matchingTx != null) {
                        viewModel.approveWalletTopUp(matchingTx)
                    }
                    viewModel.routePrivacyMessage(
                        channel = "SMS_TEXTBEE",
                        invoiceNumber = proof.invoiceNumber.ifBlank { "FG-PAY" },
                        recipientRole = proof.userRole,
                        maskedTargetId = if (proof.userRole == "DRIVER") "CAP-WAL" else "PAX-WAL",
                        eventType = "PAYMENT_APPROVED",
                        body = "FairGo Receipt: Payment PKR ${proof.amountPkr} (${proof.methodLabel}, TID ${proof.tid}) APPROVED for Invoice ${proof.invoiceNumber}.",
                        gatewayUrl = userPrefs.smsGatewayUrl,
                        gatewayApiKey = userPrefs.smsGatewayApiKey,
                        gatewayDeviceId = userPrefs.smsGatewayDeviceId
                    )
                    viewModel.showSnackbar("Payment approved & privacy-shielded SMS/WhatsApp receipt sent!")
                },
                onRejectPaymentProof = { proof ->
                    prefs.updatePaymentProofStatus(proof.id, "REJECTED")
                    paymentProofs = prefs.getPaymentProofs()
                    val matchingTx = uiState.allWalletTransactions.firstOrNull { tx ->
                        tx.status == "PENDING" && tx.txType == "TOP_UP" &&
                            tx.referenceCode.equals(proof.tid, ignoreCase = true)
                    }
                    if (matchingTx != null) {
                        viewModel.rejectWalletTopUp(matchingTx)
                    }
                    viewModel.routePrivacyMessage(
                        channel = "SMS_TEXTBEE",
                        invoiceNumber = proof.invoiceNumber.ifBlank { "FG-PAY" },
                        recipientRole = proof.userRole,
                        maskedTargetId = if (proof.userRole == "DRIVER") "CAP-WAL" else "PAX-WAL",
                        eventType = "PAYMENT_REJECTED",
                        body = "FairGo Alert: Payment proof (TID ${proof.tid}, Invoice ${proof.invoiceNumber}) could not be verified. Please re-upload screenshot.",
                        gatewayUrl = userPrefs.smsGatewayUrl,
                        gatewayApiKey = userPrefs.smsGatewayApiKey,
                        gatewayDeviceId = userPrefs.smsGatewayDeviceId
                    )
                    viewModel.showSnackbar("Payment rejected & user notified via privacy-shielded log.")
                },
                onResolveSecurityAlert = viewModel::resolveSecurityAlert,
                onToggleAccountFreeze = viewModel::setAccountFrozen,
                allInquiries = uiState.allInquiries,
                allFoodOrders = uiState.allFoodOrders,
                allMessageLogs = uiState.allMessageLogs,
                allSafetyMedia = uiState.allSafetyMedia,
                smsGatewayUrl = userPrefs.smsGatewayUrl,
                smsGatewayDeviceId = userPrefs.smsGatewayDeviceId,
                smsGatewayApiKey = userPrefs.smsGatewayApiKey,
                whatsappWebhookUrl = userPrefs.whatsappWebhookUrl,
                onSaveGatewayConfig = { smsUrl, devId, key, waUrl ->
                    prefs.saveGatewayConfig(smsUrl, devId, key, waUrl)
                    userPrefs = prefs.read()
                    viewModel.showSnackbar("TextBee SMS & WhatsApp gateway settings saved!")
                },
                onProcessWebhookCommand = viewModel::processIncomingWebhookCommand,
                onUpdateMediaDecision = viewModel::updateSafetyMediaDecision,
                onLogout = { adminRoute = "NONE" }
            )
        } else if ((userPrefs.gateStatus != GateStatus.VERIFIED && !sessionGuestActive) || authOverlayMode != null) {
            LaunchedEffect(uiState.snackbarMessage) {
                val msg = uiState.snackbarMessage
                if (msg != null) {
                    gateSnackbarHostState.showSnackbar(msg)
                    viewModel.dismissSnackbar()
                }
            }
            Box(modifier = Modifier.fillMaxSize()) {
                WelcomeGateScreen(
                    currentLanguage = userPrefs.language,
                    initialMode = authOverlayMode ?: AuthGateMode.OPTIONS,
                    canReturnToGuest = authOverlayMode != null && sessionGuestActive && userPrefs.gateStatus == GateStatus.GUEST,
                    onBackToGuest = { authOverlayMode = null },
                    onSelectLanguage = { lang ->
                        prefs.setLanguage(lang)
                        userPrefs = prefs.read()
                    },
                    onContinueGuest = {
                        sessionGuestActive = true
                        authOverlayMode = null
                        prefs.setGuestMode()
                        userPrefs = prefs.read()
                    },
                    onRequestRegisterOtp = viewModel::requestRegistrationOtp,
                    onVerifyRegisterOtp = viewModel::verifyRegistrationOtp,
                    onRequestLoginOtp = viewModel::requestLoginOtp,
                    onVerifyLoginOtp = viewModel::verifyLoginOtp,
                    onRequestResetOtp = viewModel::requestPasswordResetOtp,
                    onVerifyResetOtpAndSetPassword = viewModel::verifyResetOtpAndSetPassword,
                    onPasswordResetSuccess = {
                        viewModel.showSnackbar("Password reset securely! Please sign in with your new password and Email OTP.")
                    },
                    onAuthSuccess = { account, isNewAccount ->
                        // Instant automatic verification for Passengers after OTP check (no Admin wait)
                        val paxStatus = if (account.role == "PARENT") "APPROVED" else ""
                        val previousLogin = prefs.read().lastLoginAt
                        val nowMs = System.currentTimeMillis()
                        if (!isNewAccount && previousLogin > 0L &&
                            (nowMs - previousLogin) >= com.example.ui.util.TrialPolicy.UNUSUAL_LOGIN_GAP_MS
                        ) {
                            viewModel.logSecurityAlert(
                                alertType = "UNUSUAL_LOGIN",
                                severity = "MEDIUM",
                                targetEmail = account.email,
                                targetName = account.fullName,
                                message = "New login detected after 7+ days away. If this wasn't you, change your password.",
                                showBanner = true,
                                emailSubject = "New Login After Inactivity"
                            )
                        }
                        prefs.setVerifiedUser(
                            name = account.fullName,
                            role = account.role,
                            phone = account.phoneNumber,
                            email = account.email,
                            cnic = account.cnicNumber,
                            passengerVerificationStatus = paxStatus,
                            isEmailOtpVerified = true,
                            lastLoginAt = nowMs
                        )
                        if (isNewAccount && account.role == "PARENT") {
                            viewModel.submitPassengerVerification(
                                fullName = account.fullName,
                                phoneNumber = account.phoneNumber,
                                email = account.email,
                                cnicNumber = account.cnicNumber,
                                homeAddress = account.homeAddress,
                                passengerPhotoPath = account.photoPath,
                                cnicPhotoPath = account.cnicPhotoPath
                            )
                        }
                        sessionGuestActive = false
                        authOverlayMode = null
                        userPrefs = prefs.read()
                        if (account.role == "HOTEL") {
                            viewModel.selectTab(SafeRideTab.HOTELS)
                        }
                        val roleTitle = when (account.role) {
                            "DRIVER" -> "Driver"
                            "OWNER" -> "Van Owner"
                            "HOTEL" -> "Hotel / Restaurant"
                            else -> "Passenger"
                        }
                        viewModel.showSnackbar("Safe login verified via Email OTP! Welcome, $roleTitle ${account.fullName}.")
                    }
                )
                SnackbarHost(
                    hostState = gateSnackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp)
                )
            }
        } else {
            SafeRideAppShell(
                uiState = uiState,
                aiKycState = aiKycState,
                viewModel = viewModel,
                userPrefs = userPrefs,
                onSyncPassengerStatus = { newStatus ->
                    prefs.setPassengerVerificationStatus(newStatus)
                    userPrefs = prefs.read()
                },
                onSyncPassengerProfile = { name, phone, email, cnic, status ->
                    prefs.setVerifiedUser(
                        name = name,
                        role = "PARENT",
                        phone = phone,
                        email = email,
                        cnic = cnic,
                        passengerVerificationStatus = status
                    )
                    userPrefs = prefs.read()
                },
                onOpenSettings = { showSettings = true },
                onOpenHotelLogin = { authOverlayMode = AuthGateMode.REGISTER_HOTEL },
                onOpenSignIn = { authOverlayMode = AuthGateMode.SIGN_IN },
                onOpenAdminLogin = { adminRoute = "LOGIN" },
                onOpenRootLegal = { doc -> rootLegalDoc = doc },
                adminPaymentAccount = paymentAccount,
                managedPaymentAccounts = managedPaymentAccounts,
                onSubmitPaymentProof = { amount, method, tid, invoiceNo, screenshotPath, note ->
                    val proof = PendingPaymentProof(
                        id = "prf_${System.currentTimeMillis()}",
                        invoiceNumber = invoiceNo,
                        userEmail = userPrefs.userEmail,
                        userName = userPrefs.userName.ifBlank { "FairGo User" },
                        userRole = userPrefs.userRole,
                        amountPkr = amount,
                        methodLabel = method,
                        tid = tid.trim(),
                        screenshotPath = screenshotPath,
                        note = note.trim()
                    )
                    prefs.addPaymentProof(proof)
                    paymentProofs = prefs.getPaymentProofs()
                    viewModel.submitWalletTopUpRequest(
                        userEmail = userPrefs.userEmail,
                        userName = userPrefs.userName,
                        userRole = userPrefs.userRole,
                        amountPkr = amount,
                        paymentMethod = method,
                        referenceCode = tid,
                        note = "Inv $invoiceNo ${note.trim()}".trim()
                    )
                    viewModel.routePrivacyMessage(
                        channel = "WHATSAPP",
                        invoiceNumber = invoiceNo,
                        recipientRole = userPrefs.userRole,
                        maskedTargetId = if (userPrefs.userRole == "DRIVER") "CAP-WAL" else "PAX-WAL",
                        eventType = "PAYMENT_PROOF_SUBMITTED",
                        body = "FairGo: Screenshot proof received for PKR $amount ($method, TID $tid, Inv $invoiceNo). Pending Admin approval.",
                        gatewayUrl = userPrefs.smsGatewayUrl,
                        gatewayApiKey = userPrefs.smsGatewayApiKey,
                        gatewayDeviceId = userPrefs.smsGatewayDeviceId
                    )
                },
                onGuestVerified = { displayName, phone, guardianPhone, paxToken ->
                    prefs.setVerifiedUser(
                        name = displayName,
                        role = "PARENT",
                        phone = phone,
                        email = userPrefs.userEmail.ifBlank { "${paxToken.lowercase()}@fairgo.local" },
                        cnic = "",
                        passengerVerificationStatus = "APPROVED",
                        isEmailOtpVerified = true
                    )
                    if (guardianPhone.isNotBlank()) {
                        prefs.saveEmergencyContact("Trusted Guardian", guardianPhone)
                    }
                    prefs.saveCachedUserToken(paxToken)
                    userPrefs = prefs.read()
                    viewModel.showSnackbar("Verified! Welcome $displayName • Masked ID $paxToken assigned (no CNIC required).")
                },
                onSaveReminderSettings = { enabled, pickH, pickM, dropH, dropM ->
                    prefs.saveReminderSettings(enabled, pickH, pickM, dropH, dropM)
                    userPrefs = prefs.read()
                    DailyReminderScheduler.scheduleDailyReminders(
                        context = context,
                        enabled = enabled,
                        pickHour = pickH,
                        pickMinute = pickM,
                        dropHour = dropH,
                        dropMinute = dropM,
                        isUrdu = userPrefs.language == AppLanguage.URDU
                    )
                    viewModel.showSnackbar(
                        if (enabled) {
                            "Daily reminders set for ${DailyReminderScheduler.formatTime(pickH, pickM)} & ${DailyReminderScheduler.formatTime(dropH, dropM)}"
                        } else {
                            "Daily reminders paused."
                        }
                    )
                },
                onParentArchiveEmailChange = { email ->
                    prefs.setParentArchiveEmail(email)
                    userPrefs = prefs.read()
                },
                onDriverArchiveEmailChange = { email ->
                    prefs.setDriverArchiveEmail(email)
                    userPrefs = prefs.read()
                },
                onExportPdfNow = {
                    viewModel.exportMonthlyPdf(
                        context = context,
                        parentEmail = userPrefs.parentArchiveEmail,
                        driverEmail = userPrefs.driverArchiveEmail,
                        onReady = { pdfFile, summary ->
                            prefs.recordArchive(System.currentTimeMillis(), summary)
                            userPrefs = prefs.read()
                            ContactActions.sharePdfReportViaEmail(
                                context = context,
                                pdfFile = pdfFile,
                                recipients = listOf(userPrefs.parentArchiveEmail, userPrefs.driverArchiveEmail),
                                subject = "SafeRide Monthly Chat & Safety Report (PDF)",
                                body = "Attached is your SafeRide Pakistan monthly report ($summary)."
                            )
                        }
                    )
                },
                onRunCleanupNow = {
                    viewModel.runThirtyDayAutoCleanup(
                        context = context,
                        parentEmail = userPrefs.parentArchiveEmail,
                        driverEmail = userPrefs.driverArchiveEmail,
                        silentIfNothingExpired = false,
                        onArchived = { pdfFile, summary ->
                            prefs.recordArchive(System.currentTimeMillis(), summary)
                            userPrefs = prefs.read()
                            if (pdfFile != null) {
                                ContactActions.sharePdfReportViaEmail(
                                    context = context,
                                    pdfFile = pdfFile,
                                    recipients = listOf(userPrefs.parentArchiveEmail, userPrefs.driverArchiveEmail),
                                    subject = "SafeRide 30-Day Cleanup Archive (PDF)",
                                    body = "Attached is your SafeRide archive report ($summary)."
                                )
                            }
                        }
                    )
                }
            )
        }

        if (showSettings && authOverlayMode == null && (userPrefs.gateStatus == GateStatus.VERIFIED || sessionGuestActive)) {
            SettingsModalSheet(
                userPrefs = userPrefs,
                onSelectLanguage = { lang ->
                    prefs.setLanguage(lang)
                    userPrefs = prefs.read()
                },
                onLoginExistingAccount = {
                    showSettings = false
                    authOverlayMode = AuthGateMode.SIGN_IN
                },
                onSwitchOrVerifyAccount = {
                    showSettings = false
                    authOverlayMode = AuthGateMode.OPTIONS
                },
                onSignOutAndLock = {
                    showSettings = false
                    sessionGuestActive = false
                    authOverlayMode = null
                    prefs.signOutAndLockSession()
                    userPrefs = prefs.read()
                    viewModel.showSnackbar("Profile locked & signed out safely.")
                },
                onEditProfile = {
                    showEditProfile = true
                },
                onUpdatePrivacyConsents = { shareLoc, shareAnalytics ->
                    prefs.savePrivacyConsents(shareLoc, shareAnalytics)
                    userPrefs = prefs.read()
                    viewModel.updatePrivacyConsents(userPrefs.userEmail, shareLoc, shareAnalytics)
                },
                onDownloadMyData = {
                    val exportText = viewModel.buildUserDataExport(
                        userPrefs.userEmail,
                        userPrefs.userName,
                        userPrefs.userRole
                    )
                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_SUBJECT, "FairGo Personal Data Export")
                        putExtra(android.content.Intent.EXTRA_TEXT, exportText)
                    }
                    runCatching {
                        context.startActivity(android.content.Intent.createChooser(sendIntent, "Download My FairGo Data"))
                    }
                },
                onDeleteMyAccount = {
                    val emailToDelete = userPrefs.userEmail
                    viewModel.deleteMyAccountAndData(emailToDelete) {
                        sessionGuestActive = false
                        authOverlayMode = null
                        prefs.signOutAndLockSession()
                        userPrefs = prefs.read()
                    }
                },
                onExportPdfNow = {
                    viewModel.exportMonthlyPdf(
                        context = context,
                        parentEmail = userPrefs.parentArchiveEmail,
                        driverEmail = userPrefs.driverArchiveEmail,
                        onReady = { pdfFile, summary ->
                            prefs.recordArchive(System.currentTimeMillis(), summary)
                            userPrefs = prefs.read()
                            ContactActions.sharePdfReportViaEmail(
                                context = context,
                                pdfFile = pdfFile,
                                recipients = listOf(userPrefs.parentArchiveEmail, userPrefs.driverArchiveEmail),
                                subject = "SafeRide Monthly Chat & Safety Report (PDF)",
                                body = "Attached is your SafeRide Pakistan monthly report ($summary)."
                            )
                        }
                    )
                },
                onDismiss = { showSettings = false }
            )
        }

        if (showEditProfile) {
            val matchingRequest = uiState.allPassengerVerifications.firstOrNull {
                (userPrefs.userEmail.isNotBlank() && it.email.equals(userPrefs.userEmail, ignoreCase = true)) ||
                    (userPrefs.userPhone.isNotBlank() && it.phoneNumber == userPrefs.userPhone)
            }
            val matchingDriver = uiState.allDrivers.firstOrNull {
                (userPrefs.userEmail.isNotBlank() && it.email.equals(userPrefs.userEmail, ignoreCase = true)) ||
                    (userPrefs.userPhone.isNotBlank() && it.phoneNumber == userPrefs.userPhone)
            }
            ProfileSettingsDialog(
                userPrefs = userPrefs,
                initialAddress = matchingRequest?.homeAddress ?: matchingDriver?.homeAddress.orEmpty(),
                onRequestSecurityOtp = viewModel::requestSensitiveEditOtp,
                onVerifySecurityOtp = viewModel::verifySensitiveEditOtp,
                onDismiss = { showEditProfile = false },
                onSave = { role, name, phone, email, cnic, address, photoPath, ownerVehicleLabel ->
                    val previousEmail = userPrefs.userEmail
                    coroutineScope.launch {
                        if (userPrefs.isEmailOtpVerified && previousEmail.isNotBlank()) {
                            val accountUpdate = viewModel.updateAccountProfileSecure(
                                currentEmail = previousEmail,
                                newEmail = email,
                                role = role,
                                fullName = name,
                                phoneNumber = phone,
                                cnicNumber = cnic,
                                homeAddress = address,
                                photoPath = photoPath
                            )
                            if (accountUpdate.isFailure) {
                                viewModel.showSnackbar(accountUpdate.exceptionOrNull()?.message ?: "Could not update profile.")
                                return@launch
                            }
                        }

                        val nextPaxStatus = when {
                            role == "PARENT" && userPrefs.passengerVerificationStatus.isNotBlank() ->
                                userPrefs.passengerVerificationStatus
                            role == "PARENT" -> "PENDING"
                            else -> ""
                        }
                        prefs.updateProfileDetails(
                            role = role,
                            name = name,
                            phone = phone,
                            email = email,
                            cnic = cnic,
                            address = address,
                            photoPath = photoPath,
                            ownerVehicleLabel = ownerVehicleLabel,
                            passengerVerificationStatus = nextPaxStatus
                        )
                        userPrefs = prefs.read()
                        if (role == "PARENT") {
                            if (matchingRequest != null) {
                                viewModel.updatePassengerVerificationInfo(matchingRequest, name, phone, email, cnic, address)
                            } else {
                                viewModel.submitPassengerVerification(name, phone, email, cnic, address, photoPath, "")
                            }
                        } else if (matchingDriver != null) {
                            viewModel.updateDriverBasicProfile(
                                driver = matchingDriver,
                                fullName = name,
                                phoneNumber = phone,
                                email = email,
                                cnicNumber = cnic,
                                homeAddress = address,
                                photoPath = photoPath
                            )
                        } else {
                            val roleTitle = if (role == "OWNER") "Van Owner" else "Driver"
                            viewModel.showSnackbar("$roleTitle profile saved securely!")
                        }
                        showEditProfile = false
                    }
                }
            )
        }

        val confirmationMessage = uiState.submissionConfirmationMessage
        if (confirmationMessage != null) {
            AlertDialog(
                onDismissRequest = viewModel::dismissSubmissionConfirmation,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Submission received",
                        tint = Emerald
                    )
                },
                title = {
                    Text(
                        text = "Submission Received",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(text = confirmationMessage)
                },
                confirmButton = {
                    Button(
                        onClick = viewModel::dismissSubmissionConfirmation,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Emerald,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("submission_confirmation_ok_button")
                    ) {
                        Text("OK", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        rootLegalDoc?.let { doc ->
            SafetyLegalDialog(
                docType = doc,
                onDismiss = { rootLegalDoc = null }
            )
        }
    }
}

@Composable
private fun SafeRideAppShell(
    uiState: SafeRideUiState,
    aiKycState: AiKycState,
    viewModel: SafeRideViewModel,
    userPrefs: com.example.data.UserPrefsState,
    onSyncPassengerStatus: (String) -> Unit,
    onSyncPassengerProfile: (name: String, phone: String, email: String, cnic: String, status: String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenHotelLogin: () -> Unit,
    onOpenSignIn: () -> Unit,
    onOpenAdminLogin: () -> Unit,
    onOpenRootLegal: (LegalDocType) -> Unit,
    adminPaymentAccount: com.example.data.AdminPaymentAccount,
    managedPaymentAccounts: List<ManagedPaymentAccount> = emptyList(),
    onSubmitPaymentProof: (amountPkr: Int, method: String, tid: String, invoiceNo: String, screenshotPath: String, note: String) -> Unit = { _, _, _, _, _, _ -> },
    onGuestVerified: (displayName: String, phone: String, guardianPhone: String, paxToken: String) -> Unit = { _, _, _, _ -> },
    onSaveReminderSettings: (Boolean, Int, Int, Int, Int) -> Unit,
    onParentArchiveEmailChange: (String) -> Unit,
    onDriverArchiveEmailChange: (String) -> Unit,
    onExportPdfNow: () -> Unit,
    onRunCleanupNow: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var activeRouteGuide by remember { mutableStateOf<RouteGuideData?>(null) }
    var openGpsInDriverMode by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showSosDialog by remember { mutableStateOf(false) }
    var sosTargetBooking by remember { mutableStateOf<BookingInquiryEntity?>(null) }
    var nightCheckInDismissed by remember { mutableStateOf(false) }
    var maskedCallDriver by remember { mutableStateOf<DriverEntity?>(null) }
    var maskedCallInvoice by remember { mutableStateOf("") }
    var maskedCallStatus by remember { mutableStateOf("CONFIRMED") }
    var maskedCallCompletedAt by remember { mutableStateOf(0L) }
    var guestGateActionLabel by remember { mutableStateOf<String?>(null) }
    val appPrefs = remember(context) { com.example.data.AppPreferences(context) }
    var livePrefs by remember(userPrefs) { mutableStateOf(userPrefs) }
    val isGuestUser = userPrefs.gateStatus != GateStatus.VERIFIED

    val currentAccount = remember(uiState.allUserAccounts, userPrefs.userEmail) {
        if (userPrefs.userEmail.isBlank()) null
        else uiState.allUserAccounts.firstOrNull { it.email.equals(userPrefs.userEmail, ignoreCase = true) }
    }
    val activeConfirmedRide = remember(uiState.allInquiries, userPrefs.userEmail) {
        uiState.allInquiries.firstOrNull {
            it.status == "CONFIRMED" && it.completedFarePkr == 0 &&
                (userPrefs.userEmail.isBlank() || it.parentEmail.equals(userPrefs.userEmail, ignoreCase = true))
        }
    }
    val isNightHour = remember {
        val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        h >= 21 || h < 5
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissSnackbar()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp
        val dashboardBadgeCount = uiState.pendingInquiryCount +
            uiState.pendingApprovalCount +
            uiState.openComplaintCount +
            if (uiState.isAdminMode) uiState.pendingPassengerVerificationCount else 0

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    SafeRideBottomBar(
                        selectedTab = uiState.selectedTab,
                        pendingCount = dashboardBadgeCount,
                        onSelectTab = viewModel::selectTab
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    SafeRideNavRail(
                        selectedTab = uiState.selectedTab,
                        pendingCount = dashboardBadgeCount,
                        onSelectTab = viewModel::selectTab
                    )
                }

                when (uiState.selectedTab) {
                    SafeRideTab.FIND_RIDE -> FindRideScreen(
                        uiState = uiState,
                        isVerifiedMember = userPrefs.gateStatus == GateStatus.VERIFIED,
                        onOpenSettings = onOpenSettings,
                        onSearchChange = viewModel::updateSearchQuery,
                        onSelectArea = viewModel::selectArea,
                        onSelectVehicleType = viewModel::selectVehicleType,
                        onSelectServiceMode = viewModel::selectServiceMode,
                        onFromCityChange = viewModel::updateFromCityFilter,
                        onToCityChange = viewModel::updateToCityFilter,
                        onSelectAcFilter = viewModel::selectAcFilter,
                        onToggleVerifiedOnly = viewModel::toggleVerifiedOnly,
                        onToggleFamilySafeMode = viewModel::toggleFamilySafeMode,
                        onToggleNearbyMe = viewModel::toggleNearbyMe,
                        onShowMessage = viewModel::showSnackbar,
                        onClearFilters = viewModel::clearFilters,
                        onOpenRegister = { viewModel.selectTab(SafeRideTab.REGISTER) },
                        onBookSeat = viewModel::openBookingModal,
                        onChat = viewModel::openChat,
                        onRouteMap = { driver ->
                            activeRouteGuide = RouteGuideData(
                                driverName = com.example.ui.util.FairGoPrivacyUtils.maskedCaptainLabel(driver.id, driver.fullName),
                                driverEmail = driver.email,
                                origin = driver.fromCity.ifBlank { driver.primaryArea },
                                destination = driver.toCity.ifBlank { "Hyderabad" },
                                tripType = if (driver.serviceMode == "Family Booking") "Return to Pickup Spot" else "Drop Only",
                                fareLabel = "${ContactActions.formatPkr(driver.monthlyFeePkr)}/${driver.pricingUnit.ifBlank { "month" }}"
                            )
                        },
                        onEmail = { driver ->
                            ContactActions.sendEmailForDriver(context, driver)
                        },
                        onCall = { driver ->
                            val relBooking = uiState.allInquiries.firstOrNull { it.driverId == driver.id }
                            maskedCallDriver = driver
                            maskedCallInvoice = relBooking?.invoiceNumber?.ifBlank {
                                com.example.ui.util.FairGoPrivacyUtils.invoiceNumber(relBooking.id, relBooking.createdAt)
                            } ?: ""
                            maskedCallStatus = relBooking?.status ?: "CONFIRMED"
                            maskedCallCompletedAt = relBooking?.completedAt ?: 0L
                        },
                        onSafetyOtp = viewModel::openOtpSheet,
                        onRateDriver = { driver -> viewModel.openTrustSheet(driver, initialTab = 0) },
                        onReportComplaint = { driver -> viewModel.openTrustSheet(driver, initialTab = 1) },
                        onOpenGpsTracker = { driver ->
                            openGpsInDriverMode = false
                            viewModel.openGpsTracker(driver)
                        },
                        onOpenAdminLogin = onOpenAdminLogin,
                        onOpenHelp = { showHelpDialog = true },
                        onOpenLegal = onOpenRootLegal,
                        onOpenSos = { booking ->
                            sosTargetBooking = booking ?: activeConfirmedRide
                            showSosDialog = true
                        },
                        onShareLiveTrip = { booking ->
                            val drv = uiState.allDrivers.firstOrNull { it.id == booking.driverId }
                            shareLiveTripViaWhatsApp(
                                context = context,
                                booking = booking,
                                driver = drv,
                                emergencyPhone = currentAccount?.emergencyContactPhone.orEmpty(),
                                isSos = false
                            )
                        },
                        onBannerView = viewModel::trackBannerView,
                        onBannerClick = { banner ->
                            viewModel.trackBannerClick(banner.id)
                            if (banner.targetType == "RESTAURANT") {
                                viewModel.selectTab(SafeRideTab.HOTELS)
                            }
                        },
                        currentUserEmail = livePrefs.userEmail,
                        parentGuardianToken = livePrefs.parentGuardianToken,
                        linkedChildPaxId = livePrefs.linkedChildPassengerId,
                        guardian2Name = livePrefs.guardian2Name,
                        guardian2Phone = livePrefs.guardian2Phone,
                        womenAutoShareEnabled = livePrefs.womenAutoShareEnabled,
                        womenAudioShieldEnabled = livePrefs.womenAudioShieldEnabled,
                        onSaveGuardianLink = { token, childPax ->
                            appPrefs.saveParentGuardianLink(token, childPax)
                            livePrefs = appPrefs.read()
                            viewModel.showSnackbar("Guardian token linked privately!")
                        },
                        onSaveWomenSafetySettings = { g2Name, g2Phone, autoShare, audioShield ->
                            appPrefs.saveWomenSafetySettings(g2Name, g2Phone, autoShare, audioShield)
                            livePrefs = appPrefs.read()
                            viewModel.showSnackbar("Mahfooz Safar safety preferences saved!")
                        },
                        onSaveSafetyMedia = viewModel::saveSafetyMediaRecord,
                        onUpdateMediaDecision = viewModel::updateSafetyMediaDecision,
                        onInstantSosByInvoice = { invNo ->
                            viewModel.processIncomingWebhookCommand("SOS $invNo", "SMS_TEXTBEE")
                            sosTargetBooking = activeConfirmedRide
                            showSosDialog = true
                        },
                        isGuestUser = isGuestUser,
                        onRequireGuestLogin = { label -> guestGateActionLabel = label },
                        modifier = Modifier.weight(1f)
                    )

                    SafeRideTab.HOTELS -> HotelsScreen(
                        hotels = uiState.allHotels,
                        menuItems = uiState.allMenuItems,
                        userPrefs = userPrefs,
                        onOpenHotelLogin = onOpenHotelLogin,
                        onSaveHotelProfile = viewModel::saveHotelProfile,
                        onSaveMenuItem = viewModel::saveMenuItem,
                        onDeleteMenuItem = viewModel::deleteMenuItem,
                        onToggleMenuItemAvailability = viewModel::toggleMenuItemAvailability,
                        onCallPhone = { phone -> ContactActions.dialPhoneNumber(context, phone) },
                        onFindBikeRider = {
                            viewModel.selectVehicleType("Bike Rider")
                            viewModel.selectTab(SafeRideTab.FIND_RIDE)
                        },
                        foodOrders = uiState.allFoodOrders,
                        restaurantReviews = uiState.allRestaurantReviews,
                        sponsoredBanners = uiState.allSponsoredBanners,
                        account = currentAccount,
                        onPlaceFoodOrder = { hotel, cName, cPhone, addr, itemsSummary, totalPkr, notes ->
                            viewModel.placeFoodOrder(
                                hotel = hotel,
                                customerEmail = userPrefs.userEmail,
                                customerName = cName,
                                customerPhone = cPhone,
                                deliveryAddress = addr,
                                itemsSummary = itemsSummary,
                                totalAmountPkr = totalPkr,
                                notes = notes
                            )
                        },
                        onUpdateFoodOrderStatus = viewModel::updateFoodOrderDecision,
                        onVerifyFoodHandover = viewModel::verifyFoodHandoverWithPin,
                        onMaskedCallCaptain = { ord ->
                            val cap = uiState.allDrivers.firstOrNull { it.id == ord.captainId }
                                ?: uiState.allDrivers.firstOrNull()
                            if (cap != null) {
                                maskedCallDriver = cap
                                maskedCallInvoice = ord.invoiceNumber.ifBlank {
                                    com.example.ui.util.FairGoPrivacyUtils.invoiceNumber(ord.id, ord.createdAt, true)
                                }
                                maskedCallStatus = if (ord.handoverVerified) "COMPLETED" else "CONFIRMED"
                                maskedCallCompletedAt = if (ord.handoverVerified) ord.updatedAt else 0L
                            }
                        },
                        onSubmitRestaurantReview = { hotel, stars, tags, comment ->
                            viewModel.submitRestaurantReview(
                                hotel = hotel,
                                reviewerName = userPrefs.userName,
                                reviewerEmail = userPrefs.userEmail,
                                starRating = stars,
                                tags = tags,
                                comment = comment
                            )
                        },
                        onRequestBoost = { hotel, title, subtitle ->
                            viewModel.requestRestaurantBoost(hotel, userPrefs.userEmail, title, subtitle)
                        },
                        onOpenHelp = { showHelpDialog = true },
                        onOpenWallet = { viewModel.selectTab(SafeRideTab.WALLET) },
                        onBannerView = viewModel::trackBannerView,
                        onBannerClick = { banner -> viewModel.trackBannerClick(banner.id) },
                        isGuestUser = isGuestUser,
                        onRequireGuestLogin = { label -> guestGateActionLabel = label },
                        modifier = Modifier.weight(1f)
                    )

                    SafeRideTab.WALLET -> WalletScreen(
                        userPrefs = userPrefs,
                        account = currentAccount,
                        allTransactions = uiState.allWalletTransactions,
                        onSubmitTopUp = { amount, method, refCode, note ->
                            viewModel.submitWalletTopUpRequest(
                                userEmail = userPrefs.userEmail,
                                userName = userPrefs.userName,
                                userRole = userPrefs.userRole,
                                amountPkr = amount,
                                paymentMethod = method,
                                referenceCode = refCode,
                                note = note
                            )
                        },
                        onOpenHelp = { showHelpDialog = true },
                        onOpenSignIn = onOpenSignIn,
                        activePaymentAccounts = managedPaymentAccounts,
                        onSubmitTopUpWithProof = onSubmitPaymentProof,
                        modifier = Modifier.weight(1f)
                    )

                    SafeRideTab.REGISTER -> DriverRegistrationScreen(
                        onBack = { viewModel.selectTab(SafeRideTab.FIND_RIDE) },
                        onSubmitDriver = { name, phone, email, type, model, plate, area, route, morning, afternoon, seats, fee, isAc, focus, serviceMode, pricingUnit, fromCity, toCity, cnic, address, license, driverPhoto, cnicPhoto, licensePhoto, isOwner, ownerName, ownerPhone, livenessPhoto, livenessVideo, hasRouteAssigned, licenseStatus, vehicleRegCardPhotoPath ->
                            viewModel.registerDriver(
                                fullName = name,
                                phoneNumber = phone,
                                email = email,
                                vehicleType = type,
                                vehicleModel = model,
                                registrationNumber = plate,
                                primaryArea = area,
                                routeDescription = route,
                                morningTime = morning,
                                afternoonTime = afternoon,
                                totalSeats = seats,
                                monthlyFeePkr = fee,
                                isAc = isAc,
                                serviceFocus = focus,
                                serviceMode = serviceMode,
                                pricingUnit = pricingUnit,
                                fromCity = fromCity,
                                toCity = toCity,
                                cnicNumber = cnic,
                                homeAddress = address,
                                licenseNumber = license,
                                driverPhotoPath = driverPhoto,
                                cnicPhotoPath = cnicPhoto,
                                licensePhotoPath = licensePhoto,
                                isOwnerSubmittingForDriver = isOwner,
                                ownerName = ownerName,
                                ownerPhone = ownerPhone,
                                livenessPhotoPath = livenessPhoto,
                                livenessVideoPath = livenessVideo,
                                hasRouteAssigned = hasRouteAssigned,
                                licenseStatus = licenseStatus,
                                vehicleRegCardPhotoPath = vehicleRegCardPhotoPath
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )

                    SafeRideTab.DASHBOARD -> DriverDashboardScreen(
                        uiState = uiState,
                        userPrefs = userPrefs,
                        onBack = { viewModel.selectTab(SafeRideTab.FIND_RIDE) },
                        onSelectStatusFilter = viewModel::selectDashboardStatus,
                        onConfirmInquiry = { inquiry -> viewModel.confirmInquiry(inquiry, userPrefs.userEmail) },
                        onDeclineInquiry = viewModel::declineInquiry,
                        onReopenInquiry = viewModel::reopenInquiry,
                        onOpenInquiryRouteMap = { inquiry ->
                            val matchingDriver = uiState.allDrivers.find { it.id == inquiry.driverId }
                            activeRouteGuide = RouteGuideData(
                                driverName = inquiry.driverName,
                                driverEmail = matchingDriver?.email ?: inquiry.parentEmail,
                                origin = inquiry.pickupLocation,
                                destination = inquiry.schoolName,
                                tripType = inquiry.preferredShift,
                                fareLabel = matchingDriver?.let {
                                    "${ContactActions.formatPkr(it.monthlyFeePkr)}/${it.pricingUnit.ifBlank { "month" }}"
                                } ?: "Agreed Fare",
                                landmarkNote = inquiry.notes
                            )
                        },
                        onEmailParent = { inquiry ->
                            val matchingDriver = uiState.allDrivers.find { it.id == inquiry.driverId }
                            ContactActions.sendEmailForInquiry(
                                context = context,
                                driverEmail = matchingDriver?.email ?: "",
                                inquiry = inquiry
                            )
                        },
                        onCallParent = { inquiry ->
                            val drv = uiState.allDrivers.firstOrNull { it.id == inquiry.driverId }
                            if (drv != null) {
                                maskedCallDriver = drv
                                maskedCallInvoice = inquiry.invoiceNumber.ifBlank {
                                    com.example.ui.util.FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt)
                                }
                                maskedCallStatus = inquiry.status
                                maskedCallCompletedAt = inquiry.completedAt
                            }
                        },
                        onAdjustSeats = viewModel::adjustDriverSeats,
                        onToggleAdminMode = viewModel::toggleAdminMode,
                        onToggleDriverVerified = viewModel::setDriverVerified,
                        onRemoveDriver = viewModel::removeDriver,
                        onAddNewVehicle = { viewModel.selectTab(SafeRideTab.REGISTER) },
                        onSaveReminderSettings = onSaveReminderSettings,
                        onTestReminder = { phase, timeLabel ->
                            DailyReminderScheduler.showReminderNotification(
                                context = context,
                                phase = phase,
                                timeLabel = timeLabel,
                                isUrdu = userPrefs.language == AppLanguage.URDU
                            )
                            viewModel.showSnackbar("Reminder notification sent for $timeLabel!")
                        },
                        onLogChildSafety = viewModel::logChildSafety,
                        onParentArchiveEmailChange = onParentArchiveEmailChange,
                        onDriverArchiveEmailChange = onDriverArchiveEmailChange,
                        onExportPdfNow = onExportPdfNow,
                        onRunCleanupNow = onRunCleanupNow,
                        aiKycState = aiKycState,
                        onRunAiKyc = viewModel::runAiKycVerification,
                        onResetAiKyc = viewModel::resetAiKycState,
                        onOpenOtpForInquiry = { inquiry ->
                            val matchingDriver = uiState.allDrivers.find { it.id == inquiry.driverId }
                            if (matchingDriver != null) {
                                viewModel.openOtpSheet(matchingDriver)
                            }
                        },
                        onUpdateComplaintStatus = viewModel::updateComplaintStatus,
                        onUpdateDriverRoute = viewModel::updateDriverRoute,
                        onUpdateDriverProfilePhoto = viewModel::updateDriverProfilePhoto,
                        onUpdatePassengerVerificationStatus = { request, status, note ->
                            viewModel.updatePassengerVerificationStatus(request, status, note)
                            val matchesCurrentUser = userPrefs.userRole == "PARENT" && (
                                (userPrefs.userEmail.isNotBlank() && userPrefs.userEmail.equals(request.email, ignoreCase = true)) ||
                                    (userPrefs.userPhone.isNotBlank() && userPrefs.userPhone == request.phoneNumber)
                                )
                            if (matchesCurrentUser) {
                                onSyncPassengerStatus(status)
                            }
                        },
                        onUpdatePassengerVerificationInfo = { request, name, phone, email, cnic, address ->
                            viewModel.updatePassengerVerificationInfo(request, name, phone, email, cnic, address)
                            val matchesCurrentUser = userPrefs.userRole == "PARENT" && (
                                (userPrefs.userEmail.isNotBlank() && userPrefs.userEmail.equals(request.email, ignoreCase = true)) ||
                                    (userPrefs.userPhone.isNotBlank() && userPrefs.userPhone == request.phoneNumber)
                                )
                            if (matchesCurrentUser) {
                                onSyncPassengerProfile(name, phone, email, cnic, request.status)
                            }
                        },
                        onDeletePassengerVerification = viewModel::deletePassengerVerification,
                        onOpenGpsTracker = { driver ->
                            openGpsInDriverMode = true
                            viewModel.openGpsTracker(driver)
                        },
                        onOpenSettings = onOpenSettings,
                        adminPaymentAccount = adminPaymentAccount,
                        onSubmitDriverPayment = { driver, path, txId, amount ->
                            viewModel.submitDriverPaymentScreenshot(driver, path, txId, amount, adminPaymentAccount)
                        },
                        account = currentAccount,
                        onOpenHelp = { showHelpDialog = true },
                        onOpenWallet = { viewModel.selectTab(SafeRideTab.WALLET) },
                        onOpenLegal = onOpenRootLegal,
                        onVerifyRideOtp = viewModel::verifyInquiryRideOtp,
                        onCompleteRideWithCommission = { inquiry, fare ->
                            viewModel.completeInquiryRideWithCommission(inquiry, userPrefs.userEmail, fare)
                            viewModel.scheduleSafeArrivalCheck(inquiry)
                        },
                        onBannerView = viewModel::trackBannerView,
                        onBannerClick = { banner -> viewModel.trackBannerClick(banner.id) },
                        onDriverSelfieVerified = viewModel::recordDriverSelfieCheck,
                        onDriverGoOffline = viewModel::setDriverOffline,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    // Post-Ride "Safe Arrival Check-in" prompt (1 min after trip completion)
    val safeArrivalInquiry = uiState.pendingSafeArrivalInquiry
    if (safeArrivalInquiry != null) {
        com.example.ui.components.SafeArrivalCheckInDialog(
            inquiry = safeArrivalInquiry,
            onConfirmSafe = { viewModel.dismissSafeArrivalCheck(isSafe = true, inquiry = safeArrivalInquiry) },
            onNeedHelp = {
                viewModel.dismissSafeArrivalCheck(isSafe = false, inquiry = safeArrivalInquiry)
                sosTargetBooking = safeArrivalInquiry
                showSosDialog = true
            }
        )
    }

    // In-app Real-Time Security Alert Banner
    val secBanner = uiState.activeSecurityBanner
    if (!secBanner.isNullOrBlank()) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = viewModel::dismissSecurityBanner,
            title = { androidx.compose.material3.Text("FairGo Security Alert", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
            text = { androidx.compose.material3.Text(secBanner) },
            confirmButton = {
                androidx.compose.material3.Button(onClick = viewModel::dismissSecurityBanner) {
                    androidx.compose.material3.Text("Got It")
                }
            }
        )
    }

    // Book Seat Modal Bottom Sheet
    val activeDriver = uiState.bookingDriver
    if (activeDriver != null) {
        BookSeatModalSheet(
            driver = activeDriver,
            submittedInquiry = uiState.lastSubmittedInquiry,
            onDismiss = viewModel::closeBookingModal,
            onSubmit = { parentName, contact, parentEmail, child, pickup, school, seats, shift, notes ->
                viewModel.submitBookingInquiry(
                    driver = activeDriver,
                    parentName = parentName,
                    contactNumber = contact,
                    parentEmail = parentEmail,
                    childName = child,
                    pickupLocation = pickup,
                    schoolName = school,
                    seatsRequested = seats,
                    preferredShift = shift,
                    notes = notes
                )
            },
            onEmailDriver = { inquiry ->
                val email = uiState.lastSubmittedDriverEmail ?: activeDriver.email
                ContactActions.sendEmailForInquiry(context, email, inquiry)
            },
            onOpenChat = {
                viewModel.openChat(activeDriver)
            },
            onOpenDashboard = {
                viewModel.closeBookingModal()
                viewModel.selectTab(SafeRideTab.DASHBOARD)
            }
        )
    }

    // In-App Masked Relay Call Dialog (Zero Phone/CNIC Leak + 15-min Post-Trip Expiry)
    val callCaptain = maskedCallDriver
    if (callCaptain != null) {
        com.example.ui.components.InAppMaskedCallDialog(
            driver = callCaptain,
            invoiceNumber = maskedCallInvoice,
            tripStatus = maskedCallStatus,
            completedAtMs = maskedCallCompletedAt,
            onDismiss = { maskedCallDriver = null }
        )
    }

    // Mandatory Guest Login Gate Dialog (4-digit OTP, Privacy-First — No CNIC / Home Address)
    guestGateActionLabel?.let { actionLabel ->
        GuestLoginGateDialog(
            actionLabel = actionLabel,
            onDismiss = { guestGateActionLabel = null },
            onVerified = { displayName, phone, guardianPhone, paxToken ->
                onGuestVerified(displayName, phone, guardianPhone, paxToken)
                guestGateActionLabel = null
            }
        )
    }

    // Encrypted Chat Modal Bottom Sheet (Zero Phone/CNIC Leak + 15-min Post-Trip Expiry)
    val activeChatDriver = uiState.activeChatDriver
    if (activeChatDriver != null) {
        val threadMessages = uiState.allChatMessages.filter { it.driverId == activeChatDriver.id }
        val relBooking = uiState.allInquiries.firstOrNull { it.driverId == activeChatDriver.id }
        DriverChatSheet(
            driver = activeChatDriver,
            messages = threadMessages,
            onDismiss = viewModel::closeChat,
            onSendMessage = { text, role, photoPath ->
                viewModel.sendChatMessage(activeChatDriver, text, role, photoPath)
            },
            onEmailDriver = {
                ContactActions.sendEmailForDriver(context, activeChatDriver)
            },
            onExportPdfEmail = onExportPdfNow,
            invoiceNumber = relBooking?.invoiceNumber?.ifBlank {
                com.example.ui.util.FairGoPrivacyUtils.invoiceNumber(relBooking.id, relBooking.createdAt)
            } ?: "",
            tripStatus = relBooking?.status ?: "CONFIRMED",
            completedAtMs = relBooking?.completedAt ?: 0L
        )
    }

    // Dispute-Free Driver Drop-Off Route Map Guide Sheet
    val routeGuide = activeRouteGuide
    if (routeGuide != null) {
        RouteGuideMapSheet(
            driverName = routeGuide.driverName,
            driverEmail = routeGuide.driverEmail,
            initialOrigin = routeGuide.origin,
            initialDestination = routeGuide.destination,
            initialTripType = routeGuide.tripType,
            fareLabel = routeGuide.fareLabel,
            initialLandmarkNote = routeGuide.landmarkNote,
            onDismiss = { activeRouteGuide = null }
        )
    }

    // In-App Only Safety OTP Sheet (No SMS)
    val activeOtpDriver = uiState.activeOtpDriver
    if (activeOtpDriver != null) {
        val driverOtps = uiState.allOtps.filter { it.driverId == activeOtpDriver.id }
        SafetyOtpSheet(
            driver = activeOtpDriver,
            otps = driverOtps,
            defaultPassengerName = userPrefs.userName,
            onGenerateOtp = { phase, passengerName ->
                viewModel.generateSafetyOtp(activeOtpDriver, phase, passengerName)
            },
            onVerifyOtp = { otp, enteredCode ->
                viewModel.verifySafetyOtp(activeOtpDriver, otp, enteredCode)
            },
            onShareStatusToChat = { message ->
                viewModel.sendChatMessage(activeOtpDriver, message, "PASSENGER")
                viewModel.showSnackbar("Alert posted inside SafeRide In-App Chat.")
            },
            onDismiss = viewModel::closeOtpSheet
        )
    }

    // Driver Ratings (Behavior & Goodness) & Complaints Sheet
    val activeTrustDriver = uiState.activeTrustDriver
    if (activeTrustDriver != null) {
        val driverReviews = uiState.allReviews.filter { it.driverId == activeTrustDriver.id }
        val driverComplaints = uiState.allComplaints.filter { it.driverId == activeTrustDriver.id }
        DriverTrustSheet(
            driver = activeTrustDriver,
            reviews = driverReviews,
            complaints = driverComplaints,
            initialTab = uiState.activeTrustInitialTab,
            defaultUserName = userPrefs.userName,
            defaultUserEmail = userPrefs.userEmail.ifBlank { userPrefs.parentArchiveEmail },
            onSubmitReview = { reviewerName, overall, behavior, goodness, safety, comment ->
                viewModel.submitDriverReview(activeTrustDriver, reviewerName, overall, behavior, goodness, safety, comment)
            },
            onSubmitComplaint = { reporterName, reporterEmail, category, severity, description ->
                viewModel.submitComplaint(activeTrustDriver, reporterName, reporterEmail, category, severity, description)
            },
            onEmailComplaintCopy = { reporterName, reporterEmail, category, severity, description ->
                ContactActions.sendEmailForComplaint(
                    context = context,
                    driverName = activeTrustDriver.fullName,
                    vehiclePlate = activeTrustDriver.registrationNumber,
                    reporterName = reporterName,
                    reporterEmail = reporterEmail,
                    category = category,
                    severity = severity,
                    description = description
                )
            },
            onDismiss = viewModel::closeTrustSheet
        )
    }

    // Live School Pick & Drop GPS Tracker Sheet (All Vehicles)
    val activeGpsDriver = uiState.activeGpsDriver
    if (activeGpsDriver != null) {
        val freshGpsDriver = uiState.allDrivers.find { it.id == activeGpsDriver.id } ?: activeGpsDriver
        GpsTrackerSheet(
            driver = freshGpsDriver,
            gpsPoints = uiState.allGpsPoints,
            initialDriverControlsTab = openGpsInDriverMode,
            onStartGpsPhase = { phase -> viewModel.startVehicleGps(freshGpsDriver, phase) },
            onRecordGpsFix = { phase, lat, lng, speedKmh, accuracyM ->
                viewModel.recordVehicleGpsFix(freshGpsDriver.id, phase, lat, lng, speedKmh, accuracyM)
            },
            onStopGpsAllOff = { viewModel.stopVehicleGpsAllOff(freshGpsDriver) },
            onShowMessage = viewModel::showSnackbar,
            onDismiss = viewModel::closeGpsTracker
        )
    }

    if (showHelpDialog) {
        HelpSupportDialog(
            userEmail = userPrefs.userEmail,
            userName = userPrefs.userName,
            userRole = userPrefs.userRole,
            onSubmitTicket = { issueType, message ->
                viewModel.submitSupportTicket(
                    userEmail = userPrefs.userEmail,
                    userName = userPrefs.userName,
                    userRole = userPrefs.userRole,
                    issueType = issueType,
                    message = message
                )
            },
            onDismiss = { showHelpDialog = false }
        )
    }

    if (showSosDialog) {
        val target = sosTargetBooking ?: activeConfirmedRide
        val drv = target?.let { b -> uiState.allDrivers.firstOrNull { it.id == b.driverId } }
        SosEmergencyDialog(
            activeBooking = target,
            driver = drv,
            emergencyContactName = currentAccount?.emergencyContactName.orEmpty(),
            emergencyContactPhone = currentAccount?.emergencyContactPhone.orEmpty(),
            onFlagAdminSos = { booking -> viewModel.triggerBookingSos(booking, triggered = true) },
            onDismiss = { showSosDialog = false }
        )
    }

    if (activeConfirmedRide != null && isNightHour && !nightCheckInDismissed && !showSosDialog) {
        NightSafetyCheckInDialog(
            onSafe = { nightCheckInDismissed = true },
            onNeedHelp = {
                nightCheckInDismissed = true
                sosTargetBooking = activeConfirmedRide
                showSosDialog = true
            }
        )
    }
}

@Composable
private fun SafeRideBottomBar(
    selectedTab: SafeRideTab,
    pendingCount: Int,
    onSelectTab: (SafeRideTab) -> Unit
) {
    val s = LocalAppStrings.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        SafeRideTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val label = when (tab) {
                SafeRideTab.FIND_RIDE -> s.navFindRide
                SafeRideTab.HOTELS -> s.navHotels
                SafeRideTab.REGISTER -> s.navRegister
                SafeRideTab.WALLET -> "Wallet"
                SafeRideTab.DASHBOARD -> s.navDashboard
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(tab = tab, label = label, selected = selected, pendingCount = pendingCount)
                },
                label = { Text(label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun SafeRideNavRail(
    selectedTab: SafeRideTab,
    pendingCount: Int,
    onSelectTab: (SafeRideTab) -> Unit
) {
    val s = LocalAppStrings.current
    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
        SafeRideTab.entries.forEach { tab ->
            val selected = selectedTab == tab
            val label = when (tab) {
                SafeRideTab.FIND_RIDE -> s.navFindRide
                SafeRideTab.HOTELS -> s.navHotels
                SafeRideTab.REGISTER -> s.navRegister
                SafeRideTab.WALLET -> "Wallet"
                SafeRideTab.DASHBOARD -> s.navDashboard
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    TabIconWithBadge(tab = tab, label = label, selected = selected, pendingCount = pendingCount)
                },
                label = { Text(label, maxLines = 1) }
            )
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: SafeRideTab,
    label: String,
    selected: Boolean,
    pendingCount: Int
) {
    val icon = when (tab) {
        SafeRideTab.FIND_RIDE -> if (selected) Icons.Rounded.DirectionsBus else Icons.Outlined.DirectionsBus
        SafeRideTab.HOTELS -> if (selected) Icons.Rounded.Restaurant else Icons.Outlined.Restaurant
        SafeRideTab.REGISTER -> if (selected) Icons.Rounded.AddCircle else Icons.Outlined.AddCircleOutline
        SafeRideTab.WALLET -> if (selected) Icons.Rounded.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet
        SafeRideTab.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
    }

    if (tab == SafeRideTab.DASHBOARD && pendingCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) {
                    Text(pendingCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}
