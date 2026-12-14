package tm.code.ide.data.workspace

import android.content.Context
import java.io.File
import java.util.Properties
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import tm.code.ide.feature.editor.EditorTabFile
import tm.code.ide.feature.editor.TextMateSetup
import tm.code.ide.feature.projects.ProjectBuildStatus
import tm.code.ide.feature.projects.ProjectItem
import tm.code.ide.feature.projects.ProjectVisibility

private val HiddenRootEntries = setOf(".github", ".git", ".gradle", "build")
private val SlugCleanupRegex = Regex("[^a-z0-9]+")

data class LoadedProjectWorkspace(
    val files: List<EditorTabFile>,
    val directories: Set<String>
)

class LocalProjectStore(context: Context) {

    private val appContext = context.applicationContext
    private val rootDir = File(appContext.filesDir, "projects")
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun listProjects(): List<ProjectItem> {
        if (!rootDir.exists()) return emptyList()
        val dirs = rootDir.listFiles { file -> file.isDirectory } ?: return emptyList()
        return dirs
            .map { dir -> dir to dir.lastModified() }
            .sortedByDescending { it.second }
            .mapIndexed { index, (dir, _) -> readProjectSummary(dir, index) }
    }

    fun createProject(
        name: String,
        packageName: String,
        visibility: ProjectVisibility
    ): ProjectItem {
        rootDir.mkdirs()
        val dirName = allocateDirectoryName(name)
        val projectDir = File(rootDir, dirName)
        ProjectTemplateGenerator.writeProject(
            assets = appContext.assets,
            projectDir = projectDir,
            appName = name,
            packageName = packageName,
            visibility = visibility
        )
        val count = rootDir.listFiles { file -> file.isDirectory }?.size ?: 1
        return readProjectSummary(projectDir, styleSeed = (count - 1).coerceAtLeast(0))
    }

    fun loadWorkspace(projectId: String): LoadedProjectWorkspace {
        val projectDir = File(rootDir, projectId)
        if (!projectDir.exists()) {
            return LoadedProjectWorkspace(emptyList(), emptySet())
        }

        val files = mutableListOf<EditorTabFile>()
        val directories = mutableSetOf<String>()

        fun scan(dir: File, prefix: String) {
            val children = dir.listFiles() ?: return
            for (child in children) {
                if (prefix.isEmpty() && child.name in HiddenRootEntries) continue
                val relativePath = if (prefix.isEmpty()) child.name else "$prefix/${child.name}"
                if (child.isDirectory) {
                    directories.add(relativePath)
                    scan(child, relativePath)
                } else if (child.isFile) {
                    files.add(
                        EditorTabFile(
                            path = relativePath,
                            title = child.name,
                            scopeName = detectScopeName(child.name)
                        )
                    )
                }
            }
        }

        scan(projectDir, "")
        return LoadedProjectWorkspace(
            files = files.sortedBy { it.path },
            directories = directories
        )
    }

    fun readFile(projectId: String, relativePath: String): String {
        val target = resolveSafe(projectId, relativePath) ?: return ""
        return if (target.isFile) target.readText() else ""
    }

    fun saveFile(projectId: String, relativePath: String, content: String) {
        val target = resolveSafe(projectId, relativePath) ?: return
        target.parentFile?.mkdirs()
        target.writeText(content)
        File(rootDir, projectId).setLastModified(System.currentTimeMillis())
    }

    fun saveFileAsync(projectId: String, relativePath: String, content: String) {
        ioScope.launch {
            saveFile(projectId, relativePath, content)
        }
    }

    fun createFolder(projectId: String, relativePath: String) {
        val target = resolveSafe(projectId, relativePath) ?: return
        target.mkdirs()
    }

    private fun resolveSafe(projectId: String, relativePath: String): File? {
        val projectRoot = File(rootDir, projectId).canonicalFile
        val target = File(projectRoot, relativePath).canonicalFile
        val rootPrefix = projectRoot.path + File.separator
        return if (target.path.startsWith(rootPrefix)) target else null
    }

    private fun allocateDirectoryName(appName: String): String {
        val base = appName
            .lowercase()
            .replace(SlugCleanupRegex, "-")
            .trim('-')
            .ifEmpty { "project" }
        var candidate = base
        var suffix = 2
        while (File(rootDir, candidate).exists()) {
            candidate = "$base-$suffix"
            suffix++
        }
        return candidate
    }

    private fun readProjectSummary(dir: File, styleSeed: Int): ProjectItem {
        val props = Properties()
        val settingsFile = File(dir, "build-settings.properties")
        if (settingsFile.exists()) {
            settingsFile.inputStream().use(props::load)
        }
        val name = props.getProperty("app.name")?.trim().orEmpty().ifEmpty { dir.name }
        val pkg = props.getProperty("app.package")?.trim().orEmpty().ifEmpty { "tm.code.${dir.name}" }
        val buildType = props.getProperty("build.type")?.trim().orEmpty().ifEmpty { "debug" }
        val abis = props.getProperty("build.abis")?.trim().orEmpty().ifEmpty { "arm64-v8a" }
        val meta = "${buildType.replaceFirstChar { it.uppercase() }} · $abis"
        return ProjectItem(
            id = dir.name,
            name = name,
            packageName = pkg,
            meta = meta,
            status = ProjectBuildStatus.Draft,
            styleSeed = styleSeed
        )
    }

    private fun detectScopeName(fileName: String): String? =
        if (fileName.endsWith(".kt") || fileName.endsWith(".kts")) {
            TextMateSetup.KotlinScope
        } else {
            null
        }
}
