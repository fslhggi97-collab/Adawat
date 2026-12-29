package com.adawat.app.expenses

import android.content.Context
import com.adawat.app.widget.WidgetSupport
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

object ExpenseStore {

    private const val PREFS = "adawat_expenses"
    private const val KEY_ITEMS = "items"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): List<Expense> {
        val raw = prefs(context).getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val category = runCatching {
                    ExpenseCategory.valueOf(obj.optString("category", "OTHER"))
                }.getOrDefault(ExpenseCategory.OTHER)
                val amount = obj.optDouble("amount", 0.0)
                if (!amount.isFinite() || amount <= 0.0) return@mapNotNull null
                Expense(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    title = obj.optString("title").ifBlank { "—" },
                    amount = amount,
                    category = category,
                    dateEpochDay = obj.optLong("dateEpochDay", LocalDate.now().toEpochDay()),
                    note = obj.optString("note", ""),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, items: List<Expense>) {
        val array = JSONArray()
        items.forEach { expense ->
            array.put(
                JSONObject().apply {
                    put("id", expense.id)
                    put("title", expense.title)
                    put("amount", expense.amount)
                    put("category", expense.category.name)
                    put("dateEpochDay", expense.dateEpochDay)
                    put("note", expense.note)
                }
            )
        }
        prefs(context).edit().putString(KEY_ITEMS, array.toString()).apply()
        WidgetSupport.updateAll(context)
    }
}
