package tm.code.ide.feature.editor

import android.content.Context
import io.github.rosemoe.sora.langs.textmate.registry.FileProviderRegistry
import io.github.rosemoe.sora.langs.textmate.registry.GrammarRegistry
import io.github.rosemoe.sora.langs.textmate.registry.ThemeRegistry
import io.github.rosemoe.sora.langs.textmate.registry.model.ThemeModel
import io.github.rosemoe.sora.langs.textmate.registry.provider.AssetsFileResolver
import org.eclipse.tm4e.core.registry.IThemeSource

object TextMateSetup {

    const val ThemeName = "carbon_blue"
    const val KotlinScope = "source.kotlin"

    @Volatile
    private var initialized = false

    fun ensureInitialized(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            val appContext = context.applicationContext
            val fileRegistry = FileProviderRegistry.getInstance()
            fileRegistry.addFileProvider(AssetsFileResolver(appContext.assets))

            val themePath = "textmate/$ThemeName.json"
            val themeRegistry = ThemeRegistry.getInstance()
            fileRegistry.tryGetInputStream(themePath)?.use { stream ->
                val model = ThemeModel(
                    IThemeSource.fromInputStream(stream, themePath, null),
                    ThemeName
                ).apply {
                    isDark = true
                }
                themeRegistry.loadTheme(model)
            }
            themeRegistry.setTheme(ThemeName)

            GrammarRegistry.getInstance().loadGrammars("textmate/languages.json")
            initialized = true
        }
    }
}
