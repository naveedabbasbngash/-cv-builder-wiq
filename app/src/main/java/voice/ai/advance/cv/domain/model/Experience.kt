package voice.ai.advance.cv.domain.model

data class Experience(
    val title: String,
    val company: String,
    val location: String? = null,
    val start: String,          // e.g., "2023-01" or "Jan 2023"
    val end: String? = null,    // null if current
    val current: Boolean = end == null,
    val bullets: List<String> = emptyList()
)