@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.projects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.components.ExpressivePrimaryButton
import tm.code.ide.ui.theme.CodeMonoFontFamily

@Composable
internal fun NewProjectSheet(
    onDismiss: () -> Unit,
    onCreate: (name: String, packageName: String, visibility: ProjectVisibility) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = MaterialTheme.colorScheme
    var appName by remember { mutableStateOf("") }
    var packageName by remember { mutableStateOf("tm.code.myapp") }
    var packageEdited by remember { mutableStateOf(false) }
    var visibility by remember { mutableStateOf(ProjectVisibility.Public) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = colors.surfaceContainerLow,
        shape = BottomSheetDefaults.ExpandedShape
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.new_project_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = colors.onSurface
                )
                FilledTonalIconButton(
                    onClick = onDismiss,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.surfaceContainerHigh,
                        contentColor = colors.onSurfaceVariant
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                TonalInputField(
                    value = appName,
                    onValueChange = { value ->
                        appName = value
                        if (!packageEdited) {
                            packageName = buildDefaultPackageName(value)
                        }
                    },
                    label = stringResource(R.string.new_project_name_label),
                    mono = false
                )
                TonalInputField(
                    value = packageName,
                    onValueChange = { value ->
                        packageEdited = true
                        packageName = value
                    },
                    label = stringResource(R.string.new_project_package_label),
                    mono = true
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.new_project_quota_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
                ) {
                    VisibilityOption(
                        selected = visibility == ProjectVisibility.Public,
                        onSelect = { visibility = ProjectVisibility.Public },
                        title = stringResource(R.string.new_project_public_title),
                        subtitle = stringResource(R.string.new_project_public_subtitle),
                        isLeading = true,
                        modifier = Modifier.weight(1f)
                    )
                    VisibilityOption(
                        selected = visibility == ProjectVisibility.Private,
                        onSelect = { visibility = ProjectVisibility.Private },
                        title = stringResource(R.string.new_project_private_title),
                        subtitle = stringResource(R.string.new_project_private_subtitle),
                        isLeading = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ExpressivePrimaryButton(
                onClick = {
                    val resolvedName = appName.trim().ifEmpty { "MyApp" }
                    val resolvedPackage = packageName.trim().ifEmpty { buildDefaultPackageName(resolvedName) }
                    onCreate(resolvedName, resolvedPackage, visibility)
                }
            ) {
                Text(
                    text = stringResource(R.string.new_project_create),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
        }
    }
}

@Composable
private fun TonalInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    mono: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val baseStyle = MaterialTheme.typography.bodyLarge

    TextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        label = { Text(text = label, style = MaterialTheme.typography.labelMedium) },
        textStyle = if (mono) baseStyle.copy(fontFamily = CodeMonoFontFamily) else baseStyle,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.surfaceContainerHigh,
            unfocusedContainerColor = colors.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            focusedLabelColor = colors.primary,
            unfocusedLabelColor = colors.onSurfaceVariant,
            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,
            cursorColor = colors.primary
        )
    )
}

@Composable
private fun VisibilityOption(
    selected: Boolean,
    onSelect: () -> Unit,
    title: String,
    subtitle: String,
    isLeading: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    FilledTonalToggleButton(
        checked = selected,
        onCheckedChange = { onSelect() },
        shapes = if (isLeading) {
            ButtonGroupDefaults.connectedLeadingButtonShapes()
        } else {
            ButtonGroupDefaults.connectedTrailingButtonShapes()
        },
        colors = ToggleButtonDefaults.colors(
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurfaceVariant,
            checkedContainerColor = colors.primaryContainer,
            checkedContentColor = colors.onPrimaryContainer
        ),
        modifier = modifier.heightIn(min = 60.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLargeEmphasized
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
