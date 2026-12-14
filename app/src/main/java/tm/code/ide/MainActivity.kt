@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.IntOffset
import tm.code.ide.data.workspace.LocalProjectStore
import tm.code.ide.feature.editor.EditorScreen
import tm.code.ide.feature.projects.ProjectsScreen
import tm.code.ide.feature.signin.SignInScreen
import tm.code.ide.feature.signing.SigningConfig
import tm.code.ide.feature.signing.SigningScreen
import tm.code.ide.ui.theme.CodeTheme

private enum class AppDestination {
    SignIn,
    Projects,
    Editor,
    Signing
}

class MainActivity : ComponentActivity() {

    private val projectStore by lazy { LocalProjectStore(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            CodeTheme {
                CodeApp(projectStore = projectStore)
            }
        }
    }
}

@Composable
private fun CodeApp(projectStore: LocalProjectStore) {
    var destination by rememberSaveable { mutableStateOf(AppDestination.SignIn) }
    var activeProjectId by rememberSaveable { mutableStateOf("") }
    var activeProjectName by rememberSaveable { mutableStateOf("") }
    var activeProjectPackage by rememberSaveable { mutableStateOf("") }
    val signingConfigs = remember { mutableStateMapOf<String, SigningConfig>() }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    AnimatedContent(
        targetState = destination,
        transitionSpec = {
            (fadeIn(effectsSpec) + slideInHorizontally(
                animationSpec = spatialSpec,
                initialOffsetX = { it / 8 }
            )) togetherWith fadeOut(effectsSpec)
        },
        label = "AppDestination"
    ) { screen ->
        when (screen) {
            AppDestination.SignIn -> SignInScreen(
                onSignedIn = { destination = AppDestination.Projects }
            )
            AppDestination.Projects -> ProjectsScreen(
                projectStore = projectStore,
                onOpenProject = { project ->
                    activeProjectId = project.id
                    activeProjectName = project.name
                    activeProjectPackage = project.packageName
                    destination = AppDestination.Editor
                }
            )
            AppDestination.Editor -> EditorScreen(
                projectId = activeProjectId,
                projectName = activeProjectName,
                packageName = activeProjectPackage,
                projectStore = projectStore,
                onBack = { destination = AppDestination.Projects },
                onOpenSigning = { destination = AppDestination.Signing }
            )
            AppDestination.Signing -> SigningScreen(
                projectName = activeProjectName,
                activeConfig = signingConfigs[activeProjectId],
                onSaveConfig = { config -> signingConfigs[activeProjectId] = config },
                onRemoveConfig = { signingConfigs.remove(activeProjectId) },
                onBack = { destination = AppDestination.Editor }
            )
        }
    }
}
