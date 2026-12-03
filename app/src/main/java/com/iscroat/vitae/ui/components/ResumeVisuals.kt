package com.iscroat.vitae.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import com.iscroat.vitae.data.ResumeStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.TemplateLayout
import com.iscroat.vitae.data.TemplateSpec
import com.iscroat.vitae.domain.Dates

private val PaperLine = Color(0xFFCBD5E1)
private val PaperInk = Color(0xFF1F2937)
private val PaperMuted = Color(0xFF6B7280)

/** Miniatura do modelo para a galeria e o seletor do preview. */
@Composable
fun ResumeThumb(spec: TemplateSpec, modifier: Modifier = Modifier) {
    val accent = Color(spec.accent)
    Box(
        modifier
            .aspectRatio(0.707f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White),
    ) {
        when (spec.layout) {
            TemplateLayout.TWO_COLUMN_LEFT -> Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().fillMaxHeight(0.16f).background(accent))
                Row(Modifier.fillMaxSize().padding(8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(Modifier.weight(0.36f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(6) { ThumbLine(PaperLine, 0.9f) }
                    }
                    Column(Modifier.weight(0.64f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        ThumbLine(PaperInk, 0.7f)
                        repeat(7) { ThumbLine(PaperLine, 1f) }
                    }
                }
            }
            TemplateLayout.SIDEBAR -> Row(Modifier.fillMaxSize()) {
                Column(
                    Modifier.weight(0.34f).fillMaxHeight().background(accent).padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(Modifier.size(20.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.85f)))
                    repeat(6) { ThumbLine(Color.White.copy(alpha = 0.7f), 0.9f) }
                }
                Column(Modifier.weight(0.66f).padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ThumbLine(accent, 0.8f)
                    repeat(8) { ThumbLine(PaperLine, 1f) }
                }
            }
            TemplateLayout.SINGLE_CENTERED -> Column(
                Modifier.fillMaxSize().padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThumbLine(accent, 0.6f)
                ThumbLine(PaperLine, 0.4f)
                Box(Modifier.fillMaxWidth().height(1.dp).background(accent))
                repeat(8) { ThumbLine(PaperLine, 1f) }
            }
            TemplateLayout.SINGLE_PLAIN -> Column(
                Modifier.fillMaxSize().padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThumbLine(PaperInk, 0.5f)
                ThumbLine(PaperLine, 0.35f)
                Box(Modifier.fillMaxWidth().height(1.dp).background(PaperLine))
                repeat(9) { ThumbLine(PaperLine, 1f) }
            }
        }
    }
}

@Composable
private fun ThumbLine(color: Color, fraction: Float) {
    Box(Modifier.fillMaxWidth(fraction).height(3.dp).clip(CircleShape).background(color))
}

