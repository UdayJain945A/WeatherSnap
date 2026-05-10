package com.example.weathersnap.data.repositories

import android.util.Log
import com.example.weathersnap.data.datasources.GeocodingApiService
import com.example.weathersnap.data.datasources.WeatherApiService
import com.example.weathersnap.data.models.GeocodingResult
import com.example.weathersnap.data.models.WeatherResponse
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "WeatherRepository"

@Singleton
class WeatherRepository @Inject constructor(
    private val geocodingApiService: GeocodingApiService,
    private val weatherApiService: WeatherApiService
) {
    private val citySuggestionsCache = mutableMapOf<String, List<GeocodingResult>>()

    suspend fun searchCities(query: String): List<GeocodingResult> {
        Log.d(TAG, "searchCities called with query: $query")

        if (query.length <= 2) {
            Log.d(TAG, "Query length <= 2, returning empty list")
            return emptyList()
        }

        citySuggestionsCache[query]?.let {
            Log.d(TAG, "Returning cached results for query: $query, count: ${it.size}")
            return it
        }

        Log.d(TAG, "Making API call for query: $query")
        val response = geocodingApiService.searchCities(query)
        val results = response.results ?: emptyList()
        Log.d(TAG, "API response received, results count: ${results.size}")

        citySuggestionsCache[query] = results
        return results
    }

    suspend fun getWeather(latitude: Double, longitude: Double): WeatherResponse {
        Log.d(TAG, "getWeather called with lat: $latitude, lon: $longitude")
        Log.d(TAG, "Calling URL: https://api.open-meteo.com/v1/forecast?latitude=$latitude&longitude=$longitude&current=temperature_2m,relative_humidity_2m,wind_speed_10m,pressure,weather_code")

        val response = weatherApiService.getWeather(latitude, longitude)

        Log.d(TAG, "Weather response received:")
        Log.d(TAG, "  Temperature: ${response.current.temperature2m}${response.currentUnits.temperatureUnit}")
        Log.d(TAG, "  Humidity: ${response.current.relativeHumidity2m}${response.currentUnits.humidityUnit}")
        Log.d(TAG, "  Wind Speed: ${response.current.windSpeed10m}${response.currentUnits.windSpeedUnit}")
        Log.d(TAG, "  Pressure: ${response.current.pressure}")
        Log.d(TAG, "  Weather Code: ${response.current.weatherCode}")

        return response
    }

    fun clearCache() {
        Log.d(TAG, "Clearing city suggestions cache")
        citySuggestionsCache.clear()
    }
}