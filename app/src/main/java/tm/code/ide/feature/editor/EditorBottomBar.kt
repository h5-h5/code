@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.annotation.StringRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import tm.code.ide.R

private data class BuildMenuOption(
    @StringRes val labelRes: Int,
    val action: EditorBuildAction
)

private val BuildMenuOptions = listOf(
    BuildMenuOption(R.string.editor_build_debug, EditorBuildAction.Debug),
    BuildMenuOption(R.string.editor_build_release, EditorBuildAction.Release),
    BuildMenuOption(R.string.editor_build_output, EditorBuildAction.Output)
)

@Composable
internal fun EditorBottomBar(
    isConfigOpen: Boolean,
    onOpenFiles: () -> Unit,
    onOpenConfig: () -> Unit,
    onOpenSigning: () -> Unit,
    onBuildAction: (EditorBuildAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val barHeight = SplitButtonDefaults.MediumContainerHeight

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = FloatingToolbarDefaults.ScreenOffset),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalFloatingToolbar(
            expanded = true,
            modifier = Modifier.height(barHeight),
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(
                toolbarContainerColor = colors.surfaceContainerHigh,
                toolbarContentColor = colors.onSurface
            )
        ) {
            IconButton(
                onClick = onOpenFiles,
                shapes = IconButtonDefaults.shapes()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_folder_open),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
            if (isConfigOpen) {
                FilledTonalIconButton(
                    onClick = onOpenConfig,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer
                    )
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tune),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            } else {
                IconButton(
                    onClick = onOpenConfig,
                    shapes = IconButtonDefaults.shapes()
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tune),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            IconButton(
                onClick = onOpenSigning,
                shapes = IconButtonDefaults.shapes()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_key),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        BuildSplitButton(
            containerHeight = barHeight,
            onBuildAction = onBuildAction
        )
    }
}

@Composable
private fun BuildSplitButton(
    containerHeight: Dp,
    onBuildAction: (EditorBuildAction) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var menuExpanded by remember { mutableStateOf(false) }
    val arrowRotation by animateFloatAsState(
        targetValue = if (menuExpanded) 180f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "SplitArrowRotation"
    )
    val buildColors = ButtonDefaults.buttonColors(
        containerColor = colors.primary,
        contentColor = colors.onPrimary
    )

    Box {
        SplitButtonLayout(
            leadingButton = {
                SplitButtonDefaults.LeadingButton(
                    onClick = { onBuildAction(EditorBuildAction.Default) },
                    modifier = Modifier.heightIn(min = containerHeight),
                    shapes = SplitButtonDefaults.leadingButtonShapesFor(containerHeight),
                    contentPadding = SplitButtonDefaults.leadingButtonContentPaddingFor(containerHeight),
                    colors = buildColors
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_arrow),
                        contentDescription = null,
                        modifier = Modifier.size(SplitButtonDefaults.leadingButtonIconSizeFor(containerHeight))
                    )
                    Spacer(Modifier.size(ButtonDefaults.iconSpacingFor(containerHeight)))
                    Text(
                        text = stringResource(R.string.editor_build),
                        style = MaterialTheme.typography.labelLargeEmphasized
                    )
                }
            },
            trailingButton = {
                SplitButtonDefaults.TrailingButton(
                    checked = menuExpanded,
                    onCheckedChange = { menuExpanded = it },
                    modifier = Modifier.heightIn(min = containerHeight),
                    shapes = SplitButtonDefaults.trailingButtonShapesFor(containerHeight),
                    contentPadding = SplitButtonDefaults.trailingButtonContentPaddingFor(containerHeight),
                    colors = buildColors
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_keyboard_arrow_down),
                        contentDescription = null,
                        modifier = Modifier
                            .size(SplitButtonDefaults.trailingButtonIconSizeFor(containerHeight))
                            .graphicsLayer { rotationZ = arrowRotation }
                    )
                }
            }
        )

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = colors.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large
        ) {
            BuildMenuOptions.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(option.labelRes),
                            style = MaterialTheme.typography.bodyMediumEmphasized
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onBuildAction(option.action)
                    }
                )
            }
        }
    }
}