/** Aproximação fiel do PDF em Compose — o PDF é a fonte da verdade na exportação. */
@Composable
fun ResumePagePreview(resume: Resume, spec: TemplateSpec, modifier: Modifier = Modifier) {
    val accent = Color(ResumeStyle.accent(resume, spec))
    val family = if (ResumeStyle.serif(resume, spec)) FontFamily.Serif else FontFamily.SansSerif
    val name = resume.personal.fullName.ifBlank { "Seu nome" }

    Surface(modifier.fillMaxWidth(), color = Color.White, shape = RoundedCornerShape(8.dp), shadowElevation = 2.dp) {
        when (spec.layout) {
            TemplateLayout.TWO_COLUMN_LEFT -> Column {
                Box(Modifier.fillMaxWidth().background(accent).padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(name, color = Color.White, fontFamily = family, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            if (resume.personal.jobTitle.isNotBlank()) {
                                Text(resume.personal.jobTitle, color = Color(0xFFD7E3F7), fontSize = 13.sp)
                            }
                        }
                        if (resume.photoPath.isNotBlank()) {
                            Spacer(Modifier.width(12.dp))
                            ResumePhoto(resume.photoPath, 56.dp, circle = false)
                        }
                    }
                }
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column(Modifier.weight(0.36f)) {
                        ContactBlock(resume, accent, family, PaperInk)
                        SkillsBlock(resume, accent, family, PaperInk, perLine = true)
                        LanguagesBlock(resume, accent, family, PaperInk)
                        EducationBlock(resume, accent, family, PaperInk)
                    }
                    Column(Modifier.weight(0.64f)) {
                        SummaryBlock(resume, accent, family)
                        ExperienceBlock(resume, accent, family)
                    }
                }
            }
            TemplateLayout.SIDEBAR -> Row(Modifier.height(IntrinsicSize.Min)) {
                Column(Modifier.weight(0.34f).fillMaxHeight().background(accent).padding(14.dp)) {
                    if (resume.photoPath.isNotBlank()) {
                        ResumePhoto(resume.photoPath, 72.dp, circle = true)
                        Spacer(Modifier.height(12.dp))
                    }
                    ContactBlock(resume, Color.White, family, Color.White)
                    SkillsBlock(resume, Color.White, family, Color.White, perLine = true)
                    LanguagesBlock(resume, Color.White, family, Color.White)
                    EducationBlock(resume, Color.White, family, Color.White)
                }
                Column(Modifier.weight(0.66f).padding(16.dp)) {
                    Text(name, color = accent, fontFamily = family, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    if (resume.personal.jobTitle.isNotBlank()) {
                        Text(resume.personal.jobTitle, color = PaperMuted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    SummaryBlock(resume, accent, family)
                    ExperienceBlock(resume, accent, family)
                }
            }
            TemplateLayout.SINGLE_CENTERED -> Column(
                Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (resume.photoPath.isNotBlank()) {
                    ResumePhoto(resume.photoPath, 72.dp, circle = true)
                    Spacer(Modifier.height(8.dp))
                }
                Text(name, color = accent, fontFamily = family, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                if (resume.personal.jobTitle.isNotBlank()) {
                    Text(resume.personal.jobTitle, color = PaperMuted, fontFamily = family, fontStyle = FontStyle.Italic, fontSize = 13.sp, textAlign = TextAlign.Center)
                }
                ContactLine(resume, TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(accent))
                Spacer(Modifier.height(14.dp))
                Column(Modifier.fillMaxWidth()) {
                    SummaryBlock(resume, accent, family)
                    ExperienceBlock(resume, accent, family)
                    EducationBlock(resume, accent, family, PaperInk)
                    SkillsBlock(resume, accent, family, PaperInk, perLine = false)
                    LanguagesBlock(resume, accent, family, PaperInk)
                }
            }
            TemplateLayout.SINGLE_PLAIN -> Column(Modifier.padding(20.dp)) {
                Text(name, color = PaperInk, fontFamily = family, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (resume.personal.jobTitle.isNotBlank()) {
                    Text(resume.personal.jobTitle, color = PaperMuted, fontSize = 12.sp)
                }
                ContactLine(resume, TextAlign.Start)
                Spacer(Modifier.height(8.dp))
                Box(Modifier.fillMaxWidth().height(1.dp).background(PaperLine))
                Spacer(Modifier.height(14.dp))
                SummaryBlock(resume, accent, family)
                ExperienceBlock(resume, accent, family)
                EducationBlock(resume, accent, family, PaperInk)
                SkillsBlock(resume, accent, family, PaperInk, perLine = false)
                LanguagesBlock(resume, accent, family, PaperInk)
            }
        }
    }
}

@Composable
private fun ResumePhoto(path: String, sizeDp: Dp, circle: Boolean) {
    val context = LocalContext.current
    var bmp by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path) {
        bmp = withContext(Dispatchers.IO) {
            runCatching {
                val f = File(context.filesDir, "photos/$path")
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            }.getOrNull()
        }
    }
    val b = bmp ?: return
    val shape = if (circle) CircleShape else RoundedCornerShape(8.dp)
    Image(
        bitmap = b,
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(sizeDp).clip(shape),
    )
}

@Composable
private fun PSection(title: String, titleColor: Color, family: FontFamily, content: @Composable ColumnScope.() -> Unit) {
    Text(title.uppercase(), color = titleColor, fontFamily = family, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    Spacer(Modifier.height(4.dp))
    Column(content = content)
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun ContactBlock(resume: Resume, titleColor: Color, family: FontFamily, textColor: Color) {
    val p = resume.personal
    val lines = listOf(p.email, p.phone, p.city, p.address, p.linkedin, p.website).filter { it.isNotBlank() }
    if (lines.isEmpty()) return
    PSection("Contato", titleColor, family) {
        lines.forEach { Text(it, color = textColor, fontSize = 10.sp, lineHeight = 14.sp) }
    }
}

@Composable
private fun ContactLine(resume: Resume, align: TextAlign) {
    val p = resume.personal
    val line = listOf(p.email, p.phone, p.city, p.linkedin, p.website).filter { it.isNotBlank() }.joinToString("  ·  ")
    if (line.isNotBlank()) {
        Spacer(Modifier.height(6.dp))
        Text(line, color = PaperMuted, fontSize = 10.sp, textAlign = align)
    }
}

@Composable
private fun SkillsBlock(resume: Resume, titleColor: Color, family: FontFamily, textColor: Color, perLine: Boolean) {
    if (resume.skills.isEmpty()) return
    PSection("Habilidades", titleColor, family) {
        if (perLine) {
            resume.skills.forEach { Text("•  $it", color = textColor, fontSize = 10.sp, lineHeight = 14.sp) }
        } else {
            Text(resume.skills.joinToString("  •  "), color = textColor, fontSize = 10.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun LanguagesBlock(resume: Resume, titleColor: Color, family: FontFamily, textColor: Color) {
    val langs = resume.languages.filter { it.name.isNotBlank() }
    if (langs.isEmpty()) return
    PSection("Idiomas", titleColor, family) {
        langs.forEach { Text("${it.name} — ${it.level}", color = textColor, fontSize = 10.sp, lineHeight = 14.sp) }
    }
}

@Composable
private fun EducationBlock(resume: Resume, titleColor: Color, family: FontFamily, textColor: Color) {
    if (resume.education.isEmpty()) return
    PSection("Formação acadêmica", titleColor, family) {
        resume.education.forEach { e ->
            Text(e.degree.ifBlank { "Curso" }, color = textColor, fontFamily = family, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            val meta = listOf(e.institution, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString("  ·  ")
            if (meta.isNotBlank()) Text(meta, color = textColor.copy(alpha = 0.7f), fontSize = 10.sp)
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun SummaryBlock(resume: Resume, accent: Color, family: FontFamily) {
    if (resume.summary.isBlank()) return
    PSection("Resumo profissional", accent, family) {
        Text(resume.summary, color = PaperInk, fontFamily = family, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun ExperienceBlock(resume: Resume, accent: Color, family: FontFamily) {
    if (resume.experiences.isEmpty()) return
    PSection("Experiência profissional", accent, family) {
        resume.experiences.forEach { e -> ExperienceItem(e, family) }
    }
}

@Composable
private fun ExperienceItem(e: Experience, family: FontFamily) {
    Text(e.role.ifBlank { "Cargo" }, color = PaperInk, fontFamily = family, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    val meta = listOf(e.company, e.location, Dates.period(e.start, e.end, e.current)).filter { it.isNotBlank() }.joinToString("  ·  ")
    if (meta.isNotBlank()) Text(meta, color = PaperMuted, fontSize = 10.sp)
    Spacer(Modifier.height(2.dp))
    e.bullets.filter { it.isNotBlank() }.forEach {
        Text("•  $it", color = PaperInk, fontFamily = family, fontSize = 11.sp, lineHeight = 15.sp)
    }
    Spacer(Modifier.height(8.dp))
}
