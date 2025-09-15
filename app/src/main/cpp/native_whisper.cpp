#include <jni.h>
#include <string>
#include <vector>
#include <android/log.h>
#include <mutex>
#include <atomic>
#include <cmath>
#include <chrono>
#include <thread>
#include <algorithm>
#include <cstring>
#include "whisper.h"

#define LOG_TAG "WhisperNative"
#define LOGD(...) __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)
#define LOGW(...) __android_log_print(ANDROID_LOG_WARN, LOG_TAG, __VA_ARGS__)

// Global whisper context
static struct whisper_context* ctx = nullptr;
static std::mutex whisper_mutex;
static std::atomic<bool> should_abort(false);
static std::atomic<bool> is_processing(false);

// Updated chunking params for unlimited transcription
static constexpr int DEFAULT_SAMPLE_RATE = 16000;
static constexpr int CHUNK_SECONDS = 30;      // Larger chunks for longer audio
static constexpr int OVERLAP_SECONDS = 2;     // Overlap for better continuity
// REMOVED: MAX_SECONDS limit - now unlimited

// Helper: fast validation (lightweight)
bool validateAudioDataFast(const float* audio, int length) {
    if (!audio || length <= 0) return false;
    int checkSize = std::min(1000, length);
    int valid_samples = 0;
    double sum_squares = 0.0;

    for (int i = 0; i < checkSize; ++i) {
        if (std::isnan(audio[i]) || std::isinf(audio[i])) continue;
        valid_samples++;
        sum_squares += audio[i] * audio[i];
    }

    if (valid_samples == 0) return false;
    double rms = std::sqrt(sum_squares / valid_samples);
    LOGD("Fast validation: checked=%d valid=%d RMS=%f", checkSize, valid_samples, rms);
    return valid_samples > checkSize * 0.7;
}

// Clean result efficiently
std::string cleanTranscriptionResultFast(const std::string& raw_result) {
    if (raw_result.empty()) return "";

    size_t start = raw_result.find_first_not_of(" \t\n\r\f\v");
    if (start == std::string::npos) return "";

    size_t end = raw_result.find_last_not_of(" \t\n\r\f\v");
    std::string cleaned = raw_result.substr(start, end - start + 1);

    size_t pos = 0;
    while ((pos = cleaned.find("  ", pos)) != std::string::npos) {
        cleaned.replace(pos, 2, " ");
        pos += 1;
    }

    return cleaned.length() < 2 ? "" : cleaned;
}

// Safe abort mechanism
void safeAbort() {
    should_abort.store(true);
    std::this_thread::sleep_for(std::chrono::milliseconds(10));
}

// Initialize whisper context from model path
extern "C" JNIEXPORT jboolean JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_initWhisper(JNIEnv *env, jobject thiz, jstring model_path) {
    std::unique_lock<std::mutex> lock(whisper_mutex);

    LOGD("Initializing whisper context (unlimited version)...");

    while (is_processing.load()) {
        lock.unlock();
        std::this_thread::sleep_for(std::chrono::milliseconds(50));
        lock.lock();
    }

    if (ctx) {
        LOGD("Existing context found - freeing");
        whisper_free(ctx);
        ctx = nullptr;
    }

    const char* path = env->GetStringUTFChars(model_path, nullptr);
    if (!path) {
        LOGE("Model path string invalid");
        return JNI_FALSE;
    }

    FILE* f = fopen(path, "rb");
    if (!f) {
        LOGE("Model file cannot be opened: %s", path);
        env->ReleaseStringUTFChars(model_path, path);
        return JNI_FALSE;
    }
    fclose(f);

    struct whisper_context_params cparams = whisper_context_default_params();
    cparams.use_gpu = false;

    ctx = whisper_init_from_file_with_params(path, cparams);
    env->ReleaseStringUTFChars(model_path, path);

    if (!ctx) {
        LOGE("whisper_init failed");
        return JNI_FALSE;
    }

    should_abort.store(false);
    is_processing.store(false);

    LOGD("Whisper initialized successfully for unlimited transcription");
    return JNI_TRUE;
}

