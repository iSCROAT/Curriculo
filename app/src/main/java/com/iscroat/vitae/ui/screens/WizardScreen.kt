@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
    androidx.compose.foundation.layout.ExperimentalLayoutApi::class,
)

package com.iscroat.vitae.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iscroat.vitae.R
import com.iscroat.vitae.VitaeApp
import com.iscroat.vitae.data.Education
import com.iscroat.vitae.data.Experience
import com.iscroat.vitae.data.LanguageSkill
import com.iscroat.vitae.data.Resume
import com.iscroat.vitae.data.Templates
import com.iscroat.vitae.domain.Dates
import com.iscroat.vitae.domain.JobMatch
import com.iscroat.vitae.domain.SuggestionSearch
import com.iscroat.vitae.domain.Validation
import com.iscroat.vitae.ui.components.AccentPicker
import com.iscroat.vitae.ui.components.FontPicker
import com.iscroat.vitae.ui.components.PhotoAvatar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import com.iscroat.vitae.ui.Factories
import com.iscroat.vitae.ui.WizardViewModel
import com.iscroat.vitae.ui.components.ExpressiveButton
import com.iscroat.vitae.ui.components.LabeledField
import com.iscroat.vitae.ui.components.ResumeThumb
import com.iscroat.vitae.ui.components.SectionTitle
import com.iscroat.vitae.ui.components.SuggestionPicker
import com.iscroat.vitae.ui.components.WizardProgress

private const val TOTAL_STEPS = 7

/**
 * Copia a foto escolhida para filesDir/photos (offline): reduz para no máx. 1024 px,
 * corrige a rotação EXIF de fotos de câmera e recomprime em JPEG para caber no PDF.
 */
private suspend fun copyPhoto(context: android.content.Context, uri: android.net.Uri, resumeId: String): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, bounds) }
                ?: return@runCatching null
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / sample > 1024) sample *= 2
            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = resolver.openInputStream(uri)?.use { android.graphics.BitmapFactory.decodeStream(it, null, opts) }
                ?: return@runCatching null
            val exif = runCatching {
                resolver.openInputStream(uri)?.use { android.media.ExifInterface(it) }
            }.getOrNull()
            val degrees = when (exif?.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            val bitmap = if (degrees != 0f) {
                android.graphics.Bitmap.createBitmap(
                    decoded, 0, 0, decoded.width, decoded.height,
                    android.graphics.Matrix().apply { postRotate(degrees) }, true,
                )
            } else decoded
            val dir = File(context.filesDir, "photos").apply { mkdirs() }
            val out = File(dir, "$resumeId.jpg")
            FileOutputStream(out).use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 88, it) }
            out.name
        }.getOrNull()
    }

