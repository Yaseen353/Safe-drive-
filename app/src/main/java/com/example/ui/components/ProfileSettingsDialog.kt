package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.UserPrefsState
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.util.AuthOtpRequestResult
import com.example.ui.util.AuthVerifyResult
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ProfileSettingsDialog(
    userPrefs: UserPrefsState,
    initialAddress: String = "",
    onRequestSecurityOtp: (suspend (currentEmail: String) -> AuthOtpRequestResult)? = null,
    onVerifySecurityOtp: (suspend (currentEmail: String, code: String) -> AuthVerifyResult)? = null,
    onDismiss: () -> Unit,
    onSave: (
        role: String,
        name: String,
        phone: String,
        email: String,
        cnic: String,
        address: String,
        photoPath: String,
        ownerVehicleLabel: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedRole by remember {
        mutableStateOf(
            when (userPrefs.userRole) {
                "DRIVER" -> "DRIVER"
                "OWNER" -> "OWNER"
                else -> "PARENT"
            }
        )
    }
    var name by remember { mutableStateOf(userPrefs.userName) }
    var phone by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(userPrefs.userPhone, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)) }
    var email by remember { mutableStateOf(userPrefs.userEmail) }
    var cnic by remember { mutableStateOf(com.example.ui.util.InputFormatters.extractDigits(userPrefs.userCnic, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)) }
    var address by remember { mutableStateOf(userPrefs.userAddress.ifBlank { initialAddress }) }
    var photoPath by remember { mutableStateOf(userPrefs.userPhotoPath) }
    var ownerVehicleLabel by remember { mutableStateOf(userPrefs.ownerVehicleLabel) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var showError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("Please enter your full name and a valid phone number.") }

    // Sensitive identity edit OTP gate
    var awaitOtpForSave by remember { mutableStateOf(false) }
    var maskedEmail by remember { mutableStateOf("") }
    var expiresAtMs by remember { mutableLongStateOf(0L) }
    var resendAtMs by remember { mutableLongStateOf(0L) }
    var previewCode by remember { mutableStateOf<String?>(null) }
    var previewNotice by remember { mutableStateOf<String?>(null) }
    var otpValue by remember { mutableStateOf("") }
    var isOtpBusy by remember { mutableStateOf(false) }
    var otpError by remember { mutableStateOf<String?>(null) }

    val sensitiveChanged =
        !email.trim().equals(userPrefs.userEmail.trim(), ignoreCase = true) ||
            phone.trim() != userPrefs.userPhone.trim() ||
            cnic.trim() != userPrefs.userCnic.trim()

    fun sendEditOtp() {
        val requester = onRequestSecurityOtp ?: return
        isOtpBusy = true
        otpError = null
        scope.launch {
            when (val res = requester(userPrefs.userEmail)) {
                is AuthOtpRequestResult.SentToInbox -> {
                    awaitOtpForSave = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = null
                    previewNotice = null
                    otpValue = ""
                }
                is AuthOtpRequestResult.PreviewMode -> {
                    awaitOtpForSave = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = res.previewCode
                    previewNotice = res.notice
                    otpValue = ""
                }
                is AuthOtpRequestResult.Error -> {
                    showError = true
                    errorMsg = res.message
                    otpError = res.message
                }
            }
            isOtpBusy = false
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { saved ->
        val file = pendingCameraFile
        if (saved && file != null && file.exists() && file.length() > 0L) {
            photoPath = file.absolutePath
        }
        pendingCameraFile = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "profile")
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "profile")
                if (!saved.isNullOrBlank()) {
                    photoPath = saved
                }
            }
        }
    }

    fun launchCamera() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val (file, uri) = VerificationMediaStorage.createCameraPhotoTarget(context, "profile")
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val isDriverOrOwner = selectedRole == "DRIVER" || selectedRole == "OWNER"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Profile Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Profile Picture Card (Camera + Gallery)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DriverAvatar(
                            name = name.ifBlank { "SR" },
                            isVerified = userPrefs.passengerVerificationStatus == "APPROVED" || isDriverOrOwner,
                            photoPath = photoPath
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { launchCamera() },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_camera_photo_button")
                            ) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Camera", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    galleryLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("profile_gallery_photo_button")
                            ) {
                                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Gallery", maxLines = 1)
                            }
                        }
                    }
                }

                // Role Selector (Driver / Van Owner / Passenger)
                Text(
                    text = "Profile Side",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "PARENT" to "Passenger",
                        "DRIVER" to "Driver",
                        "OWNER" to "Owner"
                    ).forEach { (code, label) ->
                        FilterChip(
                            selected = selectedRole == code,
                            onClick = { selectedRole = code },
                            label = { Text(label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_role_${code.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; showError = false },
                    label = { Text("Full Name *") },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_PHONE_MAX_DIGITS)
                        if (digits != phone) { phone = digits; showError = false }
                    },
                    label = { Text("Phone Number *") },
                    placeholder = { Text("0315-1234567") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkPhoneVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_phone_input")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it != email) { email = it; showError = false } },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_email_input")
                )
                OutlinedTextField(
                    value = cnic,
                    onValueChange = { raw ->
                        val digits = com.example.ui.util.InputFormatters.extractDigits(raw, com.example.ui.util.InputFormatters.PK_CNIC_MAX_DIGITS)
                        if (digits != cnic) { cnic = digits; showError = false }
                    },
                    label = { Text("CNIC Number") },
                    placeholder = { Text("41304-1234567-1") },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    visualTransformation = com.example.ui.util.InputFormatters.pkCnicVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, autoCorrectEnabled = false),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_cnic_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it; showError = false },
                    label = { Text("Home Address / Area") },
                    leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    minLines = 1,
                    maxLines = 2,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_address_input")
                )

                if (isDriverOrOwner) {
                    OutlinedTextField(
                        value = ownerVehicleLabel,
                        onValueChange = { ownerVehicleLabel = it },
                        label = {
                            Text(
                                if (selectedRole == "OWNER") {
                                    "Fleet / Van Label (Optional)"
                                } else {
                                    "Vehicle / Plate (Optional)"
                                }
                            )
                        },
                        placeholder = { Text("e.g., Suzuki Bolan • HYD-4821") },
                        leadingIcon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_vehicle_label_input")
                    )
                }

                if (userPrefs.isEmailOtpVerified && sensitiveChanged) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Email, Phone, or CNIC changed — Email OTP confirmation is required to protect your profile.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                if (awaitOtpForSave && onVerifySecurityOtp != null) {
                    SafeOtpStepCard(
                        maskedEmail = maskedEmail,
                        otpValue = otpValue,
                        onOtpChange = { otpValue = it; otpError = null },
                        expiresAtMs = expiresAtMs,
                        resendAvailableAtMs = resendAtMs,
                        previewCode = previewCode,
                        previewNotice = previewNotice,
                        isVerifying = isOtpBusy,
                        isResending = isOtpBusy,
                        errorMessage = otpError,
                        confirmButtonText = "Confirm OTP & Save Changes",
                        accentColor = Emerald,
                        tagPrefix = "profile_edit_otp",
                        onResendClick = { sendEditOtp() },
                        onVerifyClick = {
                            isOtpBusy = true
                            otpError = null
                            scope.launch {
                                when (val res = onVerifySecurityOtp(userPrefs.userEmail, otpValue)) {
                                    is AuthVerifyResult.Success -> {
                                        onSave(
                                            selectedRole,
                                            name.trim(),
                                            com.example.ui.util.InputFormatters.formatPkPhone(phone),
                                            email.trim().lowercase(),
                                            if (cnic.isNotBlank()) com.example.ui.util.InputFormatters.formatPkCnic(cnic) else "",
                                            address.trim(),
                                            photoPath,
                                            ownerVehicleLabel.trim()
                                        )
                                    }
                                    is AuthVerifyResult.Error -> {
                                        otpError = res.message
                                        if (res.isLockedOut) awaitOtpForSave = false
                                    }
                                }
                                isOtpBusy = false
                            }
                        }
                    )
                }

                if (showError) {
                    Text(
                        text = errorMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            if (!awaitOtpForSave) {
                Button(
                    onClick = {
                        if (name.isBlank() || phone.filter { it.isDigit() }.length < 10) {
                            errorMsg = "Please enter your full name and a valid phone number."
                            showError = true
                        } else if (userPrefs.isEmailOtpVerified && sensitiveChanged && onRequestSecurityOtp != null && userPrefs.userEmail.isNotBlank()) {
                            showError = false
                            sendEditOtp()
                        } else {
                            onSave(
                                selectedRole,
                                name.trim(),
                                com.example.ui.util.InputFormatters.formatPkPhone(phone),
                                email.trim().lowercase(),
                                if (cnic.isNotBlank()) com.example.ui.util.InputFormatters.formatPkCnic(cnic) else "",
                                address.trim(),
                                photoPath,
                                ownerVehicleLabel.trim()
                            )
                        }
                    },
                    enabled = !isOtpBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Emerald,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("profile_save_button")
                ) {
                    Text(
                        text = if (userPrefs.isEmailOtpVerified && sensitiveChanged) "Send OTP & Save" else "Save Profile",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    if (awaitOtpForSave) awaitOtpForSave = false else onDismiss()
                }
            ) {
                Text(if (awaitOtpForSave) "Back" else "Cancel")
            }
        }
    )
}
