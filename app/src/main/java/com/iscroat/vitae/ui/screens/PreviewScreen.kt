@file:OptIn(
    androidx.compose.material3.ExperimentalMaterial3Api::class,
    androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class,
)

package com.iscroat.vitae.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iscroat.vitae.R
import com.iscroat.vitae.VitaeApp
import com.iscroat.vitae.data.Templates
import com.iscroat.vitae.pdf.ExportFormat
import com.iscroat.vitae.pdf.ResumeExporter
import com.iscroat.vitae.ui.Factories
import com.iscroat.vitae.ui.PreviewViewModel
import com.iscroat.vitae.ui.components.AccentPicker
import com.iscroat.vitae.ui.components.ExpressiveToolbar
import com.iscroat.vitae.ui.components.FontPicker
import com.iscroat.vitae.ui.components.ResumePagePreview
import com.iscroat.vitae.ui.components.ResumeThumb
import com.iscroat.vitae.ui.components.SectionTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PreviewScreen(resumeId: String, onBack: () -> Unit, onEdit: () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as VitaeApp
    val vm: PreviewViewModel = viewModel(factory = Factories.preview(app.container, resumeId), key = "preview-$resumeId")
    val resume by vm.resume.collectAsStateWithLifecycle()
    val exporting by vm.exporting.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var format by rememberSaveable { mutableStateOf(ExportFormat.PDF) }
    val createDocument = remember(format) { ActivityResultContracts.CreateDocument(format.mime) }
    // Strings resolvidas na composição (configuration-aware) e capturadas pelos callbacks.
    val savedMsg = stringResource(R.string.preview_saved)
    val exportErrorMsg = stringResource(R.string.preview_export_error)
    val shareTitle = stringResource(R.string.preview_share)

    val saveLauncher = rememberLauncherForActivityResult(createDocument) { uri ->
        val file = exportedFile
        if (uri != null && file != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            file.inputStream().use { it.copyTo(out) }
                        } ?: error("stream indisponível")
                    }
                }
                snackbar.showSnackbar(if (result.isSuccess) savedMsg else exportErrorMsg)
            }
        }
    }

    fun doExport(after: (File) -> Unit) {
        val r = resume ?: return
        vm.export(
            exporter = { ResumeExporter.export(context, r, Templates.byId(r.templateId), format) },
            onResult = { result ->
                result.fold(
                    onSuccess = { file -> exportedFile = file; after(file) },
                    onFailure = { scope.launch { snackbar.showSnackbar(exportErrorMsg) } },
                )
            },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.preview_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = stringResource(R.string.common_back))
                    }
                },
                actions = {
                    TextButton(onClick = onEdit) { Text(stringResource(R.string.preview_edit)) }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        val r = resume
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (r == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingIndicator(Modifier.size(64.dp)) }
            } else {
                val spec = Templates.byId(r.templateId)
                val shareSubject = stringResource(R.string.preview_share_subject, r.personal.fullName)
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ResumePagePreview(r, spec, Modifier.fillMaxWidth())
                    SectionTitle(stringResource(R.string.preview_format))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ExportFormat.entries.forEach { option ->
                            val selected = option == format
                            Surface(
                                onClick = { format = option },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.weight(1f),
                            ) {
                                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        painterResource(
                                            when (option) {
                                                ExportFormat.PDF -> R.drawable.ic_picture_as_pdf
                                                ExportFormat.DOCX -> R.drawable.ic_description
                                                ExportFormat.TXT -> R.drawable.ic_article
                                            },
                                        ),
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(option.label, style = MaterialTheme.typography.labelLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                    Text(
                                        stringResource(
                                            when (option) {
                                                ExportFormat.PDF -> R.string.preview_format_pdf_sub
                                                ExportFormat.DOCX -> R.string.preview_format_docx_sub
                                                ExportFormat.TXT -> R.string.preview_format_txt_sub
                                            },
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                    SectionTitle(stringResource(R.string.preview_template))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Templates.all.forEach { option ->
                            val selected = option.id == spec.id
                            Surface(
                                onClick = { vm.setTemplate(option.id) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                                border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.width(96.dp),
                            ) {
                                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ResumeThumb(option, Modifier.fillMaxWidth())
                                    Text(option.displayName, style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 1)
                                }
                            }
                        }
                    }
                    SectionTitle(stringResource(R.string.design_title))
                    Text(stringResource(R.string.design_accent), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AccentPicker(r.accentHex, vm::setAccent, Modifier.fillMaxWidth())
                    Text(stringResource(R.string.design_font), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FontPicker(r.font, vm::setFont, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(96.dp))
                }

                ExpressiveToolbar(
                    Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(16.dp),
                ) {
                    FilledIconButton(
                        onClick = {
                            doExport { file ->
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = format.mime
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, shareTitle))
                            }
                        },
                        modifier = Modifier.size(52.dp),
                    ) { Icon(painterResource(R.drawable.ic_share), contentDescription = stringResource(R.string.preview_share)) }
                    FilledTonalIconButton(
                        onClick = { doExport { file -> saveLauncher.launch(file.name) } },
                        modifier = Modifier.size(52.dp),
                    ) { Icon(painterResource(R.drawable.ic_download), contentDescription = stringResource(R.string.preview_save)) }
                    IconButton(onClick = onEdit, modifier = Modifier.size(52.dp)) {
                        Icon(painterResource(R.drawable.ic_edit), contentDescription = stringResource(R.string.preview_edit))
                    }
                }
            }

            if (exporting) {
                Box(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.35f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Surface(shape = MaterialTheme.shapes.large, color = MaterialTheme.colorScheme.surface) {
                        Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            LoadingIndicator(Modifier.size(56.dp))
                            Text(stringResource(R.string.preview_exporting), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
