package com.anoweb.voice2notes.presentation.ui.template.new_idea

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.TranscriptionHandler
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


/**
 * Author: Mahmood Ahmad
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewIdeaTemplateScreen(
    modifier: Modifier = Modifier,
    navHostController: NavHostController,
    audioRecordingViewModel: AudioRecordingViewModel,
    homeViewModel: HomeViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    templateId: Long? = null,
    themeViewModel: ThemeViewModel = hiltViewModel()

) {
    val isLoading by templateViewModel.isLoading.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var newIdeaTitle by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var problemStatement by remember { mutableStateOf("") }
    var proposedSolution by remember { mutableStateOf("") }
    var task1Checked by remember { mutableStateOf(false) }
    var task2Checked by remember { mutableStateOf(false) }
    var notes by remember { mutableStateOf("") }
    var potentialBenefits by remember { mutableStateOf("") }
    var challenges by remember { mutableStateOf("") }
    var isAutoFilled by remember { mutableStateOf(false) }

    // Auto-fill function
    fun autoFillFields(parsedData: ParsedIdeaData) {
        if (parsedData.title.isNotEmpty()) {
            newIdeaTitle = parsedData.title
        }
        if (parsedData.problemStatement.isNotEmpty()) {
            problemStatement = parsedData.problemStatement
        }
        if (parsedData.proposedSolution.isNotEmpty()) {
            proposedSolution = parsedData.proposedSolution
        }
        if (parsedData.potentialBenefits.isNotEmpty()) {
            potentialBenefits = parsedData.potentialBenefits
        }
        if (parsedData.challenges.isNotEmpty()) {
            challenges = parsedData.challenges
        }
        if (parsedData.notes.isNotEmpty()) {
            notes = parsedData.notes
        }
        isAutoFilled = true

        // Set current date and time
        val currentDateTime =
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(Date())
        dateTime = currentDateTime
    }

    // Save function
    fun saveIdeaTemplate() {
        templateViewModel.saveIdeaTemplate(
            title = newIdeaTitle,
            dateTime = dateTime,
            problemStatement = problemStatement,
            proposedSolution = proposedSolution,
            potentialBenefits = potentialBenefits,
            challenges = challenges,
            notes = notes,
            task1Checked = task1Checked,
            task2Checked = task2Checked
        )
        // Navigate back after saving
        navHostController.navigateUp()
    }
    LaunchedEffect(templateId) {
        if (templateId != null) {
            templateViewModel.getTemplateById(templateId).collect { template ->
                template?.let {
                    newIdeaTitle = it.title ?: ""
                    dateTime = it.dateTime ?: ""
                    problemStatement = it.problemStatement ?: ""
                    proposedSolution = it.proposedSolution ?: ""
                    potentialBenefits = it.potentialBenefits ?: ""
                    challenges = it.challenges ?: ""
                    notes = it.notes ?: ""
                    task1Checked = it.task1Checked ?: false
                    task2Checked = it.task2Checked ?: false

                }
            }
        }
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

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        // Updated TranscriptionHandler with auto-fill callback
        TranscriptionHandler(
            audioRecordingViewModel = audioRecordingViewModel,
            homeViewModel = homeViewModel,
            onTranscriptionComplete = { transcription ->
                Log.d("NewIdeaTemplate", "Received transcription for auto-fill: $transcription")

                // Parse the transcription and auto-fill fields
                val parsedData = parseTranscriptionForIdea(transcription)

                Log.d("NewIdeaTemplate", "Parsed data - Title: ${parsedData.title}")
                Log.d("NewIdeaTemplate", "Parsed data - Problem: ${parsedData.problemStatement}")
                Log.d("NewIdeaTemplate", "Parsed data - Solution: ${parsedData.proposedSolution}")
                Log.d("NewIdeaTemplate", "Parsed data - Benefits: ${parsedData.potentialBenefits}")
                Log.d("NewIdeaTemplate", "Parsed data - Challenges: ${parsedData.challenges}")
                Log.d("NewIdeaTemplate", "Parsed data - Notes: ${parsedData.notes}")

                // Auto-fill the fields
                autoFillFields(parsedData)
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
            if (isLoading) {
                // Centered loading indicator
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Color(0xFF5E60CE)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                )
                {
                    // Top Bar
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = "New Idea",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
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

                    Column(
                        modifier = Modifier
                            .weight(1f) // This makes it take available space
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp)
                    )
                    {
                        TitleRow(
                            title = "Idea Title",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = newIdeaTitle,
                            onValueChange = { newIdeaTitle = it },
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
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Idea Title",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Date & Time",
                            titleColor = localTheme.headingText,
                            showIcon = false
                        )
                        OutlinedTextField(
                            value = dateTime,
                            onValueChange = { dateTime = it },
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
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Date & Time",
                                    color = localTheme.textSecondaryMain
                                )
                            },
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.ic_calendar),
                                    contentDescription = "calender",
                                    tint = Color(0xFF6B7280)
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Problem Statement",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = problemStatement,
                            onValueChange = { problemStatement = it },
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
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Problem Statement",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Proposed solution",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = proposedSolution,
                            onValueChange = { proposedSolution = it },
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
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Proposed solution",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Tomorrow's Focus",
                            titleColor = localTheme.headingText,
                            showIcon = false
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(localTheme.textFieldBg)
                                .padding(16.dp)
                        )
                        {
                            Row(
                                verticalAlignment = Alignment.Top,
                            ) {
                                Checkbox(
                                    checked = task1Checked,
                                    onCheckedChange = { task1Checked = it },
                                    colors = CheckboxDefaults.colors(
                                        uncheckedColor = Color.Gray
                                    )
                                )
                                Text(
                                    text = "Task 1",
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
                                    text = "Task 2",
                                    fontSize = 14.sp,
                                    color = Color.Gray,
                                    modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Notes",
                            titleColor = localTheme.headingText,
                            showIcon = false
                        )
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = localTheme.textFieldBg,
                                unfocusedContainerColor = localTheme.textFieldBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Notes",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Potential Benefits",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = potentialBenefits,
                            onValueChange = { potentialBenefits = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = localTheme.textFieldBg,
                                unfocusedContainerColor = localTheme.textFieldBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Potential Benefits",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        TitleRow(
                            title = "Challenges",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = challenges,
                            onValueChange = { challenges = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(116.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedContainerColor = localTheme.textFieldBg,
                                unfocusedContainerColor = localTheme.textFieldBg
                            ),
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            placeholder = {
                                Text(
                                    "Challenges",
                                    color = localTheme.textSecondaryMain
                                )
                            }
                        )

                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    )
                    {
                        Button(
                            onClick = {
                                if (templateId == null) {
                                    saveIdeaTemplate()
                                } else {
                                      templateViewModel.updateIdeaTemplate(
                                          templateId = templateId,
                                          title = newIdeaTitle,
                                          dateTime = dateTime,
                                          problemStatement = problemStatement,
                                          proposedSolution = proposedSolution,
                                          potentialBenefits = potentialBenefits,
                                          challenges = challenges,
                                          notes = notes,
                                          task1Checked = task1Checked,
                                          task2Checked = task2Checked,
                                      )
                                      navHostController.navigateUp()
                                }
                            }, // Call save function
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
                                "Save Idea",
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
}

@Composable
fun TitleRow(modifier: Modifier = Modifier, title: String, titleColor: Color, showIcon: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = titleColor,
        )

        if (showIcon) {
            Icon(
                painter = painterResource(R.drawable.ic_edit),
                contentDescription = "ic_edit",
                tint = Color(0xFF6930C3),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

data class ParsedIdeaData(
    val title: String = "",
    val problemStatement: String = "",
    val proposedSolution: String = "",
    val potentialBenefits: String = "",
    val challenges: String = "",
    val notes: String = ""
)

// Add this function to parse transcription using regex
fun parseTranscriptionForIdea(transcription: String): ParsedIdeaData {
    val cleanText = transcription.trim()

    // Regex patterns for different sections (case-insensitive)
    val titlePatterns = listOf(
        Regex(
            """(?:title|idea title|project title|name)\s*:?\s*(.+?)(?=\.|,|\n|$)""",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            """(?:my idea is|the idea is|i have an idea for|this is about)\s+(.+?)(?=\.|,|\n|$)""",
            RegexOption.IGNORE_CASE
        ),
        Regex("""^(.+?)(?=\.|,|\n)""") // First sentence as fallback
    )

    val problemPatterns = listOf(
        Regex(
            """(?:problem|issue|challenge|difficulty)\s*(?:statement|is|:)?\s*(.+?)(?=solution|benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:the problem is|there is a problem|we have an issue|the issue is)\s+(.+?)(?=solution|benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:struggling with|dealing with|facing)\s+(.+?)(?=solution|benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
    )

    val solutionPatterns = listOf(
        Regex(
            """(?:solution|resolve|fix|solve|approach|method)\s*:?\s*(.+?)(?=benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:to solve this|my solution is|we could|i propose|i suggest)\s+(.+?)(?=benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:by doing|we can|i will|plan to)\s+(.+?)(?=benefit|challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
    )

    val benefitPatterns = listOf(
        Regex(
            """(?:benefit|advantage|positive|good|help|improve)\s*(?:s|is|:)?\s*(.+?)(?=challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:this will help|this would|the benefits are|advantages include)\s+(.+?)(?=challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:users will|people can|it will make)\s+(.+?)(?=challenge|note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
    )

    val challengePatterns = listOf(
        Regex(
            """(?:challenge|difficulty|problem|obstacle|issue|concern)\s*(?:s|is|:)?\s*(.+?)(?=note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:the challenges are|difficulties include|problems might be|we might face)\s+(.+?)(?=note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:hard to|difficult to|challenging to)\s+(.+?)(?=note|\z)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
    )

    val notePatterns = listOf(
        Regex(
            """(?:note|remember|important|additional|extra)\s*:?\s*(.+)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        ),
        Regex(
            """(?:also|additionally|furthermore|moreover)\s+(.+)""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
    )

    // Helper function to find first match from patterns
    fun findFirstMatch(patterns: List<Regex>, text: String): String {
        for (pattern in patterns) {
            val match = pattern.find(text)
            if (match != null && match.groupValues.size > 1) {
                return match.groupValues[1].trim()
                    .replace(Regex("""\s+"""), " ") // Normalize whitespace
                    .take(500) // Limit length
            }
        }
        return ""
    }

    // Extract information using patterns
    val title = findFirstMatch(titlePatterns, cleanText)
    val problemStatement = findFirstMatch(problemPatterns, cleanText)
    val proposedSolution = findFirstMatch(solutionPatterns, cleanText)
    val potentialBenefits = findFirstMatch(benefitPatterns, cleanText)
    val challenges = findFirstMatch(challengePatterns, cleanText)
    val notes = findFirstMatch(notePatterns, cleanText)

    return ParsedIdeaData(
        title = title,
        problemStatement = problemStatement,
        proposedSolution = proposedSolution,
        potentialBenefits = potentialBenefits,
        challenges = challenges,
        notes = notes
    )
}


