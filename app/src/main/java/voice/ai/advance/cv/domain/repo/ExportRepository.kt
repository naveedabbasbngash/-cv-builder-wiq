package voice.ai.advance.cv.domain.repo

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.ExportFormat

interface ExportRepository {
    suspend fun export(cv: CV, format: ExportFormat): ByteArray
}