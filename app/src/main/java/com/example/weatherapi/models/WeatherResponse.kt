package com.example.weatherapi.models

import com.google.gson.annotations.SerializedName
import kotlin.math.roundToInt

data class GeocodingResponse(val results: List<Place>?)
data class Place(val name: String, val country: String?, val admin1: String?, val latitude: Double, val longitude: Double) {
    fun subtitle() = listOfNotNull(admin1, country).distinct().joinToString(", ")
    companion object {
        val suggestions = listOf(
            Place("Kolkata", "India", "West Bengal", 22.56263, 88.36304),
            Place("London", "United Kingdom", "England", 51.50853, -0.12574),
            Place("Tokyo", "Japan", "Tokyo", 35.6895, 139.69171)
        )
    }
}
data class WeatherResponse(val timezone: String, val current: CurrentWeather, val hourly: HourlyWeather, val daily: DailyWeather)
data class CurrentWeather(
    val time: Long,
    @SerializedName("temperature_2m") val temperature: Double?,
    @SerializedName("relative_humidity_2m") val humidity: Int,
    @SerializedName("apparent_temperature") val feelsLike: Double,
    @SerializedName("is_day") val isDay: Int,
    @SerializedName("weather_code") val code: Int,
    @SerializedName("wind_speed_10m") val windSpeed: Double,
    @SerializedName("wind_direction_10m") val windDirection: Double,
    @SerializedName("surface_pressure") val pressure: Double
)
data class HourlyWeather(
    val time: List<Long>,
    @SerializedName("temperature_2m") val temperature: List<Double?>,
    @SerializedName("precipitation_probability") val rain: List<Int?>,
    @SerializedName("weather_code") val code: List<Int?>,
    @SerializedName("is_day") val isDay: List<Int?>
)
data class DailyWeather(
    val time: List<Long>,
    @SerializedName("weather_code") val code: List<Int?>,
    @SerializedName("temperature_2m_max") val high: List<Double?>,
    @SerializedName("temperature_2m_min") val low: List<Double?>,
    val sunrise: List<Long?>,
    val sunset: List<Long?>,
    @SerializedName("uv_index_max") val uv: List<Double?>,
    @SerializedName("precipitation_probability_max") val rain: List<Int?>
)
data class SavedWeather(val place: Place, val weather: WeatherResponse, val savedAt: Long)

fun WeatherResponse.validate() {
    require(timezone.isNotBlank() && current.time > 0 && current.temperature?.isFinite() == true)
    require(hourly.time.isNotEmpty() && daily.time.isNotEmpty())
    require(listOf(hourly.temperature.size, hourly.rain.size, hourly.code.size, hourly.isDay.size).all { it == hourly.time.size })
    require(listOf(daily.code.size, daily.high.size, daily.low.size, daily.sunrise.size,
        daily.sunset.size, daily.uv.size, daily.rain.size).all { it == daily.time.size })
}

fun temperature(value: Double?, fahrenheit: Boolean): String =
    value?.let { "${(if (fahrenheit) it * 9 / 5 + 32 else it).roundToInt()}°" } ?: "—"

fun condition(code: Int, day: Boolean = true): String = when (code) {
    0 -> if (day) "Clear skies" else "Clear night"
    1 -> "Mostly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55 -> "Drizzle"
    56, 57 -> "Freezing drizzle"
    61, 63, 65 -> "Rain"
    66, 67 -> "Freezing rain"
    71, 73, 75, 77 -> "Snow"
    80, 81, 82 -> "Rain showers"
    85, 86 -> "Snow showers"
    95, 96, 99 -> "Thunderstorms"
    else -> "Unavailable"
}

fun windDirection(degrees: Double): String {
    val normalized = ((degrees % 360) + 360) % 360
    return listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")[(normalized / 45).roundToInt() % 8]
}

fun hourlyIndices(weather: WeatherResponse): List<Int> {
    // Keep the current local hour, including half-hour time zones.
    val start = weather.hourly.time.indexOfLast { it <= weather.current.time }.coerceAtLeast(0)
    return (start until minOf(start + 12, weather.hourly.time.size)).toList()
}
