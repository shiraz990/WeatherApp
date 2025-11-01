package com.example.weatherapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.state.WeatherUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for managing weather data UI state.
 * 
 * This ViewModel follows the MVVM architecture pattern and uses StateFlow to expose
 * reactive UI state to the Compose UI layer. It handles business logic, state management,
 * and communicates with the WeatherRepository to fetch weather data.
 * 
 * @property weatherRepository Repository for fetching weather data from the API
 */
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WeatherUiState())
    
    /**
     * Exposes the current UI state as a read-only StateFlow.
     * 
     * The UI can observe this flow to reactively update when state changes.
     * State includes loading status, weather data, and error messages.
     * 
     * @return StateFlow containing the current [WeatherUiState]
     */
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        // Load default city on initialization
        loadWeather("London")
    }

    /**
     * Loads weather data for the specified city name.
     * 
     * This function:
     * - Sets loading state to true
     * - Clears any previous error messages
     * - Fetches weather data from the repository
     * - Updates UI state with success or failure results
     * 
     * @param cityName The name of the city to fetch weather for. If blank, the operation is skipped.
     */
    fun loadWeather(cityName: String) {
        if (cityName.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            weatherRepository.getCurrentWeather(cityName)
                .onSuccess { response ->
                    val description = response.weather?.firstOrNull()?.description?.replaceFirstChar { 
                        it.uppercaseChar() 
                    }
                    val temperature = response.main?.temperature?.let { temp ->
                        "${temp.toInt()}°C"
                    }

                    _uiState.update {
                        it.copy(
                            cityName = response.name ?: cityName,
                            temperature = temperature,
                            description = description,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Failed to load weather data"
                        )
                    }
                }
        }
    }

    /**
     * Loads weather data for the specified geographic coordinates.
     * 
     * This function:
     * - Sets loading state to true
     * - Clears any previous error messages
     * - Fetches weather data using latitude and longitude
     * - Updates UI state with success or failure results
     * 
     * @param latitude The latitude coordinate of the location
     * @param longitude The longitude coordinate of the location
     */
    fun loadWeatherByCoordinates(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            weatherRepository.getCurrentWeatherByCoordinates(latitude, longitude)
                .onSuccess { response ->
                    val description = response.weather?.firstOrNull()?.description?.replaceFirstChar { 
                        it.uppercaseChar() 
                    }
                    val temperature = response.main?.temperature?.let { temp ->
                        "${temp.toInt()}°C"
                    }

                    _uiState.update {
                        it.copy(
                            cityName = response.name,
                            temperature = temperature,
                            description = description,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.message ?: "Failed to load weather data"
                        )
                    }
                }
        }
    }

    /**
     * Clears the current error message from the UI state.
     * 
     * This allows users to dismiss error messages and continue using the app.
     * Other state properties remain unchanged.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

