package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.CV
import kotlin.Result

class SmartRewriteUseCase {
    suspend operator fun invoke(cv: CV): Result<CV> {
        // Placeholder: later will enhance bullets with action verbs & quantification
        return Result.failure(NotImplementedError("SmartRewriteUseCase not implemented"))
    }
}