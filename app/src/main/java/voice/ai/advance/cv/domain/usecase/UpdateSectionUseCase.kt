package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.Section
import voice.ai.advance.cv.domain.repo.CvRepository
import javax.inject.Inject

class UpdateSectionUseCase @Inject constructor(
    private val repo: CvRepository
) {
    suspend operator fun invoke(section: Section): CV? = repo.updateSection(section)
}