package com.example.weathersnap.data.database


import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.example.weathersnap.data.models.WeatherReport

import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherReportDao {
    @Query("SELECT * FROM weather_reports ORDER BY timestamp DESC")
    fun getAllReports(): Flow<List<WeatherReport>>

    @Insert
    suspend fun insertReport(report: WeatherReport)

    @Delete
    suspend fun deleteReport(report: WeatherReport)

    @Query("SELECT * FROM weather_reports WHERE id = :id")
    suspend fun getReportById(id: Long): WeatherReport?
}