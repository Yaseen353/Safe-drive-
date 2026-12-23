package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.AdminPaymentAccount
import com.example.data.local.DriverEntity
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.Emerald
import com.example.ui.theme.EmeraldContainer
import com.example.ui.util.ContactActions
import com.example.ui.util.VerificationMediaStorage
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

fun driverTrialDaysLeft(driver: DriverEntity): Int {
    val end = if (driver.trialEndsAt > 0L) driver.trialEndsAt else return 30
    val remainingMs = end - System.currentTimeMillis()
    return max(0, ((remainingMs + 86_399_999L) / 86_400_000L).toInt())
}

@Composable
fun DriverPaymentDialog(
    driver: DriverEntity,
    adminAccount: AdminPaymentAccount,
    onSubmitScreenshot: (screenshotPath: String, txId: String, amountPkr: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var screenshotPath by remember { mutableStateOf(driver.paymentScreenshotPath) }
    var txId by remember { mutableStateOf(driver.paymentTxId) }
    var amountText by remember {
        mutableStateOf(
            if (driver.paymentAmountPkr > 0) driver.paymentAmountPkr.toString()
            else adminAccount.monthlyFeePkr.toString()
        )
    }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val daysLeft = driverTrialDaysLeft(driver)
    val paidUntilStr = if (driver.paidUntilAt > System.currentTimeMillis()) {
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(driver.paidUntilAt))
    } else null

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "payment_receipt")
                if (saved != null) {
                    screenshotPath = saved
                    errorMsg = null
                }
            }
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
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Emerald)
                        Column {
                            Text(
                                text = "Free Trial & Payment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${driver.fullName} • ${driver.registrationNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close payment dialog")
                    }
                }

                // Trial / Subscription Status Banner
                val (bannerBg, bannerFg, bannerText) = when {
                    driver.subscriptionStatus == "ACTIVE_PAID" && paidUntilStr != null ->
                        Triple(EmeraldContainer, Emerald, "Active Paid Plan • Valid until $paidUntilStr")
                    driver.subscriptionStatus == "PAYMENT_PENDING" ->
                        Triple(AmberContainer, AmberWarning, "Payment Submitted • Waiting for Admin Approval")
                    daysLeft > 0 ->
                        Triple(EmeraldContainer.copy(alpha = 0.7f), Emerald, "1st Month FREE Trial Active • $daysLeft days remaining")
                    else ->
                        Triple(DangerRed.copy(alpha = 0.12f), DangerRed, "Free Trial Ended • Please submit monthly payment")
                }
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = bannerBg
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = bannerFg, modifier = Modifier.size(18.dp))
                        Text(bannerText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = bannerFg)
                    }
                }

                // Admin Payment Account Details
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Send Monthly Fee To:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Method: ${adminAccount.bankOrWalletName}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Account Title: ${adminAccount.accountTitle.ifBlank { "Set by Admin in Admin Panel" }}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "Account Number: ${adminAccount.accountNumber.ifBlank { "Set by Admin in Admin Panel" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepBlue
                        )
                        Text(
                            text = "Monthly Fee: ${ContactActions.formatPkr(adminAccount.monthlyFeePkr)} / month",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Emerald
                        )
                        if (adminAccount.instructions.isNotBlank()) {
                            Text(
                                text = adminAccount.instructions,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Last AI Payment Check Status
                if (driver.paymentAiStatus.isNotBlank()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = DeepBlue, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "AI Payment Check: ${driver.paymentAiStatus.replace("_", " ")} (${driver.paymentAiConfidence}%)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (driver.paymentAiSummary.isNotBlank()) {
                                Text(driver.paymentAiSummary, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Upload Payment Screenshot
                Text(
                    text = "Upload Payment Screenshot",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                if (screenshotPath.isNotBlank() && File(screenshotPath).exists()) {
                    AsyncImage(
                        model = File(screenshotPath),
                        contentDescription = "Uploaded payment screenshot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                }

                OutlinedButton(
                    onClick = {
                        pickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("payment_pick_screenshot_button")
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (screenshotPath.isNotBlank()) "Change Payment Screenshot" else "Choose Payment Screenshot")
                }

                OutlinedTextField(
                    value = txId,
                    onValueChange = { txId = it },
                    label = { Text("Transaction ID / TID (optional)") },
                    placeholder = { Text("e.g. 1234567890") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("payment_tx_id_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount Paid (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("payment_amount_input")
                )

                if (errorMsg != null) {
                    Text(errorMsg.orEmpty(), style = MaterialTheme.typography.bodySmall, color = DangerRed)
                }

                Button(
                    onClick = {
                        if (screenshotPath.isBlank() || !File(screenshotPath).exists()) {
                            errorMsg = "Please upload your payment screenshot first."
                            return@Button
                        }
                        val amount = amountText.toIntOrNull() ?: adminAccount.monthlyFeePkr
                        onSubmitScreenshot(screenshotPath, txId, amount)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("payment_submit_button")
                ) {
                    Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Submit Screenshot & Run AI Check", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
