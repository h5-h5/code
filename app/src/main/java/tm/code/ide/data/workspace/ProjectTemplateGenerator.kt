package tm.code.ide.data.workspace

import tm.code.ide.feature.projects.ProjectVisibility

private val NonAlphaNumRegex = Regex("[^A-Za-z0-9]")

object ProjectTemplateGenerator {

    fun generateFiles(
        appName: String,
        packageName: String,
        visibility: ProjectVisibility
    ): Map<String, String> {
        val packagePath = packageName.replace('.', '/')
        val themeName = "${appName.replace(NonAlphaNumRegex, "").ifEmpty { "App" }}Theme"
        val safeGradleName = escapeKotlinString(appName)
        val safeXmlName = escapeXml(appName)

        return linkedMapOf(
            "build-settings.properties" to buildSettingsProperties(appName, packageName, visibility),
            "settings.gradle.kts" to settingsGradle(safeGradleName),
            "build.gradle.kts" to rootBuildGradle(),
            "gradle.properties" to gradleProperties(),
            "gradle/wrapper/gradle-wrapper.properties" to gradleWrapperProperties(),
            "gradle/libs.versions.toml" to libsVersionsToml(),
            "app/build.gradle.kts" to appBuildGradle(),
            "app/proguard-rules.pro" to proguardRules(),
            "app/src/main/AndroidManifest.xml" to androidManifest(),
            "app/src/main/res/values/strings.xml" to stringsXml(safeXmlName),
            "app/src/main/res/values/themes.xml" to themesXml(),
            "app/src/main/java/$packagePath/MainActivity.kt" to mainActivityKt(
                packageName = packageName,
                appName = safeGradleName,
                themeName = themeName
            ),
            "app/src/main/java/$packagePath/ui/theme/Theme.kt" to themeKt(
                packageName = packageName,
                themeName = themeName
            ),
            ".github/workflows/build.yml" to githubWorkflowYml()
        )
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

    private fun buildSettingsProperties(
        appName: String,
        packageName: String,
        visibility: ProjectVisibility
    ): String =
        """
        app.name=$appName
        app.package=$packageName
        app.versionName=1.0.0
        app.versionCode=1

        sdk.min=26
        sdk.target=37

        build.type=debug
        build.abis=arm64-v8a

        proguard.minify=false
        proguard.shrinkResources=false

        project.visibility=${visibility.name.lowercase()}
        """.trimIndent() + "\n"

    private fun settingsGradle(safeAppName: String): String =
        """
        pluginManagement {
            repositories {
                google {
                    content {
                        includeGroupByRegex("com\\.android.*")
                        includeGroupByRegex("com\\.google.*")
                        includeGroupByRegex("androidx.*")
                    }
                }
                mavenCentral()
                gradlePluginPortal()
            }
        }

        dependencyResolutionManagement {
            repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
            repositories {
                google()
                mavenCentral()
            }
        }

        rootProject.name = "$safeAppName"
        include(":app")
        """.trimIndent() + "\n"

    private fun rootBuildGradle(): String =
        """
        plugins {
            alias(libs.plugins.android.application) apply false
            alias(libs.plugins.kotlin.compose) apply false
        }
        """.trimIndent() + "\n"

    private fun gradleProperties(): String =
        """
        org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
        org.gradle.parallel=true
        org.gradle.caching=true
        android.useAndroidX=true
        android.nonTransitiveRClass=true
        """.trimIndent() + "\n"

    private fun gradleWrapperProperties(): String =
        """
        distributionBase=GRADLE_USER_HOME
        distributionPath=wrapper/dists
        distributionUrl=https\://services.gradle.org/distributions/gradle-9.6.0-bin.zip
        networkTimeout=10000
        validateDistributionUrl=true
        zipStoreBase=GRADLE_USER_HOME
        zipStorePath=wrapper/dists
        """.trimIndent() + "\n"

    private fun libsVersionsToml(): String =
        """
        [versions]
        agp = "9.5.0"
        kotlin = "2.5.0"
        compose-bom = "2026.11.01"
        core-ktx = "1.19.1"
        activity-compose = "1.13.0"

        [libraries]
        androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "core-ktx" }
        androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activity-compose" }
        androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "compose-bom" }
        androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
        androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
        androidx-compose-foundation = { group = "androidx.compose.foundation", name = "foundation" }
        androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }

        [plugins]
        android-application = { id = "com.android.application", version.ref = "agp" }
        kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
        """.trimIndent() + "\n"

    private fun appBuildGradle(): String =
        """
        import java.util.Properties

        plugins {
            alias(libs.plugins.android.application)
            alias(libs.plugins.kotlin.compose)
        }

        val buildSettings = Properties().apply {
            val file = rootProject.file("build-settings.properties")
            if (file.exists()) {
                file.inputStream().use(::load)
            }
        }

        val appPackage = buildSettings.getProperty("app.package", "tm.code.app").trim()
        val appVersionName = buildSettings.getProperty("app.versionName", "1.0.0").trim()
        val appVersionCode = buildSettings.getProperty("app.versionCode", "1").trim().toIntOrNull() ?: 1
        val minSdkVersion = buildSettings.getProperty("sdk.min", "26").trim().toIntOrNull() ?: 26
        val targetSdkVersion = buildSettings.getProperty("sdk.target", "37").trim().toIntOrNull() ?: 37
        val abisRaw = buildSettings.getProperty("build.abis", "universal").trim()
        val minifyRelease = buildSettings.getProperty("proguard.minify", "false").trim().toBooleanStrictOrNull() ?: false
        val shrinkRelease = buildSettings.getProperty("proguard.shrinkResources", "false").trim().toBooleanStrictOrNull() ?: false

        android {
            namespace = appPackage

            compileSdk {
                version = release(37) {
                    minorApiLevel = 1
                }
            }

            defaultConfig {
                applicationId = appPackage
                minSdk = minSdkVersion
                targetSdk = targetSdkVersion
                versionCode = appVersionCode
                versionName = appVersionName

                if (abisRaw.isNotEmpty() && !abisRaw.equals("universal", ignoreCase = true)) {
                    ndk {
                        abiFilters += abisRaw
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                    }
                }
            }

            val ksPath = System.getenv("KEYSTORE_FILE")
            if (!ksPath.isNullOrBlank() && file(ksPath).exists()) {
                signingConfigs {
                    create("release") {
                        storeFile = file(ksPath)
                        storePassword = System.getenv("KEYSTORE_PASSWORD")
                        keyAlias = System.getenv("KEY_ALIAS")
                        keyPassword = System.getenv("KEY_PASSWORD")
                    }
                }
            }

            buildTypes {
                release {
                    isMinifyEnabled = minifyRelease
                    isShrinkResources = minifyRelease && shrinkRelease
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro"
                    )
                    signingConfigs.findByName("release")?.let { signingConfig = it }
                }
            }

            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }

            buildFeatures {
                compose = true
            }
        }

        dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(platform(libs.androidx.compose.bom))
            implementation(libs.androidx.compose.ui)
            implementation(libs.androidx.compose.ui.graphics)
            implementation(libs.androidx.compose.foundation)
            implementation(libs.androidx.compose.material3)
        }
        """.trimIndent() + "\n"

    private fun proguardRules(): String =
        """
        -dontwarn kotlin.**
        -keepattributes *Annotation*
        """.trimIndent() + "\n"

    private fun androidManifest(): String =
        """
        <?xml version="1.0" encoding="utf-8"?>
        <manifest xmlns:android="http://schemas.android.com/apk/res/android">

            <application
                android:allowBackup="true"
                android:label="@string/app_name"
                android:supportsRtl="true"
                android:theme="@style/Theme.App">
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
        """.trimIndent() + "\n"

    private fun stringsXml(safeXmlName: String): String =
        """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <string name="app_name">$safeXmlName</string>
        </resources>
        """.trimIndent() + "\n"

    private fun themesXml(): String =
        """
        <?xml version="1.0" encoding="utf-8"?>
        <resources>
            <style name="Theme.App" parent="android:Theme.Material.NoActionBar">
                <item name="android:windowBackground">#111318</item>
                <item name="android:statusBarColor">@android:color/transparent</item>
                <item name="android:navigationBarColor">@android:color/transparent</item>
            </style>
        </resources>
        """.trimIndent() + "\n"

    private fun mainActivityKt(
        packageName: String,
        appName: String,
        themeName: String
    ): String =
        """
        package $packageName

        import android.graphics.Color
        import android.os.Bundle
        import androidx.activity.ComponentActivity
        import androidx.activity.SystemBarStyle
        import androidx.activity.compose.setContent
        import androidx.activity.enableEdgeToEdge
        import androidx.compose.foundation.layout.Arrangement
        import androidx.compose.foundation.layout.Column
        import androidx.compose.foundation.layout.fillMaxSize
        import androidx.compose.foundation.layout.padding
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
        import $packageName.ui.theme.$themeName

        class MainActivity : ComponentActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
                )
                setContent {
                    $themeName {
                        HomeScreen()
                    }
                }
            }
        }

        @Composable
        fun HomeScreen() {
            var count by remember { mutableIntStateOf(0) }

            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "$appName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Button(onClick = { count++ }) {
                        Text(text = "Clicks: ${'$'}count")
                    }
                }
            }
        }
        """.trimIndent() + "\n"

    private fun themeKt(packageName: String, themeName: String): String =
        """
        package $packageName.ui.theme

        import androidx.compose.material3.MaterialTheme
        import androidx.compose.material3.darkColorScheme
        import androidx.compose.runtime.Composable
        import androidx.compose.ui.graphics.Color

        private val DarkColors = darkColorScheme(
            primary = Color(0xFFA8C7FA),
            onPrimary = Color(0xFF062E6F),
            background = Color(0xFF111318),
            onBackground = Color(0xFFE2E2E9),
            surface = Color(0xFF1D2026),
            onSurface = Color(0xFFE2E2E9)
        )

        @Composable
        fun $themeName(content: @Composable () -> Unit) {
            MaterialTheme(
                colorScheme = DarkColors,
                content = content
            )
        }
        """.trimIndent() + "\n"

    private fun githubWorkflowYml(): String =
        """
        name: Build APK

        on:
          workflow_dispatch:

        jobs:
          build:
            runs-on: ubuntu-latest

            steps:
              - name: Checkout
                uses: actions/checkout@v7

              - name: Setup Java
                uses: actions/setup-java@v6
                with:
                  distribution: temurin
                  java-version: "21"

              - name: Setup Android SDK
                run: |
                  set +o pipefail
                  yes | "${'$'}ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" --licenses > /dev/null
                  "${'$'}ANDROID_HOME/cmdline-tools/latest/bin/sdkmanager" "platforms;android-37.1"

              - name: Setup Gradle
                uses: gradle/actions/setup-gradle@v6
                with:
                  gradle-version: "9.6.0"

              - name: Prepare Signing
                env:
                  KEYSTORE_BASE64: ${'$'}{{ secrets.KEYSTORE_BASE64 }}
                run: |
                  if [ -n "${'$'}KEYSTORE_BASE64" ]; then
                    echo "${'$'}KEYSTORE_BASE64" | base64 -d > "${'$'}RUNNER_TEMP/release.keystore"
                    echo "KEYSTORE_FILE=${'$'}RUNNER_TEMP/release.keystore" >> "${'$'}GITHUB_ENV"
                  fi

              - name: Build APK
                env:
                  KEYSTORE_PASSWORD: ${'$'}{{ secrets.KEYSTORE_PASSWORD }}
                  KEY_ALIAS: ${'$'}{{ secrets.KEY_ALIAS }}
                  KEY_PASSWORD: ${'$'}{{ secrets.KEY_PASSWORD }}
                run: |
                  BUILD_TYPE=${'$'}(grep -E '^build\.type=' build-settings.properties | cut -d'=' -f2 | tr -d '[:space:]')
                  if [ "${'$'}BUILD_TYPE" = "release" ]; then
                    gradle assembleRelease --stacktrace
                    APK_PATH=${'$'}(find app/build/outputs/apk/release -name "*.apk" | head -n 1)
                  else
                    gradle assembleDebug --stacktrace
                    APK_PATH=${'$'}(find app/build/outputs/apk/debug -name "*.apk" | head -n 1)
                  fi
                  echo "APK_PATH=${'$'}APK_PATH" >> "${'$'}GITHUB_ENV"

              - name: Upload APK
                uses: actions/upload-artifact@v7
                with:
                  path: ${'$'}{{ env.APK_PATH }}
                  archive: false
                  if-no-files-found: error
        """.trimIndent() + "\n"
}
