package com.gks.koreanvisa.pdf

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import android.content.Intent
import android.net.Uri
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.pdf.buildPdfContent
import java.io.File

/**
 * Renders a [VisaApplication] to a multi-page A4 PDF. The *content* (which rows, in what order,
 * with which labels) comes from the framework-independent [buildPdfContent]; this class only lays
 * that content onto pages with [PdfDocument] + Canvas and handles pagination.
 */
object PdfGenerator {

    // A4 at 72 dpi.
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f
    private const val LABEL_WIDTH = 250f
    private const val LINE_HEIGHT = 14f

    private val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true }
    private val subtitlePaint = Paint().apply { textSize = 11f }
    private val headingPaint = Paint().apply { textSize = 12f; isFakeBoldText = true }
    private val labelPaint = Paint().apply { textSize = 8.5f; color = 0xFF555555.toInt() }
    private val valuePaint = Paint().apply { textSize = 9.5f; color = 0xFF000000.toInt() }
    private val footerPaint = Paint().apply { textSize = 8f; color = 0xFF888888.toInt() }

    /** Generates the PDF into the app's files/exports directory and returns the file. */
    fun generate(context: Context, application: VisaApplication, fileName: String): File {
        val content = buildPdfContent(application)
        val document = PdfDocument()

        val cursor = PageCursor(document)
        // Header on the first page.
        cursor.ensureStarted()
        cursor.centerText(content.title, titlePaint)
        cursor.centerText(content.subtitle, subtitlePaint)
        cursor.advance(8f)

        content.sections.forEach { section ->
            // Keep a section heading with at least one following row on the same page.
            cursor.ensureSpace(LINE_HEIGHT * 3)
            cursor.advance(6f)
            cursor.text(section.heading, headingPaint, MARGIN)
            cursor.advance(2f)
            section.fields.forEach { field ->
                cursor.fieldRow("${field.labelEn} / ${field.labelKo}", field.value)
            }
        }

        cursor.finishPage()

        val dir = File(context.filesDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.outputStream().use { document.writeTo(it) }
        document.close()
        return file
    }

    /** Builds a share intent (application/pdf) for a generated file via FileProvider. */
    fun shareIntent(context: Context, file: File): Intent {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /** Small helper that tracks the current page and vertical position, paginating as needed. */
    private class PageCursor(private val document: PdfDocument) {
        private var page: PdfDocument.Page? = null
        private var y = 0f
        private var pageNumber = 0

        fun ensureStarted() {
            if (page == null) startPage()
        }

        private fun startPage() {
            pageNumber++
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            page = document.startPage(info)
            y = MARGIN
        }

        fun finishPage() {
            page?.let {
                drawFooter(it)
                document.finishPage(it)
            }
            page = null
        }

        private fun drawFooter(p: PdfDocument.Page) {
            p.canvas.drawText(
                "Republic of Korea Visa Application Form — Page $pageNumber",
                MARGIN, PAGE_HEIGHT - 24f, footerPaint,
            )
        }

        fun ensureSpace(needed: Float) {
            ensureStarted()
            if (y + needed > PAGE_HEIGHT - MARGIN) {
                finishPage()
                startPage()
            }
        }

        fun advance(dy: Float) {
            y += dy
        }

        fun text(text: String, paint: Paint, x: Float) {
            ensureStarted()
            page!!.canvas.drawText(text, x, y, paint)
            y += LINE_HEIGHT
        }

        fun centerText(text: String, paint: Paint) {
            ensureStarted()
            val width = paint.measureText(text)
            page!!.canvas.drawText(text, (PAGE_WIDTH - width) / 2f, y, paint)
            y += LINE_HEIGHT + 2f
        }

        /** Draws a label / value row, wrapping the value and paginating as necessary. */
        fun fieldRow(label: String, value: String) {
            val valueLines = wrap(value.ifBlank { "—" }, valuePaint, PAGE_WIDTH - MARGIN - MARGIN - LABEL_WIDTH)
            val rowHeight = LINE_HEIGHT * maxOf(1, valueLines.size)
            ensureSpace(rowHeight)
            val startY = y
            page!!.canvas.drawText(clip(label, labelPaint, LABEL_WIDTH), MARGIN, startY, labelPaint)
            var vy = startY
            valueLines.forEach { line ->
                page!!.canvas.drawText(line, MARGIN + LABEL_WIDTH, vy, valuePaint)
                vy += LINE_HEIGHT
            }
            y = startY + rowHeight
        }

        private fun clip(text: String, paint: Paint, maxWidth: Float): String {
            if (paint.measureText(text) <= maxWidth) return text
            var t = text
            while (t.isNotEmpty() && paint.measureText("$t…") > maxWidth) t = t.dropLast(1)
            return "$t…"
        }

        private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
            if (text.isEmpty()) return listOf("")
            val words = text.split(" ")
            val lines = mutableListOf<String>()
            var current = StringBuilder()
            words.forEach { word ->
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) > maxWidth && current.isNotEmpty()) {
                    lines += current.toString()
                    current = StringBuilder(word)
                } else {
                    current = StringBuilder(candidate)
                }
            }
            if (current.isNotEmpty()) lines += current.toString()
            return lines.ifEmpty { listOf("") }
        }
    }
}
