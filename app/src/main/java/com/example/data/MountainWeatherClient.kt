package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.roundToInt

data class MountainPeakPreset(
    val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val flag: String,
    val elevationM: Int,
    val latitude: Double,
    val longitude: Double
)

data class HourlyRainPoint(
    val hourLabel: String,
    val rainProbPct: Int,
    val tempC: Double
)

data class MountainWeatherData(
    val peak: MountainPeakPreset,
    val tempC: Double,
    val windKmh: Double,
    val humidityPct: Int,
    val rainProbPct: Int,
    val next6hPeakRainPct: Int,
    val weatherCode: Int,
    val conditionLabel: String,
    val advisory: String,
    val updatedTime: String,
    val nextHours: List<HourlyRainPoint>
)

sealed interface MountainWeatherUiState {
    data object Loading : MountainWeatherUiState
    data class Success(val data: MountainWeatherData) : MountainWeatherUiState
    data class Error(val message: String) : MountainWeatherUiState
}

object MountainWeatherClient {
    val seaMountainPresets = listOf(
        MountainPeakPreset("kinabalu", "Mount Kinabalu", "Kinabalu", "Malaysia", "🇲🇾", 4095, 6.0297, 116.5449),
        MountainPeakPreset("cameron", "Cameron Highlands", "Cameron", "Malaysia", "🇲🇾", 1920, 4.5256, 101.3812),
        MountainPeakPreset("broga", "Bukit Broga", "Broga", "Malaysia", "🇲🇾", 400, 2.9395, 101.9012),
        MountainPeakPreset("datuk", "Gunung Datuk", "G. Datuk", "Malaysia", "🇲🇾", 884, 2.5539, 102.1818),
        MountainPeakPreset("ledang", "Gunung Ledang", "G. Ledang", "Malaysia", "🇲🇾", 1276, 2.3728, 102.6083),
        MountainPeakPreset("penang_hill", "Penang Hill", "Penang Hill", "Malaysia", "🇲🇾", 735, 5.4244, 100.2689),
        MountainPeakPreset("rinjani", "Mount Rinjani", "Rinjani", "Indonesia", "🇮🇩", 3726, -8.4113, 116.4573),
        MountainPeakPreset("bromo", "Mount Bromo", "Bromo", "Indonesia", "🇮🇩", 2329, -7.9425, 112.9530),
        MountainPeakPreset("ijen", "Kawah Ijen", "Ijen", "Indonesia", "🇮🇩", 2386, -8.0583, 114.2422),
        MountainPeakPreset("inthanon", "Doi Inthanon", "Inthanon", "Thailand", "🇹🇭", 2565, 18.5877, 98.4867),
        MountainPeakPreset("kradueng", "Phu Kradueng", "Kradueng", "Thailand", "🇹🇭", 1316, 16.8758, 101.7915),
        MountainPeakPreset("krabi_dragon", "Dragon Crest Krabi", "Dragon Crest", "Thailand", "🇹🇭", 565, 8.0869, 98.7580),
        MountainPeakPreset("bukit_timah", "Bukit Timah", "Bk Timah", "Singapore", "🇸🇬", 163, 1.3547, 103.7764),
        MountainPeakPreset("fansipan", "Fansipan", "Fansipan", "Vietnam", "🇻🇳", 3143, 22.3033, 103.7750),
        MountainPeakPreset("langbiang", "Langbiang Peak", "Langbiang", "Vietnam", "🇻🇳", 2167, 12.0445, 108.4368),
        MountainPeakPreset("pulag", "Mount Pulag", "Pulag", "Philippines", "🇵🇭", 2922, 16.5979, 120.8993),
        MountainPeakPreset("apo", "Mount Apo", "Mt. Apo", "Philippines", "🇵🇭", 2954, 6.9875, 125.2711)
    )

