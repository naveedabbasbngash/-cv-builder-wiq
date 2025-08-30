package voice.ai.advance.cv.domain.model

/**
 * Minimal template model used by the TemplateRepository.
 */
data class Template(
    val id: String,
    val name: String,
    val description: String,
    val layoutHint: String
)