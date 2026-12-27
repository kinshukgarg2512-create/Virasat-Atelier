package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.MasterjiTechPack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object TechPackPdfExporter {

    private const val PAGE_WIDTH = 595 // A4 width in pt
    private const val PAGE_HEIGHT = 842 // A4 height in pt
    private const val MARGIN = 40f
    private const val CONTENT_WIDTH = (PAGE_WIDTH - MARGIN * 2).toInt()

    private val COLOR_PARCHMENT = Color.parseColor("#F8F4EC")
    private val COLOR_BURGUNDY = Color.parseColor("#4A0E22")
    private val COLOR_GOLD = Color.parseColor("#C5A059")
    private val COLOR_EMERALD = Color.parseColor("#14453D")
    private val COLOR_INK = Color.parseColor("#1E1E1E")
    private val COLOR_MUTED = Color.parseColor("#5B5046")
    private val COLOR_CARD = Color.parseColor("#FDFBF6")

    suspend fun exportAndShare(context: Context, pack: MasterjiTechPack): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                val pdfFile = generatePdfFile(context, pack)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "Virasat Atelier Tech-Pack: ${pack.title}")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Bilingual Masterji Tech-Pack created in Virasat Atelier (Conceptualized & Directed by Kinshuk Garg)."
                    )
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(shareIntent, "Share Masterji Tech-Pack PDF").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun generatePdfFile(context: Context, pack: MasterjiTechPack): File {
        val doc = PdfDocument()
        var pageNum = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas
        var y = MARGIN

        fun paintBackground(c: Canvas) {
            val bgPaint = Paint().apply { color = COLOR_PARCHMENT }
            c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
            val borderPaint = Paint().apply {
                color = COLOR_GOLD
                style = Paint.Style.STROKE
                strokeWidth = 1.2f
            }
            c.drawRect(18f, 18f, PAGE_WIDTH - 18f, PAGE_HEIGHT - 18f, borderPaint)
        }

        fun paintFooter(c: Canvas, pNum: Int) {
            val fPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MUTED
                textSize = 9f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            }
            c.drawText(
                "Virasat Atelier · Conceptualized & Directed by Kinshuk Garg",
                MARGIN,
                PAGE_HEIGHT - 28f,
                fPaint
            )
            c.drawText(
                "Page $pNum",
                PAGE_WIDTH - MARGIN - 36f,
                PAGE_HEIGHT - 28f,
                fPaint
            )
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 56f) {
                paintFooter(canvas, pageNum)
                doc.finishPage(page)
                pageNum += 1
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create()
                page = doc.startPage(pageInfo)
                canvas = page.canvas
                paintBackground(canvas)
                y = MARGIN
            }
        }

        fun drawWrappedText(
            text: String,
            sizeSp: Float,
            color: Int,
            bold: Boolean = false,
            serif: Boolean = false,
            extraBottom: Float = 8f
        ) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = sizeSp
                this.color = color
                typeface = Typeface.create(
                    if (serif) Typeface.SERIF else Typeface.SANS_SERIF,
                    if (bold) Typeface.BOLD else Typeface.NORMAL
                )
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, CONTENT_WIDTH)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.18f)
                .build()
            ensureSpace(layout.height + extraBottom)
            canvas.save()
            canvas.translate(MARGIN, y)
            layout.draw(canvas)
            canvas.restore()
            y += layout.height + extraBottom
        }

        fun drawSectionHeader(title: String, accentColor: Int = COLOR_BURGUNDY) {
            ensureSpace(34f)
            val linePaint = Paint().apply {
                color = COLOR_GOLD
                strokeWidth = 1f
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                textSize = 12f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            y += 6f
            canvas.drawText(title.uppercase(), MARGIN, y + 12f, titlePaint)
            y += 18f
            canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            y += 10f
        }

        // --- PAGE 1 HEADER ---
        paintBackground(canvas)
        val bannerPaint = Paint().apply { color = COLOR_BURGUNDY }
        canvas.drawRoundRect(
            RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 86f),
            10f,
            10f,
            bannerPaint
        )
        val eyebrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_GOLD
            textSize = 9.5f
            letterSpacing = 0.16f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("VIRASAT ATELIER  ·  MASTERJI TECH-PACK", MARGIN + 18f, y + 24f, eyebrowPaint)

        val mainTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PARCHMENT
            textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(pack.title.take(44), MARGIN + 18f, y + 50f, mainTitlePaint)

        val creditPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EAD9B4")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }
        canvas.drawText(
            "Conceptualized & Directed by Kinshuk Garg  ·  ${pack.role}  ·  ${pack.occasion}",
            MARGIN + 18f,
            y + 70f,
            creditPaint
        )
        y += 104f

        // Palette Swatch Strip
        if (pack.paletteHexes.isNotEmpty()) {
            val swatchSize = 18f
            var sx = MARGIN
            val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_MUTED
                textSize = 9.5f
            }
            pack.paletteHexes.take(6).forEach { hex ->
                val pColor = try { Color.parseColor(hex) } catch (_: Exception) { COLOR_GOLD }
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pColor }
                val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = COLOR_GOLD
                    style = Paint.Style.STROKE
                    strokeWidth = 0.8f
                }
                canvas.drawRoundRect(RectF(sx, y, sx + swatchSize, y + swatchSize), 4f, 4f, fill)
                canvas.drawRoundRect(RectF(sx, y, sx + swatchSize, y + swatchSize), 4f, 4f, stroke)
                sx += swatchSize + 6f
            }
            canvas.drawText(
                "${pack.colorPaletteLabel}   |   ${pack.silhouette}",
                sx + 6f,
                y + 13f,
                labelPaint
            )
            y += 30f
        }

        // Locked Specs Box
        if (pack.tweakSummary.isNotBlank()) {
            val cardPaint = Paint().apply { color = COLOR_CARD }
            val strokePaint = Paint().apply {
                color = COLOR_GOLD
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
            val tPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_INK
                textSize = 9.5f
            }
            val specLayout = StaticLayout.Builder
                .obtain("LOCKED SPECIFICATIONS:  ${pack.tweakSummary}", 0, "LOCKED SPECIFICATIONS:  ${pack.tweakSummary}".length, tPaint, CONTENT_WIDTH - 20)
                .build()
            val boxH = specLayout.height + 16f
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH), 6f, 6f, cardPaint)
            canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxH), 6f, 6f, strokePaint)
            canvas.save()
            canvas.translate(MARGIN + 10f, y + 8f)
            specLayout.draw(canvas)
            canvas.restore()
            y += boxH + 14f
        }

        // Style Coach Notes
        drawSectionHeader("Couture Director Notes")
        drawWrappedText(pack.coachNotes, 10.5f, COLOR_INK, extraBottom = 10f)

        // Fabric Meterage & Aster
        if (pack.fabricMeterage.isNotEmpty()) {
            drawSectionHeader("Fabric Meterage & Lining (Aster)")
            pack.fabricMeterage.forEach { line ->
                drawWrappedText("•  $line", 10f, COLOR_INK, extraBottom = 4f)
            }
            y += 6f
        }

        // Embroidery Placement Map
        if (pack.embroideryMap.isNotEmpty()) {
            drawSectionHeader("Embroidery & Work Placement Map", COLOR_EMERALD)
            pack.embroideryMap.forEach { line ->
                drawWrappedText("◆  $line", 10f, COLOR_INK, extraBottom = 4f)
            }
            y += 6f
        }

        // Styling Checklist
        if (pack.stylingChecklist.isNotEmpty()) {
            drawSectionHeader("Styling, Drape & Footwear Balance")
            pack.stylingChecklist.forEach { line ->
                drawWrappedText("✓  $line", 10f, COLOR_INK, extraBottom = 4f)
            }
            y += 6f
        }

        // Bilingual Instructions
        drawSectionHeader("Tailor Cutting & Stitching — English Blueprint")
        drawWrappedText(pack.englishInstructions, 10f, COLOR_INK, extraBottom = 12f)

        drawSectionHeader("मास्टरजी के लिए सिलाई व कटिंग निर्देश (Simple Tailor Hindi)", COLOR_EMERALD)
        drawWrappedText(pack.hindiInstructions, 10.5f, COLOR_INK, extraBottom = 10f)

        paintFooter(canvas, pageNum)
        doc.finishPage(page)

        val outDir = File(context.cacheDir, "tech_packs").apply { mkdirs() }
        val safeName = pack.title.replace(Regex("[^a-zA-Z0-9]+"), "_").trim('_').take(40).ifBlank { "virasat_pack" }
        val file = File(outDir, "${safeName}_TechPack.pdf")
        FileOutputStream(file).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        return file
    }
}
