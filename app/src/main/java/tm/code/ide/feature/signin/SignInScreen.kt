@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package tm.code.ide.feature.signin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

private enum class SignInStep {
    Welcome,
    Verification,
    Connected
}

@Composable
fun SignInScreen() {
    var step by remember { mutableStateOf(SignInStep.Welcome) }
    var copied by remember { mutableStateOf(false) }
    val spatialSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            SignInHeader()

            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    (fadeIn(effectsSpec) + slideInVertically(
                        animationSpec = spatialSpec,
                        initialOffsetY = { it / 6 }
                    )) togetherWith fadeOut(effectsSpec)
                },
                label = "SignInBody"
            ) { currentStep ->
                when (currentStep) {
                    SignInStep.Welcome -> WelcomeSection(
                        onContinue = {
                            copied = false
                            step = SignInStep.Verification
                        }
                    )
                    SignInStep.Verification -> DeviceCodeSection(
                        userCode = "C8F4-2K9M",
                        copied = copied,
                        onCopy = { copied = true },
                        onBack = { step = SignInStep.Welcome },
                        onAuthorize = { step = SignInStep.Connected }
                    )
                    SignInStep.Connected -> SignedInSection(
                        username = "developer",
                        onSignOut = {
                            copied = false
                            step = SignInStep.Welcome
                        }
                    )
                }
            }
        }
    }
}
