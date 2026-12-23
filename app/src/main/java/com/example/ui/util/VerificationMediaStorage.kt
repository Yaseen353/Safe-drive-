package com.example.ui.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object VerificationMediaStorage {
    private const val DOCS_DIR = "verification_docs"
    private const val MAX_DIMENSION = 1024
    const val MAX_IMAGE_BYTES = 150 * 1024 // Strictly under 150 KB for fast 3G/4G uploads
    const val MAX_VIDEO_BYTES = 2 * 1024 * 1024 // Strictly under 2 MB for 10s 480p safety clips

    fun createCameraPhotoTarget(context: Context, prefix: String): Pair<File, Uri> {
        val directory = File(context.filesDir, DOCS_DIR).apply { mkdirs() }
        val file = File(directory, "${prefix}_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    fun createLivenessVideoTarget(context: Context): Pair<File, Uri> {
        val directory = File(context.filesDir, DOCS_DIR).apply { mkdirs() }
        val file = File(directory, "liveness_video_${System.currentTimeMillis()}.mp4")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return file to uri
    }

    suspend fun extractVideoThumbnail(
        context: Context,
        videoPath: String
    ): String? = withContext(Dispatchers.IO) {
        val videoFile = File(videoPath)
        if (!videoFile.exists() || videoFile.length() == 0L) return@withContext null
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(videoFile.absolutePath)
            val bitmap = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L)
                ?: return@withContext null
            val directory = File(context.filesDir, DOCS_DIR).apply { mkdirs() }
            val ext = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) "webp" else "jpg"
            val thumbFile = File(directory, "liveness_thumb_${System.currentTimeMillis()}.$ext")
            writeCompressedUnderLimit(bitmap, thumbFile, MAX_IMAGE_BYTES)
            bitmap.recycle()
            thumbFile.absolutePath
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    /**
     * Automatically compresses picked images (CNIC, License, Payment Screenshots, Food Photos)
     * client-side to WebP/JPEG strictly under 150 KB for instant uploads on slow 3G/4G networks.
     */
    suspend fun savePickedImage(
        context: Context,
        sourceUri: Uri,
        prefix: String
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val directory = File(context.filesDir, DOCS_DIR).apply { mkdirs() }
            val useWebp = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
            val ext = if (useWebp) "webp" else "jpg"
            val destination = File(directory, "${prefix}_${System.currentTimeMillis()}.$ext")

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOptions)
            }

            val sampleSize = calculateInSampleSize(
                width = boundsOptions.outWidth,
                height = boundsOptions.outHeight,
                maxDimension = MAX_DIMENSION
            )

            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                BitmapFactory.decodeStream(input, null, decodeOptions)
            }

            if (decoded != null) {
                val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION)
                writeCompressedUnderLimit(scaled, destination, MAX_IMAGE_BYTES)
                if (scaled !== decoded) scaled.recycle()
                decoded.recycle()
                destination.absolutePath
            } else {
                // Fallback direct stream copy if bitmap decoding is unsupported for format.
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(destination).use { output ->
                        input.copyTo(output)
                    }
                }
                if (destination.exists() && destination.length() > 0L) {
                    destination.absolutePath
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    /**
     * Compresses an already-captured camera photo file in-place to WebP/JPEG under 150 KB.
     */
    suspend fun compressExistingImageFile(path: String): String = withContext(Dispatchers.IO) {
        val file = File(path)
        if (!file.exists() || file.length() <= MAX_IMAGE_BYTES) return@withContext path
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_DIMENSION)
            val decoded = BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply { inSampleSize = sample }
            ) ?: return@withContext path
            val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION)
            writeCompressedUnderLimit(scaled, file, MAX_IMAGE_BYTES)
            if (scaled !== decoded) scaled.recycle()
            decoded.recycle()
            file.absolutePath
        }.getOrDefault(path)
    }

    fun formatCompactSizeLabel(path: String): String {
        val file = File(path)
        if (!file.exists() || file.length() <= 0L) return ""
        val bytes = file.length()
        val ext = file.extension.uppercase(Locale.US).ifBlank { "FILE" }
        return if (bytes >= 1024L * 1024L) {
            String.format(Locale.US, "%.1f MB %s", bytes / (1024f * 1024f), ext)
        } else {
            val kb = (bytes / 1024L).coerceAtLeast(1L)
            "$kb KB $ext"
        }
    }

    fun deleteFileIfExists(path: String) {
        if (path.isBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
    }

    private fun writeCompressedUnderLimit(bitmap: Bitmap, destination: File, maxBytes: Int) {
        val format = when {
            destination.extension.equals("webp", ignoreCase = true) &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> Bitmap.CompressFormat.WEBP_LOSSY
            destination.extension.equals("webp", ignoreCase = true) -> {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            else -> Bitmap.CompressFormat.JPEG
        }

        val buffer = ByteArrayOutputStream()
        var working = bitmap
        var quality = 78
        while (true) {
            buffer.reset()
            working.compress(format, quality, buffer)
            if (buffer.size() <= maxBytes || quality <= 32) break
            quality -= 10
        }

        // If still slightly over 150 KB, step down dimensions by 25% and compress again
        var resizeAttempts = 0
        while (buffer.size() > maxBytes && resizeAttempts < 3) {
            val nextW = (working.width * 0.75f).toInt().coerceAtLeast(320)
            val nextH = (working.height * 0.75f).toInt().coerceAtLeast(320)
            val smaller = Bitmap.createScaledBitmap(working, nextW, nextH, true)
            if (working !== bitmap) working.recycle()
            working = smaller
            buffer.reset()
            working.compress(format, 42, buffer)
            resizeAttempts++
        }
        if (working !== bitmap) working.recycle()

        FileOutputStream(destination).use { out ->
            out.write(buffer.toByteArray())
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDimension) return bitmap
        val ratio = maxDimension.toFloat() / maxSide.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var inSampleSize = 1
        if (width > maxDimension || height > maxDimension) {
            val halfWidth = width / 2
            val halfHeight = height / 2
            while ((halfWidth / inSampleSize) >= maxDimension && (halfHeight / inSampleSize) >= maxDimension) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
