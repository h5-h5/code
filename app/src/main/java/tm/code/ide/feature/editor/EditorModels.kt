package tm.code.ide.feature.editor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeSemanticColors

enum class EditorBuildAction {
    Default,
    Debug,
    Release,
    Output
}

@Immutable
data class EditorTabFile(
    val path: String,
    val title: String,
    val scopeName: String?,
    val content: String
)

@Immutable
data class TreeNode(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val depth: Int,
    val isExpanded: Boolean = false
)

internal fun resolveFileIcon(
    fileName: String,
    semantic: CodeSemanticColors,
    fallbackTint: Color
): Pair<Int, Color> = when {
    fileName.endsWith(".gradle.kts") || fileName.endsWith(".gradle") -> R.drawable.ic_gradle to semantic.fileGradle
    fileName.endsWith(".kt") || fileName.endsWith(".kts") -> R.drawable.ic_kotlin to semantic.fileKotlin
    fileName.endsWith(".properties") -> R.drawable.ic_tune to semantic.fileConfig
    fileName.endsWith(".xml") -> R.drawable.ic_code to semantic.fileXml
    fileName.endsWith(".pro") -> R.drawable.ic_shield to semantic.fileRules
    else -> R.drawable.ic_description to fallbackTint
}

internal fun defaultExpandedDirectories(packageName: String): Set<String> = setOf(
    "app",
    "app/src",
    "app/src/main",
    "app/src/main/java",
    "app/src/main/java/$packageName"
)

internal fun ancestorDirectories(filePath: String): List<String> {
    val parent = filePath.substringBeforeLast('/', "")
    if (parent.isEmpty()) return emptyList()
    val parts = parent.split('/')
    return List(parts.size) { index -> parts.take(index + 1).joinToString("/") }
}

internal fun createNewProjectFile(
    rawName: String,
    targetDir: String,
    packageName: String
): EditorTabFile {
    val cleanRelative = rawName.trim().trim('/').ifEmpty { "Untitled.kt" }
    val baseDir = targetDir.trim().trim('/')
    val fullPath = if (baseDir.isEmpty()) cleanRelative else "$baseDir/$cleanRelative"
    val fileName = fullPath.substringAfterLast('/')
    val isKotlin = fileName.endsWith(".kt")
    val content = if (isKotlin) {
        val resolvedPackage = resolveKotlinPackage(fullPath, packageName)
        "package $resolvedPackage\n\n"
    } else {
        ""
    }
    return EditorTabFile(
        path = fullPath,
        title = fileName,
        scopeName = if (isKotlin || fileName.endsWith(".kts")) TextMateSetup.KotlinScope else null,
        content = content
    )
}

internal fun createNewFolderPath(rawName: String, targetDir: String): String {
    val cleanRelative = rawName.trim().trim('/').ifEmpty { "untitled" }
    val baseDir = targetDir.trim().trim('/')
    return if (baseDir.isEmpty()) cleanRelative else "$baseDir/$cleanRelative"
}

private fun resolveKotlinPackage(filePath: String, fallbackPackage: String): String {
    val dir = filePath.substringBeforeLast('/', "")
    val javaRoot = "app/src/main/java/"
    if (!dir.startsWith(javaRoot)) return fallbackPackage
    val suffix = dir.removePrefix(javaRoot).trim('/').replace('/', '.')
    return suffix.ifEmpty { fallbackPackage }
}

private class MutableFolder(val name: String, val path: String) {
    val folders = sortedMapOf<String, MutableFolder>()
    val files = sortedMapOf<String, EditorTabFile>()
}

internal fun buildVisibleTree(
    files: List<EditorTabFile>,
    expandedDirs: Set<String>,
    extraDirectories: Set<String> = emptySet()
): List<TreeNode> {
    val root = MutableFolder("", "")
    fun ensureDir(segments: List<String>): MutableFolder {
        var cursor = root
        var builtPath = ""
        for (seg in segments) {
            builtPath = if (builtPath.isEmpty()) seg else "$builtPath/$seg"
            cursor = cursor.folders.getOrPut(seg) { MutableFolder(seg, builtPath) }
        }
        return cursor
    }

    for (dir in extraDirectories) {
        val segments = dir.split('/').filter { it.isNotEmpty() }
        if (segments.isNotEmpty()) {
            ensureDir(segments)
        }
    }

    for (file in files) {
        val segments = file.path.split('/').filter { it.isNotEmpty() }
        if (segments.isEmpty()) continue
        val parent = ensureDir(segments.dropLast(1))
        parent.files[segments.last()] = file
    }

    val result = mutableListOf<TreeNode>()
    fun walk(folder: MutableFolder, depth: Int) {
        for (child in folder.folders.values) {
            var current = child
            val label = StringBuilder(child.name)
            while (current.folders.size == 1 && current.files.isEmpty()) {
                current = current.folders.values.first()
                label.append('/').append(current.name)
            }
            val expanded = current.path in expandedDirs
            result.add(
                TreeNode(
                    path = current.path,
                    name = label.toString(),
                    isDirectory = true,
                    depth = depth,
                    isExpanded = expanded
                )
            )
            if (expanded) {
                walk(current, depth + 1)
            }
        }
        for (file in folder.files.values) {
            result.add(
                TreeNode(
                    path = file.path,
                    name = file.title,
                    isDirectory = false,
                    depth = depth
                )
            )
        }
    }
    walk(root, 0)
    return result
}
