@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.signing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.components.ExpressiveShapeBadge
import tm.code.ide.ui.components.ExpressiveTonalButton
import tm.code.ide.ui.theme.CodeMonoBodyMedium
import tm.code.ide.ui.theme.LocalCodeSemanticColors

@Composable
internal fun ActiveSigningSection(
    config: SigningConfig,
    onReplace: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    val sourceText = if (config.generated) {
        stringResource(R.string.signing_detail_source_generated)
    } else {
        config.sourceLabel
    }
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface,
        disabledContainerColor = colors.surfaceContainer,
        disabledContentColor = colors.onSurface
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExpressiveShapeBadge(
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    containerColor = semantic.successContainer,
                    contentColor = semantic.onSuccessContainer,
                    iconRes = R.drawable.ic_key,
                    size = 56.dp,
                    iconSize = 24.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.signing_active_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = colors.onSurface
                    )
                    Text(
                        text = stringResource(R.string.signing_active_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            SigningDetailRow(
                index = 0,
                count = 3,
                label = stringResource(R.string.signing_detail_alias),
                value = config.alias,
                monoValue = true,
                colors = itemColors
            )
            SigningDetailRow(
                index = 1,
                count = 3,
                label = stringResource(R.string.signing_detail_source),
                value = sourceText,
                monoValue = !config.generated,
                colors = itemColors
            )
            SigningDetailRow(
                index = 2,
                count = 3,
                label = stringResource(R.string.signing_detail_storage),
                value = stringResource(R.string.signing_detail_storage_value),
                monoValue = false,
                colors = itemColors
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpressiveTonalButton(onClick = onReplace) {
                Text(
                    text = stringResource(R.string.signing_replace_cta),
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
            }
            TextButton(
                onClick = onRemove,
                shapes = ButtonDefaults.shapes()
            ) {
                Text(
                    text = stringResource(R.string.signing_remove_cta),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.error
                )
            }
        }
    }
}

@Composable
private fun SigningDetailRow(
    index: Int,
    count: Int,
    label: String,
    value: String,
    monoValue: Boolean,
    colors: ListItemColors
) {
    val scheme = MaterialTheme.colorScheme

    SegmentedListItem(
        onClick = {},
        enabled = false,
        shapes = ListItemDefaults.segmentedShapes(index = index, count = count),
        colors = colors,
        supportingContent = {
            Text(
                text = value,
                style = if (monoValue) CodeMonoBodyMedium else MaterialTheme.typography.bodyMediumEmphasized,
                color = scheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        content = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
    )
}
