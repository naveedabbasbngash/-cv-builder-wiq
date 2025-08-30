package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import voice.ai.advance.cv.domain.model.Skill
import voice.ai.advance.cv.domain.model.SkillsSection

@Composable
fun SkillsSectionEditor(
    section: SkillsSection,
    onAddSkill: (String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var newSkill by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxWidth()) {
        if (section.skills.isEmpty()) {
            Text("No skills yet", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(section.skills) { skill ->
                    AssistChip(
                        onClick = { /* no-op */ },
                        label = { Text(skill.name) },
                        trailingIcon = {
                            TextButton(onClick = { onRemoveSkill(skill.name) }) {
                                Text("x")
                            }
                        }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newSkill,
                onValueChange = { newSkill = it },
                label = { Text("Add skill") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val trimmed = newSkill.trim()
                    if (trimmed.isNotEmpty()) {
                        onAddSkill(trimmed)
                        newSkill = ""
                    }
                }
            ) { Text("Add") }
        }
    }
}