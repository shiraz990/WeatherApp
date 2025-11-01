package com.example.weatherapp.data.repository

import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.remote.WeatherApiService
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository for managing weather data operations.
 * 
 * This repository acts as a single source of truth for weather data, abstracting
 * the data source (API) from the ViewModel. It handles API calls, error handling,
 * and data transformation.
 * 
 * The repository pattern provides:
 * - Separation of concerns between data layer and business logic
 * - Easy mocking for testing
 * - Centralized error handling
 * 
 * @property weatherApiService Retrofit service for API calls
 * @property apiKey OpenWeatherMap API key for authentication
 */
@Singleton
open class WeatherRepository @Inject constructor(
    private val weatherApiService: WeatherApiService,
    @Named("WeatherApiKey") private val apiKey: String
) {
    
    /**
     * Fetches current weather data for a specified city.
     * 
     * This method:
     * - Makes an API call to OpenWeatherMap API
     * - Handles HTTP errors (401, 404, 429, 5xx) with user-friendly messages
     * - Handles network connectivity errors
     * - Validates API response codes
     * 
     * @param cityName The name of the city to fetch weather for
     * @return [Result] containing either [WeatherResponse] on success or [Exception] on failure
     */
    open suspend fun getCurrentWeather(cityName: String): Result<WeatherResponse> {
        return try {
            val response = weatherApiService.getCurrentWeather(
                cityName = cityName,
                apiKey = apiKey,
                units = "metric"
            )
            // Check if response indicates an error (OpenWeatherMap returns cod in response body)
            if (response.cod != null && response.cod != 200) {
                val errorMessage = response.message ?: "Unknown API error"
                Result.failure(Exception("API Error: $errorMessage"))
            } else {
                Result.success(response)
            }
        } catch (e: HttpException) {
            val errorMessage = when (e.code()) {
                401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                404 -> "City not found. Please check the city name."
                429 -> "Too many requests. Please try again later."
                500, 502, 503, 504 -> "Weather service is temporarily unavailable. Please try again later."
                else -> "Network error: ${e.message}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Network connection error. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to load weather: ${e.message}"))
        }
    }
    
    /**
     * Fetches current weather data using geographic coordinates.
     * 
     * This method:
     * - Makes an API call to OpenWeatherMap API using lat/long
     * - Handles HTTP errors (401, 404, 429, 5xx) with user-friendly messages
     * - Handles network connectivity errors
     * - Validates API response codes
     * 
     * @param latitude The latitude coordinate of the location
     * @param longitude The longitude coordinate of the location
     * @return [Result] containing either [WeatherResponse] on success or [Exception] on failure
     */
    open suspend fun getCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double
    ): Result<WeatherResponse> {
        return try {
            val response = weatherApiService.getCurrentWeatherByCoordinates(
                latitude = latitude,
                longitude = longitude,
                apiKey = apiKey,
                units = "metric"
            )
            // Check if response indicates an error
            if (response.cod != null && response.cod != 200) {
                val errorMessage = response.message ?: "Unknown API error"
                Result.failure(Exception("API Error: $errorMessage"))
            } else {
                Result.success(response)
            }
        } catch (e: HttpException) {
            val errorMessage = when (e.code()) {
                401 -> "Invalid API key. Please check your OpenWeatherMap API key."
                404 -> "Location not found."
                429 -> "Too many requests. Please try again later."
                500, 502, 503, 504 -> "Weather service is temporarily unavailable. Please try again later."
                else -> "Network error: ${e.message}"
            }
            Result.failure(Exception(errorMessage))
        } catch (e: IOException) {
            Result.failure(Exception("Network connection error. Please check your internet connection."))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to load weather: ${e.message}"))
        }
    }
}

