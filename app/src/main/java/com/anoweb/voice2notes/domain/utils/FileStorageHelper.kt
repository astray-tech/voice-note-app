package com.anoweb.voice2notes.domain.utils

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */


// FileStorageHelper.kt
class FileStorageHelper @Inject constructor(
    private val context: Context
)
{

    private val imageDirectory = File(context.filesDir, "template_images")

    init {
        if (!imageDirectory.exists()) {
            imageDirectory.mkdirs()
        }
    }

    /**
     * Copy image from content URI to internal storage
     * Returns the internal file path
     */
    suspend fun saveImageToInternalStorage(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val inputStream = contentResolver.openInputStream(uri) ?: return@withContext null

            // Generate unique filename
            val timestamp = System.currentTimeMillis()
            val extension = getFileExtension(uri) ?: "jpg"
            val fileName = "img_${timestamp}.$extension"
            val destinationFile = File(imageDirectory, fileName)

            // Copy file
            inputStream.use { input ->
                destinationFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            destinationFile.absolutePath
        } catch (e: Exception) {
            Log.e("FileStorageHelper", "Error saving image: ${e.message}", e)
            null
        }
    }

    /**
     * Get file extension from content URI
     */
    private fun getFileExtension(uri: Uri): String? {
        return when (val mimeType = context.contentResolver.getType(uri)) {
            "image/jpeg", "image/jpg" -> "jpg"
            "image/png" -> "png"
            "image/svg+xml" -> "svg"
            else -> mimeType?.substringAfter("/")
        }
    }

    /**
     * Delete image file from internal storage
     */
    suspend fun deleteImage(filePath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (file.exists() && file.isFile) {
                file.delete()
            } else false
        } catch (e: Exception) {
            Log.e("FileStorageHelper", "Error deleting image: ${e.message}", e)
            false
        }
    }

    /**
     * Convert list of file paths to JSON string
     */
    fun filePathsToJson(filePaths: List<String>): String? {
        return if (filePaths.isEmpty()) null
        else filePaths.joinToString(",", "[", "]") { "\"$it\"" }
    }

    /**
     * Convert JSON string to list of file paths
     */
    fun jsonToFilePaths(json: String?): List<String> {
        if (json.isNullOrEmpty()) return emptyList()

        return try {
            json.removeSurrounding("[", "]")
                .split(",")
                .map { it.trim().removeSurrounding("\"") }
                .filter { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.e("FileStorageHelper", "Error parsing file paths JSON: ${e.message}", e)
            emptyList()
        }
    }

    /**
     * Check if file exists at given path
     */
    fun fileExists(filePath: String): Boolean {
        return File(filePath).exists()
    }
}