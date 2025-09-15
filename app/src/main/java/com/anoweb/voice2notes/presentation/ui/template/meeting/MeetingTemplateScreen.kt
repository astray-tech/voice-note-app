package com.anoweb.voice2notes.presentation.ui.template.meeting

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.parser.MeetingInfo
import com.anoweb.voice2notes.parser.SmartMeetingTemplateParser
import com.anoweb.voice2notes.presentation.TranscriptionHandler
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


/**
 * Author: Mahmood Ahmad
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeetingTemplateScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    audioRecordingViewModel: AudioRecordingViewModel,
    homeViewModel: HomeViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    templateId: Long? = null,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    var meetingTitle by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var participants by remember { mutableStateOf("") }
    var agenda by remember { mutableStateOf("") }
    var discussionPoints by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var nextMeeting by remember { mutableStateOf("") }

    // Add state for tracking if fields have been auto-filled
    var isAutoFilled by remember { mutableStateOf(false) }
    var showAutoFillSnackbar by remember { mutableStateOf(false) }
    var isLoadingTemplate by remember { mutableStateOf(false) }
    var isAutoFilling by remember { mutableStateOf(false) }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF4EA8DE),
                Color(0xFF5E60CE),
                Color(0xFF7A43D1),
            )
        )
    }

    // Create parser instance
    val meetingParser = remember { SmartMeetingTemplateParser() }

    // Load existing template if templateId is provided
    LaunchedEffect(templateId) {
        templateId?.let { id ->
            isLoadingTemplate = true
            templateViewModel.getTemplateById(id).collect { template ->
                template?.let {
                    meetingTitle = it.title
                    date = it.dateTime
                    participants = it.participants ?: ""
                    agenda = it.agenda ?: ""
                    discussionPoints = it.discussionPoints ?: ""
                    summary = it.summary ?: ""
                    nextMeeting = it.nextMeeting ?: ""
                }
                isLoadingTemplate = false
            }
        }
    }

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        // Enhanced TranscriptionHandler with auto-fill logic
        TranscriptionHandler(
            audioRecordingViewModel = audioRecordingViewModel,
            homeViewModel = homeViewModel,
            onTranscriptionComplete = { transcription ->
                Log.d("MeetingTemplate", "Received transcription: $transcription")

                // Start auto-filling process
                isAutoFilling = true

                // Parse the transcription
                val parsedMeeting = meetingParser.parseTranscription(transcription) as MeetingInfo

                // Simulate parsing delay for better UX
                CoroutineScope(Dispatchers.Main).launch {
                    delay(1000) // 1 second delay to show loading

                    // Auto-fill fields only if they're empty or if user wants to override
                    if (!isAutoFilled || meetingTitle.isEmpty()) {
                        if (parsedMeeting.title.isNotEmpty()) meetingTitle = parsedMeeting.title
                    }
                    if (!isAutoFilled || date.isEmpty()) {
                        if (parsedMeeting.dateTime.isNotEmpty()) date = parsedMeeting.dateTime
                    }
                    if (!isAutoFilled || participants.isEmpty()) {
                        if (parsedMeeting.participants.isNotEmpty()) participants = parsedMeeting.participants
                    }
                    if (!isAutoFilled || agenda.isEmpty()) {
                        if (parsedMeeting.agenda.isNotEmpty()) agenda = parsedMeeting.agenda
                    }
                    if (!isAutoFilled || discussionPoints.isEmpty()) {
                        if (parsedMeeting.discussionPoints.isNotEmpty()) discussionPoints = parsedMeeting.discussionPoints
                    }
                    if (!isAutoFilled || summary.isEmpty()) {
                        if (parsedMeeting.summary.isNotEmpty()) summary = parsedMeeting.summary
                    }
                    if (!isAutoFilled || nextMeeting.isEmpty()) {
                        if (parsedMeeting.nextMeeting.isNotEmpty()) nextMeeting = parsedMeeting.nextMeeting
                    }

                    // Mark as auto-filled and show confirmation
                    isAutoFilled = true
                    showAutoFillSnackbar = true
                    isAutoFilling = false

                    Log.d("MeetingTemplate", "Auto-filled fields with parsed data")
                }
            }
        )

        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "bg_image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Show loading overlay when loading template or auto-filling
            if (isLoadingTemplate || isAutoFilling) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f))
                        .clickable(enabled = false) { }, // Prevent interactions
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(
                                color = Color(0xFF4EA8DE),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isLoadingTemplate) "Loading template..." else "Auto-filling fields...",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = localTheme.text700
                            )
                        }
                    }
                }
            }

            // Main content with fixed bottom section
            Column(
                modifier = Modifier.fillMaxSize()
                    .navigationBarsPadding()
                    .alpha(if (isLoadingTemplate || isAutoFilling) 0.5f else 1f)
            ) {
                // Top Bar
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (templateId != null) "Edit Meeting" else "Meeting",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_edit),
                                contentDescription = "Edit",
                                tint = localTheme.headingText,
                                modifier = Modifier.size(24.dp)
                            )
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
                    actions = {
                        // Add refresh button to re-parse transcription
                        if (isAutoFilled) {
                            IconButton(
                                onClick = {
                                    // Clear all fields for fresh auto-fill
                                    meetingTitle = ""
                                    date = ""
                                    participants = ""
                                    agenda = ""
                                    discussionPoints = ""
                                    summary = ""
                                    nextMeeting = ""
                                    isAutoFilled = false
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_speed), // Add this icon to your resources
                                    contentDescription = "Clear fields",
                                    tint = localTheme.headingText
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                )
                {
                    // Header info row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_calendar),
                            contentDescription = "Date",
                            tint = localTheme.text700,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "May 23, 2024 • 10:30 AM",
                            fontSize = 12.sp,
                            color = localTheme.text700
                        )

                        Spacer(modifier = Modifier.width(16.dp))

                        Icon(
                            painter = painterResource(R.drawable.ic_clock),
                            contentDescription = "Duration",
                            tint = localTheme.text700,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "In 23m 68h",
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
                            text = "247 letters",
                            fontSize = 12.sp,
                            color = localTheme.text700
                        )
                    }

                    // Auto-fill indicator
                    if (isAutoFilled) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF4EA8DE).copy(alpha = 0.1f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_pause), // Add this icon
                                    contentDescription = "Auto-filled",
                                    tint = Color(0xFF4EA8DE),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Fields auto-filled from voice transcription",
                                    fontSize = 12.sp,
                                    color = Color(0xFF4EA8DE),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Meeting Title
                    Text(
                        text = "Meeting Title",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = meetingTitle,
                        onValueChange = { meetingTitle = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (meetingTitle.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Meeting Title",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Date & Time
                    Text(
                        text = "Date & Time",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (date.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Date & Time",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Participants
                    Text(
                        text = "Participants",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = participants,
                        onValueChange = { participants = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (participants.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Add Participants",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Agenda
                    Text(
                        text = "Agenda",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = agenda,
                        onValueChange = { agenda = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (agenda.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Agenda",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Discussion Points
                    Text(
                        text = "Discussion Points",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = discussionPoints,
                        onValueChange = { discussionPoints = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (discussionPoints.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Discussion Points",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Summary
                    Text(
                        text = "Summary",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = summary,
                        onValueChange = { summary = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (summary.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Summary",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Next Meeting
                    Text(
                        text = "Next Meeting",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = nextMeeting,
                        onValueChange = { nextMeeting = it },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (nextMeeting.isNotEmpty() && isAutoFilled)
                                Color(0xFF4EA8DE) else Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Done
                        ),
                        placeholder = {
                            Text(
                                "Next Meeting Details",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    // Add bottom padding to ensure content doesn't get hidden behind fixed bottom section
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Fixed Bottom Section with Progress and Controls
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                )
                {
                    Button(
                        onClick = {
                            if (templateId != null) {
                                // Update existing template
                                templateViewModel.updateMeetingTemplate(
                                    templateId = templateId,
                                    title = meetingTitle,
                                    dateTime = date,
                                    participants = participants,
                                    agenda = agenda,
                                    discussionPoints = discussionPoints,
                                    summary = summary,
                                    nextMeeting = nextMeeting,
                                    task1Checked = false, // Add these as parameters if needed
                                    task2Checked = false
                                )
                            } else {
                                // Create new template
                                templateViewModel.saveMeetingTemplate(
                                    title = meetingTitle,
                                    dateTime = date,
                                    participants = participants,
                                    agenda = agenda,
                                    discussionPoints = discussionPoints,
                                    summary = summary,
                                    nextMeeting = nextMeeting
                                )
                            }

                            navController.navigateUp()
                        },
                        enabled = !isLoadingTemplate && !isAutoFilling,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(12.dp),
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
                        Text(
                            text = if (templateId != null) "Update Meeting" else "Save Meeting",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                }
            }

            // Snackbar for auto-fill confirmation
//            if (showAutoFillSnackbar) {
//                LaunchedEffect(showAutoFillSnackbar) {
//                    kotlinx.coroutines.delay(3000) // Show for 3 seconds
//                    showAutoFillSnackbar = false
//                }
//
//                Box(
//                    modifier = Modifier
//                        .align(Alignment.TopCenter)
//                        .padding(top = 100.dp)
//                ) {
//                    Card(
//                        colors = CardDefaults.cardColors(
//                            containerColor = Color(0xFF4EA8DE)
//                        ),
//                        shape = RoundedCornerShape(8.dp)
//                    ) {
//                        Text(
//                            text = "Fields auto-filled from transcription!",
//                            color = Color.White,
//                            modifier = Modifier.padding(12.dp),
//                            fontSize = 14.sp,
//                            fontWeight = FontWeight.Medium
//                        )
//                    }
//                }
//            }
        }
    }
}