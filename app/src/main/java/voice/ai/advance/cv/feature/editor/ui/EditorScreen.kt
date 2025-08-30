// file: app/src/main/java/voice/ai/advance/cv/feature/editor/ui/EditorScreen.kt
package voice.ai.advance.cv.feature.editor.ui

// ───────────────────────── imports ─────────────────────────
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import voice.ai.advance.cv.domain.model.Experience
import voice.ai.advance.cv.domain.model.ExperienceSection
import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.model.TemplateInfo
import voice.ai.advance.cv.feature.editor.ui.sections.ExperienceEditorScreen
import voice.ai.advance.cv.feature.editor.ui.sections.SectionEditor
import voice.ai.advance.cv.feature.editor.ui.sections.WorkExperienceSectionEditor
import voice.ai.advance.cv.feature.editor.vm.EditorEvent
import voice.ai.advance.cv.feature.editor.vm.EditorIntent
import voice.ai.advance.cv.feature.editor.vm.EditorViewModel
import java.io.File

// ─────────────────── file helpers (IO & intents) ───────────────────
private fun writeBytesToUri(
    uri: Uri,
    bytes: ByteArray,
    contentResolver: android.content.ContentResolver
): Boolean = try {
    contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
    true
} catch (_: Throwable) { false }

@Composable
private fun rememberCreateDocumentLauncher(
    onUri: (Uri?) -> Unit
): (String, String) -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        onUri(result.data?.data)
    }

    return { suggestedFileName: String, mimeType: String ->
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = mimeType
            putExtra(Intent.EXTRA_TITLE, suggestedFileName)
        }
        launcher.launch(intent)
    }
}

private fun writeBytesToCache(context: Context, bytes: ByteArray, fileName: String): File {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    return File(dir, fileName).apply { outputStream().use { it.write(bytes) } }
}

private fun openFileWithViewer(context: Context, file: File, mimeType: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Open with"))
}

private fun shareFile(context: Context, file: File, mimeType: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share file"))
}

