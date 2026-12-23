package com.example.ui.components

import android.Manifest
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.ui.theme.FairGoAmber
import com.example.ui.theme.FairGoAmberContainer
import com.example.ui.theme.FairGoCoralContainer
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintTint
import com.example.ui.theme.FairGoSlate
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.util.AudioBlackboxRecorder
import com.example.ui.util.EncryptedAudioClip
import com.example.ui.util.TrialPolicy
import kotlinx.coroutines.delay

/**
 * 1. Live Driver Identity Selfie Check (Anti-Impersonation)
 * Prompts the captain to capture a quick live selfie before going Online (and every 5 completed rides).
 */
@Composable
fun DriverSelfieCheckDialog(
    driver: DriverEntity,
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var permissionError by remember { mutableStateOf<String?>(null) }

    val takeSelfieLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            capturedBitmap = bitmap
            permissionError = null
        } else {
            permissionError = "No selfie captured. Please try again to go Online."
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            takeSelfieLauncher.launch(null)
        } else {
            permissionError = "Camera permission is required for live identity verification."
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(FairGoMintTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = "Driver identity check",
                    tint = FairGoMint,
                    modifier = Modifier.size(28.dp)
                )
            }
        },
        title = {
            Text(
                text = "Live Identity Selfie Check",
                fontWeight = FontWeight.Bold,
                color = FairGoSlate
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "For passenger safety, confirm ${driver.fullName} is driving ${driver.vehicleModel} (${driver.registrationNumber}) before going Online.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (driver.ridesSinceSelfieCheck >= TrialPolicy.SELFIE_RECHECK_EVERY_RIDES) {
                    Surface(
                        color = FairGoAmberContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Periodic check required after ${driver.ridesSinceSelfieCheck} completed rides",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = FairGoSlate,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(FairGoSoftGrey),
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = capturedBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Captured driver selfie",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "Tap to capture live selfie",
                            tint = FairGoSlate.copy(alpha = 0.55f),
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                if (permissionError != null) {
                    Text(
                        text = permissionError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = FairGoCoralSos
                    )
                }

                OutlinedButton(
                    onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, FairGoMint),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("capture_driver_selfie_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = null,
                        tint = FairGoMint,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (capturedBitmap == null) "Open Camera & Take Selfie" else "Retake Selfie",
                        color = FairGoMint,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onVerified,
                enabled = capturedBitmap != null,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FairGoMint),
                modifier = Modifier.testTag("confirm_selfie_online_btn")
            ) {
                Text("Verify & Go Online", fontWeight = FontWeight.Bold, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = FairGoSlate)
            }
        }
    )
}

/**
 * 2. In-Ride Encrypted Audio Safety Recorder ("Audio Blackbox")
 * Compact discreet pill for both Passenger and Driver during active rides.
 */
@Composable
fun AudioBlackboxButton(
    onClipSaved: (EncryptedAudioClip) -> Unit,
    onStatusMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val recorder = remember { AudioBlackboxRecorder(context) }
    var isRecording by remember { mutableStateOf(false) }
    var elapsedSec by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose {
            if (recorder.isRecording) {
                recorder.cancelRecording()
            }
        }
    }

    LaunchedEffect(isRecording) {
        if (isRecording) {
            elapsedSec = 0
            while (isRecording) {
                delay(1000L)
                elapsedSec += 1
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val started = recorder.startRecording()
            if (started) {
                isRecording = true
                onStatusMessage("Audio Blackbox ON — encrypted locally for your safety.")
            } else {
                onStatusMessage("Could not start microphone recorder on this device.")
            }
        } else {
            onStatusMessage("Microphone permission is needed for Audio Blackbox protection.")
        }
    }

    Surface(
        onClick = {
            if (isRecording) {
                isRecording = false
                val clip = recorder.stopAndEncrypt()
                if (clip != null) {
                    onClipSaved(clip)
                    onStatusMessage("Encrypted clip saved (${clip.durationSec}s • #${clip.sha256Short}). Ready to attach to complaint.")
                } else {
                    onStatusMessage("Audio clip was too short to save.")
                }
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        },
        shape = RoundedCornerShape(12.dp),
        color = if (isRecording) FairGoSlate else FairGoSoftGrey,
        border = BorderStroke(1.dp, if (isRecording) FairGoMint else Color(0xFFCBD5E1)),
        modifier = modifier.testTag("audio_blackbox_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Rounded.Shield else Icons.Rounded.Mic,
                contentDescription = if (isRecording) "Audio protection active" else "Record trip audio",
                tint = if (isRecording) FairGoMint else FairGoSlate,
                modifier = Modifier.size(18.dp)
            )
            if (isRecording) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = FairGoMint,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Protected ${elapsedSec / 60}:${"%02d".format(elapsedSec % 60)}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Icon(
                    imageVector = Icons.Rounded.StopCircle,
                    contentDescription = "Stop and encrypt recording",
                    tint = FairGoCoralSos,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Text(
                    text = "Audio Blackbox",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = FairGoSlate
                )
            }
        }
    }
}

