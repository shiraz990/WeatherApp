package com.example.weatherapp

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

class CustomTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        // Force use of Hilt-generated test application for all instrumented tests
        return super.newApplication(
            cl,
            "com.example.weatherapp.ui.screen.WeatherScreenHiltTest_Application",
            context
        )
    }
}

