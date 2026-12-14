package tm.code.ide.feature.projects

import androidx.compose.runtime.Immutable

private val WhitespaceRegex = Regex("\\s+")
private val NonPackageCharRegex = Regex("[^a-z0-9]")

enum class ProjectBuildStatus {
    Ready,
    Failed,
    Draft
}

enum class ProjectVisibility {
    Public,
    Private
}

@Immutable
data class ProjectItem(
    val id: String,
    val name: String,
    val packageName: String,
    val meta: String,
    val status: ProjectBuildStatus,
    val styleSeed: Int,
    val monogram: String = buildMonogram(name)
)

private fun buildMonogram(name: String): String {
    val trimmed = name.trim()
    val parts = trimmed.split(WhitespaceRegex).filter { it.isNotEmpty() }
    return when {
        parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
        trimmed.length >= 2 -> trimmed.take(2).uppercase()
        trimmed.isNotEmpty() -> trimmed.uppercase()
        else -> "AP"
    }
}

fun buildDefaultPackageName(appName: String): String {
    val slug = appName
        .lowercase()
        .replace(NonPackageCharRegex, "")
        .dropWhile { it.isDigit() }
        .ifEmpty { "myapp" }
    return "tm.code.$slug"
}
