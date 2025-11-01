package com.example.weatherapp.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.ui.viewmodel.WeatherViewModel

/**
 * Main weather screen composable that displays current weather information.
 * 
 * This composable:
 * - Observes the ViewModel's UI state using StateFlow
 * - Displays loading, error, or weather data states
 * - Automatically injects the ViewModel using Hilt
 * 
 * @param viewModel The [WeatherViewModel] instance, injected via Hilt by default
 */
@Composable
fun WeatherScreen(
    viewModel: WeatherViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    WeatherScreenContent(
        cityName = uiState.cityName,
        temperature = uiState.temperature,
        description = uiState.description,
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage
    )
}

@Composable
internal fun WeatherScreenContent(
    cityName: String?,
    temperature: String?,
    description: String?,
    isLoading: Boolean,
    errorMessage: String?
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> LoadingState()
                errorMessage != null -> ErrorState(errorMessage)
                else -> WeatherContent(
                    cityName = cityName ?: "Unknown",
                    temperature = temperature ?: "--°C",
                    description = description ?: "No description available"
                )
            }
        }
    }
}

@Composable
private fun LoadingState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(64.dp),
            strokeWidth = 4.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Loading weather...",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun ErrorState(errorMessage: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Error",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun WeatherContent(
    cityName: String,
    temperature: String,
    description: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        // City Name
        Text(
            text = cityName,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Temperature
        Text(
            text = temperature,
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Description
        Text(
            text = description,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
            textAlign = TextAlign.Center
        )
    }
}

@Preview(
    name = "Loading State",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun WeatherScreenLoadingPreview() {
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

@Preview(
    name = "Weather Content",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun WeatherScreenContentPreview() {
    WeatherAppTheme {
        WeatherScreenContent(
            cityName = "New York",
            temperature = "22°C",
            description = "Partly cloudy",
            isLoading = false,
            errorMessage = null
        )
    }
}

@Preview(
    name = "Weather Content Dark",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun WeatherScreenContentDarkPreview() {
    WeatherAppTheme(darkTheme = true) {
        WeatherScreenContent(
            cityName = "London",
            temperature = "18°C",
            description = "Sunny",
            isLoading = false,
            errorMessage = null
        )
    }
}

@Preview(
    name = "Error State",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun WeatherScreenErrorPreview() {
    WeatherAppTheme {
        WeatherScreenContent(
            cityName = null,
            temperature = null,
            description = null,
            isLoading = false,
            errorMessage = "Unable to fetch weather data. Please check your connection."
        )
    }
}

