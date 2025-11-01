package com.example.weatherapp.data.repository

import com.example.weatherapp.data.model.*
import com.example.weatherapp.data.remote.WeatherApiService
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class WeatherRepositoryTest {

    private lateinit var weatherApiService: WeatherApiService
    private lateinit var repository: WeatherRepository
    private val testApiKey = "d6f87436ceb36cabade7a634f2854e1e"

    @BeforeEach
    fun setup() {
        weatherApiService = mockk()
        repository = WeatherRepository(weatherApiService, testApiKey)
    }

    @Test
    @DisplayName("getCurrentWeather should return success when API call succeeds")
    fun `getCurrentWeather success returns success result`() = runTest {
        // Given
        val cityName = "London"
        val mockResponse = createMockWeatherResponse(
            name = cityName,
            temperature = 15.5,
            description = "clear sky"
        )

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(cityName, result.getOrNull()?.name)
        assertEquals(15.5, result.getOrNull()?.main?.temperature)
        coVerify(exactly = 1) {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        }
    }

    @Test
    @DisplayName("getCurrentWeather should return failure when API returns error code")
    fun `getCurrentWeather with error cod returns failure`() = runTest {
        // Given
        val cityName = "InvalidCity"
        val mockResponse = createMockErrorResponse(cod = 404, message = "city not found")

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("API Error") == true)
    }

    @Test
    @DisplayName("getCurrentWeather should handle HttpException 401")
    fun `getCurrentWeather handles 401 error`() = runTest {
        // Given
        val cityName = "London"
        val httpException = HttpException(
            Response.error<Any>(401, "Unauthorized".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "Invalid API key. Please check your OpenWeatherMap API key.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeather should handle HttpException 404")
    fun `getCurrentWeather handles 404 error`() = runTest {
        // Given
        val cityName = "NonExistentCity"
        val httpException = HttpException(
            Response.error<Any>(404, "Not Found".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "City not found. Please check the city name.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeather should handle HttpException 429")
    fun `getCurrentWeather handles 429 error`() = runTest {
        // Given
        val cityName = "London"
        val httpException = HttpException(
            Response.error<Any>(429, "Too Many Requests".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "Too many requests. Please try again later.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeather should handle IOException")
    fun `getCurrentWeather handles IOException`() = runTest {
        // Given
        val cityName = "London"
        val ioException = IOException("Network error")

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } throws ioException

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertTrue(
            result.exceptionOrNull()?.message?.contains("Network connection error") == true
        )
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should return success when API call succeeds")
    fun `getCurrentWeatherByCoordinates success returns success result`() = runTest {
        // Given
        val latitude = 51.5074
        val longitude = -0.1278
        val mockResponse = createMockWeatherResponse(
            name = "London",
            temperature = 18.0,
            description = "partly cloudy"
        )

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isSuccess)
        assertEquals("London", result.getOrNull()?.name)
        assertEquals(18.0, result.getOrNull()?.main?.temperature)
        coVerify(exactly = 1) {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        }
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should handle HttpException 401")
    fun `getCurrentWeatherByCoordinates handles 401 error`() = runTest {
        // Given
        val latitude = 51.5074
        val longitude = -0.1278
        val httpException = HttpException(
            Response.error<Any>(401, "Unauthorized".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "Invalid API key. Please check your OpenWeatherMap API key.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should handle IOException")
    fun `getCurrentWeatherByCoordinates handles IOException`() = runTest {
        // Given
        val latitude = 51.5074
        val longitude = -0.1278
        val ioException = IOException("Network error")

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } throws ioException

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isFailure)
        assertTrue(
            result.exceptionOrNull()?.message?.contains("Network connection error") == true
        )
    }

    @Test
    @DisplayName("getCurrentWeather should handle server errors (500, 502, 503, 504)")
    fun `getCurrentWeather handles server errors`() = runTest {
        // Given
        val cityName = "London"
        val serverErrors = listOf(500, 502, 503, 504)

        serverErrors.forEach { errorCode ->
            val httpException = HttpException(
                Response.error<Any>(errorCode, "Server Error".toResponseBody())
            )

            coEvery {
                weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
            } throws httpException

            // When
            val result = repository.getCurrentWeather(cityName)

            // Then
            assertTrue(result.isFailure)
            assertEquals(
                "Weather service is temporarily unavailable. Please try again later.",
                result.exceptionOrNull()?.message
            )
        }
    }

    @Test
    @DisplayName("getCurrentWeather should handle unexpected HTTP status codes")
    fun `getCurrentWeather handles unexpected HTTP codes`() = runTest {
        // Given
        val cityName = "London"
        val unexpectedCodes = listOf(400, 403, 408, 418)

        unexpectedCodes.forEach { errorCode ->
            val httpException = HttpException(
                Response.error<Any>(errorCode, "Error".toResponseBody())
            )

            coEvery {
                weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
            } throws httpException

            // When
            val result = repository.getCurrentWeather(cityName)

            // Then
            assertTrue(result.isFailure)
            assertNotNull(result.exceptionOrNull()?.message)
        }
    }

    @Test
    @DisplayName("getCurrentWeather should handle generic Exception")
    fun `getCurrentWeather handles generic exception`() = runTest {
        // Given
        val cityName = "London"
        val exception = Exception("Unexpected error occurred")

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } throws exception

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isFailure)
        assertTrue(
            result.exceptionOrNull()?.message?.contains("Failed to load weather") == true
        )
    }

    @Test
    @DisplayName("getCurrentWeather should handle API response with cod 200 but null message")
    fun `getCurrentWeather handles success with cod 200`() = runTest {
        // Given
        val cityName = "London"
        val mockResponse = createMockWeatherResponse(cityName, 20.0, "sunny")

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(200, result.getOrNull()?.cod)
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should handle HttpException 404")
    fun `getCurrentWeatherByCoordinates handles 404 error`() = runTest {
        // Given
        val latitude = 999.0
        val longitude = 999.0
        val httpException = HttpException(
            Response.error<Any>(404, "Not Found".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "Location not found.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should handle server errors")
    fun `getCurrentWeatherByCoordinates handles server errors`() = runTest {
        // Given
        val latitude = 51.5074
        val longitude = -0.1278
        val httpException = HttpException(
            Response.error<Any>(500, "Server Error".toResponseBody())
        )

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } throws httpException

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isFailure)
        assertEquals(
            "Weather service is temporarily unavailable. Please try again later.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    @DisplayName("getCurrentWeatherByCoordinates should handle generic Exception")
    fun `getCurrentWeatherByCoordinates handles generic exception`() = runTest {
        // Given
        val latitude = 51.5074
        val longitude = -0.1278
        val exception = RuntimeException("Unexpected runtime error")

        coEvery {
            weatherApiService.getCurrentWeatherByCoordinates(latitude, longitude, testApiKey, "metric")
        } throws exception

        // When
        val result = repository.getCurrentWeatherByCoordinates(latitude, longitude)

        // Then
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull()?.message)
    }

    @Test
    @DisplayName("getCurrentWeather should handle response with null cod")
    fun `getCurrentWeather handles response with null cod`() = runTest {
        // Given
        val cityName = "London"
        val mockResponse = createMockWeatherResponse(cityName, 15.0, "clear").copy(cod = null)

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isSuccess)
    }

    @Test
    @DisplayName("getCurrentWeather should handle response with error message but cod null")
    fun `getCurrentWeather handles response with error message but null cod`() = runTest {
        // Given
        val cityName = "InvalidCity"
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
            cod = null,
            message = "Error message"
        )

        coEvery {
            weatherApiService.getCurrentWeather(cityName, testApiKey, "metric")
        } returns mockResponse

        // When
        val result = repository.getCurrentWeather(cityName)

        // Then
        assertTrue(result.isSuccess) // null cod means success
    }

    // Helper functions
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

    private fun createMockErrorResponse(cod: Int, message: String): WeatherResponse {
        return WeatherResponse(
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
            cod = cod,
            message = message
        )
    }
}

