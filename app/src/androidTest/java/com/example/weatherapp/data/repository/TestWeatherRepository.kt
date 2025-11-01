package com.example.weatherapp.data.repository

import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.remote.WeatherApiService
import kotlinx.coroutines.delay

/**
 * Test implementation of WeatherRepository for instrumented tests.
 * Avoids MockK JVMTI agent issues on Android.
 * 
 * Extends WeatherRepository with dummy dependencies that won't be used.
 */
class TestWeatherRepository(
    // Dummy dependencies required by WeatherRepository constructor
    // These won't be used since we override the methods
    weatherApiService: WeatherApiService = object : WeatherApiService {
        override suspend fun getCurrentWeather(
            cityName: String,
            apiKey: String,
            units: String
        ): com.example.weatherapp.data.model.WeatherResponse {
            throw UnsupportedOperationException("Should not be called in test")
        }

        override suspend fun getCurrentWeatherByCoordinates(
            latitude: Double,
            longitude: Double,
            apiKey: String,
            units: String
        ): com.example.weatherapp.data.model.WeatherResponse {
            throw UnsupportedOperationException("Should not be called in test")
        }
    },
    apiKey: String = "test-key"
) : WeatherRepository(weatherApiService, apiKey) {
    
    private var mockResponse: WeatherResponse? = null
    private var shouldFail = false
    private var failureMessage: String? = null
    
    fun setSuccessResponse(response: WeatherResponse) {
        mockResponse = response
        shouldFail = false
        failureMessage = null
    }
    
    fun setFailure(message: String) {
        shouldFail = true
        failureMessage = message
        mockResponse = null
    }
    
    override suspend fun getCurrentWeather(cityName: String): Result<WeatherResponse> {
        delay(100) // Simulate network delay
        return if (shouldFail) {
            Result.failure(Exception(failureMessage ?: "Test error"))
        } else {
            Result.success(
                mockResponse ?: createDefaultResponse(cityName)
            )
        }
    }
    
    override suspend fun getCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): Result<WeatherResponse> {
        delay(100) // Simulate network delay
        return if (shouldFail) {
            Result.failure(Exception(failureMessage ?: "Test error"))
        } else {
            Result.success(
                mockResponse ?: createDefaultResponse("Unknown")
            )
        }
    }
    
    private fun createDefaultResponse(cityName: String): WeatherResponse {
        return WeatherResponse(
            coordinates = com.example.weatherapp.data.model.Coordinates(
                longitude = -0.1278,
                latitude = 51.5074
            ),
            weather = listOf(
                com.example.weatherapp.data.model.Weather(
                    id = 800,
                    main = "Clear",
                    description = "Clear sky",
                    icon = "01d"
                )
            ),
            base = "stations",
            main = com.example.weatherapp.data.model.Main(
                temperature = 15.0,
                feelsLike = 14.0,
                tempMin = 12.0,
                tempMax = 18.0,
                pressure = 1013,
                humidity = 65
            ),
            visibility = 10000,
            wind = com.example.weatherapp.data.model.Wind(
                speed = 5.5,
                degrees = 180,
                gust = null
            ),
            clouds = com.example.weatherapp.data.model.Clouds(all = 0),
            dateTime = 1640000000L,
            sys = com.example.weatherapp.data.model.System(
                type = 1,
                id = 1414,
                country = "GB",
                sunrise = 1640000000L,
                sunset = 1640000000L
            ),
            timezone = 0,
            id = 2643743,
            name = cityName,
            cod = 200,
            message = null
        )
    }
}

