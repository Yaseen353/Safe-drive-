package com.example.ui.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChildSafetyLogEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MonthlyPdfArchiver {
    private const val REPORTS_DIR = "reports"
    const val RETENTION_MS: Long = 30L * 24L * 60L * 60L * 1000L

    suspend fun createMonthlyReportPdf(
        context: Context,
        title: String,
        parentEmail: String,
        driverEmail: String,
        messages: List<ChatMessageEntity>,
        safetyLogs: List<ChildSafetyLogEntity>
    ): File = withContext(Dispatchers.IO) {
        val reportsDir = File(context.cacheDir, REPORTS_DIR).apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val pdfFile = File(reportsDir, "SafeRide_Monthly_Report_$stamp.pdf")

        val dateFormatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US)
        val document = PdfDocument()

        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        val margin = 40f
        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = 48f

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F4C81")
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#047857")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 10f
        }
        val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 9f
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - margin) {
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = 48f
            }
        }

        fun drawWrapped(text: String, paint: Paint, maxWidth: Float = pageWidth - margin * 2) {
            val words = text.split(" ")
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > maxWidth) {
                    ensureSpace(16f)
                    canvas.drawText(line, margin, y, paint)
                    y += 14f
                    line = word
                } else {
                    line = candidate
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(16f)
                canvas.drawText(line, margin, y, paint)
                y += 14f
            }
        }

        // Report Header
        canvas.drawText("SafeRide Pakistan — $title", margin, y, headerPaint)
        y += 20f
        drawWrapped("Generated: ${dateFormatter.format(Date())}", mutedPaint)
        drawWrapped("Parent Email: ${parentEmail.ifBlank { "Not specified" }}  |  Driver Email: ${driverEmail.ifBlank { "Not specified" }}", mutedPaint)
        drawWrapped("Retention Policy: In-app chat & safety pictures auto-delete after 30 days once archived to PDF.", mutedPaint)
        y += 14f

        // Child Safety Roll Call Section
        ensureSpace(28f)
        canvas.drawText("1. Daily Child Count & Safety Photo Logs (${safetyLogs.size})", margin, y, sectionPaint)
        y += 18f
        if (safetyLogs.isEmpty()) {
            drawWrapped("No daily child safety logs recorded in this period.", mutedPaint)
        } else {
            safetyLogs.forEach { log ->
                ensureSpace(36f)
                val photoNote = if (log.photoPath.isNotBlank()) " [Safety Photo Attached]" else " [No Photo]"
                drawWrapped(
                    "• ${log.dateKey} (${log.phase} @ ${log.timeLabel}) — Driver: ${log.driverName} | Safe: ${log.countedChildren}/${log.expectedCount}$photoNote",
                    bodyPaint
                )
                if (log.note.isNotBlank()) {
                    drawWrapped("   Note: ${log.note}", mutedPaint)
                }
                y += 4f
            }
        }

        y += 14f

        // Chat History Section
        ensureSpace(28f)
        canvas.drawText("2. In-App Chat History (${messages.size} messages)", margin, y, sectionPaint)
        y += 18f
        if (messages.isEmpty()) {
            drawWrapped("No chat messages recorded in this period.", mutedPaint)
        } else {
            messages.forEach { msg ->
                ensureSpace(34f)
                val timeStr = dateFormatter.format(Date(msg.createdAt))
                val photoTag = if (msg.photoPath.isNotBlank()) " [Photo Attached]" else ""
                drawWrapped("[$timeStr] ${msg.senderName} (${msg.senderRole})$photoTag:", mutedPaint)
                drawWrapped("   ${msg.messageText.ifBlank { "(Photo message)" }}", bodyPaint)
                y += 4f
            }
        }

        document.finishPage(page)
        FileOutputStream(pdfFile).use { out ->
            document.writeTo(out)
        }
        document.close()
        pdfFile
    }
}
