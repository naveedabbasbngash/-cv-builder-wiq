package voice.ai.advance.cv.feature.editor.ui.sections

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import voice.ai.advance.cv.domain.model.SummarySection

@Composable
fun SummarySectionEditor(
    section: SummarySection,
    onUpdate: (SummarySection) -> Unit,
    modifier: Modifier = Modifier,
    maxChars: Int = 400
) {
    var text by remember(section.id) { mutableStateOf(TextFieldValue(section.summary)) }

    // keep VM/state in sync if section is replaced
    LaunchedEffect(section.id, section.summary) {
        if (text.text != section.summary) text = TextFieldValue(section.summary)
    }

    Column(modifier = modifier.fillMaxWidth().padding(4.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = {
                if (it.text.length <= maxChars) {
                    text = it
                    onUpdate(section.copy(summary = it.text))
                }
            },
            label = { Text("Professional summary") },
            placeholder = { Text("One or two strong sentences about you…") },
            textStyle = MaterialTheme.typography.bodyMedium,
            singleLine = false,
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            "${text.text.length} / $maxChars",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}