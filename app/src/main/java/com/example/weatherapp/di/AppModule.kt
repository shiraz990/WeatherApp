package com.example.weatherapp.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/**
 * Hilt module providing application-wide dependencies.
 * 
 * This module provides dependencies that are needed across the entire application,
 * such as the OpenWeatherMap API key.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    /**
     * Provides the OpenWeatherMap API key.
     * 
     * In production, this should be stored securely using:
     * - BuildConfig variables
     * - Properties file (not committed to version control)
     * - Secure storage solutions
     * 
     * @return The OpenWeatherMap API key as a String
     */
    @Provides
    @Singleton
    @Named("WeatherApiKey")
    fun provideWeatherApiKey(): String {
        // TODO: Replace with your OpenWeatherMap API key
        // You can also use BuildConfig or a properties file for production
        return "d6f87436ceb36cabade7a634f2854e1e".trim()
    }
}

