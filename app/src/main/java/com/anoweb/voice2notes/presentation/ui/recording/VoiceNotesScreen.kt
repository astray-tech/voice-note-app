package com.anoweb.voice2notes.presentation.ui.recording


/**
 * Author: Mahmood Ahmad
 */


import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.data.manager.AudioPlayerManager
import com.anoweb.voice2notes.domain.utils.TimeFormatter.formatDuration
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.bottomSheet.SpeedBottomSheet
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel

data class VoiceRecording(
    val id: Int,
    val speaker: String,
    val duration: String,
    val transcript: String,
    val isStarred: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceNotesScreen(
    navController: NavHostController,
    viewModel: AudioRecordingViewModel,
    recordingId: Long = -1L,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val selectedRecording by viewModel.selectedRecording.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current

    // Add edit state
    var isEditing by remember { mutableStateOf(false) }
    var editedText by remember { mutableStateOf("") }

    // Add speed control state - replace showSpeedOptions with showSpeedBottomSheet
    var showSpeedBottomSheet by remember { mutableStateOf(false) }
    var currentSpeed by remember { mutableStateOf(1.0f) }

    val recordings = remember(selectedRecording) {
        if (selectedRecording != null) {
            viewModel.getRecordingNotes(recordingId)
        } else {
            emptyList()
        }
    }

    // Update edited text when recording changes
    LaunchedEffect(selectedRecording) {
        editedText = selectedRecording?.notes ?: ""
    }

    LaunchedEffect(recordingId) {
        if (recordingId != -1L) {
            viewModel.loadRecording(recordingId)
        }
    }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "bg_image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Transparent)
            )
            {
                // Top Bar
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedRecording?.title ?: "New Recording",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (isEditing) {
                                        // Save changes
                                        selectedRecording?.let { recording ->
                                            viewModel.updateRecordingNotes(recording.id, editedText)
                                        }
                                        isEditing = false
                                    } else {
                                        // Start editing
                                        isEditing = true
                                        editedText = selectedRecording?.notes ?: ""
                                    }
                                }
                            ) {
                                Icon(
                                    painter = painterResource(
                                        R.drawable.ic_edit
                                    ),
                                    contentDescription = if (isEditing) "Save" else "Edit",
                                    tint = localTheme.headingText,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_back),
                                contentDescription = "Back",
                                tint = localTheme.headingText
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                // Date and Info Row
                selectedRecording?.let { recording ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_calendar),
                                contentDescription = "Date",
                                tint = localTheme.text700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${recording.recordingDate} - ${recording.recordingTime}",
                                fontSize = 12.sp,
                                color = localTheme.text700
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(R.drawable.ic_clock),
                                contentDescription = "Duration",
                                tint = localTheme.text700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatDuration(recording.duration),
                                fontSize = 12.sp,
                                color = localTheme.text700
                            )

                            Spacer(modifier = Modifier.width(16.dp))

                            Icon(
                                painter = painterResource(R.drawable.ic_letters),
                                contentDescription = "Text",
                                tint = localTheme.text700,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${(if (isEditing) editedText else recording.notes)?.length ?: 0} letters",
                                fontSize = 12.sp,
                                color = localTheme.text700
                            )
                        }
                    }
                }

                // Scrollable Content - Takes remaining space
                if (recordings.isEmpty() && !isEditing) {
                    // Show "No notes found" message
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_file),
                                contentDescription = "No notes",
                                tint = localTheme.text700,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No notes found",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = localTheme.text700
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "This recording doesn't have any notes yet.",
                                fontSize = 14.sp,
                                color = localTheme.textSecondaryMain,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (isEditing) {
                    // Show edit mode
                    EditableTextContent(
                        themeViewModel = themeViewModel,
                        text = editedText,
                        onTextChange = { editedText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(16.dp)
                    )
                } else {
                    // Show read-only mode
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(recordings) { recording ->
                            Item(recording = recording)
                        }
                    }
                }

                // Fixed Bottom Section with Progress and Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                )
                {
                    // Progress Bar
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(localTheme.textFieldBg)
                            .padding(horizontal = 8.dp, vertical = 16.dp),
                    ) {
                        Column (
                            modifier = Modifier
                                .background(localTheme.textFieldBg)

                        ){
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(localTheme.textFieldBg)
                                ,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = uiState.playbackProgress,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp)
                                        .clickable {
                                            // Allow seeking by clicking on progress bar
                                            // You can implement seeking logic here
                                        },
                                    color = Color(0xFF6930C3),
                                    trackColor = Color(0xFF979CA8)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(localTheme.textFieldBg)
                                    .padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = formatTime(uiState.currentPlaybackPosition),
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    text = formatTime(uiState.playbackDuration),
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(localTheme.textFieldBg)
                        )

                        // Control Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(localTheme.textFieldBg)
                            ,
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ControlButton(
                                icon = if (isEditing) R.drawable.ic_save else R.drawable.ic_edit,
                                label = if (isEditing) "Save" else "Edit",
                                iconColor =  Color(0xFF1B1D28),
                                backgroundColor = localTheme.purpleBg,
                                onClick = {
                                    if (isEditing) {
                                        // Save changes
                                        selectedRecording?.let { recording ->
                                            viewModel.updateRecordingNotes(recording.id, editedText)
                                        }
                                        isEditing = false
                                    } else {
                                        // Start editing
                                        isEditing = true
                                        editedText = selectedRecording?.notes ?: ""
                                    }
                                }
                            )
                            ControlButton(
                                icon = R.drawable.ic_speed,
                                label = "${currentSpeed}x",
                                iconColor =  Color(0xFF1B1D28),
                                backgroundColor = localTheme.purpleBg,
                                onClick = {
                                    showSpeedBottomSheet = true
                                }
                            )

                            // Play/Pause Button (Larger)
                            val playIcon = when (uiState.playbackState) {
                                AudioPlayerManager.PlaybackState.PLAYING -> R.drawable.ic_pause
                                AudioPlayerManager.PlaybackState.LOADING -> R.drawable.add_image_from_gallery
                                else -> R.drawable.ic_play
                            }

                            ControlButton(
                                icon = playIcon,
                                label = when (uiState.playbackState) {
                                    AudioPlayerManager.PlaybackState.PLAYING -> "Pause"
                                    AudioPlayerManager.PlaybackState.LOADING -> "Loading"
                                    else -> "Play"
                                },
                                iconColor = Color.White,
                                backgroundColor = Color(0xFF4EA8DE),
                                onClick = {
                                    when (uiState.playbackState) {
                                        AudioPlayerManager.PlaybackState.PLAYING -> {
                                            viewModel.pausePlayback()
                                        }
                                        AudioPlayerManager.PlaybackState.PAUSED -> {
                                            viewModel.resumePlayback()
                                        }
                                        AudioPlayerManager.PlaybackState.STOPPED -> {
                                            viewModel.playCurrentRecording()
                                        }
                                        AudioPlayerManager.PlaybackState.LOADING -> {
                                            // Do nothing while loading
                                        }
                                    }
                                }
                            )

                            ControlButton(
                                icon = R.drawable.ic_copy,
                                label = "Copy",
                                iconColor = Color(0xFF1B1D28),
                                backgroundColor = localTheme.purpleBg,
                                onClick = {
                                    // Handle copy functionality - Copy all notes
                                    val allNotes = if (isEditing) {
                                        editedText
                                    } else if (recordings.isNotEmpty()) {
                                        recordings.joinToString("\n\n") { recording ->
                                            "${recording.speaker} (${recording.duration}):\n${recording.transcript}"
                                        }
                                    } else {
                                        selectedRecording?.notes ?: ""
                                    }

                                    if (allNotes.isNotEmpty()) {
                                        clipboardManager.setText(AnnotatedString(allNotes))
                                        Toast.makeText(context, "Notes copied to clipboard", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "No notes to copy", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                            ControlButton(
                                icon = R.drawable.ic_delete,
                                label = "Delete",
                                iconColor = Color(0xFF1B1D28),
                                backgroundColor = localTheme.purpleBg,
                                onClick = {
                                    selectedRecording?.let { recording ->
                                        viewModel.deleteRecording(recording)
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Speed Bottom Sheet - Show when needed
            if (showSpeedBottomSheet) {
                SpeedBottomSheet(
                    onDismissRequest = {
                        showSpeedBottomSheet = false
                    },
                    onSpeedSelected = { speed ->
                        currentSpeed = speed
                        viewModel.setPlaybackSpeed(speed)
                        showSpeedBottomSheet = false
                    },
                    currentSpeed = currentSpeed,
                    themeViewModel = themeViewModel
                )
            }
        }
    }
}
@Composable
fun SpeedControlPanel(
    currentSpeed: Float,
    onSpeedSelected: (Float) -> Unit,
    localTheme: Any,
    modifier: Modifier = Modifier
) {
    val speedOptions = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF4EA8DE), Color(0xFF5E60CE), Color(0xFF7A43D1))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_speed),
                    contentDescription = "Speed",
                    tint = Color(0xFF4EA8DE),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Playback Speed",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4EA8DE)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                items(speedOptions) { speed ->
                    SpeedOptionButton(
                        speed = speed,
                        isSelected = speed == currentSpeed,
                        onClick = { onSpeedSelected(speed) }
                    )
                }
            }
        }
    }
}

