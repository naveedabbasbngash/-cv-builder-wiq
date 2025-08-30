package voice.ai.advance.cv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import voice.ai.advance.cv.feature.editor.ui.EditorScreen
import voice.ai.advance.cv.ui.theme.VoiceAiAdvanceCvTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VoiceAiAdvanceCvTheme {
                EditorScreen()
            }
        }
    }
}
