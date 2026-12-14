package tm.code.ide.feature.signing

import androidx.compose.runtime.Immutable

enum class SigningMode {
    Generate,
    Import
}

@Immutable
data class SigningConfig(
    val alias: String,
    val sourceLabel: String,
    val generated: Boolean
)
