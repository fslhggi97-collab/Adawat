package com.adawat.app.i18n

import androidx.compose.ui.unit.LayoutDirection
import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeName: String,
) {
    ARABIC("ar", "العربية"),
    ENGLISH("en", "English");

    val layoutDirection: LayoutDirection
        get() = if (this == ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    val locale: Locale
        get() = if (this == ARABIC) {
            Locale.forLanguageTag("ar-u-nu-latn")
        } else {
            Locale.US
        }
}
