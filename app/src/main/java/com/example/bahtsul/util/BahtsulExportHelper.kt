package com.example.bahtsul.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.bahtsul.data.BahtsulDecision
import com.example.bahtsul.data.DecisionStatus
import com.example.bahtsul.data.MazhabOption
import java.io.OutputStreamWriter

object BahtsulExportHelper {

    fun writeDecisionPdf(
        context: Context,
        uri: Uri,
        decision: BahtsulDecision
    ): Boolean = runCatching {
        val doc = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842
        val margin = 42f
        val contentWidth = (pageWidth - margin * 2).toInt()

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.rgb(11, 79, 58)
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 96f, headerPaint)

        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 15f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            isAntiAlias = true
        }
        val subPaint = Paint().apply {
            color = Color.rgb(240, 223, 158)
            textSize = 10f
            isAntiAlias = true
        }
        canvas.drawText("PONDOK PESANTREN RIYADLUL MUTTAQIEN", margin, 36f, titlePaint)
        canvas.drawText("LEMBAGA BAHTSUL MASAIL • DOKUMEN KEPUTUSAN RESMI", margin, 56f, subPaint)
        canvas.drawText(
            "Nomor: ${decision.documentNumber.ifBlank { "-" }}  |  Status: ${DecisionStatus.fromCode(decision.status).label}",
            margin, 76f, subPaint
        )

        var y = 122f
        val bodyPaint = TextPaint().apply {
            color = Color.rgb(22, 33, 28)
            textSize = 10.5f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = Color.rgb(11, 79, 58)
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
        }

        fun drawWrapped(text: String) {
            if (text.isBlank()) return
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, bodyPaint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.15f)
                .build()
            canvas.save()
            canvas.translate(margin, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + 12f
        }

        fun drawSection(heading: String, body: String) {
            if (y > pageHeight - 100f) return
            canvas.drawText(heading, margin, y, sectionPaint)
            y += 6f
            canvas.drawLine(margin, y, pageWidth - margin, y, Paint().apply {
                color = Color.rgb(212, 175, 55)
                strokeWidth = 1f
            })
            y += 14f
            drawWrapped(body.ifBlank { "-" })
        }

        drawSection("JUDUL PERMASALAHAN (${MazhabOption.fromCode(decision.mazhab).label})", decision.title)
        drawSection("RINGKASAN WAQI'AH / MASALAH", decision.problemSummary)
        drawSection("RUMUSAN / KEPUTUSAN", decision.conclusionText)
        drawSection("RUJUKAN & IBARAT KITAB", decision.ibaratReferences)
        if (decision.discussionNotes.isNotBlank()) {
            drawSection("CATATAN MUSYAWARAH", decision.discussionNotes)
        }
        if (decision.pimpinanDirection.isNotBlank()) {
            drawSection("ARAHAN PIMPINAN", decision.pimpinanDirection)
        }

        val sigY = (pageHeight - 96f).coerceAtLeast(y + 18f)
        canvas.drawLine(margin, sigY - 12f, pageWidth - margin, sigY - 12f, Paint().apply {
            color = Color.rgb(221, 216, 203)
            strokeWidth = 1f
        })
        val sigText = if (decision.status == DecisionStatus.DISAHKAN.code || decision.status == DecisionStatus.DIARSIPKAN.code) {
            "Disahkan resmi oleh: ${decision.ratifiedByName.ifBlank { "Pimpinan" }} pada ${decision.ratifiedAtLabel.ifBlank { "-" }}"
        } else {
            "STATUS: ${DecisionStatus.fromCode(decision.status).label.uppercase()} — BELUM MERUPAKAN KEPUTUSAN RESMI"
        }
        canvas.drawText(sigText, margin, sigY + 10f, bodyPaint)
        canvas.drawText("Dicetak dari MY RIMUT BAHTSUL MASAIL AI 3D", margin, sigY + 28f, Paint().apply {
            color = Color.rgb(83, 99, 91)
            textSize = 9f
            isAntiAlias = true
        })

        doc.finishPage(page)
        context.contentResolver.openOutputStream(uri)?.use { out ->
            doc.writeTo(out)
        } ?: error("Tidak dapat membuka berkas tujuan.")
        doc.close()
        true
    }.getOrDefault(false)

    fun writeDecisionsCsv(
        context: Context,
        uri: Uri,
        decisions: List<BahtsulDecision>
    ): Boolean = runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                writer.write("\uFEFF") // UTF-8 BOM for Excel compatibility
                writer.write("No Dokumen,Judul,Mazhab,Status,Pengesah,Tanggal Pengesahan,Rumusan\n")
                decisions.forEach { d ->
                    fun esc(v: String) = "\"${v.replace("\"", "\"\"").replace("\n", " ")}\""
                    writer.write(
                        listOf(
                            esc(d.documentNumber),
                            esc(d.title),
                            esc(MazhabOption.fromCode(d.mazhab).label),
                            esc(DecisionStatus.fromCode(d.status).label),
                            esc(d.ratifiedByName),
                            esc(d.ratifiedAtLabel),
                            esc(d.conclusionText)
                        ).joinToString(",") + "\n"
                    )
                }
            }
        } ?: error("Tidak dapat membuka berkas tujuan.")
        true
    }.getOrDefault(false)
}
