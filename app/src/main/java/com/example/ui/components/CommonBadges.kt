package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AirportShuttle
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import java.io.File
import com.example.data.local.InquiryStatus
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerContainer
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer

@Composable
fun VerifiedBadge(
    label: String = "Verified Driver",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Emerald,
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun PendingVerificationBadge(
    label: String = "Pending Review",
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = AmberContainer,
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = label,
                tint = AmberWarning,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = AmberWarning,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AcBadge(isAc: Boolean, modifier: Modifier = Modifier) {
    val bgColor = if (isAc) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isAc) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isAc) Icons.Rounded.AcUnit else Icons.Outlined.Air,
                contentDescription = if (isAc) "Air conditioned" else "Non air conditioned",
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isAc) "AC" else "Non-AC",
                style = MaterialTheme.typography.labelSmall,
                color = contentColor,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun SeatAvailabilityPill(availableSeats: Int, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when {
        availableSeats <= 0 -> Triple(DangerContainer, DangerRed, "Full")
        availableSeats == 1 -> Triple(AmberContainer, AmberWarning, "1 Seat Left")
        else -> Triple(EmeraldContainer, OnEmeraldContainer, "$availableSeats Seats Left")
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.EventSeat,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun InquiryStatusPill(status: String, modifier: Modifier = Modifier) {
    val (bg, fg, text) = when (status) {
        InquiryStatus.CONFIRMED.name -> Triple(EmeraldContainer, OnEmeraldContainer, "Confirmed")
        InquiryStatus.DECLINED.name -> Triple(DangerContainer, DangerRed, "Declined")
        else -> Triple(AmberContainer, AmberWarning, "Pending")
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.2f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DriverAvatar(
    name: String,
    isVerified: Boolean = false,
    photoPath: String = "",
    modifier: Modifier = Modifier
) {
    val initials = name.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "DR" }
    val photoFile = if (photoPath.isNotBlank()) File(photoPath) else null
    val hasPhoto = photoFile != null && photoFile.exists()

    Box(modifier = modifier.size(50.dp)) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(
                    if (isVerified) EmeraldContainer else MaterialTheme.colorScheme.primaryContainer
                )
                .align(Alignment.Center),
            contentAlignment = Alignment.Center
        ) {
            if (hasPhoto && photoFile != null) {
                AsyncImage(
                    model = photoFile,
                    contentDescription = "$name profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(46.dp)
                )
            } else {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isVerified) OnEmeraldContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (isVerified) {
            Surface(
                modifier = Modifier
                    .size(19.dp)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = Emerald,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified driver seal",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

fun vehicleIconFor(vehicleType: String): ImageVector {
    return when (vehicleType.lowercase()) {
        "car" -> Icons.Rounded.DirectionsCar
        "hiace" -> Icons.Rounded.DirectionsBus
        "rickshaw" -> Icons.Rounded.ElectricRickshaw
        "bike rider", "bike" -> Icons.Rounded.TwoWheeler
        else -> Icons.Rounded.AirportShuttle
    }
}

@Composable
fun ServiceModeBadge(serviceMode: String, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (serviceMode) {
        "Point-to-Point" -> Triple(Color(0xFFDBEAFE), Color(0xFF1D4ED8), "From → To")
        "Family Booking" -> Triple(Color(0xFFFCE7F3), Color(0xFFBE185D), "Family Booking")
        "For Rent" -> Triple(AmberContainer, AmberWarning, "Budget Rent")
        else -> Triple(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant, "Pick & Drop")
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun RouteFromToChip(fromCity: String, toCity: String, modifier: Modifier = Modifier) {
    if (fromCity.isBlank() && toCity.isBlank()) return
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Route,
                contentDescription = "Route",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "${fromCity.ifBlank { "Any" }} → ${toCity.ifBlank { "Anywhere" }}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
fun PlateNumberChip(plate: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
    ) {
        Text(
            text = plate.uppercase(),
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF0F172A),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun LicenseVerificationBadge(
    licenseStatus: String,
    licenseGraceEndsAt: Long,
    modifier: Modifier = Modifier
) {
    val label = com.example.ui.util.LicensePolicy.shortBadgeText(licenseStatus, licenseGraceEndsAt)
    val isPermanent = licenseStatus.equals(com.example.ui.util.LicensePolicy.STATUS_PERMANENT, ignoreCase = true)
    val bg = if (isPermanent) Color(0xFFF0FDFA) else Color(0xFFFEF3C7)
    val fg = if (isPermanent) Color(0xFF115E59) else Color(0xFF92400E)
    val borderColor = if (isPermanent) Color(0xFF00BFA6).copy(alpha = 0.45f) else Color(0xFFF59E0B).copy(alpha = 0.55f)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
fun AiPreVerifiedBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color(0xFF1E293B)
    ) {
        Text(
            text = "AI Pre-Verified",
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF00BFA6),
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