// Core unlimited transcription function
extern "C" JNIEXPORT jstring JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_transcribeAudio(JNIEnv *env, jobject thiz, jfloatArray audio_data) {
    std::unique_lock<std::mutex> lock(whisper_mutex);

    LOGD("TranscribeAudio called (unlimited mode)");

    if (!ctx) {
        LOGE("Whisper context not initialized");
        return env->NewStringUTF("Error: Whisper not initialized");
    }

    if (!audio_data) {
        LOGE("Audio data is null");
        return env->NewStringUTF("Error: No audio data");
    }

    is_processing.store(true);
    should_abort.store(false);

    jsize length = env->GetArrayLength(audio_data);
    if (length <= 0) {
        is_processing.store(false);
        LOGE("Audio length zero");
        return env->NewStringUTF("");
    }

    // REMOVED: Length cap - now processes unlimited audio
    LOGD("Processing unlimited audio: %d samples (%.2f seconds)",
         (int)length, (float)length / DEFAULT_SAMPLE_RATE);

    jfloat* audio = env->GetFloatArrayElements(audio_data, nullptr);
    if (!audio) {
        is_processing.store(false);
        LOGE("Failed to access audio array elements");
        return env->NewStringUTF("Error: Failed to access audio data");
    }

    if (!validateAudioDataFast(audio, length)) {
        env->ReleaseFloatArrayElements(audio_data, audio, JNI_ABORT);
        is_processing.store(false);
        return env->NewStringUTF("Error: Invalid audio data");
    }

    // Build optimized params
    struct whisper_full_params base_params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
    base_params.translate = false;
    base_params.print_realtime = false;
    base_params.print_progress = false;
    base_params.print_timestamps = false;
    base_params.print_special = false;
    base_params.suppress_blank = true;
    base_params.suppress_non_speech_tokens = true;
    base_params.temperature = 0.0f;
    base_params.max_len = 48;
    base_params.greedy.best_of = 1;

    unsigned int hw = std::thread::hardware_concurrency();
    base_params.n_threads = std::min(6, std::max(1, (int)hw - 1)); // Allow more threads for longer audio

    LOGD("Using n_threads=%d (hardware_concurrency=%u)", base_params.n_threads, hw);

    // Updated chunking for unlimited audio
    const int chunk_samples = CHUNK_SECONDS * DEFAULT_SAMPLE_RATE;
    const int overlap_samples = OVERLAP_SECONDS * DEFAULT_SAMPLE_RATE;
    const int effective_chunk = chunk_samples - overlap_samples;

    std::string final_result;
    final_result.reserve(8192); // Larger buffer for longer transcriptions

    int total_processed = 0;
    int chunk_count = 0;
    auto total_start = std::chrono::high_resolution_clock::now();

    // Process in overlapping chunks for unlimited audio
    while (total_processed < length && !should_abort.load()) {
        chunk_count++;

        int chunk_start = std::max(0, total_processed - overlap_samples);
        int remaining = length - chunk_start;
        int current_chunk_size = std::min(chunk_samples, remaining);

        LOGD("Processing chunk %d: start=%d size=%d (%.1f%% complete)",
             chunk_count, chunk_start, current_chunk_size,
             (float)total_processed / length * 100.0f);

        auto chunk_start_time = std::chrono::high_resolution_clock::now();

        struct whisper_full_params chunk_params = base_params;

        int rc = whisper_full(ctx, chunk_params, audio + chunk_start, current_chunk_size);

        auto chunk_end_time = std::chrono::high_resolution_clock::now();
        auto chunk_ms = std::chrono::duration_cast<std::chrono::milliseconds>(chunk_end_time - chunk_start_time).count();

        LOGD("Chunk %d processed in %lld ms with result code: %d", chunk_count, chunk_ms, rc);

        if (rc != 0) {
            LOGE("whisper_full failed for chunk %d (rc=%d). Continuing with partial result.", chunk_count, rc);
            break;
        }

        if (should_abort.load()) {
            LOGD("Processing aborted by user request");
            break;
        }

        // Extract segments from this chunk
        int n_segments = whisper_full_n_segments(ctx);
        LOGD("Chunk %d produced %d segments", chunk_count, n_segments);

        for (int i = 0; i < n_segments; ++i) {
            if (should_abort.load()) break;

            const char* seg_text = whisper_full_get_segment_text(ctx, i);
            if (!seg_text || strlen(seg_text) == 0) continue;

            std::string segment_text = seg_text;

            // Enhanced deduplication for overlapping chunks
            if (!final_result.empty() && segment_text.length() > 5) {
                size_t result_len = final_result.length();
                if (result_len > 30) {
                    // Look for overlap with the end of the previous result
                    std::string tail = final_result.substr(std::max(0, (int)result_len - 50));

                    // Find common substring to avoid duplication
                    size_t overlap_pos = segment_text.find(tail.substr(tail.length() / 2));
                    if (overlap_pos != std::string::npos && overlap_pos < 20) {
                        segment_text = segment_text.substr(overlap_pos + tail.length() / 2);
                    }
                }
            }

            if (!segment_text.empty()) {
                if (!final_result.empty()) {
                    final_result += " ";
                }
                final_result += segment_text;
            }
        }

        // Move to next effective chunk position
        total_processed += effective_chunk;

        // Log progress for long audio
        float progress = (float)total_processed / (float)length * 100.0f;
        LOGD("Progress: %.1f%% (%d/%d samples, chunk %d)",
             progress, total_processed, length, chunk_count);
    }

    auto total_end = std::chrono::high_resolution_clock::now();
    auto total_ms = std::chrono::duration_cast<std::chrono::milliseconds>(total_end - total_start).count();

    LOGD("Total transcription time: %lld ms for %.2f seconds of audio",
         total_ms, (float)length / DEFAULT_SAMPLE_RATE);
    LOGD("Speed: %.2fx realtime",
         ((double)(length) / (double)DEFAULT_SAMPLE_RATE) / ((double)total_ms / 1000.0));
    LOGD("Processed %d chunks total", chunk_count);

    env->ReleaseFloatArrayElements(audio_data, audio, JNI_ABORT);
    is_processing.store(false);

    std::string cleaned = cleanTranscriptionResultFast(final_result);
    LOGD("Final result length: %zu chars", cleaned.length());

    return env->NewStringUTF(cleaned.c_str());
}

