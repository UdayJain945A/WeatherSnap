package com.example.weathersnap.ui.weather


import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.data.models.GeocodingResult
import com.example.weathersnap.data.models.WeatherResponse
import com.example.weathersnap.data.repositories.WeatherRepository

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "WeatherViewModel"
@HiltViewModel
class WeatherViewModel @Inject constructor(
    private val weatherRepository: WeatherRepository
) : ViewModel() {
    data class WeatherUiState(
        val searchQuery: String = "",
        val suggestions: List<GeocodingResult> = emptyList(),
        val selectedCity: GeocodingResult? = null,
        val weatherData: WeatherResponse? = null,
        val isLoading: Boolean = false,
        val error: String? = null,
        val isShowingSuggestions: Boolean = false
    )

    private val _uiState = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query, error = null) }
        if (query.length > 2) {
            searchCities(query)
        } else if (query.length <= 2) {
            _uiState.update { it.copy(suggestions = emptyList(), isShowingSuggestions = false) }
        }
    }

    private fun searchCities(query: String) {
        Log.d(TAG, "searchCities called with query: $query")
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                Log.d(TAG, "Fetching cities from repository...")
                val results = weatherRepository.searchCities(query)
                Log.d(TAG, "Got ${results.size} results")
                _uiState.update {
                    it.copy(
                        suggestions = results,
                        isLoading = false,
                        isShowingSuggestions = results.isNotEmpty()
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error searching cities: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to search cities: ${e.message}",
                        isShowingSuggestions = false
                    )
                }
            }
        }
    }

    fun selectCity(city: GeocodingResult) {
        _uiState.update { it.copy(selectedCity = city, isShowingSuggestions = false, searchQuery = city.fullName) }
        fetchWeather(city.latitude, city.longitude)
    }

    fun fetchWeather(latitude: Double, longitude: Double) {
        Log.d(TAG, "fetchWeather called with lat: $latitude, lon: $longitude")
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                Log.d(TAG, "Fetching weather from repository...")
                val weather = weatherRepository.getWeather(latitude, longitude)
                Log.d(TAG, "Weather fetched successfully")
                _uiState.update {
                    it.copy(
                        weatherData = weather,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching weather: ${e.message}", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Failed to fetch weather: ${e.message}"
                    )
                }
            }
        }
    }
    fun clearSuggestions() {
        _uiState.update { it.copy(isShowingSuggestions = false, suggestions = emptyList()) }
    }
}
