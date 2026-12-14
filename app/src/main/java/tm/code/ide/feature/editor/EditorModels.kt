package tm.code.ide.feature.editor

import androidx.compose.runtime.Immutable

@Immutable
data class EditorTabFile(
    val path: String,
    val title: String,
    val scopeName: String?,
    val content: String
)

fun buildStarterProjectFiles(projectName: String, packageName: String): List<EditorTabFile> = listOf(
    EditorTabFile(
        path = "app/src/main/java/${packageName.replace('.', '/')}/MainActivity.kt",
        title = "MainActivity.kt",
        scopeName = TextMateSetup.KotlinScope,
        content = buildStarterKotlinCode(projectName, packageName)
    ),
    EditorTabFile(
        path = "build-settings.properties",
        title = "build-settings.properties",
        scopeName = null,
        content = buildStarterSettingsProperties(projectName, packageName)
    )
)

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
