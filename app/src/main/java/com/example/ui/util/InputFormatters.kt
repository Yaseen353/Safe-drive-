package com.example.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Pure VisualTransformations for Pakistan mobile numbers (0315-1234567) and
 * CNIC numbers (41304-1234567-1). Using VisualTransformation keeps the underlying
 * field state purely numeric so IME composition, backspace, and cursor placement
 * stay glitch-free while showing dashes automatically (including right after 0315-).
 */
object InputFormatters {

    const val PK_PHONE_MAX_DIGITS = 11
    const val PK_CNIC_MAX_DIGITS = 13

    fun extractDigits(raw: String, maxDigits: Int): String =
        raw.filter { it.isDigit() }.take(maxDigits)

    fun formatPkPhone(raw: String): String {
        val d = extractDigits(raw, PK_PHONE_MAX_DIGITS)
        return when {
            d.length < 4 -> d
            else -> "${d.substring(0, 4)}-${d.substring(4)}"
        }
    }

    fun formatPkCnic(raw: String): String {
        val d = extractDigits(raw, PK_CNIC_MAX_DIGITS)
        return when {
            d.length < 5 -> d
            d.length < 12 -> "${d.substring(0, 5)}-${d.substring(5)}"
            else -> "${d.substring(0, 5)}-${d.substring(5, 12)}-${d.substring(12)}"
        }
    }

    val pkPhoneVisualTransformation = VisualTransformation { text ->
        val raw = text.text
        val formatted = formatPkPhone(raw)
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                val mapped = if (safe < 4) safe else safe + 1
                return mapped.coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, formatted.length)
                val mapped = if (safe <= 4) safe else safe - 1
                return mapped.coerceIn(0, raw.length)
            }
        }
        TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    val pkCnicVisualTransformation = VisualTransformation { text ->
        val raw = text.text
        val formatted = formatPkCnic(raw)
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                val mapped = when {
                    safe < 5 -> safe
                    safe < 12 -> safe + 1
                    else -> safe + 2
                }
                return mapped.coerceIn(0, formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, formatted.length)
                val mapped = when {
                    safe <= 5 -> safe
                    safe <= 13 -> safe - 1
                    else -> safe - 2
                }
                return mapped.coerceIn(0, raw.length)
            }
        }
        TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}
