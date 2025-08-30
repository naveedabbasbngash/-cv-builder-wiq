package voice.ai.advance.cv.domain.model

sealed interface Section { val id: String }

data class SummarySection(
    override val id: String,
    val summary: String
) : Section

data class ExperienceSection(
    override val id: String,
    val items: List<Experience>
) : Section

data class EducationSection(
    override val id: String,
    val items: List<Education>
) : Section

data class SkillsSection(
    override val id: String,
    val skills: List<Skill>
) : Section

data class ProjectsSection(
    override val id: String,
    val items: List<Project>
) : Section

data class CertificationsSection(
    override val id: String,
    val items: List<String>
) : Section