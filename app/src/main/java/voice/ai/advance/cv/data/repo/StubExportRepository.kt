package voice.ai.advance.cv.data.repo

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.repo.ExportRepository
import javax.inject.Inject

/**
 * Step 6 placeholder exporter:
 * Returns simple UTF-8 bytes describing the CV; we’ll swap for real PDF/DOCX in Step 7.
 */
class StubExportRepository @Inject constructor() : ExportRepository {
    override suspend fun export(cv: CV, format: ExportFormat): ByteArray {
        val text = buildString {
            appendLine("CV Title: ${cv.title}")
            appendLine("Format: $format")
            appendLine("Sections: ${cv.sections.size}")
        }
        return text.toByteArray(Charsets.UTF_8)
    }
}