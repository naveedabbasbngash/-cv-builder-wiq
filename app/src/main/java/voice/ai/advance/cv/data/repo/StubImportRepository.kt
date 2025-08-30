package voice.ai.advance.cv.data.repo

import javax.inject.Inject
import javax.inject.Singleton
import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.Section
import voice.ai.advance.cv.domain.model.SummarySection
import voice.ai.advance.cv.domain.repo.ImportRepository

@Singleton
class StubImportRepository @Inject constructor() : ImportRepository {

    override suspend fun parseDocx(fileName: String, bytes: ByteArray): Result<CV> =
        Result.success(stubbedCvFrom("DOCX", fileName, bytes))

    override suspend fun parsePdf(fileName: String, bytes: ByteArray): Result<CV> =
        Result.success(stubbedCvFrom("PDF", fileName, bytes))

    override suspend fun importLinkedIn(jsonPayload: String): Result<CV> =
        Result.success(
            CV(
                id = "cv-${System.currentTimeMillis()}",
                title = "LinkedIn Import",
                sections = listOf<Section>(
                    SummarySection(
                        id = "sum-${System.currentTimeMillis()}",
                        summary = "Imported from LinkedIn JSON (stub). Payload length=${jsonPayload.length}"
                    )
                ),
                templateId = "simple",
                lastAtsScore = null
            )
        )

    private fun stubbedCvFrom(kind: String, fileName: String, bytes: ByteArray): CV {
        val title = fileName.substringBeforeLast('.').ifBlank { "Imported $kind" }
        return CV(
            id = "cv-${System.currentTimeMillis()}",
            title = title,
            sections = listOf<Section>(
                SummarySection(
                    id = "sum-${System.currentTimeMillis()}",
                    summary = "Imported from $kind file: $fileName (stub, ${bytes.size} bytes)."
                )
            ),
            templateId = "simple",
            lastAtsScore = null
        )
    }
}