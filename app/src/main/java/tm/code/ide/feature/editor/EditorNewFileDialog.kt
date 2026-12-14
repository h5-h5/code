@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.editor

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import tm.code.ide.R
import tm.code.ide.ui.theme.CodeMonoBodyLarge

@Composable
internal fun CreateEntryDialog(
    @StringRes titleRes: Int,
    @StringRes hintRes: Int,
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    var value by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceContainerHigh,
        titleContentColor = colors.onSurface,
        title = {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
        },
        text = {
            TextField(
                value = value,
                onValueChange = { value = it },
                singleLine = true,
                textStyle = CodeMonoBodyLarge,
                placeholder = {
                    Text(
                        text = stringResource(hintRes),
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
                onClick = { onCreate(value) },
                enabled = value.isNotBlank(),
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
