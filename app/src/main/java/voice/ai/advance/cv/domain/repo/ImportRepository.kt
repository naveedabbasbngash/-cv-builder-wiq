package voice.ai.advance.cv.domain.repo

import voice.ai.advance.cv.domain.model.CV
import kotlin.Result

interface ImportRepository {
    suspend fun parseDocx(fileName: String, bytes: ByteArray): Result<CV>
    suspend fun parsePdf(fileName: String, bytes: ByteArray): Result<CV>
    suspend fun importLinkedIn(jsonPayload: String): Result<CV>
}