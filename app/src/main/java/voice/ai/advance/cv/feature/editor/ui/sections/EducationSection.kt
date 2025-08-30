package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import voice.ai.advance.cv.domain.model.Education
import voice.ai.advance.cv.domain.model.EducationSection

@Composable
fun EducationSectionEditor(
    section: EducationSection,
    onAdd: () -> Unit,
    onEdit: (index: Int) -> Unit,
    onRemove: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        section.items.forEachIndexed { idx, edu ->
            EducationItemRow(
                index = idx,
                item = edu,
                onEdit = { onEdit(idx) },
                onRemove = { onRemove(idx) }
            )
            if (idx < section.items.lastIndex) Divider()
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onAdd) { Text("Add Education") }
    }
}

@Composable
private fun EducationItemRow(
    index: Int,
    item: Education,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(item.degree, style = MaterialTheme.typography.titleSmall)
        Text(item.school, style = MaterialTheme.typography.bodySmall)
        val period = listOfNotNull(item.start, item.end).joinToString(" - ").ifBlank { "—" }
        Text(period, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = onRemove) { Text("Remove") }
        }
    }
}