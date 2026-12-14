@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemColors
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyLarge
import tm.code.ide.ui.theme.CodeMonoBodyMedium
import tm.code.ide.ui.theme.LocalCodeSemanticColors

@Composable
internal fun EditorFileDrawerSheet(
    projectName: String,
    packageName: String,
    treeNodes: List<TreeNode>,
    activeFilePath: String,
    onToggleDirectory: (String) -> Unit,
    onSelectFile: (String) -> Unit,
    onCreateFile: (String) -> Unit,
    onBackToProjects: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var showNewFileDialog by remember { mutableStateOf(false) }
    val itemColors = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = colors.primaryContainer,
        selectedTextColor = colors.onPrimaryContainer,
        selectedIconColor = colors.onPrimaryContainer,
        unselectedContainerColor = Color.Transparent,
        unselectedTextColor = colors.onSurface,
        unselectedIconColor = colors.onSurfaceVariant
    )
    val guideColor = colors.surfaceContainerHighest

    ModalDrawerSheet(
        drawerContainerColor = colors.surfaceContainerLow,
        drawerContentColor = colors.onSurface,
        modifier = Modifier.width(308.dp)
    ) {
        DrawerHeader(
            projectName = projectName,
            packageName = packageName,
            onBackToProjects = onBackToProjects,
            onNewFileClick = { showNewFileDialog = true }
        )

        HorizontalDivider(color = colors.surfaceContainerHigh)

        Text(
            text = stringResource(R.string.editor_drawer_explorer).uppercase(),
            style = MaterialTheme.typography.labelMediumEmphasized,
            color = colors.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 6.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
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
                    itemColors = itemColors,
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
    }

    if (showNewFileDialog) {
        NewFileDialog(
            onDismiss = { showNewFileDialog = false },
            onCreate = { fileName ->
                showNewFileDialog = false
                onCreateFile(fileName)
            }
        )
    }
}

@Composable
private fun DrawerHeader(
    projectName: String,
    packageName: String,
    onBackToProjects: () -> Unit,
    onNewFileClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilledTonalIconButton(
            onClick = onBackToProjects,
            shapes = IconButtonDefaults.shapes(),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.onSurface
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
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

        FilledTonalIconButton(
            onClick = onNewFileClick,
            shapes = IconButtonDefaults.shapes(),
            colors = IconButtonDefaults.filledTonalIconButtonColors(
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer
            )
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun TreeNodeRow(
    node: TreeNode,
    selected: Boolean,
    itemColors: NavigationDrawerItemColors,
    guideColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    val indentStep = 14.dp
    val chevronRotation by animateFloatAsState(
        targetValue = if (node.isExpanded) 90f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "ChevronRotation"
    )

    val (iconRes, iconTint) = when {
        node.isDirectory && node.isExpanded -> R.drawable.ic_folder_open to colors.primary
        node.isDirectory -> R.drawable.ic_folder to colors.onSurfaceVariant
        node.name.endsWith(".gradle.kts") || node.name.endsWith(".gradle") -> R.drawable.ic_gradle to semantic.fileGradle
        node.name.endsWith(".kt") || node.name.endsWith(".kts") -> R.drawable.ic_kotlin to semantic.fileKotlin
        node.name.endsWith(".properties") -> R.drawable.ic_tune to semantic.fileConfig
        node.name.endsWith(".xml") -> R.drawable.ic_code to semantic.fileXml
        node.name.endsWith(".pro") -> R.drawable.ic_shield to semantic.fileRules
        else -> R.drawable.ic_description to colors.onSurfaceVariant
    }

    NavigationDrawerItem(
        selected = selected,
        onClick = onClick,
        colors = itemColors,
        modifier = modifier
            .height(44.dp)
            .drawBehind {
                if (node.depth > 0) {
                    val stepPx = indentStep.toPx()
                    val baseOffset = 18.dp.toPx()
                    val strokePx = 1.dp.toPx()
                    for (level in 0 until node.depth) {
                        val x = baseOffset + level * stepPx
                        drawLine(
                            color = guideColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = strokePx
                        )
                    }
                }
            },
        icon = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = indentStep * node.depth)
            ) {
                if (node.isDirectory) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chevron_right),
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                } else {
                    Spacer(modifier = Modifier.width(18.dp))
                }
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = if (selected) colors.onPrimaryContainer else iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        },
        label = {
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
    )
}

@Composable
private fun NewFileDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var fileName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerHigh,
        titleContentColor = colors.onSurface,
        title = {
            Text(
                text = stringResource(R.string.editor_new_file_title),
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
        },
        text = {
            TextField(
                value = fileName,
                onValueChange = { fileName = it },
                singleLine = true,
                textStyle = CodeMonoBodyLarge,
                placeholder = {
                    Text(
                        text = stringResource(R.string.editor_new_file_hint),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceContainerHighest,
                    unfocusedContainerColor = colors.surfaceContainerHighest,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    cursorColor = colors.primary
                )
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(
                    text = stringResource(R.string.editor_cancel),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(fileName) },
                enabled = fileName.isNotBlank(),
                shapes = ButtonDefaults.shapes()
            ) {
                Text(
                    text = stringResource(R.string.editor_create),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        }
    )
}
