package voice.ai.advance.cv.feature.editor.vm

import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.model.Section

sealed interface EditorIntent {
    data class CreateNewCv(val title: String) : EditorIntent
    data class UpdateSection(val section: Section) : EditorIntent
    data class ExportCv(val format: ExportFormat) : EditorIntent

    // NEW:
    data object LoadTemplates : EditorIntent
    data class ApplyTemplate(val templateId: String) : EditorIntent
}