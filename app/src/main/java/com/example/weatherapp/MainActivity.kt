package com.example.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import com.example.weatherapp.ui.screen.WeatherScreen
import com.example.weatherapp.ui.theme.WeatherAppTheme

/**
 * Main Activity for the Weather App.
 * 
 * This activity serves as the entry point of the application and hosts
 * the Jetpack Compose UI. It's annotated with @AndroidEntryPoint for Hilt
 * dependency injection support.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /**
     * Initializes the activity and sets up the Compose UI.
     * 
     * Enables edge-to-edge display and sets the [WeatherScreen] as the main content.
     * 
     * @param savedInstanceState Previously saved instance state, may be null
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WeatherAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) {
                    WeatherScreen()
                }
            }
        }
    }
}