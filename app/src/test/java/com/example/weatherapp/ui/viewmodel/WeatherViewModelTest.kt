package com.example.weatherapp.ui.viewmodel

import com.example.weatherapp.data.model.*
import com.example.weatherapp.data.repository.WeatherRepository
import com.example.weatherapp.ui.state.WeatherUiState
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherViewModelTest {

    private lateinit var repository: WeatherRepository
    private lateinit var viewModel: WeatherViewModel
    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    private fun createViewModel(): WeatherViewModel {
        // Mock the initial call in init block
        coEvery {
            repository.getCurrentWeather("London")
        } returns Result.success(createMockWeatherResponse("London", 15.0, "clear"))
        return WeatherViewModel(repository)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("loadWeather should update state to loading then success with data")
    fun `loadWeather success updates state correctly`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle() // Complete init block
        
        val cityName = "New York"
        val mockResponse = createMockWeatherResponse(
            name = cityName,
            temperature = 15.5,
            description = "clear sky"
        )

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(cityName, state.cityName)
        assertEquals("16°C", state.temperature)
        assertEquals("Clear sky", state.description)
        assertTrue(state.hasData)
        assertFalse(state.hasError)

        coVerify(exactly = 1) {
            repository.getCurrentWeather(cityName)
        }
    }

    @Test
    @DisplayName("loadWeather should update state to loading then error on failure")
    fun `loadWeather failure updates error state correctly`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "InvalidCity"
        val errorMessage = "City not found"
        val exception = Exception(errorMessage)

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.failure(exception)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(errorMessage, state.errorMessage)
        assertNull(state.cityName)
        assertNull(state.temperature)
        assertNull(state.description)
        assertTrue(state.hasError)
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("loadWeather should not call repository when cityName is blank")
    fun `loadWeather with blank cityName does nothing`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val blankCityName = "   "

        // When
        viewModel.loadWeather(blankCityName)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 0) {
            repository.getCurrentWeather(any())
        }
    }

    @Test
    @DisplayName("loadWeather should not call repository when cityName is empty")
    fun `loadWeather with empty cityName does nothing`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val emptyCityName = ""

        // When
        viewModel.loadWeather(emptyCityName)
        advanceUntilIdle()

        // Then
        coVerify(exactly = 0) {
            repository.getCurrentWeather(any())
        }
    }

    @Test
    @DisplayName("loadWeather should set isLoading to true during loading")
    fun `loadWeather sets loading state during API call`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Paris"
        val mockResponse = createMockWeatherResponse(
            name = cityName,
            temperature = 20.0,
            description = "sunny"
        )

        coEvery {
            repository.getCurrentWeather(cityName)
        } coAnswers {
            // Check loading state during call
            val loadingState = viewModel.uiState.value
            assertTrue(loadingState.isLoading)
            Result.success(mockResponse)
        }

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then - Final state should not be loading
        val finalState = viewModel.uiState.value
        assertFalse(finalState.isLoading)
    }

    @Test
    @DisplayName("loadWeatherByCoordinates should update state correctly on success")
    fun `loadWeatherByCoordinates success updates state correctly`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val latitude = 51.5074
        val longitude = -0.1278
        val cityName = "London"
        val mockResponse = createMockWeatherResponse(
            name = cityName,
            temperature = 18.5,
            description = "partly cloudy"
        )

        coEvery {
            repository.getCurrentWeatherByCoordinates(latitude, longitude)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeatherByCoordinates(latitude, longitude)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)
        assertEquals(cityName, state.cityName)
        assertEquals("19°C", state.temperature)
        assertEquals("Partly cloudy", state.description)
        assertTrue(state.hasData)

        coVerify(exactly = 1) {
            repository.getCurrentWeatherByCoordinates(latitude, longitude)
        }
    }

    @Test
    @DisplayName("loadWeatherByCoordinates should handle failure correctly")
    fun `loadWeatherByCoordinates failure updates error state`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val latitude = 51.5074
        val longitude = -0.1278
        val errorMessage = "Network error"
        val exception = Exception(errorMessage)

        coEvery {
            repository.getCurrentWeatherByCoordinates(latitude, longitude)
        } returns Result.failure(exception)

        // When
        viewModel.loadWeatherByCoordinates(latitude, longitude)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(errorMessage, state.errorMessage)
        assertTrue(state.hasError)
        assertFalse(state.hasData)
    }

    @Test
    @DisplayName("clearError should remove error message from state")
    fun `clearError removes error message`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Paris"
        val errorMessage = "Some error"
        val exception = Exception(errorMessage)

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.failure(exception)

        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Verify error state
        var state = viewModel.uiState.value
        assertEquals(errorMessage, state.errorMessage)
        assertTrue(state.hasError)

        // When
        viewModel.clearError()
        advanceUntilIdle()

        // Then
        state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertFalse(state.hasError)
    }

    @Test
    @DisplayName("loadWeather should handle null values in response gracefully")
    fun `loadWeather handles null values in response`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Unknown"
        val mockResponse = WeatherResponse(
            coordinates = null,
            weather = null,
            base = null,
            main = null,
            visibility = null,
            wind = null,
            clouds = null,
            dateTime = null,
            sys = null,
            timezone = null,
            id = null,
            name = null,
            cod = 200,
            message = null
        )

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(cityName, state.cityName) // Falls back to input cityName
        assertNull(state.temperature)
        assertNull(state.description)
    }

    @Test
    @DisplayName("loadWeather should capitalize description correctly")
    fun `loadWeather capitalizes description correctly`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Berlin"
        val mockResponse = createMockWeatherResponse(
            name = cityName,
            temperature = 15.0,
            description = "light rain"
        )

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals("Light rain", state.description)
    }

    @Test
    @DisplayName("loadWeather should round temperature correctly")
    fun `loadWeather rounds temperature correctly`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Tokyo"
        val testCases = listOf(
            15.4 to "15°C",
            15.5 to "16°C",
            15.6 to "16°C",
            20.0 to "20°C",
            -5.3 to "-5°C"
        )

        testCases.forEach { (temp, expected) ->
            val mockResponse = createMockWeatherResponse(
                name = cityName,
                temperature = temp,
                description = "clear"
            )

            coEvery {
                repository.getCurrentWeather(cityName)
            } returns Result.success(mockResponse)

            // When
            viewModel.loadWeather(cityName)
            advanceUntilIdle()

            // Then
            val state = viewModel.uiState.value
            assertEquals(expected, state.temperature, "Temperature $temp should round to $expected")
        }
    }

    @Test
    @DisplayName("loadWeather should handle empty response name")
    fun `loadWeather handles empty response name`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "TestCity"
        val mockResponse = createMockWeatherResponse("", 20.0, "clear")

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then - Should fallback to input cityName
        val state = viewModel.uiState.value
        assertEquals(cityName, state.cityName)
    }

    @Test
    @DisplayName("loadWeather should handle null temperature")
    fun `loadWeather handles null temperature`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "TestCity"
        val mockResponse = createMockWeatherResponse(cityName, 20.0, "clear")
            .copy(main = Main(
                temperature = null,
                feelsLike = null,
                tempMin = null,
                tempMax = null,
                pressure = null,
                humidity = null
            ))

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNull(state.temperature)
    }

    @Test
    @DisplayName("loadWeather should handle empty weather list")
    fun `loadWeather handles empty weather list`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "TestCity"
        val mockResponse = createMockWeatherResponse(cityName, 20.0, "clear")
            .copy(weather = emptyList())

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNull(state.description)
        assertEquals(cityName, state.cityName)
    }

    @Test
    @DisplayName("loadWeather should handle exception with null message")
    fun `loadWeather handles exception with null message`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "TestCity"
        val exception = Exception(null as String?)

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.failure(exception)

        // When
        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertEquals("Failed to load weather data", state.errorMessage)
    }

    @Test
    @DisplayName("loadWeatherByCoordinates should handle null name in response")
    fun `loadWeatherByCoordinates handles null name`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val latitude = 51.5074
        val longitude = -0.1278
        val mockResponse = createMockWeatherResponse("", 18.0, "clear").copy(name = null)

        coEvery {
            repository.getCurrentWeatherByCoordinates(latitude, longitude)
        } returns Result.success(mockResponse)

        // When
        viewModel.loadWeatherByCoordinates(latitude, longitude)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertNull(state.cityName)
    }

    @Test
    @DisplayName("clearError should not affect other state properties")
    fun `clearError does not affect other state`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName = "Paris"
        val mockResponse = createMockWeatherResponse(cityName, 22.0, "sunny")

        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.success(mockResponse)

        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        // Set error
        val errorMessage = "Test error"
        coEvery {
            repository.getCurrentWeather(cityName)
        } returns Result.failure(Exception(errorMessage))

        viewModel.loadWeather(cityName)
        advanceUntilIdle()

        var state = viewModel.uiState.value
        assertEquals(errorMessage, state.errorMessage)
        assertEquals(cityName, state.cityName) // Previous data should remain

        // When
        viewModel.clearError()
        advanceUntilIdle()

        // Then
        state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertEquals(cityName, state.cityName) // Other data should remain
        assertNotNull(state.temperature)
    }

    @Test
    @DisplayName("loadWeather should reset error message on new load")
    fun `loadWeather resets error on new load`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()
        val cityName1 = "InvalidCity"
        val errorMessage = "City not found"

        coEvery {
            repository.getCurrentWeather(cityName1)
        } returns Result.failure(Exception(errorMessage))

        viewModel.loadWeather(cityName1)
        advanceUntilIdle()

        var state = viewModel.uiState.value
        assertEquals(errorMessage, state.errorMessage)

        // When - Load successful city
        val cityName2 = "London"
        val mockResponse = createMockWeatherResponse(cityName2, 20.0, "clear")

        coEvery {
            repository.getCurrentWeather(cityName2)
        } returns Result.success(mockResponse)

        viewModel.loadWeather(cityName2)
        advanceUntilIdle()

        // Then
        state = viewModel.uiState.value
        assertNull(state.errorMessage)
        assertEquals(cityName2, state.cityName)
    }

    @Test
    @DisplayName("loadWeather should handle multiple consecutive calls")
    fun `loadWeather handles multiple consecutive calls`() = runTest(testDispatcher) {
        // Given
        viewModel = createViewModel()
        advanceUntilIdle()

        // When - Multiple calls
        val cities = listOf("London", "Paris", "Tokyo")
        cities.forEachIndexed { index, city ->
            val mockResponse = createMockWeatherResponse(city, 20.0 + index, "clear")

            coEvery {
                repository.getCurrentWeather(city)
            } returns Result.success(mockResponse)

            viewModel.loadWeather(city)
            advanceUntilIdle()

            // Then
            val state = viewModel.uiState.value
            assertEquals(city, state.cityName)
            assertFalse(state.isLoading)
        }
    }

    // Helper function
    private fun createMockWeatherResponse(
        name: String,
        temperature: Double,
        description: String
    ): WeatherResponse {
        return WeatherResponse(
            coordinates = Coordinates(longitude = -0.1278, latitude = 51.5074),
            weather = listOf(
                Weather(
                    id = 800,
                    main = "Clear",
                    description = description,
                    icon = "01d"
                )
            ),
            base = "stations",
            main = Main(
                temperature = temperature,
                feelsLike = temperature + 2,
                tempMin = temperature - 2,
                tempMax = temperature + 5,
                pressure = 1013,
                humidity = 65
            ),
            visibility = 10000,
            wind = Wind(speed = 5.5, degrees = 180, gust = null),
            clouds = Clouds(all = 0),
            dateTime = 1640000000L,
            sys = System(
                type = 1,
                id = 1414,
                country = "GB",
                sunrise = 1640000000L,
                sunset = 1640000000L
            ),
            timezone = 0,
            id = 2643743,
            name = name,
            cod = 200,
            message = null
        )
    }
}

