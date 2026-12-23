package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.DriverEntity
import com.example.ui.theme.FairGoAmber
import com.example.ui.theme.FairGoAmberContainer
import com.example.ui.theme.FairGoBorder
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoInkMuted
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintTint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.theme.FairGoWhite
import com.example.ui.util.FairGoPrivacyUtils
import com.example.ui.util.LicensePolicy
import java.io.File

data class FairGoVehicleOption(
    val key: String,
    val label: String,
    val filterVehicleType: String,
    val etaText: String,
    val suggestedFarePkr: Int,
    val quickOffers: List<Int>,
    val icon: ImageVector
)

val fairGoVehicleOptions = listOf(
    FairGoVehicleOption("Bike", "Bike", "Bike Rider", "2 min", 140, listOf(120, 140, 170), Icons.Rounded.TwoWheeler),
    FairGoVehicleOption("Rickshaw", "Rickshaw", "Rickshaw", "3 min", 240, listOf(200, 240, 290), Icons.Rounded.ElectricRickshaw),
    FairGoVehicleOption("Go Mini", "Go Mini", "Car", "4 min", 380, listOf(340, 380, 440), Icons.Rounded.DirectionsCar),
    FairGoVehicleOption("Go AC", "Go AC", "Car", "5 min", 520, listOf(460, 520, 600), Icons.Rounded.AcUnit)
)

/**
 * Interactive styled FairGo city map with custom Mint Teal pickup pin,
 * Midnight Slate destination pin, curved route line, nearby captains, and recenter control.
 */
