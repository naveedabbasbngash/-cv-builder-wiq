package voice.ai.advance.cv.data.repo

import javax.inject.Inject
import javax.inject.Singleton
import voice.ai.advance.cv.domain.model.Template
import voice.ai.advance.cv.domain.repo.TemplateRepository

@Singleton
class InMemoryTemplateRepository @Inject constructor() : TemplateRepository {

    private val templates: Map<String, Template> = mapOf(
        "simple" to Template(
            id = "simple",
            name = "Simple ATS",
            description = "Clean, single-column ATS-safe layout",
            layoutHint = "single_column_basic"
        ),
        "modern" to Template(
            id = "modern",
            name = "Modern",
            description = "Subtle headings; compact spacing",
            layoutHint = "single_column_modern"
        ),
        "ats" to Template(
            id = "ats",
            name = "ATS Classic",
            description = "Strict section headers, no icons",
            layoutHint = "single_column_ats"
        ),
    )

    // 1) Required by your interface
    override suspend fun listTemplateIds(): Result<List<String>> =
        Result.success(templates.keys.toList())

    // 2) Required by your interface (nullable role)
    override suspend fun defaultTemplateForRole(role: String?): Result<String> {
        val chosen = when (role?.lowercase()) {
            "software engineer", "developer", "engineer" -> "ats"
            "designer", "product designer", "ux", "ui"  -> "modern"
            else                                         -> "simple"
        }
        return Result.success(chosen)
    }

    // 3) Required by your interface
    override suspend fun isAtsSafe(templateId: String): Result<Boolean> =
        Result.success(templateId in listOf("simple", "ats"))

    /* Optional helpers (NOT overrides) — keep only if you want them.
       They won't cause “overrides nothing” because they’re plain functions. */
    fun getTemplateOrDefault(id: String): Template =
        templates[id] ?: templates.getValue("simple")
}