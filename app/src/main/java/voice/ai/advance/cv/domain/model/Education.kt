package voice.ai.advance.cv.domain.model

data class Education(
    val degree: String,         // e.g., "BSc Software Engineering"
    val school: String,
    val start: String? = null,
    val end: String? = null,
    val details: List<String> = emptyList()  // GPA, honors, coursework
)