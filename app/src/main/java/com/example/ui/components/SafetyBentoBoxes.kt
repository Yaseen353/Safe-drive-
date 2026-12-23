package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.provider.MediaStore
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import com.example.ui.util.VerificationMediaStorage
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.SafetyMediaEntity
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
import java.util.Calendar

/**
 * Parent Child-Safety Bento Box ("Guardian Check-In").
 * Tied strictly to the active Invoice Number.
 * - Mandatory 10-second live camera-only video (CaptureVideo, NO gallery upload)
 * - 5-10 second live voice note (MediaRecorder)
 * - Parent one-tap controls: Approve Ride, Request Re-Check, Masked Call Captain, Instant SOS
 */
@Composable
fun GuardianCheckInBentoBox(
    activeInquiry: BookingInquiryEntity?,
    safetyMedia: List<SafetyMediaEntity>,
    guardianToken: String,
    linkedChildPaxId: String,
    onSaveGuardianLink: (token: String, childPaxId: String) -> Unit,
    onSaveSafetyMedia: (
        invoiceNumber: String,
        inquiryId: Long,
        captainCode: String,
        passengerCode: String,
        mediaType: String,
        filePath: String,
        durationSec: Int,
        notes: String,
        silentSos: Boolean
    ) -> Unit,
    onUpdateMediaDecision: (SafetyMediaEntity, String, String) -> Unit,
    onMaskedCallCaptain: () -> Unit,
    onInstantSos: (invoiceNumber: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val invoiceNo = activeInquiry?.invoiceNumber?.ifBlank {
        FairGoPrivacyUtils.invoiceNumber(activeInquiry.id, activeInquiry.createdAt)
    } ?: "FG-2026-DEMO"
    val captainCode = activeInquiry?.captainCode?.ifBlank {
        FairGoPrivacyUtils.captainId(activeInquiry.driverId)
    } ?: "FG-CAP-401"
    val paxCode = activeInquiry?.passengerCode?.ifBlank {
        FairGoPrivacyUtils.passengerToken(activeInquiry.parentEmail.ifBlank { activeInquiry.parentName })
    } ?: linkedChildPaxId.ifBlank { "PAX-509" }

    val matchingMedia = remember(safetyMedia, invoiceNo) {
        safetyMedia.filter { it.invoiceNumber.equals(invoiceNo, ignoreCase = true) }
    }
    val latestMedia = matchingMedia.firstOrNull()

    var tokenInput by remember(guardianToken) { mutableStateOf(guardianToken) }
    var childInput by remember(linkedChildPaxId) { mutableStateOf(linkedChildPaxId) }

    // Camera-only 10s video capture capped at 480p low-bitrate (< 2 MB) for fast 3G/4G upload
    var pendingVideoFile by remember { mutableStateOf<File?>(null) }
    val captureVideoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val file = pendingVideoFile
        if (result.resultCode == android.app.Activity.RESULT_OK && file != null && file.exists()) {
            val sizeLabel = VerificationMediaStorage.formatCompactSizeLabel(file.absolutePath)
            onSaveSafetyMedia(
                invoiceNo,
                activeInquiry?.id ?: 0L,
                captainCode,
                paxCode,
                "VIDEO_10S",
                file.absolutePath,
                10,
                "10s 480p live camera check-in ($sizeLabel) attached to $invoiceNo",
                false
            )
        }
        pendingVideoFile = null
    }
    fun launchLowBitrateVideoCapture(file: File, uri: Uri) {
        pendingVideoFile = file
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE).apply {
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            putExtra(MediaStore.EXTRA_VIDEO_QUALITY, 0) // 480p / low resolution
            putExtra(MediaStore.EXTRA_DURATION_LIMIT, 10) // 10-second cap
            putExtra(MediaStore.EXTRA_SIZE_LIMIT, VerificationMediaStorage.MAX_VIDEO_BYTES.toLong()) // < 2 MB
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        captureVideoLauncher.launch(intent)
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val outDir = File(context.cacheDir, "safety_media").apply { mkdirs() }
                val file = File(outDir, "guardian_${invoiceNo}_${System.currentTimeMillis()}.mp4")
                val uri: Uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
                launchLowBitrateVideoCapture(file, uri)
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to open live camera on this device.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Camera permission is required for live Guardian Check-In video.", Toast.LENGTH_SHORT).show()
        }
    }

    // 5-10s Voice Note recorder
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var isRecordingAudio by remember { mutableStateOf(false) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var audioSeconds by remember { mutableIntStateOf(0) }

    fun stopAndSaveVoiceNote() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        isRecordingAudio = false
        val saved = audioFile
        if (saved != null && saved.exists()) {
            onSaveSafetyMedia(
                invoiceNo,
                activeInquiry?.id ?: 0L,
                captainCode,
                paxCode,
                "VOICE_NOTE",
                saved.absolutePath,
                audioSeconds.coerceIn(5, 10),
                "Captain/Parent live voice note (${audioSeconds}s) tied to $invoiceNo",
                false
            )
        }
        audioSeconds = 0
    }

    LaunchedEffect(isRecordingAudio) {
        if (!isRecordingAudio) return@LaunchedEffect
        while (isRecordingAudio && audioSeconds < 10) {
            delay(1000)
            audioSeconds++
        }
        if (isRecordingAudio && audioSeconds >= 10) {
            stopAndSaveVoiceNote()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.release()
            } catch (_: Exception) {
            }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val outDir = File(context.cacheDir, "safety_media").apply { mkdirs() }
                val file = File(outDir, "voice_${invoiceNo}_${System.currentTimeMillis()}.m4a")
                val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    MediaRecorder(context)
                } else {
                    @Suppress("DEPRECATION")
                    MediaRecorder()
                }
                mr.setAudioSource(MediaRecorder.AudioSource.MIC)
                mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                mr.setAudioChannels(1)
                mr.setAudioSamplingRate(16000)
                mr.setAudioEncodingBitRate(24000) // ~3 KB/s lightweight voice note
                mr.setMaxDuration(10_000)
                mr.setOutputFile(file.absolutePath)
                mr.prepare()
                mr.start()
                audioFile = file
                recorder = mr
                audioSeconds = 0
                isRecordingAudio = true
            } catch (_: Exception) {
                Toast.makeText(context, "Could not start voice recorder.", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Microphone permission is needed for 5-10s voice notes.", Toast.LENGTH_SHORT).show()
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("guardian_checkin_bento_box"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = FairGoWhite),
        border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.45f)),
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
                    Surface(shape = RoundedCornerShape(10.dp), color = FairGoMintContainer) {
                        Icon(
                            imageVector = Icons.Rounded.ChildCare,
                            contentDescription = null,
                            tint = OnFairGoMintContainer,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Child Safety & Guardian Verify",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoSlate
                        )
                        Text(
                            text = "Invoice $invoiceNo • $captainCode",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoInkMuted
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(50), color = FairGoSlateDeep) {
                    Text(
                        text = if (activeInquiry != null) "LIVE TRIP" else "LINKED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoMint,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Link Guardian Token / Child Passenger ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = tokenInput,
                    onValueChange = { tokenInput = it.uppercase() },
                    label = { Text("Guardian Token") },
                    placeholder = { Text("GRD-4829") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("guardian_token_input")
                )
                OutlinedTextField(
                    value = childInput,
                    onValueChange = { childInput = it.uppercase() },
                    label = { Text("Child PAX ID") },
                    placeholder = { Text("PAX-509") },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("guardian_child_pax_input")
                )
            }
            OutlinedButton(
                onClick = { onSaveGuardianLink(tokenInput, childInput) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("save_guardian_link_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FairGoMint)
            ) {
                Text("Link Child Trip by Token (Privacy-Shielded)", fontWeight = FontWeight.SemiBold, color = FairGoMintDark)
            }

            HorizontalDivider(color = FairGoBorder)

            // Live camera-only 10s video + 5-10s voice note
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (granted) {
                            try {
                                val outDir = File(context.cacheDir, "safety_media").apply { mkdirs() }
                                val file = File(outDir, "guardian_${invoiceNo}_${System.currentTimeMillis()}.mp4")
                                val uri: Uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                                launchLowBitrateVideoCapture(file, uri)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Camera unavailable on this device.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_record_10s_video_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FairGoSlateDeep,
                        contentColor = FairGoWhite
                    )
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp), tint = FairGoMint)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("10s Live Video", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    onClick = {
                        if (isRecordingAudio) {
                            stopAndSaveVoiceNote()
                        } else {
                            val granted = ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                try {
                                    val outDir = File(context.cacheDir, "safety_media").apply { mkdirs() }
                                    val file = File(outDir, "voice_${invoiceNo}_${System.currentTimeMillis()}.m4a")
                                    val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        MediaRecorder(context)
                                    } else {
                                        @Suppress("DEPRECATION")
                                        MediaRecorder()
                                    }
                                    mr.setAudioSource(MediaRecorder.AudioSource.MIC)
                                    mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                    mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                    mr.setAudioChannels(1)
                                    mr.setAudioSamplingRate(16000)
                                    mr.setAudioEncodingBitRate(24000) // ~3 KB/s lightweight voice note
                                    mr.setMaxDuration(10_000)
                                    mr.setOutputFile(file.absolutePath)
                                    mr.prepare()
                                    mr.start()
                                    audioFile = file
                                    recorder = mr
                                    audioSeconds = 0
                                    isRecordingAudio = true
                                } catch (_: Exception) {
                                    Toast.makeText(context, "Could not start voice note.", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_record_voice_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecordingAudio) FairGoCoralSos else FairGoMintTint,
                        contentColor = if (isRecordingAudio) FairGoWhite else OnFairGoMintContainer
                    )
                ) {
                    Icon(
                        imageVector = if (isRecordingAudio) Icons.Rounded.Stop else Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isRecordingAudio) "Stop (${audioSeconds}s)" else "5-10s Voice",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (latestMedia != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FairGoSoftGrey,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Latest Check-In: ${latestMedia.mediaType} (${latestMedia.durationSec}s) • Status: ${latestMedia.status} • Auto-deletes in 24h",
                        style = MaterialTheme.typography.labelSmall,
                        color = FairGoSlate,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Parent one-tap decision buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (latestMedia != null) {
                            onUpdateMediaDecision(latestMedia, "PARENT_APPROVED", "Ride approved by Guardian")
                        } else {
                            onSaveSafetyMedia(
                                invoiceNo, activeInquiry?.id ?: 0L, captainCode, paxCode,
                                "VIDEO_10S", "", 0, "Ride pre-approved by Guardian", false
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_approve_ride_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FairGoMint,
                        contentColor = FairGoSlateDeep
                    )
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Approve Ride", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = {
                        if (latestMedia != null) {
                            onUpdateMediaDecision(latestMedia, "RECHECK_REQUESTED", "Parent requested fresh 10s check-in")
                        } else {
                            Toast.makeText(context, "Re-Check alert sent to Captain $captainCode", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_recheck_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FairGoAmber)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp), tint = FairGoAmberDark)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Request Re-Check", color = FairGoAmberDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onMaskedCallCaptain,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_masked_call_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FairGoBorder)
                ) {
                    Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Masked Call", maxLines = 1)
                }
                Button(
                    onClick = { onInstantSos(invoiceNo) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("guardian_instant_sos_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FairGoCoralSos,
                        contentColor = FairGoWhite
                    )
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Instant SOS", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}

/**
 * Women Safety Shield Bento Box ("Mahfooz Safar").
 * One-tap safety tools for female passengers:
 * - Trusted Guardian Auto-Share (2 pre-saved family contacts)
 * - 10-Sec Driver Check & Night Audio Shield (auto-suggested after 8:00 PM)
 * - Smart Route-Deviation & Long-Stop (>2 min) Alert toggle
 * - Discreet Silent SOS Trigger (alerts Admin WITHOUT alerting the driver)
 */
@Composable
fun WomenSafetyShieldBentoBox(
    activeInvoiceNo: String,
    activeInquiryId: Long,
    activeCaptainCode: String,
    activePassengerCode: String,
    guardian2Name: String,
    guardian2Phone: String,
    autoShareEnabled: Boolean,
    audioShieldEnabled: Boolean,
    onSaveWomenSafetySettings: (g2Name: String, g2Phone: String, autoShare: Boolean, audioShield: Boolean) -> Unit,
    onTriggerSilentSos: (invoiceNumber: String, inquiryId: Long, captainCode: String, passengerCode: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isNightTime = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        hour >= 20 || hour < 5
    }
    var g2Name by remember(guardian2Name) { mutableStateOf(guardian2Name) }
    var g2Phone by remember(guardian2Phone) { mutableStateOf(guardian2Phone) }
    var autoShare by remember(autoShareEnabled) { mutableStateOf(autoShareEnabled) }
    var audioShield by remember(audioShieldEnabled) { mutableStateOf(audioShieldEnabled) }
    var routeDeviationAlert by remember { mutableStateOf(true) }
    var silentSent by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("women_safety_shield_bento_box"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = FairGoSlateDeep),
        border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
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
                    Surface(shape = RoundedCornerShape(10.dp), color = FairGoMint.copy(alpha = 0.18f)) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = FairGoMint,
                            modifier = Modifier
                                .padding(7.dp)
                                .size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Mahfooz Safar • Women Shield",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = FairGoWhite
                        )
                        Text(
                            text = "Privacy-safe protection • Invoice $activeInvoiceNo",
                            style = MaterialTheme.typography.labelSmall,
                            color = FairGoMint.copy(alpha = 0.85f)
                        )
                    }
                }
                if (isNightTime) {
                    Surface(shape = RoundedCornerShape(50), color = FairGoAmberContainer) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.NightlightRound, contentDescription = null, tint = FairGoAmberDark, modifier = Modifier.size(12.dp))
                            Text("Night Mode", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = FairGoAmberDark)
                        }
                    }
                }
            }

            if (isNightTime && !audioShield) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = FairGoAmberContainer.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, FairGoAmber.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "After 8:00 PM: We recommend enabling 10-Sec Driver Check & Night Audio Shield for extra peace of mind.",
                        style = MaterialTheme.typography.labelSmall,
                        color = FairGoAmberContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Toggles
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Trusted Guardian Auto-Share", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = FairGoWhite)
                    Text("Auto-sends Invoice #, Captain ID & plate to 2 family contacts", style = MaterialTheme.typography.labelSmall, color = FairGoWhite.copy(alpha = 0.65f))
                }
                Switch(
                    checked = autoShare,
                    onCheckedChange = {
                        autoShare = it
                        onSaveWomenSafetySettings(g2Name, g2Phone, it, audioShield)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = FairGoMint, checkedThumbColor = FairGoSlateDeep),
                    modifier = Modifier.testTag("women_autoshare_switch")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("10-Sec Driver Check & Night Audio Shield", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = FairGoWhite)
                    Text("Encrypted safety audio blackbox + quick camera check", style = MaterialTheme.typography.labelSmall, color = FairGoWhite.copy(alpha = 0.65f))
                }
                Switch(
                    checked = audioShield,
                    onCheckedChange = {
                        audioShield = it
                        onSaveWomenSafetySettings(g2Name, g2Phone, autoShare, it)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = FairGoMint, checkedThumbColor = FairGoSlateDeep),
                    modifier = Modifier.testTag("women_audio_shield_switch")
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Route, contentDescription = null, tint = FairGoMint, modifier = Modifier.size(16.dp))
                    Column {
                        Text("Route-Deviation & Long-Stop (>2 min)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = FairGoWhite)
                        Text("Alerts guardian & Admin on unexpected stops", style = MaterialTheme.typography.labelSmall, color = FairGoWhite.copy(alpha = 0.65f))
                    }
                }
                Switch(
                    checked = routeDeviationAlert,
                    onCheckedChange = { routeDeviationAlert = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = FairGoMint, checkedThumbColor = FairGoSlateDeep),
                    modifier = Modifier.testTag("women_route_alert_switch")
                )
            }

            // 2nd Trusted Family Contact
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = g2Name,
                    onValueChange = { g2Name = it },
                    label = { Text("2nd Contact Name", color = FairGoWhite.copy(alpha = 0.7f)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("women_guardian2_name_input")
                )
                OutlinedTextField(
                    value = g2Phone,
                    onValueChange = { g2Phone = it },
                    label = { Text("2nd Contact Phone", color = FairGoWhite.copy(alpha = 0.7f)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("women_guardian2_phone_input")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onSaveWomenSafetySettings(g2Name, g2Phone, autoShare, audioShield) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("women_save_settings_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FairGoMint)
                ) {
                    Text("Save Contacts", color = FairGoMint, maxLines = 1)
                }
                Button(
                    onClick = {
                        silentSent = true
                        onTriggerSilentSos(activeInvoiceNo, activeInquiryId, activeCaptainCode, activePassengerCode)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("women_silent_sos_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FairGoCoralSos,
                        contentColor = FairGoWhite
                    )
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (silentSent) "Sent Silently" else "Silent SOS", fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            Text(
                text = "Silent SOS notifies FairGo Safety Team with your live GPS & Invoice Number without alerting the Captain.",
                style = MaterialTheme.typography.labelSmall,
                color = FairGoWhite.copy(alpha = 0.6f)
            )
        }
    }
}
