package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Blockchain-inspired SHA-256 hash-chained wallet ledger entry.
 * Every top-up, 2% commission deduction, ad boost payment, and ride receipt
 * stores [previousHash] -> [txHash] so unauthorized edits are immediately detected.
 */
@Entity(
    tableName = "wallet_transactions",
    indices = [Index("userEmail"), Index("status"), Index("createdAt")]
)
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userEmail: String,
    val userName: String = "",
    val userRole: String = "PARENT", // "PARENT", "DRIVER", "OWNER"
    val txType: String, // "TOP_UP", "COMMISSION_RIDE", "COMMISSION_ORDER", "AD_BOOST", "RIDE_RECEIPT", "ADMIN_ADJUST"
    val amountPkr: Int, // Positive for credits/top-ups, negative for deductions
    val balanceAfterPkr: Int,
    val paymentMethod: String = "Wallet", // "JazzCash", "EasyPaisa", "Bank Transfer", "SafeRide Ledger"
    val referenceCode: String = "", // External Tx ID or Ride/Order Ref
    val note: String = "",
    val status: String = "APPROVED", // "PENDING", "APPROVED", "REJECTED"
    val previousHash: String,
    val txHash: String,
    val createdAt: Long = System.currentTimeMillis(),
    val reviewedAt: Long? = null
)