    suspend fun fetchForecast(peak: MountainPeakPreset): Result<MountainWeatherData> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val urlStr = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&hourly=precipitation_probability,temperature_2m&forecast_days=2&timezone=auto",
                peak.latitude,
                peak.longitude
            )
            connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                return@withContext Result.failure(Exception("Weather service unavailable (HTTP $statusCode)."))
            }
            val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            Result.success(parseResponse(peak, body))
        } catch (e: Exception) {
            Result.failure(Exception("Unable to load live weather. Check internet connection and retry."))
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseResponse(peak: MountainPeakPreset, jsonText: String): MountainWeatherData {
        val root = JSONObject(jsonText)
        val current = root.getJSONObject("current")
        val tempC = current.optDouble("temperature_2m", 0.0)
        val humidity = current.optInt("relative_humidity_2m", 0)
        val windKmh = current.optDouble("wind_speed_10m", 0.0)
        val code = current.optInt("weather_code", 0)
        val currentTimeIso = current.optString("time", "") // e.g. "2026-12-23T22:15"
        val currentHourPrefix = if (currentTimeIso.length >= 13) currentTimeIso.substring(0, 13) else ""
        val updatedTime = if (currentTimeIso.contains("T")) currentTimeIso.substringAfter("T") else "Now"

        val hourly = root.optJSONObject("hourly")
        val times = hourly?.optJSONArray("time")
        val probs = hourly?.optJSONArray("precipitation_probability")
        val temps = hourly?.optJSONArray("temperature_2m")

        var startIndex = 0
        if (times != null && currentHourPrefix.isNotEmpty()) {
            for (i in 0 until times.length()) {
                if (times.optString(i).startsWith(currentHourPrefix)) {
                    startIndex = i
                    break
                }
            }
        }

        val nextHours = mutableListOf<HourlyRainPoint>()
        if (times != null && probs != null && temps != null) {
            val end = (startIndex + 6).coerceAtMost(times.length())
            for (i in startIndex until end) {
                val tStr = times.optString(i)
                val hr = if (tStr.contains("T")) tStr.substringAfter("T").take(5) else tStr
                nextHours.add(
                    HourlyRainPoint(
                        hourLabel = if (i == startIndex) "Now" else hr.take(2) + "h",
                        rainProbPct = probs.optInt(i, 0).coerceIn(0, 100),
                        tempC = temps.optDouble(i, tempC)
                    )
                )
            }
        }

        val rainNow = nextHours.firstOrNull()?.rainProbPct ?: 0
        val peakRain6h = nextHours.maxOfOrNull { it.rainProbPct } ?: rainNow
        val condition = describeWmoCode(code)
        val advisory = buildSafetyAdvisory(tempC, windKmh, peakRain6h, code)

        return MountainWeatherData(
            peak = peak,
            tempC = tempC,
            windKmh = windKmh,
            humidityPct = humidity,
            rainProbPct = rainNow,
            next6hPeakRainPct = peakRain6h,
            weatherCode = code,
            conditionLabel = condition,
            advisory = advisory,
            updatedTime = updatedTime,
            nextHours = nextHours
        )
    }

    fun describeWmoCode(code: Int): String = when (code) {
        0 -> "Clear Sky"
        1 -> "Mostly Clear"
        2 -> "Partly Cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog / Mist"
        51, 53, 55 -> "Light Drizzle"
        56, 57 -> "Freezing Drizzle"
        61, 63 -> "Rain Showers"
        65 -> "Heavy Rain"
        66, 67 -> "Cold Rain"
        71, 73, 75, 77 -> "Mountain Snow"
        80, 81 -> "Passing Showers"
        82 -> "Violent Showers"
        85, 86 -> "Snow Showers"
        95 -> "Thunderstorm"
        96, 99 -> "Severe Storm"
        else -> "Variable Sky"
    }

    private fun buildSafetyAdvisory(tempC: Double, windKmh: Double, peakRainPct: Int, code: Int): String {
        return when {
            code >= 95 -> "Thunderstorm detected near peak. Delay summit push and stay off exposed ridges."
            windKmh >= 35.0 -> "Strong ridge winds (${windKmh.roundToInt()} km/h). Pack a windproof shell and follow guide cutoffs."
            peakRainPct >= 70 || code in listOf(65, 82) -> "High rain risk ($peakRainPct% in 6h). Trails may be slick; waterproof gear advised."
            tempC <= 10.0 -> "Cold summit air (${tempC.roundToInt()}°C). Layer with fleece, gloves, and insulated jacket."
            peakRainPct >= 40 -> "Moderate rain chance ($peakRainPct% in 6h). Start early and pack a light rain cover."
            else -> "Conditions look favourable. Keep hydrated and monitor sudden tropical weather shifts."
        }
    }
}
