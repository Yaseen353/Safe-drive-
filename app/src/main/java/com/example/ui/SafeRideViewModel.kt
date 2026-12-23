package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminPaymentAccount
import com.example.data.SafeRideRepository
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChildSafetyLogEntity
import com.example.data.local.ComplaintEntity
import com.example.data.local.DriverEntity
import com.example.data.local.DriverReviewEntity
import com.example.data.local.GpsPointEntity
import com.example.data.local.HotelRestaurantEntity
import com.example.data.local.InquiryStatus
import com.example.data.local.FoodOrderEntity
import com.example.data.local.MenuItemEntity
import com.example.data.local.MessageLogEntity
import com.example.data.local.PassengerVerificationEntity
import com.example.data.local.RestaurantReviewEntity
import com.example.data.local.RideOtpEntity
import com.example.data.local.SafetyMediaEntity
import com.example.data.local.SecurityAlertEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.data.local.SupportTicketEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.util.DataPrivacyMasker
import com.example.ui.util.EmailOtpAuthService
import com.example.ui.util.FairGoMessageRouter
import com.example.ui.util.FairGoPrivacyUtils
import com.example.ui.util.InputSanitizer
import com.example.ui.util.LicensePolicy
import com.example.ui.util.ParsedGatewayCommand
import com.example.ui.util.TrialPolicy
import com.example.ui.util.WalletLedgerCrypto
import com.example.ui.util.AiFaceMatchResult
import com.example.ui.util.AiKycState
import com.example.ui.util.AiKycVerifier
import com.example.ui.util.AiSecurityAndPaymentVerifier
import com.example.ui.util.AuthOtpRequestResult
import com.example.ui.util.AuthVerifyResult
import com.example.ui.util.MonthlyPdfArchiver
import com.example.ui.util.NearbyLocationHelper
import com.example.ui.util.SafeAuthController
import com.example.ui.util.UserCoords
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val VIEW_MODEL_TAG = "SafeRideViewModel"

enum class SafeRideTab(val label: String) {
    FIND_RIDE("Find Ride"),
    HOTELS("Food & Hotels"),
    REGISTER("List Vehicle"),
    WALLET("Wallet"),
    DASHBOARD("Dashboard")
}

enum class AcFilter(val label: String) {
    ALL("All"),
    AC("AC"),
    NON_AC("Non-AC")
}

enum class VehicleCategory(val typeKey: String, val label: String) {
    ALL("All", "All Rides"),
    SCHOOL_VAN("School Van", "School Vans"),
    HIACE("Hiace", "Hiace Shuttles"),
    CARPOOL("Car", "Car / Carpool"),
    RICKSHAW("Rickshaw", "Rickshaws"),
    BIKE_RIDER("Bike Rider", "Bike Riders")
}

enum class ServiceModeFilter(val modeKey: String, val label: String) {
    ALL("All", "All Services"),
    POINT_TO_POINT("Point-to-Point", "From → To"),
    FAMILY("Family Booking", "Family"),
    FOR_RENT("For Rent", "For Rent"),
    MONTHLY("Monthly Pick & Drop", "Pick & Drop")
}

data class SafeRideUiState(
    val selectedTab: SafeRideTab = SafeRideTab.FIND_RIDE,
    val allDrivers: List<DriverEntity> = emptyList(),
    val filteredDrivers: List<DriverEntity> = emptyList(),
    val allInquiries: List<BookingInquiryEntity> = emptyList(),
    val filteredInquiries: List<BookingInquiryEntity> = emptyList(),
    val allChatMessages: List<ChatMessageEntity> = emptyList(),
    val allSafetyLogs: List<ChildSafetyLogEntity> = emptyList(),
    val allOtps: List<RideOtpEntity> = emptyList(),
    val allReviews: List<DriverReviewEntity> = emptyList(),
    val allComplaints: List<ComplaintEntity> = emptyList(),
    val allPassengerVerifications: List<PassengerVerificationEntity> = emptyList(),
    val allGpsPoints: List<GpsPointEntity> = emptyList(),
    val allHotels: List<HotelRestaurantEntity> = emptyList(),
    val allMenuItems: List<MenuItemEntity> = emptyList(),
    val allUserAccounts: List<UserAccountEntity> = emptyList(),
    val allWalletTransactions: List<WalletTransactionEntity> = emptyList(),
    val allFoodOrders: List<FoodOrderEntity> = emptyList(),
    val allRestaurantReviews: List<RestaurantReviewEntity> = emptyList(),
    val allSponsoredBanners: List<SponsoredBannerEntity> = emptyList(),
    val allSupportTickets: List<SupportTicketEntity> = emptyList(),
    val allSecurityAlerts: List<SecurityAlertEntity> = emptyList(),
    val allMessageLogs: List<MessageLogEntity> = emptyList(),
    val allSafetyMedia: List<SafetyMediaEntity> = emptyList(),
    val unresolvedSecurityAlertCount: Int = 0,
    val activeSecurityBanner: String? = null,
    val pendingSafeArrivalInquiry: BookingInquiryEntity? = null,
    val pendingTopUpCount: Int = 0,
    val openTicketCount: Int = 0,
    val sosAlertCount: Int = 0,
    val totalPlatformCommissionPkr: Int = 0,
    val pendingPassengerVerificationCount: Int = 0,
    val openComplaintCount: Int = 0,
    val driverAverageRatings: Map<Long, Pair<Float, Int>> = emptyMap(),
    val searchQuery: String = "",
    val selectedArea: String = "All",
    val selectedVehicleType: String = "All",
    val selectedServiceMode: String = "All",
    val fromCityFilter: String = "",
    val toCityFilter: String = "",
    val selectedAcFilter: AcFilter = AcFilter.ALL,
    val verifiedOnly: Boolean = false,
    val familySafeMode: Boolean = false,
    val nearbyOnly: Boolean = false,
    val userCoords: UserCoords? = null,
    val driverDistancesKm: Map<Long, Double> = emptyMap(),
    val isAdminMode: Boolean = false,
    val dashboardStatusFilter: String = "All",
    val pendingInquiryCount: Int = 0,
    val confirmedInquiryCount: Int = 0,
    val verifiedDriverCount: Int = 0,
    val pendingApprovalCount: Int = 0,
    val pendingListingCount: Int = 0,
    val approvedListingCount: Int = 0,
    val bookingDriver: DriverEntity? = null,
    val activeChatDriver: DriverEntity? = null,
    val activeOtpDriver: DriverEntity? = null,
    val activeTrustDriver: DriverEntity? = null,
    val activeTrustInitialTab: Int = 0,
    val activeGpsDriver: DriverEntity? = null,
    val lastSubmittedInquiry: BookingInquiryEntity? = null,
    val lastSubmittedDriverEmail: String? = null,
    val submissionConfirmationMessage: String? = null,
    val snackbarMessage: String? = null
)

private data class FilterState(
    val selectedTab: SafeRideTab = SafeRideTab.FIND_RIDE,
    val searchQuery: String = "",
    val selectedArea: String = "All",
    val selectedVehicleType: String = "All",
    val selectedServiceMode: String = "All",
    val fromCityFilter: String = "",
    val toCityFilter: String = "",
    val selectedAcFilter: AcFilter = AcFilter.ALL,
    val verifiedOnly: Boolean = false,
    val familySafeMode: Boolean = false,
    val nearbyOnly: Boolean = false,
    val userCoords: UserCoords? = null,
    val isAdminMode: Boolean = false,
    val dashboardStatusFilter: String = "All",
    val bookingDriver: DriverEntity? = null,
    val activeChatDriver: DriverEntity? = null,
    val activeOtpDriver: DriverEntity? = null,
    val activeTrustDriver: DriverEntity? = null,
    val activeTrustInitialTab: Int = 0,
    val activeGpsDriver: DriverEntity? = null,
    val lastSubmittedInquiry: BookingInquiryEntity? = null,
    val lastSubmittedDriverEmail: String? = null,
    val submissionConfirmationMessage: String? = null,
    val snackbarMessage: String? = null,
    val activeSecurityBanner: String? = null,
    val pendingSafeArrivalInquiry: BookingInquiryEntity? = null
)

private data class PlatformExtraBundle(
    val userAccounts: List<UserAccountEntity>,
    val walletTransactions: List<WalletTransactionEntity>,
    val foodOrders: List<FoodOrderEntity>,
    val restaurantReviews: List<RestaurantReviewEntity>,
    val sponsoredBanners: List<SponsoredBannerEntity>,
    val supportTickets: List<SupportTicketEntity>,
    val securityAlerts: List<SecurityAlertEntity>,
    val messageLogs: List<MessageLogEntity>,
    val safetyMedia: List<SafetyMediaEntity>
)

private data class TrustDataBundle(
    val otps: List<RideOtpEntity>,
    val reviews: List<DriverReviewEntity>,
    val complaints: List<ComplaintEntity>,
    val passengerVerifications: List<PassengerVerificationEntity>,
    val gpsPoints: List<GpsPointEntity>,
    val hotels: List<HotelRestaurantEntity>,
    val menuItems: List<MenuItemEntity>,
    val extra: PlatformExtraBundle
)

