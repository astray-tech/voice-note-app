package com.anoweb.voice2notes.presentation.ui.home

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anoweb.voice2notes.domain.model.ImportState
import com.anoweb.voice2notes.domain.utils.formatDuration
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.dialog.TranscriptionDialog
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun RecentFilesScreen(
    importState: ImportState = ImportState(),
    audioRecordingViewModel: AudioRecordingViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val savedRecordings by audioRecordingViewModel.uiState.collectAsState()
    val transcriptionState by audioRecordingViewModel.transcriptionState.collectAsState()

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box {
            // Main content
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(localTheme.textFieldBg)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    // Header with dynamic count
                    val totalCount =
                        importState.importingFiles.size + savedRecordings.savedRecordings.size
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "Recent Files",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = localTheme.headingText,
                        )

                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(
                                    localTheme.purpleBg,
                                    shape = RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = totalCount.toString(),
                                color = Color.White,
                                fontSize = 12.sp,
                                style = TextStyle(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF6930C3),
                                            Color(0xFF5E60CE),
                                        )
                                    )
                                ),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Show importing files first
                    importState.importingFiles.forEach { importingFile ->
                        ImportingFileItem(
                            importingFileInfo = importingFile,
                            modifier = Modifier.padding(bottom = 8.dp),
                            themeViewModel = themeViewModel
                        )
                    }

                    // Show saved recordings with updated FileItem
                    savedRecordings.savedRecordings.take(2).forEach { recording ->
                        FileItem(
                            title = recording.title,
                            duration = formatDuration(recording.duration),
                            audioRecording = recording,
                            onTranscribeClick = { audioRecording ->
                                // Start transcription for this recording
                                Log.d(
                                    "RecentFilesScreen",
                                    "Starting transcription for recording: ${audioRecording.id}"
                                )
                                audioRecordingViewModel.startTranscription(audioRecording.id)
                            },
                            onViewTranscriptionClick = { audioRecording ->
                                // Handle view transcription click
                                // You could navigate to a transcription view screen here
                                Log.d(
                                    "RecentFilesScreen",
                                    "View transcription clicked for: ${audioRecording.id}"
                                )
                                // TODO: Navigate to transcription view or show existing transcription
                            },
                            modifier = Modifier.padding(bottom = 8.dp),
                            themeViewModel = themeViewModel
                        )
                    }

                    // Show empty state if no files
                    if (totalCount == 0) {
                        Text(
                            text = "No recordings yet. Start recording or import audio files!",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                }
            }

            // Show transcription dialog when active
            if (transcriptionState.showDialog) {
                TranscriptionDialog(
                    isVisible = transcriptionState.showDialog,
                    progress = transcriptionState.progress,
                    onDismiss = {
                        Log.d("RecentFilesScreen", "Transcription dialog dismissed")
                        audioRecordingViewModel.dismissTranscriptionDialog()
                    },
                    onOkClick = {
                        Log.d("RecentFilesScreen", "Transcription dialog OK clicked")
                        audioRecordingViewModel.dismissTranscriptionDialog()
                    },
                    onDontShowAgainChanged = { dontShow ->
                        Log.d("RecentFilesScreen", "Don't show again preference: $dontShow")
                    }
                )
            }
        }
    }
}