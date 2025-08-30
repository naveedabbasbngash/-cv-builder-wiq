package voice.ai.advance.cv.domain.usecase

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.repo.ImportRepository
import kotlin.Result

class ImportCvFileUseCase(private val importRepo: ImportRepository) {
    enum class Kind { DOCX, PDF, LINKEDIN_JSON }

    suspend operator fun invoke(kind: Kind, nameOrPayload: String, bytes: ByteArray = ByteArray(0)): Result<CV> =
        when (kind) {
            Kind.DOCX -> importRepo.parseDocx(nameOrPayload, bytes)
            Kind.PDF -> importRepo.parsePdf(nameOrPayload, bytes)
            Kind.LINKEDIN_JSON -> importRepo.importLinkedIn(nameOrPayload)
        }
}