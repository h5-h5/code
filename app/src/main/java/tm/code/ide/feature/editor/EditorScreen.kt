package tm.code.ide.feature.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.rosemoe.sora.widget.CodeEditor

@Composable
fun EditorScreen(
    projectName: String,
    packageName: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val tabs = remember(projectName, packageName) {
        buildStarterProjectFiles(projectName, packageName)
    }
    val buffers = remember(projectName, packageName) {
        tabs.associate { it.path to it.content }.toMutableMap()
    }
    var selectedIndex by rememberSaveable(projectName, packageName) { mutableIntStateOf(0) }
    var editorRef by remember { mutableStateOf<CodeEditor?>(null) }
    var canUndo by remember { mutableStateOf(false) }
    var canRedo by remember { mutableStateOf(false) }
    val safeIndex = selectedIndex.coerceIn(0, tabs.lastIndex)
    val activeFile = tabs[safeIndex]

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            EditorTopBar(
                projectName = projectName,
                tabs = tabs,
                selectedIndex = safeIndex,
                canUndo = canUndo,
                canRedo = canRedo,
                onBack = onBack,
                onUndo = {
                    editorRef?.let { editor ->
                        editor.undo()
                        canUndo = editor.canUndo()
                        canRedo = editor.canRedo()
                    }
                },
                onRedo = {
                    editorRef?.let { editor ->
                        editor.redo()
                        canUndo = editor.canUndo()
                        canRedo = editor.canRedo()
                    }
                },
                onSelectTab = { nextIndex ->
                    if (nextIndex != safeIndex) {
                        editorRef?.let { editor ->
                            buffers[activeFile.path] = editor.text.toString()
                        }
                        selectedIndex = nextIndex
                    }
                }
            )
        }
    ) { innerPadding ->
        SoraCodeEditor(
            fileKey = activeFile.path,
            content = buffers[activeFile.path] ?: activeFile.content,
            scopeName = activeFile.scopeName,
            onEditorReady = { editorRef = it },
            onHistoryChange = { undo, redo ->
                canUndo = undo
                canRedo = redo
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
        )
    }
}
