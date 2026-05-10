package com.example.weathersnap.di

import android.content.Context
import com.example.weathersnap.data.database.WeatherReportDao
import com.example.weathersnap.data.database.WeatherReportDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideWeatherReportDatabase(@ApplicationContext context: Context): WeatherReportDatabase {
        return WeatherReportDatabase.getDatabase(context)
    }

    @Provides
    @Singleton
    fun provideWeatherReportDao(database: WeatherReportDatabase): WeatherReportDao {
        return database.weatherReportDao()
    }
}