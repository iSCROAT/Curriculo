package com.iscroat.vitae.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.withTranslation
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.ResumeStyle
import com.iscroat.vitae.data.TemplateLayout
import com.iscroat.vitae.data.TemplateSpec
import com.iscroat.vitae.domain.Dates
import java.io.File
import java.io.FileOutputStream

/**
 * Exportador de PDF nativo (android.graphics.pdf), offline e sem dependências externas.
 * Estratégia: medir cada bloco de texto com StaticLayout, paginar por coluna e só então
 * desenhar — assim nenhum dado do usuário é cortado entre páginas.
 */
object PdfExporter {
    const val PAGE_W = 595
    const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val BOTTOM = PAGE_H - MARGIN

    fun export(context: Context, resume: Resume, spec: TemplateSpec): File {
        val doc = PdfDocument()
        try {
            PageLayout(doc, resume, spec, loadPhoto(context, resume)).render()
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "${ExportNames.base(resume)}_${spec.id.name.lowercase()}.pdf")
            FileOutputStream(file).use { doc.writeTo(it) }
            return file
        } finally {
            doc.close()
        }
    }

    private fun loadPhoto(context: Context, resume: Resume): Bitmap? {
        if (resume.photoPath.isBlank()) return null
        val f = File(context.filesDir, "photos/${resume.photoPath}")
        if (!f.exists()) return null
        return runCatching { BitmapFactory.decodeFile(f.absolutePath) }.getOrNull()
    }

    // ---- Blocos de layout -------------------------------------------------------------

    private sealed class Op {
        abstract val height: Float
    }

    private class TextOp(
        val text: String,
        paint: TextPaint,
        width: Float,
        val indent: Float = 0f,
        gap: Float = 3f,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
    ) : Op() {
        val layout: StaticLayout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, (width - indent).toInt().coerceAtLeast(1))
            .setAlignment(align)
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .build()
        override val height: Float = layout.height + gap
    }

    private class GapOp(override val height: Float) : Op()

    private class RuleOp(val color: Int, val width: Float) : Op() {
        override val height: Float = 10f
    }

    private class PageLayout(
        val doc: PdfDocument,
        val r: Resume,
        val spec: TemplateSpec,
        val photo: Bitmap?,
    ) {
        val accent: Int = ResumeStyle.accent(r, spec).toInt()
        val serif: Boolean = ResumeStyle.serif(r, spec)
        val body: Int = Color.parseColor("#1F2937")
        val muted: Int = Color.parseColor("#6B7280")

        fun tp(size: Float, color: Int, bold: Boolean = false, italic: Boolean = false, spacing: Float = 0f): TextPaint {
            val p = TextPaint(Paint.ANTI_ALIAS_FLAG)
            p.textSize = size
            p.color = color
            val style = when {
                bold && italic -> Typeface.BOLD_ITALIC
                bold -> Typeface.BOLD
                italic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            val family = if (serif) Typeface.SERIF else Typeface.create("sans-serif", Typeface.NORMAL)
            p.typeface = Typeface.create(family, style)
            p.letterSpacing = spacing
            return p
        }

        fun fill(color: Int): Paint = Paint().apply { this.color = color }

        fun section(title: String, width: Float, color: Int = accent): MutableList<Op> =
            mutableListOf(TextOp(title.uppercase(), tp(10.5f, color, bold = true, spacing = 0.12f), width, gap = 5f))

        fun contactOps(width: Float, color: Int): List<Op> {
            val p = r.personal
            val ops = section("Contato", width, color)
            listOf(p.email, p.phone, p.city, p.address, p.linkedin, p.website)
                .filter { it.isNotBlank() }
                .forEach { ops += TextOp(it, tp(9.5f, color), width, gap = 3f) }
            return ops
        }

        fun skillsOps(width: Float, color: Int, perLine: Boolean): List<Op> {
            if (r.skills.isEmpty()) return emptyList()
            val ops = section("Habilidades", width, color)
            if (perLine) {
                r.skills.forEach { ops += TextOp("•  $it", tp(9.5f, color), width, gap = 2f) }
            } else {
                ops += TextOp(r.skills.joinToString("  •  "), tp(9.5f, color), width, gap = 4f)
            }
            return ops
        }

        fun languagesOps(width: Float, color: Int): List<Op> {
            if (r.languages.isEmpty()) return emptyList()
            val ops = section("Idiomas", width, color)
            r.languages.filter { it.name.isNotBlank() }.forEach {
                ops += TextOp("${it.name} — ${it.level}", tp(9.5f, color), width, gap = 2f)
            }
            return ops
        }

        fun summaryOps(width: Float): List<Op> {
            if (r.summary.isBlank()) return emptyList()
            return section("Resumo profissional", width) +
                TextOp(r.summary, tp(10f, body), width, gap = 8f)
        }

        fun experienceOps(width: Float): List<Op> {
            if (r.experiences.isEmpty()) return emptyList()
            val ops = section("Experiência profissional", width)
            r.experiences.forEach { e ->
                ops += TextOp(e.role.ifBlank { "Cargo" }, tp(11f, body, bold = true), width, gap = 1f)
                val meta = listOf(e.company, e.location, Dates.period(e.start, e.end, e.current))
                    .filter { it.isNotBlank() }.joinToString("  ·  ")
                if (meta.isNotBlank()) ops += TextOp(meta, tp(9.5f, muted), width, gap = 3f)
                e.bullets.filter { it.isNotBlank() }.forEach { b ->
                    ops += TextOp("•  $b", tp(10f, body), width, indent = 10f, gap = 3f)
                }
                ops += GapOp(8f)
            }
            return ops
        }

        fun educationOps(width: Float, color: Int = body): List<Op> {
            if (r.education.isEmpty()) return emptyList()
            val ops = section("Formação acadêmica", width, if (color == Color.WHITE) Color.WHITE else accent)
            r.education.forEach { e ->
                ops += TextOp(e.degree.ifBlank { "Curso" }, tp(10.5f, color, bold = true), width, gap = 1f)
                val meta = listOf(e.institution, Dates.period(e.start, e.end, e.current))
                    .filter { it.isNotBlank() }.joinToString("  ·  ")
                if (meta.isNotBlank()) ops += TextOp(meta, tp(9.5f, if (color == Color.WHITE) Color.parseColor("#E6FFFA") else muted), width, gap = 3f)
                ops += GapOp(5f)
            }
            return ops
        }

        fun paginate(ops: List<Op>, startFirst: Float, startLater: Float): List<List<Pair<Op, Float>>> {
            val pages = mutableListOf<MutableList<Pair<Op, Float>>>()
            var current = mutableListOf<Pair<Op, Float>>()
            pages.add(current)
            var y = startFirst
            for (op in ops) {
                if (y + op.height > BOTTOM && current.isNotEmpty()) {
                    current = mutableListOf()
                    pages.add(current)
                    y = startLater
                }
                current.add(op to y)
                y += op.height
            }
            return pages
        }

        fun drawOps(canvas: Canvas, slice: List<Pair<Op, Float>>?, x: Float) {
            slice ?: return
            for ((op, y) in slice) {
                when (op) {
                    is TextOp -> canvas.withTranslation(x + op.indent, y) { op.layout.draw(this) }
                    is RuleOp -> canvas.drawRect(x, y + 4f, x + op.width, y + 5f, fill(op.color))
                    is GapOp -> Unit
                }
            }
        }

        fun drawStatic(canvas: Canvas, text: String, paint: TextPaint, x: Float, y: Float, width: Float, align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL) {
            if (text.isBlank()) return
            val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt())
                .setAlignment(align).setIncludePad(false).build()
            canvas.withTranslation(x, y) { layout.draw(this) }
        }

        fun drawPhoto(canvas: Canvas, bmp: Bitmap, cx: Float, cy: Float, radius: Float, circle: Boolean) {
            val scale = (radius * 2) / minOf(bmp.width, bmp.height).toFloat()
            val m = Matrix()
            m.setScale(scale, scale)
            m.postTranslate(cx - bmp.width * scale / 2, cy - bmp.height * scale / 2)
            val shader = BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            shader.setLocalMatrix(m)
            val p = Paint(Paint.ANTI_ALIAS_FLAG)
            p.shader = shader
            if (circle) canvas.drawCircle(cx, cy, radius, p)
            else canvas.drawRoundRect(RectF(cx - radius, cy - radius, cx + radius, cy + radius), 8f, 8f, p)
        }

        fun chrome(canvas: Canvas, pageIndex: Int) {
            when (spec.layout) {
                TemplateLayout.TWO_COLUMN_LEFT -> if (pageIndex == 0) {
                    canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 110f, fill(accent))
                    val nameW = PAGE_W - 2 * MARGIN - (if (photo != null) 84f else 0f)
                    drawStatic(canvas, r.personal.fullName.ifBlank { "Seu nome" }, tp(24f, Color.WHITE, bold = true), MARGIN, 36f, nameW)
                    drawStatic(canvas, r.personal.jobTitle, tp(12f, Color.parseColor("#D7E3F7")), MARGIN, 72f, nameW)
                    if (photo != null) drawPhoto(canvas, photo, PAGE_W - MARGIN - 32f, 55f, 32f, circle = false)
                }
                TemplateLayout.SIDEBAR -> {
                    canvas.drawRect(0f, 0f, 190f, PAGE_H.toFloat(), fill(accent))
                    if (photo != null && pageIndex == 0) drawPhoto(canvas, photo, 95f, 64f, 36f, circle = true)
                }
                TemplateLayout.SINGLE_CENTERED -> {
                    if (photo != null && pageIndex == 0) drawPhoto(canvas, photo, PAGE_W / 2f, 64f, 36f, circle = true)
                }
                else -> Unit
            }
        }

        fun render() {
            when (spec.layout) {
                TemplateLayout.TWO_COLUMN_LEFT -> renderColumns(sidebar = false)
                TemplateLayout.SIDEBAR -> renderColumns(sidebar = true)
                TemplateLayout.SINGLE_CENTERED -> renderSingle(centered = true)
                TemplateLayout.SINGLE_PLAIN -> renderSingle(centered = false)
            }
        }

        private fun renderColumns(sidebar: Boolean) {
            val leftX = if (sidebar) 24f else MARGIN
            val leftW = if (sidebar) 142f else 176f
            val rightX = if (sidebar) 214f else MARGIN + 196f
            val rightW = PAGE_W - rightX - MARGIN
            val leftColor = if (sidebar) Color.WHITE else body
            val leftStart = if (sidebar) (if (photo != null) 128f else 44f) else 130f
            val rightStart = if (sidebar) 44f else 130f

            val leftOps = mutableListOf<Op>().apply {
                addAll(contactOps(leftW, leftColor))
                addAll(skillsOps(leftW, leftColor, perLine = true))
                addAll(languagesOps(leftW, leftColor))
                addAll(educationOps(leftW, leftColor))
            }
            val rightOps = mutableListOf<Op>().apply {
                if (sidebar) {
                    add(TextOp(r.personal.fullName.ifBlank { "Seu nome" }, tp(22f, accent, bold = true), rightW, gap = 2f))
                    if (r.personal.jobTitle.isNotBlank()) add(TextOp(r.personal.jobTitle, tp(12f, muted), rightW, gap = 12f))
                }
                addAll(summaryOps(rightW))
                addAll(experienceOps(rightW))
            }

            val leftPages = paginate(leftOps, leftStart, MARGIN)
            val rightPages = paginate(rightOps, rightStart, MARGIN)
            val total = maxOf(leftPages.size, rightPages.size, 1)
            for (i in 0 until total) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, i + 1).create())
                chrome(page.canvas, i)
                drawOps(page.canvas, leftPages.getOrNull(i), leftX)
                drawOps(page.canvas, rightPages.getOrNull(i), rightX)
                doc.finishPage(page)
            }
        }

        private fun renderSingle(centered: Boolean) {
            val width = PAGE_W - 2 * MARGIN
            val align = if (centered) Layout.Alignment.ALIGN_CENTER else Layout.Alignment.ALIGN_NORMAL
            val ops = mutableListOf<Op>().apply {
                add(TextOp(r.personal.fullName.ifBlank { "Seu nome" }, tp(if (centered) 26f else 20f, if (centered) accent else body, bold = true), width, gap = 2f, align = align))
                if (r.personal.jobTitle.isNotBlank()) {
                    add(TextOp(r.personal.jobTitle, tp(12f, muted, italic = centered), width, gap = 6f, align = align))
                }
                val contact = listOf(r.personal.email, r.personal.phone, r.personal.city, r.personal.linkedin, r.personal.website)
                    .filter { it.isNotBlank() }.joinToString("  ·  ")
                if (contact.isNotBlank()) add(TextOp(contact, tp(9.5f, muted), width, gap = 6f, align = align))
                add(RuleOp(if (centered) accent else Color.parseColor("#D1D5DB"), width))
                addAll(summaryOps(width))
                addAll(experienceOps(width))
                addAll(educationOps(width))
                addAll(skillsOps(width, body, perLine = false))
                addAll(languagesOps(width, body))
            }
            val startFirst = if (centered && photo != null) 116f else MARGIN
            val pages = paginate(ops, startFirst, MARGIN)
            for ((i, slice) in pages.withIndex()) {
                val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, i + 1).create())
                drawOps(page.canvas, slice, MARGIN)
                doc.finishPage(page)
            }
        }
    }
}
