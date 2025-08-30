package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.repo.CvRepository
import voice.ai.advance.cv.domain.repo.ExportRepository
import javax.inject.Inject

class ExportCvUseCase @Inject constructor(
    private val cvRepo: CvRepository,
    private val exportRepo: ExportRepository
) {
    suspend operator fun invoke(format: ExportFormat): ByteArray {
        val cv = cvRepo.getCurrentCv() ?: error("No current CV")
        return exportRepo.export(cv, format)
    }
}