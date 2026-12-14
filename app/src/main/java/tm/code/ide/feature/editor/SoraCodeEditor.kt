package tm.code.ide.feature.editor

import android.graphics.Typeface
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme
import io.github.rosemoe.sora.langs.textmate.TextMateLanguage
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion
import io.github.rosemoe.sora.widget.getComponent
import tm.code.ide.R

@Composable
fun SoraCodeEditor(
    initialContent: String,
    scopeName: String = TextMateSetup.KotlinScope,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val monoTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    }

    val editor = remember(context) {
        TextMateSetup.ensureInitialized(context)
        CodeEditor(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            typefaceText = monoTypeface
            typefaceLineNumber = monoTypeface
            setTextSize(14f)
            setLineSpacing(2f, 1.15f)
            tabWidth = 4
            isWordwrap = false
            isLineNumberEnabled = true
            isScalable = true
            getComponent<EditorAutoCompletion>().isEnabled = false
            colorScheme = TextMateColorScheme.create(ThemeRegistry.getInstance())
            setEditorLanguage(TextMateLanguage.create(scopeName, false))
            setText(initialContent)
        }
    }

    DisposableEffect(editor) {
        onDispose {
            editor.release()
        }
    }

    AndroidView(
        factory = { editor },
        modifier = modifier
    )
}
