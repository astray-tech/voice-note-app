package com.anoweb.voice2notes.data.manager

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.IOException
import javax.inject.Inject

/**
 * Author: Mahmood Ahmad
 */

class AudioRecordingManager@Inject constructor(
    @ApplicationContext private val context: Context
)
{

    private var mediaRecorder: MediaRecorder? = null
    private var audioFile: File? = null

    private val _recordingState = MutableStateFlow(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0L)
    val recordingDuration: StateFlow<Long> = _recordingDuration.asStateFlow()

    private var startTime: Long = 0

    enum class RecordingState {
        IDLE, RECORDING, PAUSED, STOPPED
    }

    fun startRecording(): Result<String> {
        return try {
            setupMediaRecorder()
            mediaRecorder?.start()
            startTime = System.currentTimeMillis()
            _recordingState.value = RecordingState.RECORDING
            Result.success("Recording started")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun pauseRecording(): Result<String> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.pause()
                _recordingState.value = RecordingState.PAUSED
                Result.success("Recording paused")
            } else {
                Result.failure(Exception("Pause not supported on this Android version"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resumeRecording(): Result<String> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                mediaRecorder?.resume()
                _recordingState.value = RecordingState.RECORDING
                Result.success("Recording resumed")
            } else {
                Result.failure(Exception("Resume not supported on this Android version"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun stopRecording(): Result<String> {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            _recordingState.value = RecordingState.STOPPED
            val filePath = audioFile?.absolutePath ?: ""
            Result.success(filePath)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun cancelRecording(): Result<String> {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            audioFile?.delete()
            _recordingState.value = RecordingState.IDLE
            _recordingDuration.value = 0L
            Result.success("Recording cancelled")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun setupMediaRecorder() {
        audioFile = createAudioFile()

        mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(audioFile?.absolutePath)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(96000)

            try {
                prepare()
            } catch (e: IOException) {
                throw Exception("Failed to prepare MediaRecorder: ${e.message}")
            }
        }
    }

    private fun createAudioFile(): File {
        val timestamp = System.currentTimeMillis()
        val fileName = "recording_$timestamp.m4a"
        val recordingsDir = File(context.getExternalFilesDir(null), "recordings")

        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs()
        }

        return File(recordingsDir, fileName)
    }

    fun updateDuration() {
        if (_recordingState.value == RecordingState.RECORDING) {
            _recordingDuration.value = System.currentTimeMillis() - startTime
        }
    }

    fun getCurrentFilePath(): String? = audioFile?.absolutePath

    fun release() {
        mediaRecorder?.release()
        mediaRecorder = null
    }
}