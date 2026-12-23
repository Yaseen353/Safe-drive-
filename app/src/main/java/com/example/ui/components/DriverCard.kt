package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.GpsOff
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.DriverEntity
import com.example.ui.LocalAppStrings
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.util.ContactActions
import com.example.ui.util.FairGoPrivacyUtils
import com.example.ui.util.NearbyLocationHelper
import java.util.Locale

@Composable
fun DriverCard(
    driver: DriverEntity,
    averageRating: Float = 0f,
    reviewCount: Int = 0,
    distanceKm: Double? = null,
    onBookSeat: () -> Unit,
    onChat: () -> Unit,
    onRouteMap: () -> Unit,
    onEmail: () -> Unit,
    onCall: () -> Unit,
    onSafetyOtp: () -> Unit = {},
    onRateDriver: () -> Unit = {},
    onReportComplaint: () -> Unit = {},
    onOpenGpsTracker: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val s = LocalAppStrings.current
    val cardBorderColor = when {
        driver.isVerified -> Emerald.copy(alpha = 0.45f)
        else -> AmberWarning.copy(alpha = 0.35f)
    }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("driver_card_${driver.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(if (driver.isVerified) 1.5.dp else 1.dp, cardBorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (driver.isVerified) 2.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Driver Avatar + Name/Verified + Fee
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val maskedFirstName = FairGoPrivacyUtils.firstNameOnly(driver.fullName)
                val captainId = FairGoPrivacyUtils.captainId(driver.id)
                DriverAvatar(
                    name = maskedFirstName,
                    isVerified = driver.isVerified,
                    photoPath = driver.driverPhotoPath
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = maskedFirstName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = DeepBlue.copy(alpha = 0.08f)
                        ) {
                            Text(
                                text = captainId,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = DeepBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (driver.isVerified) {
                            VerifiedBadge(label = s.verifiedDriver, modifier = Modifier.testTag("verified_badge_${driver.id}"))
                        } else {
                            PendingVerificationBadge(label = s.pendingReview, modifier = Modifier.testTag("pending_badge_${driver.id}"))
                        }
                        if (reviewCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = AmberContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = "Driver rating",
                                        tint = Color(0xFFF59E0B),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.1f (%d)", averageRating, reviewCount),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AmberWarning
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ServiceModeBadge(serviceMode = driver.serviceMode)
                        if (distanceKm != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = NearbyLocationHelper.formatDistance(distanceKm),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                        if (!driver.hasRouteAssigned) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Emerald.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "No Route Yet",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Emerald,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(
                        text = driver.serviceFocus,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LicenseVerificationBadge(
                            licenseStatus = driver.licenseStatus,
                            licenseGraceEndsAt = driver.licenseGraceEndsAt
                        )
                        if (driver.verificationTier == com.example.ui.util.LicensePolicy.TIER_AI_PRE_VERIFIED) {
                            AiPreVerifiedBadge()
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = ContactActions.formatPkr(driver.monthlyFeePkr),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "/ ${driver.pricingUnit.ifBlank { "month" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Vehicle info bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = vehicleIconFor(driver.vehicleType),
                        contentDescription = driver.vehicleType,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driver.vehicleModel,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val typeLabel = when (driver.vehicleType) {
                                "Hiace" -> "Hiace Shuttle"
                                "Car" -> "Carpool"
                                else -> driver.vehicleType
                            }
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PlateNumberChip(plate = driver.registrationNumber)
                        }
                    }
                    AcBadge(isAc = driver.isAc)
                }
            }

            // Route & Timings details
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (driver.fromCity.isNotBlank() || driver.toCity.isNotBlank()) {
                        RouteFromToChip(fromCity = driver.fromCity, toCity = driver.toCity)
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }
                    Surface(
                        onClick = onRouteMap,
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("route_map_button_${driver.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Open driver drop-off route map",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.mapGuide,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = "Route",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = driver.routeDescription,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Timings",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${driver.morningTime} – ${driver.afternoonTime}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    SeatAvailabilityPill(availableSeats = driver.availableSeats)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Buttons: Primary Booking + In-App Chat, Email & Call Now (No WhatsApp)
            val bookingCtaLabel = when {
                driver.availableSeats <= 0 -> s.currentlyFull
                driver.serviceMode == "For Rent" -> s.rentNow
                driver.serviceMode == "Family Booking" -> s.bookFamilyRide
                driver.serviceMode == "Point-to-Point" -> s.bookTrip
                else -> s.bookSeat
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onBookSeat,
                    enabled = driver.availableSeats > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("book_seat_button_${driver.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EventAvailable,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = bookingCtaLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onChat,
                        modifier = Modifier
                            .weight(1.05f)
                            .height(48.dp)
                            .testTag("in_app_chat_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                            contentDescription = s.chat,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Encrypted",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onEmail,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("email_driver_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.secondary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Email,
                            contentDescription = s.email,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = s.email,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onCall,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("call_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = s.call,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Masked Call",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }

                // Driver & Passenger Safety Bar: In-App OTP, Behavior/Goodness Rating & Complaint
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onSafetyOtp,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("safety_otp_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        border = BorderStroke(1.dp, Emerald.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald)
                    ) {
                        Icon(Icons.Rounded.Pin, contentDescription = "In-app safety OTP", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("OTP", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onRateDriver,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rate_driver_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AmberWarning)
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = "Rate driver behavior and goodness", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Rate", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onReportComplaint,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("complaint_button_${driver.id}"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                    ) {
                        Icon(Icons.Rounded.ReportProblem, contentDescription = "Report complaint", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("Complain", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                    }
                }

                // Live GPS Tracker for Parents (Pick & Drop only; OFF after drop-off)
                val isGpsLive = driver.gpsStatus == "PICK_ACTIVE" || driver.gpsStatus == "DROP_ACTIVE"
                val gpsLabel = when (driver.gpsStatus) {
                    "PICK_ACTIVE" -> "LIVE GPS • School Pick Time (Tap to Track)"
                    "DROP_ACTIVE" -> "LIVE GPS • School Drop Time (Tap to Track)"
                    "OFF_AFTER_DROP" -> "GPS Tracker OFF • All Dropped Safely"
                    else -> "GPS Tracker • Pick & Drop Info"
                }
                OutlinedButton(
                    onClick = onOpenGpsTracker,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("gps_tracker_button_${driver.id}"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (isGpsLive) 1.5.dp else 1.dp,
                        color = if (isGpsLive) Emerald else MaterialTheme.colorScheme.outlineVariant
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (isGpsLive) Emerald.copy(alpha = 0.1f) else Color.Transparent,
                        contentColor = if (isGpsLive) Emerald else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (isGpsLive) Icons.Rounded.GpsFixed else Icons.Rounded.GpsOff,
                        contentDescription = "Open vehicle GPS tracker",
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = gpsLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isGpsLive) FontWeight.Bold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
