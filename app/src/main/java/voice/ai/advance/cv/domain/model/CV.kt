package voice.ai.advance.cv.domain.model

data class CV(
    val id: String,
    val title: String,
    val sections: List<Section>,
    val templateId: String? = null,
    val lastAtsScore: Int? = null,         // 0..100
    val versions: List<String> = emptyList(),
    val createdAtEpochMs: Long = System.currentTimeMillis(),
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)