@Composable
fun FairGoInteractiveMapCard(
    pickupLabel: String,
    dropLabel: String,
    nearbyCount: Int,
    hasActiveRide: Boolean,
    onRecenterClick: () -> Unit,
    onSosClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Lightweight 4.5-second debounced GPS marker refresh (prevents heating & UI lag on low-end devices)
    var gpsTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(nearbyCount, hasActiveRide) {
        while (true) {
            delay(4_500L)
            gpsTick = (gpsTick + 1) % 4
        }
    }
    val pulseRadius = if (gpsTick % 2 == 0) 20f else 15f
    val pulseAlpha = if (gpsTick % 2 == 0) 0.28f else 0.16f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .shadow(elevation = 6.dp, shape = RoundedCornerShape(20.dp), ambientColor = FairGoSlate.copy(alpha = 0.10f))
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEEF3F8))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft city blocks & park patches
            drawRoundRect(
                color = Color(0xFFD9F5EE),
                topLeft = Offset(w * 0.06f, h * 0.12f),
                size = Size(w * 0.20f, h * 0.24f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFFD9F5EE),
                topLeft = Offset(w * 0.72f, h * 0.56f),
                size = Size(w * 0.22f, h * 0.30f),
                cornerRadius = CornerRadius(16f, 16f)
            )
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(w * 0.34f, h * 0.14f),
                size = Size(w * 0.26f, h * 0.18f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = Color(0xFFE2E8F0),
                topLeft = Offset(w * 0.12f, h * 0.60f),
                size = Size(w * 0.26f, h * 0.22f),
                cornerRadius = CornerRadius(10f, 10f)
            )

            // Secondary grid streets
            val gridColor = Color.White.copy(alpha = 0.72f)
            listOf(0.22f, 0.44f, 0.68f, 0.86f).forEach { y ->
                drawLine(gridColor, Offset(0f, h * y), Offset(w, h * y), strokeWidth = 4f)
            }
            listOf(0.18f, 0.42f, 0.66f, 0.84f).forEach { x ->
                drawLine(gridColor, Offset(w * x, 0f), Offset(w * x, h), strokeWidth = 4f)
            }

            // Major arterial roads
            drawLine(Color.White, Offset(0f, h * 0.54f), Offset(w, h * 0.36f), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(w * 0.30f, 0f), Offset(w * 0.56f, h), strokeWidth = 9f, cap = StrokeCap.Round)

            // Pickup & destination coordinates
            val pickup = Offset(w * 0.24f, h * 0.66f)
            val dest = Offset(w * 0.76f, h * 0.28f)

            // Curved FairGo route path
            val routePath = Path().apply {
                moveTo(pickup.x, pickup.y)
                cubicTo(w * 0.36f, h * 0.28f, w * 0.58f, h * 0.52f, dest.x, dest.y)
            }
            drawPath(
                path = routePath,
                color = FairGoSlate.copy(alpha = 0.16f),
                style = Stroke(width = 14f, cap = StrokeCap.Round)
            )
            drawPath(
                path = routePath,
                color = FairGoMint,
                style = Stroke(
                    width = 7f,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 10f), 0f)
                )
            )

            // Nearby captain dots (debounced 4.5s gentle position jitter — zero 60fps redraw spam)
            val jitter = (gpsTick - 1.5f) * 3.5f
            listOf(
                Offset(w * 0.18f + jitter, h * 0.48f),
                Offset(w * 0.48f, h * 0.62f - jitter),
                Offset(w * 0.62f + jitter * 0.7f, h * 0.34f)
            ).forEach { car ->
                drawCircle(Color.White, radius = 9f, center = car)
                drawCircle(FairGoSlate, radius = 5.5f, center = car)
            }

            // Custom Mint Teal Pickup Pin with soft pulse
            drawCircle(FairGoMint.copy(alpha = pulseAlpha), radius = pulseRadius, center = pickup)
            drawCircle(Color.White, radius = 14f, center = pickup)
            drawCircle(FairGoMint, radius = 9f, center = pickup)

            // Custom Midnight Slate Destination Pin (rounded square)
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(dest.x - 13f, dest.y - 13f),
                size = Size(26f, 26f),
                cornerRadius = CornerRadius(7f, 7f)
            )
            drawRoundRect(
                color = FairGoSlate,
                topLeft = Offset(dest.x - 8.5f, dest.y - 8.5f),
                size = Size(17f, 17f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        // Top-left live status pill
        Surface(
            color = FairGoSlate.copy(alpha = 0.92f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(FairGoMint)
                )
                Text(
                    text = "$nearbyCount nearby • 4.5s GPS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        // Floating Recenter GPS button
        Surface(
            onClick = onRecenterClick,
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .testTag("map_recenter_btn")
        ) {
            Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = "Recenter on current location",
                    tint = FairGoSlate,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Subtle route summary chip at bottom-left
        Surface(
            color = Color.White.copy(alpha = 0.95f),
            shape = RoundedCornerShape(12.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(FairGoMint))
                Text(
                    text = pickupLabel.ifBlank { "Your location" },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = FairGoSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("→", color = FairGoInkMuted, fontSize = 11.sp)
                Text(
                    text = dropLabel.ifBlank { "Destination" },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = FairGoInkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Coral Red floating SOS button strictly for active rides
        if (hasActiveRide) {
            Surface(
                onClick = onSosClick,
                shape = CircleShape,
                color = FairGoCoralSos,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .testTag("map_sos_shield_btn")
            ) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = "SOS Emergency Shield",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

/**
 * 1. Connected Route Bento Card (Pickup & Drop-off)
 * Vertical dotted line linking Mint Teal circle (Pickup) and Midnight Slate square (Destination),
 * plus "Saved Places" horizontal pill bar (Home, Work, Recent) right below.
 */
@Composable
fun ConnectedRouteBentoCard(
    pickup: String,
    dropOff: String,
    onPickupChange: (String) -> Unit,
    onDropOffChange: (String) -> Unit,
    savedHome: String,
    savedWork: String,
    savedRecent: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = FairGoWhite,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, FairGoBorder.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Vertical dotted connector column
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(FairGoMint)
                    )
                    Canvas(modifier = Modifier.width(4.dp).height(38.dp)) {
                        drawLine(
                            color = FairGoSlate.copy(alpha = 0.35f),
                            start = Offset(size.width / 2f, 2f),
                            end = Offset(size.width / 2f, size.height - 2f),
                            strokeWidth = 3f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 6f), 0f),
                            cap = StrokeCap.Round
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(FairGoSlate)
                    )
                }

                // Pickup & Drop-off stacked clean inputs
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column {
                        Text(
                            text = "PICKUP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoMint,
                            fontSize = 10.sp
                        )
                        BasicTextField(
                            value = pickup,
                            onValueChange = onPickupChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = FairGoSlate,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            decorationBox = { inner ->
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    if (pickup.isBlank()) {
                                        Text(
                                            text = "Enter pickup location",
                                            color = FairGoInkMuted,
                                            fontSize = 14.sp
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fairgo_pickup_input")
                        )
                    }

                    HorizontalDivider(color = FairGoBorder.copy(alpha = 0.8f))

                    Column {
                        Text(
                            text = "DROP-OFF",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate,
                            fontSize = 10.sp
                        )
                        BasicTextField(
                            value = dropOff,
                            onValueChange = onDropOffChange,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = FairGoSlate,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            decorationBox = { inner ->
                                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                    if (dropOff.isBlank()) {
                                        Text(
                                            text = "Where are you going?",
                                            color = FairGoInkMuted,
                                            fontSize = 14.sp
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fairgo_dropoff_input")
                        )
                    }
                }
            }

            // Saved Places horizontal pill bar (Home, Work, Recent)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SavedPlacePill(Icons.Rounded.Home, "Home") { onDropOffChange(savedHome) }
                SavedPlacePill(Icons.Rounded.Work, "Work") { onDropOffChange(savedWork) }
                SavedPlacePill(Icons.Rounded.History, "Recent") { onDropOffChange(savedRecent) }
            }
        }
    }
}

@Composable
private fun SavedPlacePill(icon: ImageVector, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = FairGoSoftGrey,
        border = BorderStroke(1.dp, FairGoBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("saved_place_${label.lowercase()}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = label, tint = FairGoSlate, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = FairGoSlate)
        }
    }
}

/**
 * 2. Pro Vehicle Selection Cards (Bike, Rickshaw, Go Mini, Go AC)
 */
@Composable
fun ProVehicleSelectorRow(
    selectedKey: String,
    onSelect: (FairGoVehicleOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        fairGoVehicleOptions.forEach { option ->
            val isSelected = option.key == selectedKey
            val bgColor by animateColorAsState(
                if (isSelected) FairGoMintTint else FairGoWhite,
                label = "vehicle_bg"
            )
            val borderColor by animateColorAsState(
                if (isSelected) FairGoMint else FairGoBorder,
                label = "vehicle_border"
            )
            Surface(
                onClick = { onSelect(option) },
                shape = RoundedCornerShape(16.dp),
                color = bgColor,
                shadowElevation = if (isSelected) 4.dp else 2.dp,
                border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .width(114.dp)
                    .testTag("vehicle_card_${option.key.lowercase().replace(" ", "_")}")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) FairGoSlate else FairGoSoftGrey),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (isSelected) FairGoMint else FairGoSlate,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) FairGoMintContainer else FairGoSoftGrey
                        ) {
                            Text(
                                text = option.etaText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) FairGoSlate else FairGoInkMuted,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoSlate,
                        maxLines = 1
                    )
                    Text(
                        text = "PKR ${option.suggestedFarePkr}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) FairGoMint else FairGoInkMuted
                    )
                }
            }
        }
    }
}

/**
 * 3. Smart Fare Offer Bento Card
 */
@Composable
fun SmartFareOfferCard(
    farePkr: Int,
    quickOffers: List<Int>,
    autoAcceptVerified: Boolean,
    onFareChange: (Int) -> Unit,
    onAutoAcceptChange: (Boolean) -> Unit,
    onSendOffer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = FairGoWhite,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, FairGoBorder.copy(alpha = 0.7f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Fair Offer (PKR)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = FairGoSlate
                )
                Surface(shape = RoundedCornerShape(999.dp), color = FairGoAmberContainer) {
                    Text(
                        text = "Best Value",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoSlate,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Tactile "-" / Large Fare / "+" row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = { onFareChange((farePkr - 20).coerceAtLeast(50)) },
                    shape = CircleShape,
                    color = FairGoSoftGrey,
                    border = BorderStroke(1.dp, FairGoBorder),
                    modifier = Modifier.testTag("fare_decrease_btn")
                ) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease offer", tint = FairGoSlate)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "PKR $farePkr",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FairGoSlate,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "0% extra surge • FairGo direct",
                        style = MaterialTheme.typography.bodySmall,
                        color = FairGoInkMuted
                    )
                }
                Surface(
                    onClick = { onFareChange(farePkr + 20) },
                    shape = CircleShape,
                    color = FairGoSoftGrey,
                    border = BorderStroke(1.dp, FairGoBorder),
                    modifier = Modifier.testTag("fare_increase_btn")
                ) {
                    Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase offer", tint = FairGoSlate)
                    }
                }
            }

            // 3 Quick-select fare chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickOffers.take(3).forEach { chipAmount ->
                    val active = chipAmount == farePkr
                    Surface(
                        onClick = { onFareChange(chipAmount) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) FairGoSlate else FairGoSoftGrey,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("fare_chip_$chipAmount")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PKR $chipAmount",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Color.White else FairGoSlate
                            )
                        }
                    }
                }
            }

            // Subtle auto-accept switch
            Surface(
                color = FairGoMintTint,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = FairGoMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Auto-accept nearest verified driver at this fare",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = FairGoSlate,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = autoAcceptVerified,
                        onCheckedChange = onAutoAcceptChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = FairGoMint
                        ),
                        modifier = Modifier.testTag("auto_accept_verified_switch")
                    )
                }
            }

            // Primary Request Ride / Send Offer button in Vibrant Mint Teal
            Button(
                onClick = onSendOffer,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FairGoMint),
                contentPadding = PaddingValues(vertical = 14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fairgo_request_ride_btn")
            ) {
                Text(
                    text = "Request Ride • Send Offer (PKR $farePkr)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}

/**
 * 4. Trust & Safety Promo Strip
 */
@Composable
fun FairGoSafeGuardBanner(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 4.dp, shape = RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(FairGoSlate, FairGoSlateDeep)
                )
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("fairgo_safeguard_banner")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(FairGoMint.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "FairGo Safe-Guard",
                    tint = FairGoMint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "FairGo Safe-Guard: Live Trip Sharing & Verified Captains",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "4-digit ride OTP • Encrypted Audio Blackbox • 1-tap SOS",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f)
                )
            }
        }
    }
}

