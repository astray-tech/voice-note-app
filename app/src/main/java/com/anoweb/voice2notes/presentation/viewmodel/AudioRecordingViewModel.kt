package com.anoweb.voice2notes.presentation.viewmodel

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.anoweb.voice2notes.data.manager.AudioPlayerManager
import com.anoweb.voice2notes.data.manager.AudioRecordingManager
import com.anoweb.voice2notes.data.manager.PermissionManager
import com.anoweb.voice2notes.data.model.AudioRecordingUiState
import com.anoweb.voice2notes.data.model.DeletedFile
import com.anoweb.voice2notes.data.model.Folder
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.model.ImportState
import com.anoweb.voice2notes.domain.model.ImportingFileInfo
import com.anoweb.voice2notes.domain.model.RecordingCompletionState
import com.anoweb.voice2notes.domain.model.TranscriptionState
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import com.anoweb.voice2notes.domain.usecase.*
import com.anoweb.voice2notes.domain.usecase.DeleteRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.ExportRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.GetAllRecordingsUseCase
import com.anoweb.voice2notes.domain.usecase.ImportAudioFileUseCase
import com.anoweb.voice2notes.domain.usecase.SaveRecordingUseCase
import com.anoweb.voice2notes.domain.usecase.TranscribeAudioUseCase
import com.anoweb.voice2notes.presentation.ui.recording.VoiceRecording
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

/**
 * Author: Mahmood Ahmad
 */


