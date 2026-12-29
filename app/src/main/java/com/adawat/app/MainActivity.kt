package com.adawat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import com.adawat.app.i18n.AppStrings
import com.adawat.app.i18n.LanguageStore
import com.adawat.app.i18n.LocalStrings
import com.adawat.app.settings.AppSettingsStore
import com.adawat.app.settings.FontSizeOption
import com.adawat.app.settings.ThemeMode
import com.adawat.app.subs.RenewalWorker
import com.adawat.app.ui.AdawatApp
import com.adawat.app.ui.theme.AdawatTheme
import com.adawat.app.widget.WidgetSupport

class MainActivity : ComponentActivity() {

    companion object {
        /** Route opened by a home-screen widget, e.g. "prayer" or "expenses". */
        const val EXTRA_ROUTE = "com.adawat.app.extra.ROUTE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        RenewalWorker.schedule(this)
        WidgetSupport.updateAll(this)
        val initialRoute = intent?.getStringExtra(EXTRA_ROUTE)
        val activityWindow = this.window

        setContent {
            var language by remember { mutableStateOf(LanguageStore.getLanguage(this@MainActivity)) }
            var themeMode by remember { mutableStateOf(AppSettingsStore.getTheme(this@MainActivity)) }
            var fontSize by remember { mutableStateOf(AppSettingsStore.getFontSize(this@MainActivity)) }
            val strings = remember(language) { AppStrings(language) }

            AdawatTheme(themeMode = themeMode) {
                val darkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
                val view = LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        WindowCompat.getInsetsController(activityWindow, view).apply {
                            isAppearanceLightStatusBars = !darkTheme
                            isAppearanceLightNavigationBars = !darkTheme
                        }
                    }
                }

                val baseDensity = LocalDensity.current

                CompositionLocalProvider(
                    LocalStrings provides strings,
                    LocalLayoutDirection provides language.layoutDirection,
                    LocalDensity provides Density(
                        density = baseDensity.density,
                        fontScale = baseDensity.fontScale * fontSize.factor,
                    ),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        AdawatApp(
                            language = language,
                            themeMode = themeMode,
                            fontSize = fontSize,
                            initialRoute = initialRoute,
                            onLanguageChange = { newLanguage ->
                                if (newLanguage != language) {
                                    language = newLanguage
                                    LanguageStore.setLanguage(this@MainActivity, newLanguage)
                                    // Refresh the notification channel name/description in the new language.
                                    RenewalWorker.schedule(this@MainActivity)
                                    WidgetSupport.updateAll(this@MainActivity)
                                }
                            },
                            onThemeChange = { newTheme ->
                                if (newTheme != themeMode) {
                                    themeMode = newTheme
                                    AppSettingsStore.setTheme(this@MainActivity, newTheme)
                                    WidgetSupport.updateAll(this@MainActivity)
                                }
                            },
                            onFontSizeChange = { newFont ->
                                if (newFont != fontSize) {
                                    fontSize = newFont
                                    AppSettingsStore.setFontSize(this@MainActivity, newFont)
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}
