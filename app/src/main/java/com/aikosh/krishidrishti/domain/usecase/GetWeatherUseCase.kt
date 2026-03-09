package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.WeatherRepository
import com.aikosh.krishidrishti.domain.model.Weather
import javax.inject.Inject

class GetWeatherUseCase @Inject constructor(
    private val weatherRepository: WeatherRepository
) {
    suspend operator fun invoke(latitude: Double, longitude: Double): Result<Weather> {
        return weatherRepository.getWeather(latitude, longitude)
    }
}
