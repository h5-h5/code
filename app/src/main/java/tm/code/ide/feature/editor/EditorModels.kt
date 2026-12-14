package tm.code.ide.feature.editor

import androidx.compose.runtime.Immutable

private val NonAlphaNumRegex = Regex("[^A-Za-z0-9]")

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

fun buildStarterProjectFiles(projectName: String, packageName: String): List<EditorTabFile> = listOf(
    EditorTabFile(
        path = "app/src/main/java/$packageName/MainActivity.kt",
        title = "MainActivity.kt",
        scopeName = TextMateSetup.KotlinScope,
        content = buildStarterKotlinCode(projectName, packageName)
    ),
    EditorTabFile(
        path = "app/src/main/java/$packageName/Theme.kt",
        title = "Theme.kt",
        scopeName = TextMateSetup.KotlinScope,
        content = buildStarterThemeCode(projectName, packageName)
    ),
    EditorTabFile(
        path = "app/src/main/AndroidManifest.xml",
        title = "AndroidManifest.xml",
        scopeName = null,
        content = buildStarterManifest(projectName)
    ),
    EditorTabFile(
        path = "app/build.gradle.kts",
        title = "build.gradle.kts",
        scopeName = TextMateSetup.KotlinScope,
        content = buildStarterGradleCode(packageName)
    ),
    EditorTabFile(
        path = "build-settings.properties",
        title = "build-settings.properties",
        scopeName = null,
        content = buildStarterSettingsProperties(projectName, packageName)
    ),
    EditorTabFile(
        path = "proguard-rules.pro",
        title = "proguard-rules.pro",
        scopeName = null,
        content = "-dontwarn kotlin.**\n-keepattributes *Annotation*"
    )
)

fun defaultExpandedDirectories(packageName: String): Set<String> = setOf(
    "app",
    "app/src",
    "app/src/main",
    "app/src/main/java",
    "app/src/main/java/$packageName"
)

fun createNewProjectFile(rawName: String, packageName: String): EditorTabFile {
    val cleanName = rawName.trim().substringAfterLast('/').ifEmpty { "Untitled.kt" }
    val isKotlin = cleanName.endsWith(".kt")
    val path = if (isKotlin) {
        "app/src/main/java/$packageName/$cleanName"
    } else {
        cleanName
    }
    val content = if (isKotlin) {
        "package $packageName\n\n"
    } else {
        ""
    }
    return EditorTabFile(
        path = path,
        title = cleanName,
        scopeName = if (isKotlin || cleanName.endsWith(".kts")) TextMateSetup.KotlinScope else null,
        content = content
    )
}

private class MutableFolder(val name: String, val path: String) {
    val folders = sortedMapOf<String, MutableFolder>()
    val files = sortedMapOf<String, EditorTabFile>()
}

fun buildVisibleTree(
    files: List<EditorTabFile>,
    expandedDirs: Set<String>
): List<TreeNode> {
    val root = MutableFolder("", "")
    for (file in files) {
        val segments = file.path.split('/').filter { it.isNotEmpty() }
        var cursor = root
        var builtPath = ""
        for (i in 0 until segments.lastIndex) {
            val seg = segments[i]
            builtPath = if (builtPath.isEmpty()) seg else "$builtPath/$seg"
            cursor = cursor.folders.getOrPut(seg) { MutableFolder(seg, builtPath) }
        }
        cursor.files[segments.last()] = file
    }

    val result = mutableListOf<TreeNode>()
    fun walk(folder: MutableFolder, depth: Int) {
        for (child in folder.folders.values) {
            val expanded = child.path in expandedDirs
            result.add(
                TreeNode(
                    path = child.path,
                    name = child.name,
                    isDirectory = true,
                    depth = depth,
                    isExpanded = expanded
                )
            )
            if (expanded) {
                walk(child, depth + 1)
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

private fun buildStarterKotlinCode(projectName: String, packageName: String): String =
    """
    package $packageName

    import android.os.Bundle
    import androidx.activity.ComponentActivity
    import androidx.activity.compose.setContent
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.material3.Button
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.Surface
    import androidx.compose.material3.Text
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableIntStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.unit.dp

    class MainActivity : ComponentActivity() {
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContent {
                MaterialTheme {
                    HomeScreen()
                }
            }
        }
    }

    @Composable
    fun HomeScreen() {
        var count by remember { mutableIntStateOf(0) }

        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = "$projectName")
                Button(onClick = { count++ }) {
                    Text(text = "Clicks: ${'$'}count")
                }
            }
        }
    }
    """.trimIndent()

private fun buildStarterThemeCode(projectName: String, packageName: String): String =
    """
    package $packageName

    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.darkColorScheme
    import androidx.compose.runtime.Composable
    import androidx.compose.ui.graphics.Color

    private val AppColors = darkColorScheme(
        primary = Color(0xFFA8C7FA),
        background = Color(0xFF111318),
        surface = Color(0xFF1D2026)
    )

    @Composable
    fun ${projectName.replace(NonAlphaNumRegex, "").ifEmpty { "App" }}Theme(
        content: @Composable () -> Unit
    ) {
        MaterialTheme(
            colorScheme = AppColors,
            content = content
        )
    }
    """.trimIndent()

private fun buildStarterManifest(projectName: String): String =
    """
    <manifest xmlns:android="http://schemas.android.com/apk/res/android">
        <application android:label="$projectName">
            <activity
                android:name=".MainActivity"
                android:exported="true">
                <intent-filter>
                    <action android:name="android.intent.action.MAIN" />
                    <category android:name="android.intent.category.LAUNCHER" />
                </intent-filter>
            </activity>
        </application>
    </manifest>
    """.trimIndent()

private fun buildStarterGradleCode(packageName: String): String =
    """
    plugins {
        id("com.android.application")
        id("org.jetbrains.kotlin.plugin.compose")
    }

    android {
        namespace = "$packageName"
        compileSdk = 37
    }
    """.trimIndent()

private fun buildStarterSettingsProperties(projectName: String, packageName: String): String =
    """
    app.name=$projectName
    app.package=$packageName
    app.versionName=1.0.0
    app.versionCode=1

    sdk.min=26
    sdk.target=37

    build.type=debug
    build.abis=arm64-v8a

    proguard.minify=false
    proguard.shrinkResources=false
    """.trimIndent()
