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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    val context = LocalContext.current
    val view = LocalView.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val restoreIme = remember { booleanArrayOf(false) }

    val isDrawerClosed by remember { derivedStateOf { drawerState.isClosed } }
    val drawerGesturesEnabled by remember { derivedStateOf { drawerState.isOpen } }
    val editorTouchEnabled by remember {
        derivedStateOf { drawerState.isClosed && drawerState.targetValue == DrawerValue.Closed }
    }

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
    var loadedFile by remember(projectId) { mutableStateOf<EditorTabFile?>(null) }
    val editorHolder = remember { arrayOfNulls<CodeEditor>(1) }
    var selectedIndex by rememberSaveable(projectId) { mutableIntStateOf(0) }
    var canUndo by remember { mutableStateOf(false) }
    var canRedo by remember { mutableStateOf(false) }

    LaunchedEffect(projectId) {
        buffers.clear()
        loadedFile = null
        val (loaded, initialTabs, initialActive) = withContext(Dispatchers.IO) {
            TextMateSetup.ensureInitialized(context)
            val workspace = projectStore.loadWorkspace(projectId)
            val mainPath = workspace.files.firstOrNull { it.title == "MainActivity.kt" }?.path
            val settingsPath = workspace.files.firstOrNull { it.path == "build-settings.properties" }?.path
            val tabs = listOfNotNull(mainPath, settingsPath).ifEmpty {
                workspace.files.take(1).map { it.path }
            }
            val firstFile = tabs.firstOrNull()?.let { path ->
                workspace.files.firstOrNull { it.path == path }?.copy(
                    content = projectStore.readFile(projectId, path)
                )
            }
            Triple(workspace, tabs, firstFile)
        }
        projectFiles = loaded.files
        extraDirs = loaded.directories
        openPaths = initialTabs
        selectedIndex = 0
        if (initialActive != null) {
            buffers[initialActive.path] = initialActive.content
            loadedFile = initialActive
        }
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

    LaunchedEffect(projectId, activeFile?.path) {
        val target = activeFile ?: return@LaunchedEffect
        val cached = buffers[target.path]
        if (cached != null) {
            if (loadedFile?.path != target.path) {
                loadedFile = target.copy(content = cached)
            }
        } else {
            val content = withContext(Dispatchers.IO) {
                projectStore.readFile(projectId, target.path)
            }
            buffers[target.path] = content
            loadedFile = target.copy(content = content)
        }
    }

    fun captureDirtyBuffer(): Pair<String, String>? {
        val current = loadedFile ?: return null
        val text = editorHolder[0]?.text?.toString() ?: return null
        if (buffers[current.path] == text) return null
        buffers[current.path] = text
        return current.path to text
    }

    fun persistCurrentBuffer() {
        val (path, text) = captureDirtyBuffer() ?: return
        projectStore.saveFileAsync(projectId, path, text)
    }

    DisposableEffect(projectId, loadedFile?.path) {
        onDispose {
            val (path, text) = captureDirtyBuffer() ?: return@onDispose
            projectStore.saveFileAsync(projectId, path, text)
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

    LaunchedEffect(isDrawerClosed) {
        if (isDrawerClosed && restoreIme[0]) {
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
        gesturesEnabled = drawerGesturesEnabled,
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
                        projectStore.saveFileAsync(projectId, created.path, created.content)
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
                val displayedFile = loadedFile
                if (displayedFile != null) {
                    SoraCodeEditor(
                        fileKey = displayedFile.path,
                        content = buffers[displayedFile.path] ?: displayedFile.content,
                        scopeName = displayedFile.scopeName,
                        touchEnabled = editorTouchEnabled,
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
