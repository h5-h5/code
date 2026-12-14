package tm.code.ide.feature.editor

import android.view.inputmethod.InputMethodManager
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import io.github.rosemoe.sora.widget.CodeEditor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tm.code.ide.data.workspace.LocalProjectStore

@Composable
fun EditorScreen(
    projectId: String,
    projectName: String,
    packageName: String,
    projectStore: LocalProjectStore,
    onBack: () -> Unit,
    onOpenSigning: () -> Unit = {},
    onBuildAction: (EditorBuildAction) -> Unit = {}
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val restoreIme = remember { booleanArrayOf(false) }

    var projectFiles by remember(projectId) { mutableStateOf<List<EditorTabFile>>(emptyList()) }
    var openPaths by remember(projectId) { mutableStateOf<List<String>>(emptyList()) }
    var expandedDirs by remember(projectId) {
        mutableStateOf(defaultExpandedDirectories(packageName))
    }
    var extraDirs by remember(projectId) { mutableStateOf<Set<String>>(emptySet()) }
    var targetDir by rememberSaveable(projectId) {
        mutableStateOf("app/src/main/java/${packageName.replace('.', '/')}")
    }
    val buffers = remember(projectId) { mutableMapOf<String, String>() }
    val editorHolder = remember { arrayOfNulls<CodeEditor>(1) }
    var selectedIndex by rememberSaveable(projectId) { mutableIntStateOf(0) }
    var canUndo by remember { mutableStateOf(false) }
    var canRedo by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        val loaded = withContext(Dispatchers.IO) { projectStore.loadWorkspace(projectId) }
        projectFiles = loaded.files
        extraDirs = loaded.directories
        buffers.clear()
        loaded.files.forEach { file -> buffers[file.path] = file.content }

        val mainPath = loaded.files.firstOrNull { it.title == "MainActivity.kt" }?.path
        val settingsPath = loaded.files.firstOrNull { it.path == "build-settings.properties" }?.path
        val initialTabs = listOfNotNull(mainPath, settingsPath).ifEmpty {
            loaded.files.take(1).map { it.path }
        }
        openPaths = initialTabs
        selectedIndex = 0
    }

    val openTabs = remember(projectFiles, openPaths) {
        if (projectFiles.isEmpty()) {
            emptyList()
        } else {
            val byPath = projectFiles.associateBy { it.path }
            openPaths.mapNotNull { byPath[it] }.ifEmpty { listOf(projectFiles.first()) }
        }
    }
    val safeIndex = if (openTabs.isEmpty()) 0 else selectedIndex.coerceIn(0, openTabs.lastIndex)
    val activeFile = openTabs.getOrNull(safeIndex)
    val treeNodes = remember(projectFiles, expandedDirs, extraDirs) {
        buildVisibleTree(projectFiles, expandedDirs, extraDirs)
    }

    fun persistCurrentBuffer() {
        val current = activeFile ?: return
        val editor = editorHolder[0] ?: return
        val text = editor.text.toString()
        if (buffers[current.path] != text) {
            buffers[current.path] = text
            scope.launch(Dispatchers.IO) {
                projectStore.saveFile(projectId, current.path, text)
            }
        }
    }

    DisposableEffect(projectId, activeFile?.path) {
        onDispose {
            val current = activeFile ?: return@onDispose
            val text = editorHolder[0]?.text?.toString() ?: return@onDispose
            if (buffers[current.path] != text) {
                buffers[current.path] = text
                projectStore.saveFile(projectId, current.path, text)
            }
        }
    }

    fun openDrawer() {
        persistCurrentBuffer()
        val imeVisible = ViewCompat.getRootWindowInsets(view)
            ?.isVisible(WindowInsetsCompat.Type.ime()) == true
        restoreIme[0] = imeVisible
        if (imeVisible) {
            keyboardController?.hide()
        }
        scope.launch { drawerState.open() }
    }

    LaunchedEffect(drawerState.isClosed) {
        if (drawerState.isClosed && restoreIme[0]) {
            restoreIme[0] = false
            editorHolder[0]?.let { editor ->
                editor.post {
                    editor.requestFocus()
                    val imm = view.context.getSystemService(InputMethodManager::class.java)
                    imm?.showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT)
                }
            }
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

    fun closeTab(index: Int) {
        if (openPaths.size <= 1 || index !in openPaths.indices) return
        persistCurrentBuffer()
        openPaths = openPaths.filterIndexed { i, _ -> i != index }
        selectedIndex = when {
            index < safeIndex -> safeIndex - 1
            index == safeIndex -> (index - 1).coerceAtLeast(0)
            else -> safeIndex
        }
    }

    BackHandler {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            persistCurrentBuffer()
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
                activeFilePath = activeFile?.path.orEmpty(),
                targetDir = targetDir,
                onSelectTargetDir = { targetDir = it },
                onToggleDirectory = { dirPath ->
                    expandedDirs = if (dirPath in expandedDirs) {
                        expandedDirs - dirPath
                    } else {
                        expandedDirs + dirPath
                    }
                },
                onSelectFile = ::openFile,
                onCreateFile = { rawName, dir ->
                    val created = createNewProjectFile(rawName, dir, packageName)
                    if (projectFiles.none { it.path == created.path }) {
                        projectFiles = (projectFiles + created).sortedBy { it.path }
                        buffers[created.path] = created.content
                        val ancestors = ancestorDirectories(created.path)
                        extraDirs = extraDirs + ancestors
                        expandedDirs = expandedDirs + ancestors
                        scope.launch(Dispatchers.IO) {
                            projectStore.saveFile(projectId, created.path, created.content)
                        }
                    }
                    openFile(created.path)
                },
                onCreateFolder = { rawName, dir ->
                    val folderPath = createNewFolderPath(rawName, dir)
                    val ancestors = ancestorDirectories("$folderPath/_")
                    extraDirs = extraDirs + ancestors
                    targetDir = folderPath
                    expandedDirs = expandedDirs + ancestors
                    scope.launch(Dispatchers.IO) {
                        projectStore.createFolder(projectId, folderPath)
                    }
                },
                onBackToProjects = {
                    restoreIme[0] = false
                    persistCurrentBuffer()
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
                    onOpenDrawer = ::openDrawer,
                    onUndo = {
                        editorHolder[0]?.let { editor ->
                            editor.undo()
                            canUndo = editor.canUndo()
                            canRedo = editor.canRedo()
                        }
                    },
                    onRedo = {
                        editorHolder[0]?.let { editor ->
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
                    },
                    onCloseTab = ::closeTab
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
                if (activeFile != null) {
                    SoraCodeEditor(
                        fileKey = activeFile.path,
                        content = buffers[activeFile.path] ?: activeFile.content,
                        scopeName = activeFile.scopeName,
                        touchEnabled = drawerState.isClosed && drawerState.targetValue == DrawerValue.Closed,
                        onEditorReady = { editorHolder[0] = it },
                        onHistoryChange = { undo, redo ->
                            canUndo = undo
                            canRedo = redo
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                EditorBottomBar(
                    isConfigOpen = activeFile?.path == "build-settings.properties",
                    onOpenFiles = ::openDrawer,
                    onOpenConfig = { openFile("build-settings.properties") },
                    onOpenSigning = onOpenSigning,
                    onBuildAction = { action ->
                        persistCurrentBuffer()
                        onBuildAction(action)
                    },
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }
}
