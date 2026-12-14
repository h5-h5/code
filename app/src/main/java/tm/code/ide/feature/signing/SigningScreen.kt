@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.signing

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tm.code.ide.R
import tm.code.ide.ui.theme.LocalCodeSemanticColors

@Composable
fun SigningScreen(
    projectName: String,
    activeConfig: SigningConfig?,
    onSaveConfig: (SigningConfig) -> Unit,
    onRemoveConfig: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    var replacing by rememberSaveable { mutableStateOf(false) }
    var mode by rememberSaveable { mutableStateOf(SigningMode.Generate) }
    var generateAlias by rememberSaveable { mutableStateOf("release-key") }
    var generatePassword by remember { mutableStateOf("") }
    var owner by rememberSaveable { mutableStateOf("") }
    var saveBackup by rememberSaveable { mutableStateOf(true) }

    var pickedFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var importAlias by rememberSaveable { mutableStateOf("") }
    var importPassword by remember { mutableStateOf("") }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                pickedFileName = withContext(Dispatchers.IO) {
                    resolveDisplayName(context, uri)
                }
            }
        }
    }

    val showingActive = activeConfig != null && !replacing

    fun handleBack() {
        if (replacing && activeConfig != null) {
            replacing = false
        } else {
            onBack()
        }
    }

    BackHandler(onBack = ::handleBack)

    Scaffold(
        containerColor = colors.background,
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.signing_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                subtitle = {
                    if (projectName.isNotEmpty()) {
                        Text(
                            text = projectName,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = ::handleBack,
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                actions = {
                    val configured = activeConfig != null
                    Badge(
                        containerColor = if (configured) semantic.successContainer else colors.surfaceContainerHigh,
                        contentColor = if (configured) semantic.onSuccessContainer else colors.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (configured) R.string.signing_status_configured else R.string.signing_status_not_set
                            ),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onSurface,
                    subtitleContentColor = colors.onSurfaceVariant,
                    navigationIconContentColor = colors.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SigningSecurityNotice()

            AnimatedContent(
                targetState = showingActive,
                transitionSpec = {
                    (fadeIn(effectsSpec) + slideInVertically(
                        animationSpec = spatialSpec,
                        initialOffsetY = { it / 8 }
                    )) togetherWith fadeOut(effectsSpec)
                },
                label = "SigningState"
            ) { isActive ->
                if (isActive && activeConfig != null) {
                    ActiveSigningSection(
                        config = activeConfig,
                        onReplace = { replacing = true },
                        onRemove = {
                            replacing = false
                            onRemoveConfig()
                        }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SigningModeSwitcher(
                            mode = mode,
                            onModeChange = { mode = it }
                        )

                        AnimatedContent(
                            targetState = mode,
                            transitionSpec = {
                                (fadeIn(effectsSpec) + slideInVertically(
                                    animationSpec = spatialSpec,
                                    initialOffsetY = { it / 10 }
                                )) togetherWith fadeOut(effectsSpec)
                            },
                            label = "SigningMode"
                        ) { selectedMode ->
                            when (selectedMode) {
                                SigningMode.Generate -> GenerateKeystoreSection(
                                    alias = generateAlias,
                                    onAliasChange = { generateAlias = it },
                                    password = generatePassword,
                                    onPasswordChange = { generatePassword = it },
                                    owner = owner,
                                    onOwnerChange = { owner = it },
                                    saveBackup = saveBackup,
                                    onSaveBackupChange = { saveBackup = it },
                                    onGenerate = {
                                        onSaveConfig(
                                            SigningConfig(
                                                alias = generateAlias.trim(),
                                                sourceLabel = "",
                                                generated = true
                                            )
                                        )
                                        generatePassword = ""
                                        replacing = false
                                    }
                                )
                                SigningMode.Import -> ImportKeystoreSection(
                                    pickedFileName = pickedFileName,
                                    onPickFile = { filePicker.launch(arrayOf("*/*")) },
                                    alias = importAlias,
                                    onAliasChange = { importAlias = it },
                                    password = importPassword,
                                    onPasswordChange = { importPassword = it },
                                    onSave = {
                                        onSaveConfig(
                                            SigningConfig(
                                                alias = importAlias.trim(),
                                                sourceLabel = pickedFileName.orEmpty(),
                                                generated = false
                                            )
                                        )
                                        importPassword = ""
                                        replacing = false
                                    }
                                )
                            }
                        }

                        if (replacing && activeConfig != null) {
                            TextButton(
                                onClick = { replacing = false },
                                shapes = ButtonDefaults.shapes(),
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text(
                                    text = stringResource(R.string.signing_cancel_replace),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    val queried = context.contentResolver.query(
        uri,
        arrayOf(OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null
    )?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
    return queried?.takeIf { it.isNotBlank() }
        ?: uri.lastPathSegment?.substringAfterLast('/')
        ?: "release.keystore"
}
