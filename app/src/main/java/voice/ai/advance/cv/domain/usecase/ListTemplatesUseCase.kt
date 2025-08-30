package voice.ai.advance.cv.domain.usecase

import javax.inject.Inject
import voice.ai.advance.cv.domain.repo.TemplateRepository

class ListTemplatesUseCase @Inject constructor(
    private val templates: TemplateRepository
) {
    /** Returns just the template IDs because the repo exposes IDs only. */
    suspend operator fun invoke(): Result<List<String>> = templates.listTemplateIds()
}