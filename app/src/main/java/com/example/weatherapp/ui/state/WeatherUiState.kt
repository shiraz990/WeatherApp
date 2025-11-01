package com.example.weatherapp.ui.state

/**
 * Represents the UI state for the weather screen.
 * 
 * This data class holds all the information needed to render the weather UI,
 * including loading states, weather data, and error messages.
 * 
 * @property cityName The name of the city for which weather is displayed
 * @property temperature The current temperature as a formatted string (e.g., "22°C")
 * @property description The weather description (e.g., "Clear sky", "Partly cloudy")
 * @property isLoading Whether a weather data request is currently in progress
 * @property errorMessage Error message to display if the request failed, null if no error
 */
data class WeatherUiState(
    val cityName: String? = null,
    val temperature: String? = null,
    val description: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /**
     * Indicates whether there is currently an error state.
     * 
     * @return true if [errorMessage] is not null, false otherwise
     */
    val hasError: Boolean
        get() = errorMessage != null
    
    /**
     * Indicates whether valid weather data is available.
     * 
     * @return true if city name and temperature are present, not loading, and no error
     */
    val hasData: Boolean
        get() = cityName != null && temperature != null && !isLoading && !hasError
}

