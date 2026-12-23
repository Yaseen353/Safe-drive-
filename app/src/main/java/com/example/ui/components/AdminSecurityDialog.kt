package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.AdminSecurityVaultInfo
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.util.AiFaceMatchResult
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.io.File

/**
 * Dialog for:
 *  - First-time Admin Personal Security Vault Setup (Face Reference + DOB + Grandfather death date +
 *    Mother's death date/month/year in your own style + optional extra question + new Admin password)
 *  - Password Change / Recovery (strictly requires ALL personal answers + live AI Face Match
 *    against the saved Admin reference face photo!)
 */
@Composable
fun AdminSecurityDialog(
    vaultInfo: AdminSecurityVaultInfo,
    onSaveVault: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraHint: String,
        extraAnswer: String,
        faceReferencePath: String
    ) -> Unit,
    onVerifyAnswers: (
        dob: String,
        grandfatherDeathDate: String,
        motherDeathMonth: String,
        motherDeathDate: String,
        motherDeathYear: String,
        extraAnswer: String
    ) -> Boolean,
    onVerifyFaceMatch: suspend (referencePath: String, liveSelfiePath: String) -> AiFaceMatchResult,
    onUpdateAdminPin: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isSetupMode = !vaultInfo.isConfigured

    var dob by remember { mutableStateOf("") }
    var grandfatherDeathDate by remember { mutableStateOf("") }
    var motherDeathMonth by remember { mutableStateOf("") }
    var motherDeathDate by remember { mutableStateOf("") }
    var motherDeathYear by remember { mutableStateOf("") }
    var extraHint by remember { mutableStateOf(vaultInfo.securityNoteHint) }
    var extraAnswer by remember { mutableStateOf("") }
    var facePath by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var isCheckingFace by remember { mutableStateOf(false) }
    var faceMatchResult by remember { mutableStateOf<AiFaceMatchResult?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var statusSuccess by remember { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "admin_face_ref")
                if (saved != null) {
                    facePath = saved
                    faceMatchResult = null
                    statusError = null
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingCameraFile
        if (saved && file != null && file.exists() && file.length() > 0L) {
            facePath = file.absolutePath
            faceMatchResult = null
            statusError = null
        }
        pendingCameraFile = null
    }

    fun openCamera() {
        val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "admin_face")
        pendingCameraFile = file
        cameraLauncher.launch(uri)
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openCamera()
        } else {
            statusError = "Camera permission is required for live face recognition verification."
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = "Admin Security Verification",
                            tint = DeepBlue
                        )
                        Column {
                            Text(
                                text = if (isSetupMode) "Setup Admin Security Vault" else "Verify Identity & Change Password",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isSetupMode) {
                                    "Save your personal facts & face photo to protect future password changes"
                                } else {
                                    "Pass ALL personal answers + live AI face match to change Admin password"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close security dialog")
                    }
                }

                HorizontalDivider()

                // Encrypted Vault & Blockchain-Style Hash-Chain Status
                val chainTampered = vaultInfo.chainBlockCount > 0 && !vaultInfo.chainVerified
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        chainTampered -> DangerRed.copy(alpha = 0.12f)
                        vaultInfo.chainVerified -> EmeraldContainer.copy(alpha = 0.72f)
                        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when {
                            chainTampered -> DangerRed.copy(alpha = 0.45f)
                            vaultInfo.chainVerified -> Emerald.copy(alpha = 0.45f)
                            else -> DeepBlue.copy(alpha = 0.28f)
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = if (chainTampered) {
                                "Tamper Alert — Hash Chain Broken"
                            } else {
                                "AES-256 Keystore • PBKDF2-SHA256 • Sealed Ledger"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                chainTampered -> DangerRed
                                vaultInfo.chainVerified -> Emerald
                                else -> DeepBlue
                            }
                        )
                        Text(
                            text = if (vaultInfo.chainVerified) {
                                "${vaultInfo.chainBlockCount} linked blocks • Tip ${vaultInfo.chainTipHashShort} • Face: ${if (vaultInfo.isFaceEncrypted) "Encrypted (.enc)" else "Legacy"}"
                            } else {
                                vaultInfo.chainStatusNote
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 1. Personal Details Section (type in your own style — no fixed calendar required)
                OutlinedTextField(
                    value = dob,
                    onValueChange = { if (it != dob) { dob = it; statusError = null } },
                    label = { Text("Your Date of Birth") },
                    placeholder = { Text("Type in your own style") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sec_dob_input")
                )

                OutlinedTextField(
                    value = grandfatherDeathDate,
                    onValueChange = { if (it != grandfatherDeathDate) { grandfatherDeathDate = it; statusError = null } },
                    label = { Text("Grandfather's Death Date") },
                    placeholder = { Text("Type date in your own style") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sec_grandfather_death_input")
                )

                Text(
                    text = "Mother's Passing Details (Type Your Own Style)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                OutlinedTextField(
                    value = motherDeathMonth,
                    onValueChange = { if (it != motherDeathMonth) { motherDeathMonth = it; statusError = null } },
                    label = { Text("Month") },
                    placeholder = { Text("Type month in your own style") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sec_mother_month_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = motherDeathDate,
                        onValueChange = { if (it != motherDeathDate) { motherDeathDate = it; statusError = null } },
                        label = { Text("Date / Day") },
                        placeholder = { Text("Your style") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("sec_mother_date_input")
                    )
                    OutlinedTextField(
                        value = motherDeathYear,
                        onValueChange = { if (it != motherDeathYear) { motherDeathYear = it; statusError = null } },
                        label = { Text("Year") },
                        placeholder = { Text("Your style") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("sec_mother_year_input")
                    )
                }

                if (isSetupMode) {
                    OutlinedTextField(
                        value = extraHint,
                        onValueChange = { if (it != extraHint) extraHint = it },
                        label = { Text("Optional Extra Secret Question (optional)") },
                        placeholder = { Text("e.g. Childhood city or secret phrase") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sec_extra_hint_input")
                    )
                    if (extraHint.isNotBlank()) {
                        OutlinedTextField(
                            value = extraAnswer,
                            onValueChange = { if (it != extraAnswer) extraAnswer = it },
                            label = { Text("Answer to Extra Secret Question") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("sec_extra_answer_input")
                        )
                    }
                } else if (vaultInfo.securityNoteHint.isNotBlank()) {
                    OutlinedTextField(
                        value = extraAnswer,
                        onValueChange = { if (it != extraAnswer) { extraAnswer = it; statusError = null } },
                        label = { Text(vaultInfo.securityNoteHint) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, autoCorrectEnabled = false),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sec_extra_answer_verify_input")
                    )
                }

                // 2. Face Recognition Photo Section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Face, contentDescription = null, tint = DeepBlue)
                            Text(
                                text = if (isSetupMode) {
                                    "Save Admin Reference Face Photo"
                                } else {
                                    "Live Face Recognition Check"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (!isSetupMode && vaultInfo.hasFaceReference) {
                            Text(
                                text = if (vaultInfo.isFaceEncrypted) {
                                    "Saved reference face is AES-256 encrypted & SHA-256 sealed. Take a live selfie to match."
                                } else {
                                    "Saved reference face found. Take a live selfie to match."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (facePath.isNotBlank() && File(facePath).exists()) {
                            AsyncImage(
                                model = File(facePath),
                                contentDescription = "Admin face photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(150.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("sec_face_camera_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isSetupMode) "Take Selfie" else "Live Selfie", maxLines = 1)
                            }
                            if (isSetupMode) {
                                OutlinedButton(
                                    onClick = {
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("sec_face_gallery_button")
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Gallery", maxLines = 1)
                                }
                            }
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
                                        "Face Match PASSED (${match.confidenceScore}%): ${match.reason}"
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
                    }
                }

                // 3. New Admin Password / PIN
                HorizontalDivider()
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; statusError = null },
                    label = { Text("New Admin Password / PIN (min 4 chars)") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sec_new_password_input")
                )
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; statusError = null },
                    label = { Text("Confirm New Admin Password / PIN") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("sec_confirm_password_input")
                )

                if (statusError != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DangerRed.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = DangerRed, modifier = Modifier.size(18.dp))
                            Text(statusError.orEmpty(), style = MaterialTheme.typography.bodySmall, color = DangerRed)
                        }
                    }
                }

                if (statusSuccess != null) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Emerald, modifier = Modifier.size(18.dp))
                            Text(statusSuccess.orEmpty(), style = MaterialTheme.typography.bodySmall, color = Emerald, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = {
                        if (dob.isBlank() || grandfatherDeathDate.isBlank() ||
                            motherDeathMonth.isBlank() || motherDeathDate.isBlank() || motherDeathYear.isBlank()
                        ) {
                            statusError = "Please fill in ALL personal security details."
                            return@Button
                        }
                        if (facePath.isBlank() || !File(facePath).exists()) {
                            statusError = "Please capture your face photo first."
                            return@Button
                        }
                        if (newPassword.trim().length < 4 || newPassword.trim() != confirmPassword.trim()) {
                            statusError = "New password must be at least 4 characters and match confirmation."
                            return@Button
                        }

                        if (isSetupMode) {
                            onSaveVault(
                                dob,
                                grandfatherDeathDate,
                                motherDeathMonth,
                                motherDeathDate,
                                motherDeathYear,
                                extraHint,
                                extraAnswer,
                                facePath
                            )
                            onUpdateAdminPin(newPassword.trim())
                            statusSuccess = "Security Vault saved & Admin Password updated!"
                            statusError = null
                        } else {
                            val answersOk = onVerifyAnswers(
                                dob,
                                grandfatherDeathDate,
                                motherDeathMonth,
                                motherDeathDate,
                                motherDeathYear,
                                extraAnswer
                            )
                            if (!answersOk) {
                                statusError = "Personal security answers do not match. Password was NOT changed."
                                return@Button
                            }
                            if (!vaultInfo.hasFaceReference) {
                                statusError = "Saved reference face photo is missing."
                                return@Button
                            }
                            scope.launch {
                                isCheckingFace = true
                                statusError = null
                                try {
                                    val match = onVerifyFaceMatch(vaultInfo.faceReferencePath, facePath)
                                    faceMatchResult = match
                                    if (match.matched && match.isLivePerson && match.confidenceScore >= 65) {
                                        onUpdateAdminPin(newPassword.trim())
                                        statusSuccess = "Identity & Live Face Verified! Admin Password updated."
                                    } else {
                                        statusError = "Live AI Face Verification failed (${match.confidenceScore}%). ${match.reason}"
                                    }
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    statusError = e.localizedMessage ?: "Live AI face verification failed."
                                } finally {
                                    isCheckingFace = false
                                }
                            }
                        }
                    },
                    enabled = !isCheckingFace,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sec_save_or_verify_button")
                ) {
                    if (isCheckingFace) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying Live Face with AI...")
                    } else {
                        Text(
                            text = if (isSetupMode) "Save Vault & Set Password" else "Verify Face & Change Password",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
