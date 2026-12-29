package com.adawat.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.view.View
import android.widget.RemoteViews
import com.adawat.app.MainActivity
import com.adawat.app.R
import com.adawat.app.settings.AppSettingsStore
import com.adawat.app.settings.ThemeMode

object WidgetSupport {

    /** Re-renders every widget the user has placed on their home screen. */
    fun updateAll(context: Context) {
        update(context, QrWidgetProvider::class.java) { QrWidgetProvider.build(context) }
        update(context, ScannerWidgetProvider::class.java) { ScannerWidgetProvider.build(context) }
        update(context, ConverterWidgetProvider::class.java) { ConverterWidgetProvider.build(context) }
        update(context, CompressorWidgetProvider::class.java) { CompressorWidgetProvider.build(context) }
        update(context, SubscriptionsWidgetProvider::class.java) { SubscriptionsWidgetProvider.build(context) }
        update(context, ExpensesWidgetProvider::class.java) { ExpensesWidgetProvider.build(context) }
        update(context, SalaryWidgetProvider::class.java) { SalaryWidgetProvider.build(context) }
        update(context, PrayerWidgetProvider::class.java) { PrayerWidgetProvider.build(context) }
    }

    private fun update(
        context: Context,
        provider: Class<*>,
        builder: () -> RemoteViews,
    ) {
        runCatching {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, provider))
            if (ids.isEmpty()) return
            val views = builder()
            ids.forEach { id -> manager.updateAppWidget(id, views) }
        }
    }
}

object WidgetViews {

    fun isDark(context: Context): Boolean = when (AppSettingsStore.getTheme(context)) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.MONO -> true
        ThemeMode.SYSTEM ->
            (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
    }

    fun launchPendingIntent(context: Context, route: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_ROUTE, route)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        return PendingIntent.getActivity(
            context,
            route.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    fun shortcut(
        context: Context,
        iconRes: Int,
        title: String,
        subtitle: String,
        route: String,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_shortcut)
        val dark = isDark(context)
        val primary = if (dark) Color.WHITE else Color.parseColor("#0A0A0A")
        val secondary = if (dark) Color.parseColor("#C7C7C7") else Color.parseColor("#4B5563")

        views.setInt(
            R.id.widget_root,
            "setBackgroundResource",
            if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light,
        )
        views.setImageViewResource(R.id.widget_icon, iconRes)
        views.setTextViewText(R.id.widget_title, title)
        views.setTextViewText(R.id.widget_subtitle, subtitle)
        views.setTextColor(R.id.widget_title, primary)
        views.setTextColor(R.id.widget_subtitle, secondary)
        views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent(context, route))
        return views
    }

    fun info(
        context: Context,
        iconRes: Int,
        title: String,
        value: String,
        subtitle: String,
        footer: String,
        route: String,
    ): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_info)
        val dark = isDark(context)
        val primary = if (dark) Color.WHITE else Color.parseColor("#0A0A0A")
        val secondary = if (dark) Color.parseColor("#C7C7C7") else Color.parseColor("#4B5563")

        views.setInt(
            R.id.widget_root,
            "setBackgroundResource",
            if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light,
        )
        views.setImageViewResource(R.id.widget_icon, iconRes)
        views.setTextViewText(R.id.widget_title, title)
        views.setTextViewText(R.id.widget_value, value)
        views.setTextViewText(R.id.widget_subtitle, subtitle)
        views.setTextViewText(R.id.widget_footer, footer)
        views.setTextColor(R.id.widget_title, primary)
        views.setTextColor(R.id.widget_value, primary)
        views.setTextColor(R.id.widget_subtitle, secondary)
        views.setTextColor(R.id.widget_footer, secondary)
        if (footer.isBlank()) {
            views.setViewVisibility(R.id.widget_footer, View.GONE)
        } else {
            views.setViewVisibility(R.id.widget_footer, View.VISIBLE)
        }
        views.setOnClickPendingIntent(R.id.widget_root, launchPendingIntent(context, route))
        return views
    }
}
