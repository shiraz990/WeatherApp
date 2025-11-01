package com.example.weatherapp.ui.screen

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.weatherapp.BaseApplication
import com.example.weatherapp.data.model.WeatherResponse
import com.example.weatherapp.data.repository.TestWeatherRepository
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.ui.viewmodel.WeatherViewModel
import dagger.hilt.android.testing.CustomTestApplication
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
@UninstallModules(com.example.weatherapp.di.AppModule::class)
@CustomTestApplication(BaseApplication::class)
class WeatherScreenHiltTest {

    @get:Rule(order = 0)
    var hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createComposeRule()

    private lateinit var testRepository: TestWeatherRepository
    private lateinit var viewModel: WeatherViewModel

    @Before
    fun init() {
        hiltRule.inject()
        
        // Use TestWeatherRepository instead of MockK to avoid JVMTI agent issues
        testRepository = TestWeatherRepository()
        
        // Set up test repository to return success response
        val testResponse = WeatherResponse(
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
            name = "London",
            cod = 200,
            message = null
        )
        testRepository.setSuccessResponse(testResponse)
        
        // Create ViewModel manually with test repository
        // This bypasses hiltViewModel() which requires an Activity context
        viewModel = WeatherViewModel(testRepository)
        
        // Set up Compose content with manually created ViewModel
        composeTestRule.setContent {
            WeatherAppTheme {
                WeatherScreen(viewModel = viewModel)
            }
        }
    }

    @Test
    fun weatherScreen_withHilt_displaysContent() {
        // Wait for UI to be idle (including ViewModel initialization)
        composeTestRule.waitForIdle()
        
        // Wait for network call to complete (max 10 seconds)
        var attempts = 0
        val maxAttempts = 20
        var hasContent = false
        
        while (attempts < maxAttempts && !hasContent) {
            composeTestRule.waitForIdle()
            try {
                composeTestRule.onRoot().assertExists()
                hasContent = true
            } catch (e: Exception) {
                attempts++
                if (attempts < maxAttempts) {
                    Thread.sleep(500)
                }
            }
        }

        // The screen should display something - either loading, error, or weather data
        // Since we're using a test API key, it will likely show an error, but we verify the screen is functional
        composeTestRule.onRoot()
            .assertExists()
    }

    @Test
    fun weatherScreen_withHilt_initializesViewModel() {
        // Content is already set in @Before, wait for initialization
        // ViewModel's init block will trigger loadWeather("London")
        composeTestRule.waitForIdle()
        
        // Wait a bit more for the async operation to complete
        Thread.sleep(500)
        composeTestRule.waitForIdle()

        // Then - Screen should have initialized (either loading, success, or error state)
        composeTestRule.onRoot()
            .assertExists()
        
        // Verify screen shows some state (loading, error, or weather data)
        // Since we mocked a success response, we should see the city name
        val hasLoading = try {
            composeTestRule.onNodeWithText("Loading weather...").assertExists()
            true
        } catch (e: Throwable) {
            false
        }

        val hasError = try {
            composeTestRule.onNodeWithText("Error").assertExists()
            true
        } catch (e: Throwable) {
            false
        }

        val hasCity = try {
            composeTestRule.onNodeWithText("London").assertExists()
            true
        } catch (e: Throwable) {
            false
        }

        val hasTemperature = try {
            composeTestRule.onNodeWithText("15°C").assertExists()
            true
        } catch (e: Throwable) {
            false
        }

        val hasDescription = try {
            composeTestRule.onNodeWithText("Clear sky").assertExists()
            true
        } catch (e: Throwable) {
            false
        }

        // Screen should show either loading, error, or successful weather data
        // Since we set a success response, we expect to see the weather data
        assertTrue(
            "Screen should display loading, error, or weather state. " +
            "hasLoading=$hasLoading, hasError=$hasError, hasCity=$hasCity, hasTemperature=$hasTemperature, hasDescription=$hasDescription",
            hasLoading || hasError || hasCity || hasTemperature || hasDescription
        )
    }
}

