package tm.code.ide.data.workspace

import android.content.res.AssetManager
import java.io.File
import tm.code.ide.feature.projects.ProjectVisibility

private const val ComposeTemplateRoot = "templates/compose"
private val NonAlphaNumRegex = Regex("[^A-Za-z0-9]")

object ProjectTemplateGenerator {

    fun writeProject(
        assets: AssetManager,
        projectDir: File,
        appName: String,
        packageName: String,
        visibility: ProjectVisibility
    ) {
        val packagePath = packageName.replace('.', '/')
        val themeName = "${appName.replace(NonAlphaNumRegex, "").ifEmpty { "App" }}Theme"
        val tokens = mapOf(
            "{{APP_NAME}}" to appName,
            "{{APP_NAME_KOTLIN}}" to escapeKotlinString(appName),
            "{{APP_NAME_XML}}" to escapeXml(appName),
            "{{PACKAGE_NAME}}" to packageName,
            "{{THEME_NAME}}" to themeName,
            "{{VISIBILITY}}" to visibility.name.lowercase()
        )

        fun copyTree(assetPath: String, relativeOutput: String) {
            val children = assets.list(assetPath)
            if (children.isNullOrEmpty()) {
                val raw = assets.open(assetPath).bufferedReader().use { it.readText() }
                val rendered = applyTokens(raw, tokens)
                val target = File(projectDir, relativeOutput)
                target.parentFile?.mkdirs()
                target.writeText(rendered)
                return
            }

            for (child in children) {
                val mappedSegment = mapPathSegment(child, packagePath)
                val nextAsset = "$assetPath/$child"
                val nextRelative = if (relativeOutput.isEmpty()) mappedSegment else "$relativeOutput/$mappedSegment"
                copyTree(nextAsset, nextRelative)
            }
        }

        copyTree(ComposeTemplateRoot, "")
    }

    private fun mapPathSegment(segment: String, packagePath: String): String =
        segment
            .replace("__PACKAGE_PATH__", packagePath)
            .replace("__DOT__", ".")

    private fun applyTokens(content: String, tokens: Map<String, String>): String {
        var result = content
        for ((placeholder, value) in tokens) {
            if (result.contains(placeholder)) {
                result = result.replace(placeholder, value)
            }
        }
        return result
    }

    private fun escapeKotlinString(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"").replace("$", "\\$")

    private fun escapeXml(value: String): String =
        value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "\\'")
}
