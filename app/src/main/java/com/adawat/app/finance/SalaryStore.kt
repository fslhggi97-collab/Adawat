package com.adawat.app.finance

import android.content.Context
import com.adawat.app.subs.CURRENCIES
import com.adawat.app.widget.WidgetSupport

object SalaryStore {

    private const val PREFS = "adawat_salary"
    private const val KEY_AMOUNT = "amount"
    private const val KEY_PAYDAY = "payday"
    private const val KEY_CURRENCY = "currency"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): SalarySettings? {
        val p = prefs(context)
        val amount = p.getFloat(KEY_AMOUNT, 0f).toDouble()
        val payday = p.getInt(KEY_PAYDAY, 0)
        if (!amount.isFinite() || amount <= 0.0 || payday !in 1..31) return null
        return SalarySettings(
            amount = amount,
            currency = p.getString(KEY_CURRENCY, null) ?: CURRENCIES.first(),
            payday = payday,
        )
    }

    fun save(context: Context, settings: SalarySettings) {
        prefs(context).edit()
            .putFloat(KEY_AMOUNT, settings.amount.toFloat())
            .putInt(KEY_PAYDAY, settings.payday)
            .putString(KEY_CURRENCY, settings.currency)
            .apply()
        WidgetSupport.updateAll(context)
    }

    /** Shared currency label used by both expenses and salary screens. */
    fun currency(context: Context): String =
        prefs(context).getString(KEY_CURRENCY, null) ?: CURRENCIES.first()
}