/**
 * 3. Over-Speeding (>70 km/h) & Unusual Stop (>3 min) Smart Alert Banner
 */
@Composable
fun SpeedAndRouteAlertBanner(
    currentSpeedKmh: Float,
    unusualStopDetected: Boolean,
    onSosClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val overSpeed = currentSpeedKmh > TrialPolicy.OVER_SPEED_LIMIT_KMH
    AnimatedVisibility(visible = overSpeed || unusualStopDetected, modifier = modifier) {
        Surface(
            color = if (overSpeed) FairGoCoralContainer else FairGoAmberContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (overSpeed) FairGoCoralSos else FairGoAmber),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (overSpeed) Icons.Rounded.Speed else Icons.Rounded.Warning,
                    contentDescription = "Safety alert",
                    tint = if (overSpeed) FairGoCoralSos else FairGoSlate,
                    modifier = Modifier.size(22.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (overSpeed) {
                            "Safe Speed Alert (${currentSpeedKmh.toInt()} km/h)"
                        } else {
                            "Unusual Stop Detected — Are You Safe?"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = FairGoSlate
                    )
                    Text(
                        text = if (overSpeed) {
                            "Vehicle exceeds safe city limit (${TrialPolicy.OVER_SPEED_LIMIT_KMH} km/h)."
                        } else {
                            "Stopped mid-trip for over 3 minutes. Tap SOS if you need help."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = FairGoSlate.copy(alpha = 0.85f)
                    )
                }
                Button(
                    onClick = onSosClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = FairGoCoralSos),
                    modifier = Modifier.testTag("speed_alert_sos_btn")
                ) {
                    Text("SOS", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}

/**
 * 4. Post-Ride "Safe Arrival Check-in" Dialog
 */
@Composable
fun SafeArrivalCheckInDialog(
    inquiry: BookingInquiryEntity,
    onConfirmSafe: () -> Unit,
    onNeedHelp: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onConfirmSafe,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(FairGoMintTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Safe arrival check-in",
                    tint = FairGoMint,
                    modifier = Modifier.size(30.dp)
                )
            }
        },
        title = {
            Text(
                text = "Did you reach safely?",
                fontWeight = FontWeight.Bold,
                color = FairGoSlate
            )
        },
        text = {
            Text(
                text = "Your FairGo ride with ${inquiry.driverName} just completed. Please confirm your safe arrival so our Safe-Guard team knows you're okay.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmSafe,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = FairGoMint),
                modifier = Modifier.testTag("safe_arrival_yes_btn")
            ) {
                Text("Yes, I'm Safe", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onNeedHelp,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.5.dp, FairGoCoralSos),
                modifier = Modifier.testTag("safe_arrival_help_btn")
            ) {
                Text("Need Help", color = FairGoCoralSos, fontWeight = FontWeight.Bold)
            }
        }
    )
}
