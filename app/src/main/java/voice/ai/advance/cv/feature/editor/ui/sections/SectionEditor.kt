package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import voice.ai.advance.cv.domain.model.*

@Composable
fun SectionEditor(
    section: Section,
    onUpdate: (Section) -> Unit,
    modifier: Modifier = Modifier
) {
    when (section) {
        // inside when(section)
        is SummarySection -> {
            SummarySectionEditor(
                section = section,
                onUpdate = { updated -> onUpdate(updated) },
                modifier = modifier
            )
        }
// inside when(section)
        // inside when(section)
        is ExperienceSection -> {
            WorkExperienceSectionEditor(
                section = section,
                onAddRequest = {
                    // handled in EditorScreen – we’ll open full-screen there
                    onUpdate(section) // no-op placeholder; real update happens after save
                },
                onEditRequest = { _, _ ->
                    // handled in EditorScreen – see step 4
                    onUpdate(section)
                },
                onRemove = { index ->
                    val items = section.items.toMutableList().also { if (index in it.indices) it.removeAt(index) }
                    onUpdate(section.copy(items = items))
                },
                modifier = modifier
            )
        }
        is EducationSection -> {
            EducationSectionEditor(
                section = section,
                onAdd = {
                    val added = section.copy(
                        items = section.items + Education(
                            degree = "New Degree",
                            school = "University",
                            start = "2019-09",
                            end = "2023-06"
                        )
                    )
                    onUpdate(added)
                },
                onEdit = { _ -> onUpdate(section) },
                onRemove = { index ->
                    val items = section.items.toMutableList().also { if (index in it.indices) it.removeAt(index) }
                    onUpdate(section.copy(items = items))
                },
                modifier = modifier
            )
        }
        is SkillsSection -> {
            SkillsSectionEditor(
                section = section,
                onAddSkill = { name ->
                    val exists = section.skills.any { it.name.equals(name, ignoreCase = true) }
                    if (!exists) onUpdate(section.copy(skills = section.skills + Skill(name)))
                },
                onRemoveSkill = { name ->
                    onUpdate(section.copy(skills = section.skills.filterNot { it.name.equals(name, ignoreCase = true) }))
                },
                modifier = modifier
            )
        }
        is ProjectsSection -> {
            // Placeholder; will add a proper editor later
        }
        is CertificationsSection -> {
            // Placeholder; will add a simple list editor later
        }
    }
}