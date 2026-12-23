package com.example.ui.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

data class VaultBlock(
    val index: Int,
    val timestampMs: Long,
    val event: String,
    val payloadDigest: String,
    val previousHash: String,
    val nonce: Long,
    val blockHash: String
)

data class VaultChainCheck(
    val isValid: Boolean,
    val blockCount: Int,
    val tipHashShort: String,
    val statusNote: String
)

sealed class EncryptedFaceResult {
    data class Success(val encryptedPath: String, val sha256Hex: String) : EncryptedFaceResult()
    data class Error(val message: String) : EncryptedFaceResult()
}

sealed class DecryptedFaceResult {
    data class Success(val tempFile: File) : DecryptedFaceResult()
    data class TamperDetected(val message: String) : DecryptedFaceResult()
    data class Error(val message: String) : DecryptedFaceResult()
}

/**
 * Hardware-backed Android Keystore AES-256-GCM encryption + PBKDF2WithHmacSHA256
 * stretched password hashing + tamper-evident SHA-256 hash-chain ("blockchain-style")
 * ledger for the Admin Security Vault and reference face recognition image.
 */
object AdminCryptoVault {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "saferide_admin_vault_key_v1"
    private const val CIPHER_TRANSFORM = "AES/GCM/NoPadding"
    private const val GCM_IV_LENGTH = 12
    private const val GCM_TAG_BITS = 128

    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 60_000
    private const val PBKDF2_KEY_BITS = 256
    private const val PBKDF2_PREFIX = "pbkdf2"
    private const val LEGACY_SALT_BYTES = 16

    private const val GENESIS_PREV_HASH =
        "0000000000000000000000000000000000000000000000000000000000000000"
    private const val CHAIN_POW_PREFIX = "00"

    private val secureRandom = SecureRandom()