@Composable
fun WizardScreen(resumeId: String, onBack: () -> Unit, onPreview: () -> Unit) {
    val app = LocalContext.current.applicationContext as VitaeApp
    val vm: WizardViewModel = viewModel(factory = Factories.wizard(app.container, resumeId), key = "wizard-$resumeId")
    val resume by vm.resume.collectAsStateWithLifecycle()
    val step by vm.step.collectAsStateWithLifecycle()
    val r = resume

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(R.string.wizard_step_of, step + 1, TOTAL_STEPS), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(stepTitle(step)), style = MaterialTheme.typography.titleMedium)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    TextButton(onClick = onPreview) { Text(stringResource(R.string.wizard_preview)) }
                },
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    Modifier.navigationBarsPadding().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (step > 0) {
                        OutlinedButton(onClick = vm::back, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                            Text(stringResource(R.string.wizard_back))
                        }
                    }
                    val last = step == WizardViewModel.LAST_STEP
                    ExpressiveButton(
                        text = stringResource(if (last) R.string.wizard_finish else R.string.wizard_next),
                        onClick = { if (last) onPreview() else vm.next() },
                        modifier = Modifier.weight(1f),
                        icon = if (last) R.drawable.ic_check else R.drawable.ic_arrow_forward,
                    )
                }
            }
        },
    ) { padding ->
        if (r == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                LoadingIndicator(Modifier.size(64.dp))
            }
        } else {
            Column(
                Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                WizardProgress(step, TOTAL_STEPS, Modifier.fillMaxWidth())
                Text(stringResource(stepQuestion(step)), style = MaterialTheme.typography.headlineMedium)
                when (step) {
                    0 -> PersonalStep(r, vm)
                    1 -> SummaryStep(r, vm)
                    2 -> ExperienceStep(r, vm)
                    3 -> EducationStep(r, vm)
                    4 -> SkillsStep(r, vm)
                    5 -> LanguagesStep(r, vm)
                    else -> ReviewStep(r, vm)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun stepTitle(step: Int): Int = when (step) {
    0 -> R.string.wizard_step_personal
    1 -> R.string.wizard_step_summary
    2 -> R.string.wizard_step_experience
    3 -> R.string.wizard_step_education
    4 -> R.string.wizard_step_skills
    5 -> R.string.wizard_step_languages
    else -> R.string.wizard_step_review
}

private fun stepQuestion(step: Int): Int = when (step) {
    0 -> R.string.wizard_personal_title
    1 -> R.string.wizard_summary_title
    2 -> R.string.wizard_experience_title
    3 -> R.string.wizard_education_title
    4 -> R.string.wizard_skills_title
    5 -> R.string.wizard_languages_title
    else -> R.string.wizard_review_title
}

@Composable
private fun PersonalStep(r: Resume, vm: WizardViewModel) {
    val p = r.personal
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pickPhoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { copyPhoto(context, uri, r.id)?.let { vm.setPhoto(it) } }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        PhotoAvatar(r.photoPath.ifBlank { null }, 64.dp)
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.field_photo), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.field_photo_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (r.photoPath.isNotBlank()) {
            IconButton(onClick = { vm.setPhoto("") }) {
                Icon(painterResource(R.drawable.ic_delete), contentDescription = stringResource(R.string.wizard_remove))
            }
        }
        FilledTonalIconButton(onClick = { pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.field_photo))
        }
    }
    LabeledField(p.fullName, { v -> vm.updatePersonal { it.copy(fullName = v) } }, stringResource(R.string.field_full_name))
    LabeledField(p.jobTitle, { v -> vm.updatePersonal { it.copy(jobTitle = v) } }, stringResource(R.string.field_job_title))
    LabeledField(
        p.email, { v -> vm.updatePersonal { it.copy(email = v) } }, stringResource(R.string.field_email),
        error = if (!Validation.isValidEmail(p.email)) stringResource(R.string.error_email) else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
    )
    LabeledField(
        p.phone, { v -> vm.updatePersonal { it.copy(phone = v) } }, stringResource(R.string.field_phone),
        error = if (!Validation.isValidPhone(p.phone)) stringResource(R.string.error_phone) else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
    )
    LabeledField(p.city, { v -> vm.updatePersonal { it.copy(city = v) } }, stringResource(R.string.field_city))
    LabeledField(p.address, { v -> vm.updatePersonal { it.copy(address = v) } }, stringResource(R.string.field_address))
    LabeledField(p.linkedin, { v -> vm.updatePersonal { it.copy(linkedin = v) } }, stringResource(R.string.field_linkedin))
    LabeledField(p.website, { v -> vm.updatePersonal { it.copy(website = v) } }, stringResource(R.string.field_website))
}

@Composable
private fun SummaryStep(r: Resume, vm: WizardViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    LabeledField(r.summary, vm::setSummary, stringResource(R.string.field_summary), singleLine = false, minLines = 5)
    val suggestions = SuggestionSearch.roles(vm.suggestions, query.ifBlank { r.personal.jobTitle })
        .mapNotNull { it.summary.ifBlank { null } }
    SuggestionPicker(query, { query = it }, suggestions, onAdd = vm::setSummary)
}

@Composable
private fun ExperienceStep(r: Resume, vm: WizardViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    r.experiences.forEach { e -> ExperienceCard(e, vm) }
    OutlinedButton(onClick = vm::addExperience, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.wizard_add_experience))
    }
    val suggestions = SuggestionSearch.bullets(vm.suggestions, query, r.personal.jobTitle)
    SuggestionPicker(query, { query = it }, suggestions, onAdd = vm::addSuggestedBullet)
}

