package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.ContactActions

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteGuideMapSheet(
    driverName: String,
    driverEmail: String,
    initialOrigin: String,
    initialDestination: String,
    initialTripType: String,
    fareLabel: String,
    initialLandmarkNote: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var origin by remember { mutableStateOf(initialOrigin.ifBlank { "Kotri" }) }
    var destination by remember {
        mutableStateOf(
            if (initialDestination.isBlank() || initialDestination.equals("Anywhere", ignoreCase = true)) {
                "Hyderabad"
            } else {
                initialDestination
            }
        )
    }
    var selectedTripType by remember {
        mutableStateOf(initialTripType.ifBlank { "Drop Only" })
    }
    var landmarkNote by remember { mutableStateOf(initialLandmarkNote) }

    val tripTypes = listOf(
        "Drop Only",
        "Pick Only",
        "Return to Pickup Spot",
        "Pick & Drop (Both Ways)"
    )
    val includesReturn = selectedTripType.contains("Return", ignoreCase = true) ||
        selectedTripType.contains("Both Ways", ignoreCase = true) ||
        selectedTripType.contains("Round", ignoreCase = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Route guideline map",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Driver Drop-Off Map Guide",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Clear route agreement with $driverName",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_route_map_sheet")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close map guide")
                }
            }

            // Visual Map Guideline Diagram
            RouteMapDiagramCard(
                origin = origin,
                destination = destination,
                tripType = selectedTripType,
                includesReturn = includesReturn,
                fareLabel = fareLabel
            )

            // Trip Type Chips (Drop Only / Return to Pickup)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Agreed Drop-Off & Return Option",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tripTypes.forEach { option ->
                        val selected = selectedTripType == option
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTripType = option },
                            label = { Text(option, maxLines = 1) },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = if (selected) Emerald else MaterialTheme.colorScheme.outline
                            )
                        )
                    }
                }
            }

            // Editable Exact Pickup & Drop-Off Fields
            OutlinedTextField(
                value = origin,
                onValueChange = { origin = it },
                label = { Text("Exact Pickup Spot / City") },
                leadingIcon = { Icon(Icons.Rounded.MyLocation, contentDescription = null, tint = Emerald) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_guide_origin_input")
            )

            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                label = { Text("Exact Drop-Off Spot / City") },
                leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_guide_destination_input")
            )

            OutlinedTextField(
                value = landmarkNote,
                onValueChange = { landmarkNote = it },
                label = { Text("Exact Landmark / Gate Guideline (Optional)") },
                placeholder = { Text("e.g., Drop inside Gate 2 near petrol pump — no extra stop charge") },
                singleLine = false,
                maxLines = 2,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("map_guide_landmark_input")
            )

            // Dispute-Free Agreement Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = EmeraldContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, Emerald.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = Emerald,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Text(
                        text = if (includesReturn) {
                            "Clear Agreement: Driver drops at \"$destination\" AND returns passenger back to exact pickup spot \"$origin\" at agreed fare ($fareLabel). Share the map before starting to avoid any argument."
                        } else {
                            "Clear Agreement: Driver drops passenger at the exact requested spot \"$destination\" ($selectedTripType) at agreed fare ($fareLabel). Share the map before starting to avoid any argument."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OnEmeraldContainer
                    )
                }
            }

            // Real Google Maps Navigation Button
            Button(
                onClick = {
                    ContactActions.openGoogleMapsDirections(context, origin, destination)
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepBlue,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("open_google_maps_directions_button")
            ) {
                Icon(Icons.Rounded.Directions, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open Route in Google Maps",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Share Agreement via Email Button (No WhatsApp)
            OutlinedButton(
                onClick = {
                    ContactActions.sendEmailForRouteGuideline(
                        context = context,
                        driverEmail = driverEmail,
                        driverName = driverName,
                        origin = origin,
                        destination = destination,
                        tripType = selectedTripType,
                        fareLabel = fareLabel,
                        landmarkNote = landmarkNote
                    )
                },
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.2.dp, DeepBlue),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("share_route_guideline_email_button")
            ) {
                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Email Route Guide to Driver",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun RouteMapDiagramCard(
    origin: String,
    destination: String,
    tripType: String,
    includesReturn: Boolean,
    fareLabel: String
) {
    val gridColor = Color(0xFFCBD5E1).copy(alpha = 0.45f)
    val mapBg = Color(0xFFEFF6FF)
    val dropRed = Color(0xFFDC2626)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(178.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(mapBg)
    ) {
        // Stylized road-grid map canvas with exact pickup, drop-off & return path
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle city street grid lines
            for (i in 1..7) {
                val x = w * (i / 8f)
                drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1.5f)
            }
            for (j in 1..4) {
                val y = h * (j / 5f)
                drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1.5f)
            }

            // Secondary roads
            drawLine(Color.White, Offset(0f, h * 0.25f), Offset(w, h * 0.72f), strokeWidth = 12f)
            drawLine(Color.White, Offset(w * 0.18f, 0f), Offset(w * 0.86f, h), strokeWidth = 10f)

            val start = Offset(w * 0.16f, h * 0.62f)
            val end = Offset(w * 0.84f, h * 0.38f)

            // Main agreed route path (curved highway line)
            val routePath = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(w * 0.38f, h * 0.18f, w * 0.62f, h * 0.78f, end.x, end.y)
            }
            drawPath(
                path = routePath,
                color = DeepBlue,
                style = Stroke(width = 9f, cap = StrokeCap.Round)
            )

            // Optional Return-to-Pickup dashed curve
            if (includesReturn) {
                val returnPath = Path().apply {
                    moveTo(end.x, end.y)
                    cubicTo(w * 0.72f, h * 0.10f, w * 0.32f, h * 0.10f, start.x, start.y)
                }
                drawPath(
                    path = returnPath,
                    color = Emerald,
                    style = Stroke(
                        width = 6f,
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                    )
                )
            }

            // Pickup Pin (Green)
            drawCircle(color = Emerald.copy(alpha = 0.22f), radius = 24f, center = start)
            drawCircle(color = Color.White, radius = 13f, center = start)
            drawCircle(color = Emerald, radius = 9f, center = start)

            // Exact Drop-Off Pin (Red)
            drawCircle(color = dropRed.copy(alpha = 0.22f), radius = 24f, center = end)
            drawCircle(color = Color.White, radius = 13f, center = end)
            drawCircle(color = dropRed, radius = 9f, center = end)
        }

        // Top badges (Trip type + Fare)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = if (includesReturn) Emerald else DeepBlue
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (includesReturn) {
                        Icon(
                            imageVector = Icons.Rounded.Repeat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = tripType,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = fareLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = DeepBlue,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Bottom Pin Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, Emerald.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(
                        text = "PICKUP",
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = origin,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color.White.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, dropRed.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "EXACT DROP",
                        style = MaterialTheme.typography.labelSmall,
                        color = dropRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = destination,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
