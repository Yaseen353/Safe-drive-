package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsBike
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.local.DriverEntity
import com.example.data.local.FoodOrderEntity
import com.example.ui.theme.FairGoAmber
import com.example.ui.theme.FairGoAmberContainer
import com.example.ui.theme.FairGoAmberDark
import com.example.ui.theme.FairGoBorder
import com.example.ui.theme.FairGoCoralContainer
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoInkMuted
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintDark
import com.example.ui.theme.FairGoMintTint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.theme.FairGoWhite
import com.example.ui.theme.OnFairGoMintContainer
import com.example.ui.util.FairGoPrivacyUtils
import kotlinx.coroutines.delay
import java.io.File
import java.util.Locale

/**
 * In-App Masked Relay Call Dialog.
 * Strictly replaces direct phone dialing so Passenger, Parent, and Restaurant views NEVER
 * reveal a Captain's personal phone number, CNIC, home address, or full legal name.
 * Automatically expires 15 minutes after trip completion.
 */
@Composable
fun InAppMaskedCallDialog(
    driver: DriverEntity,
    invoiceNumber: String,
    tripStatus: String = "CONFIRMED",
    completedAtMs: Long = 0L,
    onDismiss: () -> Unit
) {
    val firstName = remember(driver.fullName) { FairGoPrivacyUtils.firstNameOnly(driver.fullName) }
    val captainId = remember(driver.id) { FairGoPrivacyUtils.captainId(driver.id) }
    val isActive = FairGoPrivacyUtils.isMaskedCommActive(tripStatus, completedAtMs)
    val remainingMins = remember(completedAtMs, tripStatus) {
        if (tripStatus.equals("COMPLETED", ignoreCase = true) && completedAtMs > 0L) {
            FairGoPrivacyUtils.remainingMaskedCommMinutes(completedAtMs)
        } else {
            -1
        }
    }

    var callConnected by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(false) }

    LaunchedEffect(isActive) {
        if (!isActive) return@LaunchedEffect
        delay(1200)
        callConnected = true
        while (true) {
            delay(1000)
            elapsedSeconds++
        }
    }

    val photoBitmap = remember(driver.driverPhotoPath) {
        if (driver.driverPhotoPath.isNotBlank() && File(driver.driverPhotoPath).exists()) {
            BitmapFactory.decodeFile(driver.driverPhotoPath)?.asImageBitmap()
        } else {
            null
        }
    }

    val timerText = remember(elapsedSeconds) {
        String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("in_app_masked_call_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = FairGoSlateDeep,
            tonalElevation = 10.dp,
            border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isActive) FairGoMint.copy(alpha = 0.16f) else FairGoCoralSos.copy(alpha = 0.2f),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) FairGoMint.copy(alpha = 0.6f) else FairGoCoralSos.copy(alpha = 0.6f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (isActive) Icons.Rounded.Security else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isActive) FairGoMint else FairGoCoralSos,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isActive) "PRIVACY-MASKED RELAY" else "RELAY EXPIRED (15 MIN)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) FairGoMint else FairGoCoralSos
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(FairGoSlate),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap,
                            contentDescription = "Verified Captain photo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Verified Captain",
                            tint = FairGoMint,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = firstName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoWhite
                    )
                    Text(
                        text = "$captainId • ${driver.vehicleModel} (${driver.registrationNumber})",
                        style = MaterialTheme.typography.bodySmall,
                        color = FairGoMint.copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                    if (invoiceNumber.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Invoice: $invoiceNumber",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                    }
                }

                if (!isActive) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = FairGoCoralSos.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "For privacy, In-App Masked Call automatically closed 15 minutes after trip completion. Contact FairGo Admin Support if you left an item behind.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(14.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("masked_call_close_expired_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoMint,
                            contentColor = FairGoSlateDeep
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Close", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = if (callConnected) "Connected (Encrypted) • $timerText" else "Connecting via FairGo Masked Relay…",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (callConnected) FairGoMint else Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = if (remainingMins >= 0) {
                            "Relay expires automatically in $remainingMins min"
                        } else {
                            "Personal phone, CNIC & address stay completely hidden"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.65f),
                        textAlign = TextAlign.Center
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isMuted) FairGoMint else FairGoSlate,
                            modifier = Modifier.size(56.dp)
                        ) {
                            IconButton(
                                onClick = { isMuted = !isMuted },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("masked_call_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                                    contentDescription = if (isMuted) "Unmute" else "Mute",
                                    tint = if (isMuted) FairGoSlateDeep else FairGoWhite
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = FairGoCoralSos,
                            modifier = Modifier.size(64.dp)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("masked_call_end_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CallEnd,
                                    contentDescription = "End Masked Call",
                                    tint = FairGoWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (isSpeaker) FairGoMint else FairGoSlate,
                            modifier = Modifier.size(56.dp)
                        ) {
                            IconButton(
                                onClick = { isSpeaker = !isSpeaker },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("masked_call_speaker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VolumeUp,
                                    contentDescription = "Toggle Speaker",
                                    tint = if (isSpeaker) FairGoSlateDeep else FairGoWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Food Pickup Privacy Card for Restaurant Owner View.
 * Shows ONLY: Order Pickup Token (#FD-882), Invoice No, Captain Photo, First Name, Captain ID,
 * Bike/Car Plate Number, live arrival ETA, prep timer, and "Verify & Handover Order" PIN button.
 * STRICTLY HIDES: customer phone, captain personal mobile, home address, and CNIC.
 */
@Composable
fun FoodPickupPrivacyCard(
    order: FoodOrderEntity,
    onOpenHandoverPin: (FoodOrderEntity) -> Unit,
    onOpenMaskedCall: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val invoiceNo = order.invoiceNumber.ifBlank {
        FairGoPrivacyUtils.invoiceNumber(order.id, order.createdAt, isFood = true)
    }
    val pickupToken = order.pickupToken.ifBlank { FairGoPrivacyUtils.orderPickupToken(order.id) }
    val restaurantCode = order.restaurantCode.ifBlank { FairGoPrivacyUtils.restaurantCode(order.hotelId) }
    val capCode = order.captainCode.ifBlank {
        if (order.captainId > 0L) FairGoPrivacyUtils.captainId(order.captainId) else "ASSIGNING"
    }
    val capFirst = order.captainFirstName.ifBlank { "Captain" }
    val capPlate = order.captainPlate.ifBlank { "Plate pending" }
    val photoBitmap = remember(order.captainPhotoPath) {
        if (order.captainPhotoPath.isNotBlank() && File(order.captainPhotoPath).exists()) {
            BitmapFactory.decodeFile(order.captainPhotoPath)?.asImageBitmap()
        } else {
            null
        }
    }

    val isDone = order.handoverVerified || order.status.equals("COMPLETED", ignoreCase = true)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("food_pickup_privacy_card_${order.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = FairGoWhite),
        border = BorderStroke(1.dp, if (isDone) FairGoMint.copy(alpha = 0.65f) else FairGoBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = FairGoSlateDeep
                    ) {
                        Text(
                            text = pickupToken,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = FairGoMint,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Invoice $invoiceNo",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate
                        )
                        Text(
                            text = "$restaurantCode • ${order.status}",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoInkMuted
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isDone) FairGoMintContainer else FairGoAmberContainer
                ) {
                    Text(
                        text = if (isDone) "HANDED OVER" else "PKR ${order.totalAmountPkr}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) OnFairGoMintContainer else FairGoAmberDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Order items summary (NO customer phone or full address leaked)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = FairGoSoftGrey,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = order.itemsSummary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = FairGoSlate,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Customer & Captain phone/CNIC hidden by FairGo Privacy Shield",
                        style = MaterialTheme.typography.labelSmall,
                        color = FairGoInkMuted
                    )
                }
            }

            // Masked Captain pickup identity row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = FairGoMintTint,
                border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(FairGoSlateDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        if (photoBitmap != null) {
                            Image(
                                bitmap = photoBitmap,
                                contentDescription = "Captain photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.DirectionsBike,
                                contentDescription = null,
                                tint = FairGoMint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$capFirst • $capCode",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate
                        )
                        Text(
                            text = "Plate: $capPlate",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnFairGoMintContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = FairGoMintDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "ETA ${order.etaMinutes}m",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = FairGoMintDark
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = FairGoAmberDark,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Prep ${order.prepMinutes}m",
                                style = MaterialTheme.typography.labelSmall,
                                color = FairGoAmberDark
                            )
                        }
                    }
                }
            }

            if (isDone) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = FairGoMintDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "PIN Handover Verified • Sealed in 6-Month Accounting Vault",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = FairGoMintDark
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenMaskedCall != null) {
                        OutlinedButton(
                            onClick = onOpenMaskedCall,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("restaurant_masked_call_button_${order.id}"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, FairGoBorder)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Relay", maxLines = 1)
                        }
                    }
                    Button(
                        onClick = { onOpenHandoverPin(order) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("verify_handover_order_button_${order.id}"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoMint,
                            contentColor = FairGoSlateDeep
                        )
                    ) {
                        Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Verify & Handover Order", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * 4-Digit Handover PIN Dialog for Restaurant Owner.
 * Confirms pickup securely with the Captain without sharing phone numbers or CNIC.
 */
@Composable
fun RestaurantHandoverPinDialog(
    order: FoodOrderEntity,
    onDismiss: () -> Unit,
    onConfirmPin: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    val pickupToken = order.pickupToken.ifBlank { FairGoPrivacyUtils.orderPickupToken(order.id) }
    val invoiceNo = order.invoiceNumber.ifBlank {
        FairGoPrivacyUtils.invoiceNumber(order.id, order.createdAt, isFood = true)
    }
    val expectedHint = order.handoverPin.ifBlank { FairGoPrivacyUtils.fallbackHandoverPin(order.id) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = FairGoWhite,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("restaurant_handover_pin_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(shape = CircleShape, color = FairGoMintContainer) {
                        Icon(
                            imageVector = Icons.Rounded.Key,
                            contentDescription = null,
                            tint = OnFairGoMintContainer,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Verify & Handover $pickupToken",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate
                        )
                        Text(
                            text = "Invoice $invoiceNo • ${order.captainFirstName.ifBlank { "Captain" }} (${order.captainCode.ifBlank { "CAP" }})",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoInkMuted
                        )
                    }
                }

                HorizontalDivider(color = FairGoBorder)

                Text(
                    text = "Ask the arriving FairGo Captain for their 4-digit pickup PIN to verify handover without exchanging personal contact details.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FairGoSlate
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = FairGoAmberContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Dispatch Security PIN (demo reference): $expectedHint",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = FairGoAmberDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) pinInput = it },
                    label = { Text("4-Digit Pickup PIN") },
                    placeholder = { Text("e.g., 4829") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("handover_pin_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirmPin(pinInput) },
                        enabled = pinInput.length == 4,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("confirm_handover_pin_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoMint,
                            contentColor = FairGoSlateDeep
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Confirm Handover", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
