package com.iscroat.vitae.pdf

import android.content.Context
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.TemplateSpec
import java.io.File

enum class ExportFormat(val ext: String, val mime: String, val label: String) {
    PDF("pdf", "application/pdf", "PDF"),
    DOCX("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document", "Word"),
    TXT("txt", "text/plain", "TXT"),
}

/** Despacha a exportação no formato escolhido. */
object ResumeExporter {
    fun export(context: Context, resume: Resume, spec: TemplateSpec, format: ExportFormat): File =
        when (format) {
            ExportFormat.PDF -> PdfExporter.export(context, resume, spec)
            ExportFormat.DOCX -> DocxExporter.export(context, resume)
            ExportFormat.TXT -> TxtExporter.export(context, resume)
        }
}
