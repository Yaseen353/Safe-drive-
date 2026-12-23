package com.example.ui.components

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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.util.EmailOtpAuthService
import kotlinx.coroutines.delay

@Composable
fun SafeOtpStepCard(
    maskedEmail: String,
    otpValue: String,
    onOtpChange: (String) -> Unit,
    expiresAtMs: Long,
    resendAvailableAtMs: Long,
    previewCode: String?,
    previewNotice: String?,
    isVerifying: Boolean,
    isResending: Boolean,
    errorMessage: String?,
    confirmButtonText: String,
    onVerifyClick: () -> Unit,
    onResendClick: () -> Unit,
    accentColor: Color = Emerald,
    tagPrefix: String = "auth_otp",
    modifier: Modifier = Modifier
) {
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(expiresAtMs, resendAvailableAtMs) {
        while (true) {
            nowMs = System.currentTimeMillis()
            if (nowMs > expiresAtMs && nowMs > resendAvailableAtMs) break
            delay(1000L)
        }
    }

    val expiryRemaining = (expiresAtMs - nowMs).coerceAtLeast(0L)
    val resendRemaining = (resendAvailableAtMs - nowMs).coerceAtLeast(0L)
    val isExpired = expiryRemaining == 0L

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Sent confirmation banner
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = EmeraldContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, Emerald.copy(alpha = 0.4f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MarkEmailRead,
                    contentDescription = "OTP sent to email",
                    tint = Emerald,
                    modifier = Modifier.size(22.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (previewCode == null) {
                            "6-digit OTP sent to your email"
                        } else {
                            "Preview Mode — Email OTP Verification"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnEmeraldContainer
                    )
                    Text(
                        text = if (previewCode == null) {
                            "Check $maskedEmail (also Spam/Promotions). Valid for ${EmailOtpAuthService.formatCountdown(expiryRemaining)}."
                        } else {
                            "Target: $maskedEmail • Valid for ${EmailOtpAuthService.formatCountdown(expiryRemaining)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = OnEmeraldContainer.copy(alpha = 0.9f)
                    )
                }
            }
        }

        // Honest notice ONLY when RESEND_API_KEY is not configured in preview builds
        if (!previewCode.isNullOrBlank()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = AmberContainer.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Preview notice",
                            tint = AmberWarning,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Preview Test Code: $previewCode",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = AmberWarning
                        )
                    }
                    if (!previewNotice.isNullOrBlank()) {
                        Text(
                            text = previewNotice,
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberWarning
                        )
                    }
                    OutlinedButton(
                        onClick = { onOtpChange(previewCode) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, AmberWarning),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("${tagPrefix}_autofill_preview")
                    ) {
                        Text(
                            text = "Use Code $previewCode",
                            fontWeight = FontWeight.Bold,
                            color = AmberWarning
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = otpValue,
            onValueChange = { raw ->
                onOtpChange(raw.filter { it.isDigit() }.take(6))
            },
            label = { Text("Enter 6-Digit Email OTP") },
            placeholder = { Text("000000") },
            leadingIcon = {
                Icon(Icons.Rounded.Lock, contentDescription = null)
            },
            singleLine = true,
            isError = !errorMessage.isNullOrBlank() || isExpired,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                autoCorrectEnabled = false
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${tagPrefix}_input")
        )

        if (isExpired) {
            Text(
                text = "This OTP has expired. Tap Resend OTP to get a fresh code.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        } else if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = onVerifyClick,
            enabled = otpValue.length == 6 && !isVerifying && !isExpired,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accentColor,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("${tagPrefix}_verify_button")
        ) {
            if (isVerifying) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(confirmButtonText, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onResendClick,
            enabled = resendRemaining == 0L && !isResending && !isVerifying,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("${tagPrefix}_resend_button")
        ) {
            if (isResending) {
                CircularProgressIndicator(strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            } else {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (resendRemaining > 0L) {
                    "Resend OTP in ${EmailOtpAuthService.formatCountdown(resendRemaining)}"
                } else {
                    "Resend Email OTP"
                },
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
