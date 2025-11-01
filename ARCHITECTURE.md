# Weather App Architecture

## Overview

This Weather App follows the **MVVM (Model-View-ViewModel) + Repository** architecture pattern, designed for scalability, testability, and maintainability. The app fetches real-time weather data from the OpenWeatherMap API and displays it using Jetpack Compose.

## Architecture Layers

### 1. Presentation Layer
- **Technology**: Jetpack Compose
- **Components**:
  - `MainActivity`: Entry point, hosts Compose UI
  - `WeatherScreen`: Main UI composable that displays weather information
  - `WeatherViewModel`: Manages UI state and business logic
  - `WeatherUiState`: Data class representing UI state

**Responsibilities**:
- Display weather data to users
- Handle user interactions
- Observe ViewModel state changes reactively using StateFlow
- Manage UI states (loading, success, error)

### 2. Domain/Business Logic Layer
- **Components**:
  - `WeatherViewModel`: Contains business logic and state management
  - `WeatherRepository`: Abstracts data sources and provides data operations

**Responsibilities**:
- Execute business logic
- Transform API responses into UI-friendly data
- Manage application state
- Coordinate between UI and data layers

### 3. Data Layer
- **Technology**: Retrofit, OkHttp, Gson
- **Components**:
  - `WeatherRepository`: Single source of truth for weather data
  - `WeatherApiService`: Retrofit interface for API endpoints
  - `WeatherResponse`: Data models for API responses

**Responsibilities**:
- Fetch data from remote API (OpenWeatherMap)
- Handle network errors and HTTP exceptions
- Parse JSON responses into Kotlin data classes
- Provide error messages in user-friendly format

### 4. Dependency Injection Layer
- **Technology**: Hilt (Dagger)
- **Components**:
  - `AppModule`: Provides application-wide dependencies (API key)
  - `NetworkModule`: Provides network-related dependencies (Retrofit, OkHttp, Gson)

**Responsibilities**:
- Manage dependency injection
- Provide singleton instances
- Simplify testing with mock dependencies

## Data Flow

```
User Interaction
    ↓
WeatherScreen (Compose UI)
    ↓
WeatherViewModel.loadWeather()
    ↓
WeatherRepository.getCurrentWeather()
    ↓
WeatherApiService.getCurrentWeather() [Retrofit]
    ↓
OpenWeatherMap API
    ↓
WeatherResponse (Data Model)
    ↓
WeatherRepository (Error Handling & Transformation)
    ↓
WeatherViewModel (State Update)
    ↓
StateFlow emits new state
    ↓
WeatherScreen (UI Updates Reactively)
```

## Key Technologies

### Core Android
- **Jetpack Compose**: Modern declarative UI toolkit
- **ViewModel**: Lifecycle-aware component for managing UI-related data
- **StateFlow**: Reactive state holder for UI
- **Kotlin Coroutines**: Asynchronous programming

### Dependency Injection
- **Hilt**: Simplified dependency injection built on Dagger
- **@HiltViewModel**: ViewModel injection
- **@AndroidEntryPoint**: Activity injection

### Networking
- **Retrofit**: Type-safe HTTP client for Android
- **OkHttp**: HTTP client with interceptors
- **Gson**: JSON parsing library
- **HttpLoggingInterceptor**: Debug logging for API calls

### Testing
- **JUnit 5**: Unit testing framework
- **MockK**: Mocking library for Kotlin
- **Compose UI Testing**: UI testing for Compose
- **Coroutines Test**: Testing coroutines
- **Hilt Testing**: Integration testing with Hilt

## Architecture Patterns

### MVVM (Model-View-ViewModel)
- **Model**: Data classes and API responses (`WeatherResponse`, data models)
- **View**: Jetpack Compose UI (`WeatherScreen`)
- **ViewModel**: `WeatherViewModel` - manages state and business logic

### Repository Pattern
- **Purpose**: Abstracts data sources from ViewModel
- **Benefits**:
  - Single source of truth
  - Easy to mock for testing
  - Centralized error handling
  - Can easily switch data sources (API, cache, database)

### Dependency Injection
- **Pattern**: Constructor injection via Hilt
- **Benefits**:
  - Loose coupling
  - Easy testing with test doubles
  - Centralized dependency management

## Error Handling

The app implements comprehensive error handling:

1. **HTTP Errors**: 
   - 401: Invalid API key
   - 404: City not found
   - 429: Rate limiting
   - 5xx: Server errors

2. **Network Errors**: 
   - IOException for connectivity issues

3. **API Response Errors**: 
   - Validates `cod` field in response body

4. **User-Friendly Messages**: 
   - All errors are translated to user-friendly messages
   - Displayed in UI with clear error state

## State Management

- **StateFlow**: Used for reactive UI updates
- **Immutable State**: UI state is immutable, updates create new instances
- **State Properties**:
  - `isLoading`: Indicates data fetching in progress
  - `cityName`, `temperature`, `description`: Weather data
  - `errorMessage`: Error information
  - `hasError`, `hasData`: Computed properties for state checking

## Testing Strategy

### Unit Tests
- **WeatherRepositoryTest**: Tests repository with mocked API service
- **WeatherViewModelTest**: Tests ViewModel with mocked repository
- **WeatherUiStateTest**: Tests state class properties

### Integration Tests
- **WeatherScreenHiltTest**: UI tests with Hilt dependency injection
- **WeatherScreenTest**: UI tests for Compose components

### Test Coverage
- Success scenarios
- Error scenarios (network, HTTP errors, API errors)
- Edge cases (null values, empty strings)
- State transitions

## Project Structure

```
app/src/main/java/com/example/weatherapp/
├── data/
│   ├── model/          # Data classes for API responses
│   ├── remote/         # Retrofit API service interface
│   └── repository/     # Repository implementation
├── di/                 # Hilt dependency injection modules
├── ui/
│   ├── screen/         # Compose UI screens
│   ├── state/          # UI state data classes
│   ├── theme/          # Material Design theme
│   └── viewmodel/      # ViewModels
├── BaseApplication.kt  # Base Application class
├── WeatherApplication.kt # Hilt Application class
└── MainActivity.kt      # Main activity

app/src/test/          # Unit tests
app/src/androidTest/    # Instrumented/UI tests
```

## Best Practices Implemented

1. **Separation of Concerns**: Clear separation between UI, business logic, and data layers
2. **Single Responsibility**: Each class has a single, well-defined purpose
3. **Dependency Injection**: All dependencies injected via Hilt
4. **Error Handling**: Comprehensive error handling with user-friendly messages
5. **Reactive UI**: StateFlow for reactive UI updates
6. **Testability**: Architecture designed for easy unit and integration testing
7. **Documentation**: KDoc comments on all public functions
8. **Type Safety**: Result type for error handling, null-safe code

## Future Enhancements

Potential improvements:
- Add caching layer for offline support
- Add local database (Room) for data persistence
- Add location-based weather using device GPS
- Add weather forecast (multi-day)
- Add search functionality for cities
- Add favorite cities feature
- Add pull-to-refresh
- Add Material Design 3 animations

