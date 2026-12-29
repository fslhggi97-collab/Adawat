package com.adawat.app.subs

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class BillingCycle(val label: String, val perLabel: String) {
    MONTHLY("شهري", "شهرياً"),
    YEARLY("سنوي", "سنوياً"),
}

data class Subscription(
    val id: String,
    val name: String,
    val price: Double,
    val currency: String,
    val cycle: BillingCycle,
    val renewalEpochDay: Long,
) {
    val renewalDate: LocalDate
        get() = LocalDate.ofEpochDay(renewalEpochDay)

    val monthlyCost: Double
        get() = when (cycle) {
            BillingCycle.MONTHLY -> price
            BillingCycle.YEARLY -> price / 12.0
        }

    val yearlyCost: Double
        get() = when (cycle) {
            BillingCycle.MONTHLY -> price * 12.0
            BillingCycle.YEARLY -> price
        }

    fun daysUntilRenewal(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, renewalDate)

    /**
     * If the renewal date has passed, rolls it forward by whole billing cycles
     * so the subscription always points to the next upcoming renewal.
     */
    fun normalized(today: LocalDate = LocalDate.now()): Subscription {
        var date = renewalDate
        if (!date.isBefore(today)) return this
        var guard = 0
        while (date.isBefore(today) && guard < 1200) {
            date = when (cycle) {
                BillingCycle.MONTHLY -> date.plusMonths(1)
                BillingCycle.YEARLY -> date.plusYears(1)
            }
            guard++
        }
        return copy(renewalEpochDay = date.toEpochDay())
    }
}

val CURRENCIES = listOf("ر.س", "د.إ", "د.ك", "د.م", "ج.م", "$", "€", "£")

fun formatAmount(value: Double): String =
    DecimalFormat("0.00", DecimalFormatSymbols(Locale.US)).format(value)

fun formatNumber(value: Double): String =
    DecimalFormat("0.##", DecimalFormatSymbols(Locale.US)).format(value)

fun formatMoney(value: Double, currency: String): String = "${formatAmount(value)} $currency"
