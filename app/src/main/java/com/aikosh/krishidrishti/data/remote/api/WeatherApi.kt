package com.aikosh.krishidrishti.data.remote.api

import com.aikosh.krishidrishti.data.remote.dto.WeatherResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import javax.inject.Inject

class WeatherApi @Inject constructor(
    private val client: HttpClient
) {
    private val baseUrl = "https://api.open-meteo.com/v1/forecast"

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherResponse {
        return client.get(baseUrl) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("current", "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m,precipitation")
            parameter("daily", "temperature_2m_max,temperature_2m_min,precipitation_sum,weather_code")
            parameter("hourly", "soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_temperature_0cm")
            parameter("timezone", "Asia/Kolkata")
            parameter("forecast_days", 7)
        }.body()
    }

    suspend fun getSoilMoisture(latitude: Double, longitude: Double): WeatherResponse {
        return client.get(baseUrl) {
            parameter("latitude", latitude)
            parameter("longitude", longitude)
            parameter("hourly", "soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_moisture_3_to_9cm,soil_temperature_0cm")
            parameter("timezone", "Asia/Kolkata")
            parameter("forecast_days", 1)
        }.body()
    }
}
