@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyMedium
import tm.code.ide.ui.theme.LocalCodeSemanticColors

private val TreeRowStartPadding = 10.dp
private val TreeIndentStep = 16.dp
private val TreeChevronSize = 16.dp

@Composable
internal fun TreeNodeRow(
    node: TreeNode,
    selectedFile: Boolean,
    selectedDir: Boolean,
    guideColor: Color,
    onClick: () -> Unit,
    onCreateHere: (CreateDialogMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    val (iconRes, iconTint) = when {
        node.isDirectory && node.isExpanded -> R.drawable.ic_folder_open to colors.primary
        node.isDirectory -> R.drawable.ic_folder to colors.onSurfaceVariant
        else -> resolveFileIcon(node.name, semantic, colors.onSurfaceVariant)
    }

    val containerColor = when {
        selectedFile -> colors.primaryContainer
        selectedDir -> colors.surfaceContainerHigh
        else -> Color.Transparent
    }
    val textColor = if (selectedFile) colors.onPrimaryContainer else colors.onSurface

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = MaterialTheme.shapes.small,
            color = containerColor,
            contentColor = textColor,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(MaterialTheme.shapes.small)
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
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
                    tint = if (selectedFile) colors.onPrimaryContainer else iconTint,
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

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = colors.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large
        ) {
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_note_add),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.editor_new_file_title),
                        style = MaterialTheme.typography.bodyMediumEmphasized
                    )
                },
                onClick = {
                    menuExpanded = false
                    onCreateHere(CreateDialogMode.File)
                }
            )
            DropdownMenuItem(
                leadingIcon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_create_new_folder),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.editor_new_folder_title),
                        style = MaterialTheme.typography.bodyMediumEmphasized
                    )
                },
                onClick = {
                    menuExpanded = false
                    onCreateHere(CreateDialogMode.Folder)
                }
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
