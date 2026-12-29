package com.adawat.app.settings

import android.content.Context

enum class ThemeMode(val code: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark"),
    MONO("mono"),
}

enum class FontSizeOption(val code: String, val factor: Float) {
    SMALL("small", 0.88f),
    NORMAL("normal", 1.0f),
    LARGE("large", 1.15f),
    XLARGE("xlarge", 1.30f),
}

object AppSettingsStore {

    private const val PREFS = "adawat_settings"
    private const val KEY_THEME = "theme_mode"
    private const val KEY_FONT_SIZE = "font_size"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getTheme(context: Context): ThemeMode {
        val raw = prefs(context).getString(KEY_THEME, null)
        return ThemeMode.entries.firstOrNull { it.code == raw } ?: ThemeMode.SYSTEM
    }

    fun setTheme(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME, mode.code).apply()
    }

    fun getFontSize(context: Context): FontSizeOption {
        val raw = prefs(context).getString(KEY_FONT_SIZE, null)
        return FontSizeOption.entries.firstOrNull { it.code == raw } ?: FontSizeOption.NORMAL
    }

    fun setFontSize(context: Context, option: FontSizeOption) {
        prefs(context).edit().putString(KEY_FONT_SIZE, option.code).apply()
    }
}
