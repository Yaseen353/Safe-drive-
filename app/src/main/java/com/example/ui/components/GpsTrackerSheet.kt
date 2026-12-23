package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.DriverEntity
import com.example.data.local.GpsPointEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.NearbyLocationHelper
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GpsTrackerSheet(
    driver: DriverEntity,
    gpsPoints: List<GpsPointEntity>,
    initialDriverControlsTab: Boolean = false,
    onStartGpsPhase: (String) -> Unit,
    onRecordGpsFix: (phase: String, lat: Double, lng: Double, speedKmh: Float, accuracyM: Float) -> Unit,
    onStopGpsAllOff: () -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(if (initialDriverControlsTab) 1 else 0) } // 0 = Parent Info, 1 = Driver GPS Control
    var pendingPhase by remember { mutableStateOf<String?>(null) }
    var isListeningGps by remember { mutableStateOf(false) }

    val isActive = driver.gpsStatus == "PICK_ACTIVE" || driver.gpsStatus == "DROP_ACTIVE"
    val activePhaseLabel = when (driver.gpsStatus) {
        "PICK_ACTIVE" -> "ON • School Pick Time"
        "DROP_ACTIVE" -> "ON • School Drop Time"
        "OFF_AFTER_DROP" -> "OFF • All Dropped Safely"
        else -> "OFF • Waiting for Pick/Drop"
    }

    val locationManager = remember {
        context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
    }

    val locationListener = remember(driver.id, driver.gpsStatus) {
        object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val activePhase = if (driver.gpsStatus == "PICK_ACTIVE" || driver.gpsStatus == "DROP_ACTIVE") {
                    driver.gpsStatus
                } else {
                    pendingPhase ?: return
                }
                val speedKmh = if (location.hasSpeed()) (location.speed * 3.6f).coerceAtLeast(0f) else 0f
                val accuracyM = if (location.hasAccuracy()) location.accuracy else 0f
                onRecordGpsFix(activePhase, location.latitude, location.longitude, speedKmh, accuracyM)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
            override fun onProviderEnabled(provider: String) = Unit
            override fun onProviderDisabled(provider: String) = Unit
        }
    }

    @SuppressLint("MissingPermission")
    fun beginHardwareUpdates(phase: String) {
        onStartGpsPhase(phase)
        if (locationManager == null) {
            onShowMessage("GPS service is unavailable on this device.")
            return
        }
        // Push an immediate last-known fix if available while fresh GPS locks
        NearbyLocationHelper.getBestLastKnownLocation(context)?.let { last ->
            onRecordGpsFix(phase, last.latitude, last.longitude, 0f, 0f)
        }
        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5_000L, 5f, locationListener, Looper.getMainLooper())
            }
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 8_000L, 10f, locationListener, Looper.getMainLooper())
            }
            isListeningGps = true
        }.onFailure {
            isListeningGps = false
            onShowMessage("Turn on phone GPS / Location to stream live coordinates.")
        }
    }

    fun stopHardwareUpdates() {
        runCatching { locationManager?.removeUpdates(locationListener) }
        isListeningGps = false
        pendingPhase = null
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val targetPhase = pendingPhase
        if (granted && targetPhase != null) {
            beginHardwareUpdates(targetPhase)
        } else {
            pendingPhase = null
            onShowMessage("Location permission is needed to turn ON live vehicle GPS tracking.")
        }
    }

    fun requestStartPhase(phase: String) {
        if (NearbyLocationHelper.hasLocationPermission(context)) {
            beginHardwareUpdates(phase)
        } else {
            pendingPhase = phase
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose { stopHardwareUpdates() }
    }

    val timeFormatter = remember { SimpleDateFormat("h:mm a", Locale.US) }
    val dateTimeFormatter = remember { SimpleDateFormat("d MMM, h:mm a", Locale.US) }
    val driverTrail = remember(gpsPoints, driver.id) {
        gpsPoints.filter { it.driverId == driver.id }.take(6)
    }

    ModalBottomSheet(
        onDismissRequest = {
            stopHardwareUpdates()
            onDismiss()
        },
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
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isActive) EmeraldContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                        contentDescription = "Vehicle GPS status",
                        tint = if (isActive) Emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${driver.vehicleType} GPS Tracker",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${driver.fullName} • ${driver.vehicleModel} (${driver.registrationNumber})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Status Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = when {
                    isActive -> EmeraldContainer.copy(alpha = 0.65f)
                    driver.gpsStatus == "OFF_AFTER_DROP" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else -> AmberContainer.copy(alpha = 0.45f)
                },
                border = BorderStroke(
                    1.2.dp,
                    when {
                        isActive -> Emerald.copy(alpha = 0.6f)
                        driver.gpsStatus == "OFF_AFTER_DROP" -> DeepBlue.copy(alpha = 0.35f)
                        else -> AmberWarning.copy(alpha = 0.45f)
                    }
                )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.GpsFixed else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (isActive) Emerald else DeepBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = activePhaseLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) OnEmeraldContainer else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "School Pick: ${driver.morningTime}  •  Drop: ${driver.afternoonTime}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (!isActive && driver.gpsAutoOffNote.isNotBlank()) {
                        Text(
                            text = driver.gpsAutoOffNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Tab Switcher: Parent Info vs Driver Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Parent View", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gps_tab_parent")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Driver GPS Control", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("gps_tab_driver")
                )
            }

            if (selectedTab == 0) {
                // Parent GPS Check View
                if (isActive && driver.gpsLat != 0.0 && driver.gpsLng != 0.0) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, Emerald.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Live Vehicle Coordinates",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = Emerald, modifier = Modifier.size(16.dp))
                                Text(
                                    text = String.format(Locale.US, "%.5f, %.5f", driver.gpsLat, driver.gpsLng),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "${driver.gpsSpeedKmh.toInt()} km/h",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                if (driver.gpsAccuracyM > 0f) {
                                    Text(
                                        text = "Accuracy ±${driver.gpsAccuracyM.toInt()}m",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (driver.gpsLastUpdatedAt > 0L) {
                                Text(
                                    text = "Last updated: ${dateTimeFormatter.format(Date(driver.gpsLastUpdatedAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Button(
                                onClick = { openLiveCoordsInMaps(context, driver) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("gps_open_maps_button")
                            ) {
                                Icon(Icons.Rounded.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Live Pin in Maps", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (driverTrail.isNotEmpty()) {
                        Text(
                            text = "Recent Trip Updates",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        driverTrail.forEach { pt ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format(Locale.US, "%.4f, %.4f", pt.latitude, pt.longitude),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${timeFormatter.format(Date(pt.recordedAt))} • ${pt.speedKmh.toInt()} km/h",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else if (isActive) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = AmberContainer.copy(alpha = 0.4f)
                    ) {
                        Text(
                            text = "GPS Tracker is ON for this trip — waiting for the phone's first real GPS satellite fix. Make sure Location/GPS is enabled on the driver's device.",
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                } else {
                    // Privacy Shield when OFF / After All Dropped
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.GpsOff, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(20.dp))
                                Text(
                                    text = "Live Location Hidden (GPS OFF)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "For driver & student privacy, live GPS tracking is ONLY visible to parents during School Pick Time (${driver.morningTime}) and Drop Time (${driver.afternoonTime}). After all students are dropped off, GPS turns OFF automatically for parents.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (driver.gpsLastOffAt > 0L) {
                                Text(
                                    text = "Last turned OFF: ${dateTimeFormatter.format(Date(driver.gpsLastOffAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = DeepBlue
                                )
                            }
                        }
                    }
                }

                // Clear 3-Step Guide: How Parents Check GPS
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Text(
                                text = "How Parents Check GPS Tracker",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "1. Open Find Ride and tap the GPS button on your child's Van, Hiace, Car, or Rickshaw.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "2. During Pick Time or Drop Time, the badge turns green (LIVE GPS) and shows live coordinates, speed, and Open Pin in Maps.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "3. After all children are dropped off, the driver taps All Off — GPS immediately stops for parents and posts a confirmation in In-App Chat.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            } else {
                // Driver Controls (Pick Time / Drop Time / All Off)
                Text(
                    text = "Control real GPS tracking for this ${driver.vehicleType}. GPS stops right away when you finish drop-off.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(
                    onClick = { requestStartPhase("PICK_ACTIVE") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (driver.gpsStatus == "PICK_ACTIVE") Emerald else MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("gps_start_pick_button")
                ) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (driver.gpsStatus == "PICK_ACTIVE") {
                            "Pick-Time GPS Active (Refresh)"
                        } else {
                            "Start School Pick-Time GPS"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { requestStartPhase("DROP_ACTIVE") },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (driver.gpsStatus == "DROP_ACTIVE") Emerald else DeepBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("gps_start_drop_button")
                ) {
                    Icon(Icons.Rounded.GpsFixed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (driver.gpsStatus == "DROP_ACTIVE") {
                            "Drop-Time GPS Active (Refresh)"
                        } else {
                            "Start School Drop-Time GPS"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = {
                        stopHardwareUpdates()
                        onStopGpsAllOff()
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, DangerRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("gps_all_off_button")
                ) {
                    Icon(Icons.Rounded.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("All Dropped — Turn OFF GPS for Parents", fontWeight = FontWeight.Bold)
                }

                if (isListeningGps) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Emerald, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Streaming real device GPS updates while this sheet stays open.",
                            style = MaterialTheme.typography.labelSmall,
                            color = Emerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Note: Uses this phone's real GPS (no fake tracking). For parents on separate phones to see live moving pins remotely, connect Firebase Firestore cloud sync anytime.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun openLiveCoordsInMaps(context: Context, driver: DriverEntity) {
    val label = Uri.encode("${driver.fullName} (${driver.vehicleType} ${driver.registrationNumber})")
    val geoUri = Uri.parse("geo:${driver.gpsLat},${driver.gpsLng}?q=${driver.gpsLat},${driver.gpsLng}($label)")
    val intent = Intent(Intent.ACTION_VIEW, geoUri)
    runCatching { context.startActivity(intent) }.onFailure {
        val webUri = Uri.parse("https://maps.google.com/?q=${driver.gpsLat},${driver.gpsLng}")
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, webUri)) }
    }
}
