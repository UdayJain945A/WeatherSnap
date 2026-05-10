package com.example.weathersnap.data.models

import com.google.gson.annotations.SerializedName

data class GeocodingResponse(
    val results: List<GeocodingResult>?
)

data class GeocodingResult(
    val id: Int,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val admin1: String? = null
) {
    val fullName: String
        get() = if (admin1 != null) "$name, $admin1, $country" else "$name, $country"
}

data class WeatherResponse(
    val current: CurrentWeather,
    @SerializedName("current_units")
    val currentUnits: CurrentUnits
)

data class CurrentWeather(
    @SerializedName("temperature_2m")
    val temperature2m: Double,
    @SerializedName("relative_humidity_2m")
    val relativeHumidity2m: Int,
    @SerializedName("wind_speed_10m")
    val windSpeed10m: Double,
    @SerializedName("pressure_msl")  // ✅ Changed from "pressure" to "pressure_msl"
    val pressure: Double? = null,
    @SerializedName("weather_code")
    val weatherCode: Int
)

data class CurrentUnits(
    @SerializedName("temperature_2m")
    val temperatureUnit: String,
    @SerializedName("relative_humidity_2m")
    val humidityUnit: String,
    @SerializedName("wind_speed_10m")
    val windSpeedUnit: String
)

enum class WeatherCondition(val code: Int, val description: String, val icon: String) {
    CLEAR(0, "Clear sky", "☀️"),
    MAINLY_CLEAR(1, "Mainly clear", "🌤️"),
    PARTLY_CLOUDY(2, "Partly cloudy", "⛅"),
    OVERCAST(3, "Overcast", "☁️"),
    FOG(45, "Fog", "🌫️"),
    DRIZZLE(51, "Drizzle", "🌦️"),
    RAIN(61, "Rain", "🌧️"),
    SNOW(71, "Snow", "❄️"),
    THUNDERSTORM(95, "Thunderstorm", "⛈️");

    companion object {
        fun fromCode(code: Int): WeatherCondition {
            return values().find { it.code == code } ?: PARTLY_CLOUDY
        }
    }
}