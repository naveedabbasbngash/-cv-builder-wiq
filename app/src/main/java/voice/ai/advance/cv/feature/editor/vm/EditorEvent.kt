package voice.ai.advance.cv.feature.editor.vm

sealed interface EditorEvent {
    data class ShowSnackbar(val message: String) : EditorEvent

    /** Legacy: still fine to keep for quick status toasts. */
    data class FileReady(val bytes: ByteArray, val suggestedNameSuffix: String) : EditorEvent

    /** Ask UI to open a "Save As" picker and write bytes there. */
    data class AskSaveFile(
        val bytes: ByteArray,
        val mimeType: String,          // e.g. "text/plain" for our current stub
        val suggestedFileName: String  // e.g. "cv.txt"
    ) : EditorEvent

    /** Ask UI to show Android share sheet so user can pick a viewer app directly. */
    data class AskShareFile(
        val bytes: ByteArray,
        val mimeType: String,          // e.g. "text/plain"
        val suggestedFileName: String  // e.g. "cv.txt"
    ) : EditorEvent

    /**
     * Ask UI to write a temp file into cache and ACTION_VIEW it.
     * UI should create a content:// URI via FileProvider and grant read permission.
     */
    data class AskViewTempFile(
        val bytes: ByteArray,
        val mimeType: String,          // e.g. "text/plain"
        val suggestedFileName: String  // e.g. "cv.txt"
    ) : EditorEvent
}