package com.example.weathersnap.di

import okhttp3.Interceptor
import okhttp3.Response
import android.util.Log

class LoggingInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        Log.d("API_CALL", "═══════════════════════════════════════════")
        Log.d("API_CALL", "URL: ${request.url}")
        Log.d("API_CALL", "Method: ${request.method}")
        Log.d("API_CALL", "Headers: ${request.headers}")

        val startTime = System.currentTimeMillis()
        val response = chain.proceed(request)
        val endTime = System.currentTimeMillis()

        Log.d("API_CALL", "Response Time: ${endTime - startTime}ms")
        Log.d("API_CALL", "Response Code: ${response.code}")
        Log.d("API_CALL", "Response Message: ${response.message}")

        val responseBody = response.peekBody(Long.MAX_VALUE)
        Log.d("API_CALL", "Response Body: ${responseBody.string()}")
        Log.d("API_CALL", "═══════════════════════════════════════════")

        return response
    }
}