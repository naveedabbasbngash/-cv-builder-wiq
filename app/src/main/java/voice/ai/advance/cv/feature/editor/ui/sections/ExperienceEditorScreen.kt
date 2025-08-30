package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import voice.ai.advance.cv.domain.model.Experience

/**
 * A full-screen, modern, “professional” experience editor.
 * Shown as a full-width Dialog (no platform default width).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceEditorScreen(
    initial: Experience,
    onDismiss: () -> Unit,
    onSave: (Experience) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial.title) }
    var company by remember(initial) { mutableStateOf(initial.company) }
    var location by remember(initial) { mutableStateOf(initial.location ?: "") }
    var start by remember(initial) { mutableStateOf(initial.start) }
    var end by remember(initial) { mutableStateOf(initial.end ?: "") }
    var bulletsText by remember(initial) { mutableStateOf(initial.bullets.joinToString("\n")) }

    val canSave = title.isNotBlank() && company.isNotBlank() && start.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false) // full screen
    ) {
        Surface(tonalElevation = 2.dp) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("Experience") },
                        navigationIcon = {
                            TextButton(onClick = onDismiss) { Text("Cancel") }
                        },
                        actions = {
                            TextButton(onClick = {
                                val bullets = bulletsText
                                    .lines()
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }
                                onSave(
                                    Experience(
                                        title = title.trim(),
                                        company = company.trim(),
                                        location = location.trim().ifBlank { null },
                                        start = start.trim(),
                                        end = end.trim().ifBlank { null },
                                        bullets = bullets
                                    )
                                )
                            }, enabled = canSave) {
                                Text("Save")
                            }
                        }
                    )
                }
            ) { padding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        label = { Text("Title* (e.g., Android Engineer)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    OutlinedTextField(
                        value = company, onValueChange = { company = it },
                        label = { Text("Company*") },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                    )
                    OutlinedTextField(
                        value = location, onValueChange = { location = it },
                        label = { Text("Location (optional)") },
                        singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = start, onValueChange = { start = it },
                            label = { Text("Start* (e.g., 2023-01)") },
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = end, onValueChange = { end = it },
                            label = { Text("End (blank = Present)") },
                            singleLine = true, modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = bulletsText, onValueChange = { bulletsText = it },
                        label = { Text("Achievements – one per line") },
                        minLines = 6, modifier = Modifier.fillMaxWidth()
                    )
                    AssistChip(
                        onClick = {
                            bulletsText = (bulletsText.trimEnd() + "\nLed X to achieve Y resulting in Z").trimStart()
                        },
                        label = { Text("Add example bullet") }
                    )
                }
            }
        }
    }
}