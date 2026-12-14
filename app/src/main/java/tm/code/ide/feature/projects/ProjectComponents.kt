@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyMedium
import tm.code.ide.ui.theme.LocalCodeSemanticColors

@Composable
internal fun ProjectsHeader(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.projects_title),
        style = MaterialTheme.typography.headlineLargeEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
internal fun ProjectSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = SearchBarDefaults.inputFieldShape,
        color = colors.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth()
    ) {
        SearchBarDefaults.InputField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = {},
            expanded = false,
            onExpandedChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = stringResource(R.string.projects_search_placeholder),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(
                        onClick = { onQueryChange("") },
                        shapes = IconButtonDefaults.shapes()
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else {
                null
            },
            colors = SearchBarDefaults.inputFieldColors(
                focusedContainerColor = colors.surfaceContainerHigh,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                focusedLeadingIconColor = colors.onSurfaceVariant,
                unfocusedLeadingIconColor = colors.onSurfaceVariant,
                focusedTrailingIconColor = colors.onSurfaceVariant,
                unfocusedTrailingIconColor = colors.onSurfaceVariant,
                focusedPlaceholderColor = colors.onSurfaceVariant,
                unfocusedPlaceholderColor = colors.onSurfaceVariant,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                cursorColor = colors.primary
            )
        )
    }
}

@Composable
internal fun ProjectListRow(
    project: ProjectItem,
    index: Int,
    count: Int,
    colors: ListItemColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme

    SegmentedListItem(
        onClick = onClick,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = colors,
        modifier = modifier,
        leadingContent = { ProjectMonogramBadge(project) },
        supportingContent = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = project.packageName,
                    style = CodeMonoBodyMedium,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = project.meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        trailingContent = { ProjectStatusPill(project.status) },
        content = {
            Text(
                text = project.name,
                style = MaterialTheme.typography.titleMediumEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    )
}

@Composable
private fun ProjectMonogramBadge(project: ProjectItem) {
    val colors = MaterialTheme.colorScheme
    val (shape, container, content) = when (project.styleSeed % 3) {
        0 -> Triple<Shape, Color, Color>(
            MaterialShapes.Clover4Leaf.toShape(),
            colors.primaryContainer,
            colors.onPrimaryContainer
        )
        1 -> Triple<Shape, Color, Color>(
            MaterialShapes.Cookie9Sided.toShape(),
            colors.tertiaryContainer,
            colors.onTertiaryContainer
        )
        else -> Triple<Shape, Color, Color>(
            MaterialShapes.Arch.toShape(),
            colors.secondaryContainer,
            colors.onSecondaryContainer
        )
    }

    Surface(
        shape = shape,
        color = container,
        contentColor = content,
        modifier = Modifier.size(46.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = project.monogram,
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
    }
}

@Composable
private fun ProjectStatusPill(status: ProjectBuildStatus) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    val (labelRes, container, content) = when (status) {
        ProjectBuildStatus.Ready -> Triple(
            R.string.projects_status_ready,
            semantic.successContainer,
            semantic.onSuccessContainer
        )
        ProjectBuildStatus.Failed -> Triple(
            R.string.projects_status_failed,
            colors.errorContainer,
            colors.onErrorContainer
        )
        ProjectBuildStatus.Draft -> Triple(
            R.string.projects_status_draft,
            colors.surfaceContainerHigh,
            colors.onSurfaceVariant
        )
    }

    Badge(
        containerColor = container,
        contentColor = content
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMediumEmphasized,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
        )
    }
}
