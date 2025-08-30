package voice.ai.advance.cv.domain.repo

import kotlin.Result

interface TemplateRepository {
    suspend fun listTemplateIds(): Result<List<String>>
    suspend fun defaultTemplateForRole(role: String?): Result<String>
    suspend fun isAtsSafe(templateId: String): Result<Boolean>
}