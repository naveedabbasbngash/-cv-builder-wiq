package voice.ai.advance.cv.domain.model

data class Project(
    val name: String,
    val role: String? = null,
    val technologies: List<String> = emptyList(),
    val start: String? = null,
    val end: String? = null,
    val impactBullets: List<String> = emptyList()
)