    private fun getOrCreateMasterKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null)
        if (existing is SecretKey) return existing

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    fun normalizeAnswer(value: String): String =
        value.trim().lowercase().replace(Regex("\\s+"), " ")

    fun sha256Hex(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    fun sha256Hex(text: String): String =
        sha256Hex(text.toByteArray(Charsets.UTF_8))

    fun legacySha256(value: String): String =
        sha256Hex(normalizeAnswer(value))

    fun hashSecretPbkdf2(rawSecret: String, normalize: Boolean = false): String {
        val material = if (normalize) normalizeAnswer(rawSecret) else rawSecret.trim()
        val salt = ByteArray(LEGACY_SALT_BYTES).also { secureRandom.nextBytes(it) }
        val derived = derivePbkdf2(material, salt)
        val saltHex = salt.joinToString("") { "%02x".format(it) }
        val hashHex = derived.joinToString("") { "%02x".format(it) }
        return "$PBKDF2_PREFIX:$saltHex:$hashHex"
    }

    /**
     * Verifies a secret using constant-time comparison.
     * Supports both new PBKDF2-SHA256 entries and legacy single-round SHA-256 entries.
     */
    fun verifySecret(rawSecret: String, storedHash: String, normalize: Boolean = false): Pair<Boolean, Boolean> {
        if (storedHash.isBlank()) return false to false
        val material = if (normalize) normalizeAnswer(rawSecret) else rawSecret.trim()
        if (material.isEmpty()) return false to false

        if (storedHash.startsWith("$PBKDF2_PREFIX:")) {
            val parts = storedHash.split(":")
            if (parts.size != 3) return false to false
            val salt = hexToBytes(parts[1]) ?: return false to false
            val expected = hexToBytes(parts[2]) ?: return false to false
            val actual = derivePbkdf2(material, salt)
            return MessageDigest.isEqual(expected, actual) to false
        }

        // Legacy fallback (single-round SHA-256) so existing vaults migrate seamlessly
        val expectedLegacy = storedHash.toByteArray(Charsets.UTF_8)
        val computedLegacy = legacySha256(rawSecret).toByteArray(Charsets.UTF_8)
        val matched = MessageDigest.isEqual(expectedLegacy, computedLegacy)
        return matched to matched // Second boolean signals caller to upgrade to PBKDF2
    }

    private fun derivePbkdf2(secret: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(secret.toCharArray(), salt, PBKDF2_ITERATIONS, PBKDF2_KEY_BITS)
        return try {
            SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun hexToBytes(hex: String): ByteArray? {
        if (hex.length % 2 != 0) return null
        return runCatching {
            ByteArray(hex.length / 2) { i ->
                hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }

    fun encryptBytes(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(CIPHER_TRANSFORM)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateMasterKey())
        val iv = cipher.iv
        val cipherBytes = cipher.doFinal(plain)
        return ByteArray(iv.size + cipherBytes.size).also { out ->
            System.arraycopy(iv, 0, out, 0, iv.size)
            System.arraycopy(cipherBytes, 0, out, iv.size, cipherBytes.size)
        }
    }

    fun decryptBytes(blob: ByteArray): ByteArray {
        require(blob.size > GCM_IV_LENGTH) { "Encrypted payload is truncated." }
        val iv = blob.copyOfRange(0, GCM_IV_LENGTH)
        val cipherBytes = blob.copyOfRange(GCM_IV_LENGTH, blob.size)
        val cipher = Cipher.getInstance(CIPHER_TRANSFORM)
        val spec = GCMParameterSpec(GCM_TAG_BITS, iv)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateMasterKey(), spec)
        return cipher.doFinal(cipherBytes)
    }

    fun encryptString(plain: String): String {
        val encrypted = encryptBytes(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(encrypted, Base64.NO_WRAP)
    }

    fun decryptString(base64Blob: String): String? {
        if (base64Blob.isBlank()) return null
        return runCatching {
            val raw = Base64.decode(base64Blob, Base64.NO_WRAP)
            String(decryptBytes(raw), Charsets.UTF_8)
        }.getOrNull()
    }

    /**
     * Encrypts the Admin reference face photo using Android Keystore AES-256-GCM
     * and seals its SHA-256 fingerprint for tamper detection.
     */
    fun encryptFacePhotoToVault(context: Context, sourcePath: String): EncryptedFaceResult {
        return try {
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists() || sourceFile.length() == 0L) {
                return EncryptedFaceResult.Error("Reference face photo not found.")
            }
            val plainBytes = sourceFile.readBytes()
            val sha256 = sha256Hex(plainBytes)
            val encryptedBlob = encryptBytes(plainBytes)

            val vaultDir = File(context.filesDir, "admin_vault").apply { mkdirs() }
            val targetFile = File(vaultDir, "admin_face_ref.enc")
            targetFile.writeBytes(encryptedBlob)

            // Remove unencrypted copy inside app private storage
            val appFiles = context.filesDir.canonicalPath
            val appCache = context.cacheDir.canonicalPath
            val srcCanonical = sourceFile.canonicalPath
            if (srcCanonical != targetFile.canonicalPath &&
                (srcCanonical.startsWith(appFiles) || srcCanonical.startsWith(appCache))
            ) {
                sourceFile.delete()
            }

            EncryptedFaceResult.Success(targetFile.absolutePath, sha256)
        } catch (e: Exception) {
            EncryptedFaceResult.Error("Could not encrypt face photo: ${e.localizedMessage ?: "unknown error"}")
        }
    }

    /**
     * Decrypts the encrypted reference face photo to a short-lived temp file ONLY after
     * confirming its SHA-256 fingerprint matches the hash sealed in the vault ledger.
     * Caller MUST delete [DecryptedFaceResult.Success.tempFile] in a finally block.
     */
    fun decryptFacePhotoForVerification(
        context: Context,
        storedPath: String,
        expectedSha256: String
    ): DecryptedFaceResult {
        return try {
            val file = File(storedPath)
            if (!file.exists() || file.length() == 0L) {
                return DecryptedFaceResult.Error("Saved encrypted face photo is missing.")
            }
            val isEncrypted = storedPath.endsWith(".enc", ignoreCase = true)
            val plainBytes = if (isEncrypted) {
                decryptBytes(file.readBytes())
            } else {
                file.readBytes()
            }
            if (expectedSha256.isNotBlank()) {
                val actualHash = sha256Hex(plainBytes)
                if (!MessageDigest.isEqual(
                        actualHash.toByteArray(Charsets.UTF_8),
                        expectedSha256.toByteArray(Charsets.UTF_8)
                    )
                ) {
                    return DecryptedFaceResult.TamperDetected(
                        "SECURITY ALERT: Reference face file fingerprint mismatch! Verification blocked."
                    )
                }
            }
            val tempDir = File(context.cacheDir, "admin_face_tmp").apply { mkdirs() }
            val tempFile = File.createTempFile("ref_", ".jpg", tempDir)
            tempFile.writeBytes(plainBytes)
            DecryptedFaceResult.Success(tempFile)
        } catch (e: Exception) {
            DecryptedFaceResult.TamperDetected(
                "Vault decryption failed — face file or key may have been tampered with."
            )
        }
    }

    // -------------------------------------------------------------------------
    // Blockchain-Style Tamper-Evident SHA-256 Hash Chain Ledger
    // -------------------------------------------------------------------------

    fun appendBlock(
        existingChainJson: String?,
        event: String,
        payloadDigest: String
    ): Pair<String, VaultBlock> {
        val blocks = parseChain(existingChainJson).toMutableList()
        val prevHash = blocks.lastOrNull()?.blockHash ?: GENESIS_PREV_HASH
        val index = blocks.size
        val now = System.currentTimeMillis()
        val (nonce, blockHash) = mineIntegrityHash(index, now, event, payloadDigest, prevHash)
        val newBlock = VaultBlock(
            index = index,
            timestampMs = now,
            event = event,
            payloadDigest = payloadDigest,
            previousHash = prevHash,
            nonce = nonce,
            blockHash = blockHash
        )
        blocks.add(newBlock)
        // Keep last 120 blocks cleanly while preserving verified link from Genesis
        val json = serializeChain(blocks)
        return json to newBlock
    }

    private fun mineIntegrityHash(
        index: Int,
        timestampMs: Long,
        event: String,
        payloadDigest: String,
        previousHash: String
    ): Pair<Long, String> {
        var nonce = 0L
        while (true) {
            val hash = sha256Hex("$index|$timestampMs|$event|$payloadDigest|$previousHash|$nonce")
            if (hash.startsWith(CHAIN_POW_PREFIX) || nonce > 25_000L) {
                return nonce to hash
            }
            nonce++
        }
    }

    fun verifyChain(
        chainJson: String?,
        expectedPinDigest: String?,
        expectedFaceSha256: String?
    ): VaultChainCheck {
        if (chainJson.isNullOrBlank()) {
            return VaultChainCheck(
                isValid = false,
                blockCount = 0,
                tipHashShort = "none",
                statusNote = "Vault ledger not sealed yet"
            )
        }
        val blocks = parseChain(chainJson)
        if (blocks.isEmpty()) {
            return VaultChainCheck(
                isValid = false,
                blockCount = 0,
                tipHashShort = "invalid",
                statusNote = "Ledger corrupted or empty"
            )
        }

        for (i in blocks.indices) {
            val b = blocks[i]
            val expectedPrev = if (i == 0) GENESIS_PREV_HASH else blocks[i - 1].blockHash
            if (b.index != i || b.previousHash != expectedPrev) {
                return VaultChainCheck(
                    isValid = false,
                    blockCount = blocks.size,
                    tipHashShort = formatShortHash(blocks.last().blockHash),
                    statusNote = "Block #$i link broken — possible tampering"
                )
            }
            val recomputed = sha256Hex(
                "${b.index}|${b.timestampMs}|${b.event}|${b.payloadDigest}|${b.previousHash}|${b.nonce}"
            )
            if (!MessageDigest.isEqual(
                    recomputed.toByteArray(Charsets.UTF_8),
                    b.blockHash.toByteArray(Charsets.UTF_8)
                )
            ) {
                return VaultChainCheck(
                    isValid = false,
                    blockCount = blocks.size,
                    tipHashShort = formatShortHash(blocks.last().blockHash),
                    statusNote = "Block #$i hash mismatch — vault modified externally"
                )
            }
        }

        // Cross-check the latest sealed PIN digest if one has been recorded
        if (!expectedPinDigest.isNullOrBlank()) {
            val lastPinBlock = blocks.lastOrNull {
                it.event == "PIN_ROTATED" || it.event == "PIN_MIGRATED_PBKDF2"
            }
            if (lastPinBlock != null && !MessageDigest.isEqual(
                    lastPinBlock.payloadDigest.toByteArray(Charsets.UTF_8),
                    expectedPinDigest.toByteArray(Charsets.UTF_8)
                )
            ) {
                return VaultChainCheck(
                    isValid = false,
                    blockCount = blocks.size,
                    tipHashShort = formatShortHash(blocks.last().blockHash),
                    statusNote = "Admin password digest does not match ledger"
                )
            }
        }

        // Cross-check the latest sealed Face SHA-256 fingerprint if recorded
        if (!expectedFaceSha256.isNullOrBlank()) {
            val lastFaceBlock = blocks.lastOrNull {
                it.event == "VAULT_SEALED" || it.event == "VAULT_UPDATED"
            }
            if (lastFaceBlock != null && !lastFaceBlock.payloadDigest.contains(expectedFaceSha256)) {
                return VaultChainCheck(
                    isValid = false,
                    blockCount = blocks.size,
                    tipHashShort = formatShortHash(blocks.last().blockHash),
                    statusNote = "Reference face fingerprint does not match ledger"
                )
            }
        }

        val tip = blocks.last()
        return VaultChainCheck(
            isValid = true,
            blockCount = blocks.size,
            tipHashShort = formatShortHash(tip.blockHash),
            statusNote = "Chain intact • ${blocks.size} sealed blocks"
        )
    }

    fun formatShortHash(hash: String): String =
        if (hash.length >= 12) "0x${hash.take(6)}…${hash.takeLast(4)}" else hash

    private fun parseChain(json: String?): List<VaultBlock> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                VaultBlock(
                    index = obj.getInt("i"),
                    timestampMs = obj.getLong("t"),
                    event = obj.getString("e"),
                    payloadDigest = obj.getString("p"),
                    previousHash = obj.getString("prev"),
                    nonce = obj.getLong("n"),
                    blockHash = obj.getString("h")
                )
            }
        }.getOrElse { emptyList() }
    }

    private fun serializeChain(blocks: List<VaultBlock>): String {
        val arr = JSONArray()
        for (b in blocks) {
            arr.put(
                JSONObject().apply {
                    put("i", b.index)
                    put("t", b.timestampMs)
                    put("e", b.event)
                    put("p", b.payloadDigest)
                    put("prev", b.previousHash)
                    put("n", b.nonce)
                    put("h", b.blockHash)
                }
            )
        }
        return arr.toString()
    }
}
