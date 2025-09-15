package com.anoweb.voice2notes.presentation.ui.recording

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anoweb.voice2notes.domain.utils.TimeFormatter
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import androidx.compose.animation.core.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.draw.scale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.anoweb.voice2notes.R


/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRecordingScreen(
    modifier: Modifier = Modifier,
    viewModel: AudioRecordingViewModel,
    navController: NavHostController,
    templateId: Int,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val recordingCompletionState by viewModel.recordingCompletionState.collectAsState()
    var showPermissionDialog by remember { mutableStateOf(false) }
    var hasRequestedPermission by rememberSaveable { mutableStateOf(false) }

    // Handle navigation to MainScreen when recording is saved
    LaunchedEffect(recordingCompletionState.shouldNavigateToMain) {
        if (recordingCompletionState.shouldNavigateToMain) {
            if (templateId != -1) {
                val targetRoute = when (templateId) {
                    1 -> Screens.LectureTemplateScreen.createRoute(null)
                    2 -> Screens.MeetingTemplateScreen.createRoute(null)
                    3 -> Screens.JournalTemplateScreen.createRoute(null)
                    4 -> Screens.IdeaTemplateScreen.createRoute(null)
                    5 -> Screens.NewTaskTemplateScreen.createRoute(null)
                    else -> Screens.MainScreen.route
                }
                navController.navigate(targetRoute) {
                    popUpTo(Screens.RecordingScreen.routeWithArgs) { inclusive = true }
                }
            } else {
                navController.navigate(Screens.MainScreen.route) {
                    popUpTo(Screens.RecordingScreen.routeWithArgs) { inclusive = true }
                }
            }
        }
    }

    // Animation for pulse effect
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")

    val middlePulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "middlePulse"
    )

    val middlePulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, delayMillis = 300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "middleAlpha"
    )

    // Handle permission request
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            viewModel.startRecording()
        }
    }

    // Function to check and request permissions
    fun checkAndRequestPermissions() {
        val permissions = arrayOf(Manifest.permission.RECORD_AUDIO)
        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isEmpty()) {
            viewModel.startRecording()
            return
        }

        val activity = context as Activity
        val shouldShowRationale = notGranted.any {
            ActivityCompat.shouldShowRequestPermissionRationale(activity, it)
        }

        when {
            // First time request → launch system dialog
            !hasRequestedPermission -> {
                hasRequestedPermission = true
                permissionLauncher.launch(notGranted.toTypedArray())
            }

            // Denied once, system recommends showing rationale → launch again
            shouldShowRationale -> {
                permissionLauncher.launch(notGranted.toTypedArray())
            }

            // Permanently denied (Don’t ask again) → show custom dialog
            else -> {
                showPermissionDialog = true
            }
        }
    }



    // Show error message
    uiState.error?.let { error ->
        LaunchedEffect(error) {
            // Show snackbar or toast
            viewModel.clearError()
        }
    }

    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF4EA8DE),
                Color(0xFF5E60CE),
                Color(0xFF7A43D1),
            )
        )
    }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors
    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            Column(modifier = Modifier.fillMaxSize()) {
                // Top App Bar
                CenterAlignedTopAppBar(
                    title = {
                        if (!uiState.isRecording) {
                            Text(
                                text = "Record Voice",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                        } else {
                            Row {
                                Text(
                                    text = "Record Voice",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = localTheme.headingText
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    painter = painterResource(R.drawable.ic_edit),
                                    contentDescription = "Edit",
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            navController.navigateUp()
                        }) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = localTheme.headingText
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                // Language Selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Transcription Language",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText
                    )
                    Text(
                        text = "English",
                        fontSize = 18.sp,
                        color = localTheme.text700,
                        fontWeight = FontWeight.Normal
                    )
                }

                // Main Content Area
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(0.95f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (uiState.isRecording) {
                            Text(
                                text = if (uiState.isPaused) "Paused..." else "Listening...",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = localTheme.text700,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Microphone Button with Pulse Animation - CLICKABLE
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .clickable {
                                    when {
                                        !uiState.isRecording && !uiState.isPaused -> {
                                            checkAndRequestPermissions()
                                        }
                                        uiState.isRecording -> {
                                            viewModel.pauseRecording()
                                        }
                                        uiState.isPaused -> {
                                            viewModel.resumeRecording()
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Only show pulse animation when recording and not paused
                            if (uiState.isRecording && !uiState.isPaused) {
                                // Middle pulse ring
                                Box(
                                    modifier = Modifier
                                        .size(220.dp)
                                        .scale(middlePulseScale)
                                        .clip(CircleShape)
                                        .background(
                                            Color(0xFF7C3AED).copy(alpha = middlePulseAlpha)
                                        ),
                                    contentAlignment = Alignment.Center
                                ){}
                            }

                            // Main microphone button
                            Box(
                                modifier = Modifier.size(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(
                                        when {
                                            uiState.isPaused -> R.drawable.ic_recording
                                            uiState.isRecording -> R.drawable.ic_recording
                                            else -> R.drawable.ic_recording
                                        }
                                    ),
                                    contentDescription = "",
                                    modifier = Modifier.size(180.dp).padding(top = 16.dp),
                                )
                            }
                        }

                        if (uiState.isRecording) {
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Instructions Text / Timer
                        Text(
                            text = if (uiState.isRecording || uiState.isPaused) {
                                TimeFormatter.formatDuration(uiState.duration)
                            } else {
                                "For a high quality transcription,\nplease speak slowly and clearly"
                            },
                            fontSize = 18.sp,
                            color = localTheme.text700,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            lineHeight = 26.sp
                        )

                        Spacer(modifier = Modifier.height(44.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 40.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Stop Button
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconButton(
                                    onClick = {
                                        if (uiState.isRecording || uiState.isPaused) {
                                            viewModel.stopRecording()
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(localTheme.boxLightBlue)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_stop),
                                        contentDescription = "Stop",
                                        tint = if (uiState.isRecording || uiState.isPaused)
                                            localTheme.error else localTheme.iconColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Stop",
                                    fontSize = 14.sp,
                                    color = localTheme.textSecondaryMain
                                )
                            }

                            // Start/Pause Button
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconButton(
                                    onClick = {
                                        when {
                                            !uiState.isRecording && !uiState.isPaused -> {
                                                checkAndRequestPermissions()
                                            }
                                            uiState.isRecording -> {
                                                viewModel.pauseRecording()
                                            }
                                            uiState.isPaused -> {
                                                viewModel.resumeRecording()
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4EA8DE))
                                ) {
                                    Icon(
                                        painter = painterResource(
                                            when {
                                                uiState.isPaused -> R.drawable.ic_play
                                                uiState.isRecording -> R.drawable.ic_pause
                                                else -> R.drawable.ic_play
                                            }
                                        ),
                                        contentDescription = when {
                                            uiState.isPaused -> "Resume"
                                            uiState.isRecording -> "Pause"
                                            else -> "Start"
                                        },
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = when {
                                        uiState.isPaused -> "Resume"
                                        uiState.isRecording -> "Pause"
                                        else -> "Start"
                                    },
                                    fontSize = 14.sp,
                                    color = localTheme.textSecondaryMain
                                )
                            }

                            // Gallery Button
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconButton(
                                    onClick = { },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(localTheme.boxLightBlue)
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_gallery),
                                        contentDescription = "Gallery",
                                        tint = localTheme.iconColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Gallery",
                                    fontSize = 14.sp,
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        }

                        // Recording controls (Restart/Save)
                        if (uiState.isRecording || uiState.isPaused) {
                            Spacer(modifier = Modifier.height(24.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    onClick = { viewModel.cancelRecording() }
                                ) {
                                    Text(
                                        text = "Restart",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = localTheme.text700
                                    )
                                }

                                // Updated Save button that triggers navigation and transcription
                                Button(
                                    onClick = {
                                        Log.d("VoiceRecordingScreen", "Save button clicked")
                                        viewModel.stopAndSaveWithTranscription(
                                            title = "New File",
                                            isImportant = false,
                                            notes = "",
                                            tags = emptyList()
                                        )
                                    },
                                    enabled = !uiState.isLoading,
                                    modifier = Modifier
                                        .shadow(
                                            elevation = 6.dp,
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .background(
                                            brush = gradientBrush,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .height(44.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Transparent
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    if (uiState.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = "Save",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Permission Dialog
            if (showPermissionDialog) {
                AlertDialog(
                    onDismissRequest = { showPermissionDialog = false },
                    title = {
                        Text(
                            text = "Permission Required",
                            fontWeight = FontWeight.Bold,
                            color = localTheme.headingText
                        )
                    },
                    text = {
                        Text(
                            text = "Microphone permission is required to record audio. Please enable it in app settings to continue.",
                            color = localTheme.text700
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showPermissionDialog = false
                                openAppSettings(
                                    context = context
                                )
                            }
                        ) {
                            Text(
                                text = "Open Settings",
                                color = Color(0xFF4EA8DE),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showPermissionDialog = false }
                        ) {
                            Text(
                                text = "Cancel",
                                color = localTheme.text700
                            )
                        }
                    },
                    containerColor = localTheme.textFieldBg,
                    shape = RoundedCornerShape(16.dp)
                )
            }
        }
    }
}

fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
}
