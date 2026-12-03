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
import com.iscroat.vitae.pdf.PdfExporter
import com.iscroat.vitae.ui.Factories
import com.iscroat.vitae.ui.PreviewViewModel
import com.iscroat.vitae.ui.components.ExpressiveToolbar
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

    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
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
                snackbar.showSnackbar(
                    context.getString(if (result.isSuccess) R.string.preview_saved else R.string.preview_export_error),
                )
            }
        }
    }

    fun doExport(after: (File) -> Unit) {
        val r = resume ?: return
        vm.exportPdf(
            exporter = { PdfExporter.export(context, r, Templates.byId(r.templateId)) },
            onResult = { result ->
                result.fold(
                    onSuccess = { file -> exportedFile = file; after(file) },
                    onFailure = { scope.launch { snackbar.showSnackbar(context.getString(R.string.preview_export_error)) } },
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
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ResumePagePreview(r, spec, Modifier.fillMaxWidth())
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
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.preview_share_subject, r.personal.fullName))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, context.getString(R.string.preview_share)))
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
