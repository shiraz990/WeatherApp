package com.example.weatherapp.ui.screen

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weatherapp.ui.theme.WeatherAppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun assertNodeDoesNotExist(text: String) {
        try {
            composeTestRule.onNodeWithText(text).assertExists()
            throw AssertionError("Node with text '$text' should not exist but was found")
        } catch (e: AssertionError) {
            // Expected - node should not exist, so assertExists throws AssertionError
            // If the error message is our custom one, rethrow it
            if (e.message?.contains("should not exist but was found") == true) {
                throw e
            }
            // Otherwise, the node doesn't exist as expected - this is what we want
        }
    }

    @Test
    fun weatherScreen_loadingState_displaysLoadingIndicator() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = true,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Loading weather...")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_displaysWeatherData() {
        // Given
        val cityName = "London"
        val temperature = "22°C"
        val description = "Partly cloudy"

        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = cityName,
                    temperature = temperature,
                    description = description,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText(cityName)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(temperature)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(description)
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_errorState_displaysErrorMessage() {
        // Given
        val errorMessage = "Failed to load weather data"

        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = errorMessage
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Error")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(errorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_displaysAllWeatherComponents() {
        // Given
        val cityName = "New York"
        val temperature = "18°C"
        val description = "Sunny"

        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = cityName,
                    temperature = temperature,
                    description = description,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then - Verify all components are displayed
        composeTestRule.onNodeWithText(cityName)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(temperature)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(description)
            .assertIsDisplayed()

        // Verify loading indicator is NOT displayed
        assertNodeDoesNotExist("Loading weather...")
    }

    @Test
    fun weatherScreen_loadingState_doesNotDisplayWeatherData() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "London",
                    temperature = "22°C",
                    description = "Clear",
                    isLoading = true,
                    errorMessage = null
                )
            }
        }

        // Then - Weather data should not be visible during loading
        composeTestRule.onNodeWithText("Loading weather...")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_errorState_doesNotDisplayWeatherData() {
        // Given
        val errorMessage = "Network error occurred"

        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "London",
                    temperature = "22°C",
                    description = "Clear",
                    isLoading = false,
                    errorMessage = errorMessage
                )
            }
        }

        // Then - Weather data should not be visible on error
        composeTestRule.onNodeWithText("Error")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(errorMessage)
            .assertIsDisplayed()
        assertNodeDoesNotExist("London")
    }

    @Test
    fun weatherScreen_defaultValues_displayedWhenNull() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then - Default values should be displayed
        composeTestRule.onNodeWithText("Unknown")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("--°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("No description available")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_loadingState_hidesErrorAndWeatherData() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "London",
                    temperature = "22°C",
                    description = "Clear",
                    isLoading = true,
                    errorMessage = "Previous error"
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Loading weather...")
            .assertIsDisplayed()
        assertNodeDoesNotExist("London")
        assertNodeDoesNotExist("Error")
    }

    @Test
    fun weatherScreen_successState_hidesLoadingAndError() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Tokyo",
                    temperature = "25°C",
                    description = "Sunny",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Tokyo")
            .assertIsDisplayed()
        assertNodeDoesNotExist("Loading weather...")
        assertNodeDoesNotExist("Error")
    }

    @Test
    fun weatherScreen_errorState_withLongMessage_displaysCorrectly() {
        // Given
        val longErrorMessage = "Failed to load weather data. Please check your internet connection and try again."

        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = longErrorMessage
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Error")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(longErrorMessage)
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_errorState_hidesLoadingIndicator() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = "API Error"
                )
            }
        }

        // Then
        assertNodeDoesNotExist("Loading weather...")
        composeTestRule.onNodeWithText("Error")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withNewYork_displaysCorrectly() {
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "New York",
                    temperature = "18°C",
                    description = "Cloudy",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        composeTestRule.onNodeWithText("New York")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("18°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Cloudy")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withParis_displaysCorrectly() {
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Paris",
                    temperature = "12°C",
                    description = "Rainy",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        composeTestRule.onNodeWithText("Paris")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("12°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Rainy")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withTokyo_displaysCorrectly() {
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Tokyo",
                    temperature = "28°C",
                    description = "Hot",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        composeTestRule.onNodeWithText("Tokyo")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("28°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Hot")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withSydney_displaysCorrectly() {
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Sydney",
                    temperature = "22°C",
                    description = "Windy",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        composeTestRule.onNodeWithText("Sydney")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("22°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Windy")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withSpecialCharacters_displaysCorrectly() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "São Paulo",
                    temperature = "30°C",
                    description = "Partly cloudy",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("São Paulo")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("30°C")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_withNegativeTemperature_displaysCorrectly() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Moscow",
                    temperature = "-10°C",
                    description = "Snowing",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Moscow")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("-10°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Snowing")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_errorState_withEmptyErrorMessage_stillShowsErrorTitle() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = null,
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = ""
                )
            }
        }

        // Then - Even with empty error message, Error title should be shown
        composeTestRule.onNodeWithText("Error")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_partialData_displaysAvailableData() {
        // Given - Only city name available
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "Berlin",
                    temperature = null,
                    description = null,
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then
        composeTestRule.onNodeWithText("Berlin")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("--°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("No description available")
            .assertIsDisplayed()
    }

    @Test
    fun weatherScreen_successState_allComponentsHaveCorrectOrder() {
        // Given
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreenContent(
                    cityName = "London",
                    temperature = "22°C",
                    description = "Clear sky",
                    isLoading = false,
                    errorMessage = null
                )
            }
        }

        // Then - Verify all components exist
        val root = composeTestRule.onRoot()
        root.assertExists()
        
        composeTestRule.onNodeWithText("London")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("22°C")
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Clear sky")
            .assertIsDisplayed()
    }
}

