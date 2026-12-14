@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyMedium

@Composable
internal fun EditorTopBar(
    projectName: String,
    tabs: List<EditorTabFile>,
    selectedIndex: Int,
    canUndo: Boolean,
    canRedo: Boolean,
    onOpenDrawer: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onSelectTab: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val activeFile = tabs.getOrNull(selectedIndex)

    Column(modifier = Modifier.fillMaxWidth()) {
        TopAppBar(
            title = {
                Text(
                    text = projectName,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            subtitle = {
                Text(
                    text = activeFile?.title.orEmpty(),
                    style = CodeMonoBodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                FilledTonalIconButton(
                    onClick = onOpenDrawer,
                    shapes = IconButtonDefaults.shapes(),
                    modifier = Modifier.padding(start = 8.dp, end = 4.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurface
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_menu),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            actions = {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_undo),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_redo),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = colors.surface,
                titleContentColor = colors.onSurface,
                subtitleContentColor = colors.onSurfaceVariant,
                actionIconContentColor = colors.onSurfaceVariant
            )
        )

        if (tabs.isNotEmpty()) {
            SecondaryScrollableTabRow(
                selectedTabIndex = selectedIndex.coerceIn(0, tabs.lastIndex),
                edgePadding = 12.dp,
                containerColor = colors.surface,
                contentColor = colors.primary,
                divider = { HorizontalDivider(color = colors.surfaceContainerHigh) }
            ) {
                tabs.forEachIndexed { index, file ->
                    Tab(
                        selected = index == selectedIndex,
                        onClick = { onSelectTab(index) },
                        selectedContentColor = colors.primary,
                        unselectedContentColor = colors.onSurfaceVariant,
                        text = {
                            Text(
                                text = file.title,
                                style = CodeMonoBodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }
        }
    }
}
