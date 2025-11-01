package com.example.weatherapp.di

import com.example.weatherapp.data.remote.WeatherApiService
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module providing network-related dependencies.
 * 
 * This module configures Retrofit, OkHttp, and Gson for API communication.
 * All dependencies are singletons to ensure a single instance across the app.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    
    private const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
    
    /**
     * Provides a Gson instance for JSON parsing.
     * 
     * Configured with lenient parsing to handle various JSON formats.
     * 
     * @return Configured [Gson] instance
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }
    
    /**
     * Provides HTTP logging interceptor for debugging API requests.
     * 
     * Logs request and response body, headers, and other HTTP details.
     * Should be disabled or reduced in production builds.
     * 
     * @return Configured [HttpLoggingInterceptor] with BODY level logging
     */
    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
    
    /**
     * Provides OkHttpClient with configured timeouts and interceptors.
     * 
     * Includes HTTP logging interceptor and sets timeouts for:
     * - Connection: 30 seconds
     * - Read: 30 seconds
     * - Write: 30 seconds
     * 
     * @param loggingInterceptor HTTP logging interceptor for request/response logging
     * @return Configured [OkHttpClient] instance
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    /**
     * Provides Retrofit instance configured for OpenWeatherMap API.
     * 
     * @param okHttpClient The OkHttpClient instance for network requests
     * @param gson The Gson instance for JSON conversion
     * @return Configured [Retrofit] instance with base URL and converter factory
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
    
    /**
     * Provides the WeatherApiService implementation.
     * 
     * Creates a Retrofit service implementation for the [WeatherApiService] interface.
     * 
     * @param retrofit The Retrofit instance used to create the service
     * @return Implementation of [WeatherApiService]
     */
    @Provides
    @Singleton
    fun provideWeatherApiService(retrofit: Retrofit): WeatherApiService {
        return retrofit.create(WeatherApiService::class.java)
    }
}

