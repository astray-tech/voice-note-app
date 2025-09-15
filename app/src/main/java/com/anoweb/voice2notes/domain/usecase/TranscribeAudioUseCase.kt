package com.anoweb.voice2notes.domain.usecase

import android.util.Log
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import com.anoweb.voice2notes.whisper.WhisperManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */

class TranscribeAudioUseCase @Inject constructor(
    private val whisperManager: WhisperManager,
    private val repository: AudioRecordingRepository
)
{
    companion object {
        private const val TAG = "TranscribeAudioUseCase"
    }

    suspend operator fun invoke(
        recordingId: Long,
        onProgress: (Float) -> Unit = {}
    ): Result<String> {
        return try {
            Log.d(TAG, "=== STARTING TRANSCRIPTION USE CASE ===")
            Log.d(TAG, "Recording ID: $recordingId")

            // Get the recording from database
            val recording = repository.getRecordingById(recordingId)
            if (recording == null) {
                Log.e(TAG, "Recording not found for ID: $recordingId")
                return Result.failure(Exception("Recording not found"))
            }

            Log.d(TAG, "Found recording: ${recording.title}")
            Log.d(TAG, "File path: ${recording.filePath}")
            Log.d(TAG, "Duration: ${recording.duration}ms")

            // Update status to IN_PROGRESS immediately
            repository.updateTranscriptionStatus(recordingId, "IN_PROGRESS", 0f)

            // Initial progress
            onProgress(1f)

            // Ensure Whisper is initialized
            if (!whisperManager.isInitialized) {
                Log.d(TAG, "Whisper not initialized, initializing...")
                onProgress(2f)

                val initResult = whisperManager.initializeWhisper()
                if (!initResult) {
                    Log.e(TAG, "Failed to initialize Whisper")
                    repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
                    return Result.failure(Exception("Failed to initialize Whisper"))
                }
                Log.d(TAG, "Whisper initialized successfully")
            }

            onProgress(5f)

            // Validate file exists and is readable
            val audioFile = File(recording.filePath)
            if (!audioFile.exists()) {
                Log.e(TAG, "Audio file not found: ${recording.filePath}")
                repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
                return Result.failure(Exception("Audio file not found"))
            }

            if (audioFile.length() == 0L) {
                Log.e(TAG, "Audio file is empty: ${recording.filePath}")
                repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
                return Result.failure(Exception("Audio file is empty"))
            }

            Log.d(TAG, "File validation passed - size: ${audioFile.length()} bytes")
            Log.d(TAG, "Starting transcription process...")

            onProgress(10f)

            // Create a progress wrapper that handles the ViewModel's scaling
            // The ViewModel expects progress from 0-100%, and we map it to 10%-95%
            var lastReportedProgress = 10f
            val progressWrapper: (Float) -> Unit = { rawProgress ->
                // rawProgress comes from whisper (0-100%)
                // Map to 10%-95% range to leave room for final processing
                val mappedProgress = 10f + (rawProgress * 0.85f)

                // Only update if progress increased significantly (reduces callback overhead)
                if (mappedProgress > lastReportedProgress + 0.5f) {
                    lastReportedProgress = mappedProgress
                    Log.v(TAG, "Progress: ${rawProgress}% -> ${mappedProgress}%")
                    onProgress(mappedProgress)
                }
            }

            // Start transcription with improved error handling
            val startTime = System.currentTimeMillis()

            val transcriptionResult = withContext(Dispatchers.IO) {
                try {
                    whisperManager.transcribeM4AFile(
                        filePath = recording.filePath,
                        onProgress = progressWrapper
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Transcription threw exception", e)
                    throw e
                }
            }

            val endTime = System.currentTimeMillis()
            val processingTime = endTime - startTime

            Log.d(TAG, "Transcription completed in ${processingTime}ms")
            Log.d(TAG, "Raw result length: ${transcriptionResult.length}")

            // Enhanced error detection
            val isError = transcriptionResult.startsWith("Error:", ignoreCase = true) ||
                    transcriptionResult.contains("failed", ignoreCase = true) ||
                    transcriptionResult.contains("invalid", ignoreCase = true)

            if (isError) {
                Log.e(TAG, "Transcription returned error: $transcriptionResult")
                repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
                return Result.failure(Exception("Transcription failed: $transcriptionResult"))
            }

            // Clean and validate the transcription
            val cleanedTranscription = cleanTranscription(transcriptionResult)

            Log.d(TAG, "Cleaned transcription length: ${cleanedTranscription.length}")

            // More lenient validation - allow very short transcriptions
            if (cleanedTranscription.isBlank()) {
                Log.w(TAG, "Transcription is empty after cleaning")
                // Still save it as completed but with empty result
                repository.updateTranscription(recordingId, "", "COMPLETED", 0.1f)
                repository.updateNotes(recordingId, "")
                onProgress(100f)
                return Result.success("")
            }

            // Calculate confidence score
            val confidence = calculateTranscriptionConfidence(cleanedTranscription, processingTime)
            Log.d(TAG, "Calculated confidence: $confidence")

            onProgress(95f)

            // Save transcription to database
            try {
                Log.d(TAG, "Saving transcription to database...")

                // Update both transcription table and recording notes
                repository.updateTranscription(recordingId, cleanedTranscription, "COMPLETED", confidence)
                repository.updateNotes(recordingId, cleanedTranscription)

                Log.d(TAG, "Successfully saved transcription to database")

            } catch (dbException: Exception) {
                Log.e(TAG, "Failed to save transcription to database", dbException)
                repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
                return Result.failure(Exception("Failed to save transcription: ${dbException.message}"))
            }

            // Final progress
            onProgress(100f)

            Log.d(TAG, "=== TRANSCRIPTION COMPLETED SUCCESSFULLY ===")
            Log.d(TAG, "Final transcription length: ${cleanedTranscription.length}")
            if (cleanedTranscription.length <= 200) {
                Log.d(TAG, "Final transcription content: '$cleanedTranscription'")
            } else {
                Log.d(TAG, "Final transcription preview: '${cleanedTranscription.take(200)}...'")
            }
            Log.d(TAG, "Processing time: ${processingTime}ms")
            Log.d(TAG, "Confidence: $confidence")

            Result.success(cleanedTranscription)

        } catch (e: Exception) {
            Log.e(TAG, "=== TRANSCRIPTION FAILED WITH EXCEPTION ===", e)
            Log.e(TAG, "Recording ID: $recordingId")
            Log.e(TAG, "Exception: ${e.message}")

            try {
                repository.updateTranscriptionStatus(recordingId, "FAILED", 0f)
            } catch (dbException: Exception) {
                Log.e(TAG, "Failed to update failure status in database", dbException)
            }

            Result.failure(e)
        }
    }

    private fun cleanTranscription(raw: String): String {
        if (raw.isBlank()) return ""

        var cleaned = raw.trim()

        // Remove common whisper artifacts and false starts
        val artifacts = listOf(
            "[BLANK_AUDIO]", "[Music]", "[Applause]", "[Laughter]", "[NOISE]",
            "Thanks for watching", "Thank you for watching", "Subscribe",
            "Bye bye", "Bye-bye", "Goodbye", " you you", " the the"
        )

        artifacts.forEach { artifact ->
            cleaned = cleaned.replace(artifact, "", ignoreCase = true)
        }

        // Clean up multiple spaces and normalize
        cleaned = cleaned.replace(Regex("\\s+"), " ").trim()

        // Remove if it's just common filler words
        val fillerWords = setOf("you", "thank", "thanks", "bye", "hello", "hi", "um", "uh")
        val words = cleaned.lowercase().split(" ").filter { it.isNotBlank() }

        if (words.size <= 2 && words.all { it in fillerWords }) {
            return ""
        }

        return cleaned
    }

    private fun calculateTranscriptionConfidence(
        transcription: String,
        processingTimeMs: Long
    ): Float {
        if (transcription.isBlank()) return 0.0f

        var confidence = 0.7f // Base confidence

        // Length-based confidence
        when {
            transcription.length < 10 -> confidence -= 0.3f
            transcription.length < 50 -> confidence -= 0.1f
            transcription.length > 200 -> confidence += 0.1f
        }

        // Word count confidence
        val wordCount = transcription.split(" ").size
        when {
            wordCount < 3 -> confidence -= 0.2f
            wordCount > 10 -> confidence += 0.1f
        }

        // Processing time confidence (too fast might indicate issues)
        val expectedTimeMs = transcription.length * 20 // Rough estimate
        if (processingTimeMs < expectedTimeMs * 0.1) {
            confidence -= 0.2f // Too fast, might be error
        }

        // Quality indicators
        if (transcription.matches(Regex(".*[.!?]$"))) confidence += 0.1f // Proper ending
        if (transcription.contains(Regex("[A-Z][a-z]+"))) confidence += 0.1f // Proper capitalization

        // Error indicators
        if (transcription.contains("�")) confidence -= 0.3f
        if (transcription.contains("???")) confidence -= 0.2f
        if (transcription.lowercase().contains("error")) confidence -= 0.5f

        return confidence.coerceIn(0.0f, 1.0f)
    }
}