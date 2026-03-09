package com.aikosh.krishidrishti.data.repository

import com.aikosh.krishidrishti.data.remote.api.WeatherApi
import com.aikosh.krishidrishti.data.remote.dto.WeatherResponse
import com.aikosh.krishidrishti.domain.model.DailyForecast
import com.aikosh.krishidrishti.domain.model.Weather
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherRepository @Inject constructor(
    private val weatherApi: WeatherApi
) {
    suspend fun getWeather(latitude: Double, longitude: Double): Result<Weather> {
        return try {
            val response = weatherApi.getWeather(latitude, longitude)
            Result.success(response.toDomainModel())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getSoilMoisture(latitude: Double, longitude: Double): Result<WeatherResponse> {
        return try {
            val response = weatherApi.getSoilMoisture(latitude, longitude)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun WeatherResponse.toDomainModel(): Weather {
        val dailyForecasts = daily.time.mapIndexed { index, date ->
            DailyForecast(
                date = date,
                maxTemp = daily.maxTemp.getOrElse(index) { 0.0 },
                minTemp = daily.minTemp.getOrElse(index) { 0.0 },
                precipitation = daily.precipitation.getOrElse(index) { 0.0 },
                weatherCode = daily.weatherCode.getOrElse(index) { 0 }
            )
        }

        return Weather(
            temperature = current.temperature,
            humidity = current.humidity,
            weatherCode = current.weatherCode,
            windSpeed = current.windSpeed,
            precipitation = current.precipitation,
            dailyForecast = dailyForecasts
        )
    }
}
