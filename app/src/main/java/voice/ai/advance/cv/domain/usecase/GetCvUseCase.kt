package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.repo.CvRepository
import javax.inject.Inject

class GetCvUseCase @Inject constructor(
    private val repo: CvRepository
) {
    suspend operator fun invoke(): CV? = repo.getCurrentCv()
}