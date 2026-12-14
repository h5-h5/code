@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tm.code.ide.R
import tm.code.ide.data.workspace.LocalProjectStore
import tm.code.ide.ui.components.ExpressiveShapeBadge

@Composable
fun ProjectsScreen(
    projectStore: LocalProjectStore,
    onOpenProject: (ProjectItem) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scope = rememberCoroutineScope()
    val rowColors = ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface
    )
    var projects by remember { mutableStateOf<List<ProjectItem>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var showNewSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(projectStore) {
        projects = withContext(Dispatchers.IO) { projectStore.listProjects() }
        loaded = true
    }

    val filtered = remember(projects, query) {
        val term = query.trim()
        if (term.isEmpty()) {
            projects
        } else {
            projects.filter {
                it.name.contains(term, ignoreCase = true) ||
                    it.packageName.contains(term, ignoreCase = true)
            }
        }
    }

    Scaffold(
        containerColor = colors.surface,
        floatingActionButton = {
            SmallExtendedFloatingActionButton(
                onClick = { showNewSheet = true },
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.projects_new_fab),
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 104.dp)
        ) {
            item(key = "header", contentType = "header") {
                ProjectsHeader(modifier = Modifier.padding(bottom = 16.dp))
            }

            if (projects.isNotEmpty()) {
                item(key = "search", contentType = "search") {
                    ProjectSearchField(
                        query = query,
                        onQueryChange = { query = it },
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }
            }

            when {
                loaded && projects.isEmpty() -> {
                    item(key = "empty_projects", contentType = "empty_projects") {
                        EmptyProjectsCard()
                    }
                }
                loaded && filtered.isEmpty() -> {
                    item(key = "empty_search", contentType = "empty_search") {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = colors.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.projects_empty_search),
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(24.dp)
                            )
                        }
                    }
                }
                else -> {
                    itemsIndexed(
                        items = filtered,
                        key = { _, item -> item.id },
                        contentType = { _, _ -> "project" }
                    ) { index, project ->
                        ProjectListRow(
                            project = project,
                            index = index,
                            count = filtered.size,
                            colors = rowColors,
                            onClick = { onOpenProject(project) },
                            modifier = Modifier.padding(
                                bottom = if (index < filtered.lastIndex) ListItemDefaults.SegmentedGap else 0.dp
                            )
                        )
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        NewProjectSheet(
            onDismiss = { showNewSheet = false },
            onCreate = { name, packageName, visibility ->
                showNewSheet = false
                scope.launch {
                    val created = withContext(Dispatchers.IO) {
                        projectStore.createProject(name, packageName, visibility)
                    }
                    projects = withContext(Dispatchers.IO) { projectStore.listProjects() }
                    onOpenProject(created)
                }
            }
        )
    }
}

@Composable
private fun EmptyProjectsCard() {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExpressiveShapeBadge(
                shape = MaterialShapes.Cookie9Sided.toShape(),
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                iconRes = R.drawable.ic_code,
                size = 64.dp,
                iconSize = 28.dp
            )
            Text(
                text = stringResource(R.string.projects_empty_title),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = colors.onSurface
            )
            Text(
                text = stringResource(R.string.projects_empty_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
