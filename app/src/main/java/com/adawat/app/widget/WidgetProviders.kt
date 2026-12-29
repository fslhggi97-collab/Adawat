package com.adawat.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.adawat.app.R
import com.adawat.app.expenses.ExpenseStore
import com.adawat.app.expenses.sumExpenses
import com.adawat.app.finance.SalaryStore
import com.adawat.app.i18n.AppStrings
import com.adawat.app.i18n.LanguageStore
import com.adawat.app.prayer.PrayerCalculator
import com.adawat.app.prayer.PrayerStore
import com.adawat.app.prayer.zoneOf
import com.adawat.app.subs.SubscriptionStore
import com.adawat.app.subs.formatAmount
import com.adawat.app.subs.formatMoney
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

private fun strings(context: Context): AppStrings =
    AppStrings(LanguageStore.getLanguage(context))

class QrWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews {
            val s = strings(context)
            return WidgetViews.shortcut(context, R.drawable.ic_widget_qr, s.qrTitle, s.widgetTapToOpen, "qr")
        }
    }
}

class ScannerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews {
            val s = strings(context)
            return WidgetViews.shortcut(context, R.drawable.ic_widget_doc, s.scannerTitle, s.widgetTapToOpen, "scanner")
        }
    }
}

class ConverterWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews {
            val s = strings(context)
            return WidgetViews.shortcut(context, R.drawable.ic_widget_calc, s.converterTitle, s.widgetTapToOpen, "converter")
        }
    }
}

class CompressorWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews {
            val s = strings(context)
            return WidgetViews.shortcut(context, R.drawable.ic_widget_zip, s.compressorTitle, s.widgetTapToOpen, "compressor")
        }
    }
}

class SubscriptionsWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews = runCatching {
            val s = strings(context)
            val subs = SubscriptionStore.loadNormalized(context)
            if (subs.isEmpty()) {
                return@runCatching WidgetViews.info(
                    context = context,
                    iconRes = R.drawable.ic_widget_subs,
                    title = s.widgetSubsTitle,
                    value = "—",
                    subtitle = s.widgetNoData,
                    footer = s.subscriptionsCount(0),
                    route = "subscriptions",
                )
            }
            val totals = subs.groupBy { it.currency }.mapValues { entry -> entry.value.sumOf { it.monthlyCost } }
            val value = totals.entries.joinToString(" • ") { (currency, total) ->
                "${formatAmount(total)} $currency"
            }
            val nearest = subs.minByOrNull { it.renewalEpochDay }
            val subtitle = if (nearest != null) {
                "${s.widgetNextRenewal}: ${nearest.name} • ${s.formatDate(nearest.renewalDate)}"
            } else {
                s.widgetNoData
            }
            WidgetViews.info(
                context = context,
                iconRes = R.drawable.ic_widget_subs,
                title = s.widgetSubsTitle,
                value = value,
                subtitle = subtitle,
                footer = s.subscriptionsCount(subs.size),
                route = "subscriptions",
            )
        }.getOrElse {
            fallback(context, R.drawable.ic_widget_subs, "subscriptions")
        }
    }
}

class ExpensesWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews = runCatching {
            val s = strings(context)
            val today = LocalDate.now()
            val items = ExpenseStore.load(context)
            val currency = SalaryStore.currency(context)
            val monthItems = items.filter {
                it.date.year == today.year && it.date.monthValue == today.monthValue
            }
            val total = sumExpenses(monthItems)
            val todayTotal = sumExpenses(items.filter { it.dateEpochDay == today.toEpochDay() })
            val subtitle = if (items.isEmpty()) {
                s.widgetNoData
            } else {
                "${s.todayLabel}: ${formatAmount(todayTotal)} $currency"
            }
            WidgetViews.info(
                context = context,
                iconRes = R.drawable.ic_widget_wallet,
                title = s.monthlyExpenses,
                value = "${formatAmount(total)} $currency",
                subtitle = subtitle,
                footer = s.expenseCount(monthItems.size),
                route = "expenses",
            )
        }.getOrElse {
            fallback(context, R.drawable.ic_widget_wallet, "expenses")
        }
    }
}

class SalaryWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews = runCatching {
            val s = strings(context)
            val settings = SalaryStore.load(context)
                ?: return@runCatching WidgetViews.info(
                    context = context,
                    iconRes = R.drawable.ic_widget_salary,
                    title = s.nextSalary,
                    value = "—",
                    subtitle = s.widgetSalaryNotSet,
                    footer = s.widgetSalaryNotSetSub,
                    route = "salary",
                )
            val today = LocalDate.now()
            val daysLeft = settings.daysUntilPayday(today)
            val nextPayday = settings.nextPayday(today)
            val cycleStart = settings.cycleStart(today)
            val spent = sumExpenses(
                ExpenseStore.load(context).filter {
                    it.dateEpochDay in cycleStart.toEpochDay()..today.toEpochDay()
                }
            )
            val remaining = settings.amount - spent
            val value = if (daysLeft == 0L) s.paydayToday else s.daysLeft(daysLeft)
            val subtitle = if (remaining < 0.0) {
                "${s.salaryOverBudget}: ${formatMoney(-remaining, settings.currency)}"
            } else {
                "${s.salaryRemaining}: ${formatMoney(remaining, settings.currency)}"
            }
            WidgetViews.info(
                context = context,
                iconRes = R.drawable.ic_widget_salary,
                title = s.nextSalary,
                value = value,
                subtitle = subtitle,
                footer = s.formatDate(nextPayday),
                route = "salary",
            )
        }.getOrElse {
            fallback(context, R.drawable.ic_widget_salary, "salary")
        }
    }
}

class PrayerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val views = build(context)
        appWidgetIds.forEach { appWidgetManager.updateAppWidget(it, views) }
    }

    companion object {
        fun build(context: Context): RemoteViews = runCatching {
            val s = strings(context)
            val settings = PrayerStore.load(context)
            val zone = zoneOf(settings.city)
            val now = ZonedDateTime.now(zone)
            val next = PrayerCalculator.nextPrayer(settings, now)
            val minutes = Duration.between(now, ZonedDateTime.of(next.dateTime, zone))
                .toMinutes()
                .coerceAtLeast(0L)
            WidgetViews.info(
                context = context,
                iconRes = R.drawable.ic_widget_prayer,
                title = s.nextPrayerLabel,
                value = "${s.prayerName(next.name)} ${s.formatTime(next.dateTime.toLocalTime())}",
                subtitle = "${s.remainingLabel}: ${s.countdownShort(minutes)}",
                footer = s.cityLabel(settings.city),
                route = "prayer",
            )
        }.getOrElse {
            fallback(context, R.drawable.ic_widget_prayer, "prayer")
        }
    }
}

private fun fallback(context: Context, iconRes: Int, route: String): RemoteViews {
    val s = strings(context)
    return WidgetViews.info(
        context = context,
        iconRes = iconRes,
        title = s.appName,
        value = "—",
        subtitle = s.widgetTapToOpen,
        footer = "",
        route = route,
    )
}