// ───────────────────────── composable ─────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    modifier: Modifier = Modifier,
    vm: EditorViewModel = hiltViewModel()
) {
    // state & plumbing
    val state by vm.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showTemplateSheet by remember { mutableStateOf(false) }

    // pending save payload (AskSaveFile)
    var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }
    var pendingSuggestedName by remember { mutableStateOf<String?>(null) }
    var pendingMime by remember { mutableStateOf<String?>(null) }

    val launchCreateDocument = rememberCreateDocumentLauncher { uri ->
        val bytes = pendingBytes
        val name = pendingSuggestedName
        val mime = pendingMime
        pendingBytes = null; pendingSuggestedName = null; pendingMime = null

        if (uri != null && bytes != null) {
            val ok = writeBytesToUri(uri, bytes, context.contentResolver)
            scope.launch {
                snackbarHostState.showSnackbar(
                    if (ok) "Saved ${name ?: "file"}"
                    else "Failed to save"
                )
            }
        }
    }

    // full-screen Experience editor state
    var showExperienceEditor by remember { mutableStateOf(false) }
    var editingExperienceIndex by remember { mutableStateOf<Int?>(null) }
    var experienceDraft by remember { mutableStateOf<Experience?>(null) }

    // events
    LaunchedEffect(Unit) {
        vm.events.collectLatest { event ->
            when (event) {
                is EditorEvent.ShowSnackbar ->
                    snackbarHostState.showSnackbar(event.message)

                is EditorEvent.FileReady ->
                    snackbarHostState.showSnackbar(
                        "Exported ${event.suggestedNameSuffix} file (${event.bytes.size} bytes)"
                    )

                is EditorEvent.AskSaveFile -> {
                    pendingBytes = event.bytes
                    pendingSuggestedName = event.suggestedFileName
                    pendingMime = event.mimeType
                    launchCreateDocument(event.suggestedFileName, event.mimeType)
                }

                is EditorEvent.AskViewTempFile -> {
                    val file = writeBytesToCache(context, event.bytes, event.suggestedFileName)
                    openFileWithViewer(context, file, event.mimeType)
                }

                is EditorEvent.AskShareFile -> {
                    val file = writeBytesToCache(context, event.bytes, event.suggestedFileName)
                    shareFile(context, file, event.mimeType)
                }

                else -> { /* future-proof */ }
            }
        }
    }

    // lazy template prefetch
    LaunchedEffect(showTemplateSheet) {
        if (showTemplateSheet && state.templates.isEmpty()) {
            vm.onIntent(EditorIntent.LoadTemplates)
        }
    }

    // UI
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (state.hasCv) {
                ExtendedFloatingActionButton(
                    icon = { Icon(Icons.Default.Add, contentDescription = "Export") },
                    text = { Text("Export") },
                    onClick = { vm.onIntent(EditorIntent.ExportCv(ExportFormat.PDF)) }
                )
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .then(modifier)
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }

                !state.hasCv -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No CV loaded")
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = {
                            vm.onIntent(EditorIntent.CreateNewCv("Untitled CV"))
                        }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Create CV")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // top actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(onClick = { showTemplateSheet = true }) {
                                Text("Choose Template")
                            }
                            state.selectedTemplateId?.let { sel ->
                                AssistChip(
                                    onClick = { showTemplateSheet = true },
                                    label = { Text("Selected: $sel") }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // sections
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.sections.size) { index ->
                                val section = state.sections[index]

                                if (section is ExperienceSection) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("Experience", style = MaterialTheme.typography.titleMedium)
                                            Spacer(Modifier.height(8.dp))

                                            WorkExperienceSectionEditor(
                                                section = section,
                                                onAddRequest = {
                                                    editingExperienceIndex = null
                                                    experienceDraft = Experience(
                                                        title = "",
                                                        company = "",
                                                        location = null,
                                                        start = "",
                                                        end = null,
                                                        bullets = emptyList()
                                                    )
                                                    showExperienceEditor = true
                                                },
                                                onEditRequest = { idx, item ->
                                                    editingExperienceIndex = idx
                                                    experienceDraft = item
                                                    showExperienceEditor = true
                                                },
                                                onRemove = { idx ->
                                                    val items = section.items.toMutableList().also {
                                                        if (idx in it.indices) it.removeAt(idx)
                                                    }
                                                    vm.onIntent(
                                                        EditorIntent.UpdateSection(
                                                            section.copy(items = items)
                                                        )
                                                    )
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text(
                                                section::class.simpleName ?: "Section",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            SectionEditor(
                                                section = section,
                                                onUpdate = { updated ->
                                                    vm.onIntent(EditorIntent.UpdateSection(updated))
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // bottom sheet: template picker
        if (showTemplateSheet) {
            ModalBottomSheet(onDismissRequest = { showTemplateSheet = false }) {
                Column(Modifier.padding(16.dp)) {
                    Text("Select a template", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))

                    if (state.templates.isEmpty()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) { CircularProgressIndicator() }
                    } else {
                        state.templates.forEach { info: TemplateInfo ->
                            ListItem(
                                headlineContent = { Text(info.name) },
                                supportingContent = {
                                    if (!info.description.isNullOrBlank()) {
                                        Text(info.description!!)
                                    }
                                },
                                trailingContent = {
                                    if (state.selectedTemplateId == info.id) {
                                        Text("Selected")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        vm.onIntent(EditorIntent.ApplyTemplate(info.id))
                                        showTemplateSheet = false
                                    }
                            )
                            Divider()
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }

        // full-screen Experience editor
        if (showExperienceEditor && experienceDraft != null) {
            ExperienceEditorScreen(
                initial = experienceDraft!!,
                onDismiss = {
                    showExperienceEditor = false
                    experienceDraft = null
                    editingExperienceIndex = null
                },
                onSave = { updated ->
                    val current = state.sections.filterIsInstance<ExperienceSection>().firstOrNull()
                    if (current != null) {
                        val list = current.items.toMutableList()
                        val idx = editingExperienceIndex
                        if (idx == null) list.add(updated) else list[idx] = updated
                        vm.onIntent(
                            EditorIntent.UpdateSection(
                                current.copy(items = list)
                            )
                        )
                    }
                    showExperienceEditor = false
                    experienceDraft = null
                    editingExperienceIndex = null
                }
            )
        }
    }
}