/**
 * 5. Premium Driver Offer Floating Card
 * Top Mint Teal "CNIC & Vehicle Verified" header strip, Warm Amber star rating,
 * optional "Best Value" tag, avatar, plate badge, ETA, offered fare, full-width Accept & Decline buttons.
 */
@Composable
fun PremiumDriverOfferCard(
    driver: DriverEntity,
    offeredFarePkr: Int,
    rating: Float,
    ratingCount: Int,
    etaMinutes: Int,
    isBestValue: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = FairGoWhite,
        shadowElevation = 4.dp,
        border = BorderStroke(1.dp, if (isBestValue) FairGoMint.copy(alpha = 0.65f) else FairGoBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("driver_offer_card_${driver.id}")
    ) {
        Column {
            // Top Mint Teal header strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(FairGoMintTint)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "Verified safe captain",
                        tint = FairGoMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = LicensePolicy.shortBadgeText(driver.licenseStatus, driver.licenseGraceEndsAt),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoSlate,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isBestValue) {
                    Surface(shape = RoundedCornerShape(999.dp), color = FairGoAmber) {
                        Text(
                            text = "Best Value",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlateDeep,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val maskedFirst = FairGoPrivacyUtils.firstNameOnly(driver.fullName)
                    val capCode = FairGoPrivacyUtils.captainId(driver.id)
                    // Driver photo avatar
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(FairGoSoftGrey),
                        contentAlignment = Alignment.Center
                    ) {
                        val photoFile = driver.driverPhotoPath.takeIf { it.isNotBlank() }?.let { File(it) }
                        if (photoFile != null && photoFile.exists()) {
                            AsyncImage(
                                model = photoFile,
                                contentDescription = "$maskedFirst ($capCode)",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "$maskedFirst ($capCode)",
                                tint = FairGoSlate,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "$maskedFirst • $capCode",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Star rating",
                                tint = FairGoAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (ratingCount > 0) String.format("%.1f (%d)", rating, ratingCount) else "4.9 (New)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = FairGoSlate
                            )
                            Text("•", color = FairGoInkMuted)
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Arrival ETA",
                                tint = FairGoInkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "$etaMinutes min away",
                                style = MaterialTheme.typography.labelSmall,
                                color = FairGoInkMuted
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = FairGoSoftGrey
                        ) {
                            Text(
                                text = "${driver.vehicleModel} • ${driver.registrationNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = FairGoSlate,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "PKR $offeredFarePkr",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = FairGoSlate
                        )
                        Text(
                            text = "Fair Offer",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoMint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Full-width Accept (Mint Teal) & Decline (Soft Grey) buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        onClick = onDecline,
                        shape = RoundedCornerShape(12.dp),
                        color = FairGoSoftGrey,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("offer_decline_${driver.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Decline",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = FairGoSlate
                            )
                        }
                    }
                    Button(
                        onClick = onAccept,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = FairGoMint),
                        modifier = Modifier
                            .weight(1.6f)
                            .testTag("offer_accept_${driver.id}")
                    ) {
                        Text(
                            text = "Accept PKR $offeredFarePkr",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
