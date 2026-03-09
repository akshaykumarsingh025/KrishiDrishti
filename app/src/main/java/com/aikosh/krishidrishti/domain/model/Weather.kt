package com.aikosh.krishidrishti.domain.model

data class Weather(
    val temperature: Double,
    val humidity: Int,
    val weatherCode: Int,
    val windSpeed: Double,
    val precipitation: Double,
    val locationName: String = "",
    val dailyForecast: List<DailyForecast> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

data class DailyForecast(
    val date: String,
    val maxTemp: Double,
    val minTemp: Double,
    val precipitation: Double,
    val weatherCode: Int
)

fun Int.toWeatherDescription(): String {
    return when (this) {
        0 -> "Clear sky"
        1, 2, 3 -> "Partly cloudy"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75 -> "Snow"
        77 -> "Snow grains"
        80, 81, 82 -> "Rain showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Thunderstorm with hail"
        else -> "Unknown"
    }
}
