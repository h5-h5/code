@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyMedium
import tm.code.ide.ui.theme.LocalCodeSemanticColors

private val TreeRowStartPadding = 10.dp
private val TreeIndentStep = 16.dp
private val TreeChevronSize = 16.dp

private enum class CreateDialogMode {
    File,
    Folder
}

@Composable
internal fun EditorFileDrawerSheet(
    projectName: String,
    packageName: String,
    treeNodes: List<TreeNode>,
    activeFilePath: String,
    onToggleDirectory: (String) -> Unit,
    onSelectFile: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onCreateFolder: (String) -> Unit,
    onBackToProjects: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var dialogMode by remember { mutableStateOf<CreateDialogMode?>(null) }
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
                TreeNodeRow(
                    node = node,
                    selected = !node.isDirectory && node.path == activeFilePath,
                    guideColor = guideColor,
                    onClick = {
                        if (node.isDirectory) {
                            onToggleDirectory(node.path)
                        } else {
                            onSelectFile(node.path)
                        }
                    },
                    modifier = Modifier.animateItem()
                )
            }
        }

        HorizontalDivider(color = colors.surfaceContainerHigh)

        DrawerActionFooter(
            onNewFileClick = { dialogMode = CreateDialogMode.File },
            onNewFolderClick = { dialogMode = CreateDialogMode.Folder }
        )
    }

    when (dialogMode) {
        CreateDialogMode.File -> CreateEntryDialog(
            titleRes = R.string.editor_new_file_title,
            hintRes = R.string.editor_new_file_hint,
            onDismiss = { dialogMode = null },
            onCreate = { fileName ->
                dialogMode = null
                onCreateFile(fileName)
            }
        )
        CreateDialogMode.Folder -> CreateEntryDialog(
            titleRes = R.string.editor_new_folder_title,
            hintRes = R.string.editor_new_folder_hint,
            onDismiss = { dialogMode = null },
            onCreate = { folderName ->
                dialogMode = null
                onCreateFolder(folderName)
            }
        )
        null -> Unit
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
    onNewFileClick: () -> Unit,
    onNewFolderClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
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

@Composable
private fun TreeNodeRow(
    node: TreeNode,
    selected: Boolean,
    guideColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current

    val (iconRes, iconTint) = when {
        node.isDirectory && node.isExpanded -> R.drawable.ic_folder_open to colors.primary
        node.isDirectory -> R.drawable.ic_folder to colors.onSurfaceVariant
        else -> resolveFileIcon(node.name, semantic, colors.onSurfaceVariant)
    }

    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = if (selected) colors.primaryContainer else Color.Transparent,
        contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface,
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .drawBehind {
                if (node.depth > 0) {
                    val startPx = TreeRowStartPadding.toPx()
                    val stepPx = TreeIndentStep.toPx()
                    val chevronCenterPx = TreeChevronSize.toPx() / 2f
                    val strokePx = 1.dp.toPx()
                    for (level in 0 until node.depth) {
                        val x = startPx + level * stepPx + chevronCenterPx
                        drawLine(
                            color = guideColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = strokePx
                        )
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = TreeRowStartPadding + TreeIndentStep * node.depth,
                    end = 12.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (node.isDirectory) {
                FolderChevron(expanded = node.isExpanded)
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Spacer(modifier = Modifier.width(TreeChevronSize + 4.dp))
            }

            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (selected) colors.onPrimaryContainer else iconTint,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = node.name,
                style = if (node.isDirectory) {
                    MaterialTheme.typography.bodyMediumEmphasized
                } else {
                    CodeMonoBodyMedium
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FolderChevron(expanded: Boolean) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "FolderChevron"
    )
    Icon(
        painter = painterResource(R.drawable.ic_chevron_right),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .size(TreeChevronSize)
            .graphicsLayer { rotationZ = rotation }
    )
}
