package com.anoweb.voice2notes.presentation.ui.home

import android.app.Activity
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.domain.model.ModelDownloadState
import com.anoweb.voice2notes.domain.utils.FilePickerHelper
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.dialog.DownloadModelDialog
import com.anoweb.voice2notes.presentation.ui.dialog.DownloadProgressDialog
import com.anoweb.voice2notes.presentation.ui.dialog.DownloadRequiredDialog
import com.anoweb.voice2notes.presentation.ui.dialog.TranscriptionDialog
import com.anoweb.voice2notes.presentation.ui.library.LibraryScreen
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.BottomBarViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel


/**
 * Author: Mahmood Ahmad
 */

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    homeViewModel: HomeViewModel = hiltViewModel(),
    audioRecordingViewModel: AudioRecordingViewModel,
    bottomBarViewModel: BottomBarViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    var showRequiredDownload by remember { mutableStateOf(false) }
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    val context = LocalContext.current
    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current
        val gradientColors = listOf(
            Color(0xFF4EA8DE),
            Color(0xFF5E60CE),
            Color(0xFF7A43D1)
        )

        var selectedTab by remember { mutableStateOf(0) }
        val hideBottomBar by bottomBarViewModel.hideBottomBar.collectAsState()
        // Collect download states
        val downloadState by homeViewModel.downloadState.collectAsState()
        val showDownloadDialog by homeViewModel.showDownloadDialog.collectAsState()
        val showProgressDialog by homeViewModel.showProgressDialog.collectAsState()
        val downloadProgress by homeViewModel.downloadProgress.collectAsState()

        // Collect recording completion and transcription states
        val recordingCompletionState by audioRecordingViewModel.recordingCompletionState.collectAsState()
        val transcriptionState by audioRecordingViewModel.transcriptionState.collectAsState()

        val importState by audioRecordingViewModel.importState.collectAsState()

        // File picker launcher
        val filePickerLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                FilePickerHelper.handlePickerResult(result.data) { uris ->
                    audioRecordingViewModel.importAudioFiles(uris, context)
                }
            }
        }

        // Handle transcription start when navigated from VoiceRecordingScreen
        LaunchedEffect(
            recordingCompletionState.shouldStartTranscription,
            recordingCompletionState.recordingId
        ) {
            if (recordingCompletionState.shouldStartTranscription &&
                recordingCompletionState.recordingId != null
            ) {
                Log.d(
                    "MainScreen",
                    "Recording completion detected for ID: ${recordingCompletionState.recordingId}"
                )
                Log.d("MainScreen", "Download state: $downloadState")

                when (downloadState) {
                    is ModelDownloadState.Completed -> {
                        Log.d("MainScreen", "Model is ready, starting transcription immediately")
                        audioRecordingViewModel.startTranscription(recordingCompletionState.recordingId!!)
                        audioRecordingViewModel.clearRecordingCompletionState()
                    }

                    is ModelDownloadState.NotStarted -> {
                        Log.d("MainScreen", "Model not downloaded, showing download dialog")
                        homeViewModel.showDownloadDialog
                    }

                    is ModelDownloadState.Error -> {
                        Log.e("MainScreen", "Model download failed, showing download dialog")
                        homeViewModel.showDownloadDialog
                    }

                    is ModelDownloadState.Downloading -> {
                        Log.d("MainScreen", "Download in progress, waiting...")
                    }

                    else -> {
                        Log.d("MainScreen", "Unexpected download state: $downloadState")
                    }
                }
            }
        }

        // Handle download completion for pending transcriptions
        LaunchedEffect(downloadState) {
            if (downloadState is ModelDownloadState.Completed &&
                recordingCompletionState.shouldStartTranscription &&
                recordingCompletionState.recordingId != null
            ) {
                Log.d(
                    "MainScreen",
                    "Download completed, starting pending transcription for ID: ${recordingCompletionState.recordingId}"
                )
                audioRecordingViewModel.startTranscription(recordingCompletionState.recordingId!!)
                audioRecordingViewModel.clearRecordingCompletionState()
            }
        }

        Box(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "bg_image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Scaffold(
                bottomBar = {
                    // Only show bottom bar when hideBottomBar is false
                    if (!hideBottomBar) {
                        CustomBottomBarWithTrueCutout(
                            gradientColors = gradientColors,
                            selectedTab = selectedTab,
                            onTabSelected = { selectedTab = it },
                            onFabClick = { /* Handle FAB click */ },
                            navController = navController,
                            onImportClick = {
                                // Launch file picker
                                val intent = FilePickerHelper.createAudioFilePickerIntent()
                                filePickerLauncher.launch(intent)
                            },
                            themeViewModel = themeViewModel
                        )
                    }
                },
                containerColor = Color.Transparent,
            ) { paddingValues ->
                when (selectedTab) {
                    0 -> HomeContent(
                        paddingValues = paddingValues,
                        isModelReady = downloadState == ModelDownloadState.Completed,
                        navController = navController,
                        importState = importState
                    )

                    1 -> LibraryScreen(
                        modifier = Modifier.padding(paddingValues),
                        navController = navController
                    )
                }
            }

            // Modified dialogs with required download behavior
            if (showDownloadDialog) {
                DownloadModelDialog(
                    onDismiss = {
                        // Show required download dialog instead
                        showRequiredDownload = true
                    },
                    onDownload = {
                        homeViewModel.startDownload()
                    },
                    onCancel = {
                        // Show required download dialog
                        showRequiredDownload = true
                    }
                )
            }

            // Required download dialog
            if (showRequiredDownload) {
                DownloadRequiredDialog(
                    isRequired = true,
                    onDismiss = {
                        // Cannot dismiss when required
                    },
                    onDownload = {
                        showRequiredDownload = false
                        homeViewModel.startDownload()
                    },
                    onCancel = {
                        // Exit the app
                        (context as? Activity)?.finish()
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
                        // Show required download dialog when canceling
                        homeViewModel.cancelDownload()
                        showRequiredDownload = true
                    },
                    onDismiss = {
                        // Show required download dialog when dismissing
                        homeViewModel.cancelDownload()
                        showRequiredDownload = true
                    }
                )
            }

            if (transcriptionState.showDialog) {
                Log.d(
                    "MainScreen",
                    "Showing transcription dialog - Progress: ${transcriptionState.progress}, IsTranscribing: ${transcriptionState.isTranscribing}"
                )
                Log.d(
                    "MainScreen",
                    "Transcription content length: ${transcriptionState.transcription.length}"
                )
                if (transcriptionState.transcription.isNotEmpty()) {
                    Log.d(
                        "MainScreen",
                        "Transcription content: ${transcriptionState.transcription}"
                    )
                }
            }

            TranscriptionDialog(
                isVisible = transcriptionState.showDialog,
                progress = transcriptionState.progress,
                onDismiss = {
                    Log.d("MainScreen", "Transcription dialog dismissed")
                    audioRecordingViewModel.dismissTranscriptionDialog()
                },
                onOkClick = {
                    Log.d("MainScreen", "Transcription dialog OK clicked")
                    audioRecordingViewModel.dismissTranscriptionDialog()
                },
                onDontShowAgainChanged = { dontShow ->
                    Log.d("MainScreen", "Don't show again preference: $dontShow")
                }
            )

            LaunchedEffect(transcriptionState.isCompleted, transcriptionState.recordingId) {
                if (transcriptionState.isCompleted &&
                    transcriptionState.transcription.isNotEmpty() &&
                    transcriptionState.recordingId != null) {

                    Log.d("MainScreen", "=== TRANSCRIPTION COMPLETED ===")
                    Log.d("MainScreen", "Recording ID: ${transcriptionState.recordingId}")
                    Log.d(
                        "MainScreen",
                        "Transcription length: ${transcriptionState.transcription.length}"
                    )
                    Log.d(
                        "MainScreen",
                        "Transcription content: ${transcriptionState.transcription}"
                    )
                    Log.d("MainScreen", "=== END TRANSCRIPTION ===")

                    // Don't do anything else here that might retrigger the dialog
                }
            }

            LaunchedEffect(transcriptionState.error) {
                transcriptionState.error?.let { error ->
                    Log.e("MainScreen", "Transcription error: $error")
                }
            }
        }
    }
}