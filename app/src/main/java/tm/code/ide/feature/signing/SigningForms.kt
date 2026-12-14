@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.signing

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import tm.code.ide.R
import tm.code.ide.ui.components.ExpressivePrimaryButton
import tm.code.ide.ui.components.ExpressiveShapeBadge
import tm.code.ide.ui.theme.CodeMonoBodyLarge
import tm.code.ide.ui.theme.LocalCodeSemanticColors

@Composable
internal fun GenerateKeystoreSection(
    alias: String,
    onAliasChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    owner: String,
    onOwnerChange: (String) -> Unit,
    saveBackup: Boolean,
    onSaveBackupChange: (Boolean) -> Unit,
    onGenerate: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val canSubmit = alias.isNotBlank() && password.length >= 6
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SigningTextField(
            value = alias,
            onValueChange = onAliasChange,
            label = stringResource(R.string.signing_alias_label),
            mono = true,
            imeAction = ImeAction.Next
        )
        SigningPasswordField(
            value = password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.signing_password_label),
            supportingText = if (password.isNotEmpty() && password.length < 6) {
                stringResource(R.string.signing_password_min_hint)
            } else {
                null
            },
            imeAction = ImeAction.Next
        )
        SigningTextField(
            value = owner,
            onValueChange = onOwnerChange,
            label = stringResource(R.string.signing_owner_label),
            placeholder = stringResource(R.string.signing_owner_placeholder),
            mono = false,
            imeAction = ImeAction.Done
        )

        SegmentedListItem(
            onClick = { onSaveBackupChange(!saveBackup) },
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = itemColors,
            supportingContent = {
                Text(
                    text = stringResource(R.string.signing_backup_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            },
            trailingContent = {
                Switch(
                    checked = saveBackup,
                    onCheckedChange = onSaveBackupChange,
                    thumbContent = if (saveBackup) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize)
                            )
                        }
                    } else {
                        null
                    }
                )
            },
            content = {
                Text(
                    text = stringResource(R.string.signing_backup_title),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
            }
        )

        Spacer(modifier = Modifier.size(4.dp))

        ExpressivePrimaryButton(
            onClick = onGenerate,
            enabled = canSubmit
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_key),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.signing_generate_cta),
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
    }
}

@Composable
internal fun ImportKeystoreSection(
    pickedFileName: String?,
    onPickFile: () -> Unit,
    alias: String,
    onAliasChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current
    val hasFile = !pickedFileName.isNullOrBlank()
    val canSubmit = hasFile && alias.isNotBlank() && password.isNotEmpty()
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SegmentedListItem(
            onClick = onPickFile,
            shapes = ListItemDefaults.segmentedShapes(index = 0, count = 1),
            colors = itemColors,
            leadingContent = {
                ExpressiveShapeBadge(
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    containerColor = if (hasFile) semantic.successContainer else colors.primaryContainer,
                    contentColor = if (hasFile) semantic.onSuccessContainer else colors.onPrimaryContainer,
                    iconRes = if (hasFile) R.drawable.ic_check else R.drawable.ic_upload_file,
                    size = 48.dp,
                    iconSize = 22.dp
                )
            },
            supportingContent = {
                Text(
                    text = stringResource(
                        if (hasFile) R.string.signing_pick_change else R.string.signing_pick_subtitle
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            trailingContent = {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            },
            content = {
                Text(
                    text = pickedFileName ?: stringResource(R.string.signing_pick_title),
                    style = if (hasFile) CodeMonoBodyLarge else MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        )

        SigningTextField(
            value = alias,
            onValueChange = onAliasChange,
            label = stringResource(R.string.signing_alias_label),
            mono = true,
            imeAction = ImeAction.Next
        )
        SigningPasswordField(
            value = password,
            onValueChange = onPasswordChange,
            label = stringResource(R.string.signing_password_label),
            imeAction = ImeAction.Done
        )

        Spacer(modifier = Modifier.size(4.dp))

        ExpressivePrimaryButton(
            onClick = onSave,
            enabled = canSubmit
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.signing_import_cta),
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
    }
}
