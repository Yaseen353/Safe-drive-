package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AirportShuttle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.security.MessageDigest
import java.util.Locale
import com.example.R
import com.example.data.SampleData
import com.example.data.local.DriverEntity
import com.example.ui.AcFilter
import com.example.ui.LocalAppStrings
import com.example.ui.SafeRideUiState
import com.example.ui.ServiceModeFilter
import com.example.ui.VehicleCategory
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Warning
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.SponsoredBannerEntity
import com.example.ui.components.AudioBlackboxButton
import com.example.ui.components.ConnectedRouteBentoCard
import com.example.ui.components.DriverCard
import com.example.ui.components.FairGoInteractiveMapCard
import com.example.ui.components.FairGoLoadMoreButton
import com.example.ui.components.FairGoLogo
import com.example.ui.components.FairGoSafeGuardBanner
import com.example.ui.components.LegalDocType
import com.example.ui.components.LegalFooterLinks
import com.example.ui.components.PremiumDriverOfferCard
import com.example.ui.components.ProVehicleSelectorRow
import com.example.ui.components.SmartFareOfferCard
import com.example.ui.components.SpeedAndRouteAlertBanner
import com.example.ui.components.SponsoredBannerCarousel
import com.example.ui.components.fairGoVehicleOptions
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.DeepBlueDark
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.NearbyLocationHelper
import com.example.ui.util.TrialPolicy
import com.example.ui.util.UserCoords
import androidx.compose.runtime.mutableIntStateOf

