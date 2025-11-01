package com.example.weatherapp.data.remote

import com.example.weatherapp.data.model.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service interface for OpenWeatherMap API.
 * 
 * Defines the API endpoints for fetching weather data.
 * All methods are suspend functions that return [WeatherResponse].
 */
interface WeatherApiService {
    /**
     * Fetches current weather data by city name.
     * 
     * @param cityName The name of the city
     * @param apiKey OpenWeatherMap API key
     * @param units Measurement units (e.g., "metric", "imperial")
     * @return [WeatherResponse] containing weather data
     */
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String
    ): WeatherResponse
    
    /**
     * Fetches current weather data by geographic coordinates.
     * 
     * @param latitude The latitude coordinate
     * @param longitude The longitude coordinate
     * @param apiKey OpenWeatherMap API key
     * @param units Measurement units (e.g., "metric", "imperial")
     * @return [WeatherResponse] containing weather data
     */
    @GET("weather")
    suspend fun getCurrentWeatherByCoordinates(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("appid") apiKey: String,
        @Query("units") units: String
    ): WeatherResponse
}

