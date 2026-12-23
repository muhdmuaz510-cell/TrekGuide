package com.example.data

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

data class PrayerTimeEntry(
    val key: String,
    val nameMalay: String,
    val nameEnglish: String,
    val minutesFromMidnight: Int,
    val formattedTime: String,
    val isNext: Boolean = false,
    val isSolarOnly: Boolean = false // true for Syuruk (sunrise)
)

data class PrayerSchedule(
    val locationLabel: String,
    val latitude: Double,
    val longitude: Double,
    val dateLabel: String,
    val entries: List<PrayerTimeEntry>,
    val nextPrayer: PrayerTimeEntry?,
    val minutesUntilNext: Int,
    val qiblaBearingDeg: Double,
    val distanceToKaabaKm: Int
)

data class HikingLocationPreset(
    val id: String,
    val label: String,
    val latitude: Double,
    val longitude: Double,
    val tzOffsetHours: Double = 8.0,
    val tzLabel: String = "MYT"
)

/**
 * Offline astronomical Prayer Times (Malaysia / JAKIM angles: Fajr 20°, Isha 18°, Shafi'i Asr = 1)
 * and Great-Circle Qibla bearing toward the Kaaba (21.422487° N, 39.826206° E).
 * Always FREE for all TrekGuide hikers—works with zero mobile signal on any trail.
 */
object PrayerQiblaCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206
    private const val EARTH_RADIUS_KM = 6371.0

    val trailPresets = listOf(
        HikingLocationPreset("kl", "🇲🇾 KL / Bukit Gasing", 3.0956, 101.6562, 8.0, "MYT"),
        HikingLocationPreset("broga", "🇲🇾 Semenyih / Bukit Broga", 2.9395, 101.9012, 8.0, "MYT"),
        HikingLocationPreset("datuk", "🇲🇾 Rembau / Gunung Datuk", 2.5489, 102.1869, 8.0, "MYT"),
        HikingLocationPreset("cameron", "🇲🇾 Cameron Highlands", 4.5256, 101.3812, 8.0, "MYT"),
        HikingLocationPreset("penang", "🇲🇾 Penang Hill", 5.4357, 100.2899, 8.0, "MYT"),
        HikingLocationPreset("ledang", "🇲🇾 Johor / Gunung Ledang", 2.3712, 102.6085, 8.0, "MYT"),
        HikingLocationPreset("kinabalu", "🇲🇾 Sabah / Mount Kinabalu", 6.0297, 116.5449, 8.0, "MYT"),
        HikingLocationPreset("rinjani", "🇮🇩 Lombok / Mount Rinjani", -8.4113, 116.4573, 8.0, "WITA"),
        HikingLocationPreset("bromo", "🇮🇩 East Java / Mount Bromo", -7.9425, 112.9530, 7.0, "WIB"),
        HikingLocationPreset("ijen", "🇮🇩 East Java / Kawah Ijen", -8.0580, 114.2420, 7.0, "WIB"),
        HikingLocationPreset("inthanon", "🇹🇭 Chiang Mai / Doi Inthanon", 18.5877, 98.4867, 7.0, "ICT"),
        HikingLocationPreset("krabi", "🇹🇭 Krabi / Dragon Crest", 8.0975, 98.7652, 7.0, "ICT"),
        HikingLocationPreset("bukit_timah", "🇸🇬 Singapore / Bukit Timah", 1.3547, 103.7764, 8.0, "SGT"),
        HikingLocationPreset("fansipan", "🇻🇳 Sa Pa / Fansipan", 22.3033, 103.7750, 7.0, "ICT"),
        HikingLocationPreset("pulag", "🇵🇭 Luzon / Mount Pulag", 16.5979, 120.8993, 8.0, "PHT")
    )

    /** Returns Qibla direction clockwise from True North in [0, 360). */
    fun qiblaBearing(latDeg: Double, lngDeg: Double): Double {
        val phi1 = Math.toRadians(latDeg)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LNG - lngDeg)
        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    /** Haversine distance in km to Makkah. */
    fun distanceToKaabaKm(latDeg: Double, lngDeg: Double): Int {
        val dLat = Math.toRadians(KAABA_LAT - latDeg)
        val dLng = Math.toRadians(KAABA_LNG - lngDeg)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(latDeg)) * cos(Math.toRadians(KAABA_LAT)) * sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (EARTH_RADIUS_KM * c).roundToInt()
    }

    fun cardinalDirection(bearing: Double): String {
        val dirs = listOf("N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW")
        val idx = (((bearing % 360.0) + 360.0) % 360.0 / 22.5).roundToInt() % 16
        return dirs[idx]
    }

    fun calculateSchedule(
        locationLabel: String,
        latitude: Double,
        longitude: Double,
        nowMillis: Long = System.currentTimeMillis(),
        tzOffsetHours: Double = 8.0, // Local UTC offset (e.g. +8 MYT/SGT/WITA/PHT, +7 WIB/ICT)
        tzLabel: String = if (tzOffsetHours == 7.0) "UTC+7" else "MYT"
    ): PrayerSchedule {
        val offsetHoursInt = tzOffsetHours.roundToInt()
        val tzId = String.format(Locale.US, "GMT%+03d:00", offsetHoursInt)
        val tz = TimeZone.getTimeZone(tzId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val currentMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        val jd = julianDate(year, month, day)
        val d = jd - 2451545.0

        // Solar declination & equation of time (standard NOAA / PrayTimes approximation)
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))

        val noon = 12.0 + tzOffsetHours - (longitude / 15.0) - eqt

        fun hourAngle(angleDeg: Double): Double {
            val num = -sinDeg(angleDeg) - sinDeg(decl) * sinDeg(latitude)
            val den = cosDeg(decl) * cosDeg(latitude)
            val ratio = (num / den).coerceIn(-1.0, 1.0)
            return Math.toDegrees(acos(ratio)) / 15.0
        }

        // Standard Malaysia (JAKIM) approximation angles + 2 min ihtiyat safety buffer
        val fajrH = noon - hourAngle(20.0) + (2.0 / 60.0)
        val sunriseH = noon - hourAngle(0.833)
        val dhuhrH = noon + (2.0 / 60.0)
        val asrAltAngle = -Math.toDegrees(atan(1.0 / (1.0 + tanDeg(abs(latitude - decl)))))
        val asrH = noon + hourAngle(asrAltAngle) + (2.0 / 60.0)
        val maghribH = noon + hourAngle(0.833) + (2.0 / 60.0)
        val ishaH = noon + hourAngle(18.0) + (2.0 / 60.0)

        val raw = listOf(
            PrayerTimeEntry("subuh", "Subuh", "Fajr", toMins(fajrH), formatClock(fajrH)),
            PrayerTimeEntry("syuruk", "Syuruk", "Sunrise", toMins(sunriseH), formatClock(sunriseH), isSolarOnly = true),
            PrayerTimeEntry("zohor", "Zohor", "Dhuhr", toMins(dhuhrH), formatClock(dhuhrH)),
            PrayerTimeEntry("asar", "Asar", "Asr", toMins(asrH), formatClock(asrH)),
            PrayerTimeEntry("maghrib", "Maghrib", "Maghrib", toMins(maghribH), formatClock(maghribH)),
            PrayerTimeEntry("isyak", "Isyak", "Isha", toMins(ishaH), formatClock(ishaH))
        )

        val nextEntry = raw.firstOrNull { !it.isSolarOnly && it.minutesFromMidnight > currentMins }
        val resolvedNext = nextEntry ?: raw.first()
        val minsUntil = if (nextEntry != null) {
            nextEntry.minutesFromMidnight - currentMins
        } else {
            (24 * 60 - currentMins) + raw.first().minutesFromMidnight
        }

        val entries = raw.map { it.copy(isNext = it.key == resolvedNext.key) }
        val dateStr = String.format(Locale.US, "%02d/%02d/%04d (%s)", day, month, year, tzLabel)

        return PrayerSchedule(
            locationLabel = locationLabel,
            latitude = latitude,
            longitude = longitude,
            dateLabel = dateStr,
            entries = entries,
            nextPrayer = resolvedNext,
            minutesUntilNext = minsUntil,
            qiblaBearingDeg = qiblaBearing(latitude, longitude),
            distanceToKaabaKm = distanceToKaabaKm(latitude, longitude)
        )
    }

    private fun toMins(hours: Double): Int = ((fixHour(hours) * 60.0).roundToInt()) % (24 * 60)

    private fun formatClock(hours: Double): String {
        val total = toMins(hours)
        val h24 = (total / 60) % 24
        val m = total % 60
        val suffix = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format(Locale.US, "%d:%02d %s", h12, m, suffix)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sinDeg(d: Double) = sin(Math.toRadians(d))
    private fun cosDeg(d: Double) = cos(Math.toRadians(d))
    private fun tanDeg(d: Double) = tan(Math.toRadians(d))
    private fun fixAngle(a: Double): Double = (a - 360.0 * floor(a / 360.0))
    private fun fixHour(h: Double): Double = (h - 24.0 * floor(h / 24.0))
}
