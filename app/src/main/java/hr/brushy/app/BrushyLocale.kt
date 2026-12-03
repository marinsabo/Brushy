package hr.brushy.app

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

internal val BrushyLocale: Locale = Locale.forLanguageTag("hr")
private val brushyLocales = LocaleList(BrushyLocale)

// Override only the locale, so the context still follows system changes such as font scale.
// Use this on every API level to cover startup before the platform locale takes effect.
internal fun Context.withBrushyLocale(): Context =
    createConfigurationContext(Configuration().apply { setLocales(brushyLocales) })

@Suppress("DEPRECATION")
internal fun Context.applyBrushyLocale() {
    // Restore the locale if application startup replaced this context's resource configuration.
    val config = resources.configuration
    if (config.locales != brushyLocales) {
        val localized = Configuration(config).apply { setLocales(brushyLocales) }
        resources.updateConfiguration(localized, resources.displayMetrics)
    }

    // Framework widgets such as the time picker also format using the process default.
    Locale.setDefault(BrushyLocale)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val manager = getSystemService(LocaleManager::class.java)
        if (manager.applicationLocales != brushyLocales) {
            manager.applicationLocales = brushyLocales
        }
    }
}
