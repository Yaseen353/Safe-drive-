package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ui.components.FairGoLoadMoreButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import coil.compose.AsyncImage
import com.example.data.ManagedPaymentAccount
import com.example.data.UserPrefsState
import com.example.data.local.UserAccountEntity
import com.example.data.local.WalletTransactionEntity
import com.example.ui.theme.FairGoInk
import com.example.ui.theme.FairGoInkMuted
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintDark
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import com.example.ui.util.AdminCryptoVault
import com.example.ui.util.FairGoPrivacyUtils
import com.example.ui.util.TrialPolicy
import com.example.ui.util.VerificationMediaStorage
import com.example.ui.util.WalletLedgerCrypto
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@Composable
fun WalletScreen(
    userPrefs: UserPrefsState,
    account: UserAccountEntity?,
    allTransactions: List<WalletTransactionEntity>,
    onSubmitTopUp: (amountPkr: Int, paymentMethod: String, referenceCode: String, note: String) -> Unit,
    onOpenHelp: () -> Unit,
    onOpenSignIn: () -> Unit,
    activePaymentAccounts: List<ManagedPaymentAccount> = emptyList(),
    onSubmitTopUpWithProof: (
        amountPkr: Int,
        paymentMethod: String,
        referenceCode: String,
        invoiceNumber: String,
        screenshotPath: String,
        note: String
    ) -> Unit = { amt, method, ref, _, _, note -> onSubmitTopUp(amt, method, ref, note) },
    modifier: Modifier = Modifier
) {
    var showTopUpDialog by remember { mutableStateOf(false) }
    var visibleTxCount by remember { mutableIntStateOf(20) }

    val userEmail = userPrefs.userEmail.trim().lowercase()
    val myTransactions = remember(allTransactions, userEmail) {
        allTransactions.filter { it.userEmail.equals(userEmail, ignoreCase = true) }
    }
    val ledgerCheck = remember(myTransactions) {
        WalletLedgerCrypto.verifyLedgerIntegrity(myTransactions.filter { it.status == "APPROVED" })
    }
    val balancePkr = account?.walletBalancePkr ?: 0
    val trialActive = account?.let { TrialPolicy.isTrialActive(it.trialEndsAt, it.trialEnabled) } ?: true
    val trialDaysLeft = account?.let { TrialPolicy.daysRemaining(it.trialEndsAt, it.trialEnabled) } ?: 30
    val canAcceptWork = TrialPolicy.canAcceptWork(balancePkr, trialActive)
    val isPartnerRole = userPrefs.userRole == "DRIVER" || userPrefs.userRole == "OWNER"

    val dateFormatter = remember { SimpleDateFormat("dd MMM, h:mm a", Locale.US) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SafeRide Wallet",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (userPrefs.userRole == "OWNER") "Restaurant Balance & 2% Ledger"
                        else if (userPrefs.userRole == "DRIVER") "Driver Earnings & 2% Ledger"
                        else "Passenger Balance & Payments",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenHelp,
                    modifier = Modifier.testTag("wallet_help_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = "Help & Report Issue"
                    )
                }
            }
        }

        // Balance Hero Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF0D47A1), Color(0xFF047857))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Available Balance",
                                    color = Color.White.copy(alpha = 0.88f),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = if (trialActive) "0% Trial" else "2% Fee",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = "PKR %,d".format(balancePkr),
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )

                        // Free Trial Badge
                        Surface(
                            color = if (trialActive) Color(0xFFFEF3C7) else Color(0xFFFEE2E2),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (trialActive) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = if (trialActive) Color(0xFF92400E) else Color(0xFF991B1B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (trialActive) {
                                        "Free Trial Active: $trialDaysLeft Days Left (0% Commission)"
                                    } else {
                                        "Standard Plan: 2% Commission (Min PKR ${TrialPolicy.MIN_ACTIVE_WALLET_PKR})"
                                    },
                                    color = if (trialActive) Color(0xFF92400E) else Color(0xFF991B1B),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (userEmail.isBlank()) {
                            Button(
                                onClick = onOpenSignIn,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF0D47A1)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wallet_signin_button")
                            ) {
                                Text("Sign In to Use Wallet & Free Trial", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { showTopUpDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color(0xFF047857)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("wallet_topup_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Balance / Top Up (JazzCash, EasyPaisa, Bank)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Low 2% Community-First Note
        item {
            Surface(
                color = Color(0xFFECFDF5),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = Color(0xFF047857)
                    )
                    Column {
                        Text(
                            text = TrialPolicy.LOW_COMMISSION_BADGE,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF065F46)
                        )
                        Text(
                            text = "Every new user starts with 30 days 100% FREE. Even PKR 0 balance can accept rides & orders during the free trial!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF047857)
                        )
                    }
                }
            }
        }

        // Warning if trial expired & below PKR 50
        if (isPartnerRole && !canAcceptWork && userEmail.isNotBlank()) {
            item {
                Surface(
                    color = Color(0xFFFEF2F2),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0xFFEF4444)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFDC2626))
                        Text(
                            text = "Your 30-day free trial has ended and your wallet is below PKR ${TrialPolicy.MIN_ACTIVE_WALLET_PKR}. Please top up to accept new rides or orders.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF991B1B)
                        )
                    }
                }
            }
        }

        // Cryptographic SHA-256 Hash Chain Integrity Pill
        item {
            Surface(
                color = if (ledgerCheck.isValid) Color(0xFFEFF6FF) else Color(0xFFFEF2F2),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (ledgerCheck.isValid) Color(0xFF3B82F6).copy(alpha = 0.4f) else Color(0xFFEF4444)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (ledgerCheck.isValid) Icons.Rounded.Lock else Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = if (ledgerCheck.isValid) Color(0xFF1D4ED8) else Color(0xFFDC2626)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (ledgerCheck.isValid) "Tamper-Proof SHA-256 Wallet Ledger" else "Integrity Alert",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (ledgerCheck.isValid) Color(0xFF1E40AF) else Color(0xFF991B1B)
                        )
                        Text(
                            text = "${ledgerCheck.message} • Tip: ${ledgerCheck.tipHashShort}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (ledgerCheck.isValid) Color(0xFF1E3A8A) else Color(0xFFB91C1C)
                        )
                    }
                }
            }
        }

        // Ledger List Title
        item {
            Text(
                text = "Transaction History (${myTransactions.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (myTransactions.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "No wallet entries yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Top-ups, 2% commission deductions, and promotions appear here with SHA-256 verification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            val pagedTransactions = myTransactions.take(visibleTxCount)
            items(pagedTransactions, key = { it.id }) { tx ->
                val isCredit = tx.amountPkr >= 0
                val statusColor = when (tx.status) {
                    "APPROVED" -> Color(0xFF047857)
                    "REJECTED" -> Color(0xFFDC2626)
                    else -> Color(0xFFD97706)
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isCredit) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCredit) Icons.Rounded.ArrowDownward else Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = if (isCredit) Color(0xFF059669) else Color(0xFFDC2626),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tx.txType.replace("_", " "),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${tx.paymentMethod} • Ref: ${tx.referenceCode.ifBlank { "SYS" }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${dateFormatter.format(Date(tx.createdAt))} • Hash ${AdminCryptoVault.formatShortHash(tx.txHash)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (tx.note.isNotBlank()) {
                                Text(
                                    text = tx.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = (if (isCredit) "+" else "") + "PKR ${tx.amountPkr}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isCredit) Color(0xFF047857) else Color(0xFFDC2626)
                            )
                            Surface(
                                color = statusColor.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = tx.status,
                                    color = statusColor,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
            if (visibleTxCount < myTransactions.size) {
                item(key = "wallet_load_more_tx") {
                    FairGoLoadMoreButton(
                        shownCount = pagedTransactions.size,
                        totalCount = myTransactions.size,
                        labelPrefix = "Load More Transactions",
                        pageSize = 20,
                        tag = "wallet_load_more_tx_btn",
                        onLoadMore = { visibleTxCount += 20 }
                    )
                }
            }
        }
    }

    if (showTopUpDialog) {
        WalletTopUpDialog(
            activeAccounts = activePaymentAccounts.filter { it.isEnabled },
            onDismiss = { showTopUpDialog = false },
            onSubmit = { amount, method, ref, invoiceNo, screenshotPath, note ->
                onSubmitTopUpWithProof(amount, method, ref, invoiceNo, screenshotPath, note)
                showTopUpDialog = false
            }
        )
    }
}

@Composable
private fun WalletTopUpDialog(
    activeAccounts: List<ManagedPaymentAccount>,
    onDismiss: () -> Unit,
    onSubmit: (
        amountPkr: Int,
        method: String,
        txId: String,
        invoiceNumber: String,
        screenshotPath: String,
        note: String
    ) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    val selectableAccounts = remember(activeAccounts) {
        activeAccounts.filter { it.type != "CASH" }.ifEmpty {
            listOf(
                ManagedPaymentAccount("jc", "JAZZCASH", "JazzCash", "FairGo Official", "03XX-XXXXXXX", isEnabled = true),
                ManagedPaymentAccount("ep", "EASYPAISA", "EasyPaisa", "FairGo Official", "03XX-XXXXXXX", isEnabled = true),
                ManagedPaymentAccount("bk", "BANK", "Bank Transfer", "FairGo Technologies", "0000-0000000000", isEnabled = true)
            )
        }
    }
    var selectedAccountId by remember(selectableAccounts) { mutableStateOf(selectableAccounts.first().id) }
    val selectedAccount = selectableAccounts.firstOrNull { it.id == selectedAccountId } ?: selectableAccounts.first()
    val invoiceNumber = remember {
        val tail = (1000..9999).random()
        FairGoPrivacyUtils.invoiceNumber(tail.toLong(), System.currentTimeMillis())
    }
    var copiedNotice by remember { mutableStateOf<String?>(null) }
    var amountText by remember { mutableStateOf("1000") }
    var txId by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var screenshotPath by remember { mutableStateOf("") }
    var isSavingScreenshot by remember { mutableStateOf(false) }

    val screenshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isSavingScreenshot = true
                val saved = VerificationMediaStorage.savePickedImage(context, uri, "wallet_proof")
                if (saved != null) {
                    VerificationMediaStorage.deleteFileIfExists(screenshotPath)
                    screenshotPath = saved
                }
                isSavingScreenshot = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Add Balance / Upload Proof", fontWeight = FontWeight.ExtraBold, color = FairGoInk)
                Surface(color = FairGoMintContainer, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "Invoice: $invoiceNumber",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoMintDark,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Select an active FairGo account below, copy the number/IBAN, transfer the amount, then enter your TID & upload the screenshot.",
                    style = MaterialTheme.typography.bodySmall,
                    color = FairGoInkMuted
                )

                // Admin's active payment accounts
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    selectableAccounts.forEach { acc ->
                        val isSelected = acc.id == selectedAccount.id
                        Surface(
                            onClick = {
                                selectedAccountId = acc.id
                                copiedNotice = null
                            },
                            color = if (isSelected) FairGoMintContainer.copy(alpha = 0.5f) else FairGoSoftGrey,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) FairGoMint else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wallet_account_${acc.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = when (acc.type) {
                                                "BANK" -> Icons.Rounded.AccountBalance
                                                "CASH" -> Icons.Rounded.Payments
                                                else -> Icons.Rounded.AccountBalanceWallet
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) FairGoMintDark else FairGoInkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = acc.providerName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FairGoInk
                                        )
                                    }
                                    if (acc.accountNumber.isNotBlank() || acc.iban.isNotBlank()) {
                                        TextButton(
                                            onClick = {
                                                val copyValue = acc.iban.ifBlank { acc.accountNumber }
                                                clipboard.setText(AnnotatedString(copyValue))
                                                copiedNotice = "Copied ${acc.providerName}: $copyValue"
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                            modifier = Modifier.testTag("copy_acc_${acc.id}")
                                        ) {
                                            Icon(
                                                Icons.Rounded.ContentCopy,
                                                contentDescription = "Copy account",
                                                tint = FairGoMintDark,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Copy #", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = FairGoMintDark)
                                        }
                                    }
                                }
                                if (acc.accountTitle.isNotBlank()) {
                                    Text(
                                        text = "Title: ${acc.accountTitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FairGoInkMuted
                                    )
                                }
                                if (acc.accountNumber.isNotBlank()) {
                                    Text(
                                        text = acc.accountNumber,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FairGoSlateDeep
                                    )
                                }
                                if (acc.iban.isNotBlank()) {
                                    Text(
                                        text = "IBAN: ${acc.iban}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FairGoInkMuted
                                    )
                                }
                            }
                        }
                    }
                }

                copiedNotice?.let { msg ->
                    Text(
                        text = "✓ $msg",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = FairGoMintDark
                    )
                }

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw -> amountText = raw.filter { it.isDigit() }.take(7) },
                    label = { Text("Amount (PKR)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topup_amount_input")
                )
                OutlinedTextField(
                    value = txId,
                    onValueChange = { txId = it.take(36) },
                    label = { Text("Transaction ID (TID) *") },
                    placeholder = { Text("e.g. JC-839201948") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topup_txid_input")
                )

                // Upload Payment Screenshot Proof
                Surface(
                    onClick = {
                        screenshotPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    color = FairGoSoftGrey,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("topup_upload_screenshot_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (screenshotPath.isNotBlank() && File(screenshotPath).exists()) {
                            AsyncImage(
                                model = File(screenshotPath),
                                contentDescription = "Uploaded payment screenshot",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Screenshot Attached", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = FairGoMintDark)
                                com.example.ui.components.FairGoCompressionBadge(filePath = screenshotPath)
                                Text("Tap to replace receipt photo", style = MaterialTheme.typography.labelSmall, color = FairGoInkMuted)
                            }
                        } else {
                            Icon(Icons.Rounded.UploadFile, contentDescription = null, tint = FairGoMintDark, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isSavingScreenshot) "Saving screenshot..." else "Upload Payment Screenshot",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = FairGoInk
                                )
                                Text(
                                    text = "Admin verifies receipt before crediting wallet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FairGoInkMuted
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Sender Name / Note (optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull() ?: 0
                    onSubmit(amount, selectedAccount.providerName, txId, invoiceNumber, screenshotPath, note)
                },
                enabled = (amountText.toIntOrNull() ?: 0) >= 50 && txId.trim().length >= 4 && !isSavingScreenshot,
                colors = ButtonDefaults.buttonColors(
                    containerColor = FairGoMint,
                    contentColor = FairGoSlateDeep
                ),
                modifier = Modifier.testTag("topup_submit_button")
            ) {
                Text("Submit Proof", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
