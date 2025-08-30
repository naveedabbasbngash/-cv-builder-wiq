package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.repo.CvRepository
import javax.inject.Inject

class CreateCvUseCase @Inject constructor(
    private val repo: CvRepository
) {
    suspend operator fun invoke(title: String): CV = repo.createCv(title)
}