@Composable
fun SpeedOptionButton(
    speed: Float,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF4EA8DE) else Color(0xFFE5E5E5)
    val textColor = if (isSelected) Color.White else Color.Black

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.height(40.dp)
    ) {
        Text(
            text = "${speed}x",
            fontSize = 14.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}


@Composable
fun EditableTextContent(
    themeViewModel: ThemeViewModel,
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,

) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF4EA8DE), Color(0xFF5E60CE), Color(0xFF7A43D1))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .background(localTheme.textFieldBg)

            .padding(16.dp)
    )
    {
        Column (
            modifier = Modifier
                .fillMaxSize()
                .background(localTheme.textFieldBg)

        )
        {
            Row(
                verticalAlignment = Alignment.CenterVertically

                ,
                modifier = Modifier.fillMaxWidth().background(localTheme.textFieldBg)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = "Editing",
                    tint = Color(0xFF4EA8DE),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Editing Transcription",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF4EA8DE)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 400.dp),
                placeholder = {
                    Text(
                        text = "Enter your transcription text here...",
                        color = localTheme.textSecondaryMain

                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = localTheme.textFieldBg,
                    unfocusedContainerColor = localTheme.textFieldBg,
                    focusedTextColor = localTheme.textSecondaryMain,
                    unfocusedTextColor = localTheme.textSecondaryMain,
                    cursorColor = Color(0xFF4EA8DE)
                ),
                textStyle = TextStyle(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                maxLines = Int.MAX_VALUE,
                singleLine = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Character count
            Text(
                text = "${text.length} characters",
                fontSize = 12.sp,
                color = localTheme.text700,
                modifier = Modifier.align(Alignment.End)
            )
        }
    }}
}

@Composable
fun Item(modifier: Modifier = Modifier, recording: VoiceRecording) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFFFFFFF)),
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF4EA8DE), Color(0xFF5E60CE), Color(0xFF7A43D1))
                ),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(12.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.person2),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .size(35.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = recording.speaker,
                            fontSize = 14.sp
                        )
                        Text(
                            recording.duration,
                            fontSize = 14.sp
                        )
                    }
                }


            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = recording.transcript,
                fontSize = 12.sp,
                color = Color.DarkGray,
                lineHeight = 24.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, bottom = 10.dp),
                style = TextStyle(fontSize = 16.sp),
            )
        }
    }
}

@Composable
fun ControlButton(
    icon: Int,
    label: String,
    iconColor: Color,
    backgroundColor: Color,
    onClick: () -> Unit = {}
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(backgroundColor)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = label,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Gray
        )
    }
}

fun formatTime(milliseconds: Int): String {
    val totalSeconds = milliseconds / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%d:%02d", minutes, seconds)
}