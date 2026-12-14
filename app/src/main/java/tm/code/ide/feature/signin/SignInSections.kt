@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.signin

import android.content.ClipData
import android.content.ClipboardManager
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import tm.code.ide.R
import tm.code.ide.ui.components.ExpressivePrimaryButton
import tm.code.ide.ui.components.ExpressiveShapeBadge
import tm.code.ide.ui.components.ExpressiveTonalButton
import tm.code.ide.ui.theme.CodeMonoFontFamily
import tm.code.ide.ui.theme.LocalCodeSemanticColors

private data class SignInFeature(
    @StringRes val textRes: Int,
    val badgeContainer: Color,
    val badgeContent: Color
)

@Composable
internal fun SignInHeader() {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography

    Column(
        modifier = Modifier.padding(top = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ExpressiveShapeBadge(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer,
            iconRes = R.drawable.ic_code,
            size = 76.dp,
            iconSize = 32.dp
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = typography.displaySmallEmphasized,
                color = colors.onSurface
            )
            Text(
                text = stringResource(R.string.signin_subtitle),
                style = typography.bodyLarge,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun WelcomeSection(onContinue: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val features = listOf(
        SignInFeature(R.string.signin_feature_no_pc, colors.primaryContainer, colors.onPrimaryContainer),
        SignInFeature(R.string.signin_feature_cloud_apk, colors.secondaryContainer, colors.onSecondaryContainer)
    )
    val itemColors = ListItemDefaults.segmentedColors(
        containerColor = colors.surfaceContainer,
        contentColor = colors.onSurface,
        disabledContainerColor = colors.surfaceContainer,
        disabledContentColor = colors.onSurface
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            features.forEachIndexed { index, item ->
                SegmentedListItem(
                    onClick = {},
                    enabled = false,
                    shapes = ListItemDefaults.segmentedShapes(index = index, count = features.size),
                    colors = itemColors,
                    leadingContent = {
                        ExpressiveShapeBadge(
                            shape = CircleShape,
                            containerColor = item.badgeContainer,
                            contentColor = item.badgeContent,
                            iconRes = R.drawable.ic_check,
                            size = 28.dp,
                            iconSize = 16.dp
                        )
                    },
                    content = {
                        Text(
                            text = stringResource(item.textRes),
                            style = MaterialTheme.typography.bodyMediumEmphasized
                        )
                    }
                )
            }
        }

        ExpressivePrimaryButton(onClick = onContinue) {
            Icon(
                painter = painterResource(R.drawable.ic_github),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.signin_cta_github),
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
    }
}

@Composable
internal fun DeviceCodeSection(
    userCode: String,
    copied: Boolean,
    onCopy: () -> Unit,
    onBack: () -> Unit,
    onAuthorize: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.signin_code_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    TextButton(
                        onClick = onBack,
                        shapes = ButtonDefaults.shapes(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.signin_back),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = colors.primary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = userCode,
                            fontFamily = CodeMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            letterSpacing = 3.sp,
                            color = colors.onSurface
                        )
                        FilledTonalToggleButton(
                            checked = copied,
                            onCheckedChange = {
                                context.getSystemService(ClipboardManager::class.java)
                                    ?.setPrimaryClip(ClipData.newPlainText("Code", userCode))
                                onCopy()
                            },
                            shapes = ToggleButtonDefaults.shapesFor(ButtonDefaults.MinHeight),
                            colors = ToggleButtonDefaults.colors(
                                containerColor = colors.primaryContainer,
                                contentColor = colors.onPrimaryContainer,
                                checkedContainerColor = semantic.successContainer,
                                checkedContentColor = semantic.onSuccessContainer
                            )
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (copied) R.drawable.ic_check else R.drawable.ic_content_copy
                                ),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (copied) R.string.signin_copied else R.string.signin_copy
                                ),
                                style = MaterialTheme.typography.labelMediumEmphasized
                            )
                        }
                    }
                }

                LinearWavyProgressIndicator(modifier = Modifier.fillMaxWidth())

                Text(
                    text = stringResource(R.string.signin_waiting),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }

        ExpressivePrimaryButton(onClick = onAuthorize) {
            Text(
                text = stringResource(R.string.signin_open_github),
                style = MaterialTheme.typography.labelLargeEmphasized
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_forward),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
internal fun SignedInSection(
    username: String,
    onSignOut: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val semantic = LocalCodeSemanticColors.current

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = colors.surfaceContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ExpressiveShapeBadge(
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    containerColor = semantic.successContainer,
                    contentColor = semantic.onSuccessContainer,
                    iconRes = R.drawable.ic_check,
                    size = 52.dp,
                    iconSize = 22.dp
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.signin_signed_in_title),
                        style = MaterialTheme.typography.headlineSmallEmphasized,
                        color = colors.onSurface
                    )
                    Text(
                        text = stringResource(R.string.signin_signed_in_as, username),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        ExpressiveTonalButton(onClick = onSignOut) {
            Text(
                text = stringResource(R.string.signin_sign_out),
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
    }
}
