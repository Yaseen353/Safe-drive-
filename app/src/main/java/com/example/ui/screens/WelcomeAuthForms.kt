package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.UserAccountEntity
import com.example.ui.LocalAppStrings
import com.example.ui.components.DocumentUploadCard
import com.example.ui.components.SafeOtpStepCard
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.util.AuthOtpRequestResult
import com.example.ui.util.AuthVerifyResult
import com.example.ui.util.EmailOtpAuthService
import com.example.ui.util.InputFormatters
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch

@Composable
fun SafeSignInCard(
    onBack: () -> Unit,
    onForgotPassword: () -> Unit,
    onRequestLoginOtp: suspend (email: String, password: String) -> AuthOtpRequestResult,
    onVerifyLoginOtp: suspend (email: String, code: String) -> AuthVerifyResult,
    onSignedIn: (UserAccountEntity) -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var otpSent by remember { mutableStateOf(false) }
    var maskedEmail by remember { mutableStateOf("") }
    var expiresAtMs by remember { mutableLongStateOf(0L) }
    var resendAtMs by remember { mutableLongStateOf(0L) }
    var previewCode by remember { mutableStateOf<String?>(null) }
    var previewNotice by remember { mutableStateOf<String?>(null) }
    var otpValue by remember { mutableStateOf("") }

    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun sendOtp() {
        isBusy = true
        errorMsg = null
        scope.launch {
            when (val res = onRequestLoginOtp(email, password)) {
                is AuthOtpRequestResult.SentToInbox -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = null
                    previewNotice = null
                    otpValue = ""
                }
                is AuthOtpRequestResult.PreviewMode -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = res.previewCode
                    previewNotice = res.notice
                    otpValue = ""
                }
                is AuthOtpRequestResult.Error -> {
                    errorMsg = res.message
                }
            }
            isBusy = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Safe Login (2FA Email OTP)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("signin_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back")
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Both Password and a 6-digit Email OTP are required so no one can hijack your Driver or Passenger profile.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null; if (otpSent) otpSent = false },
                label = { Text("Registered Email *") },
                placeholder = { Text("name@example.com") },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_email_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; errorMsg = null; if (otpSent) otpSent = false },
                label = { Text("Password *") },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password"
                        )
                    }
                },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    autoCorrectEnabled = false
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("signin_password_input")
            )

            if (!otpSent) {
                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = { sendOtp() },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("signin_send_otp_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Login OTP to Email", fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier
                        .align(Alignment.End)
                        .testTag("signin_forgot_password_button")
                ) {
                    Text("Forgot Password? Reset via Email OTP", fontWeight = FontWeight.SemiBold)
                }
            } else {
                SafeOtpStepCard(
                    maskedEmail = maskedEmail,
                    otpValue = otpValue,
                    onOtpChange = { otpValue = it; errorMsg = null },
                    expiresAtMs = expiresAtMs,
                    resendAvailableAtMs = resendAtMs,
                    previewCode = previewCode,
                    previewNotice = previewNotice,
                    isVerifying = isBusy,
                    isResending = isBusy,
                    errorMessage = errorMsg,
                    confirmButtonText = "Verify OTP & Sign In",
                    accentColor = Emerald,
                    tagPrefix = "signin_otp",
                    onResendClick = { sendOtp() },
                    onVerifyClick = {
                        isBusy = true
                        errorMsg = null
                        scope.launch {
                            when (val res = onVerifyLoginOtp(email, otpValue)) {
                                is AuthVerifyResult.Success -> onSignedIn(res.account)
                                is AuthVerifyResult.Error -> {
                                    errorMsg = res.message
                                    if (res.isLockedOut) otpSent = false
                                }
                            }
                            isBusy = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SafeForgotPasswordCard(
    onBackToSignIn: () -> Unit,
    onRequestResetOtp: suspend (email: String) -> AuthOtpRequestResult,
    onVerifyResetOtpAndSetPassword: suspend (email: String, code: String, newPassword: String) -> AuthVerifyResult,
    onPasswordResetSuccess: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }

    var otpSent by remember { mutableStateOf(false) }
    var maskedEmail by remember { mutableStateOf("") }
    var expiresAtMs by remember { mutableLongStateOf(0L) }
    var resendAtMs by remember { mutableLongStateOf(0L) }
    var previewCode by remember { mutableStateOf<String?>(null) }
    var previewNotice by remember { mutableStateOf<String?>(null) }
    var otpValue by remember { mutableStateOf("") }

    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun sendResetOtp() {
        isBusy = true
        errorMsg = null
        scope.launch {
            when (val res = onRequestResetOtp(email)) {
                is AuthOtpRequestResult.SentToInbox -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = null
                    previewNotice = null
                    otpValue = ""
                }
                is AuthOtpRequestResult.PreviewMode -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = res.previewCode
                    previewNotice = res.notice
                    otpValue = ""
                }
                is AuthOtpRequestResult.Error -> errorMsg = res.message
            }
            isBusy = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Reset Password via Email OTP",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onBackToSignIn,
                    modifier = Modifier.testTag("reset_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sign In")
                }
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; errorMsg = null; if (otpSent) otpSent = false },
                label = { Text("Registered Email *") },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    autoCorrectEnabled = false
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_email_input")
            )

            if (!otpSent) {
                if (!errorMsg.isNullOrBlank()) {
                    Text(
                        text = errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = { sendResetOtp() },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepBlue, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reset_send_otp_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Reset OTP to Email", fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorMsg = null },
                    label = { Text("New Password (min ${EmailOtpAuthService.MIN_PASSWORD_LENGTH} chars) *") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPasswords = !showPasswords }) {
                            Icon(
                                imageVector = if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPasswords) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_new_password_input")
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    label = { Text("Confirm New Password *") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = if (showPasswords) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reset_confirm_password_input")
                )

                SafeOtpStepCard(
                    maskedEmail = maskedEmail,
                    otpValue = otpValue,
                    onOtpChange = { otpValue = it; errorMsg = null },
                    expiresAtMs = expiresAtMs,
                    resendAvailableAtMs = resendAtMs,
                    previewCode = previewCode,
                    previewNotice = previewNotice,
                    isVerifying = isBusy,
                    isResending = isBusy,
                    errorMessage = errorMsg,
                    confirmButtonText = "Verify OTP & Save New Password",
                    accentColor = Emerald,
                    tagPrefix = "reset_otp",
                    onResendClick = { sendResetOtp() },
                    onVerifyClick = {
                        if (newPassword.length < EmailOtpAuthService.MIN_PASSWORD_LENGTH) {
                            errorMsg = "Password must be at least ${EmailOtpAuthService.MIN_PASSWORD_LENGTH} characters."
                            return@SafeOtpStepCard
                        }
                        if (newPassword != confirmPassword) {
                            errorMsg = "New password and confirmation do not match."
                            return@SafeOtpStepCard
                        }
                        isBusy = true
                        errorMsg = null
                        scope.launch {
                            when (val res = onVerifyResetOtpAndSetPassword(email, otpValue, newPassword)) {
                                is AuthVerifyResult.Success -> onPasswordResetSuccess()
                                is AuthVerifyResult.Error -> {
                                    errorMsg = res.message
                                    if (res.isLockedOut) otpSent = false
                                }
                            }
                            isBusy = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SafeRegisterCard(
    initialRole: String,
    onBack: () -> Unit,
    onSwitchToSignIn: () -> Unit,
    onRequestRegisterOtp: suspend (
        role: String,
        fullName: String,
        phone: String,
        email: String,
        cnic: String,
        homeAddress: String,
        photoPath: String,
        cnicPhotoPath: String,
        password: String
    ) -> AuthOtpRequestResult,
    onVerifyRegisterOtp: suspend (email: String, code: String) -> AuthVerifyResult,
    onAccountCreated: (UserAccountEntity) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedRole by remember(initialRole) { mutableStateOf(initialRole) }
    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var cnic by remember { mutableStateOf("") }
    var homeAddress by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    var passengerPhotoPath by remember { mutableStateOf("") }
    var passengerCnicPhotoPath by remember { mutableStateOf("") }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var isSavingCnic by remember { mutableStateOf(false) }

    var otpSent by remember { mutableStateOf(false) }
    var maskedEmail by remember { mutableStateOf("") }
    var expiresAtMs by remember { mutableLongStateOf(0L) }
    var resendAtMs by remember { mutableLongStateOf(0L) }
    var previewCode by remember { mutableStateOf<String?>(null) }
    var previewNotice by remember { mutableStateOf<String?>(null) }
    var otpValue by remember { mutableStateOf("") }

    var isBusy by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val passengerPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "passenger_photo")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(passengerPhotoPath)
                    passengerPhotoPath = saved
                }
                isSavingPhoto = false
            }
        }
    }

    val passengerCnicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingCnic = true
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "passenger_cnic")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(passengerCnicPhotoPath)
                    passengerCnicPhotoPath = saved
                }
                isSavingCnic = false
            }
        }
    }

    fun sendRegistrationOtp() {
        if (password != confirmPassword) {
            errorMsg = "Password and Confirm Password do not match."
            return
        }
        isBusy = true
        errorMsg = null
        scope.launch {
            when (
                val res = onRequestRegisterOtp(
                    selectedRole,
                    fullName,
                    InputFormatters.formatPkPhone(phone),
                    email,
                    if (cnic.isNotBlank()) InputFormatters.formatPkCnic(cnic) else "",
                    homeAddress,
                    passengerPhotoPath,
                    passengerCnicPhotoPath,
                    password
                )
            ) {
                is AuthOtpRequestResult.SentToInbox -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = null
                    previewNotice = null
                    otpValue = ""
                }
                is AuthOtpRequestResult.PreviewMode -> {
                    otpSent = true
                    maskedEmail = res.maskedEmail
                    expiresAtMs = res.expiresAtMs
                    resendAtMs = res.resendAvailableAtMs
                    previewCode = res.previewCode
                    previewNotice = res.notice
                    otpValue = ""
                }
                is AuthOtpRequestResult.Error -> errorMsg = res.message
            }
            isBusy = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = when (selectedRole) {
                        "DRIVER" -> "Create Safe Driver Account"
                        "HOTEL" -> "Create Hotel / Restaurant Account"
                        else -> "Create Safe Passenger Account"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                TextButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("register_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(s.backToOptions)
                }
            }

            // Role Switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedRole == "PARENT",
                    onClick = { selectedRole = "PARENT"; otpSent = false; errorMsg = null },
                    label = { Text("Passenger", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = DeepBlue,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("verify_role_parent")
                )
                FilterChip(
                    selected = selectedRole == "DRIVER",
                    onClick = { selectedRole = "DRIVER"; otpSent = false; errorMsg = null },
                    label = { Text(s.roleDriver, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Emerald,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("verify_role_driver")
                )
                FilterChip(
                    selected = selectedRole == "HOTEL",
                    onClick = { selectedRole = "HOTEL"; otpSent = false; errorMsg = null },
                    label = { Text("Hotel", maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.secondary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("verify_role_hotel")
                )
            }

            if (!otpSent) {
                if (selectedRole == "PARENT" || selectedRole == "HOTEL") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (selectedRole == "HOTEL") {
                                    "Your Hotel / Restaurant studio is protected with Password + Email OTP. After verifying, add your food menu photos, prices & delivery time."
                                } else {
                                    "${s.sentToAdminOnly}. Your profile is locked with Password + Email OTP."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { if (it != fullName) { fullName = it; errorMsg = null } },
                    label = { Text(s.fullNameLabel) },
                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_name_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        val digits = InputFormatters.extractDigits(raw, InputFormatters.PK_PHONE_MAX_DIGITS)
                        if (digits != phone) {
                            phone = digits
                            errorMsg = null
                        }
                    },
                    label = { Text(s.phoneLabel) },
                    placeholder = { Text("0315-1234567") },
                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                    visualTransformation = InputFormatters.pkPhoneVisualTransformation,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_phone_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { if (it != email) { email = it; errorMsg = null } },
                    label = { Text("Email Address (Login OTP Sent Here) *") },
                    placeholder = { Text("name@example.com") },
                    leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_email_input")
                )

                if (selectedRole != "PARENT") {
                    OutlinedTextField(
                        value = cnic,
                        onValueChange = { raw ->
                            val digits = InputFormatters.extractDigits(raw, InputFormatters.PK_CNIC_MAX_DIGITS)
                            if (digits != cnic) {
                                cnic = digits
                                errorMsg = null
                            }
                        },
                        label = {
                            Text(
                                if (selectedRole == "DRIVER") s.cnicOptionalLabel else "CNIC Number (Admin Review Only)"
                            )
                        },
                        placeholder = { Text("41304-1234567-1") },
                        leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                        visualTransformation = InputFormatters.pkCnicVisualTransformation,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            autoCorrectEnabled = false
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_cnic_input")
                    )
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Emerald.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Emerald.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = Emerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Privacy-First Passenger Signup: No CNIC or home address required. Masked token PAX-XXX is assigned automatically.",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; errorMsg = null },
                    label = { Text("Create Account Password (min ${EmailOtpAuthService.MIN_PASSWORD_LENGTH} chars) *") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password"
                            )
                        }
                    },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_password_input")
                )

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = { confirmPassword = it; errorMsg = null },
                    label = { Text("Confirm Password *") },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        autoCorrectEnabled = false
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("verify_confirm_password_input")
                )

                if (!errorMsg.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Text(
                            text = errorMsg ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = { sendRegistrationOtp() },
                    enabled = !isBusy,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when (selectedRole) {
                            "PARENT" -> DeepBlue
                            "HOTEL" -> MaterialTheme.colorScheme.secondary
                            else -> Emerald
                        },
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("verify_send_otp_button")
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(Icons.Rounded.MarkEmailRead, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Send Email OTP to Protect Profile", fontWeight = FontWeight.Bold)
                }

                TextButton(
                    onClick = onSwitchToSignIn,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("register_switch_to_signin")
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Already have a SafeRide account? Sign In")
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = fullName.trim().ifBlank { "Account" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = EmailOtpAuthService.normalizeEmail(email),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(
                            onClick = {
                                otpSent = false
                                otpValue = ""
                                errorMsg = null
                            },
                            modifier = Modifier.testTag("register_edit_details_button")
                        ) {
                            Text("Edit Email", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                SafeOtpStepCard(
                    maskedEmail = maskedEmail,
                    otpValue = otpValue,
                    onOtpChange = { otpValue = it; errorMsg = null },
                    expiresAtMs = expiresAtMs,
                    resendAvailableAtMs = resendAtMs,
                    previewCode = previewCode,
                    previewNotice = previewNotice,
                    isVerifying = isBusy,
                    isResending = isBusy,
                    errorMessage = errorMsg,
                    confirmButtonText = when (selectedRole) {
                        "PARENT" -> "Verify Email & Enter Safely"
                        "HOTEL" -> "Verify Email & Open Hotel Studio"
                        else -> "Verify Email & Activate Driver Profile"
                    },
                    accentColor = when (selectedRole) {
                        "PARENT" -> DeepBlue
                        "HOTEL" -> MaterialTheme.colorScheme.secondary
                        else -> Emerald
                    },
                    tagPrefix = "register_otp",
                    onResendClick = { sendRegistrationOtp() },
                    onVerifyClick = {
                        isBusy = true
                        errorMsg = null
                        scope.launch {
                            when (val res = onVerifyRegisterOtp(email, otpValue)) {
                                is AuthVerifyResult.Success -> onAccountCreated(res.account)
                                is AuthVerifyResult.Error -> {
                                    errorMsg = res.message
                                    if (res.isLockedOut) otpSent = false
                                }
                            }
                            isBusy = false
                        }
                    }
                )
            }
        }
    }
}
