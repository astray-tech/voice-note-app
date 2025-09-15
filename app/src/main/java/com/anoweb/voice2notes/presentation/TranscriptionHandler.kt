package com.anoweb.voice2notes.presentation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.anoweb.voice2notes.domain.model.ModelDownloadState
import com.anoweb.voice2notes.presentation.ui.dialog.DownloadProgressDialog
import com.anoweb.voice2notes.presentation.ui.dialog.DownloadRequiredDialog
import com.anoweb.voice2notes.presentation.ui.dialog.TranscriptionDialog
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun TranscriptionHandler(
    audioRecordingViewModel: AudioRecordingViewModel,
    homeViewModel: HomeViewModel,
    onTranscriptionComplete: (String) -> Unit = {}
) {
    // Collect states
    val recordingCompletionState by audioRecordingViewModel.recordingCompletionState.collectAsState()
    val transcriptionState by audioRecordingViewModel.transcriptionState.collectAsState()
    val downloadState by homeViewModel.downloadState.collectAsState()
    val showDownloadDialog by homeViewModel.showDownloadDialog.collectAsState()
    val showProgressDialog by homeViewModel.showProgressDialog.collectAsState()
    val downloadProgress by homeViewModel.downloadProgress.collectAsState()

    // Handle transcription start when navigated from VoiceRecordingScreen
    LaunchedEffect(recordingCompletionState.shouldStartTranscription, recordingCompletionState.recordingId) {
        if (recordingCompletionState.shouldStartTranscription &&
            recordingCompletionState.recordingId != null) {

            Log.d("TranscriptionHandler", "Recording completion detected for ID: ${recordingCompletionState.recordingId}")
            Log.d("TranscriptionHandler", "Download state: $downloadState")

            when (downloadState) {
                is ModelDownloadState.Completed -> {
                    Log.d("TranscriptionHandler", "Model is ready, starting transcription immediately")
                    audioRecordingViewModel.startTranscription(recordingCompletionState.recordingId!!)
                    audioRecordingViewModel.clearRecordingCompletionState()
                }
                is ModelDownloadState.NotStarted -> {
                    Log.d("TranscriptionHandler", "Model not downloaded, showing download dialog")
                    homeViewModel.showDownloadDialog
                }
                is ModelDownloadState.Error -> {
                    Log.e("TranscriptionHandler", "Model download failed, showing download dialog")
                    homeViewModel.showDownloadDialog
                }
                is ModelDownloadState.Downloading -> {
                    Log.d("TranscriptionHandler", "Download in progress, waiting...")
                }
                else -> {
                    Log.d("TranscriptionHandler", "Unexpected download state: $downloadState")
                }
            }
        }
    }

    // Handle download completion for pending transcriptions
    LaunchedEffect(downloadState) {
        if (downloadState is ModelDownloadState.Completed &&
            recordingCompletionState.shouldStartTranscription &&
            recordingCompletionState.recordingId != null) {

            Log.d("TranscriptionHandler", "Download completed, starting pending transcription for ID: ${recordingCompletionState.recordingId}")
            audioRecordingViewModel.startTranscription(recordingCompletionState.recordingId!!)
            audioRecordingViewModel.clearRecordingCompletionState()
        }
    }

    // Handle transcription completion callback
    LaunchedEffect(transcriptionState.isCompleted, transcriptionState.transcription) {
        if (transcriptionState.isCompleted && transcriptionState.transcription.isNotEmpty()) {
            Log.d("TranscriptionHandler", "=== TRANSCRIPTION COMPLETED IN TEMPLATE ===")
            Log.d("TranscriptionHandler", "Recording ID: ${transcriptionState.recordingId}")
            Log.d("TranscriptionHandler", "Transcription length: ${transcriptionState.transcription.length}")
            Log.d("TranscriptionHandler", "Transcription content: ${transcriptionState.transcription}")
            Log.d("TranscriptionHandler", "=== END TRANSCRIPTION ===")

            // Call the callback to handle transcription in the template
            onTranscriptionComplete(transcriptionState.transcription)
        }
    }

    // Handle transcription errors
    LaunchedEffect(transcriptionState.error) {
        transcriptionState.error?.let { error ->
            Log.e("TranscriptionHandler", "Transcription error: $error")
        }
    }

    // Render dialogs
    if (showDownloadDialog) {
        DownloadRequiredDialog(
            onDismiss = {
                homeViewModel.dismissDownloadDialog()
                audioRecordingViewModel.clearRecordingCompletionState()
            },
            onDownload = { homeViewModel.startDownload() },
            onCancel = {
                homeViewModel.dismissDownloadDialog()
                audioRecordingViewModel.clearRecordingCompletionState()
            }
        )
    }

    if (showProgressDialog) {
        DownloadProgressDialog(
            progress = downloadProgress.progress,
            downloadedMB = downloadProgress.downloadedBytes / (1024 * 1024),
            totalMB = downloadProgress.totalBytes / (1024 * 1024),
            speed = downloadProgress.speed,
            onCancel = {
                homeViewModel.cancelDownload()
                audioRecordingViewModel.clearRecordingCompletionState()
            },
            onDismiss = {
                homeViewModel.cancelDownload()
                audioRecordingViewModel.clearRecordingCompletionState()
            }
        )
    }

    TranscriptionDialog(
        isVisible = transcriptionState.showDialog,
        progress = transcriptionState.progress,
        onDismiss = {
            Log.d("TranscriptionHandler", "Transcription dialog dismissed")
            audioRecordingViewModel.dismissTranscriptionDialog()
        },
        onOkClick = {
            Log.d("TranscriptionHandler", "Transcription dialog OK clicked")
            audioRecordingViewModel.dismissTranscriptionDialog()
        },
        onDontShowAgainChanged = { dontShow ->
            Log.d("TranscriptionHandler", "Don't show again preference: $dontShow")
        }
    )
}