package com.anoweb.voice2notes.whisper

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.*
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlin.math.sqrt

/**
 * Author: Mahmood Ahmad
 */

class WhisperManager @Inject constructor(
    @ApplicationContext private val context: Context
)
{
    companion object {
        private const val TAG = "WhisperManager"
        private const val MODEL_URL = "https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny.bin"
        private const val MODEL_FILENAME = "ggml-tiny.bin"

        private const val SAMPLE_RATE = 16000
        // REMOVED: MAX_AUDIO_LENGTH limit - now unlimited
        private const val MIN_AUDIO_LENGTH = SAMPLE_RATE / 10 // 0.1 seconds min
        // REMOVED: CHUNK_SIZE limit - will process full audio

        init {
            try {
                System.loadLibrary("voicenotes")
                Log.d(TAG, "Native library loaded successfully")
            } catch (e: UnsatisfiedLinkError) {
                Log.e(TAG, "Failed to load native library", e)
                throw e
            }
        }
    }

    private external fun initWhisper(modelPath: String): Boolean
    private external fun transcribeAudio(audioData: FloatArray): String
    private external fun transcribeAudioWithCallbacks(
        audioData: FloatArray,
        language: String?,
        callback: TranscriptionCallback?,
        numThreads: Int
    ): String
    private external fun stopTranscription()
    private external fun resetAbort()
    private external fun cleanup()

    interface TranscriptionCallback {
        fun onNewSegment(startTime: Long, endTime: Long, text: String)
        fun onProgress(progress: Int)
        fun onComplete()
    }

    @Volatile
    var isInitialized = false
        private set

    @Volatile
    private var isTranscribing = false

    @Volatile
    private var shouldRestart = false

    private val transcriptionExecutor = Executors.newSingleThreadExecutor()
    private val restartLock = Mutex()

    suspend fun downloadModel(onProgress: (Int) -> Unit): Boolean = withContext(Dispatchers.IO) {
        val modelFile = File(context.filesDir, MODEL_FILENAME)

        if (modelFile.exists() && modelFile.length() > 0) {
            Log.d(TAG, "Model already exists with size: ${modelFile.length()} bytes")
            return@withContext true
        }

        try {
            if (modelFile.exists()) {
                modelFile.delete()
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val request = Request.Builder()
                .url(MODEL_URL)
                .addHeader("User-Agent", "WhisperAndroidApp/1.0")
                .build()

            Log.d(TAG, "Starting model download...")
            val response = client.newCall(request).execute()

            if (!response.isSuccessful) {
                Log.e(TAG, "Failed to download model: ${response.code} - ${response.message}")
                return@withContext false
            }

            val body = response.body ?: return@withContext false
            val contentLength = body.contentLength()
            Log.d(TAG, "Model size: $contentLength bytes")

            val tempFile = File(context.filesDir, "$MODEL_FILENAME.tmp")
            tempFile.outputStream().use { output ->
                body.byteStream().use { input ->
                    val buffer = ByteArray(8192)
                    var totalBytesRead = 0L
                    var bytesRead: Int

                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        output.write(buffer, 0, bytesRead)
                        totalBytesRead += bytesRead

                        if (contentLength > 0) {
                            val progress = ((totalBytesRead * 100) / contentLength).toInt()
                            if (progress % 5 == 0) {
                                onProgress(progress)
                            }
                        }
                    }
                }
            }

            if (!tempFile.renameTo(modelFile)) {
                tempFile.delete()
                return@withContext false
            }

            Log.d(TAG, "Model downloaded successfully: ${modelFile.length()} bytes")
            onProgress(100)
            true

        } catch (e: Exception) {
            Log.e(TAG, "Error downloading model", e)
            File(context.filesDir, "$MODEL_FILENAME.tmp").delete()
            modelFile.delete()
            false
        }
    }

    suspend fun initializeWhisper(): Boolean = withContext(Dispatchers.IO) {
        val modelFile = File(context.filesDir, MODEL_FILENAME)

        if (!modelFile.exists() || modelFile.length() == 0L) {
            Log.e(TAG, "Model file not found or empty")
            return@withContext false
        }

        try {
            Log.d(TAG, "Initializing Whisper with model: ${modelFile.absolutePath}")
            isInitialized = initWhisper(modelFile.absolutePath)
            Log.d(TAG, "Whisper initialized: $isInitialized")
            return@withContext isInitialized
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing Whisper", e)
            isInitialized = false
            return@withContext false
        }
    }

    // Updated transcription method - REMOVED time limits
    suspend fun transcribeM4AFile(
        filePath: String,
        onProgress: (Float) -> Unit = {}
    ): String = withContext(Dispatchers.IO)
    {
        restartLock.withLock {
            if (!isInitialized) {
                return@withContext "Error: Whisper not initialized"
            }

            try {
                onProgress(5f)
                Log.d(TAG, "Starting transcription: $filePath")
                val startTime = System.currentTimeMillis()

                // Convert audio with progress tracking - NO LENGTH LIMITS
                val audioData = convertM4AToFloatArrayUnlimited(filePath) { conversionProgress ->
                    onProgress(5f + (conversionProgress * 0.1f)) // 5% to 15% for conversion
                }

                if (audioData.isEmpty()) {
                    return@withContext "Error: Failed to convert audio file"
                }

                val conversionTime = System.currentTimeMillis() - startTime
                Log.d(TAG, "Audio conversion took ${conversionTime}ms, samples: ${audioData.size}, duration: ${audioData.size / 16000f} seconds")

                onProgress(15f)

                // Quick validation
                if (!isAudioValid(audioData)) {
                    return@withContext "Error: Invalid audio data"
                }

                onProgress(20f)

                return@withContext transcribeAudioDataWithRestart(audioData) { progress ->
                    // Map 20% to 100% for transcription
                    onProgress(20f + (progress * 0.8f))
                }

            } catch (e: Exception) {
                Log.e(TAG, "Error transcribing M4A file", e)
                return@withContext "Error: ${e.message}"
            }
        }
    }

    // New function with restart capability - UNLIMITED
    private suspend fun transcribeAudioDataWithRestart(
        audioData: FloatArray,
        onProgress: (Float) -> Unit = {}
    ): String = withContext(Dispatchers.IO) {
        var attemptCount = 0
        val maxAttempts = 2

        while (attemptCount < maxAttempts) {
            try {
                attemptCount++
                Log.d(TAG, "Transcription attempt $attemptCount/$maxAttempts for ${audioData.size} samples (${audioData.size / 16000f} seconds)")

                if (isTranscribing) {
                    Log.d(TAG, "Stopping previous transcription...")
                    stopCurrentTranscription()
                    delay(200)
                }

                isTranscribing = true
                shouldRestart = false
                resetAbort()

                // REMOVED preprocessing limits - process full audio
                val processedAudio = preprocessAudioUnlimited(audioData)
                if (processedAudio.isEmpty()) {
                    return@withContext ""
                }

                Log.d(TAG, "Starting transcription for ${processedAudio.size} samples (${processedAudio.size / 16000f} seconds) (attempt $attemptCount)")

                val callback = object : TranscriptionCallback {
                    private var lastProgress = 0

                    override fun onNewSegment(startTime: Long, endTime: Long, text: String) {
                        Log.d(TAG, "New segment: $text")
                    }

                    override fun onProgress(progress: Int) {
                        if (progress > lastProgress) {
                            lastProgress = progress
                            onProgress(progress.toFloat())
                            Log.d(TAG, "Native progress: $progress%")
                        }
                    }

                    override fun onComplete() {
                        Log.d(TAG, "Transcription completed")
                        onProgress(100f)
                    }
                }

                val optimalThreads = Runtime.getRuntime().availableProcessors().coerceAtMost(4).coerceAtLeast(1)

                val result = transcribeAudioWithCallbacks(
                    processedAudio,
                    "en",
                    callback,
                    optimalThreads
                )

                Log.d(TAG, "Transcription result length: ${result.length}")

                if (result.isBlank() || result.startsWith("Error:")) {
                    if (attemptCount < maxAttempts) {
                        Log.w(TAG, "Transcription failed, attempting restart (attempt $attemptCount)")
                        shouldRestart = true
                        delay(500)
                        continue
                    } else {
                        return@withContext "Error: Transcription failed after $maxAttempts attempts"
                    }
                }

                val cleanResult = result.trim()
                Log.d(TAG, "Transcription completed successfully on attempt $attemptCount")

                return@withContext cleanResult

            } catch (e: Exception) {
                Log.e(TAG, "Error during transcription attempt $attemptCount", e)

                if (attemptCount < maxAttempts) {
                    Log.w(TAG, "Retrying transcription due to exception...")
                    shouldRestart = true
                    delay(500)
                    continue
                } else {
                    return@withContext "Error: Transcription failed - ${e.message}"
                }
            } finally {
                isTranscribing = false
            }
        }

        return@withContext "Error: Failed after $maxAttempts attempts"
    }

    // Updated conversion method - REMOVED length limits
    private fun convertM4AToFloatArrayUnlimited(
        filePath: String,
        onProgress: (Float) -> Unit = {}
    ): FloatArray {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null

        try {
            extractor.setDataSource(filePath)
            onProgress(10f)

            var audioTrackIndex = -1
            var format: MediaFormat? = null

            repeat(extractor.trackCount) { i ->
                val trackFormat = extractor.getTrackFormat(i)
                val mime = trackFormat.getString(MediaFormat.KEY_MIME)
                if (mime?.startsWith("audio/") == true) {
                    audioTrackIndex = i
                    format = trackFormat
                    return@repeat
                }
            }

            if (audioTrackIndex == -1 || format == null) {
                Log.e(TAG, "No audio track found")
                return floatArrayOf()
            }

            extractor.selectTrack(audioTrackIndex)
            onProgress(20f)

            val sampleRate = format!!.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val channelCount = format!!.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            val mime = format!!.getString(MediaFormat.KEY_MIME) ?: ""

            Log.d(TAG, "Audio format: $mime, Rate: $sampleRate, Channels: $channelCount")

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()
            onProgress(30f)

            // REMOVED size estimation limits - use dynamic collection
            val audioSamples = ArrayList<Float>()
            val bufferInfo = MediaCodec.BufferInfo()
            var finished = false
            var samplesProcessed = 0
            var progressCounter = 0

            while (!finished) {
                val inputIndex = decoder.dequeueInputBuffer(3000)
                if (inputIndex >= 0) {
                    val inputBuffer = decoder.getInputBuffer(inputIndex)!!
                    val sampleSize = extractor.readSampleData(inputBuffer, 0)

                    if (sampleSize >= 0) {
                        decoder.queueInputBuffer(inputIndex, 0, sampleSize, extractor.sampleTime, 0)
                        extractor.advance()
                    } else {
                        decoder.queueInputBuffer(inputIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                    }
                }

                val outputIndex = decoder.dequeueOutputBuffer(bufferInfo, 3000)
                when {
                    outputIndex >= 0 -> {
                        val outputBuffer = decoder.getOutputBuffer(outputIndex)!!

                        if (bufferInfo.size > 0) {
                            val pcmData = ByteArray(bufferInfo.size)
                            outputBuffer.get(pcmData)

                            val stepSize = if (channelCount == 2) 4 else 2
                            var i = 0

                            while (i < pcmData.size - 1) {
                                val sample = (pcmData[i].toInt() and 0xFF) or
                                        ((pcmData[i + 1].toInt() and 0xFF) shl 8)
                                val signedSample = if (sample > 32767) sample - 65536 else sample
                                audioSamples.add(signedSample * (1f / 32768f))

                                samplesProcessed++
                                i += stepSize

                                // Update progress less frequently for long audio
                                if (++progressCounter % 50000 == 0) {
                                    val conversionProgress = 30f + ((samplesProcessed.toFloat() / (sampleRate * 10)) * 60f).coerceAtMost(60f)
                                    onProgress(conversionProgress)
                                }
                            }
                        }

                        decoder.releaseOutputBuffer(outputIndex, false)

                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                            finished = true
                        }
                    }
                    outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        Log.d(TAG, "Output format changed: ${decoder.outputFormat}")
                    }
                }
            }

            onProgress(90f)
            Log.d(TAG, "Processed ${samplesProcessed} samples (${samplesProcessed / sampleRate.toFloat()} seconds)")

            val result = audioSamples.toFloatArray()

            val finalResult = if (sampleRate != 16000) {
                resampleTo16kHzOptimized(result, sampleRate)
            } else {
                result
            }

            onProgress(100f)
            Log.d(TAG, "Final audio samples: ${finalResult.size} (${finalResult.size / 16000f} seconds)")
            return finalResult

        } catch (e: Exception) {
            Log.e(TAG, "Error in unlimited M4A conversion", e)
            return floatArrayOf()
        } finally {
            try {
                decoder?.stop()
                decoder?.release()
            } catch (e: Exception) {
                Log.w(TAG, "Error releasing decoder", e)
            }
            extractor.release()
        }
    }

    // Updated preprocessing - REMOVED length limits
    private fun preprocessAudioUnlimited(audioData: FloatArray): FloatArray {
        if (audioData.size < MIN_AUDIO_LENGTH) {
            Log.d(TAG, "Audio too short: ${audioData.size} samples")
            return floatArrayOf()
        }

        Log.d(TAG, "Preprocessing unlimited audio: ${audioData.size} samples (${audioData.size / 16000f} seconds)")
        return audioData // Return full audio without limits
    }

    // Optimized resampling using linear interpolation
    private fun resampleTo16kHzOptimized(audioData: FloatArray, originalSampleRate: Int): FloatArray {
        if (originalSampleRate == 16000) return audioData

        val ratio = originalSampleRate.toDouble() / 16000.0
        val newSize = (audioData.size / ratio).toInt()
        val resampled = FloatArray(newSize)

        for (i in 0 until newSize) {
            val originalIndex = (i * ratio).toInt()
            if (originalIndex < audioData.size - 1) {
                val fraction = (i * ratio) - originalIndex
                val sample1 = audioData[originalIndex]
                val sample2 = audioData[originalIndex + 1]
                resampled[i] = sample1 + (sample2 - sample1) * fraction.toFloat()
            } else if (originalIndex < audioData.size) {
                resampled[i] = audioData[originalIndex]
            }
        }

        Log.d(TAG, "Resampled from $originalSampleRate Hz to 16000 Hz: ${audioData.size} -> ${resampled.size} samples")
        return resampled
    }

    // Quick audio validation
    private fun isAudioValid(audioData: FloatArray): Boolean {
        if (audioData.isEmpty()) return false

        val checkSize = minOf(1000, audioData.size)
        var sumSquares = 0.0
        var validSamples = 0

        for (i in 0 until checkSize) {
            val sample = audioData[i]
            if (!sample.isNaN() && !sample.isInfinite()) {
                sumSquares += sample * sample
                validSamples++
            }
        }

        if (validSamples < checkSize * 0.9) {
            Log.w(TAG, "Too many invalid samples: ${checkSize - validSamples}/$checkSize")
            return false
        }

        val rms = sqrt(sumSquares / validSamples).toFloat()
        Log.d(TAG, "Audio validation: RMS=$rms, valid samples=$validSamples/$checkSize")

        return true
    }

    fun stopCurrentTranscription() {
        if (isTranscribing) {
            Log.d(TAG, "Stopping current transcription")
            shouldRestart = true
            stopTranscription()
            Thread.sleep(100)
        }
    }

    fun release() {
        Log.d(TAG, "Releasing WhisperManager resources")
        stopCurrentTranscription()
        transcriptionExecutor.shutdown()

        try {
            if (!transcriptionExecutor.awaitTermination(3, TimeUnit.SECONDS)) {
                transcriptionExecutor.shutdownNow()
            }
        } catch (e: InterruptedException) {
            transcriptionExecutor.shutdownNow()
            Thread.currentThread().interrupt()
        }

        try {
            cleanup()
            isInitialized = false
        } catch (e: Exception) {
            Log.e(TAG, "Error during cleanup", e)
        }
    }
}