package com.anoweb.voice2notes.presentation.ui.template.lecture

import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.presentation.TranscriptionHandler
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Author: Mahmood Ahmad
 */


@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LectureScreen(
    modifier: Modifier = Modifier,
    navHostController: NavHostController,
    audioRecordingViewModel: AudioRecordingViewModel,
    homeViewModel: HomeViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    templateId: Long? = null,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    var lectureTitle by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var keyTopics by remember { mutableStateOf("") }
    var referenceUrl by remember { mutableStateOf("") }
    var diagrams by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var isAutoFilled by remember { mutableStateOf(false) }
    var showAutoFillSnackbar by remember { mutableStateOf(false) }
    var uploadedFiles by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var task1Checked by remember { mutableStateOf(false) }
    var task2Checked by remember { mutableStateOf(false) }
    var isEditMode by remember { mutableStateOf(templateId != null) }
    var currentTemplate by remember { mutableStateOf<Template?>(null) }
    var savedFilePaths by remember { mutableStateOf<List<String>>(emptyList()) }

    val context = LocalContext.current

    LaunchedEffect(templateId) {
        if (templateId != null) {
            templateViewModel.getTemplateById(templateId).collect { template ->
                template?.let {
                    currentTemplate = it
                    lectureTitle = it.title
                    date = it.dateTime
                    subject = it.subject ?: ""
                    keyTopics = it.keyTopics ?: ""
                    referenceUrl = it.referenceUrl ?: ""
                    diagrams = it.diagrams ?: ""
                    summary = it.summary ?: ""
                    task1Checked = it.task1Checked ?: false
                    task2Checked = it.task2Checked ?: false

                    // Parse uploaded files JSON if exists
                    it.uploadedFiles?.let { filesJson ->
                        try {
                            val filePaths = filesJson.removeSurrounding("[", "]")
                                .split(",")
                                .map { path -> path.trim().removeSurrounding("\"") }
                                .filter { path -> path.isNotEmpty() }
                            savedFilePaths = filePaths
                        } catch (e: Exception) {
                            Log.e("LectureScreen", "Error parsing file paths", e)
                        }
                    }
                }
            }
        }
    }



    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        val validFiles = uris.filter { uri ->
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri)
            mimeType?.startsWith("image/") == true &&
                    (mimeType.contains("png") || mimeType.contains("jpg") || mimeType.contains("jpeg") || mimeType.contains("svg"))
        }
        uploadedFiles = validFiles
    }
    val currentDateTime = remember {
        LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        )
    }

