package com.adawat.app.prayer

import android.content.Context
import com.adawat.app.widget.WidgetSupport
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerName { FAJR, DHUHR, ASR, MAGHRIB, ISHA }

/** Calculation methods (angles in degrees below the horizon). */
enum class PrayerMethod(
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaIntervalMinutes: Int? = null,
) {
    MAKKAH(18.5, 0.0, 90),   // Umm al-Qura: Isha 90 minutes after Maghrib
    MWL(18.0, 17.0),         // Muslim World League
    EGYPT(19.5, 17.5),       // Egyptian General Authority
    KARACHI(18.0, 18.0),     // University of Islamic Sciences, Karachi
    ISNA(15.0, 15.0),        // ISNA (North America)
}

data class PrayerCity(
    val id: String,
    val arName: String,
    val enName: String,
    val arCountry: String,
    val enCountry: String,
    val lat: Double,
    val lng: Double,
    val zone: String,
    val defaultMethod: PrayerMethod,
)

val PRAYER_CITIES: List<PrayerCity> = listOf(
    PrayerCity("makkah", "مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("madinah", "المدينة المنورة", "Madinah", "السعودية", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("riyadh", "الرياض", "Riyadh", "السعودية", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("jeddah", "جدة", "Jeddah", "السعودية", "Saudi Arabia", 21.4858, 39.1925, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("dammam", "الدمام", "Dammam", "السعودية", "Saudi Arabia", 26.4207, 50.0888, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("taif", "الطائف", "Taif", "السعودية", "Saudi Arabia", 21.2703, 40.4158, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("abha", "أبها", "Abha", "السعودية", "Saudi Arabia", 18.2164, 42.5053, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("tabuk", "تبوك", "Tabuk", "السعودية", "Saudi Arabia", 28.3835, 36.5662, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("buraidah", "بريدة", "Buraidah", "السعودية", "Saudi Arabia", 26.3260, 43.9750, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("hail", "حائل", "Hail", "السعودية", "Saudi Arabia", 27.5114, 41.7208, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("jazan", "جازان", "Jazan", "السعودية", "Saudi Arabia", 16.8892, 42.5511, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("najran", "نجران", "Najran", "السعودية", "Saudi Arabia", 17.4917, 44.1322, "Asia/Riyadh", PrayerMethod.MAKKAH),
    PrayerCity("kuwait", "الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait", PrayerMethod.MAKKAH),
    PrayerCity("manama", "المنامة", "Manama", "البحرين", "Bahrain", 26.2285, 50.5860, "Asia/Bahrain", PrayerMethod.MAKKAH),
    PrayerCity("doha", "الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310, "Asia/Qatar", PrayerMethod.MAKKAH),
    PrayerCity("abudhabi", "أبوظبي", "Abu Dhabi", "الإمارات", "UAE", 24.4539, 54.3773, "Asia/Dubai", PrayerMethod.MAKKAH),
    PrayerCity("dubai", "دبي", "Dubai", "الإمارات", "UAE", 25.2048, 55.2708, "Asia/Dubai", PrayerMethod.MAKKAH),
    PrayerCity("muscat", "مسقط", "Muscat", "عُمان", "Oman", 23.5880, 58.3829, "Asia/Muscat", PrayerMethod.MAKKAH),
    PrayerCity("sanaa", "صنعاء", "Sanaa", "اليمن", "Yemen", 15.3694, 44.1910, "Asia/Aden", PrayerMethod.MAKKAH),
    PrayerCity("aden", "عدن", "Aden", "اليمن", "Yemen", 12.7855, 45.0187, "Asia/Aden", PrayerMethod.MAKKAH),
    PrayerCity("baghdad", "بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661, "Asia/Baghdad", PrayerMethod.MWL),
    PrayerCity("amman", "عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284, "Asia/Amman", PrayerMethod.MWL),
    PrayerCity("jerusalem", "القدس", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem", PrayerMethod.MWL),
    PrayerCity("beirut", "بيروت", "Beirut", "لبنان", "Lebanon", 33.8938, 35.5018, "Asia/Beirut", PrayerMethod.MWL),
    PrayerCity("damascus", "دمشق", "Damascus", "سوريا", "Syria", 33.5138, 36.2765, "Asia/Damascus", PrayerMethod.MWL),
    PrayerCity("cairo", "القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357, "Africa/Cairo", PrayerMethod.EGYPT),
    PrayerCity("alexandria", "الإسكندرية", "Alexandria", "مصر", "Egypt", 31.2001, 29.9187, "Africa/Cairo", PrayerMethod.EGYPT),
    PrayerCity("khartoum", "الخرطوم", "Khartoum", "السودان", "Sudan", 15.5007, 32.5599, "Africa/Khartoum", PrayerMethod.EGYPT),
    PrayerCity("rabat", "الرباط", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416, "Africa/Casablanca", PrayerMethod.MWL),
    PrayerCity("casablanca", "الدار البيضاء", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898, "Africa/Casablanca", PrayerMethod.MWL),
    PrayerCity("algiers", "الجزائر", "Algiers", "الجزائر", "Algeria", 36.7538, 3.0588, "Africa/Algiers", PrayerMethod.MWL),
    PrayerCity("tunis", "تونس", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815, "Africa/Tunis", PrayerMethod.MWL),
    PrayerCity("tripoli", "طرابلس", "Tripoli", "ليبيا", "Libya", 32.8872, 13.1913, "Africa/Tripoli", PrayerMethod.MWL),
    PrayerCity("nouakchott", "نواكشوط", "Nouakchott", "موريتانيا", "Mauritania", 18.0735, -15.9582, "Africa/Nouakchott", PrayerMethod.MWL),
    PrayerCity("mogadishu", "مقديشو", "Mogadishu", "الصومال", "Somalia", 2.0469, 45.3182, "Africa/Mogadishu", PrayerMethod.MWL),
    PrayerCity("djibouti", "جيبوتي", "Djibouti", "جيبوتي", "Djibouti", 11.5721, 43.1456, "Africa/Djibouti", PrayerMethod.MWL),
    PrayerCity("istanbul", "إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784, "Europe/Istanbul", PrayerMethod.MWL),
    PrayerCity("london", "لندن", "London", "بريطانيا", "UK", 51.5074, -0.1278, "Europe/London", PrayerMethod.MWL),
    PrayerCity("paris", "باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522, "Europe/Paris", PrayerMethod.MWL),
    PrayerCity("berlin", "برلين", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050, "Europe/Berlin", PrayerMethod.MWL),
    PrayerCity("newyork", "نيويورك", "New York", "أمريكا", "USA", 40.7128, -74.0060, "America/New_York", PrayerMethod.ISNA),
    PrayerCity("toronto", "تورونتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832, "America/Toronto", PrayerMethod.ISNA),
    PrayerCity("kualalumpur", "كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur", PrayerMethod.MWL),
    PrayerCity("jakarta", "جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta", PrayerMethod.MWL),
    PrayerCity("karachi", "كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011, "Asia/Karachi", PrayerMethod.KARACHI),
    PrayerCity("dhaka", "دكا", "Dhaka", "بنغلاديش", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka", PrayerMethod.KARACHI),
)

fun prayerCityById(id: String?): PrayerCity =
    PRAYER_CITIES.firstOrNull { it.id == id } ?: PRAYER_CITIES.first()

fun zoneOf(city: PrayerCity): ZoneId =
    runCatching { ZoneId.of(city.zone) }.getOrDefault(ZoneId.systemDefault())

data class PrayerDay(
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime,
) {
    fun timeOf(name: PrayerName): LocalTime = when (name) {
        PrayerName.FAJR -> fajr
        PrayerName.DHUHR -> dhuhr
        PrayerName.ASR -> asr
        PrayerName.MAGHRIB -> maghrib
        PrayerName.ISHA -> isha
    }
}

data class NextPrayer(
    val name: PrayerName,
    val dateTime: LocalDateTime,
    val tomorrow: Boolean,
)

data class PrayerSettings(
    val city: PrayerCity,
    val method: PrayerMethod,
)

/**
 * Pure Kotlin, offline prayer time calculator (standard solar equations).
 * Times are estimates and may differ by a few minutes from local calendars.
 */
object PrayerCalculator {

    private const val RISE_SET_ANGLE = 0.833

    fun times(
        date: LocalDate,
        lat: Double,
        lng: Double,
        zone: ZoneId,
        method: PrayerMethod,
        asrFactor: Double = 1.0,
    ): PrayerDay {
        val tzOffset = zone.rules
            .getOffset(date.atStartOfDay(zone).toInstant())
            .totalSeconds / 3600.0
        val jd = julian(date.year, date.monthValue, date.dayOfMonth) - lng / (15.0 * 24.0)

        fun sunPosition(t: Double): Pair<Double, Double> {
            val d = jd + t - 2451545.0
            val g = fixAngle(357.529 + 0.98560028 * d)
            val q = fixAngle(280.459 + 0.98564736 * d)
            val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
            val e = Math.toRadians(23.439 - 0.00000036 * d)
            val lr = Math.toRadians(l)
            val ra = Math.toDegrees(atan2(cos(e) * sin(lr), cos(lr))) / 15.0
            val eqt = q / 15.0 - fixHour(ra)
            val decl = asin(sin(e) * sin(lr))
            return decl to eqt
        }

        fun midDay(t: Double): Double = fixHour(12.0 - sunPosition(t).second)

        // angleDeg is the sun's depression below the horizon (negative = above horizon for Asr).
        fun sunAngleTime(angleDeg: Double, t: Double, ccw: Boolean): Double {
            val decl = sunPosition(t).first
            val noon = midDay(t)
            val latRad = Math.toRadians(lat)
            val numerator = -sinDeg(angleDeg) - sin(decl) * sin(latRad)
            val denominator = cos(decl) * cos(latRad)
            if (abs(denominator) < 1e-9) return noon
            val arg = (numerator / denominator).coerceIn(-1.0, 1.0)
            val hours = Math.toDegrees(acos(arg)) / 15.0
            return noon + if (ccw) -hours else hours
        }

        fun asrTime(factor: Double, t: Double): Double {
            val decl = sunPosition(t).first
            val latRad = Math.toRadians(lat)
            val altitude = Math.toDegrees(
                atan(1.0 / (factor + tan(abs(latRad - decl))))
            )
            return sunAngleTime(-altitude, t, false)
        }

        val shift = tzOffset - lng / 15.0

        fun toTime(hours: Double): LocalTime {
            val totalMinutes = (fixHour(hours + shift) * 60.0).roundToInt()
            val wrapped = ((totalMinutes % 1440) + 1440) % 1440
            return LocalTime.of(wrapped / 60, wrapped % 60)
        }

        val fajrBase = sunAngleTime(method.fajrAngle, 5.0 / 24.0, ccw = true)
        val sunriseBase = sunAngleTime(RISE_SET_ANGLE, 6.0 / 24.0, ccw = true)
        val dhuhrBase = midDay(0.5 / 24.0)
        val asrBase = asrTime(asrFactor, 13.0 / 24.0)
        val maghribBase = sunAngleTime(RISE_SET_ANGLE, 18.0 / 24.0, ccw = false)
        val ishaBase = method.ishaIntervalMinutes?.let { interval ->
            maghribBase + interval / 60.0
        } ?: sunAngleTime(method.ishaAngle, 18.0 / 24.0, ccw = false)

        return PrayerDay(
            fajr = toTime(fajrBase),
            sunrise = toTime(sunriseBase),
            dhuhr = toTime(dhuhrBase),
            asr = toTime(asrBase),
            maghrib = toTime(maghribBase),
            isha = toTime(ishaBase),
        )
    }

    fun timesFor(city: PrayerCity, method: PrayerMethod, date: LocalDate): PrayerDay =
        times(date, city.lat, city.lng, zoneOf(city), method)

    fun todayFor(settings: PrayerSettings, date: LocalDate = LocalDate.now(zoneOf(settings.city))): PrayerDay =
        timesFor(settings.city, settings.method, date)

    fun nextPrayer(
        settings: PrayerSettings,
        now: ZonedDateTime = ZonedDateTime.now(zoneOf(settings.city)),
    ): NextPrayer {
        val zone = now.zone
        val today = now.toLocalDate()
        val todayTimes = times(today, settings.city.lat, settings.city.lng, zone, settings.method)
        for (name in PrayerName.entries) {
            val dateTime = LocalDateTime.of(today, todayTimes.timeOf(name))
            if (dateTime.isAfter(now.toLocalDateTime())) {
                return NextPrayer(name, dateTime, tomorrow = false)
            }
        }
        val tomorrowDate = today.plusDays(1)
        val tomorrowTimes = times(tomorrowDate, settings.city.lat, settings.city.lng, zone, settings.method)
        return NextPrayer(
            name = PrayerName.FAJR,
            dateTime = LocalDateTime.of(tomorrowDate, tomorrowTimes.fajr),
            tomorrow = true,
        )
    }

    private fun sinDeg(degrees: Double): Double = sin(Math.toRadians(degrees))

    private fun fixAngle(angle: Double): Double = ((angle % 360.0) + 360.0) % 360.0

    private fun fixHour(hour: Double): Double = ((hour % 24.0) + 24.0) % 24.0

    private fun julian(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }
}

object PrayerStore {

    private const val PREFS = "adawat_prayer"
    private const val KEY_CITY = "city_id"
    private const val KEY_METHOD = "method_override"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun load(context: Context): PrayerSettings {
        val p = prefs(context)
        val city = prayerCityById(p.getString(KEY_CITY, null))
        val override = p.getString(KEY_METHOD, null)?.let { raw ->
            PrayerMethod.entries.firstOrNull { it.name == raw }
        }
        return PrayerSettings(city = city, method = override ?: city.defaultMethod)
    }

    fun saveCity(context: Context, cityId: String) {
        prefs(context).edit()
            .putString(KEY_CITY, cityId)
            .remove(KEY_METHOD)
            .apply()
        WidgetSupport.updateAll(context)
    }

    fun saveMethod(context: Context, method: PrayerMethod) {
        prefs(context).edit().putString(KEY_METHOD, method.name).apply()
        WidgetSupport.updateAll(context)
    }
}
