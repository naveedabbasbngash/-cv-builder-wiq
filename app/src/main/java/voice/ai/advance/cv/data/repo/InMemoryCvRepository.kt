package voice.ai.advance.cv.data.repo

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import voice.ai.advance.cv.domain.model.*
import voice.ai.advance.cv.domain.repo.CvRepository
import java.util.UUID
import javax.inject.Inject

class InMemoryCvRepository @Inject constructor() : CvRepository {
    private val mutex = Mutex()
    private val cvs = LinkedHashMap<String, CV>()
    private var currentId: String? = null

    override suspend fun createCv(title: String): CV = mutex.withLock {
        val id = UUID.randomUUID().toString()
        val cv = CV(
            id = id,
            title = title,
            sections = defaultSections(),
            templateId = "template_simple",
            lastAtsScore = null,
            versions = emptyList()
        )
        cvs[id] = cv
        currentId = id
        cv
    }

    override suspend fun getCurrentCv(): CV? = mutex.withLock {
        currentId?.let { cvs[it] }
    }

    override suspend fun setCurrentCv(id: String): Boolean = mutex.withLock {
        if (cvs.containsKey(id)) {
            currentId = id
            true
        } else false
    }

    override suspend fun upsert(cv: CV): CV = mutex.withLock {
        cvs[cv.id] = cv
        if (currentId == null) currentId = cv.id
        cv
    }

    override suspend fun updateSection(section: Section): CV? = mutex.withLock {
        val id = currentId ?: return null
        val existing = cvs[id] ?: return null

        val replaced = existing.sections.map { old ->
            // Prefer replace by same section ID when available, otherwise by type
            when {
                hasSameId(old, section) -> section
                old::class == section::class -> section
                else -> old
            }
        }.let { list ->
            // If no section of that type existed, append it
            if (list.any { hasSameId(it, section) || it::class == section::class }) list else list + section
        }

        val updated = existing.copy(sections = replaced)
        cvs[id] = updated
        updated
    }

    private fun defaultSections(): List<Section> = listOf(
        // Assuming your Section models require an `id: String`
        SummarySection(id = uuid(), summary = "Brief summary here."),
        ExperienceSection(id = uuid(), items = emptyList()),
        EducationSection(id = uuid(), items = emptyList()),
        SkillsSection(id = uuid(), skills = emptyList())
    )

    private fun uuid(): String = UUID.randomUUID().toString()

    // Safely check IDs if your Section hierarchy exposes `id`
    private fun hasSameId(a: Section, b: Section): Boolean = try {
        val idA = a.javaClass.getDeclaredField("id").apply { isAccessible = true }.get(a) as? String
        val idB = b.javaClass.getDeclaredField("id").apply { isAccessible = true }.get(b) as? String
        idA != null && idA == idB
    } catch (_: Exception) {
        false
    }
}