class SafeRideViewModel(
    private val repository: SafeRideRepository
) : ViewModel() {

    private val filters = MutableStateFlow(FilterState())
    private val secureRandom = SecureRandom()
    private val aiKycVerifier by lazy { AiKycVerifier() }
    private val aiSecurityPaymentVerifier by lazy { AiSecurityAndPaymentVerifier() }
    private val safeAuthController by lazy { SafeAuthController(repository) }
    private val _aiKycState = MutableStateFlow<AiKycState>(AiKycState.Idle)
    val aiKycState: StateFlow<AiKycState> = _aiKycState.asStateFlow()

    private val extraBundleFlow = combine(
        combine(repository.userAccounts, repository.walletTransactions) { a, w -> a to w },
        combine(repository.foodOrders, repository.restaurantReviews) { f, r -> f to r },
        combine(repository.sponsoredBanners, repository.supportTickets, repository.allSecurityAlerts) { b, t, s ->
            Triple(b, t, s)
        },
        combine(repository.allMessageLogs, repository.allSafetyMedia) { m, sm -> m to sm }
    ) { acctWallet, foodRev, bannerTicketAlert, msgMedia ->
        PlatformExtraBundle(
            userAccounts = acctWallet.first,
            walletTransactions = acctWallet.second,
            foodOrders = foodRev.first,
            restaurantReviews = foodRev.second,
            sponsoredBanners = bannerTicketAlert.first,
            supportTickets = bannerTicketAlert.second,
            securityAlerts = bannerTicketAlert.third,
            messageLogs = msgMedia.first,
            safetyMedia = msgMedia.second
        )
    }

    private val hotelsAndMenusFlow = combine(
        repository.hotels,
        repository.menuItems,
        extraBundleFlow
    ) { hotels, menuItems, extra -> Triple(hotels, menuItems, extra) }

    private val trustFlow = combine(
        repository.otps,
        repository.reviews,
        repository.complaints,
        combine(repository.passengerVerifications, repository.gpsPoints) { p, g -> p to g },
        hotelsAndMenusFlow
    ) { otps, reviews, complaints, paxAndGps, hotelsMenusExtra ->
        TrustDataBundle(
            otps = otps,
            reviews = reviews,
            complaints = complaints,
            passengerVerifications = paxAndGps.first,
            gpsPoints = paxAndGps.second,
            hotels = hotelsMenusExtra.first,
            menuItems = hotelsMenusExtra.second,
            extra = hotelsMenusExtra.third
        )
    }

    val uiState: StateFlow<SafeRideUiState> = combine(
        repository.drivers,
        repository.inquiries,
        repository.chatMessages,
        repository.safetyLogs,
        combine(filters, trustFlow) { f, t -> f to t }
    ) { drivers, inquiries, messages, safetyLogs, filterAndTrust ->
        val f = filterAndTrust.first
        val trust = filterAndTrust.second
        val query = f.searchQuery.trim().lowercase()
        val fromQ = f.fromCityFilter.trim().lowercase()
        val toQ = f.toCityFilter.trim().lowercase()
        val matchingDrivers = drivers.filter { driver ->
            // Public Home page only displays Admin-approved listings
            if (driver.approvalStatus != "APPROVED") return@filter false
            val areaMatches = f.selectedArea == "All" ||
                driver.primaryArea.equals(f.selectedArea, ignoreCase = true) ||
                driver.routeDescription.contains(f.selectedArea, ignoreCase = true) ||
                driver.fromCity.contains(f.selectedArea, ignoreCase = true) ||
                driver.toCity.contains(f.selectedArea, ignoreCase = true)
            val typeMatches = f.selectedVehicleType == "All" ||
                driver.vehicleType.equals(f.selectedVehicleType, ignoreCase = true)
            val modeMatches = f.selectedServiceMode == "All" ||
                driver.serviceMode.equals(f.selectedServiceMode, ignoreCase = true)
            val fromMatches = fromQ.isEmpty() ||
                driver.fromCity.lowercase().contains(fromQ) ||
                driver.primaryArea.lowercase().contains(fromQ) ||
                driver.routeDescription.lowercase().contains(fromQ)
            val toMatches = toQ.isEmpty() ||
                driver.toCity.lowercase().contains(toQ) ||
                driver.toCity.equals("Anywhere", ignoreCase = true) ||
                driver.routeDescription.lowercase().contains(toQ)
            val acMatches = when (f.selectedAcFilter) {
                AcFilter.ALL -> true
                AcFilter.AC -> driver.isAc
                AcFilter.NON_AC -> !driver.isAc
            }
            val verifiedMatches = (!f.verifiedOnly && !f.familySafeMode) || driver.isVerified
            val searchMatches = query.isEmpty() ||
                driver.fullName.lowercase().contains(query) ||
                driver.vehicleModel.lowercase().contains(query) ||
                driver.vehicleType.lowercase().contains(query) ||
                driver.registrationNumber.lowercase().contains(query) ||
                driver.routeDescription.lowercase().contains(query) ||
                driver.primaryArea.lowercase().contains(query) ||
                driver.fromCity.lowercase().contains(query) ||
                driver.toCity.lowercase().contains(query) ||
                driver.serviceMode.lowercase().contains(query) ||
                driver.serviceFocus.lowercase().contains(query)
            areaMatches && typeMatches && modeMatches && fromMatches && toMatches && acMatches && verifiedMatches && searchMatches
        }

        val matchingInquiries = when (f.dashboardStatusFilter) {
            "All" -> inquiries
            else -> inquiries.filter {
                it.status.equals(f.dashboardStatusFilter, ignoreCase = true)
            }
        }

        val avgRatings = trust.reviews
            .groupBy { it.driverId }
            .mapValues { (_, list) ->
                list.map { it.overallRating }.average().toFloat() to list.size
            }

        val distancesKm = if (f.userCoords != null) {
            drivers.mapNotNull { d ->
                val dc = NearbyLocationHelper.coordsForDriver(d) ?: return@mapNotNull null
                d.id to NearbyLocationHelper.distanceKm(f.userCoords, dc)
            }.toMap()
        } else {
            emptyMap()
        }

        val sortedDrivers = when {
            f.familySafeMode -> matchingDrivers.sortedWith(
                compareByDescending<DriverEntity> { it.isVerified }
                    .thenByDescending { avgRatings[it.id]?.first ?: 0f }
            )
            f.nearbyOnly && distancesKm.isNotEmpty() -> matchingDrivers.sortedWith(
                compareBy<DriverEntity> { distancesKm[it.id] ?: Double.MAX_VALUE }
                    .thenByDescending { it.isVerified }
            )
            else -> matchingDrivers.sortedByDescending { it.isVerified }
        }

        SafeRideUiState(
            selectedTab = f.selectedTab,
            allDrivers = drivers,
            filteredDrivers = sortedDrivers,
            allInquiries = inquiries,
            filteredInquiries = matchingInquiries,
            allChatMessages = messages,
            allSafetyLogs = safetyLogs,
            allOtps = trust.otps,
            allReviews = trust.reviews,
            allComplaints = trust.complaints,
            allPassengerVerifications = trust.passengerVerifications,
            allGpsPoints = trust.gpsPoints,
            allHotels = trust.hotels,
            allMenuItems = trust.menuItems,
            allUserAccounts = trust.extra.userAccounts,
            allWalletTransactions = trust.extra.walletTransactions,
            allFoodOrders = trust.extra.foodOrders,
            allRestaurantReviews = trust.extra.restaurantReviews,
            allSponsoredBanners = trust.extra.sponsoredBanners,
            allSupportTickets = trust.extra.supportTickets,
            allSecurityAlerts = trust.extra.securityAlerts,
            allMessageLogs = trust.extra.messageLogs,
            allSafetyMedia = trust.extra.safetyMedia,
            unresolvedSecurityAlertCount = trust.extra.securityAlerts.count { !it.isResolved },
            activeSecurityBanner = f.activeSecurityBanner,
            pendingSafeArrivalInquiry = f.pendingSafeArrivalInquiry,
            pendingTopUpCount = trust.extra.walletTransactions.count { it.txType == "TOP_UP" && it.status == "PENDING" },
            openTicketCount = trust.extra.supportTickets.count { it.status == "OPEN" },
            sosAlertCount = inquiries.count { it.sosTriggered },
            totalPlatformCommissionPkr = trust.extra.walletTransactions
                .filter { it.status == "APPROVED" && (it.txType == "COMMISSION_RIDE" || it.txType == "COMMISSION_ORDER") }
                .sumOf { kotlin.math.abs(it.amountPkr) },
            pendingPassengerVerificationCount = trust.passengerVerifications.count { it.status == "PENDING" },
            openComplaintCount = trust.complaints.count { it.status == "OPEN" },
            driverAverageRatings = avgRatings,
            searchQuery = f.searchQuery,
            selectedArea = f.selectedArea,
            selectedVehicleType = f.selectedVehicleType,
            selectedServiceMode = f.selectedServiceMode,
            fromCityFilter = f.fromCityFilter,
            toCityFilter = f.toCityFilter,
            selectedAcFilter = f.selectedAcFilter,
            verifiedOnly = f.verifiedOnly,
            familySafeMode = f.familySafeMode,
            nearbyOnly = f.nearbyOnly,
            userCoords = f.userCoords,
            driverDistancesKm = distancesKm,
            isAdminMode = f.isAdminMode,
            dashboardStatusFilter = f.dashboardStatusFilter,
            pendingInquiryCount = inquiries.count { it.status == InquiryStatus.PENDING.name },
            confirmedInquiryCount = inquiries.count { it.status == InquiryStatus.CONFIRMED.name },
            verifiedDriverCount = drivers.count { it.isVerified },
            pendingApprovalCount = drivers.count { it.approvalStatus == "PENDING" },
            pendingListingCount = drivers.count { it.approvalStatus == "PENDING" },
            approvedListingCount = drivers.count { it.approvalStatus == "APPROVED" },
            bookingDriver = f.bookingDriver,
            activeChatDriver = f.activeChatDriver,
            activeOtpDriver = f.activeOtpDriver,
            activeTrustDriver = f.activeTrustDriver,
            activeTrustInitialTab = f.activeTrustInitialTab,
            activeGpsDriver = f.activeGpsDriver,
            lastSubmittedInquiry = f.lastSubmittedInquiry,
            lastSubmittedDriverEmail = f.lastSubmittedDriverEmail,
            submissionConfirmationMessage = f.submissionConfirmationMessage,
            snackbarMessage = f.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SafeRideUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: SafeRideTab) {
        filters.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        filters.update { it.copy(searchQuery = query) }
    }

    fun selectArea(area: String) {
        filters.update { it.copy(selectedArea = area) }
    }

    fun selectVehicleType(type: String) {
        filters.update { it.copy(selectedVehicleType = type) }
    }

    fun selectServiceMode(mode: String) {
        filters.update { it.copy(selectedServiceMode = mode) }
    }

    fun updateFromCityFilter(from: String) {
        filters.update { it.copy(fromCityFilter = from) }
    }

    fun updateToCityFilter(to: String) {
        filters.update { it.copy(toCityFilter = to) }
    }

    fun selectAcFilter(acFilter: AcFilter) {
        filters.update { it.copy(selectedAcFilter = acFilter) }
    }

    fun toggleVerifiedOnly(enabled: Boolean) {
        filters.update { it.copy(verifiedOnly = enabled) }
    }

    fun toggleFamilySafeMode(enabled: Boolean) {
        filters.update {
            it.copy(
                familySafeMode = enabled,
                snackbarMessage = if (enabled) {
                    "Family & Women Safe Mode ON — showing 100% CNIC-verified, top-rated drivers first."
                } else {
                    "Showing all approved rides."
                }
            )
        }
    }

    fun toggleNearbyMe(enabled: Boolean, coords: UserCoords?) {
        filters.update {
            it.copy(
                nearbyOnly = enabled,
                userCoords = if (enabled) coords ?: it.userCoords else it.userCoords
            )
        }
        if (enabled && coords != null) {
            showSnackbar("Sorting rides closest to your current location!")
        }
    }

    fun openChat(driver: DriverEntity) {
        filters.update { it.copy(activeChatDriver = driver, bookingDriver = null) }
    }

    fun closeChat() {
        filters.update { it.copy(activeChatDriver = null) }
    }

    fun openOtpSheet(driver: DriverEntity) {
        filters.update { it.copy(activeOtpDriver = driver) }
    }

    fun closeOtpSheet() {
        filters.update { it.copy(activeOtpDriver = null) }
    }

    fun openTrustSheet(driver: DriverEntity, initialTab: Int = 0) {
        filters.update { it.copy(activeTrustDriver = driver, activeTrustInitialTab = initialTab) }
    }

    fun closeTrustSheet() {
        filters.update { it.copy(activeTrustDriver = null) }
    }

    fun generateSafetyOtp(driver: DriverEntity, phase: String, passengerName: String) {
        viewModelScope.launch {
            val code = (1000 + secureRandom.nextInt(9000)).toString()
            val now = System.currentTimeMillis()
            repository.createOtp(
                RideOtpEntity(
                    driverId = driver.id,
                    driverName = driver.fullName,
                    passengerName = passengerName.trim().ifBlank { "Passenger" },
                    phase = phase,
                    otpCode = code,
                    status = "ACTIVE",
                    attempts = 0,
                    createdAt = now,
                    expiresAt = now + 30 * 60_000L
                )
            )
            val label = if (phase == "BOARDING") "Boarding" else "Drop-Off"
            showSnackbar("In-App $label OTP generated! No SMS sent — share safely inside SafeRide.")
        }
    }

    fun verifySafetyOtp(driver: DriverEntity, otp: RideOtpEntity, enteredCode: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            if (enteredCode == otp.otpCode) {
                repository.updateOtpStatus(
                    otpId = otp.id,
                    status = "VERIFIED",
                    attempts = otp.attempts + 1,
                    verifiedAt = now
                )
                val phaseLabel = if (otp.phase == "BOARDING") "Boarding" else "Drop-Off"
                repository.sendChatMessage(
                    ChatMessageEntity(
                        driverId = driver.id,
                        senderRole = "DRIVER",
                        senderName = driver.fullName,
                        messageText = "Safety OTP VERIFIED for $phaseLabel (${otp.passengerName}). Safe ride confirmed inside app!",
                        createdAt = now
                    )
                )
                showSnackbar("Verified! Safe $phaseLabel confirmed for ${otp.passengerName}.")
            } else {
                val nextAttempts = otp.attempts + 1
                val nextStatus = if (nextAttempts >= 5) "EXPIRED" else "ACTIVE"
                repository.updateOtpStatus(
                    otpId = otp.id,
                    status = nextStatus,
                    attempts = nextAttempts,
                    verifiedAt = null
                )
                if (nextStatus == "EXPIRED") {
                    showSnackbar("OTP locked after 5 failed attempts. Please generate a new OTP.")
                }
            }
        }
    }

    fun submitDriverReview(
        driver: DriverEntity,
        reviewerName: String,
        overall: Int,
        behavior: Int,
        goodness: Int,
        safety: Int,
        comment: String
    ) {
        viewModelScope.launch {
            repository.addReview(
                DriverReviewEntity(
                    driverId = driver.id,
                    driverName = driver.fullName,
                    reviewerName = reviewerName.trim().ifBlank { "Parent / Passenger" },
                    overallRating = overall.coerceIn(1, 5),
                    behaviorRating = behavior.coerceIn(1, 5),
                    goodnessRating = goodness.coerceIn(1, 5),
                    safetyRating = safety.coerceIn(1, 5),
                    comment = comment.trim(),
                    createdAt = System.currentTimeMillis()
                )
            )
            showSnackbar("Thank you! Your behavior & goodness rating for ${driver.fullName} is saved.")
        }
    }

    fun submitComplaint(
        driver: DriverEntity,
        reporterName: String,
        reporterEmail: String,
        category: String,
        severity: String,
        description: String,
        audioBlackboxPath: String = "",
        audioDurationSec: Int = 0
    ) {
        viewModelScope.launch {
            repository.addComplaint(
                ComplaintEntity(
                    driverId = driver.id,
                    driverName = driver.fullName,
                    reporterName = reporterName.trim().ifBlank { "Anonymous Reporter" },
                    reporterEmail = reporterEmail.trim(),
                    category = category,
                    severity = severity,
                    description = description.trim(),
                    status = "OPEN",
                    audioBlackboxPath = audioBlackboxPath,
                    audioDurationSec = audioDurationSec,
                    createdAt = System.currentTimeMillis()
                )
            )
            val audioNote = if (audioBlackboxPath.isNotBlank()) " Encrypted Audio Blackbox attached." else ""
            showSnackbar("Complaint filed against ${driver.fullName}.$audioNote Added to Admin Review.")
        }
    }

    fun updateComplaintStatus(complaint: ComplaintEntity, status: String, adminNote: String) {
        viewModelScope.launch {
            val resolvedAt = if (status == "RESOLVED") System.currentTimeMillis() else null
            repository.updateComplaintStatus(complaint.id, status, adminNote, resolvedAt)
            showSnackbar("Complaint marked as ${status.replace("_", " ")}.")
        }
    }

    fun submitPassengerVerification(
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        passengerPhotoPath: String,
        cnicPhotoPath: String
    ) {
        viewModelScope.launch {
            repository.submitPassengerVerification(
                PassengerVerificationEntity(
                    fullName = fullName.trim(),
                    phoneNumber = phoneNumber.trim(),
                    email = email.trim(),
                    cnicNumber = cnicNumber.trim(),
                    homeAddress = homeAddress.trim(),
                    passengerPhotoPath = passengerPhotoPath,
                    cnicPhotoPath = cnicPhotoPath,
                    status = "PENDING",
                    adminNote = "",
                    createdAt = System.currentTimeMillis()
                )
            )
            showSnackbar("Verification sent privately to Admin (NOT shared with drivers).")
        }
    }

    fun updatePassengerVerificationStatus(
        request: PassengerVerificationEntity,
        status: String,
        adminNote: String
    ) {
        viewModelScope.launch {
            val reviewedAt = System.currentTimeMillis()
            repository.updatePassengerVerificationStatus(request.id, status, adminNote, reviewedAt)
            val label = if (status == "APPROVED") "approved" else "rejected"
            showSnackbar("Passenger ${request.fullName} $label by Admin.")
        }
    }

    fun deletePassengerVerification(request: PassengerVerificationEntity) {
        viewModelScope.launch {
            repository.deletePassengerVerification(request.id)
            VerificationMediaStorage.deleteFileIfExists(request.passengerPhotoPath)
            VerificationMediaStorage.deleteFileIfExists(request.cnicPhotoPath)
            showSnackbar("Deleted passenger verification record for ${request.fullName}.")
        }
    }

    fun updatePassengerVerificationInfo(
        request: PassengerVerificationEntity,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String
    ) {
        viewModelScope.launch {
            repository.updatePassengerVerificationInfo(
                requestId = request.id,
                fullName = fullName.trim(),
                phoneNumber = phoneNumber.trim(),
                email = email.trim(),
                cnicNumber = cnicNumber.trim(),
                homeAddress = homeAddress.trim()
            )
            showSnackbar("Updated passenger info for ${fullName.trim()}.")
        }
    }

    fun updateDriverProfilePhoto(driver: DriverEntity, newPhotoPath: String) {
        viewModelScope.launch {
            val oldPath = driver.driverPhotoPath
            repository.updateDriverProfilePhoto(driver.id, newPhotoPath)
            if (oldPath.isNotBlank() && oldPath != newPhotoPath) {
                VerificationMediaStorage.deleteFileIfExists(oldPath)
            }
            showSnackbar("Updated profile picture for ${driver.fullName}!")
        }
    }

    fun sendChatMessage(driver: DriverEntity, text: String, senderRole: String, photoPath: String = "") {
        val clean = text.trim()
        if (clean.isEmpty() && photoPath.isBlank()) return
        viewModelScope.launch {
            repository.sendChatMessage(
                ChatMessageEntity(
                    driverId = driver.id,
                    senderRole = senderRole,
                    senderName = if (senderRole == "DRIVER") driver.fullName else "You (Parent / Passenger)",
                    messageText = clean,
                    photoPath = photoPath,
                    createdAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun logChildSafety(
        driver: DriverEntity,
        phase: String,
        timeLabel: String,
        expectedCount: Int,
        countedChildren: Int,
        photoPath: String,
        note: String
    ) {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val now = System.currentTimeMillis()
            repository.insertSafetyLog(
                ChildSafetyLogEntity(
                    driverId = driver.id,
                    driverName = driver.fullName,
                    dateKey = today,
                    phase = phase,
                    timeLabel = timeLabel,
                    expectedCount = expectedCount,
                    countedChildren = countedChildren,
                    photoPath = photoPath,
                    note = note.trim(),
                    createdAt = now
                )
            )
            val statusWord = if (phase == "DROP") "Drop-Off" else "Pick-Up"
            val msgBody = buildString {
                append("$statusWord Safety Check ($timeLabel): $countedChildren/$expectedCount children counted safely.")
                if (note.isNotBlank()) append(" Note: ${note.trim()}")
            }
            repository.sendChatMessage(
                ChatMessageEntity(
                    driverId = driver.id,
                    senderRole = "DRIVER",
                    senderName = driver.fullName,
                    messageText = msgBody,
                    photoPath = photoPath,
                    createdAt = now
                )
            )
            showSnackbar("Saved safety count & posted update to parents in In-App Chat.")
        }
    }

    fun exportMonthlyPdf(
        context: Context,
        parentEmail: String,
        driverEmail: String,
        onReady: (File, String) -> Unit
    ) {
        viewModelScope.launch {
            val messages = repository.getAllMessagesSnapshot()
            val logs = repository.getAllSafetyLogsSnapshot()
            val pdf = MonthlyPdfArchiver.createMonthlyReportPdf(
                context = context,
                title = "Monthly Chat & Child Safety Backup",
                parentEmail = parentEmail,
                driverEmail = driverEmail,
                messages = messages,
                safetyLogs = logs
            )
            val summary = "${messages.size} chats, ${logs.size} safety logs exported"
            onReady(pdf, summary)
        }
    }

    fun runThirtyDayAutoCleanup(
        context: Context,
        parentEmail: String,
        driverEmail: String,
        silentIfNothingExpired: Boolean,
        onArchived: (File?, String) -> Unit
    ) {
        viewModelScope.launch {
            val cutoff = System.currentTimeMillis() - MonthlyPdfArchiver.RETENTION_MS
            val oldMessages = repository.getMessagesOlderThan(cutoff)
            val oldLogs = repository.getSafetyLogsOlderThan(cutoff)

            if (oldMessages.isEmpty() && oldLogs.isEmpty()) {
                if (!silentIfNothingExpired) {
                    showSnackbar("Nothing older than 30 days to auto-delete yet.")
                }
                return@launch
            }

            val pdf = MonthlyPdfArchiver.createMonthlyReportPdf(
                context = context,
                title = "Auto-Archived 30-Day Report",
                parentEmail = parentEmail,
                driverEmail = driverEmail,
                messages = oldMessages,
                safetyLogs = oldLogs
            )

            oldMessages.forEach { VerificationMediaStorage.deleteFileIfExists(it.photoPath) }
            oldLogs.forEach { VerificationMediaStorage.deleteFileIfExists(it.photoPath) }

            val deletedMsgs = repository.deleteMessagesOlderThan(cutoff)
            val deletedLogs = repository.deleteSafetyLogsOlderThan(cutoff)
            val summary = "Deleted $deletedMsgs chats & $deletedLogs logs (>30 days) after PDF backup"
            onArchived(pdf, summary)
            showSnackbar(summary)
        }
    }

    fun toggleAdminMode(enabled: Boolean) {
        filters.update {
            it.copy(
                isAdminMode = enabled,
                snackbarMessage = if (enabled) {
                    "Admin verification mode enabled — approve or revoke driver listings below."
                } else {
                    "Admin verification mode turned off."
                }
            )
        }
    }

    fun setDriverVerified(driver: DriverEntity, isVerified: Boolean) {
        viewModelScope.launch {
            repository.setDriverVerified(driver.id, isVerified)
            filters.update {
                it.copy(
                    snackbarMessage = if (isVerified) {
                        "${driver.fullName} is now a Verified Driver!"
                    } else {
                        "${driver.fullName} moved back to Pending Review."
                    }
                )
            }
        }
    }

    fun resetAiKycState() {
        _aiKycState.value = AiKycState.Idle
    }

    fun runAiKycVerification(driver: DriverEntity) {
        viewModelScope.launch {
            _aiKycState.value = AiKycState.Loading
            try {
                val result = aiKycVerifier.verifyDriver(
                    driver = driver,
                    existingDrivers = uiState.value.allDrivers
                )
                repository.saveDriverAiFullReport(
                    driverId = driver.id,
                    status = result.verdict,
                    summary = result.summary,
                    confidence = result.confidenceScore,
                    authenticityStatus = result.authenticityStatus,
                    recommendation = result.recommendation,
                    reportText = result.reportText,
                    checkedAt = result.checkedAt,
                    reportSentToAdmin = true
                )
                _aiKycState.value = AiKycState.Success(result)
                val label = result.authenticityStatus.replace("_", " ")
                showSnackbar("AI report ready & sent to Admin: $label (${result.confidenceScore}%).")
            } catch (e: TimeoutCancellationException) {
                Log.e(VIEW_MODEL_TAG, "AI KYC verification timed out", e)
                _aiKycState.value = AiKycState.Error(
                    "AI verification timed out. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VIEW_MODEL_TAG, "AI KYC verification failed", e)
                _aiKycState.value = AiKycState.Error(
                    e.localizedMessage ?: "AI verification failed. Please try again."
                )
            }
        }
    }

    private fun runAutoAiCheckForNewSubmission(driver: DriverEntity) {
        viewModelScope.launch {
            try {
                val result = aiKycVerifier.verifyDriver(
                    driver = driver,
                    existingDrivers = uiState.value.allDrivers
                )
                repository.saveDriverAiFullReport(
                    driverId = driver.id,
                    status = result.verdict,
                    summary = result.summary,
                    confidence = result.confidenceScore,
                    authenticityStatus = result.authenticityStatus,
                    recommendation = result.recommendation,
                    reportText = result.reportText,
                    checkedAt = result.checkedAt,
                    reportSentToAdmin = true
                )
                val label = result.authenticityStatus.replace("_", " ")
                showSnackbar("AI check complete for ${driver.fullName}: $label • Report sent to Admin.")
            } catch (e: TimeoutCancellationException) {
                Log.e(VIEW_MODEL_TAG, "Auto AI check timed out for driver ${driver.id}", e)
                repository.saveDriverAiFullReport(
                    driverId = driver.id,
                    status = "ERROR",
                    summary = "Live AI check timed out. Admin can tap Re-run AI Check in the Admin Panel.",
                    confidence = 0,
                    authenticityStatus = "SUSPICIOUS",
                    recommendation = "MANUAL_REVIEW",
                    reportText = "Auto AI Check Error: Request timed out while analyzing submission for ${driver.fullName}.",
                    checkedAt = System.currentTimeMillis(),
                    reportSentToAdmin = true
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(VIEW_MODEL_TAG, "Auto AI check failed for driver ${driver.id}", e)
                val msg = e.localizedMessage ?: "Live AI check failed."
                repository.saveDriverAiFullReport(
                    driverId = driver.id,
                    status = "ERROR",
                    summary = "Live AI check could not finish ($msg). Admin can retry in Admin Panel.",
                    confidence = 0,
                    authenticityStatus = "SUSPICIOUS",
                    recommendation = "MANUAL_REVIEW",
                    reportText = "Auto AI Check Error for ${driver.fullName}: $msg",
                    checkedAt = System.currentTimeMillis(),
                    reportSentToAdmin = true
                )
            }
        }
    }

    fun submitDriverPaymentScreenshot(
        driver: DriverEntity,
        screenshotPath: String,
        txId: String,
        amountPkr: Int,
        adminAccount: AdminPaymentAccount
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.submitDriverPayment(
                driverId = driver.id,
                screenshotPath = screenshotPath,
                txId = txId.trim(),
                amountPkr = amountPkr.coerceAtLeast(0),
                submittedAt = now
            )
            showSnackbar("Payment screenshot uploaded! Live AI is verifying it and sending the report to Admin.")
            runPaymentAiCheckInternal(
                driver = driver.copy(
                    paymentScreenshotPath = screenshotPath,
                    paymentTxId = txId.trim(),
                    paymentAmountPkr = amountPkr.coerceAtLeast(0)
                ),
                screenshotPath = screenshotPath,
                txId = txId.trim(),
                adminAccount = adminAccount
            )
        }
    }

    fun rerunPaymentAiCheck(driver: DriverEntity, adminAccount: AdminPaymentAccount) {
        if (driver.paymentScreenshotPath.isBlank()) {
            showSnackbar("No payment screenshot uploaded yet for ${driver.fullName}.")
            return
        }
        viewModelScope.launch {
            repository.saveDriverPaymentAiReport(
                driverId = driver.id,
                detectedTxId = driver.paymentTxId,
                detectedAmountPkr = driver.paymentAmountPkr,
                aiStatus = "CHECKING",
                confidence = 0,
                summary = "Live AI is re-checking the payment screenshot...",
                reportText = driver.paymentAiReportText,
                checkedAt = System.currentTimeMillis()
            )
            runPaymentAiCheckInternal(driver, driver.paymentScreenshotPath, driver.paymentTxId, adminAccount)
        }
    }

    private suspend fun runPaymentAiCheckInternal(
        driver: DriverEntity,
        screenshotPath: String,
        txId: String,
        adminAccount: AdminPaymentAccount
    ) {
        try {
            val result = aiSecurityPaymentVerifier.verifyPaymentScreenshot(
                driver = driver,
                screenshotPath = screenshotPath,
                declaredTxId = txId,
                account = adminAccount,
                existingDrivers = uiState.value.allDrivers
            )
            repository.saveDriverPaymentAiReport(
                driverId = driver.id,
                detectedTxId = result.detectedTxId,
                detectedAmountPkr = result.detectedAmountPkr,
                aiStatus = result.authenticityStatus,
                confidence = result.confidenceScore,
                summary = result.summary,
                reportText = result.reportText,
                checkedAt = result.checkedAt
            )
            val statusWord = result.authenticityStatus.replace("_", " ")
            showSnackbar("AI Payment Check for ${driver.fullName}: $statusWord (${result.confidenceScore}%).")
        } catch (e: TimeoutCancellationException) {
            Log.e(VIEW_MODEL_TAG, "Payment AI check timed out", e)
            repository.saveDriverPaymentAiReport(
                driverId = driver.id,
                detectedTxId = txId,
                detectedAmountPkr = driver.paymentAmountPkr,
                aiStatus = "ERROR",
                confidence = 0,
                summary = "AI payment check timed out. Admin can retry in Payments tab.",
                reportText = "AI Payment Check Error: Request timed out.",
                checkedAt = System.currentTimeMillis()
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(VIEW_MODEL_TAG, "Payment AI check failed", e)
            val msg = e.localizedMessage ?: "AI check failed."
            repository.saveDriverPaymentAiReport(
                driverId = driver.id,
                detectedTxId = txId,
                detectedAmountPkr = driver.paymentAmountPkr,
                aiStatus = "ERROR",
                confidence = 0,
                summary = "AI payment check error: $msg",
                reportText = "AI Payment Check Error: $msg",
                checkedAt = System.currentTimeMillis()
            )
        }
    }

    fun approveDriverPayment(driver: DriverEntity) {
        viewModelScope.launch {
            val baseTime = maxOf(System.currentTimeMillis(), driver.paidUntilAt, driver.trialEndsAt)
            val newPaidUntil = baseTime + 30L * 24L * 60L * 60L * 1000L
            repository.setDriverSubscriptionDecision(
                driverId = driver.id,
                subscriptionStatus = "ACTIVE_PAID",
                paidUntilAt = newPaidUntil
            )
            if (driver.approvalStatus != "APPROVED") {
                repository.setDriverApprovalStatus(driver.id, "APPROVED")
            }
            showSnackbar("Payment approved for ${driver.fullName}! Active for 30 more days.")
        }
    }

    fun rejectDriverPayment(driver: DriverEntity) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val fallbackStatus = if (driver.trialEndsAt > now) "FREE_TRIAL" else "EXPIRED"
            repository.setDriverSubscriptionDecision(
                driverId = driver.id,
                subscriptionStatus = fallbackStatus,
                paidUntilAt = driver.paidUntilAt
            )
            showSnackbar("Payment rejected for ${driver.fullName}. Driver notified to re-upload valid proof.")
        }
    }

    suspend fun verifyAdminFaceMatch(
        referencePhotoPath: String,
        liveSelfiePath: String
    ): AiFaceMatchResult {
        return aiSecurityPaymentVerifier.verifyAdminFaceMatch(referencePhotoPath, liveSelfiePath)
    }

    // Safe Login (Driver, Owner, Passenger Email OTP + Password 2FA)
    suspend fun requestRegistrationOtp(
        role: String,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String,
        cnicPhotoPath: String,
        password: String
    ): AuthOtpRequestResult = safeAuthController.requestRegistrationOtp(
        role = role,
        fullName = fullName,
        phoneNumber = phoneNumber,
        email = email,
        cnicNumber = cnicNumber,
        homeAddress = homeAddress,
        photoPath = photoPath,
        cnicPhotoPath = cnicPhotoPath,
        password = password
    )

    suspend fun verifyRegistrationOtp(email: String, code: String): AuthVerifyResult =
        safeAuthController.verifyRegistrationOtp(email, code)

    suspend fun requestLoginOtp(email: String, password: String): AuthOtpRequestResult =
        safeAuthController.requestLoginOtp(email, password)

    suspend fun verifyLoginOtp(email: String, code: String): AuthVerifyResult =
        safeAuthController.verifyLoginOtp(email, code)

    suspend fun requestPasswordResetOtp(email: String): AuthOtpRequestResult =
        safeAuthController.requestPasswordResetOtp(email)

    suspend fun verifyResetOtpAndSetPassword(
        email: String,
        code: String,
        newPassword: String
    ): AuthVerifyResult = safeAuthController.verifyResetOtpAndSetPassword(email, code, newPassword)

    suspend fun requestSensitiveEditOtp(currentEmail: String): AuthOtpRequestResult =
        safeAuthController.requestSensitiveEditOtp(currentEmail)

    suspend fun verifySensitiveEditOtp(currentEmail: String, code: String): AuthVerifyResult =
        safeAuthController.verifySensitiveEditOtp(currentEmail, code)

    suspend fun updateAccountProfileSecure(
        currentEmail: String,
        newEmail: String,
        role: String,
        fullName: String,
        phoneNumber: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    ): Result<Unit> = safeAuthController.updateAccountProfile(
        currentEmail = currentEmail,
        newEmail = newEmail,
        role = role,
        fullName = fullName,
        phoneNumber = phoneNumber,
        cnicNumber = cnicNumber,
        homeAddress = homeAddress,
        photoPath = photoPath
    )

    suspend fun getAccountByEmail(email: String) =
        safeAuthController.getAccountByEmail(email)

    // Hotels, Restaurants & Food Menus
    fun saveHotelProfile(
        ownerEmail: String,
        name: String,
        businessCategory: String,
        city: String,
        area: String,
        address: String,
        phoneNumber: String,
        descriptionIdea: String,
        defaultDeliveryTime: String,
        coverPhotoPath: String,
        isOpen: Boolean
    ) {
        viewModelScope.launch {
            val cleanEmail = ownerEmail.trim().lowercase()
            if (cleanEmail.isBlank()) {
                showSnackbar("Please login with your Hotel / Restaurant account first.")
                return@launch
            }
            val existing = repository.getHotelByOwnerEmail(cleanEmail)
            if (existing == null) {
                repository.insertHotel(
                    HotelRestaurantEntity(
                        ownerEmail = cleanEmail,
                        name = name.trim(),
                        businessCategory = businessCategory,
                        city = city.trim(),
                        area = area.trim(),
                        address = address.trim(),
                        phoneNumber = phoneNumber.trim(),
                        descriptionIdea = descriptionIdea.trim(),
                        defaultDeliveryTime = defaultDeliveryTime.trim().ifBlank { "30-40 min" },
                        coverPhotoPath = coverPhotoPath,
                        isOpen = isOpen,
                        isVerified = true
                    )
                )
                showSnackbar("Hotel / Restaurant profile created! You can now upload food menu photos.")
            } else {
                repository.updateHotel(
                    existing.copy(
                        name = name.trim(),
                        businessCategory = businessCategory,
                        city = city.trim(),
                        area = area.trim(),
                        address = address.trim(),
                        phoneNumber = phoneNumber.trim(),
                        descriptionIdea = descriptionIdea.trim(),
                        defaultDeliveryTime = defaultDeliveryTime.trim().ifBlank { "30-40 min" },
                        coverPhotoPath = coverPhotoPath,
                        isOpen = isOpen
                    )
                )
                showSnackbar("Hotel / Restaurant profile updated!")
            }
        }
    }

    fun saveMenuItem(
        id: Long = 0L,
        hotelId: Long,
        name: String,
        category: String,
        pricePkr: Int,
        deliveryTime: String,
        description: String,
        photoPath: String,
        isAvailable: Boolean = true
    ) {
        viewModelScope.launch {
            val item = MenuItemEntity(
                id = id,
                hotelId = hotelId,
                name = name.trim(),
                category = category,
                pricePkr = pricePkr.coerceAtLeast(0),
                deliveryTime = deliveryTime.trim().ifBlank { "30-40 min" },
                description = description.trim(),
                photoPath = photoPath,
                isAvailable = isAvailable
            )
            if (id == 0L) {
                repository.insertMenuItem(item)
                showSnackbar("Menu item added to your restaurant!")
            } else {
                repository.updateMenuItem(item)
                showSnackbar("Menu item updated!")
            }
        }
    }

    fun deleteMenuItem(id: Long) {
        viewModelScope.launch {
            repository.deleteMenuItemById(id)
            showSnackbar("Menu item removed.")
        }
    }

    fun toggleMenuItemAvailability(id: Long, isAvailable: Boolean) {
        viewModelScope.launch {
            repository.setMenuItemAvailable(id, isAvailable)
            showSnackbar(if (isAvailable) "Dish marked Available." else "Dish marked Sold Out.")
        }
    }

    fun clearFilters() {
        filters.update {
            it.copy(
                searchQuery = "",
                selectedArea = "All",
                selectedVehicleType = "All",
                selectedServiceMode = "All",
                fromCityFilter = "",
                toCityFilter = "",
                selectedAcFilter = AcFilter.ALL,
                verifiedOnly = false,
                nearbyOnly = false
            )
        }
    }

    fun selectDashboardStatus(status: String) {
        filters.update { it.copy(dashboardStatusFilter = status) }
    }

    fun openBookingModal(driver: DriverEntity) {
        filters.update {
            it.copy(
                bookingDriver = driver,
                lastSubmittedInquiry = null,
                lastSubmittedDriverEmail = null
            )
        }
    }

    fun closeBookingModal() {
        filters.update {
            it.copy(
                bookingDriver = null,
                lastSubmittedInquiry = null,
                lastSubmittedDriverEmail = null
            )
        }
    }

    fun submitBookingInquiry(
        driver: DriverEntity,
        parentName: String,
        contactNumber: String,
        parentEmail: String,
        childName: String,
        pickupLocation: String,
        schoolName: String,
        seatsRequested: Int,
        preferredShift: String,
        notes: String
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val capCode = FairGoPrivacyUtils.captainId(driver.id)
            val paxCode = FairGoPrivacyUtils.passengerToken(parentEmail.ifBlank { parentName })
            val tmpInv = FairGoPrivacyUtils.invoiceNumber(now % 9000L, now, isFood = false)
            val firstName = FairGoPrivacyUtils.firstNameOnly(driver.fullName)
            val inquiry = BookingInquiryEntity(
                driverId = driver.id,
                driverName = firstName, // Store privacy-safe first name on booking record
                vehicleLabel = "${driver.vehicleModel} • ${driver.registrationNumber}",
                parentName = parentName.trim(),
                contactNumber = contactNumber.trim(),
                parentEmail = parentEmail.trim(),
                childName = childName.trim(),
                pickupLocation = pickupLocation.trim(),
                schoolName = schoolName.trim(),
                seatsRequested = seatsRequested.coerceAtLeast(1),
                preferredShift = preferredShift,
                notes = notes.trim(),
                status = InquiryStatus.PENDING.name,
                invoiceNumber = tmpInv,
                captainCode = capCode,
                passengerCode = paxCode,
                guardianToken = FairGoPrivacyUtils.generateGuardianToken(),
                createdAt = now
            )
            val savedId = repository.submitBookingInquiry(inquiry)
            val finalInquiry = inquiry.copy(id = savedId)
            // Log privacy-shielded SMS/WhatsApp alerts to Passenger, Captain & Guardian
            routePrivacyMessage(
                channel = "WHATSAPP",
                invoiceNumber = tmpInv,
                recipientRole = "CAPTAIN",
                maskedTargetId = capCode,
                eventType = "BOOKING_NEW",
                body = "New FairGo ride request [$tmpInv] from $paxCode • Pickup: ${inquiry.pickupLocation} → ${inquiry.schoolName} • Seats: ${inquiry.seatsRequested}."
            )
            routePrivacyMessage(
                channel = "SMS_TEXTBEE",
                invoiceNumber = tmpInv,
                recipientRole = "PASSENGER",
                maskedTargetId = paxCode,
                eventType = "BOOKING_REQUESTED",
                body = "FairGo [$tmpInv]: Request sent to Captain $firstName ($capCode) • ${driver.vehicleModel} (${driver.registrationNumber}). Phone & CNIC kept private."
            )
            filters.update {
                it.copy(
                    lastSubmittedInquiry = finalInquiry,
                    lastSubmittedDriverEmail = driver.email,
                    snackbarMessage = "Booking inquiry sent to $firstName ($capCode) • Invoice $tmpInv"
                )
            }
        }
    }

    fun registerDriver(
        fullName: String,
        phoneNumber: String,
        email: String,
        vehicleType: String,
        vehicleModel: String,
        registrationNumber: String,
        primaryArea: String,
        routeDescription: String,
        morningTime: String,
        afternoonTime: String,
        totalSeats: Int,
        monthlyFeePkr: Int,
        isAc: Boolean,
        serviceFocus: String,
        serviceMode: String,
        pricingUnit: String,
        fromCity: String,
        toCity: String,
        cnicNumber: String,
        homeAddress: String,
        licenseNumber: String,
        driverPhotoPath: String,
        cnicPhotoPath: String,
        licensePhotoPath: String,
        isOwnerSubmittingForDriver: Boolean = false,
        ownerName: String = "",
        ownerPhone: String = "",
        livenessPhotoPath: String = "",
        livenessVideoPath: String = "",
        hasRouteAssigned: Boolean = true,
        licenseStatus: String = LicensePolicy.STATUS_PERMANENT,
        vehicleRegCardPhotoPath: String = ""
    ) {
        viewModelScope.launch {
            val cleanPlate = registrationNumber.trim().uppercase()
            val normalizedCnic = DataPrivacyMasker.normalizePakCnic(cnicNumber)
            val cleanPhoneDigits = phoneNumber.filter { it.isDigit() }
            val cleanCnicDigits = normalizedCnic.filter { it.isDigit() }

            // Duplicate CNIC / phone fraud prevention check
            val existingDrivers = uiState.value.allDrivers
            val duplicateDriver = existingDrivers.firstOrNull { d ->
                (cleanCnicDigits.length == 13 && d.cnicNumber.filter { it.isDigit() } == cleanCnicDigits) ||
                    (cleanPhoneDigits.length >= 10 && d.phoneNumber.filter { it.isDigit() } == cleanPhoneDigits)
            }
            if (duplicateDriver != null) {
                repository.insertSecurityAlert(
                    SecurityAlertEntity(
                        alertType = "DUPLICATE_BLOCKED",
                        severity = "HIGH",
                        targetEmail = email.trim().lowercase(),
                        targetName = fullName.trim(),
                        message = "Blocked duplicate driver signup matching CNIC or phone of ${duplicateDriver.fullName}."
                    )
                )
                showSnackbar("Registration blocked: CNIC or phone number is already registered with FairGo.")
                return@launch
            }

            // School Pick & Drop strictly requires Permanent LTV Driving License
            val isSchool = LicensePolicy.isSchoolService(serviceFocus, vehicleType, serviceMode)
            if (isSchool && licenseStatus != LicensePolicy.STATUS_PERMANENT) {
                showSnackbar("Child Safety Rule: School Pick & Drop requires a Permanent LTV Driving License.")
                return@launch
            }

            val now = System.currentTimeMillis()
            val validCnicFormat = DataPrivacyMasker.isValidPakCnic13(normalizedCnic)
            val hasRequiredLicenseDocs = when (licenseStatus) {
                LicensePolicy.STATUS_PERMANENT -> licensePhotoPath.isNotBlank() && licenseNumber.isNotBlank()
                LicensePolicy.STATUS_LEARNER -> licensePhotoPath.isNotBlank()
                LicensePolicy.STATUS_NONE -> vehicleRegCardPhotoPath.isNotBlank()
                else -> false
            }
            val hasCoreDocs = cnicPhotoPath.isNotBlank() && driverPhotoPath.isNotBlank() && cleanPlate.isNotBlank()

            // AI Smart Pre-Check routing: regular valid applicants go live immediately; school/incomplete go to Manual Review
            val flagReasons = mutableListOf<String>()
            if (isSchool) flagReasons.add("School Pick & Drop requires mandatory manual child-safety review")
            if (!validCnicFormat) flagReasons.add("CNIC format needs manual verification (13 digits)")
            if (!hasCoreDocs) flagReasons.add("Missing CNIC, selfie photo, or vehicle plate")
            if (!hasRequiredLicenseDocs) flagReasons.add("Missing license/learner slip or vehicle reg card")
            if (licenseStatus != LicensePolicy.STATUS_PERMANENT) {
                flagReasons.add(
                    if (licenseStatus == LicensePolicy.STATUS_LEARNER) "Learner permit — 30-day temporary approval"
                    else "No license yet — 30-day grace period (CNIC & vehicle reg verified)"
                )
            }

            // Strict Captain KYC rule: every Captain stays Pending Admin Approval until reviewed in Admin Dashboard
            val verificationTier = LicensePolicy.TIER_MANUAL_REVIEW
            val approvalStatus = "PENDING"
            val graceEndsAt = if (licenseStatus == LicensePolicy.STATUS_PERMANENT) 0L else now + TrialPolicy.LICENSE_GRACE_MS

            val driver = DriverEntity(
                fullName = fullName.trim(),
                phoneNumber = phoneNumber.trim(),
                email = email.trim(),
                vehicleType = vehicleType,
                vehicleModel = vehicleModel.trim(),
                registrationNumber = cleanPlate,
                primaryArea = primaryArea.trim(),
                routeDescription = routeDescription.trim(),
                morningTime = morningTime.trim(),
                afternoonTime = afternoonTime.trim(),
                availableSeats = totalSeats.coerceAtLeast(1),
                totalSeats = totalSeats.coerceAtLeast(1),
                monthlyFeePkr = monthlyFeePkr,
                isAc = isAc,
                isVerified = false,
                approvalStatus = approvalStatus,
                serviceFocus = serviceFocus,
                serviceMode = serviceMode,
                pricingUnit = pricingUnit,
                fromCity = fromCity.trim(),
                toCity = toCity.trim(),
                cnicNumber = normalizedCnic,
                homeAddress = homeAddress.trim(),
                licenseNumber = licenseNumber.trim().uppercase(),
                driverPhotoPath = driverPhotoPath,
                cnicPhotoPath = cnicPhotoPath,
                licensePhotoPath = licensePhotoPath,
                vehicleRegCardPhotoPath = vehicleRegCardPhotoPath,
                licenseStatus = licenseStatus,
                licenseGraceEndsAt = graceEndsAt,
                verificationTier = verificationTier,
                reviewFlagReason = if (flagReasons.isNotEmpty()) {
                    flagReasons.joinToString(" • ")
                } else {
                    "New Captain KYC — Pending Admin Approval"
                },
                isOwnerSubmittingForDriver = isOwnerSubmittingForDriver,
                ownerName = ownerName.trim(),
                ownerPhone = ownerPhone.trim(),
                livenessPhotoPath = livenessPhotoPath,
                livenessVideoPath = livenessVideoPath,
                aiVerificationStatus = "CHECKING",
                aiVerificationSummary = "Pending Admin Approval — Full KYC (CNIC, License, Vehicle Papers & Live Selfie) queued for review.",
                aiConfidenceScore = if (validCnicFormat && hasCoreDocs && hasRequiredLicenseDocs) 90 else 65,
                aiReportSentToAdmin = true,
                subscriptionStatus = "FREE_TRIAL",
                trialStartAt = now,
                trialEndsAt = now + TrialPolicy.FREE_TRIAL_MS,
                hasRouteAssigned = hasRouteAssigned,
                createdAt = now
            )
            val newId = repository.addDriver(driver)
            val savedDriver = driver.copy(id = newId)
            val maskedCaptainToken = FairGoPrivacyUtils.shortCaptainToken(newId)
            val statusMsg = "Submitted for KYC Review — Status: Pending Admin Approval.\n\n" +
                "• Masked Captain Token: $maskedCaptainToken\n" +
                "• Admin will verify your CNIC, License, Vehicle Papers & Live Selfie before going live.\n" +
                "• 30-day FREE trial (0% commission) starts once approved."
            filters.update {
                it.copy(
                    selectedTab = SafeRideTab.FIND_RIDE,
                    searchQuery = "",
                    selectedArea = "All",
                    selectedVehicleType = "All",
                    selectedServiceMode = "All",
                    fromCityFilter = "",
                    toCityFilter = "",
                    selectedAcFilter = AcFilter.ALL,
                    verifiedOnly = false,
                    submissionConfirmationMessage = statusMsg
                )
            }
            runAutoAiCheckForNewSubmission(savedDriver)
        }
    }

    fun dismissSubmissionConfirmation() {
        filters.update { it.copy(submissionConfirmationMessage = null) }
    }

    fun approveDriverListing(driver: DriverEntity) {
        viewModelScope.launch {
            repository.setDriverApprovalStatus(driver.id, "APPROVED")
            showSnackbar("${driver.fullName} (${driver.registrationNumber}) is now live on the Home page!")
        }
    }

    fun updateDriverListingAdmin(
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
    ) {
        viewModelScope.launch {
            repository.updateDriverListingAdmin(
                driverId = driver.id,
                fullName = fullName.trim(),
                phoneNumber = phoneNumber.trim(),
                email = email.trim(),
                vehicleType = vehicleType,
                vehicleModel = vehicleModel.trim(),
                registrationNumber = registrationNumber.trim().uppercase(),
                primaryArea = primaryArea.trim(),
                routeDescription = routeDescription.trim(),
                fromCity = fromCity.trim(),
                toCity = toCity.trim(),
                morningTime = morningTime.trim(),
                afternoonTime = afternoonTime.trim(),
                totalSeats = totalSeats.coerceAtLeast(1),
                availableSeats = availableSeats.coerceIn(0, totalSeats.coerceAtLeast(1)),
                monthlyFeePkr = monthlyFeePkr.coerceAtLeast(0),
                isAc = isAc,
                cnicNumber = cnicNumber.trim(),
                licenseNumber = licenseNumber.trim().uppercase(),
                homeAddress = homeAddress.trim()
            )
            showSnackbar("Updated listing for ${fullName.trim()}!")
        }
    }

    fun confirmInquiry(inquiry: BookingInquiryEntity, driverEmail: String = "") {
        viewModelScope.launch {
            if (driverEmail.isNotBlank()) {
                val acct = repository.getAccountByEmail(driverEmail)
                if (acct != null) {
                    val trialActive = TrialPolicy.isTrialActive(acct.trialEndsAt, acct.trialEnabled)
                    val userTxs = repository.getWalletTransactionsForUser(acct.email)
                    val check = WalletLedgerCrypto.verifyLedgerIntegrity(userTxs.filter { it.status == "APPROVED" })
                    if (!check.isValid) {
                        showSnackbar(check.message)
                        return@launch
                    }
                    if (!TrialPolicy.canAcceptWork(acct.walletBalancePkr, trialActive)) {
                        showSnackbar("Wallet below PKR ${TrialPolicy.MIN_ACTIVE_WALLET_PKR}. Your 30-day free trial ended — please top up your Wallet to accept rides.")
                        return@launch
                    }
                }
            }
            val rideOtp = (1000 + secureRandom.nextInt(9000)).toString()
            repository.acceptInquiryWithOtp(inquiry.id, rideOtp)
            val inv = inquiry.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt) }
            val capCode = inquiry.captainCode.ifBlank { FairGoPrivacyUtils.captainId(inquiry.driverId) }
            val paxCode = inquiry.passengerCode.ifBlank { FairGoPrivacyUtils.passengerToken(inquiry.parentEmail, inquiry.id) }
            routePrivacyMessage(
                channel = "WHATSAPP",
                invoiceNumber = inv,
                recipientRole = "PASSENGER",
                maskedTargetId = paxCode,
                eventType = "BOOKING_CONFIRM",
                body = "FairGo Confirmed [$inv]: Captain $capCode • ${inquiry.vehicleLabel} • Start-Ride OTP: $rideOtp. Share ONLY with your Captain at boarding.",
                otpStatus = "PENDING"
            )
            routePrivacyMessage(
                channel = "SMS_TEXTBEE",
                invoiceNumber = inv,
                recipientRole = "PARENT",
                maskedTargetId = inquiry.guardianToken.ifBlank { "GRD-LINK" },
                eventType = "GUARDIAN_ALERT",
                body = "Guardian Alert [$inv]: Ride confirmed for $paxCode with $capCode (${inquiry.vehicleLabel}). Reply STOP $inv or SOS $inv anytime.",
                otpStatus = "PENDING"
            )
            showSnackbar("Confirmed [$inv]! 4-Digit Start-Ride OTP sent via SMS & WhatsApp.")
        }
    }

    fun verifyInquiryRideOtp(inquiry: BookingInquiryEntity, enteredCode: String) {
        viewModelScope.launch {
            if (enteredCode.trim() == inquiry.rideOtpCode && inquiry.rideOtpCode.isNotBlank()) {
                repository.markInquiryOtpVerified(inquiry.id)
                val inv = inquiry.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt) }
                val capCode = inquiry.captainCode.ifBlank { FairGoPrivacyUtils.captainId(inquiry.driverId) }
                routePrivacyMessage(
                    channel = "WHATSAPP",
                    invoiceNumber = inv,
                    recipientRole = "PARENT",
                    maskedTargetId = inquiry.guardianToken.ifBlank { "GRD-LINK" },
                    eventType = "TRIP_START_OTP",
                    body = "Guardian Check-In [$inv]: 4-digit OTP verified by $capCode. Trip started safely. 10-sec live video check available.",
                    otpStatus = "VERIFIED"
                )
                showSnackbar("Verified Safe Ride [$inv]! OTP matched — trip started.")
            } else {
                showSnackbar("Wrong 4-digit OTP code. Ask the passenger for the PIN on their screen.")
            }
        }
    }

    fun completeInquiryRideWithCommission(inquiry: BookingInquiryEntity, driverEmail: String, farePkr: Int) {
        viewModelScope.launch {
            val cleanFare = farePkr.coerceAtLeast(0)
            val now = System.currentTimeMillis()
            val acct = if (driverEmail.isNotBlank()) repository.getAccountByEmail(driverEmail) else null
            val trialActive = acct?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
            val commission = TrialPolicy.commissionForAmount(cleanFare, trialActive)

            var prevHash = WalletLedgerCrypto.GENESIS_HASH
            if (acct != null) {
                val approved = repository.getWalletTransactionsForUser(acct.email).filter { it.status == "APPROVED" }
                val check = WalletLedgerCrypto.verifyLedgerIntegrity(approved)
                if (!check.isValid) {
                    showSnackbar(check.message)
                    return@launch
                }
                prevHash = approved.lastOrNull()?.txHash ?: WalletLedgerCrypto.GENESIS_HASH
                if (commission > 0) {
                    val newBalance = (acct.walletBalancePkr - commission).coerceAtLeast(0)
                    val ref = "RIDE-${inquiry.id}"
                    val txHash = WalletLedgerCrypto.computeTxHash(
                        acct.email, "COMMISSION_RIDE", -commission, newBalance, ref, "SafeRide Ledger", "APPROVED", now, prevHash
                    )
                    repository.insertWalletTransaction(
                        WalletTransactionEntity(
                            userEmail = acct.email,
                            userName = acct.fullName,
                            userRole = acct.role,
                            txType = "COMMISSION_RIDE",
                            amountPkr = -commission,
                            balanceAfterPkr = newBalance,
                            paymentMethod = "SafeRide Ledger",
                            referenceCode = ref,
                            note = "2% platform commission on PKR $cleanFare ride",
                            status = "APPROVED",
                            previousHash = prevHash,
                            txHash = txHash,
                            createdAt = now,
                            reviewedAt = now
                        )
                    )
                    repository.updateAccountWalletBalance(acct.email, newBalance)
                    prevHash = txHash
                }
            }
            val rideHash = WalletLedgerCrypto.computeRideHash(
                inquiry.id, inquiry.driverId, inquiry.parentEmail, cleanFare, commission, inquiry.rideOtpCode, now, prevHash
            )
            repository.completeInquiryRide(inquiry.id, cleanFare, commission, rideHash, completedAt = now)
            val inv = inquiry.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(inquiry.id, inquiry.createdAt) }
            val paxCode = inquiry.passengerCode.ifBlank { FairGoPrivacyUtils.passengerToken(inquiry.parentEmail, inquiry.id) }
            routePrivacyMessage(
                channel = "WHATSAPP",
                invoiceNumber = inv,
                recipientRole = "PASSENGER",
                maskedTargetId = paxCode,
                eventType = "TRIP_COMPLETE",
                body = "FairGo Digital Receipt [$inv]: Trip completed! Fare PKR $cleanFare • Commission PKR $commission. Masked call & chat expire in 15 mins.",
                otpStatus = "VERIFIED"
            )
            routePrivacyMessage(
                channel = "SMS_TEXTBEE",
                invoiceNumber = inv,
                recipientRole = "PARENT",
                maskedTargetId = inquiry.guardianToken.ifBlank { "GRD-LINK" },
                eventType = "GUARDIAN_ALERT",
                body = "Safe Arrival [$inv]: $paxCode completed trip. Please confirm safe arrival inside FairGo.",
                otpStatus = "VERIFIED"
            )
            val note = if (commission == 0) {
                "Ride completed [$inv]! 0% commission (Free Trial). Relay expires in 15 min."
            } else {
                "Ride completed [$inv]! 2% fee (PKR $commission) deducted. Relay expires in 15 min."
            }
            showSnackbar(note)
        }
    }

    fun triggerBookingSos(inquiry: BookingInquiryEntity, triggered: Boolean = true) {
        viewModelScope.launch {
            repository.updateInquirySos(inquiry.id, triggered)
            if (triggered) {
                showSnackbar("SOS EMERGENCY ALERT SENT! Ride flagged in RED on Admin Dashboard.")
            } else {
                showSnackbar("SOS alert cleared.")
            }
        }
    }

    fun declineInquiry(inquiry: BookingInquiryEntity) {
        viewModelScope.launch {
            repository.declineInquiry(inquiry.id)
            showSnackbar("Inquiry from ${inquiry.parentName} declined.")
        }
    }

    fun reopenInquiry(inquiry: BookingInquiryEntity) {
        viewModelScope.launch {
            repository.reopenInquiry(inquiry.id)
            showSnackbar("Inquiry moved back to Pending.")
        }
    }

    fun adjustDriverSeats(driverId: Long, newSeats: Int) {
        viewModelScope.launch {
            repository.updateDriverSeats(driverId, newSeats)
        }
    }

    fun updateDriverRoute(
        driver: DriverEntity,
        routeDescription: String,
        fromCity: String,
        toCity: String,
        morningTime: String,
        afternoonTime: String
    ) {
        viewModelScope.launch {
            repository.updateDriverRoute(
                driverId = driver.id,
                routeDescription = routeDescription,
                fromCity = fromCity,
                toCity = toCity,
                morningTime = morningTime,
                afternoonTime = afternoonTime,
                hasRouteAssigned = true
            )
            showSnackbar("School route updated for ${driver.fullName}!")
        }
    }

    fun removeDriver(driver: DriverEntity) {
        viewModelScope.launch {
            repository.deleteDriver(driver.id)
            VerificationMediaStorage.deleteFileIfExists(driver.driverPhotoPath)
            VerificationMediaStorage.deleteFileIfExists(driver.livenessPhotoPath)
            VerificationMediaStorage.deleteFileIfExists(driver.livenessVideoPath)
            VerificationMediaStorage.deleteFileIfExists(driver.cnicPhotoPath)
            VerificationMediaStorage.deleteFileIfExists(driver.licensePhotoPath)
            showSnackbar("Removed ${driver.fullName} (${driver.registrationNumber})")
        }
    }

    fun openGpsTracker(driver: DriverEntity) {
        filters.update { it.copy(activeGpsDriver = driver) }
    }

    fun closeGpsTracker() {
        filters.update { it.copy(activeGpsDriver = null) }
    }

    fun startVehicleGps(driver: DriverEntity, phase: String, notifyChat: Boolean = true) {
        viewModelScope.launch {
            repository.setDriverGpsPhaseActive(driver.id, phase)
            if (notifyChat) {
                val label = if (phase == "PICK_ACTIVE") "School Pick Time" else "School Drop Time"
                repository.sendChatMessage(
                    ChatMessageEntity(
                        driverId = driver.id,
                        senderRole = "DRIVER",
                        senderName = driver.fullName,
                        messageText = "GPS Tracker is now ON for $label (${driver.vehicleModel} • ${driver.registrationNumber}). Parents can tap GPS Tracker to check location updates."
                    )
                )
            }
            val friendly = if (phase == "PICK_ACTIVE") "Pick-Time GPS ON" else "Drop-Time GPS ON"
            showSnackbar("$friendly for ${driver.fullName}")
        }
    }

    fun recordVehicleGpsFix(
        driverId: Long,
        phase: String,
        lat: Double,
        lng: Double,
        speedKmh: Float,
        accuracyM: Float
    ) {
        viewModelScope.launch {
            repository.recordDriverGpsFix(
                driverId = driverId,
                phase = phase,
                lat = lat,
                lng = lng,
                speedKmh = speedKmh,
                accuracyM = accuracyM
            )
        }
    }

    fun stopVehicleGpsAllOff(driver: DriverEntity, notifyChat: Boolean = true) {
        viewModelScope.launch {
            val timeText = SimpleDateFormat("h:mm a", Locale.US).format(Date())
            val note = "All children dropped safely at $timeText — GPS Tracker turned OFF for parents."
            repository.turnOffDriverGps(driver.id, note)
            if (notifyChat) {
                repository.sendChatMessage(
                    ChatMessageEntity(
                        driverId = driver.id,
                        senderRole = "DRIVER",
                        senderName = driver.fullName,
                        messageText = "GPS Tracker is now OFF ($timeText). All students completed pick/drop safely."
                    )
                )
            }
            showSnackbar("GPS Tracker turned OFF after drop-off (${driver.registrationNumber}).")
        }
    }

    fun updateDriverBasicProfile(
        driver: DriverEntity,
        fullName: String,
        phoneNumber: String,
        email: String,
        cnicNumber: String,
        homeAddress: String,
        photoPath: String
    ) {
        viewModelScope.launch {
            repository.updateDriverBasicProfile(
                driverId = driver.id,
                fullName = fullName,
                phoneNumber = phoneNumber,
                email = email,
                cnicNumber = cnicNumber,
                homeAddress = homeAddress,
                photoPath = photoPath
            )
            showSnackbar("Driver / Owner profile updated!")
        }
    }

    fun showSnackbar(message: String) {
        filters.update { it.copy(snackbarMessage = message) }
    }

    fun dismissSnackbar() {
        filters.update { it.copy(snackbarMessage = null) }
    }

    // -------------------------------------------------------------------------
    // Wallet System (SHA-256 Hash Chain), Top-Ups, Free Trials & Commission
    // -------------------------------------------------------------------------

    fun submitWalletTopUpRequest(
        userEmail: String,
        userName: String,
        userRole: String,
        amountPkr: Int,
        paymentMethod: String,
        referenceCode: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            val cleanEmail = userEmail.trim().lowercase()
            val cleanAmount = amountPkr.coerceAtLeast(0)
            val cleanRef = InputSanitizer.sanitizeTxId(referenceCode)
            if (cleanEmail.isBlank()) {
                showSnackbar("Please sign in first to top up your Wallet.")
                return@launch
            }
            if (cleanAmount < 50) {
                showSnackbar("Minimum top-up amount is PKR 50.")
                return@launch
            }
            if (cleanRef.length < 4) {
                showSnackbar("Please enter a valid JazzCash / EasyPaisa / Bank Transaction ID.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val acct = repository.getAccountByEmail(cleanEmail)
            val approved = repository.getWalletTransactionsForUser(cleanEmail).filter { it.status == "APPROVED" }
            val prevHash = approved.lastOrNull()?.txHash ?: WalletLedgerCrypto.GENESIS_HASH
            val curBalance = acct?.walletBalancePkr ?: 0
            val txHash = WalletLedgerCrypto.computeTxHash(
                cleanEmail, "TOP_UP", cleanAmount, curBalance, cleanRef, paymentMethod, "PENDING", now, prevHash
            )
            repository.insertWalletTransaction(
                WalletTransactionEntity(
                    userEmail = cleanEmail,
                    userName = InputSanitizer.sanitizeText(userName, 60),
                    userRole = userRole,
                    txType = "TOP_UP",
                    amountPkr = cleanAmount,
                    balanceAfterPkr = curBalance,
                    paymentMethod = paymentMethod,
                    referenceCode = cleanRef,
                    note = InputSanitizer.sanitizeText(note, 160),
                    status = "PENDING",
                    previousHash = prevHash,
                    txHash = txHash,
                    createdAt = now
                )
            )
            showSnackbar("Top-up request (PKR $cleanAmount via $paymentMethod) sent for Admin approval!")
        }
    }

    fun approveWalletTopUp(tx: WalletTransactionEntity) {
        viewModelScope.launch {
            if (tx.status == "APPROVED") return@launch
            val acct = repository.getAccountByEmail(tx.userEmail)
            val approved = repository.getWalletTransactionsForUser(tx.userEmail).filter { it.status == "APPROVED" }
            val check = WalletLedgerCrypto.verifyLedgerIntegrity(approved)
            if (!check.isValid) {
                showSnackbar(check.message)
                return@launch
            }
            val prevHash = approved.lastOrNull()?.txHash ?: WalletLedgerCrypto.GENESIS_HASH
            val newBalance = (acct?.walletBalancePkr ?: 0) + tx.amountPkr
            val sealedHash = WalletLedgerCrypto.computeTxHash(
                tx.userEmail, tx.txType, tx.amountPkr, newBalance, tx.referenceCode, tx.paymentMethod, "APPROVED", tx.createdAt, prevHash
            )
            repository.updateWalletTransactionDecision(tx.id, "APPROVED", newBalance, sealedHash)
            repository.updateAccountWalletBalance(tx.userEmail, newBalance)
            showSnackbar("Approved PKR ${tx.amountPkr} top-up for ${tx.userName.ifBlank { tx.userEmail }}. SHA-256 ledger sealed!")
        }
    }

    fun rejectWalletTopUp(tx: WalletTransactionEntity) {
        viewModelScope.launch {
            if (tx.status != "PENDING") return@launch
            repository.updateWalletTransactionDecision(tx.id, "REJECTED", tx.balanceAfterPkr, tx.txHash)
            showSnackbar("Top-up request #${tx.id} rejected.")
        }
    }

    fun extendUserFreeTrial(account: UserAccountEntity, extraDays: Int = 30) {
        viewModelScope.launch {
            val base = maxOf(System.currentTimeMillis(), account.trialEndsAt)
            val newEnds = base + extraDays * 24L * 60L * 60L * 1000L
            repository.updateAccountTrial(account.email, newEnds, true)
            showSnackbar("Extended 0% Free Trial for ${account.fullName} by $extraDays days!")
        }
    }

    fun toggleUserFreeTrial(account: UserAccountEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateAccountTrial(account.email, account.trialEndsAt, enabled)
            showSnackbar(
                if (enabled) "Free Trial enabled for ${account.fullName}."
                else "Switched ${account.fullName} to standard 2% commission."
            )
        }
    }

    fun saveEmergencyContactToAccount(email: String, name: String, phone: String) {
        viewModelScope.launch {
            if (email.isBlank()) return@launch
            repository.updateAccountEmergencyContact(
                email,
                InputSanitizer.sanitizeText(name, 60),
                InputSanitizer.sanitizePhone(phone)
            )
        }
    }

    // -------------------------------------------------------------------------
    // Food Orders & Restaurant Reviews (2% commission / 0% in Free Trial)
    // -------------------------------------------------------------------------

    fun placeFoodOrder(
        hotel: HotelRestaurantEntity,
        customerEmail: String,
        customerName: String,
        customerPhone: String,
        deliveryAddress: String,
        itemsSummary: String,
        totalAmountPkr: Int,
        notes: String
    ) {
        viewModelScope.launch {
            val cleanItems = InputSanitizer.sanitizeText(itemsSummary, 250)
            val cleanAddress = InputSanitizer.sanitizeText(deliveryAddress, 200)
            if (cleanItems.isBlank() || cleanAddress.isBlank() || totalAmountPkr <= 0) {
                showSnackbar("Please fill items, delivery address, and valid amount.")
                return@launch
            }
            val now = System.currentTimeMillis()
            val restCode = FairGoPrivacyUtils.restaurantCode(hotel.id)
            val inv = FairGoPrivacyUtils.invoiceNumber(now % 9000L, now, isFood = true)
            val handoverPin = FairGoPrivacyUtils.generateFourDigitPin()
            // Pick a verified/online captain for masked food pickup card display
            val assignedCap = uiState.value.allDrivers.firstOrNull { it.vehicleType.contains("Bike", true) && it.approvalStatus == "APPROVED" }
                ?: uiState.value.allDrivers.firstOrNull { it.approvalStatus == "APPROVED" }
            val capCode = assignedCap?.let { FairGoPrivacyUtils.captainId(it.id) } ?: "FG-CAP-401"
            val capFirst = assignedCap?.let { FairGoPrivacyUtils.firstNameOnly(it.fullName) } ?: "Rider"
            val capPlate = assignedCap?.registrationNumber ?: "HYD-BIKE"
            val capPhoto = assignedCap?.driverPhotoPath.orEmpty()
            val savedOrderId = repository.insertFoodOrder(
                FoodOrderEntity(
                    hotelId = hotel.id,
                    hotelName = hotel.name,
                    ownerEmail = hotel.ownerEmail,
                    customerEmail = customerEmail.trim().lowercase(),
                    customerName = InputSanitizer.sanitizeText(customerName, 60).ifBlank { "Passenger" },
                    customerPhone = InputSanitizer.sanitizePhone(customerPhone),
                    deliveryAddress = cleanAddress,
                    itemsSummary = cleanItems,
                    totalAmountPkr = totalAmountPkr,
                    status = "PENDING",
                    notes = InputSanitizer.sanitizeText(notes, 180),
                    invoiceNumber = inv,
                    pickupToken = FairGoPrivacyUtils.orderPickupToken(now % 999L),
                    restaurantCode = restCode,
                    captainId = assignedCap?.id ?: 0L,
                    captainCode = capCode,
                    captainFirstName = capFirst,
                    captainPlate = capPlate,
                    captainPhotoPath = capPhoto,
                    handoverPin = handoverPin,
                    handoverVerified = false,
                    etaMinutes = 8,
                    prepMinutes = 20,
                    createdAt = now,
                    updatedAt = now
                )
            )
            val paxCode = FairGoPrivacyUtils.passengerToken(customerEmail.ifBlank { customerName }, savedOrderId)
            val token = FairGoPrivacyUtils.orderPickupToken(savedOrderId)
            routePrivacyMessage(
                channel = "WHATSAPP",
                invoiceNumber = inv,
                recipientRole = "PASSENGER",
                maskedTargetId = paxCode,
                eventType = "FOOD_ORDER_NEW",
                body = "FairGo Food [$inv]: Order $token placed at $restCode • ETA ~28 min • Delivery Handover OTP: $handoverPin. Never share phone numbers.",
                otpStatus = "PENDING"
            )
            routePrivacyMessage(
                channel = "SMS_TEXTBEE",
                invoiceNumber = inv,
                recipientRole = "RESTAURANT",
                maskedTargetId = restCode,
                eventType = "FOOD_ORDER_NEW",
                body = "New Order [$inv] $token: $cleanItems • Prep timer 20m • Rider: $capFirst ($capCode, $capPlate). Customer phone hidden for privacy.",
                otpStatus = "PENDING"
            )
            showSnackbar("Food order $token placed [$inv]! Handover OTP: $handoverPin")
        }
    }

    fun updateFoodOrderDecision(order: FoodOrderEntity, nextStatus: String) {
        viewModelScope.launch {
            val acct = repository.getAccountByEmail(order.ownerEmail)
            val trialActive = acct?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
            if (nextStatus == "ACCEPTED" && acct != null) {
                val approved = repository.getWalletTransactionsForUser(acct.email).filter { it.status == "APPROVED" }
                val check = WalletLedgerCrypto.verifyLedgerIntegrity(approved)
                if (!check.isValid) {
                    showSnackbar(check.message)
                    return@launch
                }
                if (!TrialPolicy.canAcceptWork(acct.walletBalancePkr, trialActive)) {
                    showSnackbar("Wallet below PKR ${TrialPolicy.MIN_ACTIVE_WALLET_PKR}. Please top up to accept new food orders.")
                    return@launch
                }
            }
            if (nextStatus == "COMPLETED") {
                val commission = TrialPolicy.commissionForAmount(order.totalAmountPkr, trialActive)
                if (acct != null && commission > 0) {
                    val approved = repository.getWalletTransactionsForUser(acct.email).filter { it.status == "APPROVED" }
                    val prevHash = approved.lastOrNull()?.txHash ?: WalletLedgerCrypto.GENESIS_HASH
                    val newBalance = (acct.walletBalancePkr - commission).coerceAtLeast(0)
                    val now = System.currentTimeMillis()
                    val ref = "ORD-${order.id}"
                    val txHash = WalletLedgerCrypto.computeTxHash(
                        acct.email, "COMMISSION_ORDER", -commission, newBalance, ref, "SafeRide Ledger", "APPROVED", now, prevHash
                    )
                    repository.insertWalletTransaction(
                        WalletTransactionEntity(
                            userEmail = acct.email,
                            userName = acct.fullName,
                            userRole = acct.role,
                            txType = "COMMISSION_ORDER",
                            amountPkr = -commission,
                            balanceAfterPkr = newBalance,
                            paymentMethod = "SafeRide Ledger",
                            referenceCode = ref,
                            note = "2% commission on PKR ${order.totalAmountPkr} food order",
                            status = "APPROVED",
                            previousHash = prevHash,
                            txHash = txHash,
                            createdAt = now,
                            reviewedAt = now
                        )
                    )
                    repository.updateAccountWalletBalance(acct.email, newBalance)
                }
                repository.updateFoodOrderStatus(order.id, "COMPLETED", commission)
                val msg = if (commission == 0) {
                    "Order completed! 0% commission (Free Trial Active)."
                } else {
                    "Order completed! Low 2% commission (PKR $commission) deducted."
                }
                showSnackbar(msg)
            } else {
                repository.updateFoodOrderStatus(order.id, nextStatus, order.commissionPkr)
                showSnackbar("Order #${order.id} marked $nextStatus.")
            }
        }
    }

    fun submitRestaurantReview(
        hotel: HotelRestaurantEntity,
        reviewerName: String,
        reviewerEmail: String,
        starRating: Int,
        tags: List<String>,
        comment: String
    ) {
        viewModelScope.launch {
            val stars = starRating.coerceIn(1, 5)
            val sentiment = if (stars >= 4) "GOOD" else "BAD"
            repository.insertRestaurantReview(
                RestaurantReviewEntity(
                    hotelId = hotel.id,
                    hotelName = hotel.name,
                    reviewerName = InputSanitizer.sanitizeText(reviewerName, 60).ifBlank { "SafeRide Foodie" },
                    reviewerEmail = reviewerEmail.trim().lowercase(),
                    starRating = stars,
                    sentiment = sentiment,
                    tags = tags.joinToString(","),
                    comment = InputSanitizer.sanitizeText(comment, 280)
                )
            )
            showSnackbar("Thanks for rating ${hotel.name} ($stars ★)!")
        }
    }

    // -------------------------------------------------------------------------
    // Sponsored Banners, Admin Ad Manager & Restaurant Boost Requests
    // -------------------------------------------------------------------------

    fun addSponsoredBanner(
        title: String,
        subtitle: String,
        imageUrl: String,
        placement: String,
        targetType: String,
        targetValue: String,
        daysValid: Int = 30
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            repository.insertSponsoredBanner(
                SponsoredBannerEntity(
                    title = InputSanitizer.sanitizeText(title, 80),
                    subtitle = InputSanitizer.sanitizeText(subtitle, 140),
                    imageUrl = imageUrl.trim(),
                    placement = placement,
                    targetType = targetType,
                    targetValue = InputSanitizer.sanitizeText(targetValue, 180),
                    isActive = true,
                    approvalStatus = "APPROVED",
                    expiresAt = now + daysValid.coerceAtLeast(1) * 24L * 60L * 60L * 1000L,
                    createdAt = now
                )
            )
            showSnackbar("Sponsored banner added & live!")
        }
    }

    fun requestRestaurantBoost(hotel: HotelRestaurantEntity, ownerEmail: String, title: String, subtitle: String) {
        viewModelScope.launch {
            val cleanEmail = ownerEmail.trim().lowercase()
            val acct = repository.getAccountByEmail(cleanEmail)
            if (acct == null) {
                showSnackbar("Please sign in with your Restaurant Owner account.")
                return@launch
            }
            if (acct.walletBalancePkr < TrialPolicy.PROMOTION_FEE_PKR) {
                showSnackbar("Need PKR ${TrialPolicy.PROMOTION_FEE_PKR} in Wallet to boost for ${TrialPolicy.PROMOTION_DAYS} days. Please top up first.")
                return@launch
            }
            val approved = repository.getWalletTransactionsForUser(cleanEmail).filter { it.status == "APPROVED" }
            val check = WalletLedgerCrypto.verifyLedgerIntegrity(approved)
            if (!check.isValid) {
                showSnackbar(check.message)
                return@launch
            }
            val prevHash = approved.lastOrNull()?.txHash ?: WalletLedgerCrypto.GENESIS_HASH
            val newBalance = acct.walletBalancePkr - TrialPolicy.PROMOTION_FEE_PKR
            val now = System.currentTimeMillis()
            val ref = "BOOST-${hotel.id}-${now % 10000}"
            val txHash = WalletLedgerCrypto.computeTxHash(
                cleanEmail, "AD_BOOST", -TrialPolicy.PROMOTION_FEE_PKR, newBalance, ref, "SafeRide Ledger", "APPROVED", now, prevHash
            )
            repository.insertWalletTransaction(
                WalletTransactionEntity(
                    userEmail = cleanEmail,
                    userName = acct.fullName,
                    userRole = acct.role,
                    txType = "AD_BOOST",
                    amountPkr = -TrialPolicy.PROMOTION_FEE_PKR,
                    balanceAfterPkr = newBalance,
                    paymentMethod = "SafeRide Ledger",
                    referenceCode = ref,
                    note = "7-day Featured Banner boost for ${hotel.name}",
                    status = "APPROVED",
                    previousHash = prevHash,
                    txHash = txHash,
                    createdAt = now,
                    reviewedAt = now
                )
            )
            repository.updateAccountWalletBalance(cleanEmail, newBalance)
            repository.insertSponsoredBanner(
                SponsoredBannerEntity(
                    title = InputSanitizer.sanitizeText(title.ifBlank { "${hotel.name} — Featured!" }, 80),
                    subtitle = InputSanitizer.sanitizeText(subtitle.ifBlank { "${hotel.city} • Fresh food delivered fast" }, 140),
                    imageUrl = hotel.coverPhotoPath,
                    targetType = "RESTAURANT",
                    targetValue = hotel.id.toString(),
                    placement = "PASSENGER_HOME",
                    ownerEmail = cleanEmail,
                    feePaidPkr = TrialPolicy.PROMOTION_FEE_PKR,
                    isActive = false,
                    approvalStatus = "PENDING",
                    expiresAt = now + TrialPolicy.PROMOTION_DAYS * 24L * 60L * 60L * 1000L,
                    createdAt = now
                )
            )
            showSnackbar("Boost requested (PKR ${TrialPolicy.PROMOTION_FEE_PKR} deducted)! Pending Admin approval.")
        }
    }

    fun toggleBannerActive(banner: SponsoredBannerEntity, active: Boolean) {
        viewModelScope.launch {
            repository.updateSponsoredBanner(banner.copy(isActive = active))
        }
    }

    fun approveSponsoredBanner(banner: SponsoredBannerEntity) {
        viewModelScope.launch {
            repository.updateSponsoredBanner(banner.copy(approvalStatus = "APPROVED", isActive = true))
            showSnackbar("Approved banner: ${banner.title}")
        }
    }

    fun deleteSponsoredBanner(banner: SponsoredBannerEntity) {
        viewModelScope.launch {
            repository.deleteSponsoredBanner(banner.id)
            showSnackbar("Removed banner.")
        }
    }

    fun trackBannerView(bannerId: Long) {
        viewModelScope.launch { repository.incrementBannerViews(bannerId) }
    }

    fun trackBannerClick(bannerId: Long) {
        viewModelScope.launch { repository.incrementBannerClicks(bannerId) }
    }

    // -------------------------------------------------------------------------
    // Support Tickets ("Help & Report Issue")
    // -------------------------------------------------------------------------

    fun submitSupportTicket(
        userEmail: String,
        userName: String,
        userRole: String,
        issueType: String,
        message: String
    ) {
        viewModelScope.launch {
            val cleanMsg = InputSanitizer.sanitizeText(message, 400)
            if (cleanMsg.length < 5) {
                showSnackbar("Please write a short description of your issue.")
                return@launch
            }
            repository.insertSupportTicket(
                SupportTicketEntity(
                    userEmail = userEmail.trim().lowercase(),
                    userName = InputSanitizer.sanitizeText(userName, 60).ifBlank { "SafeRide User" },
                    userRole = userRole,
                    issueType = issueType,
                    message = cleanMsg,
                    status = "OPEN"
                )
            )
            showSnackbar("Issue reported! Our team can now see it in the Admin Dashboard.")
        }
    }

    fun markTicketResolved(ticket: SupportTicketEntity, adminNote: String = "Resolved by Admin") {
        viewModelScope.launch {
            repository.updateSupportTicketStatus(ticket.id, "RESOLVED", adminNote)
            showSnackbar("Ticket #${ticket.id} marked as Resolved.")
        }
    }

    // -------------------------------------------------------------------------
    // High-Speed Admin Bulk Approve, Security Alerts, Freeze, Privacy & Anti-Impersonation
    // -------------------------------------------------------------------------

    fun bulkApproveValidDrivers() {
        viewModelScope.launch {
            val validPendingIds = uiState.value.allDrivers
                .filter {
                    it.approvalStatus == "PENDING" &&
                        DataPrivacyMasker.isValidPakCnic13(it.cnicNumber) &&
                        it.cnicPhotoPath.isNotBlank() &&
                        it.driverPhotoPath.isNotBlank()
                }
                .map { it.id }
            if (validPendingIds.isEmpty()) {
                showSnackbar("No valid pending applications ready for bulk approval.")
                return@launch
            }
            repository.bulkApproveDrivers(validPendingIds)
            showSnackbar("Bulk approved ${validPendingIds.size} valid driver listing(s)!")
        }
    }

    fun recordDriverSelfieCheck(driver: DriverEntity) {
        viewModelScope.launch {
            repository.recordDriverSelfieCheckAndGoOnline(driver.id)
            repository.insertSecurityAlert(
                SecurityAlertEntity(
                    alertType = "DRIVER_SELFIE_CHECK",
                    severity = "INFO",
                    targetEmail = driver.email.trim().lowercase(),
                    targetName = driver.fullName,
                    message = "Live anti-impersonation selfie check passed for ${driver.fullName} (${driver.registrationNumber}) — went Online."
                )
            )
            showSnackbar("Identity selfie verified! You are now ONLINE to receive FairGo ride offers.")
        }
    }

    fun setDriverOffline(driver: DriverEntity) {
        viewModelScope.launch {
            repository.setDriverOnlineStatus(driver.id, false)
            showSnackbar("You are now Offline.")
        }
    }

    fun scheduleSafeArrivalCheck(inquiry: BookingInquiryEntity, delayMs: Long = TrialPolicy.SAFE_ARRIVAL_DELAY_MS) {
        viewModelScope.launch {
            kotlinx.coroutines.delay(delayMs.coerceAtLeast(1_000L))
            filters.update { it.copy(pendingSafeArrivalInquiry = inquiry) }
        }
    }

    fun dismissSafeArrivalCheck(isSafe: Boolean, inquiry: BookingInquiryEntity?) {
        filters.update { it.copy(pendingSafeArrivalInquiry = null) }
        if (isSafe) {
            showSnackbar("Glad you reached safely! Thank you for riding with FairGo.")
        } else if (inquiry != null) {
            viewModelScope.launch {
                repository.updateInquirySos(inquiry.id, true)
                repository.insertSecurityAlert(
                    SecurityAlertEntity(
                        alertType = "SAFE_ARRIVAL_SOS",
                        severity = "HIGH",
                        targetEmail = inquiry.parentEmail,
                        targetName = inquiry.parentName,
                        message = "Passenger tapped 'Need Help' during post-ride Safe Arrival Check-in for ride #${inquiry.id} (${inquiry.driverName})."
                    )
                )
            }
        }
    }

    fun logSecurityAlert(
        alertType: String,
        severity: String,
        targetEmail: String,
        targetName: String,
        message: String,
        showBanner: Boolean = false,
        emailSubject: String? = null
    ) {
        viewModelScope.launch {
            repository.insertSecurityAlert(
                SecurityAlertEntity(
                    alertType = alertType,
                    severity = severity,
                    targetEmail = targetEmail.trim().lowercase(),
                    targetName = targetName.trim(),
                    message = InputSanitizer.sanitizeText(message, 280)
                )
            )
            if (showBanner) {
                filters.update { it.copy(activeSecurityBanner = message) }
            }
            if (!emailSubject.isNullOrBlank() && targetEmail.contains("@")) {
                EmailOtpAuthService.sendSecurityAlertEmail(targetEmail, targetName, emailSubject, message)
            }
        }
    }

    fun dismissSecurityBanner() {
        filters.update { it.copy(activeSecurityBanner = null) }
    }

    fun resolveSecurityAlert(alert: SecurityAlertEntity) {
        viewModelScope.launch {
            repository.resolveSecurityAlert(alert.id)
            showSnackbar("Security alert #${alert.id} resolved.")
        }
    }

    fun setAccountFrozen(email: String, name: String, frozen: Boolean) {
        viewModelScope.launch {
            repository.setAccountFrozen(email, frozen)
            repository.insertSecurityAlert(
                SecurityAlertEntity(
                    alertType = "ACCOUNT_FROZEN",
                    severity = if (frozen) "HIGH" else "INFO",
                    targetEmail = email.trim().lowercase(),
                    targetName = name,
                    message = if (frozen) "Account frozen by FairGo Owner Admin." else "Account unfrozen by FairGo Owner Admin."
                )
            )
            showSnackbar(if (frozen) "Account frozen — login blocked." else "Account unfrozen.")
        }
    }

    fun updatePrivacyConsents(email: String, shareLocation: Boolean, shareAnalytics: Boolean) {
        viewModelScope.launch {
            if (email.isNotBlank()) {
                repository.updateAccountPrivacyConsent(email, shareLocation, shareAnalytics)
            }
            showSnackbar("Data & privacy permissions updated.")
        }
    }

    fun deleteMyAccountAndData(email: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            if (email.isNotBlank()) {
                repository.deleteAccountByEmail(email)
            }
            showSnackbar("Your FairGo account and personal data have been deleted.")
            onDeleted()
        }
    }

    fun buildUserDataExport(email: String, userName: String, userRole: String): String {
        val state = uiState.value
        val myBookings = state.allInquiries.filter { it.parentEmail.equals(email, ignoreCase = true) }
        val myOrders = state.allFoodOrders.filter { it.customerEmail.equals(email, ignoreCase = true) }
        val myWallet = state.allWalletTransactions.filter { it.userEmail.equals(email, ignoreCase = true) }
        return buildString {
            appendLine("=== FairGo Personal Data Export ===")
            appendLine("Name: $userName")
            appendLine("Email: $email")
            appendLine("Role: $userRole")
            appendLine("Exported: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())}")
            appendLine()
            appendLine("Bookings (${myBookings.size}):")
            myBookings.forEach { appendLine("- #${it.id} ${it.driverName} (${it.status}) • Fare PKR ${it.completedFarePkr}") }
            appendLine()
            appendLine("Food Orders (${myOrders.size}):")
            myOrders.forEach { appendLine("- #${it.id} ${it.hotelName} (${it.status}) • PKR ${it.totalAmountPkr}") }
            appendLine()
            appendLine("Wallet Entries (${myWallet.size}):")
            myWallet.forEach { appendLine("- ${it.txType}: PKR ${it.amountPkr} [${it.status}] • hash ${it.txHash.take(10)}") }
        }
    }

    // ---- FairGo Privacy-Shielded SMS/WhatsApp Router, Handover PIN & Safety Media Vault ----

    fun routePrivacyMessage(
        channel: String,
        invoiceNumber: String,
        recipientRole: String,
        maskedTargetId: String,
        eventType: String,
        body: String,
        direction: String = "OUTBOUND",
        otpStatus: String = "N/A",
        gatewayUrl: String = "",
        gatewayApiKey: String = "",
        gatewayDeviceId: String = ""
    ) {
        viewModelScope.launch {
            val safeBody = FairGoPrivacyUtils.redactSensitivePii(body)
            val status = if (direction == "INBOUND") {
                "PROCESSED"
            } else {
                FairGoMessageRouter.dispatchOutboundToGateway(
                    gatewayUrl = gatewayUrl,
                    apiKey = gatewayApiKey,
                    deviceId = gatewayDeviceId,
                    channel = channel,
                    maskedTargetId = maskedTargetId,
                    invoiceNumber = invoiceNumber,
                    privacyShieldedBody = safeBody
                )
            }
            repository.insertMessageLog(
                MessageLogEntity(
                    direction = direction,
                    channel = channel,
                    invoiceNumber = invoiceNumber,
                    recipientRole = recipientRole,
                    maskedTargetId = maskedTargetId,
                    eventType = eventType,
                    messageBody = safeBody,
                    otpStatus = otpStatus,
                    deliveryStatus = status
                )
            )
        }
    }

    fun processIncomingWebhookCommand(rawMessage: String, channel: String = "SMS_TEXTBEE") {
        viewModelScope.launch {
            val safeRaw = FairGoPrivacyUtils.redactSensitivePii(rawMessage.trim())
            if (safeRaw.isBlank()) return@launch
            val cmd = FairGoMessageRouter.parseWebhookCommand(safeRaw)
            val now = System.currentTimeMillis()
            val invFromCmd = when (cmd) {
                is ParsedGatewayCommand.StatusCheck -> cmd.invoiceNumber
                is ParsedGatewayCommand.ParentStop -> cmd.invoiceNumber
                is ParsedGatewayCommand.ParentSos -> cmd.invoiceNumber
                else -> FairGoPrivacyUtils.invoiceNumber(now % 9000L, now)
            }
            repository.insertMessageLog(
                MessageLogEntity(
                    direction = "INBOUND",
                    channel = channel,
                    invoiceNumber = invFromCmd,
                    recipientRole = "ADMIN",
                    maskedTargetId = "SMS-WEBHOOK",
                    eventType = "SMS_COMMAND",
                    messageBody = safeRaw,
                    deliveryStatus = "PROCESSED"
                )
            )
            when (cmd) {
                is ParsedGatewayCommand.RideBook -> {
                    routePrivacyMessage(
                        channel = channel,
                        invoiceNumber = invFromCmd,
                        recipientRole = "PASSENGER",
                        maskedTargetId = "PAX-SMS",
                        eventType = "BOOKING_REQUESTED",
                        body = "FairGo SMS Booking [$invFromCmd]: ${cmd.pickup} TO ${cmd.drop} received. Finding nearest verified Captain."
                    )
                    showSnackbar("Webhook processed: RIDE request [$invFromCmd] queued.")
                }
                is ParsedGatewayCommand.FoodOrder -> {
                    routePrivacyMessage(
                        channel = channel,
                        invoiceNumber = invFromCmd,
                        recipientRole = "RESTAURANT",
                        maskedTargetId = cmd.restaurantCode,
                        eventType = "FOOD_ORDER_NEW",
                        body = "FairGo SMS Order [$invFromCmd]: ${cmd.itemName} sent to ${cmd.restaurantCode}. Customer phone shielded."
                    )
                    showSnackbar("Webhook processed: FOOD order for ${cmd.restaurantCode}.")
                }
                is ParsedGatewayCommand.StatusCheck -> {
                    val matchRide = uiState.value.allInquiries.firstOrNull {
                        it.invoiceNumber.equals(cmd.invoiceNumber, true) ||
                            FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt).equals(cmd.invoiceNumber, true)
                    }
                    val matchFood = uiState.value.allFoodOrders.firstOrNull {
                        it.invoiceNumber.equals(cmd.invoiceNumber, true) ||
                            FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt, true).equals(cmd.invoiceNumber, true)
                    }
                    val reply = when {
                        matchRide != null -> "Status [${cmd.invoiceNumber}]: ${matchRide.status} • Captain ${matchRide.captainCode.ifBlank { FairGoPrivacyUtils.captainId(matchRide.driverId) }} • OTP ${if (matchRide.isOtpVerified) "VERIFIED" else "PENDING"}."
                        matchFood != null -> "Status [${cmd.invoiceNumber}]: ${matchFood.status} • Token ${matchFood.pickupToken.ifBlank { FairGoPrivacyUtils.orderPickupToken(matchFood.id) }} • Handover ${if (matchFood.handoverVerified) "VERIFIED" else "PENDING"}."
                        else -> "Status [${cmd.invoiceNumber}]: Invoice not found in FairGo records."
                    }
                    routePrivacyMessage(
                        channel = channel,
                        invoiceNumber = cmd.invoiceNumber,
                        recipientRole = "PASSENGER",
                        maskedTargetId = "PAX-SMS",
                        eventType = "STATUS_REPLY",
                        body = reply
                    )
                    showSnackbar(reply)
                }
                is ParsedGatewayCommand.ParentStop -> {
                    triggerParentEmergencyByInvoice(cmd.invoiceNumber, isSos = false)
                }
                is ParsedGatewayCommand.ParentSos -> {
                    triggerParentEmergencyByInvoice(cmd.invoiceNumber, isSos = true)
                }
                is ParsedGatewayCommand.Unknown -> {
                    showSnackbar("Command format: RIDE A TO B, FOOD RES-21 Item, STATUS FG-..., STOP FG-..., or SOS FG-...")
                }
            }
        }
    }

    private suspend fun triggerParentEmergencyByInvoice(invoiceNo: String, isSos: Boolean) {
        val ride = uiState.value.allInquiries.firstOrNull {
            it.invoiceNumber.equals(invoiceNo, true) ||
                FairGoPrivacyUtils.invoiceNumber(it.id, it.createdAt).equals(invoiceNo, true)
        }
        if (ride != null) {
            repository.updateInquirySos(ride.id, true)
        }
        val evType = if (isSos) "SOS_ALERT" else "STOP_ALERT"
        repository.insertSecurityAlert(
            SecurityAlertEntity(
                alertType = evType,
                severity = "HIGH",
                targetName = invoiceNo,
                message = if (isSos) {
                    "Parent SMS SOS triggered for invoice $invoiceNo! Immediate dispatch required."
                } else {
                    "Parent SMS STOP command received for invoice $invoiceNo! Admin alerted."
                }
            )
        )
        routePrivacyMessage(
            channel = "SMS_TEXTBEE",
            invoiceNumber = invoiceNo,
            recipientRole = "PARENT",
            maskedTargetId = "GRD-PARENT",
            eventType = evType,
            body = "URGENT [$invoiceNo]: Admin Safety Team alerted! Live GPS & Captain vault record escalated."
        )
        showSnackbar("URGENT [$invoiceNo]: ${if (isSos) "SOS" else "STOP"} escalated to Admin Panel!")
    }

    fun verifyFoodHandoverWithPin(order: FoodOrderEntity, enteredPin: String) {
        viewModelScope.launch {
            val expectedPin = order.handoverPin.ifBlank { FairGoPrivacyUtils.fallbackHandoverPin(order.id) }
            if (enteredPin.trim() != expectedPin) {
                showSnackbar("Wrong handover PIN. Ask the Captain for the 4-digit pickup PIN.")
                return@launch
            }
            val acct = repository.getAccountByEmail(order.ownerEmail)
            val trialActive = acct?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
            val commission = TrialPolicy.commissionForAmount(order.totalAmountPkr, trialActive)
            repository.verifyFoodOrderHandover(order.id, "COMPLETED", commission)
            val inv = order.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(order.id, order.createdAt, true) }
            val token = order.pickupToken.ifBlank { FairGoPrivacyUtils.orderPickupToken(order.id) }
            routePrivacyMessage(
                channel = "WHATSAPP",
                invoiceNumber = inv,
                recipientRole = "PASSENGER",
                maskedTargetId = FairGoPrivacyUtils.passengerToken(order.customerEmail, order.id),
                eventType = "HANDOVER_OTP",
                body = "FairGo Delivery [$inv]: Order $token verified via 4-digit PIN handover at ${order.restaurantCode.ifBlank { FairGoPrivacyUtils.restaurantCode(order.hotelId) }}.",
                otpStatus = "VERIFIED"
            )
            showSnackbar("Handover verified [$inv] • Token $token handed to ${order.captainCode.ifBlank { "Captain" }}!")
        }
    }

    fun saveSafetyMediaRecord(
        invoiceNumber: String,
        inquiryId: Long,
        captainCode: String,
        passengerCode: String,
        mediaType: String,
        filePath: String,
        durationSec: Int,
        notes: String = "",
        silentSos: Boolean = false
    ) {
        viewModelScope.launch {
            val status = if (silentSos) "SOS_ACTIVE" else "UPLOADED"
            repository.insertSafetyMedia(
                SafetyMediaEntity(
                    invoiceNumber = invoiceNumber,
                    inquiryId = inquiryId,
                    captainCode = captainCode,
                    passengerCode = passengerCode,
                    mediaType = mediaType,
                    filePath = filePath,
                    durationSec = durationSec,
                    status = status,
                    notes = notes
                )
            )
            if (silentSos) {
                if (inquiryId > 0L) repository.updateInquirySos(inquiryId, true)
                repository.insertSecurityAlert(
                    SecurityAlertEntity(
                        alertType = "SILENT_SOS",
                        severity = "HIGH",
                        targetName = invoiceNumber,
                        message = "SILENT SOS (Mahfooz Safar) triggered for $invoiceNumber ($captainCode) — Captain NOT alerted."
                    )
                )
                routePrivacyMessage(
                    channel = "WHATSAPP",
                    invoiceNumber = invoiceNumber,
                    recipientRole = "ADMIN",
                    maskedTargetId = "ADMIN-DISPATCH",
                    eventType = "SOS_ALERT",
                    body = "SILENT SOS [$invoiceNumber]: Discreet panic signal from $passengerCode • Captain $captainCode. Check live GPS immediately."
                )
            } else {
                routePrivacyMessage(
                    channel = "WHATSAPP",
                    invoiceNumber = invoiceNumber,
                    recipientRole = "PARENT",
                    maskedTargetId = "GRD-PARENT",
                    eventType = "GUARDIAN_ALERT",
                    body = "Guardian Media [$invoiceNumber]: New $mediaType (${durationSec}s) uploaded by $captainCode. Link expires in 24h."
                )
            }
            showSnackbar(
                if (silentSos) "Silent alert dispatched to FairGo Safety Team."
                else "Verification media saved under $invoiceNumber & Parent alerted."
            )
        }
    }

    fun updateSafetyMediaDecision(media: SafetyMediaEntity, newStatus: String, note: String) {
        viewModelScope.launch {
            repository.updateSafetyMediaStatus(media.id, newStatus, note)
            routePrivacyMessage(
                channel = "SMS_TEXTBEE",
                invoiceNumber = media.invoiceNumber,
                recipientRole = "CAPTAIN",
                maskedTargetId = media.captainCode.ifBlank { "FG-CAP" },
                eventType = "GUARDIAN_ALERT",
                body = "Parent decision [${media.invoiceNumber}]: $newStatus. $note"
            )
            showSnackbar("Updated verification [$newStatus] for ${media.invoiceNumber}.")
        }
    }

    class Factory(private val repository: SafeRideRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SafeRideViewModel::class.java)) {
                return SafeRideViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
