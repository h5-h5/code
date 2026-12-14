@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.projects

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import tm.code.ide.R

@Composable
fun ProjectsScreen(onOpenProject: (ProjectItem) -> Unit = {}) {
    val colors = MaterialTheme.colorScheme
    val justCreatedMeta = stringResource(R.string.new_project_just_created)
    var projects by remember { mutableStateOf(SampleProjects) }
    var query by remember { mutableStateOf("") }
    var showNewSheet by remember { mutableStateOf(false) }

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
            MediumExtendedFloatingActionButton(
                onClick = { showNewSheet = true },
                containerColor = colors.primary,
                contentColor = colors.onPrimary,
                icon = {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = null,
                        modifier = Modifier.size(FloatingActionButtonDefaults.MediumIconSize)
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
            item(key = "header") {
                ProjectsHeader(modifier = Modifier.padding(bottom = 16.dp))
            }

            item(key = "search") {
                ProjectSearchField(
                    query = query,
                    onQueryChange = { query = it },
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }

            item(key = "section_label") {
                Text(
                    text = stringResource(R.string.projects_section_recent, filtered.size),
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                )
            }

            if (filtered.isEmpty()) {
                item(key = "empty") {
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
            } else {
                itemsIndexed(
                    items = filtered,
                    key = { _, item -> item.id }
                ) { index, project ->
                    Box(
                        modifier = Modifier.padding(
                            bottom = if (index < filtered.lastIndex) ListItemDefaults.SegmentedGap else 0.dp
                        )
                    ) {
                        ProjectListRow(
                            project = project,
                            index = index,
                            count = filtered.size,
                            onClick = { onOpenProject(project) }
                        )
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        NewProjectSheet(
            onDismiss = { showNewSheet = false },
            onCreate = { name, packageName, _ ->
                val created = ProjectItem(
                    id = (projects.size + 1).toString(),
                    name = name,
                    packageName = packageName,
                    meta = justCreatedMeta,
                    status = ProjectBuildStatus.Draft,
                    styleSeed = projects.size
                )
                projects = listOf(created) + projects
                showNewSheet = false
            }
        )
    }
}
