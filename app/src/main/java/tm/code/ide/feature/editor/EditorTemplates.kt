package tm.code.ide.feature.editor

private val NonAlphaNumRegex = Regex("[^A-Za-z0-9]")

internal fun buildStarterProjectFiles(projectName: String, packageName: String): List<EditorTabFile> = listOf(
    EditorTabFile(
        path = "app/src/main/java/$packageName/MainActivity.kt",
        title = "MainActivity.kt",
        scopeName = TextMateSetup.KotlinScope,
        content = starterMainActivity(projectName, packageName)
    ),
    EditorTabFile(
        path = "app/src/main/java/$packageName/Theme.kt",
        title = "Theme.kt",
        scopeName = TextMateSetup.KotlinScope,
        content = starterTheme(projectName, packageName)
    ),
    EditorTabFile(
        path = "app/src/main/AndroidManifest.xml",
        title = "AndroidManifest.xml",
        scopeName = null,
        content = starterManifest(projectName)
    ),
    EditorTabFile(
        path = "app/build.gradle.kts",
        title = "build.gradle.kts",
        scopeName = TextMateSetup.KotlinScope,
        content = starterGradle(packageName)
    ),
    EditorTabFile(
        path = "build-settings.properties",
        title = "build-settings.properties",
        scopeName = null,
        content = starterSettingsProperties(projectName, packageName)
    ),
    EditorTabFile(
        path = "proguard-rules.pro",
        title = "proguard-rules.pro",
        scopeName = null,
        content = "-dontwarn kotlin.**\n-keepattributes *Annotation*"
    )
)

private fun starterMainActivity(projectName: String, packageName: String): String =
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

private fun starterTheme(projectName: String, packageName: String): String =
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

private fun starterManifest(projectName: String): String =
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

private fun starterGradle(packageName: String): String =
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

private fun starterSettingsProperties(projectName: String, packageName: String): String =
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