@HiltViewModel
class AudioRecordingViewModel @Inject constructor(
    private val audioRecordingManager: AudioRecordingManager,
    private val permissionManager: PermissionManager,
    private val saveRecordingUseCase: SaveRecordingUseCase,
    private val getAllRecordingsUseCase: GetAllRecordingsUseCase,
    private val deleteRecordingUseCase: DeleteRecordingUseCase,
    private val transcribeAudioUseCase: TranscribeAudioUseCase,
    private val repository: AudioRecordingRepository,
    private val exportRecordingUseCase: ExportRecordingUseCase,
    private val importAudioFileUseCase: ImportAudioFileUseCase,
    private val createFolderUseCase: CreateFolderUseCase,
    private val getAllFoldersUseCase: GetAllFoldersUseCase,
    private val moveRecordingsToFolderUseCase: MoveRecordingsToFolderUseCase,
    private val deleteFolderUseCase: DeleteFolderUseCase,
) : ViewModel()
{

    private val _uiState = MutableStateFlow(AudioRecordingUiState())
    val uiState: StateFlow<AudioRecordingUiState> = _uiState.asStateFlow()

    private val _transcriptionState = MutableStateFlow(TranscriptionState())
    val transcriptionState: StateFlow<TranscriptionState> = _transcriptionState.asStateFlow()

    private val _recordingCompletionState = MutableStateFlow(RecordingCompletionState())
    val recordingCompletionState: StateFlow<RecordingCompletionState> = _recordingCompletionState.asStateFlow()

    private val _selectedRecording = MutableStateFlow<AudioRecording?>(null)
    val selectedRecording: StateFlow<AudioRecording?> = _selectedRecording.asStateFlow()
    private val audioPlayerManager: AudioPlayerManager by lazy { AudioPlayerManager() }

    private val _deletedFiles = MutableStateFlow<List<DeletedFile>>(emptyList())
    val deletedFiles: StateFlow<List<DeletedFile>> = _deletedFiles.asStateFlow()

    private val _importState = MutableStateFlow(ImportState())
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    private var durationUpdateJob: Job? = null

    private val _folders = MutableStateFlow<List<Folder>>(emptyList())
    val folders: StateFlow<List<Folder>> = _folders.asStateFlow()

    private val _selectedFolderId = MutableStateFlow<Long?>(null)
    val selectedFolderId: StateFlow<Long?> = _selectedFolderId.asStateFlow()
    private val _isLoadingFiles = MutableStateFlow(false)
    val isLoadingFiles: StateFlow<Boolean> = _isLoadingFiles.asStateFlow()


    init {
        observeRecordingState()
        observeRecordingDuration()
        loadSavedRecordings()
        observePlaybackState()
        loadDeletedFiles() // Add this line - it was missing!
        loadFolders()
        scheduleCleanupOldFiles()
    }

    private fun observeRecordingState() {
        viewModelScope.launch {
            audioRecordingManager.recordingState.collect { state ->
                _uiState.value = _uiState.value.copy(
                    recordingState = state,
                    isRecording = state == AudioRecordingManager.RecordingState.RECORDING,
                    isPaused = state == AudioRecordingManager.RecordingState.PAUSED,
                    recordingSaved = false
                )

                when (state) {
                    AudioRecordingManager.RecordingState.RECORDING -> {
                        startDurationUpdates()
                    }
                    AudioRecordingManager.RecordingState.PAUSED -> {
                        stopDurationUpdates()
                    }
                    AudioRecordingManager.RecordingState.STOPPED,
                    AudioRecordingManager.RecordingState.IDLE -> {
                        stopDurationUpdates()
                        if (state == AudioRecordingManager.RecordingState.IDLE) {
                            _uiState.value = _uiState.value.copy(duration = 0L)
                        }
                    }
                }
            }
        }
    }

    private fun observeRecordingDuration() {
        viewModelScope.launch {
            audioRecordingManager.recordingDuration.collect { duration ->
                _uiState.value = _uiState.value.copy(duration = duration)
            }
        }
    }

    private fun loadSavedRecordings() {
        viewModelScope.launch {
            _isLoadingFiles.value = true
            _uiState.value = _uiState.value.copy(isLoading = true)

            getAllRecordingsUseCase().collect { recordings ->
                _uiState.value = _uiState.value.copy(
                    savedRecordings = recordings,
                    isLoading = false
                )
                _isLoadingFiles.value = false
            }
        }
    }

    fun startRecording() {
        if (!permissionManager.hasAllPermissions()) {
            _uiState.value = _uiState.value.copy(
                error = "Microphone permission required"
            )
            return
        }

        audioRecordingManager.startRecording()
            .onSuccess { message ->
                _uiState.value = _uiState.value.copy(error = null)
            }
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to start recording"
                )
            }
    }

    fun pauseRecording() {
        audioRecordingManager.pauseRecording()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to pause recording"
                )
            }
    }

    fun resumeRecording() {
        audioRecordingManager.resumeRecording()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to resume recording"
                )
            }
    }

    fun stopRecording() {
        audioRecordingManager.stopRecording()
            .onSuccess { filePath ->
                _uiState.value = _uiState.value.copy(
                    lastRecordingPath = filePath,
                    error = null
                )
                saveRecordingToDatabase(filePath)
            }
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to stop recording"
                )
            }
    }

    fun cancelRecording() {
        audioRecordingManager.cancelRecording()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to cancel recording"
                )
            }
    }

    // Main function for save button - stops recording and prepares for navigation
    fun stopAndSaveWithTranscription(
        title: String = "New File",
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList(),
        folderId: Long? = null // Allow specifying folder
    ) {
        viewModelScope.launch {
            Log.d("AudioRecordingViewModel", "Starting stopAndSaveWithTranscription")

            audioRecordingManager.stopRecording()
                .onSuccess { filePath ->
                    Log.d("AudioRecordingViewModel", "Recording stopped successfully, file: $filePath")

                    _uiState.value = _uiState.value.copy(
                        lastRecordingPath = filePath,
                        error = null,
                        isLoading = true
                    )

                    // Use provided folder ID or current selected folder
                    val targetFolderId = folderId ?: _selectedFolderId.value ?: run {
                        val defaultFolder = _folders.value.find { it.isDefault }
                        defaultFolder?.id ?: 1L
                    }

                    saveRecordingUseCase(
                        filePath = filePath,
                        duration = _uiState.value.duration,
                        customTitle = title,
                        isImportant = isImportant,
                        notes = notes,
                        tags = tags,
                        folderId = targetFolderId
                    ).onSuccess { recordingId ->
                        Log.d("AudioRecordingViewModel", "Recording saved with ID: $recordingId")

                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            recordingSaved = true,
                            error = null
                        )

                        _recordingCompletionState.value = RecordingCompletionState(
                            recordingId = recordingId,
                            shouldStartTranscription = true,
                            filePath = filePath,
                            shouldNavigateToMain = true
                        )

                        Log.d("AudioRecordingViewModel", "RecordingCompletionState set: $recordingId")
                    }.onFailure { error ->
                        Log.e("AudioRecordingViewModel", "Failed to save recording", error)
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Failed to save recording: ${error.message}"
                        )
                    }
                }
                .onFailure { error ->
                    Log.e("AudioRecordingViewModel", "Failed to stop recording", error)
                    _uiState.value = _uiState.value.copy(
                        error = error.message ?: "Failed to stop recording"
                    )
                }
        }
    }
    // Function to start transcription (called from MainScreen)
    fun startTranscription(recordingId: Long) {
        viewModelScope.launch {
            Log.d("AudioRecordingViewModel", "=== STARTING TRANSCRIPTION ===")
            Log.d("AudioRecordingViewModel", "Recording ID: $recordingId")
            Log.d("AudioRecordingViewModel", "Timestamp: ${System.currentTimeMillis()}")

            // Set initial state immediately
            _transcriptionState.value = TranscriptionState(
                isTranscribing = true,
                progress = 0f,
                recordingId = recordingId,
                showDialog = true,
                isCompleted = false,
                error = null,
                transcription = ""
            )

            // Small delay to ensure UI is updated
            delay(50)

            try {
                // Create a dedicated coroutine for transcription to prevent blocking
                val transcriptionJob = async(Dispatchers.IO) {
                    transcribeAudioUseCase(recordingId) { progress ->
                        // Run progress updates on Main dispatcher to ensure UI updates
                        launch(Dispatchers.Main) {
                            val currentState = _transcriptionState.value

                            // Only update if transcription is still in progress
                            if (currentState.isTranscribing && !currentState.isCompleted) {
                                // Ensure progress never goes backwards and is bounded
                                val clampedProgress = progress.coerceIn(0f, 100f)
                                val newProgress = maxOf(currentState.progress, clampedProgress)

                                Log.d("AudioRecordingViewModel",
                                    "Progress update: ${currentState.progress}% -> ${newProgress}% (raw: ${progress}%)")

                                _transcriptionState.value = currentState.copy(
                                    progress = newProgress,
                                    showDialog = true,
                                    isTranscribing = newProgress < 100f
                                )

                                // Log significant progress milestones
                                if (newProgress.toInt() % 10 == 0 && newProgress > currentState.progress + 5) {
                                    Log.i("AudioRecordingViewModel", "Transcription ${newProgress.toInt()}% complete")
                                }
                            }
                        }
                    }
                }

                // Wait for transcription with timeout
                val result = withTimeoutOrNull(300000) { // 5 minute timeout
                    transcriptionJob.await()
                }

                if (result == null) {
                    Log.e("AudioRecordingViewModel", "Transcription timed out after 5 minutes")
                    _transcriptionState.value = _transcriptionState.value.copy(
                        isTranscribing = false,
                        progress = 0f,
                        error = "Transcription timed out. Please try with a shorter audio file.",
                        isCompleted = false,
                        showDialog = true,
                        transcription = ""
                    )
                    return@launch
                }

                result.onSuccess { transcription ->
                    Log.d("AudioRecordingViewModel", "=== TRANSCRIPTION COMPLETED ===")
                    Log.d("AudioRecordingViewModel", "Recording ID: $recordingId")
                    Log.d("AudioRecordingViewModel", "Transcription length: ${transcription.length} characters")

                    if (transcription.isNotEmpty()) {
                        if (transcription.length <= 500) {
                            Log.d("AudioRecordingViewModel", "Transcription content: '$transcription'")
                        } else {
                            Log.d("AudioRecordingViewModel", "Transcription preview: '${transcription.take(200)}...'")
                        }
                    } else {
                        Log.w("AudioRecordingViewModel", "Transcription completed but result is empty")
                    }

                    // Set final completed state
                    _transcriptionState.value = _transcriptionState.value.copy(
                        isTranscribing = false,
                        progress = 100f,
                        transcription = transcription,
                        isCompleted = true,
                        showDialog = true, // Keep dialog open for user review
                        error = null
                    )

                    Log.d("AudioRecordingViewModel", "Transcription state updated to completed")

                }.onFailure { error ->
                    Log.e("AudioRecordingViewModel", "=== TRANSCRIPTION FAILED ===")
                    Log.e("AudioRecordingViewModel", "Recording ID: $recordingId")
                    Log.e("AudioRecordingViewModel", "Error: ${error.message}", error)

                    val errorMessage = when {
                        error.message?.contains("not found") == true -> "Recording file not found"
                        error.message?.contains("initialize") == true -> "Failed to initialize transcription engine"
                        error.message?.contains("timeout") == true -> "Transcription timed out"
                        error.message?.contains("empty") == true -> "Audio file appears to be empty or corrupted"
                        else -> error.message ?: "Unknown transcription error"
                    }

                    _transcriptionState.value = _transcriptionState.value.copy(
                        isTranscribing = false,
                        progress = 0f,
                        error = errorMessage,
                        isCompleted = false,
                        showDialog = true,
                        transcription = ""
                    )
                }

            } catch (e: Exception) {
                Log.e("AudioRecordingViewModel", "=== TRANSCRIPTION EXCEPTION ===", e)
                Log.e("AudioRecordingViewModel", "Recording ID: $recordingId")
                Log.e("AudioRecordingViewModel", "Exception: ${e.message}")

                val errorMessage = when (e) {
                    is TimeoutCancellationException -> "Transcription timed out"
                    is CancellationException -> "Transcription was cancelled"
                    else -> e.message ?: "Unexpected error during transcription"
                }

                _transcriptionState.value = _transcriptionState.value.copy(
                    isTranscribing = false,
                    progress = 0f,
                    error = errorMessage,
                    isCompleted = false,
                    showDialog = true,
                    transcription = ""
                )
            }
        }
    }

    fun dismissTranscriptionDialog() {
        Log.d("AudioRecordingViewModel", "Dismissing transcription dialog")
        Log.d("AudioRecordingViewModel", "Current transcription content: ${_transcriptionState.value.transcription}")

        // Hide the dialog and reset the state completely
        val currentTranscription = _transcriptionState.value.transcription
        val currentRecordingId = _transcriptionState.value.recordingId

        // Log the final transcription before clearing
        if (currentTranscription.isNotEmpty()) {
            Log.d("AudioRecordingViewModel", "=== FINAL TRANSCRIPTION BEFORE DISMISS ===")
            Log.d("AudioRecordingViewModel", "Recording ID: $currentRecordingId")
            Log.d("AudioRecordingViewModel", "Length: ${currentTranscription.length}")
            Log.d("AudioRecordingViewModel", "Content: $currentTranscription")
            Log.d("AudioRecordingViewModel", "=== END FINAL TRANSCRIPTION ===")
        }

        // Reset to initial state
        _transcriptionState.value = TranscriptionState()
    }

    fun clearRecordingCompletionState() {
        Log.d("AudioRecordingViewModel", "Clearing RecordingCompletionState")
        _recordingCompletionState.value = RecordingCompletionState()
    }

    fun clearTranscriptionState() {
        Log.d("AudioRecordingViewModel", "Clearing transcription state")

        // Log what we're about to clear
        if (_transcriptionState.value.transcription.isNotEmpty()) {
            Log.d("AudioRecordingViewModel", "=== CLEARING TRANSCRIPTION STATE ===")
            Log.d("AudioRecordingViewModel", "Recording ID: ${_transcriptionState.value.recordingId}")
            Log.d("AudioRecordingViewModel", "Transcription being cleared: ${_transcriptionState.value.transcription}")
            Log.d("AudioRecordingViewModel", "=== END CLEARING ===")
        }

        _transcriptionState.value = TranscriptionState()
    }
    // Legacy functions (keeping for backward compatibility)
    private fun saveRecordingToDatabase(
        filePath: String,
        customTitle: String? = null,
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            // Get current selected folder or default folder
            val folderId = _selectedFolderId.value ?: run {
                val defaultFolder = _folders.value.find { it.isDefault }
                defaultFolder?.id ?: 1L
            }

            saveRecordingUseCase(
                filePath = filePath,
                duration = _uiState.value.duration,
                customTitle = customTitle,
                isImportant = isImportant,
                notes = notes,
                tags = tags,
                folderId = folderId // Pass folder ID
            ).onSuccess { recordingId ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    recordingSaved = true,
                    error = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to save recording: ${error.message}"
                )
            }
        }
    }


    fun saveWithCustomDetails(
        title: String,
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList()
    ) {
        val filePath = _uiState.value.lastRecordingPath
        if (filePath != null) {
            saveRecordingToDatabase(filePath, title, isImportant, notes, tags)
        }
    }

    fun stopAndSaveWithCustomDetails(
        title: String,
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList()
    ) {
        audioRecordingManager.stopRecording()
            .onSuccess { filePath ->
                _uiState.value = _uiState.value.copy(
                    lastRecordingPath = filePath,
                    error = null
                )
                saveRecordingToDatabase(filePath, title, isImportant, notes, tags)
            }
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message ?: "Failed to stop recording"
                )
            }
    }

    fun deleteRecording(recording: AudioRecording) {
        viewModelScope.launch {
            deleteRecordingUseCase(recording.id)
                .onSuccess {
                    // Recording will be automatically removed from the list via the Flow
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to delete recording: ${error.message}"
                    )
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun startDurationUpdates() {
        durationUpdateJob?.cancel()
        durationUpdateJob = viewModelScope.launch {
            while (true) {
                audioRecordingManager.updateDuration()
                delay(100) // Update every 100ms
            }
        }
    }

    private fun stopDurationUpdates() {
        durationUpdateJob?.cancel()
        durationUpdateJob = null
    }

    override fun onCleared() {
        super.onCleared()
        audioRecordingManager.release()
        audioPlayerManager.release() // Add this line
        durationUpdateJob?.cancel()
    }

    fun loadRecording(recordingId: Long) {
        viewModelScope.launch {
            try {
                val recording = repository.getRecordingById(recordingId)
                _selectedRecording.value = recording
            } catch (e: Exception) {
                // Handle error
                _selectedRecording.value = null
            }
        }
    }
    fun getRecordingNotes(recordingId: Long): List<VoiceRecording> {
        val recording = _selectedRecording.value
        return if (recording != null && recording.id == recordingId) {
            val notes = recording.notes?.takeIf { it.isNotBlank() } ?: ""
            if (notes.isEmpty()) {
                emptyList()
            } else {
                // Return a single VoiceRecording with all the notes
                listOf(
                    VoiceRecording(
                        id = 0,
                        speaker = "Unknown Speaker",
                        duration = formatDuration(recording.duration),
                        transcript = notes.trim(),
                        isStarred = recording.isImportant
                    )
                )
            }
        } else {
            emptyList()
        }
    }


    private fun observePlaybackState() {
        viewModelScope.launch {
            audioPlayerManager.playbackState.collect { state ->
                _uiState.value = _uiState.value.copy(playbackState = state)
            }
        }

        viewModelScope.launch {
            audioPlayerManager.currentPositionFlow.collect { position ->
                val duration = _uiState.value.playbackDuration
                val progress = if (duration > 0) position.toFloat() / duration else 0f
                _uiState.value = _uiState.value.copy(
                    currentPlaybackPosition = position,
                    playbackProgress = progress
                )
            }
        }

        viewModelScope.launch {
            audioPlayerManager.durationFlow.collect { duration ->
                _uiState.value = _uiState.value.copy(playbackDuration = duration)
            }
        }
    }

    // Add these functions to your ViewModel:
    fun playCurrentRecording() {
        val recording = _selectedRecording.value
        if (recording != null) {
            playRecording(recording.filePath)
        }
    }

    fun playRecording(filePath: String) {
        audioPlayerManager.playAudio(filePath)
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to play audio: ${error.message}"
                )
            }
    }

    fun pausePlayback() {
        audioPlayerManager.pauseAudio()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to pause audio: ${error.message}"
                )
            }
    }

    fun resumePlayback() {
        audioPlayerManager.resumeAudio()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to resume audio: ${error.message}"
                )
            }
    }

    fun stopPlayback() {
        audioPlayerManager.stopAudio()
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to stop audio: ${error.message}"
                )
            }
    }

    fun seekTo(position: Int) {
        audioPlayerManager.seekTo(position)
            .onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = "Failed to seek audio: ${error.message}"
                )
            }
    }

    fun renameRecording(recordingId: Long, newName: String) {
        viewModelScope.launch {
            try {
                // Get the current recording
                val currentRecording = repository.getRecordingById(recordingId)
                if (currentRecording != null) {
                    // Create updated recording with new title
                    val updatedRecording = currentRecording.copy(title = newName.trim())

                    // Update in database
                    repository.updateRecording(updatedRecording)

                    // Update selected recording if it's the one being renamed
                    if (_selectedRecording.value?.id == recordingId) {
                        _selectedRecording.value = updatedRecording
                    }

                    Log.d("AudioRecordingViewModel", "Successfully renamed recording $recordingId to: $newName")
                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Recording not found"
                    )
                    Log.e("AudioRecordingViewModel", "Recording with ID $recordingId not found for rename")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to rename recording: ${e.message}"
                )
                Log.e("AudioRecordingViewModel", "Failed to rename recording", e)
            }
        }
    }

    private fun showExportSuccess(message: String) {
        // You can implement a snackbar or toast here
        // For now, we'll just clear any error state
        _uiState.value = _uiState.value.copy(error = null)
    }

    private fun loadDeletedFiles() {
        viewModelScope.launch {
            repository.getAllDeletedFiles().collect { deletedFiles ->
                _deletedFiles.value = deletedFiles
            }
        }
    }

    fun restoreRecording(id: Long) {
        viewModelScope.launch {
            try {
                repository.restoreFromTrash(id)
                // Show success message
                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to restore recording: ${e.message}"
                )
            }
        }
    }

    fun permanentlyDeleteRecording(id: Long) {
        viewModelScope.launch {
            try {
                repository.permanentlyDelete(id)
                // Show success message
                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to delete recording permanently: ${e.message}"
                )
            }
        }
    }

    fun restoreMultipleRecordings(ids: List<Long>) {
        viewModelScope.launch {
            try {
                ids.forEach { id ->
                    repository.restoreFromTrash(id)
                }
                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to restore recordings: ${e.message}"
                )
            }
        }
    }

    fun permanentlyDeleteMultiple(ids: List<Long>) {
        viewModelScope.launch {
            try {
                ids.forEach { id ->
                    repository.permanentlyDelete(id)
                }
                _uiState.value = _uiState.value.copy(
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to delete recordings permanently: ${e.message}"
                )
            }
        }
    }

    private fun scheduleCleanupOldFiles() {
        viewModelScope.launch {
            // Run cleanup every day
            while (true) {
                delay(24 * 60 * 60 * 1000L) // 24 hours
                try {
                    repository.cleanupOldDeletedFiles()
                } catch (e: Exception) {
                    Log.e("AudioRecordingViewModel", "Failed to cleanup old files", e)
                }
            }
        }
    }

    fun importAudioFiles(uris: List<Uri>, context: Context) {
        if (uris.isEmpty()) return

        viewModelScope.launch {
            _importState.value = ImportState(
                isImporting = true,
                totalImports = uris.size,
                importingFiles = uris.mapIndexed { index, uri ->
                    ImportingFileInfo(
                        fileName = getFileNameFromUri(uri, context) ?: "Audio File ${index + 1}"
                    )
                }
            )

            var completedCount = 0
            val updatedFiles = mutableListOf<ImportingFileInfo>()

            uris.forEachIndexed { index, uri ->
                try {
                    val fileName = getFileNameFromUri(uri, context) ?: "Audio File ${index + 1}"

                    // Update progress for current file
                    updateImportingFileProgress(index, 0.1f)

                    // Import the file
                    importAudioFileUseCase(uri, context).onSuccess { recordingId ->
                        completedCount++

                        // Mark file as completed
                        updateImportingFileProgress(index, 1.0f, true, recordingId)

                        _importState.value = _importState.value.copy(
                            completedImports = completedCount,
                            importProgress = completedCount.toFloat() / uris.size
                        )

                        // Keep the file in the list for a bit to show completion
                        delay(1000)

                    }.onFailure { error ->
                        Log.e("AudioRecordingViewModel", "Import failed for file: $fileName", error)
                        updateImportingFileProgress(index, 0f, false, null, error.message)
                    }

                } catch (e: Exception) {
                    Log.e("AudioRecordingViewModel", "Exception during import", e)
                }
            }

            // Wait a bit then clear completed imports
            delay(2000)
            _importState.value = ImportState()
        }
    }

    private fun updateImportingFileProgress(
        index: Int,
        progress: Float,
        isCompleted: Boolean = false,
        recordingId: Long? = null,
        error: String? = null
    ) {
        val currentFiles = _importState.value.importingFiles.toMutableList()
        if (index < currentFiles.size) {
            currentFiles[index] = currentFiles[index].copy(
                progress = progress,
                isCompleted = isCompleted,
                recordingId = recordingId
            )
            _importState.value = _importState.value.copy(
                importingFiles = currentFiles,
                error = error
            )
        }
    }

    private fun getFileNameFromUri(uri: Uri, context: Context): String? {
        return when (uri.scheme) {
            "content" -> {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) cursor.getString(nameIndex) else null
                    } else null
                }
            }
            "file" -> File(uri.path!!).name
            else -> null
        }
    }

    fun clearImportState() {
        _importState.value = ImportState()
    }
    fun resetNavigationState() {
        Log.d("AudioRecordingViewModel", "Resetting navigation state")
        _recordingCompletionState.value = RecordingCompletionState()
    }

    // Also add this function to properly handle navigation completion
    fun onNavigationCompleted() {
        Log.d("AudioRecordingViewModel", "Navigation completed, resetting completion state")
        _recordingCompletionState.value = _recordingCompletionState.value.copy(
            shouldNavigateToMain = false
        )
    }

    private fun loadFolders() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            getAllFoldersUseCase().collect { folders ->
                _folders.value = folders
                // Set default folder as selected if none is selected
                if (_selectedFolderId.value == null && folders.isNotEmpty()) {
                    val defaultFolder = folders.find { it.isDefault }
                    _selectedFolderId.value = defaultFolder?.id ?: folders.first().id
                }
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun createFolder(folderName: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            createFolderUseCase(folderName)
                .onSuccess { folderId ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    Log.d("AudioRecordingViewModel", "Folder created successfully with ID: $folderId")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to create folder: ${error.message}"
                    )
                    Log.e("AudioRecordingViewModel", "Failed to create folder", error)
                }
        }
    }

    fun moveRecordingsToFolder(recordingIds: List<Long>, folderId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            moveRecordingsToFolderUseCase(recordingIds, folderId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    Log.d("AudioRecordingViewModel", "Successfully moved ${recordingIds.size} recordings to folder $folderId")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to move recordings: ${error.message}"
                    )
                    Log.e("AudioRecordingViewModel", "Failed to move recordings", error)
                }
        }
    }

    fun deleteFolder(folderId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            deleteFolderUseCase(folderId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    Log.d("AudioRecordingViewModel", "Folder deleted successfully: $folderId")
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Failed to delete folder: ${error.message}"
                    )
                    Log.e("AudioRecordingViewModel", "Failed to delete folder", error)
                }
        }
    }

    fun selectFolder(folderId: Long) {
        _selectedFolderId.value = folderId
        _isLoadingFiles.value = true
        _uiState.value = _uiState.value.copy(isLoading = true)

        // The loading will be cleared when the recordings flow emits new data
        Log.d("AudioRecordingViewModel", "Selected folder: $folderId")
    }
    fun getRecordingsByFolder(folderId: Long): Flow<List<AudioRecording>> {
        return if (folderId == -1L) {
            repository.getAllRecordings()
        } else {
            repository.getRecordingsByFolder(folderId)
        }.onStart {
            // Set loading when flow starts
            _isLoadingFiles.value = true
            _uiState.value = _uiState.value.copy(isLoading = true)
        }.onEach {
            // Clear loading when data is received
            _isLoadingFiles.value = false
            _uiState.value = _uiState.value.copy(isLoading = false)
        }
    }

    fun searchRecordings(query: String, callback: (List<AudioRecording>) -> Unit) {
        viewModelScope.launch {
            try {
                Log.d("AudioRecordingViewModel", "Searching recordings with query: '$query'")

                val results = repository.searchRecordings(query)

                Log.d("AudioRecordingViewModel", "Search completed. Found ${results.size} results")

                withContext(Dispatchers.Main) {
                    callback(results)
                }
            } catch (e: Exception) {
                Log.e("AudioRecordingViewModel", "Search failed", e)

                withContext(Dispatchers.Main) {
                    callback(emptyList())
                }
            }
        }
    }
    fun searchRecordingsFlow(query: String): Flow<List<AudioRecording>> = flow {
        try {
            Log.d("AudioRecordingViewModel", "Searching recordings with query: '$query'")

            val results = repository.searchRecordings(query)

            Log.d("AudioRecordingViewModel", "Search completed. Found ${results.size} results")

            emit(results)
        } catch (e: Exception) {
            Log.e("AudioRecordingViewModel", "Search failed", e)
            emit(emptyList())
        }
    }.flowOn(Dispatchers.IO)

    fun exportRecordings(recordingIds: List<Long>, exportType: ExportType, context: Context) {
        viewModelScope.launch {
            try {
                val recordings = recordingIds.mapNotNull { id ->
                    repository.getRecordingById(id)
                }

                if (recordings.isNotEmpty()) {
                    when (exportType) {
                        ExportType.TXT -> exportRecordingsAsTxt(recordings, context)
                        ExportType.PDF -> exportRecordingsAsPdf(recordings, context)
                    }
                }
            } catch (e: Exception) {
                Log.e("AudioRecordingViewModel", "Export failed", e)
                _uiState.value = _uiState.value.copy(
                    error = "Export failed: ${e.message}"
                )
            }
        }
    }

    // Share recordings functionality (similar to template sharing)
    fun shareRecordings(recordingIds: List<Long>, context: Context) {
        viewModelScope.launch {
            try {
                val recordings = recordingIds.mapNotNull { id ->
                    repository.getRecordingById(id)
                }

                if (recordings.isNotEmpty()) {
                    shareRecordingsAsText(recordings, context)
                }
            } catch (e: Exception) {
                Log.e("AudioRecordingViewModel", "Error sharing recordings", e)
            }
        }
    }

    private suspend fun exportRecordingsAsTxt(recordings: List<AudioRecording>, context: Context) {
        withContext(Dispatchers.IO) {
            val content = if (recordings.size == 1) {
                formatRecordingContent(recordings.first())
            } else {
                formatMultipleRecordingsContent(recordings)
            }

            val fileName = if (recordings.size == 1) {
                "${recordings.first().title.replace(" ", "_")}_${System.currentTimeMillis()}.txt"
            } else {
                "Audio_Transcriptions_${System.currentTimeMillis()}.txt"
            }

            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { fileUri ->
                resolver.openOutputStream(fileUri)?.use { outputStream ->
                    outputStream.write(content.toByteArray())
                }
            }
        }
    }

    private suspend fun exportRecordingsAsPdf(recordings: List<AudioRecording>, context: Context) {
        withContext(Dispatchers.IO) {
            val fileName = if (recordings.size == 1) {
                "${recordings.first().title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
            } else {
                "Audio_Transcriptions_${System.currentTimeMillis()}.pdf"
            }

            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
            uri?.let { fileUri ->
                resolver.openOutputStream(fileUri)?.use { outputStream ->
                    createRecordingsPdfDocument(recordings, outputStream)
                }
            }
        }
    }

    private suspend fun shareRecordingsAsText(recordings: List<AudioRecording>, context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val content = if (recordings.size == 1) {
                    formatRecordingContent(recordings.first())
                } else {
                    formatMultipleRecordingsContent(recordings)
                }

                val fileName = if (recordings.size == 1) {
                    "${recordings.first().title.replace(" ", "_")}_${System.currentTimeMillis()}.txt"
                } else {
                    "Audio_Transcriptions_${System.currentTimeMillis()}.txt"
                }

                val tempFile = createTempFile(fileName, content, context)

                withContext(Dispatchers.Main) {
                    shareFile(tempFile, context)
                }
            } catch (e: Exception) {
                Log.e("AudioRecordingViewModel", "Error creating share content", e)
            }
        }
    }

    private fun createTempFile(fileName: String, content: String, context: Context): File {
        val tempDir = File(context.cacheDir, "shared_recordings")
        if (!tempDir.exists()) {
            tempDir.mkdirs()
        }

        val tempFile = File(tempDir, fileName)
        tempFile.writeText(content)
        return tempFile
    }

    private fun shareFile(file: File, context: Context) {
        try {
            val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    file
                )
            } else {
                Uri.fromFile(file)
            }

            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                type = "text/plain"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Audio Transcriptions")
                putExtra(Intent.EXTRA_TEXT, "Sharing audio transcriptions")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Audio Transcriptions")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Log.e("AudioRecordingViewModel", "Error sharing file", e)
            shareAsPlainText(file.readText(), context)
        }
    }

    private fun shareAsPlainText(content: String, context: Context) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
            putExtra(Intent.EXTRA_SUBJECT, "Audio Transcriptions")
        }

        val chooser = Intent.createChooser(shareIntent, "Share Audio Transcriptions")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun formatRecordingContent(recording: AudioRecording): String {
        val content = StringBuilder()

        content.append("AUDIO RECORDING TRANSCRIPTION\n")
        content.append("=".repeat(50)).append("\n\n")
        content.append("Title: ${recording.title}\n")
        content.append("Duration: ${formatDuration(recording.duration)}\n")
        content.append("Date: ${recording.recordingDate}\n")
        content.append("Time: ${recording.recordingTime}\n")
        content.append("Language: ${recording.language}\n")

        if (recording.isImportant) {
            content.append("⭐ Marked as Important\n")
        }

        content.append("\n")

        // Add transcription if available
        if (recording.notes.isNotEmpty()) {
            content.append("TRANSCRIPTION:\n")
            content.append("-".repeat(30)).append("\n")
            content.append("${recording.notes}\n\n")

//            if (recording.transcriptionConfidence > 0) {
//                content.append("Transcription Confidence: ${String.format("%.1f", recording.transcriptionConfidence * 100)}%\n")
//            }
        } else {
            content.append("TRANSCRIPTION: Not available\n\n")
        }

        // Add notes if available
        if (recording.notes.isNotEmpty()) {
            content.append("NOTES:\n")
            content.append("-".repeat(30)).append("\n")
            content.append("${recording.notes}\n\n")
        }


        content.append("-".repeat(50)).append("\n")
        content.append("File: ${File(recording.filePath).name}\n")
        content.append("File Size: ${formatFileSize(recording.fileSize)}\n")
        content.append("Quality: ${recording.quality}\n")
        content.append("Created: ${formatTimestamp(recording.createdAt)}\n")

        return content.toString()
    }

    private fun formatMultipleRecordingsContent(recordings: List<AudioRecording>): String {
        val content = StringBuilder()
        content.append("AUDIO RECORDINGS TRANSCRIPTIONS\n")
        content.append("=".repeat(60)).append("\n\n")
        content.append("Total Recordings: ${recordings.size}\n")
        content.append("Export Date: ${formatTimestamp(System.currentTimeMillis())}\n\n")

        recordings.forEachIndexed { index, recording ->
            if (index > 0) {
                content.append("\n").append("=".repeat(60)).append("\n\n")
            }
            content.append("RECORDING ${index + 1}\n")
            content.append("-".repeat(20)).append("\n")
            content.append(formatSingleRecordingContent(recording))
        }

        return content.toString()
    }

    private fun formatSingleRecordingContent(recording: AudioRecording): String {
        val content = StringBuilder()

        content.append("Title: ${recording.title}\n")
        content.append("Duration: ${formatDuration(recording.duration)}\n")
        content.append("Date: ${recording.recordingDate} ${recording.recordingTime}\n")

        if (recording.isImportant) {
            content.append("⭐ Important\n")
        }

        content.append("\n")

        if (recording.notes.isNotEmpty()) {
            content.append("Transcription:\n")
            content.append("${recording.notes}\n\n")
        } else {
            content.append("Transcription: Not available\n")
        }

        if (recording.notes.isNotEmpty()) {
            content.append("Notes: ${recording.notes}\n")
        }

        return content.toString()
    }

    private fun createRecordingsPdfDocument(recordings: List<AudioRecording>, outputStream: OutputStream) {
        // Using iText7 for PDF creation (same as templates)
        val pdfWriter = com.itextpdf.kernel.pdf.PdfWriter(outputStream)
        val pdfDocument = com.itextpdf.kernel.pdf.PdfDocument(pdfWriter)
        val document = com.itextpdf.layout.Document(pdfDocument)

        // Add title
        val titleFont = com.itextpdf.kernel.font.PdfFontFactory.createFont()
        val title = com.itextpdf.layout.element.Paragraph(
            if (recordings.size == 1) {
                "AUDIO RECORDING TRANSCRIPTION"
            } else {
                "AUDIO RECORDINGS TRANSCRIPTIONS"
            }
        )
            .setFont(titleFont)
            .setFontSize(20f)
        document.add(title)

        // Add content
        val content = if (recordings.size == 1) {
            formatRecordingContent(recordings.first())
        } else {
            formatMultipleRecordingsContent(recordings)
        }

        val paragraph = com.itextpdf.layout.element.Paragraph(content)
            .setFont(titleFont)
            .setFontSize(12f)
        document.add(paragraph)

        document.close()
    }

    // Helper functions
    private fun formatFileSize(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0

        return when {
            mb >= 1 -> String.format("%.2f MB", mb)
            kb >= 1 -> String.format("%.2f KB", kb)
            else -> "$bytes bytes"
        }
    }

    private fun formatDuration(durationMs: Long): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    private fun formatTimestamp(timestamp: Long): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(timestamp))
    }

    fun updateRecordingNotes(recordingId: Long, newNotes: String) {
        viewModelScope.launch {
            try {
                Log.d("AudioRecordingViewModel", "Updating notes for recording $recordingId")

                // Get the current recording
                val currentRecording = repository.getRecordingById(recordingId)
                if (currentRecording != null) {
                    // Create updated recording with new notes
                    val updatedRecording = currentRecording.copy(notes = newNotes.trim())

                    // Update in database
                    repository.updateRecording(updatedRecording)

                    // Update selected recording if it's the one being updated
                    if (_selectedRecording.value?.id == recordingId) {
                        _selectedRecording.value = updatedRecording
                    }

                    Log.d("AudioRecordingViewModel", "Successfully updated notes for recording $recordingId")

                    // Clear any existing errors
                    _uiState.value = _uiState.value.copy(error = null)

                } else {
                    _uiState.value = _uiState.value.copy(
                        error = "Recording not found"
                    )
                    Log.e("AudioRecordingViewModel", "Recording with ID $recordingId not found for notes update")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to update notes: ${e.message}"
                )
                Log.e("AudioRecordingViewModel", "Failed to update recording notes", e)
            }
        }
    }
    fun setPlaybackSpeed(speed: Float) {
        audioPlayerManager.setPlaybackSpeed(speed)
    }
// Also add this function to your Repository if it doesn't exist
// This should go in your AudioRecordingRepository class



}
enum class ExportType {
    TXT,
    PDF,
}