// Calculate total letters from all text fields
    val totalLetters = remember(lectureTitle, subject, keyTopics, referenceUrl, diagrams, summary) {
        lectureTitle.length + subject.length + keyTopics.length +
                referenceUrl.length + diagrams.length + summary.length
    }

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

    // Auto-fill function using regex patterns
    fun autoFillFromTranscription(transcription: String) {
        try {
            Log.d("AutoFill", "Starting auto-fill with transcription: $transcription")

            // Clean and normalize transcription
            val cleanTranscription = transcription.trim().replace(Regex("\\s+"), " ")

            // 1. Extract Lecture Title (Look for patterns like "title:", "lecture:", "topic:", or first sentence)
            val titlePatterns = listOf(
                Regex(
                    "(?i)(?:lecture\\s+title|title|lecture\\s+topic|topic)\\s*[:\\-]?\\s*([^.!?\\n]{5,100})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)today'?s?\\s+(?:lecture|topic|class)\\s+(?:is\\s+)?(?:about\\s+)?([^.!?\\n]{5,100})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)we'?(?:re|ll)\\s+(?:be\\s+)?(?:discussing|talking\\s+about|covering|learning\\s+about)\\s+([^.!?\\n]{5,100})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "^([A-Z][^.!?\\n]{10,80})[.!?]",
                    RegexOption.MULTILINE
                ) // First capitalized sentence
            )

            for (pattern in titlePatterns) {
                val match = pattern.find(cleanTranscription)
                if (match != null && lectureTitle.isEmpty()) {
                    lectureTitle = match.groupValues[1].trim().replaceFirstChar { it.uppercase() }
                    Log.d("AutoFill", "Found title: $lectureTitle")
                    break
                }
            }

            // 2. Extract Subject (Look for academic subjects)
            val subjectPatterns = listOf(
                Regex(
                    "(?i)(?:subject|course|class)\\s*[:\\-]?\\s*(physics|chemistry|biology|mathematics|math|history|english|literature|computer\\s+science|psychology|economics|philosophy|sociology|geography|art|music)",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)in\\s+(?:our\\s+)?(physics|chemistry|biology|mathematics|math|history|english|literature|computer\\s+science|psychology|economics|philosophy|sociology|geography|art|music)\\s+(?:class|course|lecture)",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(physics|chemistry|biology|mathematics|math|history|english|literature|computer\\s+science|psychology|economics|philosophy|sociology|geography|art|music)\\s+(?:lecture|class|course|lesson)",
                    RegexOption.IGNORE_CASE
                )
            )

            for (pattern in subjectPatterns) {
                val match = pattern.find(cleanTranscription)
                if (match != null && subject.isEmpty()) {
                    subject = match.groupValues[1].trim().replaceFirstChar { it.uppercase() }
                    Log.d("AutoFill", "Found subject: $subject")
                    break
                }
            }

            // 3. Extract Date and Time
            val dateTimePatterns = listOf(
                Regex("(?i)(?:today|date)\\s+is\\s+([^.!?\\n]{5,30})", RegexOption.IGNORE_CASE),
                Regex(
                    "(?i)(?:on\\s+)?(monday|tuesday|wednesday|thursday|friday|saturday|sunday)[,\\s]*([^.!?\\n]{0,20})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(january|february|march|april|may|june|july|august|september|october|november|december)\\s+(\\d{1,2})(?:st|nd|rd|th)?[,\\s]*(\\d{4})?",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(\\d{1,2})(?:st|nd|rd|th)?\\s+(january|february|march|april|may|june|july|august|september|october|november|december)[,\\s]*(\\d{4})?",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:at\\s+)?(\\d{1,2})\\s*[:\\-]\\s*(\\d{2})\\s*(?:am|pm)?",
                    RegexOption.IGNORE_CASE
                )
            )

            val dateTimeBuilder = StringBuilder()
            for (pattern in dateTimePatterns) {
                val match = pattern.find(cleanTranscription)
                if (match != null) {
                    dateTimeBuilder.append(match.value.trim()).append(" ")
                    Log.d("AutoFill", "Found date/time fragment: ${match.value}")
                }
            }
            if (dateTimeBuilder.isNotEmpty() && date.isEmpty()) {
                date = dateTimeBuilder.toString().trim()
            }

            // 4. Extract Key Topics (Look for listed items, bullet points, or enumerated concepts)
            val topicPatterns = listOf(
                Regex(
                    "(?i)(?:key\\s+topics?|main\\s+topics?|topics?|points?|concepts?)\\s*[:\\-]?\\s*(?:include|are|covered)?\\s*[:\\-]?\\s*([^.!?]{20,500})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:we\\s+will\\s+cover|we'll\\s+discuss|we'll\\s+learn\\s+about|today\\s+we'll\\s+cover)\\s+([^.!?]{20,300})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:first|second|third|next|also|additionally|furthermore)[,\\s]+([^.!?\\n]{10,100})",
                    RegexOption.IGNORE_CASE
                ),
                // Extract sentences with academic keywords
                Regex(
                    "(?i)([^.!?]*(?:theory|principle|law|equation|formula|concept|definition|method|process|phenomenon|analysis|hypothesis|experiment|observation|conclusion)[^.!?]*[.!?])",
                    RegexOption.IGNORE_CASE
                )
            )

            val topicsList = mutableSetOf<String>()
            for (pattern in topicPatterns) {
                val matches = pattern.findAll(cleanTranscription)
                matches.forEach { match ->
                    val topic = match.groupValues[1].trim()
                    if (topic.length > 10) {
                        topicsList.add(topic)
                    }
                }
            }

            if (topicsList.isNotEmpty() && keyTopics.isEmpty()) {
                keyTopics = topicsList.take(5).joinToString("\n• ", "• ")
                Log.d("AutoFill", "Found key topics: $keyTopics")
            }

            // 5. Extract Reference URLs
            val urlPattern = Regex(
                "(?i)(?:reference|source|link|url|website|check\\s+out|visit|see)\\s*[:\\-]?\\s*(https?://[^\\s]+|www\\.[^\\s]+)",
                RegexOption.IGNORE_CASE
            )
            val urlMatch = urlPattern.find(cleanTranscription)
            if (urlMatch != null && referenceUrl.isEmpty()) {
                referenceUrl = urlMatch.groupValues[1].trim()
                Log.d("AutoFill", "Found reference URL: $referenceUrl")
            }

            // 6. Extract Examples and Diagrams
            val diagramPatterns = listOf(
                Regex(
                    "(?i)(?:examples?|diagrams?|figures?|illustrations?|charts?|graphs?)\\s*[:\\-]?\\s*(?:include|are|show)?\\s*[:\\-]?\\s*([^.!?]{20,400})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:for\\s+example|such\\s+as|including|like)\\s+([^.!?]{15,200})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:look\\s+at|consider|examine|observe)\\s+(?:this\\s+)?(?:diagram|figure|chart|graph|example)\\s*[:\\-]?\\s*([^.!?]{10,150})",
                    RegexOption.IGNORE_CASE
                )
            )

            val diagramsList = mutableSetOf<String>()
            for (pattern in diagramPatterns) {
                val matches = pattern.findAll(cleanTranscription)
                matches.forEach { match ->
                    val diagram = match.groupValues[1].trim()
                    if (diagram.length > 10) {
                        diagramsList.add(diagram)
                    }
                }
            }

            if (diagramsList.isNotEmpty() && diagrams.isEmpty()) {
                diagrams = diagramsList.take(3).joinToString("\n\n")
                Log.d("AutoFill", "Found diagrams: $diagrams")
            }

            // 7. Extract Summary (Look for conclusion, summary, or main ideas)
            val summaryPatterns = listOf(
                Regex(
                    "(?i)(?:in\\s+summary|to\\s+summarize|summary|conclusion|in\\s+conclusion|main\\s+points?|key\\s+takeaways?)\\s*[:\\-]?\\s*([^.!?]{30,500})",
                    RegexOption.IGNORE_CASE
                ),
                Regex(
                    "(?i)(?:so\\s+)?(?:overall|basically|essentially|fundamentally)\\s*[,\\-]?\\s*([^.!?]{30,300})",
                    RegexOption.IGNORE_CASE
                ),
                // Extract the last few meaningful sentences as potential summary
                Regex(
                    "([^.!?]*(?:important|significant|crucial|essential|fundamental|key|main|primary|central)[^.!?]*[.!?]\\s*){1,3}$",
                    RegexOption.IGNORE_CASE
                )
            )

            for (pattern in summaryPatterns) {
                val match = pattern.find(cleanTranscription)
                if (match != null && summary.isEmpty()) {
                    summary = match.groupValues[1].trim()
                    Log.d("AutoFill", "Found summary: $summary")
                    break
                }
            }

            // Fallback: Create summary from first and last sentences if nothing found
            if (summary.isEmpty()) {
                val sentences =
                    cleanTranscription.split(Regex("[.!?]+")).filter { it.trim().length > 20 }
                if (sentences.size >= 2) {
                    summary = "${sentences.first().trim()}. ${sentences.last().trim()}."
                    Log.d("AutoFill", "Created fallback summary: $summary")
                }
            }

            // Set auto-filled flag and show snackbar
            isAutoFilled = true
            showAutoFillSnackbar = true

            Log.d("AutoFill", "Auto-fill completed successfully")

        } catch (e: Exception) {
            Log.e("AutoFill", "Error during auto-fill: ${e.message}", e)
        }
    }

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        TranscriptionHandler(
            audioRecordingViewModel = audioRecordingViewModel,
            homeViewModel = homeViewModel,
            onTranscriptionComplete = { transcription ->
                Log.d("LectureScreen", "Transcription completed, starting auto-fill")
                autoFillFromTranscription(transcription)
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

            // Main content with fixed bottom section
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
            ) {
                // Top Bar
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isEditMode) "Edit Lecture" else "Lecture",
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
                        IconButton(onClick = {
                            navHostController.navigateUp()
                        }) {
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

                // Scrollable Content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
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
                            text = currentDateTime,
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
                            text = "$totalLetters letters",
                            fontSize = 12.sp,
                            color = localTheme.text700
                        )
                    }

                    // Lecture Title
                    Text(
                        text = "Lecture Title",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = lectureTitle,
                        onValueChange = {
                            lectureTitle = it
                            if (isAutoFilled && it != lectureTitle) isAutoFilled = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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
                                "Lecture Title",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Date
                    Text(
                        text = "Date & Time",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = date,
                        onValueChange = {
                            date = it
                            if (isAutoFilled && it != date) isAutoFilled = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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

                    // Subject
                    Text(
                        text = "Subject",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = subject,
                        onValueChange = {
                            subject = it
                            if (isAutoFilled && it != subject) isAutoFilled = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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
                                "Physics",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Key Topics
                    Text(
                        text = "Key Topics",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = keyTopics,
                        onValueChange = {
                            keyTopics = it
                            if (isAutoFilled && it != keyTopics) isAutoFilled = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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
                                "Key Topics",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Important Definitions / File Upload
                    Text(
                        text = "Important Definitions / Diagrams",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Show uploaded files if any
                    if (savedFilePaths.isNotEmpty() || uploadedFiles.isNotEmpty()) {
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Display saved files (from database)
                            items(savedFilePaths) { filePath ->
                                Card(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    colors = CardDefaults.cardColors(
                                        containerColor = localTheme.textFieldBg
                                    )
                                ) {
                                    AsyncImage(
                                        model = File(filePath), // Use File instead of URI
                                        contentDescription = "Saved file",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        error = painterResource(R.drawable.app_icon), // Add error placeholder
                                        placeholder = painterResource(R.drawable.app_icon) // Add loading placeholder
                                    )
                                }
                            }

                            // Display newly selected files (not yet saved)
                            items(uploadedFiles) { uri ->
                                Card(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    colors = CardDefaults.cardColors(
                                        containerColor = localTheme.textFieldBg
                                    )
                                ) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "New upload",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                        error = painterResource(R.drawable.app_icon),
                                        placeholder = painterResource(R.drawable.app_icon)
                                    )
                                }
                            }
                        }
                    }

                    // Upload Section with dashed border
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(204.dp)
                            .padding(bottom = 16.dp)
                            .clickable { filePickerLauncher.launch("image/*") }
                    ) {

                        Canvas(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            drawRoundRect(
                                color = Color(0xFF5E60CE),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(
                                        floatArrayOf(10f, 10f),
                                        0f
                                    )
                                ),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                IconButton(
                                    onClick = { filePickerLauncher.launch("image/*") },
                                    modifier = Modifier.size(48.dp),
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = localTheme.textFieldBg
                                    )
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_upload),
                                        contentDescription = "Upload",
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = if (uploadedFiles.isEmpty()) "Upload your file or drag" else "Add more files",
                                    fontSize = 14.sp,
                                    color = localTheme.headingText,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = "Supported Format: SVG, JPG, PNG (10mb each)",
                                    fontSize = 10.sp,
                                    color = localTheme.textSecondaryMain,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )

                                if (uploadedFiles.isEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = { filePickerLauncher.launch("image/*") },
                                        modifier = Modifier
                                            .shadow(
                                                elevation = 6.dp,
                                                shape = RoundedCornerShape(12.dp),
                                            )
                                            .background(
                                                brush = gradientBrush,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .height(40.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.Transparent
                                        ),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            "Browse File",
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reference Link
                    Text(
                        text = "Reference link",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    OutlinedTextField(
                        value = referenceUrl,
                        onValueChange = {
                            referenceUrl = it
                            if (isAutoFilled && it != referenceUrl) isAutoFilled = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri,
                            imeAction = androidx.compose.ui.text.input.ImeAction.Next
                        ),
                        placeholder = {
                            Text(
                                "Enter your URL",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Examples / Diagrams
                    Text(
                        text = "Examples / Diagrams",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = diagrams,
                        onValueChange = {
                            diagrams = it
                            if (isAutoFilled && it != diagrams) isAutoFilled = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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
                                "Examples / Diagrams",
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
                        onValueChange = {
                            summary = it
                            if (isAutoFilled && it != summary) isAutoFilled = false
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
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

                    // Next Study Tasks
                    Text(
                        text = "Next Study Tasks",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.text700,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(localTheme.textFieldBg)
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Checkbox(
                                checked = task1Checked,
                                onCheckedChange = { task1Checked = it },
                                colors = CheckboxDefaults.colors(
                                    uncheckedColor = Color.Gray
                                )
                            )
                            Text(
                                text = "Review lecture notes and key definitions.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.Top,
                        ) {
                            Checkbox(
                                checked = task2Checked,
                                onCheckedChange = { task2Checked = it },
                                colors = CheckboxDefaults.colors(
                                    uncheckedColor = Color.Gray
                                )
                            )
                            Text(
                                text = "Solve practice problems on wave functions.",
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                            )
                        }
                    }

                    // Add bottom padding to ensure content doesn't get hidden behind fixed bottom section
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Fixed bottom section
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (isEditMode && currentTemplate != null) {
                                // Update existing template
                                templateViewModel.updateLectureTemplate(
                                    templateId = currentTemplate!!.id,
                                    title = lectureTitle,
                                    dateTime = date.ifEmpty { currentDateTime },
                                    subject = subject,
                                    keyTopics = keyTopics,
                                    referenceUrl = referenceUrl,
                                    diagrams = diagrams,
                                    summary = summary,
                                    uploadedFiles = uploadedFiles,
                                    task1Checked = task1Checked,
                                    task2Checked = task2Checked
                                )
                            } else {
                                // Create new template
                                templateViewModel.saveLectureTemplate(
                                    title = lectureTitle,
                                    dateTime = date.ifEmpty { currentDateTime },
                                    subject = subject,
                                    keyTopics = keyTopics,
                                    referenceUrl = referenceUrl,
                                    diagrams = diagrams,
                                    summary = summary,
                                    uploadedFiles = uploadedFiles,
                                    task1Checked = task1Checked,
                                    task2Checked = task2Checked
                                )
                            }
                            navHostController.navigateUp()
                        },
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
                            text = if (isEditMode) "Update Lecture" else "Save Lecture",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

        }
    }
}

