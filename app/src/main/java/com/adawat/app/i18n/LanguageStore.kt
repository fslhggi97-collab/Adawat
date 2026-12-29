package com.adawat.app.i18n

import android.content.Context

object LanguageStore {

    private const val PREFS = "adawat_settings"
    private const val KEY_LANGUAGE = "language"

    fun getLanguage(context: Context): AppLanguage {
        val raw = context
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, null)
        return AppLanguage.entries.firstOrNull { it.code == raw } ?: AppLanguage.ARABIC
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        context
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, language.code)
            .apply()
    }
}
