package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.CamcorderProfile
import android.os.Build
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.DynamicRange
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.DangerRed
import com.example.ui.theme.Emerald
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

private const val LIVENESS_TAG = "LivenessCapture"
private const val STEP_DURATION_MS = 3000L

private data class LivenessStep(
    val title: String,
    val instruction: String,
    val icon: ImageVector
)

private val livenessSteps = listOf(
    LivenessStep(
        title = "Shake Head",
        instruction = "Slowly shake your head Left ↔ Right",
        icon = Icons.Rounded.SwapHoriz
    ),
    LivenessStep(
        title = "Nod Head",
        instruction = "Slowly nod your head Up ↕ Down",
        icon = Icons.Rounded.SwapVert
    ),
    LivenessStep(
        title = "Blink Eyes",
        instruction = "Blink both eyes naturally 2–3 times",
        icon = Icons.Rounded.RemoveRedEye
    )
)

@Composable
fun LivenessVideoCaptureDialog(
    onDismiss: () -> Unit,
    onVideoCaptured: (videoPath: String, thumbnailPath: String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingHasStarted by remember { mutableStateOf(false) }
    var isStopping by remember { mutableStateOf(false) }
    var currentStepIndex by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var isFinalizing by remember { mutableStateOf(false) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var previewOnlyMode by remember { mutableStateOf(false) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }
    var pendingSystemVideoFile by remember { mutableStateOf<File?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            cameraError = "Camera permission is required for the live face liveness check."
        }
    }

    val systemVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { saved ->
        val target = pendingSystemVideoFile
        if (saved && target != null && target.exists() && target.length() > 0L) {
            isFinalizing = true
            scope.launch {
                val thumb = VerificationMediaStorage.extractVideoThumbnail(context, target.absolutePath).orEmpty()
                onVideoCaptured(target.absolutePath, thumb)
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun stopRecordingSafely() {
        val rec = activeRecording ?: return
        if (isStopping) return
        isStopping = true
        runCatching {
            if (recordingHasStarted) {
                rec.stop()
            } else {
                // Avoid MPEG4Writer Stop() error if the first encoded frame never started
                rec.close()
                activeRecording = null
                isRecording = false
                recordingHasStarted = false
                isStopping = false
            }
        }.onFailure {
            activeRecording = null
            isRecording = false
            recordingHasStarted = false
            isStopping = false
        }
    }

    // Drive Binance-style step guidance only after the encoder reports Start
    LaunchedEffect(recordingHasStarted) {
        if (!recordingHasStarted) return@LaunchedEffect
        currentStepIndex = 0
        elapsedSeconds = 0
        val totalSeconds = (livenessSteps.size * (STEP_DURATION_MS / 1000L)).toInt()
        for (sec in 1..totalSeconds) {
            delay(1000L)
            if (!recordingHasStarted || isStopping) return@LaunchedEffect
            elapsedSeconds = sec
            val nextStep = (sec / (STEP_DURATION_MS / 1000L).toInt())
                .coerceAtMost(livenessSteps.lastIndex)
            currentStepIndex = nextStep
        }
        stopRecordingSafely()
    }

    DisposableEffect(Unit) {
        onDispose {
            stopRecordingSafely()
        }
    }

    val targetProgress = when {
        isFinalizing -> 1f
        !recordingHasStarted -> 0f
        else -> (elapsedSeconds.toFloat() / (livenessSteps.size * 3f)).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 450),
        label = "liveness_progress"
    )
    val activeStep = livenessSteps[currentStepIndex]

    fun startRecording() {
        val capture = videoCapture ?: run {
            cameraError = "Camera is still preparing. Try System Video Camera below."
            return
        }
        if (isRecording || isFinalizing) return
        val (videoFile, _) = VerificationMediaStorage.createLivenessVideoTarget(context)
        val outputOptions = FileOutputOptions.Builder(videoFile).build()
        cameraError = null
        isRecording = true
        recordingHasStarted = false
        isStopping = false

        activeRecording = capture.output
            .prepareRecording(context, outputOptions)
            .start(ContextCompat.getMainExecutor(context)) { event ->
                when (event) {
                    is VideoRecordEvent.Start -> {
                        recordingHasStarted = true
                    }
                    is VideoRecordEvent.Finalize -> {
                        isRecording = false
                        recordingHasStarted = false
                        isStopping = false
                        activeRecording = null
                        if (event.hasError()) {
                            Log.e(LIVENESS_TAG, "Recording failed: ${event.error}")
                            VerificationMediaStorage.deleteFileIfExists(videoFile.absolutePath)
                            cameraError = "Could not record liveness video on this camera. Use System Video Camera below."
                        } else if (videoFile.exists() && videoFile.length() > 0L) {
                            isFinalizing = true
                            scope.launch {
                                val thumb = VerificationMediaStorage
                                    .extractVideoThumbnail(context, videoFile.absolutePath)
                                    .orEmpty()
                                onVideoCaptured(videoFile.absolutePath, thumb)
                            }
                        }
                    }
                    else -> Unit
                }
            }
    }

    fun launchSystemVideoFallback() {
        val (file, uri) = VerificationMediaStorage.createLivenessVideoTarget(context)
        pendingSystemVideoFile = file
        systemVideoLauncher.launch(uri)
    }

    Dialog(
        onDismissRequest = {
            if (!isRecording && !isFinalizing) onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A101D))
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live KYC Video Check",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Follow all 3 head & eye prompts like Binance KYC",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
                IconButton(
                    onClick = {
                        stopRecordingSafely()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("close_liveness_dialog")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close liveness check",
                        tint = Color.White
                    )
                }
            }

            // Center Camera Oval + Animated Ring + Live Step Prompt
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isRecording) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DangerRed.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, DangerRed)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FiberManualRecord,
                                contentDescription = "Recording",
                                tint = DangerRed,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "REC • 0:0$elapsedSeconds / 0:09",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.size(270.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasCameraPermission && cameraError == null) {
                        AndroidView(
                            factory = { ctx ->
                                val previewView = PreviewView(ctx).apply {
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                }
                                val providerFuture = ProcessCameraProvider.getInstance(ctx)
                                providerFuture.addListener({
                                    runCatching {
                                        val cameraProvider = providerFuture.get()
                                        val preview = Preview.Builder().build().also {
                                            it.setSurfaceProvider(previewView.surfaceProvider)
                                        }
                                        val useFront = cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                                        val frontSelector = if (useFront) {
                                            CameraSelector.DEFAULT_FRONT_CAMERA
                                        } else {
                                            CameraSelector.DEFAULT_BACK_CAMERA
                                        }
                                        // Pre-check hardware encoder profiles via CamcorderProfile before calling
                                        // Recorder.getVideoCapabilities() so emulators don't log E/CapabilitiesByQuality
                                        val hasEncoderProfiles = hasHardwareVideoProfiles(ctx, useFront)
                                        val supportedQualities = if (hasEncoderProfiles) {
                                            val cameraInfo = frontSelector.filter(cameraProvider.availableCameraInfos).firstOrNull()
                                            cameraInfo?.let { info ->
                                                runCatching {
                                                    Recorder.getVideoCapabilities(info)
                                                        .getSupportedQualities(DynamicRange.SDR)
                                                }.getOrDefault(emptyList())
                                            }.orEmpty()
                                        } else {
                                            emptyList()
                                        }

                                        cameraProvider.unbindAll()
                                        if (supportedQualities.isNotEmpty()) {
                                            val preferredOrder = listOf(
                                                Quality.SD,
                                                Quality.HD,
                                                Quality.LOWEST,
                                                Quality.FHD,
                                                Quality.UHD
                                            ).filter { it in supportedQualities }
                                                .ifEmpty { supportedQualities }
                                            val qualitySelector = QualitySelector.fromOrderedList(
                                                preferredOrder,
                                                FallbackStrategy.lowerQualityOrHigherThan(preferredOrder.first())
                                            )
                                            val recorder = Recorder.Builder()
                                                .setQualitySelector(qualitySelector)
                                                .setTargetVideoEncodingBitRate(850_000) // 480p low-bitrate (< 2 MB / 10s)
                                                .build()
                                            val vc = VideoCapture.withOutput(recorder)
                                            cameraProvider.bindToLifecycle(
                                                lifecycleOwner,
                                                frontSelector,
                                                preview,
                                                vc
                                            )
                                            videoCapture = vc
                                            previewOnlyMode = false
                                        } else {
                                            // Emulator or camera without EncoderProfiles: bind Preview cleanly without crashing
                                            cameraProvider.bindToLifecycle(
                                                lifecycleOwner,
                                                frontSelector,
                                                preview
                                            )
                                            videoCapture = null
                                            previewOnlyMode = true
                                        }
                                    }.onFailure { err ->
                                        Log.e(LIVENESS_TAG, "Failed to bind CameraX", err)
                                        videoCapture = null
                                        previewOnlyMode = false
                                        cameraError = "Live camera preview unavailable on this device. Use System Video Camera below."
                                    }
                                }, ContextCompat.getMainExecutor(ctx))
                                previewView
                            },
                            modifier = Modifier
                                .size(242.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF151E31))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(242.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF151E31)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Face,
                                    contentDescription = null,
                                    tint = Emerald,
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = cameraError ?: "Allow camera permission to start live video check.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.8f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Progress ring drawn dynamically around camera circle
                    Canvas(modifier = Modifier.size(268.dp)) {
                        val strokePx = 7.dp.toPx()
                        val inset = strokePx / 2f
                        val diameter = size.minDimension - strokePx
                        drawArc(
                            color = Color.White.copy(alpha = 0.22f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Emerald,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(diameter, diameter),
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                }

                // Active Instruction Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF132238),
                    border = BorderStroke(1.dp, Emerald.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Emerald.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = activeStep.icon,
                                contentDescription = activeStep.title,
                                tint = Emerald,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    isFinalizing -> "Saving liveness video…"
                                    isRecording -> "Step ${currentStepIndex + 1} of 3: ${activeStep.title}"
                                    else -> "Ready for 3-Step Face Check"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = when {
                                    isFinalizing -> "Extracting frame for Admin AI KYC verification"
                                    isRecording -> activeStep.instruction
                                    previewOnlyMode -> "Follow the 3 prompts using System Video Camera below (no in-app encoder on this device)"
                                    else -> "1. Shake head  •  2. Nod head  •  3. Blink eyes"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Step Status Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    livenessSteps.forEachIndexed { index, step ->
                        val completed = (isRecording && index < currentStepIndex) || isFinalizing
                        val active = isRecording && index == currentStepIndex
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = when {
                                completed -> Emerald.copy(alpha = 0.22f)
                                active -> Color(0xFF1A3A5C)
                                else -> Color(0xFF151E31)
                            },
                            border = BorderStroke(
                                1.dp,
                                when {
                                    completed || active -> Emerald
                                    else -> Color.White.copy(alpha = 0.14f)
                                }
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (completed) Icons.Rounded.CheckCircle else step.icon,
                                    contentDescription = step.title,
                                    tint = if (completed || active) Emerald else Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (completed || active) Color.White else Color.White.copy(alpha = 0.65f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Action Controls
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!hasCameraPermission) {
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("liveness_grant_camera_button")
                    ) {
                        Text("Allow Camera Access", fontWeight = FontWeight.Bold)
                    }
                } else if (isRecording) {
                    Button(
                        onClick = { stopRecordingSafely() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("liveness_stop_button")
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Stop & Save Video", fontWeight = FontWeight.Bold)
                    }
                } else if (!previewOnlyMode) {
                    Button(
                        onClick = { startRecording() },
                        enabled = !isFinalizing && videoCapture != null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("liveness_start_record_button")
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (videoCapture != null) "Start Recording Liveness Video" else "Preparing Camera…",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                OutlinedButton(
                    onClick = { launchSystemVideoFallback() },
                    enabled = !isRecording && !isFinalizing,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("liveness_system_camera_button")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Use System Video Camera", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

private fun hasHardwareVideoProfiles(context: Context, preferFront: Boolean): Boolean {
    val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
    val targetFacing = if (preferFront) {
        CameraCharacteristics.LENS_FACING_FRONT
    } else {
        CameraCharacteristics.LENS_FACING_BACK
    }
    val matchingId = runCatching {
        cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.LENS_FACING) == targetFacing
        } ?: cameraManager.cameraIdList.firstOrNull()
    }.getOrNull() ?: return false

    val qualityLevels = listOf(
        CamcorderProfile.QUALITY_480P,
        CamcorderProfile.QUALITY_720P,
        CamcorderProfile.QUALITY_1080P,
        CamcorderProfile.QUALITY_LOW,
        CamcorderProfile.QUALITY_HIGH
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val hasAnyAll = qualityLevels.any { quality ->
            runCatching {
                CamcorderProfile.getAll(matchingId, quality)?.videoProfiles?.isNotEmpty() == true
            }.getOrDefault(false)
        }
        if (hasAnyAll) return true
    }

    val numericId = matchingId.toIntOrNull() ?: return false
    return qualityLevels.any { quality ->
        runCatching {
            @Suppress("DEPRECATION")
            CamcorderProfile.hasProfile(numericId, quality)
        }.getOrDefault(false)
    }
}