@Composable
private fun ExperienceCard(e: Experience, vm: WizardViewModel) {
    var newBullet by remember(e.id) { mutableStateOf("") }
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledField(e.role, { v -> vm.updateExperience(e.id) { it.copy(role = v) } }, stringResource(R.string.field_role))
            LabeledField(e.company, { v -> vm.updateExperience(e.id) { it.copy(company = v) } }, stringResource(R.string.field_company))
            LabeledField(e.location, { v -> vm.updateExperience(e.id) { it.copy(location = v) } }, stringResource(R.string.field_location))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    e.start, { v -> vm.updateExperience(e.id) { it.copy(start = v) } }, stringResource(R.string.field_start),
                    modifier = Modifier.weight(1f),
                    error = if (!Dates.isValid(e.start)) stringResource(R.string.error_date) else null,
                )
                LabeledField(
                    e.end, { v -> vm.updateExperience(e.id) { it.copy(end = v) } }, stringResource(R.string.field_end),
                    modifier = Modifier.weight(1f),
                    error = if (!e.current && !Dates.isValid(e.end)) stringResource(R.string.error_date) else null,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = e.current, onCheckedChange = { v -> vm.updateExperience(e.id) { it.copy(current = v) } })
                Text(stringResource(R.string.field_current), style = MaterialTheme.typography.bodyMedium)
            }
            if (!e.current && !Dates.isOrdered(e.start, e.end)) {
                Text(stringResource(R.string.error_period), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            e.bullets.forEachIndexed { index, bullet ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("•  $bullet", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    IconButton(onClick = { vm.removeBullet(e.id, index) }, modifier = Modifier.size(32.dp)) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.wizard_remove), modifier = Modifier.size(18.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledField(newBullet, { newBullet = it }, stringResource(R.string.field_bullet), modifier = Modifier.weight(1f), singleLine = false, minLines = 2)
                FilledIconButton(
                    onClick = { if (newBullet.isNotBlank()) { vm.addBullet(e.id, newBullet.trim()); newBullet = "" } },
                    modifier = Modifier.size(48.dp),
                ) { Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.wizard_add_bullet)) }
            }
            TextButton(onClick = { vm.removeExperience(e.id) }) {
                Text(stringResource(R.string.wizard_remove), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun EducationStep(r: Resume, vm: WizardViewModel) {
    r.education.forEach { e -> EducationCard(e, vm) }
    OutlinedButton(onClick = vm::addEducation, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.wizard_add_education))
    }
}

@Composable
private fun EducationCard(e: Education, vm: WizardViewModel) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            LabeledField(e.degree, { v -> vm.updateEducation(e.id) { it.copy(degree = v) } }, stringResource(R.string.field_degree))
            LabeledField(e.institution, { v -> vm.updateEducation(e.id) { it.copy(institution = v) } }, stringResource(R.string.field_institution))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    e.start, { v -> vm.updateEducation(e.id) { it.copy(start = v) } }, stringResource(R.string.field_start),
                    modifier = Modifier.weight(1f),
                    error = if (!Dates.isValid(e.start)) stringResource(R.string.error_date) else null,
                )
                LabeledField(
                    e.end, { v -> vm.updateEducation(e.id) { it.copy(end = v) } }, stringResource(R.string.field_end),
                    modifier = Modifier.weight(1f),
                    error = if (!e.current && !Dates.isValid(e.end)) stringResource(R.string.error_date) else null,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = e.current, onCheckedChange = { v -> vm.updateEducation(e.id) { it.copy(current = v) } })
                Text(stringResource(R.string.field_current), style = MaterialTheme.typography.bodyMedium)
            }
            TextButton(onClick = { vm.removeEducation(e.id) }) {
                Text(stringResource(R.string.wizard_remove), color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
private fun SkillsStep(r: Resume, vm: WizardViewModel) {
    var query by rememberSaveable { mutableStateOf("") }
    var newSkill by rememberSaveable { mutableStateOf("") }
    if (r.skills.isNotEmpty()) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            r.skills.forEach { skill ->
                AssistChip(
                    onClick = { vm.removeSkill(skill) },
                    label = { Text(skill) },
                    trailingIcon = { Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.wizard_remove), modifier = Modifier.size(16.dp)) },
                )
            }
        }
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LabeledField(newSkill, { newSkill = it }, stringResource(R.string.field_skill), modifier = Modifier.weight(1f))
        FilledIconButton(
            onClick = { vm.addSkill(newSkill); newSkill = "" },
            modifier = Modifier.size(48.dp),
        ) { Icon(painterResource(R.drawable.ic_add), contentDescription = stringResource(R.string.wizard_add)) }
    }
    val suggestions = SuggestionSearch.skills(vm.suggestions, query.ifBlank { r.personal.jobTitle })
        .filter { s -> r.skills.none { it.equals(s, ignoreCase = true) } }
    SuggestionPicker(query, { query = it }, suggestions, onAdd = vm::addSkill)
}

