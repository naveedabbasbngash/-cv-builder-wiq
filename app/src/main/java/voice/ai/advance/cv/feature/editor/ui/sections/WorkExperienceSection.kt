package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import voice.ai.advance.cv.domain.model.Experience
import voice.ai.advance.cv.domain.model.ExperienceSection

@Composable
fun WorkExperienceSectionEditor(
    section: ExperienceSection,
    onAddRequest: () -> Unit,
    onEditRequest: (index: Int, item: Experience) -> Unit,
    onRemove: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        section.items.forEachIndexed { idx, exp ->
            ExperienceItemRow(
                item = exp,
                onEdit = { onEditRequest(idx, exp) },
                onRemove = { onRemove(idx) }
            )
            if (idx < section.items.lastIndex) Divider()
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = onAddRequest) { Text("Add Experience") }
    }
}

@Composable
private fun ExperienceItemRow(
    item: Experience,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            "${item.title.ifBlank { "Untitled role" }} — ${item.company.ifBlank { "Company" }}",
            style = MaterialTheme.typography.titleSmall
        )
        val period = buildString {
            append(item.start.ifBlank { "Start" })
            append(" - ")
            append(item.end ?: "Present")
            item.location?.takeIf { it.isNotBlank() }?.let { append(" · $it") }
        }
        Text(period, style = MaterialTheme.typography.bodySmall)
        if (item.bullets.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            item.bullets.take(3).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
            if (item.bullets.size > 3) Text("…", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onEdit) { Text("Edit") }
            TextButton(onClick = onRemove) { Text("Remove") }
        }
    }
}