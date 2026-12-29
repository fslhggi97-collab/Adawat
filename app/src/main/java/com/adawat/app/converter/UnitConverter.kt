package com.adawat.app.converter

enum class UnitCategory {
    LENGTH,
    WEIGHT,
    TEMPERATURE,
    AREA,
    VOLUME,
    SPEED,
    DATA,
    TIME,
}

data class UnitDef(
    val id: String,
    val category: UnitCategory,
    val factor: Double,
    val arName: String,
    val enName: String,
    val arSymbol: String,
    val enSymbol: String,
    val offset: Double = 0.0,
) {
    fun toBase(value: Double): Double = value * factor + offset
    fun fromBase(value: Double): Double = (value - offset) / factor
}

object UnitConverter {

    private val units: List<UnitDef> = listOf(
        // Length (base: meter)
        UnitDef("mm", UnitCategory.LENGTH, 0.001, "مليمتر", "Millimeter", "مم", "mm"),
        UnitDef("cm", UnitCategory.LENGTH, 0.01, "سنتيمتر", "Centimeter", "سم", "cm"),
        UnitDef("m", UnitCategory.LENGTH, 1.0, "متر", "Meter", "م", "m"),
        UnitDef("km", UnitCategory.LENGTH, 1000.0, "كيلومتر", "Kilometer", "كم", "km"),
        UnitDef("in", UnitCategory.LENGTH, 0.0254, "إنش", "Inch", "إنش", "in"),
        UnitDef("ft", UnitCategory.LENGTH, 0.3048, "قدم", "Foot", "قدم", "ft"),
        UnitDef("yd", UnitCategory.LENGTH, 0.9144, "ياردة", "Yard", "ياردة", "yd"),
        UnitDef("mi", UnitCategory.LENGTH, 1609.344, "ميل", "Mile", "ميل", "mi"),

        // Weight (base: gram)
        UnitDef("mg", UnitCategory.WEIGHT, 0.001, "مليغرام", "Milligram", "مغ", "mg"),
        UnitDef("g", UnitCategory.WEIGHT, 1.0, "غرام", "Gram", "غ", "g"),
        UnitDef("kg", UnitCategory.WEIGHT, 1000.0, "كيلوغرام", "Kilogram", "كغ", "kg"),
        UnitDef("ton", UnitCategory.WEIGHT, 1_000_000.0, "طن", "Tonne", "طن", "t"),
        UnitDef("lb", UnitCategory.WEIGHT, 453.59237, "رطل", "Pound", "رطل", "lb"),
        UnitDef("oz", UnitCategory.WEIGHT, 28.349523125, "أونصة", "Ounce", "أونصة", "oz"),

        // Temperature (base: Celsius)
        UnitDef("c", UnitCategory.TEMPERATURE, 1.0, "مئوية", "Celsius", "°م", "°C"),
        UnitDef("f", UnitCategory.TEMPERATURE, 5.0 / 9.0, "فهرنهايت", "Fahrenheit", "°ف", "°F", offset = -160.0 / 9.0),
        UnitDef("k", UnitCategory.TEMPERATURE, 1.0, "كلفن", "Kelvin", "ك", "K", offset = -273.15),

        // Area (base: square meter)
        UnitDef("cm2", UnitCategory.AREA, 0.0001, "سنتيمتر مربع", "Square centimeter", "سم²", "cm²"),
        UnitDef("m2", UnitCategory.AREA, 1.0, "متر مربع", "Square meter", "م²", "m²"),
        UnitDef("km2", UnitCategory.AREA, 1_000_000.0, "كيلومتر مربع", "Square kilometer", "كم²", "km²"),
        UnitDef("ha", UnitCategory.AREA, 10_000.0, "هكتار", "Hectare", "هكتار", "ha"),
        UnitDef("acre", UnitCategory.AREA, 4046.8564224, "فدان", "Acre", "فدان", "ac"),
        UnitDef("ft2", UnitCategory.AREA, 0.09290304, "قدم مربع", "Square foot", "قدم²", "ft²"),

        // Volume (base: liter)
        UnitDef("ml", UnitCategory.VOLUME, 0.001, "مليلتر", "Milliliter", "مل", "mL"),
        UnitDef("l", UnitCategory.VOLUME, 1.0, "لتر", "Liter", "لتر", "L"),
        UnitDef("m3", UnitCategory.VOLUME, 1000.0, "متر مكعب", "Cubic meter", "م³", "m³"),
        UnitDef("cup", UnitCategory.VOLUME, 0.2365882365, "كوب", "Cup (US)", "كوب", "cup"),
        UnitDef("pt", UnitCategory.VOLUME, 0.473176473, "باينت", "Pint (US)", "باينت", "pt"),
        UnitDef("gal", UnitCategory.VOLUME, 3.785411784, "جالون", "Gallon (US)", "جالون", "gal"),

        // Speed (base: meter/second)
        UnitDef("mps", UnitCategory.SPEED, 1.0, "متر/ثانية", "Meter/second", "م/ث", "m/s"),
        UnitDef("kmh", UnitCategory.SPEED, 1.0 / 3.6, "كيلومتر/ساعة", "Kilometer/hour", "كم/س", "km/h"),
        UnitDef("mph", UnitCategory.SPEED, 0.44704, "ميل/ساعة", "Mile/hour", "ميل/س", "mph"),
        UnitDef("knot", UnitCategory.SPEED, 1852.0 / 3600.0, "عقدة", "Knot", "عقدة", "kn"),

        // Data (base: byte)
        UnitDef("bit", UnitCategory.DATA, 0.125, "بت", "Bit", "بت", "bit"),
        UnitDef("byte", UnitCategory.DATA, 1.0, "بايت", "Byte", "بايت", "B"),
        UnitDef("kb", UnitCategory.DATA, 1024.0, "كيلوبايت", "Kilobyte", "ك.ب", "KB"),
        UnitDef("mb", UnitCategory.DATA, 1024.0 * 1024.0, "ميغابايت", "Megabyte", "م.ب", "MB"),
        UnitDef("gb", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0, "غيغابايت", "Gigabyte", "غ.ب", "GB"),
        UnitDef("tb", UnitCategory.DATA, 1024.0 * 1024.0 * 1024.0 * 1024.0, "تيرابايت", "Terabyte", "ت.ب", "TB"),

        // Time (base: second)
        UnitDef("sec", UnitCategory.TIME, 1.0, "ثانية", "Second", "ث", "s"),
        UnitDef("min", UnitCategory.TIME, 60.0, "دقيقة", "Minute", "د", "min"),
        UnitDef("hour", UnitCategory.TIME, 3600.0, "ساعة", "Hour", "س", "h"),
        UnitDef("day", UnitCategory.TIME, 86400.0, "يوم", "Day", "يوم", "d"),
        UnitDef("week", UnitCategory.TIME, 604800.0, "أسبوع", "Week", "أسبوع", "wk"),
    )

    fun unitsFor(category: UnitCategory): List<UnitDef> =
        units.filter { it.category == category }

    fun find(id: String): UnitDef? = units.firstOrNull { it.id == id }

    fun defaultPair(category: UnitCategory): Pair<UnitDef, UnitDef> {
        val list = unitsFor(category)
        val ids = when (category) {
            UnitCategory.LENGTH -> "m" to "ft"
            UnitCategory.WEIGHT -> "kg" to "lb"
            UnitCategory.TEMPERATURE -> "c" to "f"
            UnitCategory.AREA -> "m2" to "ft2"
            UnitCategory.VOLUME -> "l" to "gal"
            UnitCategory.SPEED -> "kmh" to "mph"
            UnitCategory.DATA -> "mb" to "gb"
            UnitCategory.TIME -> "hour" to "min"
        }
        val from = list.firstOrNull { it.id == ids.first } ?: list.first()
        val to = list.firstOrNull { it.id == ids.second } ?: list.last()
        return from to to
    }

    fun convert(value: Double, from: UnitDef, to: UnitDef): Double {
        if (from.category != to.category) return Double.NaN
        return to.fromBase(from.toBase(value))
    }
}