@Composable
private fun LanguagesStep(r: Resume, vm: WizardViewModel) {
    r.languages.forEach { l ->
        Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(l.name, { v -> vm.updateLanguage(l.id) { it.copy(name = v) } }, stringResource(R.string.field_language))
                Text(stringResource(R.string.field_level), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LanguageSkill.LEVELS.forEach { level ->
                        FilterChip(
                            selected = l.level == level,
                            onClick = { vm.updateLanguage(l.id) { it.copy(level = level) } },
                            label = { Text(level) },
                        )
                    }
                }
                TextButton(onClick = { vm.removeLanguage(l.id) }) {
                    Text(stringResource(R.string.wizard_remove), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    OutlinedButton(onClick = vm::addLanguage, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
        Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.wizard_add_language))
    }
}

@Composable
private fun ReviewStep(r: Resume, vm: WizardViewModel) {
    val completeness = Validation.completeness(r)
    val missing = Validation.missingSections(r)
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.home_completeness, completeness), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(
                progress = { completeness / 100f },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
            )
            Text(
                if (missing.isEmpty()) stringResource(R.string.wizard_all_set)
                else stringResource(R.string.wizard_missing, missing.joinToString(", ")),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
    LabeledField(r.title, vm::setTitle, stringResource(R.string.field_resume_title))
    SectionTitle(stringResource(R.string.preview_template))
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Templates.all.forEach { spec ->
            val selected = r.templateId == spec.id.name
            Surface(
                onClick = { vm.setTemplate(spec.id) },
                shape = MaterialTheme.shapes.medium,
                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                modifier = Modifier.width(96.dp),
            ) {
                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ResumeThumb(spec, Modifier.fillMaxWidth())
                    Text(spec.displayName, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 1)
                }
            }
        }
    }
    SectionTitle(stringResource(R.string.design_title))
    Text(stringResource(R.string.design_accent), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    AccentPicker(r.accentHex, vm::setAccent, Modifier.fillMaxWidth())
    Text(stringResource(R.string.design_font), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    FontPicker(r.font, vm::setFont, Modifier.fillMaxWidth())
    JobFitCard(r, vm)
}

/** Ajuste à vaga (metodologia TailorCV, 100% offline e sem inventar nada). */
@Composable
private fun JobFitCard(r: Resume, vm: WizardViewModel) {
    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_target), contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.jobfit_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(stringResource(R.string.jobfit_sub), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LabeledField(
                r.jobDescription, vm::setJobDescription, stringResource(R.string.jobfit_description),
                singleLine = false, minLines = 4,
            )
            if (r.jobDescription.isNotBlank()) {
                val keywords = JobMatch.keywords(r.jobDescription)
                if (keywords.isNotEmpty()) {
                    Text(stringResource(R.string.jobfit_keywords), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        keywords.forEach { kw ->
                            AssistChip(onClick = { vm.addSkill(kw) }, label = { Text(kw) },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(16.dp)) })
                        }
                    }
                    Text(stringResource(R.string.jobfit_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val suggested = JobMatch.suggestSkills(vm.suggestions, r.jobDescription, r.skills)
                if (suggested.isNotEmpty()) {
                    Text(stringResource(R.string.jobfit_skills), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        suggested.forEach { skill ->
                            AssistChip(onClick = { vm.addSkill(skill) }, label = { Text(skill) },
                                leadingIcon = { Icon(painterResource(R.drawable.ic_add), contentDescription = null, modifier = Modifier.size(16.dp)) })
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = vm::polishSummary, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                    Text(stringResource(R.string.jobfit_polish_summary))
                }
                OutlinedButton(onClick = vm::polishAllBullets, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                    Text(stringResource(R.string.jobfit_polish_bullets))
                }
            }
        }
    }
}
