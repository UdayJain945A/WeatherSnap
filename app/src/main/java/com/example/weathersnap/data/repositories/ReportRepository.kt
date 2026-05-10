package com.example.weathersnap.data.repositories

import com.example.weathersnap.data.database.WeatherReportDao  // ✅ Fixed: database not daos
import com.example.weathersnap.data.models.WeatherReport
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReportRepository @Inject constructor(
    private val reportDao: WeatherReportDao
) {
    fun getAllReports(): Flow<List<WeatherReport>> = reportDao.getAllReports()
    suspend fun saveReport(report: WeatherReport) = reportDao.insertReport(report)
    suspend fun deleteReport(report: WeatherReport) = reportDao.deleteReport(report)
    suspend fun getReportById(id: Long): WeatherReport? = reportDao.getReportById(id)
}
