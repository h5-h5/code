@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyMedium

internal enum class CreateDialogMode {
    File,
    Folder
}

private data class CreateRequest(
    val mode: CreateDialogMode,
    val targetDir: String
)

@Composable
internal fun EditorFileDrawerSheet(
    projectName: String,
    packageName: String,
    treeNodes: List<TreeNode>,
    activeFilePath: String,
    targetDir: String,
    onSelectTargetDir: (String) -> Unit,
    onToggleDirectory: (String) -> Unit,
    onSelectFile: (String) -> Unit,
    onCreateFile: (name: String, targetDir: String) -> Unit,
    onCreateFolder: (name: String, targetDir: String) -> Unit,
    onBackToProjects: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var createRequest by remember { mutableStateOf<CreateRequest?>(null) }
    val guideColor = colors.outlineVariant.copy(alpha = 0.35f)

    ModalDrawerSheet(
        drawerContainerColor = colors.surfaceContainerLow,
        drawerContentColor = colors.onSurface,
        modifier = Modifier.width(304.dp)
    ) {
        DrawerHeader(
            projectName = projectName,
            packageName = packageName,
            onBackToProjects = onBackToProjects
        )

        HorizontalDivider(color = colors.surfaceContainerHigh)

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            items(
                items = treeNodes,
                key = { it.path },
                contentType = { if (it.isDirectory) "dir" else "file" }
            ) { node ->
                val isSelectedFile = !node.isDirectory && node.path == activeFilePath
                val isSelectedDir = node.isDirectory && node.path == targetDir
                TreeNodeRow(
                    node = node,
                    selectedFile = isSelectedFile,
                    selectedDir = isSelectedDir,
                    guideColor = guideColor,
                    onClick = {
                        if (node.isDirectory) {
                            onSelectTargetDir(node.path)
                            onToggleDirectory(node.path)
                        } else {
                            onSelectTargetDir(node.path.substringBeforeLast('/', ""))
                            onSelectFile(node.path)
                        }
                    },
                    onCreateHere = { mode ->
                        val dir = if (node.isDirectory) {
                            node.path
                        } else {
                            node.path.substringBeforeLast('/', "")
                        }
                        onSelectTargetDir(dir)
                        createRequest = CreateRequest(mode, dir)
                    },
                    modifier = Modifier.animateItem()
                )
            }
        }

        HorizontalDivider(color = colors.surfaceContainerHigh)

        DrawerActionFooter(
            targetDir = targetDir,
            onResetRoot = { onSelectTargetDir("") },
            onNewFileClick = { createRequest = CreateRequest(CreateDialogMode.File, targetDir) },
            onNewFolderClick = { createRequest = CreateRequest(CreateDialogMode.Folder, targetDir) }
        )
    }

    createRequest?.let { request ->
        when (request.mode) {
            CreateDialogMode.File -> CreateEntryDialog(
                titleRes = R.string.editor_new_file_title,
                hintRes = R.string.editor_new_file_hint,
                targetDir = request.targetDir,
                onDismiss = { createRequest = null },
                onCreate = { fileName ->
                    createRequest = null
                    onCreateFile(fileName, request.targetDir)
                }
            )
            CreateDialogMode.Folder -> CreateEntryDialog(
                titleRes = R.string.editor_new_folder_title,
                hintRes = R.string.editor_new_folder_hint,
                targetDir = request.targetDir,
                onDismiss = { createRequest = null },
                onCreate = { folderName ->
                    createRequest = null
                    onCreateFolder(folderName, request.targetDir)
                }
            )
        }
    }
}

@Composable
private fun DrawerHeader(
    projectName: String,
    packageName: String,
    onBackToProjects: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBackToProjects,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                tint = colors.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = projectName,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = packageName,
                style = CodeMonoBodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DrawerActionFooter(
    targetDir: String,
    onResetRoot: () -> Unit,
    onNewFileClick: () -> Unit,
    onNewFolderClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val displayDir = if (targetDir.isEmpty()) {
        stringResource(R.string.editor_root_folder)
    } else {
        targetDir.substringAfterLast('/')
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            onClick = onResetRoot,
            enabled = targetDir.isNotEmpty(),
            shape = MaterialTheme.shapes.small,
            color = Color.Transparent,
            modifier = Modifier.weight(1f)
        ) {
            Row(
                modifier = Modifier.padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_folder_open),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = displayDir,
                    style = CodeMonoBodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        IconButton(
            onClick = onNewFileClick,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_note_add),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
        IconButton(
            onClick = onNewFolderClick,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_create_new_folder),
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
