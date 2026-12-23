package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AdminSecurityVaultInfo
import com.example.data.AppPreferences
import com.example.ui.components.AdminSecurityDialog
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.util.AiFaceMatchResult
import com.example.ui.util.EmailOtpAuthService
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun AdminLoginScreen(
    onVerifyPin: (String) -> Boolean,
    onLoginSuccess: () -> Unit,
    onBack: () -> Unit,
    vaultInfo: AdminSecurityVaultInfo = AdminSecurityVaultInfo(),
    onSaveVault: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraHint: String,
        extraAnswer: String,
        faceReferencePath: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onVerifyAnswers: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraAnswer: String
    ) -> Boolean = { _, _, _, _, _, _ -> false },
    onVerifyFaceMatch: suspend (referencePath: String, liveSelfiePath: String) -> AiFaceMatchResult = { _, _ ->
        AiFaceMatchResult(false, false, 0, "Not available")
    },
    onUpdateAdminPin: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pinInput by remember { mutableStateOf("") }
    var showPin by remember { mutableStateOf(false) }
    var passwordVerified by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showRecoveryDialog by remember { mutableStateOf(false) }
    var lockoutRemainingMs by remember(vaultInfo.lockoutRemainingMs) {
        mutableLongStateOf(vaultInfo.lockoutRemainingMs)
    }

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var liveSelfiePath by remember { mutableStateOf("") }
    var isCheckingFace by remember { mutableStateOf(false) }
    var faceMatchResult by remember { mutableStateOf<AiFaceMatchResult?>(null) }

    val requiresFace2Fa = vaultInfo.isConfigured && vaultInfo.hasFaceReference

    LaunchedEffect(lockoutRemainingMs > 0L) {
        while (lockoutRemainingMs > 0L) {
            delay(1000L)
            lockoutRemainingMs = (lockoutRemainingMs - 1000L).coerceAtLeast(0L)
        }
    }

    val isLockedOut = lockoutRemainingMs > 0L

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingCameraFile
        if (saved && file != null && file.exists() && file.length() > 0L) {
            if (liveSelfiePath.isNotBlank() && liveSelfiePath != file.absolutePath) {
                runCatching { File(liveSelfiePath).delete() }
            }
            liveSelfiePath = file.absolutePath
            faceMatchResult = null
            errorMessage = null
        }
        pendingCameraFile = null
    }

    fun launchSelfieCamera() {
        val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "admin_login_selfie")
        pendingCameraFile = file
        cameraLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSelfieCamera()
        } else {
            errorMessage = "Camera permission is required for Admin face recognition."
        }
    }

    fun cleanupLiveSelfie() {
        if (liveSelfiePath.isNotBlank()) {
            runCatching { File(liveSelfiePath).delete() }
            liveSelfiePath = ""
        }
    }

    fun verifyPasswordOnly(): Boolean {
        if (isLockedOut) {
            errorMessage = "Too many failed attempts. Try again in ${EmailOtpAuthService.formatCountdown(lockoutRemainingMs)}."
            return false
        }
        if (pinInput.isBlank()) {
            errorMessage = "Please enter the Admin Password / PIN."
            return false
        }
        if (onVerifyPin(pinInput)) {
            passwordVerified = true
            errorMessage = null
            return true
        }
        passwordVerified = false
        val attemptsLeft = (AppPreferences.MAX_ADMIN_FAILED_ATTEMPTS - vaultInfo.failedAttempts).coerceAtLeast(0)
        errorMessage = if (vaultInfo.lockoutRemainingMs > 0L) {
            "Locked for 5 minutes after too many wrong attempts."
        } else {
            "Incorrect password ($attemptsLeft tries left before 5-min lock)."
        }
        return false
    }

    fun attemptLogin() {
        if (isCheckingFace) return
        if (!passwordVerified && !verifyPasswordOnly()) return

        if (!requiresFace2Fa) {
            cleanupLiveSelfie()
            onLoginSuccess()
            return
        }

        if (liveSelfiePath.isBlank() || !File(liveSelfiePath).exists()) {
            errorMessage = "Password verified! Now take a live selfie to complete Face Recognition."
            return
        }

        scope.launch {
            isCheckingFace = true
            errorMessage = null
            try {
                val match = onVerifyFaceMatch(vaultInfo.faceReferencePath, liveSelfiePath)
                faceMatchResult = match
                if (match.matched && match.isLivePerson && match.confidenceScore >= 65) {
                    cleanupLiveSelfie()
                    onLoginSuccess()
                } else {
                    errorMessage = "Face Recognition failed (${match.confidenceScore}%). Please retake a clear live selfie."
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Face verification error. Please try again."
            } finally {
                isCheckingFace = false
            }
        }
    }

    fun openSetupWithPasswordCheck() {
        if (passwordVerified || verifyPasswordOnly()) {
            showRecoveryDialog = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        DeepBlue.copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.background,
                        Emerald.copy(alpha = 0.06f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        IconButton(
            onClick = {
                cleanupLiveSelfie()
                onBack()
            },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .testTag("admin_login_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back to Home",
                tint = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = DeepBlue,
                tonalElevation = 6.dp,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = "Admin Login",
                        tint = Color.White,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Owner Verification",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = if (requiresFace2Fa) {
                        "Password + Live Face Recognition required."
                    } else {
                        "Authorized access only."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                val chainTampered = vaultInfo.chainBlockCount > 0 && !vaultInfo.chainVerified
                val badgeColor = when {
                    chainTampered -> DangerRed
                    vaultInfo.chainVerified -> Emerald
                    else -> DeepBlue
                }
                val badgeBg = when {
                    chainTampered -> DangerRed.copy(alpha = 0.12f)
                    vaultInfo.chainVerified -> EmeraldContainer.copy(alpha = 0.8f)
                    else -> DeepBlue.copy(alpha = 0.10f)
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (chainTampered) Icons.Rounded.Warning else Icons.Rounded.VerifiedUser,
                            contentDescription = "Encryption status",
                            tint = badgeColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when {
                                chainTampered -> "Integrity Alert • ${vaultInfo.chainStatusNote}"
                                vaultInfo.chainVerified -> "AES-256 • Chain Verified • ${vaultInfo.chainBlockCount} Blocks"
                                else -> "AES-256 Keystore + PBKDF2 Protected"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = badgeColor
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Step 1: Password / PIN
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { next ->
                            if (next != pinInput) {
                                pinInput = next
                                passwordVerified = false
                                errorMessage = null
                            }
                        },
                        label = { Text("Admin Password / PIN") },
                        placeholder = { Text("Enter password") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (passwordVerified) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (passwordVerified) Emerald else DeepBlue
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { showPin = !showPin },
                                modifier = Modifier.testTag("admin_pin_visibility_toggle")
                            ) {
                                Icon(
                                    imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (showPin) "Hide password" else "Show password"
                                )
                            }
                        },
                        visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        enabled = !isLockedOut && !isCheckingFace,
                        isError = errorMessage != null || isLockedOut,
                        supportingText = {
                            val msg = if (isLockedOut) {
                                "Security lock active: retry in ${EmailOtpAuthService.formatCountdown(lockoutRemainingMs)}"
                            } else if (passwordVerified && requiresFace2Fa && errorMessage == null) {
                                "Password verified — complete live face check below."
                            } else {
                                errorMessage
                            }
                            if (!msg.isNullOrBlank()) Text(msg)
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            autoCorrectEnabled = false
                        ),
                        keyboardActions = KeyboardActions(onDone = { attemptLogin() }),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pin_input")
                    )

                    HorizontalDivider()

                    // Step 2: Live Face Recognition
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (requiresFace2Fa) {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        } else {
                            AmberContainer.copy(alpha = 0.55f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (requiresFace2Fa) {
                                MaterialTheme.colorScheme.outlineVariant
                            } else {
                                AmberWarning.copy(alpha = 0.45f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Face,
                                    contentDescription = "Face Recognition",
                                    tint = if (requiresFace2Fa) Emerald else AmberWarning,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = if (requiresFace2Fa) {
                                            "Live Face Recognition (2FA Active)"
                                        } else {
                                            "Face Recognition Not Enrolled Yet"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (requiresFace2Fa) {
                                            "Matched against your AES-256 encrypted reference face."
                                        } else {
                                            "Enter your current password above, then enroll your face & new password."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (requiresFace2Fa) {
                                if (liveSelfiePath.isNotBlank() && File(liveSelfiePath).exists()) {
                                    AsyncImage(
                                        model = File(liveSelfiePath),
                                        contentDescription = "Live selfie preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                    )
                                }
                                OutlinedButton(
                                    onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                    enabled = !isLockedOut && !isCheckingFace,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_login_face_button")
                                ) {
                                    Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (liveSelfiePath.isNotBlank()) "Retake Live Selfie" else "Take Live Selfie",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                faceMatchResult?.let { match ->
                                    val ok = match.matched && match.isLivePerson && match.confidenceScore >= 65
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (ok) EmeraldContainer else DangerRed.copy(alpha = 0.12f),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (ok) {
                                                "Face Match PASSED (${match.confidenceScore}%)"
                                            } else {
                                                "Face Match FAILED (${match.confidenceScore}%): ${match.reason}"
                                            },
                                            modifier = Modifier.padding(10.dp),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (ok) Emerald else DangerRed,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { openSetupWithPasswordCheck() },
                                    enabled = !isLockedOut,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AmberWarning),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("admin_setup_face_vault_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Security,
                                        contentDescription = null,
                                        tint = AmberWarning,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Setup Face Recognition & Password",
                                        fontWeight = FontWeight.SemiBold,
                                        color = AmberWarning
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { attemptLogin() },
                        enabled = !isLockedOut && !isCheckingFace,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DeepBlue,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("admin_login_submit_button")
                    ) {
                        if (isCheckingFace) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Verifying Live Face with AI...", fontWeight = FontWeight.Bold)
                        } else {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when {
                                    isLockedOut -> "Locked (${EmailOtpAuthService.formatCountdown(lockoutRemainingMs)})"
                                    requiresFace2Fa -> "Verify Password & Face to Unlock"
                                    else -> "Unlock Admin Panel"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (vaultInfo.isConfigured) {
                        TextButton(
                            onClick = { showRecoveryDialog = true },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(48.dp)
                                .testTag("admin_forgot_password_button")
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Forgot Password? Verify Face & Details")
                        }
                    }
                }
            }
        }
    }

    if (showRecoveryDialog) {
        AdminSecurityDialog(
            vaultInfo = vaultInfo,
            onSaveVault = onSaveVault,
            onVerifyAnswers = onVerifyAnswers,
            onVerifyFaceMatch = onVerifyFaceMatch,
            onUpdateAdminPin = { newPin ->
                onUpdateAdminPin(newPin)
                pinInput = ""
                passwordVerified = false
            },
            onDismiss = { showRecoveryDialog = false }
        )
    }
}
