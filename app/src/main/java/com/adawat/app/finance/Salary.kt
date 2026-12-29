package com.adawat.app.finance

import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

data class SalarySettings(
    val amount: Double,
    val currency: String,
    val payday: Int,
) {
    /** The payday for the month containing [today] (clamped to the month's length). */
    fun paydayThisMonth(today: LocalDate): LocalDate =
        paydayInMonth(YearMonth.of(today.year, today.monthValue), payday)

    /**
     * Next payday on or after [today]. On payday itself this returns today.
     */
    fun nextPayday(today: LocalDate): LocalDate {
        val thisMonth = paydayThisMonth(today)
        return when {
            today.isBefore(thisMonth) -> thisMonth
            today.isAfter(thisMonth) -> paydayInMonth(YearMonth.of(today.year, today.monthValue).plusMonths(1), payday)
            else -> today
        }
    }

    /**
     * Start of the current salary cycle: the most recent payday.
     * On payday itself a new cycle starts today.
     */
    fun cycleStart(today: LocalDate): LocalDate {
        val thisMonth = paydayThisMonth(today)
        return if (today.isBefore(thisMonth)) {
            paydayInMonth(YearMonth.of(today.year, today.monthValue).minusMonths(1), payday)
        } else {
            thisMonth
        }
    }

    fun daysUntilPayday(today: LocalDate): Long =
        ChronoUnit.DAYS.between(today, nextPayday(today))

    companion object {
        fun paydayInMonth(month: YearMonth, payday: Int): LocalDate {
            val day = payday.coerceIn(1, month.lengthOfMonth())
            return month.atDay(day)
        }
    }
}
