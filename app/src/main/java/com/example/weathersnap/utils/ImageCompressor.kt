package com.example.weathersnap.utils

import android.content.Context
import android.graphics.BitmapFactory
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    data class CompressionResult(
        val originalFile: File,
        val compressedFile: File,
        val originalSize: Long,
        val compressedSize: Long
    )

    suspend fun compressImage(imageFile: File): CompressionResult = withContext(Dispatchers.IO) {
        val originalSize = imageFile.length()
        val options = BitmapFactory.Options()
        options.inJustDecodeBounds = true
        BitmapFactory.decodeFile(imageFile.absolutePath, options)

        var sampleSize = 1
        while (options.outWidth / sampleSize > 1024 && options.outHeight / sampleSize > 1024) {
            sampleSize *= 2
        }

        options.inSampleSize = sampleSize
        options.inJustDecodeBounds = false
        val bitmap = BitmapFactory.decodeFile(imageFile.absolutePath, options)

        val compressedFile = File(context.cacheDir, "compressed_${System.currentTimeMillis()}.jpg")
        val outputStream = FileOutputStream(compressedFile)
        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, outputStream)
        outputStream.close()
        bitmap.recycle()

        CompressionResult(imageFile, compressedFile, originalSize, compressedFile.length())
    }

    fun formatFileSize(size: Long): String {
        return when {
            size >= 1024 * 1024 -> String.format("%.2f MB", size / (1024.0 * 1024.0))
            size >= 1024 -> String.format("%.2f KB", size / 1024.0)
            else -> "$size B"
        }
    }
}