package voice.ai.advance.cv.feature.editor.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.model.Section
import voice.ai.advance.cv.domain.model.TemplateInfo
import voice.ai.advance.cv.domain.usecase.ApplyTemplateUseCase
import voice.ai.advance.cv.domain.usecase.CreateCvUseCase
import voice.ai.advance.cv.domain.usecase.ExportCvUseCase
import voice.ai.advance.cv.domain.usecase.GetCvUseCase
import voice.ai.advance.cv.domain.usecase.ListTemplatesUseCase
import voice.ai.advance.cv.domain.usecase.UpdateSectionUseCase
import java.text.Normalizer

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val createCv: CreateCvUseCase,
    private val getCv: GetCvUseCase,
    private val updateSectionUc: UpdateSectionUseCase,
    private val exportCv: ExportCvUseCase,
    private val listTemplates: ListTemplatesUseCase,
    private val applyTemplate: ApplyTemplateUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(EditorUiState())
    val state: StateFlow<EditorUiState> = _state.asStateFlow()

    val events = MutableSharedFlow<EditorEvent>(extraBufferCapacity = 8)

    fun onIntent(intent: EditorIntent) {
        when (intent) {
            is EditorIntent.CreateNewCv -> createNew(intent.title)
            is EditorIntent.UpdateSection -> updateSection(intent.section)
            is EditorIntent.ExportCv -> doExport(intent.format)
            is EditorIntent.LoadTemplates -> loadTemplates()
            is EditorIntent.ApplyTemplate -> applyTemplateToCv(intent.templateId)
        }
    }

    private fun createNew(title: String) = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true)
        try {
            val cv = createCv(title) // returns CV
            _state.value = _state.value.copy(
                isLoading = false,
                currentCv = cv,
                sections = cv.sections,
                selectedTemplateId = cv.templateId
            )
            events.tryEmit(EditorEvent.ShowSnackbar("Created CV: ${cv.title}"))
        } catch (t: Throwable) {
            _state.value = _state.value.copy(isLoading = false)
            events.tryEmit(EditorEvent.ShowSnackbar("Failed to create CV: ${t.message}"))
        }
    }

    private fun updateSection(section: Section) = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true)
        try {
            val updated = updateSectionUc(section) // returns CV?
            if (updated != null) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    currentCv = updated,
                    sections = updated.sections,
                    selectedTemplateId = updated.templateId
                )
            } else {
                _state.value = _state.value.copy(isLoading = false)
                events.tryEmit(EditorEvent.ShowSnackbar("No active CV to update"))
            }
        } catch (t: Throwable) {
            _state.value = _state.value.copy(isLoading = false)
            events.tryEmit(EditorEvent.ShowSnackbar("Failed to update section: ${t.message}"))
        }
    }


    private fun loadTemplates() = viewModelScope.launch {
        try {
            val res: Result<List<String>> = listTemplates()
            res.onSuccess { ids ->
                val infos: List<TemplateInfo> = ids.map { id ->
                    TemplateInfo(id = id, name = id, description = null)
                }
                _state.value = _state.value.copy(templates = infos)
            }.onFailure { err ->
                events.tryEmit(EditorEvent.ShowSnackbar("Failed to load templates: ${err.message}"))
            }
        } catch (t: Throwable) {
            events.tryEmit(EditorEvent.ShowSnackbar("Failed to load templates: ${t.message}"))
        }
    }

    private fun applyTemplateToCv(templateId: String) = viewModelScope.launch {
        val current = _state.value.currentCv ?: run {
            events.tryEmit(EditorEvent.ShowSnackbar("Create a CV first"))
            return@launch
        }
        _state.value = _state.value.copy(isLoading = true)
        try {
            val res: Result<voice.ai.advance.cv.domain.model.CV> =
                applyTemplate(templateId) // returns Result<CV>
            res.onSuccess { updated ->
                _state.value = _state.value.copy(
                    isLoading = false,
                    currentCv = updated,
                    sections = updated.sections,
                    selectedTemplateId = updated.templateId
                )
                events.tryEmit(EditorEvent.ShowSnackbar("Applied template: $templateId"))
            }.onFailure { err ->
                _state.value = _state.value.copy(isLoading = false)
                events.tryEmit(EditorEvent.ShowSnackbar("Failed to apply template: ${err.message}"))
            }
        } catch (t: Throwable) {
            _state.value = _state.value.copy(isLoading = false)
            events.tryEmit(EditorEvent.ShowSnackbar("Failed to apply template: ${t.message}"))
        }
    }

    init {
        viewModelScope.launch {
            try {
                val cv = getCv() // returns CV?
                if (cv != null) {
                    _state.value = _state.value.copy(
                        currentCv = cv,
                        sections = cv.sections,
                        selectedTemplateId = cv.templateId
                    )
                }
            } catch (_: Throwable) { /* ignore initial load failure */
            }

            loadTemplates()
        }
    }

    // helper
    private fun exportMeta(format: ExportFormat): Pair<String, String> = when (format) {
        ExportFormat.PDF  -> "application/pdf" to ".pdf"
        ExportFormat.DOCX -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document" to ".docx"
    }

    private fun doExport(format: ExportFormat) = viewModelScope.launch {
        _state.value = _state.value.copy(isLoading = true)
        try {
            val bytes = exportCv(format)
            _state.value = _state.value.copy(isLoading = false)

            val (mime, ext) = exportMeta(format)
            val base = (_state.value.currentCv?.title?.ifBlank { "Untitled CV" } ?: "Untitled CV")
                .replace(Regex("""[^\w\s.-]"""), "_")
                .trim()
                .replace(' ', '_')
                .lowercase()
            val suggested = "$base$ext"

            events.tryEmit(
                EditorEvent.AskSaveFile(
                    bytes = bytes,
                    mimeType = mime,
                    suggestedFileName = suggested
                )
            )
        } catch (t: Throwable) {
            _state.value = _state.value.copy(isLoading = false)
            events.tryEmit(EditorEvent.ShowSnackbar("Export failed: ${t.message}"))
        }
    }}