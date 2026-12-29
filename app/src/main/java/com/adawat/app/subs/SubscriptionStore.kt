package com.adawat.app.subs

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/**
 * Simple local persistence in SharedPreferences as JSON.
 * No accounts, no network, no database dependency.
 */
object SubscriptionStore {

    private const val PREFS = "adawat_subscriptions"
    private const val KEY_ITEMS = "items"
    private const val KEY_REMINDERS = "reminders_enabled"
    private const val KEY_LAST_NOTIFIED_PREFIX = "last_notified_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): List<Subscription> {
        val raw = prefs(context).getString(KEY_ITEMS, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val cycle = runCatching {
                    BillingCycle.valueOf(obj.optString("cycle", "MONTHLY"))
                }.getOrDefault(BillingCycle.MONTHLY)
                Subscription(
                    id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    name = obj.optString("name").ifBlank { "اشتراك" },
                    price = obj.optDouble("price", 0.0).let { if (it.isFinite() && it >= 0.0) it else 0.0 },
                    currency = obj.optString("currency", "ر.س").ifBlank { "ر.س" },
                    cycle = cycle,
                    renewalEpochDay = obj.optLong(
                        "renewalEpochDay",
                        LocalDate.now().toEpochDay(),
                    ),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun save(context: Context, items: List<Subscription>) {
        val array = JSONArray()
        items.forEach { sub ->
            array.put(
                JSONObject().apply {
                    put("id", sub.id)
                    put("name", sub.name)
                    put("price", sub.price)
                    put("currency", sub.currency)
                    put("cycle", sub.cycle.name)
                    put("renewalEpochDay", sub.renewalEpochDay)
                }
            )
        }
        prefs(context).edit().putString(KEY_ITEMS, array.toString()).apply()
    }

    /**
     * Loads subscriptions, rolls any past renewal date forward to the next
     * upcoming cycle, and persists the result when something changed.
     */
    fun loadNormalized(context: Context): List<Subscription> {
        val today = LocalDate.now()
        val loaded = load(context)
        val normalized = loaded.map { it.normalized(today) }
        if (normalized != loaded) {
            save(context, normalized)
        }
        return normalized
    }

    fun remindersEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_REMINDERS, true)

    fun setRemindersEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_REMINDERS, enabled).apply()
    }

    fun lastNotifiedDay(context: Context, id: String): Long =
        prefs(context).getLong(KEY_LAST_NOTIFIED_PREFIX + id, Long.MIN_VALUE)

    fun setLastNotifiedDay(context: Context, id: String, epochDay: Long) {
        prefs(context).edit().putLong(KEY_LAST_NOTIFIED_PREFIX + id, epochDay).apply()
    }
}
