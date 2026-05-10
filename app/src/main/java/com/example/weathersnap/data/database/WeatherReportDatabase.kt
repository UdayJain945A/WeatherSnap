package com.example.weathersnap.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.example.weathersnap.data.models.WeatherReport

@Database(
    entities = [WeatherReport::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class WeatherReportDatabase : RoomDatabase() {
    abstract fun weatherReportDao(): WeatherReportDao

    companion object {
        @Volatile
        private var INSTANCE: WeatherReportDatabase? = null

        fun getDatabase(context: android.content.Context): WeatherReportDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WeatherReportDatabase::class.java,
                    "weather_reports_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}