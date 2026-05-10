package com.example.weathersnap.ui.report

import com.example.weathersnap.data.repositories.ReportRepository
import com.example.weathersnap.utils.ImageCompressor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weathersnap.data.models.GeocodingResult
import com.example.weathersnap.data.models.WeatherCondition
import com.example.weathersnap.data.models.WeatherReport
import com.example.weathersnap.data.models.WeatherResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository,
    private val imageCompressor: ImageCompressor
) : ViewModel() {
    data class ReportUiState(
        val selectedCity: GeocodingResult? = null,
        val weatherData: WeatherResponse? = null,
        val capturedImageFile: File? = null,
        val compressedImageFile: File? = null,
        val originalImageSize: Long = 0,
        val compressedImageSize: Long = 0,
        val notes: String = "",
        val isSaving: Boolean = false,
        val saveError: String? = null,
        val showCompressionInfo: Boolean = false
    )

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun setWeatherData(city: GeocodingResult, weather: WeatherResponse) {
        _uiState.update { it.copy(selectedCity = city, weatherData = weather) }
    }

    fun setCapturedImage(file: File) {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(capturedImageFile = file) }
                compressImage(file)
            } catch (e: Exception) {
                _uiState.update { it.copy(saveError = "Failed to process image: ${e.message}") }
            }
        }
    }

    private suspend fun compressImage(file: File) {
        try {
            val result = imageCompressor.compressImage(file)
            _uiState.update {
                it.copy(
                    compressedImageFile = result.compressedFile,
                    originalImageSize = result.originalSize,
                    compressedImageSize = result.compressedSize,
                    showCompressionInfo = true
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(saveError = "Failed to compress image: ${e.message}") }
        }
    }

    fun updateNotes(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun saveReport(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            val city = state.selectedCity
            val weather = state.weatherData
            val imageFile = state.compressedImageFile ?: state.capturedImageFile

            if (city == null || weather == null || imageFile == null) {
                _uiState.update { it.copy(saveError = "Missing required data") }
                return@launch
            }

            try {
                _uiState.update { it.copy(isSaving = true, saveError = null) }
                val condition = WeatherCondition.fromCode(weather.current.weatherCode)
                val report = WeatherReport(
                    cityName = city.fullName,
                    temperature = weather.current.temperature2m,
                    condition = condition.description,
                    humidity = weather.current.relativeHumidity2m,
                    windSpeed = weather.current.windSpeed10m,
                    pressure = weather.current.pressure,
                    notes = state.notes,
                    imagePath = imageFile.absolutePath,
                    originalImageSize = state.originalImageSize,
                    compressedImageSize = state.compressedImageSize,
                    timestamp = Date()
                )
                reportRepository.saveReport(report)
                _uiState.update { it.copy(isSaving = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        saveError = "Failed to save report: ${e.message}"
                    )
                }
            }
        }
    }
}
