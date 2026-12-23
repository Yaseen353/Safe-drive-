package com.example.ui.util

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedAudioClip(
    val encryptedFilePath: String,
    val durationSec: Int,
    val sha256Short: String,
    val recordedAt: Long
)

/**
 * In-Ride Encrypted Audio Safety Recorder ("Audio Blackbox").
 * Records trip audio locally via MediaRecorder, then encrypts the bytes with AES-256-GCM
 * and wipes the raw plaintext temp file immediately so only authorized safety review can read it.
 */
class AudioBlackboxRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var tempFile: File? = null
    private var startedAtMs: Long = 0L

    val isRecording: Boolean
        get() = recorder != null

    fun startRecording(): Boolean {
        if (recorder != null) return true
        return try {
            val dir = File(context.filesDir, "safety_audio").apply { mkdirs() }
            val rawFile = File(dir, "tmp_${System.currentTimeMillis()}.m4a")
            tempFile = rawFile
            val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mediaRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioChannels(1)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(24000) // ~3 KB/s lightweight AAC for fast 3G upload
                setOutputFile(rawFile.absolutePath)
                prepare()
                start()
            }
            recorder = mediaRecorder
            startedAtMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            releaseSilently()
            tempFile?.delete()
            tempFile = null
            false
        }
    }

    fun stopAndEncrypt(): EncryptedAudioClip? {
        val started = startedAtMs
        val raw = tempFile
        val durationSec = (((System.currentTimeMillis() - started) / 1000L).toInt()).coerceAtLeast(1)
        try {
            recorder?.stop()
        } catch (_: Exception) {
            // Short clip or hardware interruption
        } finally {
            releaseSilently()
        }
        tempFile = null
        if (raw == null || !raw.exists() || raw.length() <= 0L) {
            raw?.delete()
            return null
        }

        return try {
            val plaintext = raw.readBytes()
            val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
            val key = getOrCreateDeviceAudioKey()
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
            val ciphertext = cipher.doFinal(plaintext)

            val encFile = File(raw.parentFile, "blackbox_${System.currentTimeMillis()}.enc")
            encFile.outputStream().use { out ->
                out.write(iv)
                out.write(ciphertext)
            }
            // Securely discard raw plaintext recording
            raw.delete()
            val digestHex = AdminCryptoVault.sha256Hex(encFile.name + ":" + encFile.length())
            EncryptedAudioClip(
                encryptedFilePath = encFile.absolutePath,
                durationSec = durationSec,
                sha256Short = AdminCryptoVault.formatShortHash(digestHex),
                recordedAt = System.currentTimeMillis()
            )
        } catch (_: Exception) {
            raw.delete()
            null
        }
    }

    fun cancelRecording() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        } finally {
            releaseSilently()
        }
        tempFile?.delete()
        tempFile = null
    }

    private fun releaseSilently() {
        runCatching { recorder?.release() }
        recorder = null
    }

    private fun getOrCreateDeviceAudioKey(): SecretKeySpec {
        val prefs = context.getSharedPreferences("fairgo_blackbox_meta", Context.MODE_PRIVATE)
        val existingHex = prefs.getString("aes_key_hex", null)
        if (!existingHex.isNullOrBlank() && existingHex.length == 64) {
            val bytes = ByteArray(32) { i ->
                existingHex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
            return SecretKeySpec(bytes, "AES")
        }
        val keyGen = KeyGenerator.getInstance("AES").apply { init(256) }
        val keyBytes = keyGen.generateKey().encoded
        val hex = keyBytes.joinToString("") { "%02x".format(it) }
        prefs.edit().putString("aes_key_hex", hex).apply()
        return SecretKeySpec(keyBytes, "AES")
    }
}
