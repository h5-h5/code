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
