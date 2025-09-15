package com.anoweb.voice2notes.presentation.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anoweb.voice2notes.domain.model.DownloadProgress
import com.anoweb.voice2notes.domain.model.ModelDownloadState
import com.anoweb.voice2notes.domain.utils.NotificationHelper
import com.anoweb.voice2notes.whisper.WhisperManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val whisperManager: WhisperManager,
    @ApplicationContext private val context: Context
) : ViewModel()
{

    private val _downloadState = MutableStateFlow<ModelDownloadState>(ModelDownloadState.NotStarted)
    val downloadState = _downloadState.asStateFlow()

    private val _downloadProgress = MutableStateFlow(DownloadProgress())
    val downloadProgress = _downloadProgress.asStateFlow()

    private val _showDownloadDialog = MutableStateFlow(false)
    val showDownloadDialog = _showDownloadDialog.asStateFlow()

    private val _showProgressDialog = MutableStateFlow(false)
    val showProgressDialog = _showProgressDialog.asStateFlow()

    private var downloadJob: Job? = null

    // FIXED: Use the same model as WhisperManager
    private val MODEL_FILENAME = "ggml-tiny.bin" // Match WhisperManager
    // Tiny model is approximately 39MB
    private val EXPECTED_MODEL_SIZE = 40_000_000L // Updated size

    init {
        checkModelStatus()
    }

    private fun checkModelStatus() {
        viewModelScope.launch {
            val modelFile = File(context.filesDir, MODEL_FILENAME)

            Log.d("HomeViewModel", "Checking model status: ${modelFile.absolutePath}")
            Log.d("HomeViewModel", "Model exists: ${modelFile.exists()}")
            Log.d("HomeViewModel", "Model size: ${modelFile.length()} bytes")
            Log.d("HomeViewModel", "Expected size: $EXPECTED_MODEL_SIZE bytes")
            Log.d("HomeViewModel", "Whisper initialized: ${whisperManager.isInitialized}")

            if (!modelFile.exists() || modelFile.length() < EXPECTED_MODEL_SIZE * 0.9) {
                // Model doesn't exist or is too small (corrupted)
                if (modelFile.exists()) {
                    Log.w("HomeViewModel", "Model file exists but seems corrupted (${modelFile.length()} bytes)")
                    modelFile.delete()
                }
                _downloadState.value = ModelDownloadState.NotStarted
                _showDownloadDialog.value = true
            } else {
                Log.d("HomeViewModel", "Model file is valid, checking Whisper initialization")
                _downloadState.value = ModelDownloadState.Completed
                // Auto-initialize Whisper if model is already downloaded
                initializeWhisperAfterModelReady()
            }
        }
    }

    private fun initializeWhisperAfterModelReady() {
        viewModelScope.launch {
            try {
                Log.d("HomeViewModel", "Initializing Whisper...")
                val success = whisperManager.initializeWhisper()
                if (success) {
                    Log.d("HomeViewModel", "Whisper initialized successfully with tiny model")
                    _downloadState.value = ModelDownloadState.Completed
                } else {
                    Log.e("HomeViewModel", "Failed to initialize Whisper with tiny model")
                    _downloadState.value = ModelDownloadState.Error("Failed to initialize model")
                }
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Exception during Whisper initialization", e)
                _downloadState.value = ModelDownloadState.Error("Exception during initialization: ${e.message}")
            }
        }
    }

    fun startDownload() {
        if (_downloadState.value == ModelDownloadState.Downloading) return

        _showDownloadDialog.value = false
        _showProgressDialog.value = true
        _downloadState.value = ModelDownloadState.Downloading

        downloadJob = viewModelScope.launch {
            try {
                // Show notification
                NotificationHelper.showDownloadNotification(context)

                val startTime = System.currentTimeMillis()
                var lastUpdateTime = startTime
                var lastDownloadedBytes = 0L

                val success = whisperManager.downloadModel { progress ->
                    val currentTime = System.currentTimeMillis()
                    val currentBytes = (progress / 100f * EXPECTED_MODEL_SIZE).toLong()

                    // Calculate download speed
                    val timeDiff = currentTime - lastUpdateTime
                    val bytesDiff = currentBytes - lastDownloadedBytes
                    val speed = if (timeDiff > 0) {
                        val bytesPerSecond = (bytesDiff * 1000f) / timeDiff
                        formatSpeed(bytesPerSecond)
                    } else "0 MB/s"

                    // Update progress more frequently for better UX
                    _downloadProgress.value = DownloadProgress(
                        progress = progress / 100f,
                        downloadedBytes = currentBytes,
                        totalBytes = EXPECTED_MODEL_SIZE,
                        speed = speed
                    )

                    // Update notification
                    NotificationHelper.updateDownloadProgress(context, progress)

                    // Update tracking variables more frequently
                    if (timeDiff > 1000) { // Update every second
                        lastUpdateTime = currentTime
                        lastDownloadedBytes = currentBytes
                    }
                }

                if (success) {
                    _showProgressDialog.value = false
                    NotificationHelper.showDownloadComplete(context)

                    val downloadDuration = System.currentTimeMillis() - startTime
                    Log.d("HomeViewModel", "Tiny model downloaded in ${downloadDuration}ms")

                    // Initialize Whisper after successful download
                    val initSuccess = whisperManager.initializeWhisper()
                    if (initSuccess) {
                        Log.d("HomeViewModel", "Whisper initialized successfully after download")
                        _downloadState.value = ModelDownloadState.Completed
                    } else {
                        Log.e("HomeViewModel", "Failed to initialize Whisper after download")
                        _downloadState.value = ModelDownloadState.Error("Failed to initialize model")
                    }
                } else {
                    _downloadState.value = ModelDownloadState.Error("Download failed")
                    _showProgressDialog.value = false
                    NotificationHelper.showDownloadError(context)
                }

            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error during model download", e)
                _downloadState.value = ModelDownloadState.Error(e.message ?: "Unknown error")
                _showProgressDialog.value = false
                NotificationHelper.showDownloadError(context)
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        _downloadState.value = ModelDownloadState.Cancelled
        _showProgressDialog.value = false
        _showDownloadDialog.value = true
        NotificationHelper.cancelDownloadNotification(context)

        // Clean up any partial download
        viewModelScope.launch {
            try {
                val modelFile = File(context.filesDir, MODEL_FILENAME)
                val tempFile = File(context.filesDir, "$MODEL_FILENAME.tmp")
                modelFile.delete()
                tempFile.delete()
                Log.d("HomeViewModel", "Cleaned up partial download files")
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error cleaning up download files", e)
            }
        }
    }

    fun dismissDownloadDialog() {
        _showDownloadDialog.value = false
    }

    fun retryDownload() {
        // Clean up any corrupted files first
        viewModelScope.launch {
            try {
                val modelFile = File(context.filesDir, MODEL_FILENAME)
                val tempFile = File(context.filesDir, "$MODEL_FILENAME.tmp")
                modelFile.delete()
                tempFile.delete()
            } catch (e: Exception) {
                Log.e("HomeViewModel", "Error cleaning up files before retry", e)
            }
        }

        _downloadState.value = ModelDownloadState.NotStarted
        _showDownloadDialog.value = true
    }

    private fun formatSpeed(bytesPerSecond: Float): String {
        return when {
            bytesPerSecond >= 1_000_000 -> String.format("%.1f MB/s", bytesPerSecond / 1_000_000)
            bytesPerSecond >= 1_000 -> String.format("%.1f KB/s", bytesPerSecond / 1_000)
            else -> String.format("%.0f B/s", bytesPerSecond)
        }
    }

    fun getModelInfo(): String {
        val modelFile = File(context.filesDir, MODEL_FILENAME)
        return if (modelFile.exists()) {
            val sizeMB = modelFile.length() / (1024 * 1024)
            "Tiny Model (${sizeMB}MB) - Fast processing, good accuracy"
        } else {
            "Tiny Model (39MB) - Not downloaded"
        }
    }

    fun isModelReady(): Boolean {
        val modelFile = File(context.filesDir, MODEL_FILENAME)
        val modelExists = modelFile.exists() && modelFile.length() >= EXPECTED_MODEL_SIZE * 0.9
        val whisperReady = whisperManager.isInitialized

        Log.d("HomeViewModel", "isModelReady check:")
        Log.d("HomeViewModel", "  Model exists: $modelExists")
        Log.d("HomeViewModel", "  Whisper initialized: $whisperReady")
        Log.d("HomeViewModel", "  Result: ${modelExists && whisperReady}")

        return modelExists && whisperReady
    }

    override fun onCleared() {
        super.onCleared()
        downloadJob?.cancel()
    }
}