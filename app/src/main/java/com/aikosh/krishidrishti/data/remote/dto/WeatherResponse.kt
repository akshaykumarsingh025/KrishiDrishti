package com.aikosh.krishidrishti.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val current: CurrentWeather,
    val daily: DailyWeather,
    val hourly: HourlyData? = null
)

@Serializable
data class CurrentWeather(
    @SerialName("temperature_2m") val temperature: Double,
    @SerialName("relative_humidity_2m") val humidity: Int,
    @SerialName("weather_code") val weatherCode: Int,
    @SerialName("wind_speed_10m") val windSpeed: Double,
    val precipitation: Double
)

@Serializable
data class DailyWeather(
    val time: List<String>,
    @SerialName("temperature_2m_max") val maxTemp: List<Double>,
    @SerialName("temperature_2m_min") val minTemp: List<Double>,
    @SerialName("precipitation_sum") val precipitation: List<Double>,
    @SerialName("weather_code") val weatherCode: List<Int>
)

@Serializable
data class HourlyData(
    val time: List<String>,
    @SerialName("soil_moisture_0_to_1cm") val soilMoisture0to1: List<Double>? = null,
    @SerialName("soil_moisture_1_to_3cm") val soilMoisture1to3: List<Double>? = null,
    @SerialName("soil_temperature_0cm") val soilTemp: List<Double>? = null
)
