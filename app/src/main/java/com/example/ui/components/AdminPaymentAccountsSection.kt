package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.ManagedPaymentAccount
import com.example.data.PendingPaymentProof
import com.example.ui.theme.FairGoAmberContainer
import com.example.ui.theme.FairGoAmberDark
import com.example.ui.theme.FairGoCoralSos
import com.example.ui.theme.FairGoInk
import com.example.ui.theme.FairGoInkMuted
import com.example.ui.theme.FairGoMint
import com.example.ui.theme.FairGoMintContainer
import com.example.ui.theme.FairGoMintDark
import com.example.ui.theme.FairGoSlateDeep
import com.example.ui.theme.FairGoSoftGrey
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminPaymentAccountsSection(
    accounts: List<ManagedPaymentAccount>,
    proofs: List<PendingPaymentProof>,
    onSaveAccounts: (List<ManagedPaymentAccount>) -> Unit,
    onApproveProof: (PendingPaymentProof) -> Unit,
    onRejectProof: (PendingPaymentProof) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingAccount by remember { mutableStateOf<ManagedPaymentAccount?>(null) }
    var addingNewAccount by remember { mutableStateOf(false) }
    var previewScreenshotPath by remember { mutableStateOf<String?>(null) }
    val pendingCount = remember(proofs) { proofs.count { it.status == "PENDING" } }
    val dateFmt = remember { SimpleDateFormat("dd MMM, h:mm a", Locale.US) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Admin Payment & Bank Accounts Manager
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.45f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            color = FairGoMintContainer,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                tint = FairGoMintDark,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Payment & Bank Accounts",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = FairGoInk
                            )
                            Text(
                                text = "JazzCash • EasyPaisa • Custom PK Banks • Cash",
                                style = MaterialTheme.typography.labelSmall,
                                color = FairGoInkMuted
                            )
                        }
                    }
                    Button(
                        onClick = { addingNewAccount = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FairGoSlateDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_add_payment_account_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Bank", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }

                accounts.forEach { acc ->
                    Surface(
                        color = if (acc.isEnabled) FairGoSoftGrey else MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (acc.isEnabled) FairGoMint.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                        imageVector = when (acc.type) {
                                            "CASH" -> Icons.Rounded.Payments
                                            "BANK" -> Icons.Rounded.AccountBalance
                                            else -> Icons.Rounded.AccountBalanceWallet
                                        },
                                        contentDescription = null,
                                        tint = if (acc.isEnabled) FairGoMintDark else FairGoInkMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = acc.providerName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = FairGoInk,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (acc.accountTitle.isNotBlank()) {
                                            Text(
                                                text = acc.accountTitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FairGoInkMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { editingAccount = acc },
                                        modifier = Modifier.testTag("admin_edit_acc_${acc.id}")
                                    ) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "Edit ${acc.providerName}",
                                            tint = FairGoSlateDeep,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Switch(
                                        checked = acc.isEnabled,
                                        onCheckedChange = { enabled ->
                                            onSaveAccounts(
                                                accounts.map {
                                                    if (it.id == acc.id) it.copy(isEnabled = enabled) else it
                                                }
                                            )
                                        },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = FairGoMint
                                        ),
                                        modifier = Modifier.testTag("admin_toggle_acc_${acc.id}")
                                    )
                                }
                            }
                            if (acc.accountNumber.isNotBlank()) {
                                Text(
                                    text = "Account / Mobile: ${acc.accountNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FairGoInk
                                )
                            }
                            if (acc.iban.isNotBlank()) {
                                Text(
                                    text = "IBAN: ${acc.iban}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FairGoInkMuted
                                )
                            }
                            if (acc.qrNote.isNotBlank()) {
                                Text(
                                    text = acc.qrNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = FairGoInkMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Admin Screenshot Review Queue
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(
                1.dp,
                if (pendingCount > 0) FairGoAmberDark.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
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
                        Icon(
                            Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = if (pendingCount > 0) FairGoAmberDark else FairGoMintDark
                        )
                        Text(
                            text = "Payment Screenshot Queue",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = FairGoInk
                        )
                    }
                    Surface(
                        color = if (pendingCount > 0) FairGoAmberContainer else FairGoMintContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (pendingCount > 0) "$pendingCount Pending" else "All Clear",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (pendingCount > 0) FairGoAmberDark else FairGoMintDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                if (proofs.isEmpty()) {
                    Text(
                        text = "No uploaded payment screenshots yet. When passengers or captains upload a proof from Wallet Top-Up, it appears here for one-tap approval.",
                        style = MaterialTheme.typography.bodySmall,
                        color = FairGoInkMuted
                    )
                } else {
                    proofs.forEach { proof ->
                        val isPending = proof.status == "PENDING"
                        val statusBg = when (proof.status) {
                            "APPROVED" -> FairGoMintContainer
                            "REJECTED" -> Color(0xFFFEE2E2)
                            else -> FairGoAmberContainer
                        }
                        val statusFg = when (proof.status) {
                            "APPROVED" -> FairGoMintDark
                            "REJECTED" -> FairGoCoralSos
                            else -> FairGoAmberDark
                        }

                        Surface(
                            color = FairGoSoftGrey,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isPending) FairGoAmberDark.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "PKR ${proof.amountPkr} • ${proof.methodLabel}",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = FairGoInk
                                        )
                                        Text(
                                            text = "Invoice: ${proof.invoiceNumber.ifBlank { "FG-PAY" }} • TID: ${proof.tid}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = FairGoSlateDeep
                                        )
                                        Text(
                                            text = "${proof.userName.ifBlank { proof.userEmail }} (${proof.userRole}) • ${dateFmt.format(Date(proof.createdAt))}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FairGoInkMuted
                                        )
                                        if (proof.note.isNotBlank()) {
                                            Text(
                                                text = "Note: ${proof.note}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = FairGoInkMuted
                                            )
                                        }
                                    }
                                    Surface(color = statusBg, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = proof.status,
                                            color = statusFg,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                if (proof.screenshotPath.isNotBlank() && File(proof.screenshotPath).exists()) {
                                    Surface(
                                        onClick = { previewScreenshotPath = proof.screenshotPath },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, FairGoMint.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AsyncImage(
                                                model = File(proof.screenshotPath),
                                                contentDescription = "Payment screenshot thumbnail",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                            )
                                            Column {
                                                Text(
                                                    text = "Payment Screenshot Attached",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = FairGoInk
                                                )
                                                Text(
                                                    text = "Tap to inspect full receipt",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = FairGoMintDark
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "No screenshot file attached (TID submitted manually).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = FairGoInkMuted
                                    )
                                }

                                if (isPending) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onRejectProof(proof) },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, FairGoCoralSos),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = FairGoCoralSos),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("admin_reject_proof_${proof.id}")
                                        ) {
                                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Reject", fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = { onApproveProof(proof) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = FairGoMint,
                                                contentColor = FairGoSlateDeep
                                            ),
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .height(48.dp)
                                                .testTag("admin_approve_proof_${proof.id}")
                                        ) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Approve Payment", fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (addingNewAccount || editingAccount != null) {
        val target = editingAccount
        PaymentAccountEditorDialog(
            initial = target,
            onDismiss = {
                addingNewAccount = false
                editingAccount = null
            },
            onSave = { saved ->
                val updated = if (target == null) {
                    accounts + saved
                } else {
                    accounts.map { if (it.id == target.id) saved else it }
                }
                onSaveAccounts(updated)
                addingNewAccount = false
                editingAccount = null
            },
            onDelete = if (target != null && accounts.size > 1) {
                {
                    onSaveAccounts(accounts.filterNot { it.id == target.id })
                    editingAccount = null
                }
            } else null
        )
    }

    previewScreenshotPath?.let { path ->
        AlertDialog(
            onDismissRequest = { previewScreenshotPath = null },
            title = { Text("Payment Screenshot Preview", fontWeight = FontWeight.Bold) },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FairGoSlateDeep),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = File(path),
                        contentDescription = "Full payment screenshot proof",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { previewScreenshotPath = null }) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PaymentAccountEditorDialog(
    initial: ManagedPaymentAccount?,
    onDismiss: () -> Unit,
    onSave: (ManagedPaymentAccount) -> Unit,
    onDelete: (() -> Unit)?
) {
    var type by remember(initial) { mutableStateOf(initial?.type ?: "BANK") }
    var providerName by remember(initial) { mutableStateOf(initial?.providerName ?: "") }
    var accountTitle by remember(initial) { mutableStateOf(initial?.accountTitle ?: "") }
    var accountNumber by remember(initial) { mutableStateOf(initial?.accountNumber ?: "") }
    var iban by remember(initial) { mutableStateOf(initial?.iban ?: "") }
    var qrNote by remember(initial) { mutableStateOf(initial?.qrNote ?: "") }

    val quickTypes = listOf("JAZZCASH" to "JazzCash", "EASYPAISA" to "EasyPaisa", "BANK" to "Bank", "CASH" to "Cash")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Payment / Bank Account" else "Edit ${initial.providerName}",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickTypes.forEach { (key, label) ->
                        FilterChip(
                            selected = type == key,
                            onClick = {
                                type = key
                                if (providerName.isBlank()) {
                                    providerName = when (key) {
                                        "JAZZCASH" -> "JazzCash"
                                        "EASYPAISA" -> "EasyPaisa"
                                        "CASH" -> "Cash Payment"
                                        else -> "Meezan Bank"
                                    }
                                }
                            },
                            label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = FairGoSlateDeep,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                OutlinedTextField(
                    value = providerName,
                    onValueChange = { providerName = it.take(40) },
                    label = { Text("Bank / Wallet Name *") },
                    placeholder = { Text("e.g., HBL, Bank AL Habib, Alfalah") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = accountTitle,
                    onValueChange = { accountTitle = it.take(60) },
                    label = { Text("Account Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (type != "CASH") {
                    OutlinedTextField(
                        value = accountNumber,
                        onValueChange = { accountNumber = it.take(36) },
                        label = { Text(if (type == "BANK") "Account Number" else "Mobile Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (type == "BANK") {
                    OutlinedTextField(
                        value = iban,
                        onValueChange = { iban = it.uppercase().take(34) },
                        label = { Text("IBAN (optional)") },
                        placeholder = { Text("PK00MEZN...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = qrNote,
                    onValueChange = { qrNote = it.take(120) },
                    label = { Text("QR / Transfer Instructions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        colors = ButtonDefaults.textButtonColors(contentColor = FairGoCoralSos),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Remove Account")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalId = initial?.id ?: "acc_${System.currentTimeMillis()}"
                    onSave(
                        ManagedPaymentAccount(
                            id = finalId,
                            type = type,
                            providerName = providerName.trim(),
                            accountTitle = accountTitle.trim(),
                            accountNumber = accountNumber.trim(),
                            iban = iban.trim(),
                            qrNote = qrNote.trim(),
                            isEnabled = initial?.isEnabled ?: true
                        )
                    )
                },
                enabled = providerName.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FairGoMint,
                    contentColor = FairGoSlateDeep
                )
            ) {
                Text("Save Account", fontWeight = FontWeight.ExtraBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
