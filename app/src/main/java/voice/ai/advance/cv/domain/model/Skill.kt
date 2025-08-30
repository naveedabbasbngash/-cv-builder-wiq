package voice.ai.advance.cv.domain.model

data class Skill(
    val name: String,
    val level: Proficiency = Proficiency.UNSPECIFIED
)

enum class Proficiency { BEGINNER, INTERMEDIATE, ADVANCED, EXPERT, UNSPECIFIED }