@Composable
fun FindRideScreen(
    uiState: SafeRideUiState,
    isVerifiedMember: Boolean,
    onOpenSettings: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectArea: (String) -> Unit,
    onSelectVehicleType: (String) -> Unit,
    onSelectServiceMode: (String) -> Unit,
    onFromCityChange: (String) -> Unit,
    onToCityChange: (String) -> Unit,
    onSelectAcFilter: (AcFilter) -> Unit,
    onToggleVerifiedOnly: (Boolean) -> Unit,
    onToggleFamilySafeMode: (Boolean) -> Unit = {},
    onToggleNearbyMe: (Boolean, UserCoords?) -> Unit = { _, _ -> },
    onShowMessage: (String) -> Unit = {},
    onClearFilters: () -> Unit,
    onOpenRegister: () -> Unit,
    onBookSeat: (DriverEntity) -> Unit,
    onChat: (DriverEntity) -> Unit,
    onRouteMap: (DriverEntity) -> Unit,
    onEmail: (DriverEntity) -> Unit,
    onCall: (DriverEntity) -> Unit,
    onSafetyOtp: (DriverEntity) -> Unit = {},
    onRateDriver: (DriverEntity) -> Unit = {},
    onReportComplaint: (DriverEntity) -> Unit = {},
    onOpenGpsTracker: (DriverEntity) -> Unit = {},
    onOpenAdminLogin: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onOpenLegal: (LegalDocType) -> Unit = {},
    onOpenSos: (BookingInquiryEntity?) -> Unit = {},
    onShareLiveTrip: (BookingInquiryEntity) -> Unit = {},
    onBannerView: (Long) -> Unit = {},
    onBannerClick: (SponsoredBannerEntity) -> Unit = {},
    currentUserEmail: String = "",
    parentGuardianToken: String = "",
    linkedChildPaxId: String = "",
    guardian2Name: String = "",
    guardian2Phone: String = "",
    womenAutoShareEnabled: Boolean = true,
    womenAudioShieldEnabled: Boolean = false,
    onSaveGuardianLink: (token: String, childPaxId: String) -> Unit = { _, _ -> },
    onSaveWomenSafetySettings: (g2Name: String, g2Phone: String, autoShare: Boolean, audioShield: Boolean) -> Unit = { _, _, _, _ -> },
    onSaveSafetyMedia: (String, Long, String, String, String, String, Int, String, Boolean) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onUpdateMediaDecision: (com.example.data.local.SafetyMediaEntity, String, String) -> Unit = { _, _, _ -> },
    onInstantSosByInvoice: (String) -> Unit = {},
    isGuestUser: Boolean = false,
    onRequireGuestLogin: (actionLabel: String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val approvedDrivers = remember(uiState.allDrivers) {
        uiState.allDrivers.filter { it.approvalStatus == "APPROVED" }
    }
    var localSearchQuery by remember { mutableStateOf(uiState.searchQuery) }
    var localFromCity by remember { mutableStateOf(uiState.fromCityFilter) }
    var localToCity by remember { mutableStateOf(uiState.toCityFilter) }
    var selectedVehicleKey by remember { mutableStateOf("Bike") }
    var fairOfferPkr by remember { mutableIntStateOf(140) }
    var autoAcceptVerified by remember { mutableStateOf(false) }
    var showDriverOffers by remember { mutableStateOf(false) }
    var skippedOfferIds by remember { mutableStateOf(setOf<Long>()) }
    var simulatedSpeedKmh by remember { mutableStateOf(0f) }
    var unusualStopAlert by remember { mutableStateOf(false) }
    var visibleDriverCount by remember(
        uiState.searchQuery,
        uiState.selectedArea,
        uiState.selectedVehicleType,
        uiState.selectedServiceMode
    ) { mutableIntStateOf(20) }
    val selectedVehicleOpt = remember(selectedVehicleKey) {
        fairGoVehicleOptions.firstOrNull { it.key == selectedVehicleKey } ?: fairGoVehicleOptions.first()
    }

    // Debounce ViewModel filter updates so parent LazyColumn recomposition never disrupts IME composition
    LaunchedEffect(localSearchQuery) {
        delay(180L)
        if (localSearchQuery != uiState.searchQuery) {
            onSearchChange(localSearchQuery)
        }
    }
    LaunchedEffect(localFromCity) {
        delay(180L)
        if (localFromCity != uiState.fromCityFilter) {
            onFromCityChange(localFromCity)
        }
    }
    LaunchedEffect(localToCity) {
        delay(180L)
        if (localToCity != uiState.toCityFilter) {
            onToCityChange(localToCity)
        }
    }

    fun clearAllFiltersAndLocal() {
        localSearchQuery = ""
        localFromCity = ""
        localToCity = ""
        onClearFilters()
    }

    fun matchesSecretTrigger(value: String): Boolean {
        val cleaned = value
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), "")
            .replace(Regex("[\\u200B-\\u200D\\uFEFF]"), "")
            .trim { it in setOf('.', ',', ';', ':', '!', '?', '"', '\'', '`') }
        if (cleaned.isEmpty()) return false
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(cleaned.toByteArray(Charsets.UTF_8))
            .joinToString("") { String.format(Locale.ROOT, "%02x", it) }
        val expectedHash = "967ca128c76d738130fd58cbc94f20ed85bba92bce144b093f5295a36c84f95f"
        return MessageDigest.isEqual(
            digest.toByteArray(Charsets.UTF_8),
            expectedHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun handleSearchSubmit(candidate: String? = null) {
        val candidates = listOfNotNull(candidate) + listOf(
            localSearchQuery,
            uiState.searchQuery,
            localFromCity,
            uiState.fromCityFilter,
            localToCity,
            uiState.toCityFilter
        )
        val isMatch = candidates.any { matchesSecretTrigger(it) }
        focusManager.clearFocus()
        keyboardController?.hide()
        if (isMatch) {
            localSearchQuery = ""
            localFromCity = ""
            localToCity = ""
            onSearchChange("")
            onFromCityChange("")
            onToCityChange("")
            onOpenAdminLogin()
        }
    }

    fun resolveAndToggleNearby() {
        val coords = NearbyLocationHelper.getBestLastKnownLocation(context)
        if (coords != null) {
            onToggleNearbyMe(true, coords)
        } else {
            onShowMessage("Location fix unavailable right now. Turn on GPS or type your city to search fast.")
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            resolveAndToggleNearby()
        } else {
            onShowMessage("Location permission is needed for Nearby Me ride sorting.")
        }
    }

    val hasActiveFilter = uiState.searchQuery.isNotBlank() ||
        uiState.selectedArea != "All" ||
        uiState.selectedVehicleType != "All" ||
        uiState.selectedServiceMode != "All" ||
        uiState.fromCityFilter.isNotBlank() ||
        uiState.toCityFilter.isNotBlank() ||
        uiState.selectedAcFilter != AcFilter.ALL ||
        uiState.verifiedOnly ||
        uiState.nearbyOnly

    val areas = listOf("All") + SampleData.hyderabadAreas

    val instantCityMatches by remember(uiState.searchQuery) {
        derivedStateOf {
            val q = uiState.searchQuery.trim()
            if (q.isEmpty()) {
                emptyList()
            } else {
                val lower = q.lowercase()
                val prefixMatches = SampleData.allPakistanCities.filter {
                    it.lowercase().startsWith(lower)
                }
                val containsMatches = SampleData.allPakistanCities.filter {
                    !it.lowercase().startsWith(lower) && it.lowercase().contains(lower)
                }
                (prefixMatches + containsMatches).take(8)
            }
        }
    }

    val fromCityMatches by remember(localFromCity) {
        derivedStateOf {
            val q = localFromCity.trim().lowercase()
            if (q.isEmpty()) emptyList()
            else {
                val p = SampleData.allPakistanCities.filter { it.lowercase().startsWith(q) }
                val c = SampleData.allPakistanCities.filter { !it.lowercase().startsWith(q) && it.lowercase().contains(q) }
                (p + c).take(6)
            }
        }
    }

    val toCityMatches by remember(localToCity) {
        derivedStateOf {
            val q = localToCity.trim().lowercase()
            if (q.isEmpty()) emptyList()
            else {
                val p = SampleData.allPakistanCities.filter { it.lowercase().startsWith(q) }
                val c = SampleData.allPakistanCities.filter { !it.lowercase().startsWith(q) && it.lowercase().contains(q) }
                (p + c).take(6)
            }
        }
    }

    val activeConfirmedRide = remember(uiState.allInquiries, currentUserEmail) {
        uiState.allInquiries.firstOrNull {
            it.status == "CONFIRMED" &&
                (currentUserEmail.isBlank() || it.parentEmail.equals(currentUserEmail, ignoreCase = true))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sticky High-Contrast Midnight Slate Header (stays locked while scrolling)
        Surface(
            color = FairGoSlateDeep,
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sticky_fairgo_header")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FairGoLogo(
                    markSize = 30.dp,
                    fontSize = 20.sp,
                    darkSurface = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("brand_logo_badge")
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // SOS Safety Shield placed cleanly inside the sticky header (never overlaps bottom buttons)
                    IconButton(
                        onClick = { onOpenSos(activeConfirmedRide) },
                        modifier = Modifier.testTag("header_sos_shield_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = "Emergency SOS Shield",
                            tint = if (activeConfirmedRide != null) FairGoCoralSos else Color(0xFFFCA5A5)
                        )
                    }

                    IconButton(
                        onClick = onOpenHelp,
                        modifier = Modifier.testTag("header_help_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "Help & Report Issue",
                            tint = Color.White.copy(alpha = 0.9f)
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = s.settingsTitle,
                            tint = if (isVerifiedMember) FairGoMint else Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Button(
                        onClick = onOpenRegister,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoMint,
                            contentColor = FairGoSlateDeep
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("header_add_vehicle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Vehicle",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val isWide = maxWidth >= 700.dp

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("find_ride_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

            // FairGo Interactive Map (Top Half Visual Centerpiece)
            item(key = "fairgo_map") {
                FairGoInteractiveMapCard(
                    pickupLabel = localFromCity,
                    dropLabel = localToCity,
                    nearbyCount = approvedDrivers.size.coerceAtLeast(1),
                    hasActiveRide = activeConfirmedRide != null,
                    onRecenterClick = {
                        if (NearbyLocationHelper.hasLocationPermission(context)) {
                            resolveAndToggleNearby()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    onSosClick = { onOpenSos(activeConfirmedRide) }
                )
            }

            // 1. Connected Route Bento Card (Pickup & Drop-off + Saved Places)
            item(key = "fairgo_route_bento") {
                ConnectedRouteBentoCard(
                    pickup = localFromCity,
                    dropOff = localToCity,
                    onPickupChange = { localFromCity = it },
                    onDropOffChange = { localToCity = it },
                    savedHome = "Qasimabad, Hyderabad",
                    savedWork = "Auto Bhan Road, Latifabad",
                    savedRecent = "Saddar Bazaar, Hyderabad"
                )
            }

            // 2. Pro Vehicle Selection Cards (Bike, Rickshaw, Go Mini, Go AC)
            item(key = "fairgo_vehicle_selector") {
                ProVehicleSelectorRow(
                    selectedKey = selectedVehicleKey,
                    onSelect = { opt ->
                        selectedVehicleKey = opt.key
                        fairOfferPkr = opt.suggestedFarePkr
                    }
                )
            }

            // 3. Smart Fare Offer Bento Card
            item(key = "fairgo_fare_offer") {
                SmartFareOfferCard(
                    farePkr = fairOfferPkr,
                    quickOffers = selectedVehicleOpt.quickOffers,
                    autoAcceptVerified = autoAcceptVerified,
                    onFareChange = { fairOfferPkr = it },
                    onAutoAcceptChange = { autoAcceptVerified = it },
                    onSendOffer = {
                        if (isGuestUser) {
                            onRequireGuestLogin("send a fare offer & request a ride")
                        } else {
                            showDriverOffers = true
                            skippedOfferIds = emptySet()
                            val msg = if (autoAcceptVerified) {
                                "Searching verified ${selectedVehicleOpt.label} captains — auto-accepting best match at PKR $fairOfferPkr!"
                            } else {
                                "Offer sent! ${approvedDrivers.size} FairGo captains are viewing PKR $fairOfferPkr."
                            }
                            onShowMessage(msg)
                        }
                    }
                )
            }

            // 4. Trust & Safety Promo Strip
            item(key = "fairgo_safeguard_strip") {
                FairGoSafeGuardBanner(onClick = { onOpenLegal(LegalDocType.SAFETY) })
            }

            // 5. Premium Driver Offers List (shown after sending fair offer)
            if (showDriverOffers) {
                val offerCandidates = approvedDrivers
                    .filter { it.id !in skippedOfferIds }
                    .take(4)
                if (offerCandidates.isNotEmpty()) {
                    item(key = "fairgo_offers_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Driver Offers (${offerCandidates.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = FairGoSlate
                            )
                            TextButton(onClick = { showDriverOffers = false }) {
                                Text("Hide", color = FairGoMint, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    items(offerCandidates, key = { "offer_${it.id}" }) { offerDriver ->
                        val idx = offerCandidates.indexOf(offerDriver)
                        val bidFare = (fairOfferPkr + (idx * 20)).coerceAtLeast(60)
                        val ratingPair = uiState.driverAverageRatings[offerDriver.id]
                        PremiumDriverOfferCard(
                            driver = offerDriver,
                            offeredFarePkr = bidFare,
                            rating = ratingPair?.first ?: 4.9f,
                            ratingCount = ratingPair?.second ?: 0,
                            etaMinutes = 2 + idx,
                            isBestValue = idx == 0,
                            onAccept = {
                                if (isGuestUser) {
                                    onRequireGuestLogin("accept a driver offer & book a ride")
                                } else {
                                    showDriverOffers = false
                                    onBookSeat(offerDriver)
                                }
                            },
                            onDecline = {
                                skippedOfferIds = skippedOfferIds + offerDriver.id
                            }
                        )
                    }
                }
            }

            // Launch Offer 30-Day FREE Banner (0% Commission)
            item(key = "launch_free_trial_banner") {
                Surface(
                    color = Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "🎉 ${TrialPolicy.LAUNCH_BANNER_TEXT}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            // Active Ride OTP + SOS Emergency Shield + Share Live Trip
            if (activeConfirmedRide != null) {
                item(key = "active_ride_safety_card") {
                    Surface(
                        color = Color(0xFFFEF2F2),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.5.dp, Color(0xFFDC2626)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (activeConfirmedRide.isOtpVerified) "✅ Verified Safe Ride Active" else "🔐 Active Ride — Give OTP to Driver",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (activeConfirmedRide.isOtpVerified) Color(0xFF065F46) else Color(0xFF991B1B)
                                )
                                if (activeConfirmedRide.rideOtpCode.isNotBlank()) {
                                    Surface(
                                        color = DeepBlue,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "OTP: ${activeConfirmedRide.rideOtpCode}",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Driver: ${activeConfirmedRide.driverName} • ${activeConfirmedRide.vehicleLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF374151)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenSos(activeConfirmedRide) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FairGoCoralSos),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("active_ride_sos_button")
                                ) {
                                    Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SOS Shield", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                                Button(
                                    onClick = { onShareLiveTrip(activeConfirmedRide) },
                                    colors = ButtonDefaults.buttonColors(containerColor = FairGoMint),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("share_live_trip_family_button")
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Share Trip", fontWeight = FontWeight.Bold, maxLines = 1)
                                }
                            }
                            // In-Ride Encrypted Audio Blackbox button
                            AudioBlackboxButton(
                                onClipSaved = { clip ->
                                    onShowMessage("Protected clip saved (${clip.durationSec}s). You can attach it in Safety Complaint.")
                                },
                                onStatusMessage = onShowMessage,
                                modifier = Modifier.fillMaxWidth()
                            )
                            // Over-Speeding (>70 km/h) & Unusual Stop (>3 min) Smart Alert
                            val liveSpeed = approvedDrivers
                                .firstOrNull { it.id == activeConfirmedRide.driverId }
                                ?.gpsSpeedKmh ?: simulatedSpeedKmh
                            SpeedAndRouteAlertBanner(
                                currentSpeedKmh = maxOf(liveSpeed, simulatedSpeedKmh),
                                unusualStopDetected = unusualStopAlert,
                                onSosClick = { onOpenSos(activeConfirmedRide) },
                                onDismiss = {
                                    simulatedSpeedKmh = 0f
                                    unusualStopAlert = false
                                }
                            )
                        }
                    }
                }
            }

            // Sleek Non-Intrusive Local Deals & Featured Restaurants Slider
            item(key = "sponsored_home_carousel") {
                SponsoredBannerCarousel(
                    banners = uiState.allSponsoredBanners,
                    placement = "PASSENGER_HOME",
                    onBannerView = onBannerView,
                    onBannerClick = onBannerClick
                )
            }

            // Dedicated School Pick & Drop Safety Portal Box
            item(key = "school_pick_drop_portal_card") {
                Surface(
                    onClick = {
                        onSelectVehicleType("School Van")
                        onSelectServiceMode("Monthly Pick & Drop")
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, DeepBlue.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("school_pick_drop_portal_box")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = DeepBlue,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.School, contentDescription = null, tint = Color.White)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "School Pick & Drop Safety Portal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DeepBlueDark
                            )
                            Text(
                                text = "Verified monthly vans • Live GPS tracking • Child pickup/drop photo confirmation",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF1E3A8A)
                            )
                        }
                    }
                }
            }

            // Search Bar with Fast City Autocomplete Matches & Search Button
            item(key = "search") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = localSearchQuery,
                            onValueChange = { next ->
                                if (next != localSearchQuery) {
                                    localSearchQuery = next
                                }
                            },
                            placeholder = {
                                Text(
                                    text = s.searchPlaceholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                IconButton(
                                    onClick = { handleSearchSubmit(localSearchQuery) },
                                    modifier = Modifier.testTag("search_leading_icon_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "Search rides",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            },
                            trailingIcon = {
                                if (localSearchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            localSearchQuery = ""
                                            onSearchChange("")
                                        },
                                        modifier = Modifier.testTag("clear_search_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Clear,
                                            contentDescription = "Clear search"
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.None,
                                keyboardType = KeyboardType.Text,
                                autoCorrectEnabled = false,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(
                                onSearch = { handleSearchSubmit(localSearchQuery) },
                                onDone = { handleSearchSubmit(localSearchQuery) },
                                onGo = { handleSearchSubmit(localSearchQuery) },
                                onSend = { handleSearchSubmit(localSearchQuery) }
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_rides_input")
                        )

                        Button(
                            onClick = { handleSearchSubmit(localSearchQuery) },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DeepBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .height(56.dp)
                                .testTag("search_submit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search city",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = instantCityMatches.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("instant_city_matches_panel"),
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = s.fastCityMatchLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    instantCityMatches.forEach { city ->
                                        Surface(
                                            onClick = {
                                                localSearchQuery = city
                                                onSearchChange(city)
                                                onSelectArea("All")
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("city_match_${city.lowercase().replace(" ", "_")}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.LocationOn,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = city,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Prominent Vehicle Category Filter Bar (School Vans, Hiace Shuttles, Car, Rickshaws)
            item(key = "vehicle_category_bar") {
                VehicleCategoryFilterBar(
                    selectedType = uiState.selectedVehicleType,
                    drivers = approvedDrivers,
                    onSelectCategory = onSelectVehicleType
                )
            }

            // Service Mode Filter Bar (From → To, Family Booking, Budget Rent, Pick & Drop)
            item(key = "service_mode_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ServiceModeFilter.entries.forEach { mode ->
                            val selected = uiState.selectedServiceMode.equals(mode.modeKey, ignoreCase = true)
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectServiceMode(mode.modeKey) },
                                label = { Text(mode.label, maxLines = 1) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("filter_mode_${mode.name.lowercase()}")
                            )
                        }
                    }

                    AnimatedVisibility(visible = uiState.selectedServiceMode == "Point-to-Point" || uiState.fromCityFilter.isNotBlank() || uiState.toCityFilter.isNotBlank()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = localFromCity,
                                onValueChange = { next ->
                                    if (next != localFromCity) {
                                        localFromCity = next
                                    }
                                },
                                label = { Text("From") },
                                placeholder = { Text("Kotri") },
                                trailingIcon = {
                                    if (localFromCity.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                localFromCity = ""
                                                onFromCityChange("")
                                            },
                                            modifier = Modifier.testTag("clear_from_city_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear From city"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.None,
                                    keyboardType = KeyboardType.Text,
                                    autoCorrectEnabled = false,
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = { handleSearchSubmit(localFromCity) },
                                    onDone = { handleSearchSubmit(localFromCity) },
                                    onGo = { handleSearchSubmit(localFromCity) },
                                    onSend = { handleSearchSubmit(localFromCity) }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("from_city_filter_input")
                            )
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "to",
                                tint = MaterialTheme.colorScheme.primary
                            )
                            OutlinedTextField(
                                value = localToCity,
                                onValueChange = { next ->
                                    if (next != localToCity) {
                                        localToCity = next
                                    }
                                },
                                label = { Text("To") },
                                placeholder = { Text("Hyderabad") },
                                trailingIcon = {
                                    if (localToCity.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                localToCity = ""
                                                onToCityChange("")
                                            },
                                            modifier = Modifier.testTag("clear_to_city_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Clear,
                                                contentDescription = "Clear To city"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.None,
                                    keyboardType = KeyboardType.Text,
                                    autoCorrectEnabled = false,
                                    imeAction = ImeAction.Search
                                ),
                                keyboardActions = KeyboardActions(
                                    onSearch = { handleSearchSubmit(localToCity) },
                                    onDone = { handleSearchSubmit(localToCity) },
                                    onGo = { handleSearchSubmit(localToCity) },
                                    onSend = { handleSearchSubmit(localToCity) }
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("to_city_filter_input")
                            )
                        }

                        if (fromCityMatches.isNotEmpty() || toCityMatches.isNotEmpty()) {
                            val activeSuggestions = if (fromCityMatches.isNotEmpty()) {
                                "From" to fromCityMatches
                            } else {
                                "To" to toCityMatches
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeSuggestions.first}:",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                activeSuggestions.second.forEach { city ->
                                    FilterChip(
                                        selected = false,
                                        onClick = {
                                            if (activeSuggestions.first == "From") {
                                                localFromCity = city
                                                onFromCityChange(city)
                                            } else {
                                                localToCity = city
                                                onToCityChange(city)
                                            }
                                        },
                                        label = { Text(city, maxLines = 1) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Secondary Area, Verified & AC Filters
            item(key = "filters") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Area / Route Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        areas.forEach { area ->
                            val selected = uiState.selectedArea == area
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectArea(area) },
                                label = { Text(area, maxLines = 1) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.testTag("filter_area_${area.lowercase().replace(" ", "_")}")
                            )
                        }
                    }

                    // Nearby Me + Verified Only + AC/Non-AC Filter Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = uiState.nearbyOnly,
                            onClick = {
                                if (uiState.nearbyOnly) {
                                    onToggleNearbyMe(false, null)
                                } else if (NearbyLocationHelper.hasLocationPermission(context)) {
                                    resolveAndToggleNearby()
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = "Nearby Me",
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (uiState.nearbyOnly) "Nearby Me • ON" else "Nearby Me",
                                    maxLines = 1
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = DeepBlue,
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.nearbyOnly,
                                borderColor = if (uiState.nearbyOnly) DeepBlue else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("filter_nearby_me")
                        )

                        FilterChip(
                            selected = uiState.familySafeMode,
                            onClick = { onToggleFamilySafeMode(!uiState.familySafeMode) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Family & Women Safe", maxLines = 1) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF047857),
                                selectedLabelColor = Color.White,
                                selectedLeadingIconColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.familySafeMode,
                                borderColor = if (uiState.familySafeMode) Color(0xFF047857) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("filter_family_safe_mode")
                        )

                        FilterChip(
                            selected = uiState.verifiedOnly,
                            onClick = { onToggleVerifiedOnly(!uiState.verifiedOnly) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${s.verifiedOnly} (${uiState.verifiedDriverCount})",
                                    maxLines = 1
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer,
                                selectedLeadingIconColor = Emerald,
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = uiState.verifiedOnly,
                                borderColor = if (uiState.verifiedOnly) Emerald else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.testTag("filter_verified_only")
                        )

                        AcFilter.entries.forEach { acOption ->
                            if (acOption != AcFilter.ALL) {
                                val selected = uiState.selectedAcFilter == acOption
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onSelectAcFilter(
                                            if (selected) AcFilter.ALL else acOption
                                        )
                                    },
                                    label = { Text(acOption.label, maxLines = 1) },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                        containerColor = MaterialTheme.colorScheme.surface
                                    ),
                                    modifier = Modifier.testTag("filter_ac_${acOption.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            }

            // Results Count Header
            item(key = "results_count") {
                val verifiedShown = uiState.filteredDrivers.count { it.isVerified }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "${uiState.filteredDrivers.size} ${s.ridesAvailableSuffix}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$verifiedShown verified driver${if (verifiedShown == 1) "" else "s"} in this view",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (hasActiveFilter) {
                        TextButton(
                            onClick = ::clearAllFiltersAndLocal,
                            modifier = Modifier.testTag("clear_filters_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterListOff,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.reset)
                        }
                    }
                }
            }

            // Empty State or Driver Cards (2-column on wide screens)
            if (uiState.filteredDrivers.isEmpty()) {
                item(key = "empty") {
                    EmptyRidesState(onClearFilters = ::clearAllFiltersAndLocal)
                }
            } else if (isWide) {
                val pagedDrivers = uiState.filteredDrivers.take(visibleDriverCount)
                val rows = pagedDrivers.chunked(2)
                items(rows, key = { pair -> pair.joinToString("_") { it.id.toString() } }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        pair.forEach { driver ->
                            val ratingPair = uiState.driverAverageRatings[driver.id]
                            DriverCard(
                                driver = driver,
                                averageRating = ratingPair?.first ?: 0f,
                                reviewCount = ratingPair?.second ?: 0,
                                distanceKm = uiState.driverDistancesKm[driver.id],
                                onBookSeat = {
                                    if (isGuestUser) onRequireGuestLogin("book a seat") else onBookSeat(driver)
                                },
                                onChat = { onChat(driver) },
                                onRouteMap = { onRouteMap(driver) },
                                onEmail = { onEmail(driver) },
                                onCall = { onCall(driver) },
                                onSafetyOtp = { onSafetyOtp(driver) },
                                onRateDriver = { onRateDriver(driver) },
                                onReportComplaint = { onReportComplaint(driver) },
                                onOpenGpsTracker = { onOpenGpsTracker(driver) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                if (visibleDriverCount < uiState.filteredDrivers.size) {
                    item(key = "drivers_load_more_wide") {
                        FairGoLoadMoreButton(
                            shownCount = pagedDrivers.size,
                            totalCount = uiState.filteredDrivers.size,
                            labelPrefix = "Load More Rides",
                            pageSize = 20,
                            tag = "drivers_load_more_btn",
                            onLoadMore = { visibleDriverCount += 20 }
                        )
                    }
                }
            } else {
                val pagedDrivers = uiState.filteredDrivers.take(visibleDriverCount)
                items(pagedDrivers, key = { it.id }) { driver ->
                    val ratingPair = uiState.driverAverageRatings[driver.id]
                    DriverCard(
                        driver = driver,
                        averageRating = ratingPair?.first ?: 0f,
                        reviewCount = ratingPair?.second ?: 0,
                        distanceKm = uiState.driverDistancesKm[driver.id],
                        onBookSeat = {
                            if (isGuestUser) onRequireGuestLogin("book a seat") else onBookSeat(driver)
                        },
                        onChat = { onChat(driver) },
                        onRouteMap = { onRouteMap(driver) },
                        onEmail = { onEmail(driver) },
                        onCall = { onCall(driver) },
                        onSafetyOtp = { onSafetyOtp(driver) },
                        onRateDriver = { onRateDriver(driver) },
                        onReportComplaint = { onReportComplaint(driver) },
                        onOpenGpsTracker = { onOpenGpsTracker(driver) }
                    )
                }
                if (visibleDriverCount < uiState.filteredDrivers.size) {
                    item(key = "drivers_load_more") {
                        FairGoLoadMoreButton(
                            shownCount = pagedDrivers.size,
                            totalCount = uiState.filteredDrivers.size,
                            labelPrefix = "Load More Rides",
                            pageSize = 20,
                            tag = "drivers_load_more_btn",
                            onLoadMore = { visibleDriverCount += 20 }
                        )
                    }
                }
            }

            // Parent Child-Safety Bento Box (Guardian Check-In) & Women Safety Shield (Mahfooz Safar)
            item(key = "fairgo_safety_bento_boxes") {
                val activeRide = uiState.allInquiries.firstOrNull {
                    it.status == "CONFIRMED" && it.completedFarePkr == 0 &&
                        (currentUserEmail.isBlank() || it.parentEmail.equals(currentUserEmail, ignoreCase = true))
                }
                val activeDriver = activeRide?.let { r -> uiState.allDrivers.firstOrNull { it.id == r.driverId } }
                    ?: uiState.allDrivers.firstOrNull()
                val invNo = activeRide?.invoiceNumber?.ifBlank {
                    com.example.ui.util.FairGoPrivacyUtils.invoiceNumber(activeRide.id, activeRide.createdAt)
                } ?: "FG-2026-DEMO"
                val capCode = activeRide?.captainCode?.ifBlank {
                    com.example.ui.util.FairGoPrivacyUtils.captainId(activeRide.driverId)
                } ?: activeDriver?.let { com.example.ui.util.FairGoPrivacyUtils.captainId(it.id) } ?: "FG-CAP-401"
                val paxCode = activeRide?.passengerCode?.ifBlank {
                    com.example.ui.util.FairGoPrivacyUtils.passengerToken(currentUserEmail.ifBlank { "parent" })
                } ?: com.example.ui.util.FairGoPrivacyUtils.passengerToken(currentUserEmail.ifBlank { "parent" })

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    com.example.ui.components.GuardianCheckInBentoBox(
                        activeInquiry = activeRide,
                        safetyMedia = uiState.allSafetyMedia,
                        guardianToken = parentGuardianToken,
                        linkedChildPaxId = linkedChildPaxId,
                        onSaveGuardianLink = onSaveGuardianLink,
                        onSaveSafetyMedia = onSaveSafetyMedia,
                        onUpdateMediaDecision = onUpdateMediaDecision,
                        onMaskedCallCaptain = {
                            if (activeDriver != null) onCall(activeDriver)
                        },
                        onInstantSos = onInstantSosByInvoice
                    )
                    com.example.ui.components.WomenSafetyShieldBentoBox(
                        activeInvoiceNo = invNo,
                        activeInquiryId = activeRide?.id ?: 0L,
                        activeCaptainCode = capCode,
                        activePassengerCode = paxCode,
                        guardian2Name = guardian2Name,
                        guardian2Phone = guardian2Phone,
                        autoShareEnabled = womenAutoShareEnabled,
                        audioShieldEnabled = womenAudioShieldEnabled,
                        onSaveWomenSafetySettings = onSaveWomenSafetySettings,
                        onTriggerSilentSos = { inv, inqId, cCode, pCode ->
                            onSaveSafetyMedia(
                                inv, inqId, cCode, pCode,
                                "SILENT_SOS", "", 0,
                                "Discreet Silent SOS triggered from Mahfooz Safar (Captain NOT alerted).",
                                true
                            )
                        }
                    )
                }
            }

            // Clean Home Footer with Google Play-Compliant Legal Links
            item(key = "home_footer_brand") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${s.appTitle} • Low 2% Commission • 100% Verified & Monitored",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LegalFooterLinks(onOpenDoc = onOpenLegal)
                }
            }
        }
        }
    }
}

@Composable
private fun VehicleCategoryFilterBar(
    selectedType: String,
    drivers: List<DriverEntity>,
    onSelectCategory: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("vehicle_category_filter_bar"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            VehicleCategory.entries.forEach { category ->
                val selected = selectedType.equals(category.typeKey, ignoreCase = true)
                val count = if (category == VehicleCategory.ALL) {
                    drivers.size
                } else {
                    drivers.count { it.vehicleType.equals(category.typeKey, ignoreCase = true) }
                }
                val icon = when (category) {
                    VehicleCategory.ALL -> Icons.Rounded.Apps
                    VehicleCategory.SCHOOL_VAN -> Icons.Rounded.AirportShuttle
                    VehicleCategory.HIACE -> Icons.Rounded.DirectionsBus
                    VehicleCategory.CARPOOL -> Icons.Rounded.DirectionsCar
                    VehicleCategory.RICKSHAW -> Icons.Rounded.ElectricRickshaw
                    VehicleCategory.BIKE_RIDER -> Icons.Rounded.TwoWheeler
                }
                val containerColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    animationSpec = spring(),
                    label = "category_bg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    animationSpec = spring(),
                    label = "category_fg"
                )

                Surface(
                    onClick = { onSelectCategory(category.typeKey) },
                    shape = RoundedCornerShape(12.dp),
                    color = containerColor,
                    border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = if (selected) 2.dp else 0.dp,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("filter_type_${category.typeKey.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.label,
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = category.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (selected) {
                                Color.White.copy(alpha = 0.22f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = count.toString(),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    title: String,
    subtitle: String,
    verifiedCount: Int,
    openSeatsCount: Int,
    pendingApprovalCount: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(DeepBlue)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_hyderabad),
            contentDescription = subtitle,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to DeepBlueDark.copy(alpha = 0.96f),
                            0.55f to DeepBlue.copy(alpha = 0.88f),
                            0.85f to DeepBlue.copy(alpha = 0.45f),
                            1.0f to DeepBlue.copy(alpha = 0.15f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(0.76f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                HeroStatPill(text = "$verifiedCount Verified", accent = true)
                HeroStatPill(text = "$openSeatsCount Seats Open")
                if (pendingApprovalCount > 0) {
                    HeroStatPill(text = "$pendingApprovalCount Pending")
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(text: String, accent: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (accent) Emerald else Color.White.copy(alpha = 0.18f),
        border = if (accent) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun EmptyRidesState(onClearFilters: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = "No matching rides found",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Try resetting your city, vehicle, service mode, or AC filters to view all Pakistan drivers.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onClearFilters,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("empty_clear_filters_button")
            ) {
                Text("Clear Filters")
            }
        }
    }
}
