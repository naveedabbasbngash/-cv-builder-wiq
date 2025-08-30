package voice.ai.advance.cv.domain.usecase

import javax.inject.Inject
import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.repo.CvRepository

class ApplyTemplateUseCase @Inject constructor(
    private val cvRepo: CvRepository
) {
    /**
     * Applies the given templateId to the CURRENT CV and saves it.
     * Returns Result<CV> because your VM expects that.
     */
    suspend operator fun invoke(templateId: String): Result<CV> = runCatching {
        val current = cvRepo.getCurrentCv()
            ?: error("No current CV selected")

        // --- CHOOSE ONE based on your CV model field name ---
        // If CV has `templateId: String?`
        val updated = current.copy(templateId = templateId)

        // If instead CV has `template: TemplateInfo?`
        // val updated = current.copy(template = voice.ai.advance.cv.domain.model.TemplateInfo(id = templateId))
        // -----------------------------------------------------

        cvRepo.upsert(updated)
    }
}