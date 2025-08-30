package voice.ai.advance.cv.domain.repo

import voice.ai.advance.cv.domain.model.CV
import voice.ai.advance.cv.domain.model.Section

interface CvRepository {
    suspend fun createCv(title: String): CV
    suspend fun getCurrentCv(): CV?
    suspend fun setCurrentCv(id: String): Boolean
    suspend fun upsert(cv: CV): CV
    suspend fun updateSection(section: Section): CV?
}