package voice.ai.advance.cv.data.repo

import android.util.Log
import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.ExportFormat
import voice.ai.advance.cv.domain.repo.ExportRepository
import voice.ai.advance.cv.platform.export.DocxExporter
import voice.ai.advance.cv.platform.export.PdfExporter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExportRepositoryImpl @Inject constructor(
    private val pdf: PdfExporter,
    private val docx: DocxExporter
) : ExportRepository {

    override suspend fun export(cv: CV, format: ExportFormat): ByteArray {
        return try {
            when (format) {
                ExportFormat.PDF -> {
                    Log.d("ExportRepository", "Exporting CV '${cv.title}' as PDF")
                    pdf.exportPdfPretty(cv)
                }
                ExportFormat.DOCX -> {
                    Log.d("ExportRepository", "Exporting CV '${cv.title}' as DOCX")
                    docx.export(cv)
                }
            }
        } catch (t: Throwable) {
            Log.e("ExportRepository", "Failed export: ${t.message}", t)
            // 🔻 fallback: always export DOCX if PDF fails
            docx.export(cv)
        }
    }
}