package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import java.io.OutputStream

object ExportHelper {

    fun shareTextWhatsAppOrChooser(context: Context, text: String, subject: String = "MY RIMUT - Riyadlul Muttaqien") {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "Bagikan melalui")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, "Tidak ada aplikasi berbagi yang tersedia", Toast.LENGTH_SHORT).show()
        }
    }

    fun writeCsv(context: Context, uri: Uri, headers: List<String>, rows: List<List<String>>): Boolean {
        return try {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                val sb = StringBuilder()
                sb.append(headers.joinToString(",") { escapeCsv(it) }).append("\n")
                rows.forEach { row ->
                    sb.append(row.joinToString(",") { escapeCsv(it) }).append("\n")
                }
                out.write(sb.toString().toByteArray(Charsets.UTF_8))
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return if (clean.contains(",") || clean.contains("\n") || clean.contains("\"")) "\"$clean\"" else clean
    }

    /**
     * Generates an official A4 PDF report with Pondok Pesantren Riyadlul Muttaqien header
     * and Bendahara / Pimpinan signature blocks.
     */
    fun writeReportPdf(
        context: Context,
        uri: Uri,
        reportTitle: String,
        periodLabel: String,
        officerName: String,
        rows: List<Pair<String, String>>
    ): Boolean {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val headerBg = Paint().apply { color = Color.parseColor("#0B4F3A") }
            val goldLine = Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 3f }
            val whiteTitle = Paint().apply { color = Color.WHITE; textSize = 18f; isFakeBoldText = true; isAntiAlias = true }
            val whiteSub = Paint().apply { color = Color.parseColor("#E6F4EE"); textSize = 11f; isAntiAlias = true }
            val darkTitle = Paint().apply { color = Color.parseColor("#16211C"); textSize = 15f; isFakeBoldText = true; isAntiAlias = true }
            val mutedPaint = Paint().apply { color = Color.parseColor("#53635B"); textSize = 10f; isAntiAlias = true }
            val bodyPaint = Paint().apply { color = Color.parseColor("#16211C"); textSize = 10.5f; isAntiAlias = true }
            val boldBody = Paint().apply { color = Color.parseColor("#16211C"); textSize = 10.5f; isFakeBoldText = true; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.parseColor("#DDD8CB"); strokeWidth = 1f }

            // Header Kop Lembaga
            canvas.drawRect(0f, 0f, 595f, 92f, headerBg)
            canvas.drawLine(0f, 92f, 595f, 92f, goldLine)
            canvas.drawText("PONDOK PESANTREN RIYADLUL MUTTAQIEN", 36f, 40f, whiteTitle)
            canvas.drawText("MY RIMUT — Manajemen Informasi Riyadlul Muttaqien (id.riyadlulmuttaqien.myrimut)", 36f, 60f, whiteSub)
            canvas.drawText("Dokumen Resmi • Format Laporan Indonesia", 36f, 77f, whiteSub)

            var y = 126f
            canvas.drawText(reportTitle, 36f, y, darkTitle)
            y += 18f
            canvas.drawText("Periode: $periodLabel   |   Dicetak: ${Formatters.nowTimestampLabel()}   |   Petugas: $officerName", 36f, y, mutedPaint)
            y += 14f
            canvas.drawLine(36f, y, 559f, y, linePaint)
            y += 22f

            rows.take(26).forEach { (label, value) ->
                canvas.drawText(label.take(46), 36f, y, boldBody)
                canvas.drawText(value.take(54), 260f, y, bodyPaint)
                y += 18f
                canvas.drawLine(36f, y - 6f, 559f, y - 6f, linePaint)
            }

            // Signature area
            val sigY = (y + 52f).coerceAtLeast(660f)
            canvas.drawText("Bendahara / Petugas,", 60f, sigY, mutedPaint)
            canvas.drawText("Mengetahui, Pimpinan Pesantren,", 360f, sigY, mutedPaint)
            canvas.drawText("( $officerName )", 60f, sigY + 62f, boldBody)
            canvas.drawText("( KH. M. Zainuddin )", 360f, sigY + 62f, boldBody)

            document.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
                document.writeTo(out)
            }
            document.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Generates an official multi-section A4 Student Report Card PDF (Rapor Perkembangan Santri)
     * ready for Wali Santri to save or share.
     */
    fun writeStudentReportCardPdf(
        context: Context,
        uri: Uri,
        studentName: String,
        nis: String,
        kelas: String,
        kelompokKajian: String,
        ustazName: String,
        waliName: String,
        periodeLabel: String,
        absensiSummary: String,
        penilaianRows: List<Triple<String, String, String>>,
        hafalanRows: List<Pair<String, String>>,
        pembinaanNotes: List<String>,
        keuanganRows: List<Pair<String, String>>
    ): Boolean {
        return try {
            val document = PdfDocument()
            val headerBg = Paint().apply { color = Color.parseColor("#0B4F3A") }
            val goldLine = Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 3f }
            val sectionBg = Paint().apply { color = Color.parseColor("#E6F4EE") }
            val whiteTitle = Paint().apply { color = Color.WHITE; textSize = 16f; isFakeBoldText = true; isAntiAlias = true }
            val whiteSub = Paint().apply { color = Color.parseColor("#E6F4EE"); textSize = 10f; isAntiAlias = true }
            val sectionTitle = Paint().apply { color = Color.parseColor("#0B4F3A"); textSize = 11.5f; isFakeBoldText = true; isAntiAlias = true }
            val bodyPaint = Paint().apply { color = Color.parseColor("#16211C"); textSize = 9.8f; isAntiAlias = true }
            val boldBody = Paint().apply { color = Color.parseColor("#16211C"); textSize = 9.8f; isFakeBoldText = true; isAntiAlias = true }
            val mutedPaint = Paint().apply { color = Color.parseColor("#53635B"); textSize = 9f; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.parseColor("#DDD8CB"); strokeWidth = 0.8f }

            var pageNum = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
            var canvas = page.canvas
            var y = 0f

            fun drawHeader() {
                canvas.drawRect(0f, 0f, 595f, 84f, headerBg)
                canvas.drawLine(0f, 84f, 595f, 84f, goldLine)
                canvas.drawText("PONDOK PESANTREN RIYADLUL MUTTAQIEN", 36f, 34f, whiteTitle)
                canvas.drawText("RAPOR PERKEMBANGAN SANTRI • MY RIMUT", 36f, 52f, whiteSub)
                canvas.drawText("Periode: $periodeLabel   |   Dicetak: ${Formatters.nowTimestampLabel()}", 36f, 69f, whiteSub)
                y = 106f
            }

            fun ensureSpace(needed: Float) {
                if (y + needed > 790f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNum).create())
                    canvas = page.canvas
                    drawHeader()
                }
            }

            fun drawSection(title: String) {
                ensureSpace(32f)
                canvas.drawRect(36f, y, 559f, y + 20f, sectionBg)
                canvas.drawText(title, 44f, y + 14f, sectionTitle)
                y += 30f
            }

            drawHeader()

            drawSection("A. IDENTITAS SANTRI")
            val idRows = listOf(
                "Nama Lengkap" to studentName,
                "NIS / Kelas" to "$nis  •  Kelas $kelas",
                "Kelompok Kajian" to kelompokKajian.ifBlank { "-" },
                "Ustaz Pembimbing" to ustazName.ifBlank { "-" },
                "Wali Santri" to waliName.ifBlank { "-" },
                "Rekap Kehadiran" to absensiSummary
            )
            idRows.forEach { (k, v) ->
                ensureSpace(16f)
                canvas.drawText(k, 40f, y, boldBody)
                canvas.drawText(": ${v.take(64)}", 170f, y, bodyPaint)
                y += 15f
            }
            y += 6f

            drawSection("B. PENILAIAN USTAZ & PERKEMBANGAN")
            if (penilaianRows.isEmpty()) {
                canvas.drawText("Belum ada catatan penilaian pada periode ini.", 40f, y, mutedPaint)
                y += 18f
            } else {
                penilaianRows.forEach { (judul, skor, catatan) ->
                    ensureSpace(22f)
                    canvas.drawText(judul.take(36), 40f, y, boldBody)
                    canvas.drawText(skor.take(28), 255f, y, sectionTitle)
                    canvas.drawText(catatan.take(38), 390f, y, mutedPaint)
                    y += 16f
                    canvas.drawLine(36f, y - 5f, 559f, y - 5f, linePaint)
                }
            }
            y += 6f

            drawSection("C. SETORAN & HAFALAN KITAB KUNING")
            if (hafalanRows.isEmpty()) {
                canvas.drawText("Belum ada setoran kitab yang tercatat.", 40f, y, mutedPaint)
                y += 18f
            } else {
                hafalanRows.take(20).forEach { (kitab, detail) ->
                    ensureSpace(16f)
                    canvas.drawText(kitab.take(40), 40f, y, boldBody)
                    canvas.drawText(detail.take(54), 255f, y, bodyPaint)
                    y += 15f
                    canvas.drawLine(36f, y - 5f, 559f, y - 5f, linePaint)
                }
            }
            y += 6f

            if (pembinaanNotes.isNotEmpty()) {
                drawSection("D. CATATAN PEMBINAAN & AKHLAK")
                pembinaanNotes.take(10).forEach { note ->
                    ensureSpace(16f)
                    canvas.drawText("• ${note.take(86)}", 42f, y, bodyPaint)
                    y += 15f
                }
                y += 6f
            }

            drawSection(if (pembinaanNotes.isNotEmpty()) "E. RINGKASAN KEUANGAN SANTRI" else "D. RINGKASAN KEUANGAN SANTRI")
            keuanganRows.forEach { (label, value) ->
                ensureSpace(16f)
                canvas.drawText(label.take(46), 40f, y, boldBody)
                canvas.drawText(value.take(44), 310f, y, bodyPaint)
                y += 15f
                canvas.drawLine(36f, y - 5f, 559f, y - 5f, linePaint)
            }

            ensureSpace(95f)
            val sigY = (y + 28f).coerceAtLeast(685f).coerceAtMost(730f)
            canvas.drawText("Ustaz Pembimbing,", 60f, sigY, mutedPaint)
            canvas.drawText("Mengetahui, Pimpinan Pesantren,", 360f, sigY, mutedPaint)
            canvas.drawText("( ${ustazName.ifBlank { "........................." }} )", 60f, sigY + 52f, boldBody)
            canvas.drawText("( KH. M. Zainuddin )", 360f, sigY + 52f, boldBody)

            document.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
                document.writeTo(out)
            }
            document.close()
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Generates a paginated A4 PDF directory report for the 6-group Exploration Data screen.
     */
    fun writeDirectoryPdf(
        context: Context,
        uri: Uri,
        reportTitle: String,
        subtitle: String,
        officerName: String,
        rows: List<Pair<String, String>>
    ): Boolean {
        return try {
            val document = PdfDocument()
            val headerBg = Paint().apply { color = Color.parseColor("#0B4F3A") }
            val goldLine = Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 3f }
            val whiteTitle = Paint().apply { color = Color.WHITE; textSize = 15f; isFakeBoldText = true; isAntiAlias = true }
            val whiteSub = Paint().apply { color = Color.parseColor("#E6F4EE"); textSize = 9.5f; isAntiAlias = true }
            val boldBody = Paint().apply { color = Color.parseColor("#16211C"); textSize = 9.5f; isFakeBoldText = true; isAntiAlias = true }
            val bodyPaint = Paint().apply { color = Color.parseColor("#16211C"); textSize = 9.2f; isAntiAlias = true }
            val mutedPaint = Paint().apply { color = Color.parseColor("#53635B"); textSize = 8.8f; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.parseColor("#DDD8CB"); strokeWidth = 0.8f }

            val chunked = if (rows.isEmpty()) listOf(emptyList()) else rows.chunked(32)
            chunked.forEachIndexed { idx, chunk ->
                val page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, idx + 1).create())
                val canvas = page.canvas
                canvas.drawRect(0f, 0f, 595f, 76f, headerBg)
                canvas.drawLine(0f, 76f, 595f, 76f, goldLine)
                canvas.drawText(reportTitle, 34f, 32f, whiteTitle)
                canvas.drawText("$subtitle • Hal. ${idx + 1}/${chunked.size}", 34f, 50f, whiteSub)
                canvas.drawText("Dicetak oleh: $officerName • ${Formatters.nowTimestampLabel()}", 34f, 65f, whiteSub)

                var y = 104f
                if (chunk.isEmpty()) {
                    canvas.drawText("Belum ada data pada kelompok ini.", 34f, y, mutedPaint)
                } else {
                    chunk.forEach { (primary, secondary) ->
                        canvas.drawText(primary.take(40), 34f, y, boldBody)
                        canvas.drawText(secondary.take(62), 235f, y, bodyPaint)
                        y += 20f
                        canvas.drawLine(34f, y - 6f, 561f, y - 6f, linePaint)
                    }
                }
                document.finishPage(page)
            }
            context.contentResolver.openOutputStream(uri)?.use { out: OutputStream ->
                document.writeTo(out)
            }
            document.close()
            true
        } catch (_: Exception) {
            false
        }
    }
}