// Transcribe with callbacks (unlimited version)
extern "C" JNIEXPORT jstring JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_transcribeAudioWithCallbacks(
        JNIEnv *env, jobject thiz, jfloatArray audio_data, jstring language, jobject callback, jint num_threads) {

    std::unique_lock<std::mutex> lock(whisper_mutex);

    LOGD("transcribeAudioWithCallbacks called (unlimited version)");

    if (!ctx) {
        LOGE("Whisper context not initialized");
        return env->NewStringUTF("Error: Whisper not initialized");
    }

    if (!audio_data) {
        LOGE("Audio data is null");
        return env->NewStringUTF("Error: No audio data");
    }

    is_processing.store(true);
    should_abort.store(false);

    jsize length = env->GetArrayLength(audio_data);
    if (length <= 0) {
        is_processing.store(false);
        return env->NewStringUTF("");
    }

    // REMOVED: Length cap - now processes unlimited audio
    LOGD("Processing unlimited callback audio: %d samples (%.2f seconds)",
         (int)length, (float)length / DEFAULT_SAMPLE_RATE);

    jfloat* audio = env->GetFloatArrayElements(audio_data, nullptr);
    if (!audio) {
        is_processing.store(false);
        LOGE("Failed to get audio array elements");
        return env->NewStringUTF("Error: Failed to access audio data");
    }

    const char* lang_str = nullptr;
    if (language) {
        lang_str = env->GetStringUTFChars(language, nullptr);
    }

    // Get callback method IDs if callback provided
    struct CallbackInfo {
        JNIEnv* env;
        jobject callback;
        jmethodID onNewSegment;
        jmethodID onProgress;
        jmethodID onComplete;
        bool valid;
    } cb = {env, callback, nullptr, nullptr, nullptr, false};

    if (callback) {
        jclass cls = env->GetObjectClass(callback);
        if (cls) {
            cb.onNewSegment = env->GetMethodID(cls, "onNewSegment", "(JJLjava/lang/String;)V");
            cb.onProgress = env->GetMethodID(cls, "onProgress", "(I)V");
            cb.onComplete = env->GetMethodID(cls, "onComplete", "()V");
            cb.valid = (cb.onProgress != nullptr);
        }
    }

    // Build params
    struct whisper_full_params base_params = whisper_full_default_params(WHISPER_SAMPLING_GREEDY);
    base_params.translate = false;
    base_params.print_realtime = false;
    base_params.print_progress = false;
    base_params.print_timestamps = false;
    base_params.print_special = false;
    base_params.suppress_blank = true;
    base_params.suppress_non_speech_tokens = true;
    base_params.temperature = 0.0f;
    base_params.max_len = 48;
    base_params.greedy.best_of = 1;

    int threads = (num_threads > 0 && num_threads <= 8) ? num_threads :
                  std::min(6, std::max(1, (int)std::thread::hardware_concurrency()));
    base_params.n_threads = threads;

    if (lang_str) {
        base_params.language = lang_str;
    }

    // Process in larger chunks for unlimited audio
    const int chunk_samples = CHUNK_SECONDS * DEFAULT_SAMPLE_RATE;
    const int overlap_samples = OVERLAP_SECONDS * DEFAULT_SAMPLE_RATE;
    const int effective_chunk = chunk_samples - overlap_samples;

    std::string stitched;
    stitched.reserve(8192); // Larger buffer for unlimited audio

    int pos = 0;
    int chunk_num = 0;

    // Initial progress callback
    if (cb.valid && cb.onProgress) {
        env->CallVoidMethod(cb.callback, cb.onProgress, 5);
    }

    while (pos < length && !should_abort.load()) {
        chunk_num++;

        // Calculate chunk boundaries with overlap
        int chunk_start = std::max(0, pos - overlap_samples);
        int remain = length - chunk_start;
        int cur_len = std::min(chunk_samples, remain);

        LOGD("Processing callback chunk %d: start=%d len=%d (%.1f%% complete)",
             chunk_num, chunk_start, cur_len, (float)pos / length * 100.0f);

        int rc = whisper_full(ctx, base_params, audio + chunk_start, cur_len);

        if (rc != 0) {
            LOGE("whisper_full failed with rc=%d on chunk %d", rc, chunk_num);
            break;
        }

        if (should_abort.load()) {
            LOGD("Processing aborted during callback transcription");
            break;
        }

        // Process segments with enhanced deduplication
        int n_segments = whisper_full_n_segments(ctx);
        for (int i = 0; i < n_segments && !should_abort.load(); ++i) {
            const char* seg_text = whisper_full_get_segment_text(ctx, i);
            if (!seg_text) continue;

            std::string s = seg_text;

            // Enhanced deduplication for overlapping chunks
            if (!s.empty() && !stitched.empty() && chunk_num > 1) {
                size_t stitched_len = stitched.length();
                if (stitched_len > 30) {
                    std::string tail = stitched.substr(std::max(0, (int)stitched_len - 40));
                    size_t overlap_pos = s.find(tail.substr(tail.length() / 2));
                    if (overlap_pos != std::string::npos && overlap_pos < 15) {
                        s = s.substr(overlap_pos + tail.length() / 2);
                    }
                }
            }

            if (!s.empty()) {
                if (!stitched.empty()) stitched += " ";
                stitched += s;

                // Callback for new segment
                if (cb.valid && cb.onNewSegment) {
                    jstring jtext = env->NewStringUTF(s.c_str());
                    int64_t t0 = whisper_full_get_segment_t0(ctx, i);
                    int64_t t1 = whisper_full_get_segment_t1(ctx, i);
                    env->CallVoidMethod(cb.callback, cb.onNewSegment, (jlong)t0, (jlong)t1, jtext);
                    env->DeleteLocalRef(jtext);
                }
            }
        }

        // Update progress
        if (cb.valid && cb.onProgress) {
            int progress = 10 + (int)(((double)pos / (double)length) * 85);
            env->CallVoidMethod(cb.callback, cb.onProgress, progress);
        }

        pos += effective_chunk; // Move to next effective position
    }

    env->ReleaseFloatArrayElements(audio_data, audio, JNI_ABORT);
    if (lang_str) env->ReleaseStringUTFChars(language, lang_str);

    // Final callbacks
    if (cb.valid) {
        if (cb.onProgress) env->CallVoidMethod(cb.callback, cb.onProgress, 100);
        if (cb.onComplete) env->CallVoidMethod(cb.callback, cb.onComplete);
    }

    is_processing.store(false);

    std::string cleaned = cleanTranscriptionResultFast(stitched);
    LOGD("Final callback result: %zu chars from %d chunks", cleaned.length(), chunk_num);

    return env->NewStringUTF(cleaned.c_str());
}

// Stop transcription (improved)
extern "C" JNIEXPORT void JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_stopTranscription(JNIEnv *env, jobject thiz) {
    LOGD("stopTranscription called - setting abort flag");
    safeAbort();
}

// Reset abort (improved)
extern "C" JNIEXPORT void JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_resetAbort(JNIEnv *env, jobject thiz) {
    LOGD("resetAbort called - clearing abort flag");
    should_abort.store(false);
}

// Cleanup
extern "C" JNIEXPORT void JNICALL
Java_com_anoweb_voice2notes_whisper_WhisperManager_cleanup(JNIEnv *env, jobject thiz) {
    std::unique_lock<std::mutex> lock(whisper_mutex);

    LOGD("cleanup called - stopping all processing");
    should_abort.store(true);

    // Wait for processing to complete
    while (is_processing.load()) {
        lock.unlock();
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
        lock.lock();
    }

    if (ctx) {
        whisper_free(ctx);
        ctx = nullptr;
        LOGD("Whisper context freed");
    }

    is_processing.store(false);
}