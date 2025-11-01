package com.example.weatherapp.ui.state

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

class WeatherUiStateTest {

    @Test
    @DisplayName("WeatherUiState hasError should return true when errorMessage is not null")
    fun `hasError returns true when errorMessage exists`() {
        // Given
        val state = WeatherUiState(errorMessage = "Test error")

        // Then
        assertTrue(state.hasError)
    }

    @Test
    @DisplayName("WeatherUiState hasError should return false when errorMessage is null")
    fun `hasError returns false when errorMessage is null`() {
        // Given
        val state = WeatherUiState(errorMessage = null)

        // Then
        assertFalse(state.hasError)
    }

    @Test
    @DisplayName("WeatherUiState hasData should return true when all data is present")
    fun `hasData returns true when all data present`() {
        // Given
        val state = WeatherUiState(
            cityName = "London",
            temperature = "22°C",
            description = "Clear",
            isLoading = false,
            errorMessage = null
        )

        // Then
        assertTrue(state.hasData)
    }

    @Test
    @DisplayName("WeatherUiState hasData should return false when isLoading is true")
    fun `hasData returns false when loading`() {
        // Given
        val state = WeatherUiState(
            cityName = "London",
            temperature = "22°C",
            description = "Clear",
            isLoading = true,
            errorMessage = null
        )

        // Then
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("WeatherUiState hasData should return false when hasError is true")
    fun `hasData returns false when has error`() {
        // Given
        val state = WeatherUiState(
            cityName = "London",
            temperature = "22°C",
            description = "Clear",
            isLoading = false,
            errorMessage = "Error occurred"
        )

        // Then
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("WeatherUiState hasData should return false when cityName is null")
    fun `hasData returns false when cityName is null`() {
        // Given
        val state = WeatherUiState(
            cityName = null,
            temperature = "22°C",
            description = "Clear",
            isLoading = false,
            errorMessage = null
        )

        // Then
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("WeatherUiState hasData should return false when temperature is null")
    fun `hasData returns false when temperature is null`() {
        // Given
        val state = WeatherUiState(
            cityName = "London",
            temperature = null,
            description = "Clear",
            isLoading = false,
            errorMessage = null
        )

        // Then
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("WeatherUiState default values should be correct")
    fun `default values are correct`() {
        // Given
        val state = WeatherUiState()

        // Then
        assertNull(state.cityName)
        assertNull(state.temperature)
        assertNull(state.description)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertFalse(state.hasError)
        assertFalse(state.hasData)
    }
}

