package tm.code.ide.feature.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import io.github.rosemoe.sora.widget.CodeEditor
import kotlinx.coroutines.launch

@Composable
fun EditorScreen(
    projectName: String,
    packageName: String,
    onBack: () -> Unit,
    onOpenSigning: () -> Unit = {},
    onOpenBuild: () -> Unit = {}
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    var projectFiles by remember(projectName, packageName) {
        mutableStateOf(buildStarterProjectFiles(projectName, packageName))
    }
    var openPaths by remember(projectName, packageName) {
        mutableStateOf(
            listOf(
                projectFiles.first().path,
                "build-settings.properties"
            )
        )
    }
    var expandedDirs by remember(projectName, packageName) {
        mutableStateOf(defaultExpandedDirectories(packageName))
    }
    val buffers = remember(projectName, packageName) {
        projectFiles.associate { it.path to it.content }.toMutableMap()
    }
    var selectedIndex by rememberSaveable(projectName, packageName) { mutableIntStateOf(0) }
    var editorRef by remember { mutableStateOf<CodeEditor?>(null) }
    var canUndo by remember { mutableStateOf(false) }
    var canRedo by remember { mutableStateOf(false) }

    val openTabs = remember(projectFiles, openPaths) {
        val byPath = projectFiles.associateBy { it.path }
        openPaths.mapNotNull { byPath[it] }.ifEmpty { listOf(projectFiles.first()) }
    }
    val safeIndex = selectedIndex.coerceIn(0, openTabs.lastIndex)
    val activeFile = openTabs[safeIndex]
    val treeNodes = remember(projectFiles, expandedDirs) {
        buildVisibleTree(projectFiles, expandedDirs)
    }

    fun persistCurrentBuffer() {
        editorRef?.let { editor ->
            buffers[activeFile.path] = editor.text.toString()
        }
    }

    fun openFile(path: String) {
        persistCurrentBuffer()
        val existingIndex = openPaths.indexOf(path)
        if (existingIndex >= 0) {
            selectedIndex = existingIndex
        } else {
            openPaths = openPaths + path
            selectedIndex = openPaths.lastIndex
        }
        scope.launch { drawerState.close() }
    }

    BackHandler {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            onBack()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            EditorFileDrawerSheet(
                projectName = projectName,
                packageName = packageName,
                treeNodes = treeNodes,
                activeFilePath = activeFile.path,
                onToggleDirectory = { dirPath ->
                    expandedDirs = if (dirPath in expandedDirs) {
                        expandedDirs - dirPath
                    } else {
                        expandedDirs + dirPath
                    }
                },
                onSelectFile = ::openFile,
                onCreateFile = { rawName ->
                    val created = createNewProjectFile(rawName, packageName)
                    if (projectFiles.none { it.path == created.path }) {
                        projectFiles = projectFiles + created
                        buffers[created.path] = created.content
                        val parentDir = created.path.substringBeforeLast('/', "")
                        if (parentDir.isNotEmpty()) {
                            val parts = parentDir.split('/')
                            val ancestors = parts.indices.map { i -> parts.take(i + 1).joinToString("/") }
                            expandedDirs = expandedDirs + ancestors
                        }
                    }
                    openFile(created.path)
                },
                onBackToProjects = {
                    scope.launch {
                        drawerState.close()
                        onBack()
                    }
                }
            )
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            contentWindowInsets = WindowInsets(0),
            topBar = {
                EditorTopBar(
                    projectName = projectName,
                    tabs = openTabs,
                    selectedIndex = safeIndex,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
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
                            persistCurrentBuffer()
                            selectedIndex = nextIndex
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                SoraCodeEditor(
                    fileKey = activeFile.path,
                    content = buffers[activeFile.path] ?: activeFile.content,
                    scopeName = activeFile.scopeName,
                    onEditorReady = { editorRef = it },
                    onHistoryChange = { undo, redo ->
                        canUndo = undo
                        canRedo = redo
                    },
                    modifier = Modifier.fillMaxSize()
                )

                EditorBottomBar(
                    isConfigOpen = activeFile.path == "build-settings.properties",
                    onOpenFiles = { scope.launch { drawerState.open() } },
                    onOpenConfig = { openFile("build-settings.properties") },
                    onOpenSigning = onOpenSigning,
                    onBuild = onOpenBuild,
                    onBuildDebug = onOpenBuild,
                    onBuildRelease = onOpenBuild,
                    onOpenBuildOutput = onOpenBuild,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
