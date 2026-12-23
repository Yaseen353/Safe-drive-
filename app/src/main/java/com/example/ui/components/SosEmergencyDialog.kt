package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VolumeUp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingInquiryEntity
import com.example.data.local.DriverEntity
import com.example.ui.util.FairGoPrivacyUtils

fun shareLiveTripViaWhatsApp(
    context: Context,
    booking: BookingInquiryEntity,
    driver: DriverEntity?,
    emergencyPhone: String,
    isSos: Boolean = false
) {
    val header = if (isSos) "🚨 EMERGENCY SOS ALERT — SafeRide Pakistan" else "🛡️ SafeRide Live Trip Safety Card"
    val gpsLine = if (driver != null && driver.gpsLat != 0.0) {
        "Live GPS: https://maps.google.com/?q=${driver.gpsLat},${driver.gpsLng}"
    } else {
        "Live Tracking: Active inside SafeRide App"
    }
    val capCode = booking.captainCode.ifBlank { FairGoPrivacyUtils.captainId(booking.driverId) }
    val invNo = booking.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(booking.id, booking.createdAt) }
    val capFirst = FairGoPrivacyUtils.firstNameOnly(driver?.fullName ?: booking.driverName)
    val text = buildString {
        appendLine(header)
        appendLine("Invoice: $invNo")
        appendLine("Captain: $capFirst ($capCode)")
        appendLine("Identity Vault: CNIC Verified in Super Admin Vault (Ref: $capCode)")
        appendLine("Vehicle: ${booking.vehicleLabel}")
        appendLine("Route: ${booking.pickupLocation} → ${booking.schoolName}")
        appendLine("Badge: 100% Verified & Monitored")
        appendLine(gpsLine)
        if (isSos) {
            appendLine("Please call me immediately or alert Police (15) / Rescue (1122)!")
        }
    }
    val digitsOnly = emergencyPhone.filter { it.isDigit() }
    val waNumber = when {
        digitsOnly.startsWith("03") -> "92" + digitsOnly.drop(1)
        digitsOnly.startsWith("92") -> digitsOnly
        else -> ""
    }
    val encoded = Uri.encode(text)
    val url = if (waNumber.isNotBlank()) "https://wa.me/$waNumber?text=$encoded" else "https://wa.me/?text=$encoded"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}

@Composable
fun SosEmergencyDialog(
    activeBooking: BookingInquiryEntity?,
    driver: DriverEntity?,
    emergencyContactName: String,
    emergencyContactPhone: String,
    onFlagAdminSos: (BookingInquiryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var sirenActive by remember { mutableStateOf(false) }

    DisposableEffect(sirenActive) {
        var toneGen: ToneGenerator? = null
        if (sirenActive) {
            runCatching {
                toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
                toneGen?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 4500)
                val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    context.getSystemService(VibratorManager::class.java)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1))
                }
            }
        }
        onDispose {
            runCatching { toneGen?.release() }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFFFFF5F5),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Warning,
                contentDescription = null,
                tint = Color(0xFFDC2626)
            )
        },
        title = {
            Text(
                text = "SOS Emergency Shield",
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF991B1B)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = Color(0xFFFEE2E2),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (activeBooking != null) {
                            val capCode = activeBooking.captainCode.ifBlank { FairGoPrivacyUtils.captainId(activeBooking.driverId) }
                            val invNo = activeBooking.invoiceNumber.ifBlank { FairGoPrivacyUtils.invoiceNumber(activeBooking.id, activeBooking.createdAt) }
                            val capFirst = FairGoPrivacyUtils.firstNameOnly(activeBooking.driverName)
                            "Ride flagged in RED for Admin • Invoice: $invNo • Captain: $capFirst ($capCode) • ${activeBooking.vehicleLabel}"
                        } else {
                            "Instant emergency helpline & guardian alert ready."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF991B1B),
                        modifier = Modifier.padding(10.dp)
                    )
                }

                // 1-Tap Police (15) & Rescue (1122)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:15")))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sos_call_police_15")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Police 15", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122")))
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("sos_call_rescue_1122")
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Rescue 1122", fontWeight = FontWeight.Bold)
                    }
                }

                // Siren toggle
                OutlinedButton(
                    onClick = { sirenActive = !sirenActive },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_siren_button")
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color(0xFFDC2626))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (sirenActive) "Stop Siren / Alarm Vibration" else "Sound Loud Siren & Alert",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF991B1B)
                    )
                }

                // WhatsApp alert to Emergency Guardian
                Button(
                    onClick = {
                        if (activeBooking != null) {
                            onFlagAdminSos(activeBooking)
                            shareLiveTripViaWhatsApp(context, activeBooking, driver, emergencyContactPhone, isSos = true)
                        } else {
                            val encoded = Uri.encode("🚨 EMERGENCY SOS ALERT! Please call me right away or contact Police (15) / Rescue (1122).")
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded")))
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sos_whatsapp_guardian_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (emergencyContactName.isNotBlank()) "Alert $emergencyContactName on WhatsApp"
                        else "Send SOS + Captain ID on WhatsApp",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
fun NightSafetyCheckInDialog(
    onSafe: () -> Unit,
    onNeedHelp: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onSafe,
        icon = { Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color(0xFF0D47A1)) },
        title = { Text("Night Safety Check-In", fontWeight = FontWeight.Bold) },
        text = {
            Text(
                text = "Your trip is running during late evening hours or taking longer than expected. Are you safe?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onSafe,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                modifier = Modifier.testTag("night_checkin_safe_button")
            ) {
                Text("Yes, I'm Safe")
            }
        },
        dismissButton = {
            Button(
                onClick = onNeedHelp,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                modifier = Modifier.testTag("night_checkin_help_button")
            ) {
                Text("Need Help (SOS)")
            }
        }
    )
}
