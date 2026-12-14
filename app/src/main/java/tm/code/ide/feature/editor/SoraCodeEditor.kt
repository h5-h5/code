package tm.code.ide.feature.editor

import android.content.Context
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import io.github.rosemoe.sora.event.ContentChangeEvent
import io.github.rosemoe.sora.lang.EmptyLanguage
import io.github.rosemoe.sora.langs.textmate.TextMateColorScheme
import io.github.rosemoe.sora.langs.textmate.TextMateLanguage
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.widget.component.EditorAutoCompletion
import io.github.rosemoe.sora.widget.getComponent
import io.github.rosemoe.sora.widget.subscribeAlways
import tm.code.ide.R

private const val UnsetScope = "__unset__"

private class GuardedCodeEditor(context: Context) : CodeEditor(context) {
    var touchEnabled: Boolean = true

    override fun dispatchTouchEvent(event: MotionEvent?): Boolean =
        if (touchEnabled) super.dispatchTouchEvent(event) else false
}

@Composable
fun SoraCodeEditor(
    fileKey: String,
    content: String,
    scopeName: String?,
    touchEnabled: Boolean,
    onEditorReady: (CodeEditor) -> Unit,
    onHistoryChange: (canUndo: Boolean, canRedo: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentHistoryCallback by rememberUpdatedState(onHistoryChange)
    val monoTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    }
    val syncing = remember { booleanArrayOf(false) }
    val lastHistory = remember { booleanArrayOf(false, false) }
    val appliedScope = remember { arrayOf<String?>(UnsetScope) }

    val editor = remember(context) {
        TextMateSetup.ensureInitialized(context)
        GuardedCodeEditor(context).apply {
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
            subscribeAlways<ContentChangeEvent> {
                if (!syncing[0]) {
                    val undo = canUndo()
                    val redo = canRedo()
                    if (undo != lastHistory[0] || redo != lastHistory[1]) {
                        lastHistory[0] = undo
                        lastHistory[1] = redo
                        currentHistoryCallback(undo, redo)
                    }
                }
            }
        }
    }

    LaunchedEffect(editor) {
        onEditorReady(editor)
    }

    LaunchedEffect(editor, fileKey, scopeName) {
        syncing[0] = true
        if (appliedScope[0] != scopeName) {
            val language = if (scopeName != null) {
                TextMateLanguage.create(scopeName, false)
            } else {
                EmptyLanguage()
            }
            editor.setEditorLanguage(language)
            appliedScope[0] = scopeName
        }
        editor.setText(content)
        syncing[0] = false
        val undo = editor.canUndo()
        val redo = editor.canRedo()
        lastHistory[0] = undo
        lastHistory[1] = redo
        currentHistoryCallback(undo, redo)
    }

    DisposableEffect(editor) {
        onDispose {
            editor.release()
        }
    }

    AndroidView(
        factory = { editor },
        update = { view ->
            view.touchEnabled = touchEnabled
        },
        modifier = modifier
    )
}
