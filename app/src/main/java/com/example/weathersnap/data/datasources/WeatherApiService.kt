package com.example.weathersnap.data.datasources

import com.example.weathersnap.data.models.GeocodingResponse
import com.example.weathersnap.data.models.WeatherResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {
    @GET("search")
    suspend fun searchCities(
        @Query("name") query: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "en"
    ): GeocodingResponse
}

interface WeatherApiService {
    @GET("forecast")
    suspend fun getWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,pressure_msl,weather_code"  // ✅ Changed: pressure → pressure_msl
    ): WeatherResponse
}