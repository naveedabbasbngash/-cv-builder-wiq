package voice.ai.advance.cv.feature.editor.vm

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.Section
import voice.ai.advance.cv.domain.model.TemplateInfo

data class EditorUiState(
    val isLoading: Boolean = false,
    val currentCv: CV? = null,
    val sections: List<Section> = emptyList(),

    // NEW:
    val templates: List<TemplateInfo> = emptyList(),
    val selectedTemplateId: String? = null
) {
    val hasCv: Boolean get() = currentCv != null
}