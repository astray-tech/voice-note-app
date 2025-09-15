package com.anoweb.voice2notes.presentation.ui.template.new_task

import android.util.Log
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.TranscriptionHandler
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.template.new_idea.TitleRow
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel


/**
 * Author: Mahmood Ahmad
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTaskTemplateScreen(
    modifier: Modifier = Modifier,
    navHostController: NavHostController,
    audioRecordingViewModel: AudioRecordingViewModel,
    homeViewModel: HomeViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    templateId: Long? = null,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val isLoading by templateViewModel.isLoading.collectAsState()

    var taskName by remember { mutableStateOf("") }
    var dateTime by remember { mutableStateOf("") }
    var task1Checked by remember { mutableStateOf(false) }
    var task2Checked by remember { mutableStateOf(false) }
    var selectedPriority by remember { mutableStateOf(1) }
    var notes by remember { mutableStateOf("") }
    var isAutoFilled by remember { mutableStateOf(false) }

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
    LaunchedEffect(templateId) {
        if (templateId != null) {
            templateViewModel.getTemplateById(templateId).collect { template ->
                template?.let {
                    taskName = it.taskName ?: ""
                    dateTime = it.dateTime ?: ""
                    selectedPriority = it.priority ?: 1
                    notes = it.notes ?: ""
                    task1Checked = it.task1Checked ?: false
                    task2Checked = it.task2Checked ?: false
                }
            }
        }
    }

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        TranscriptionHandler(
            audioRecordingViewModel = audioRecordingViewModel,
            homeViewModel = homeViewModel,
            onTranscriptionComplete = { transcription ->
                // Parse the transcription and autofill the fields
                val parsedData = TaskTemplateParser.parseTranscription(transcription)

                // Autofill the fields
                if (parsedData.taskName.isNotEmpty()) {
                    taskName = parsedData.taskName
                }
                if (parsedData.dateTime.isNotEmpty()) {
                    dateTime = parsedData.dateTime
                }
                if (parsedData.task1.isNotEmpty()) {
                    task1Checked = true
                }
                if (parsedData.task2.isNotEmpty()) {
                    task2Checked = true
                }
                selectedPriority = parsedData.priority
                if (parsedData.notes.isNotEmpty()) {
                    notes = parsedData.notes
                }

                isAutoFilled = true
                Log.d("NewTaskTemplate", "Autofilled fields from transcription")
                Log.d("NewTaskTemplate", "Task Name: ${parsedData.taskName}")
                Log.d("NewTaskTemplate", "DateTime: ${parsedData.dateTime}")
                Log.d("NewTaskTemplate", "Task1: ${parsedData.task1}")
                Log.d("NewTaskTemplate", "Task2: ${parsedData.task2}")
                Log.d("NewTaskTemplate", "Priority: ${parsedData.priority}")
                Log.d("NewTaskTemplate", "Notes: ${parsedData.notes}")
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
                                text = "New Task",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                navHostController.popBackStack()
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
                            title = "Task Name",
                            titleColor = localTheme.headingText,
                            showIcon = true
                        )
                        OutlinedTextField(
                            value = taskName,
                            onValueChange = { taskName = it },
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
                                    "Task Name",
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
                            title = "Priority",
                            titleColor = localTheme.headingText,
                            showIcon = false
                        )
                        PrioritySelector(
                            priorities = listOf("High", "Medium", "Low"),
                            selectedPriority = selectedPriority,
                            onPrioritySelected = { selectedPriority = it }
                        )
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
                                // Save the task template
                                if (templateId == null) {
                                    // New task → save
                                    templateViewModel.saveTaskTemplate(
                                        taskName = taskName,
                                        dateTime = dateTime,
                                        selectedPriority = selectedPriority,
                                        notes = notes,
                                        task1Checked = task1Checked,
                                        task2Checked = task2Checked
                                    )
                                } else {
                                    // Existing task → update
                                    templateViewModel.updateTaskTemplate(
                                        templateId = templateId, // safe, not null here
                                        taskName = taskName,
                                        dateTime = dateTime,
                                        selectedPriority = selectedPriority,
                                        notes = notes,
                                        task1Checked = task1Checked,
                                        task2Checked = task2Checked
                                    )
                                }



                                // Navigate back after saving
                                navHostController.popBackStack()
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
                                "Save Task",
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
fun PrioritySelector(
    priorities: List<String>,
    selectedPriority: Int,
    onPrioritySelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF5F5F5))
                .padding(4.dp)
        ) {
            val tabWidth = 110.dp

            val sliderOffset by animateDpAsState(
                targetValue = tabWidth * selectedPriority,
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
                label = "SliderAnimation"
            )

            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .height(36.dp)
                    .offset(x = sliderOffset)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF4A90E2))
                    .zIndex(1f)
            )

            Row(modifier = Modifier.zIndex(2f)) {
                priorities.forEachIndexed { index, priority ->
                    val isSelected = selectedPriority == index
                    val textColor = if (isSelected) Color.White else Color(0xFF374151)

                    Box(
                        modifier = Modifier
                            .width(tabWidth)
                            .height(36.dp)
                            .clickable { onPrioritySelected(index) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = priority,
                            color = textColor,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

data class TaskData(
    val taskName: String = "",
    val dateTime: String = "",
    val task1: String = "",
    val task2: String = "",
    val priority: Int = 1, // 0=High, 1=Medium, 2=Low
    val notes: String = ""
)

object TaskTemplateParser {

    fun parseTranscription(transcription: String): TaskData {
        val cleanText = transcription.trim()

        Log.d("TaskParser", "=== PARSING TRANSCRIPTION ===")
        Log.d("TaskParser", "Input: $cleanText")

        val result = TaskData(
            taskName = extractTaskName(cleanText),
            dateTime = extractDateTime(cleanText),
            task1 = extractTask1(cleanText),
            task2 = extractTask2(cleanText),
            priority = extractPriority(cleanText),
            notes = extractNotes(cleanText, transcription)
        )

        Log.d("TaskParser", "Parsed Result: $result")
        Log.d("TaskParser", "=== END PARSING ===")

        return result
    }

    private fun extractTaskName(text: String): String {
        val patterns = listOf(
            // Direct task patterns
            Regex(
                """(?:task\s+(?:name\s+)?(?:is\s+)?|create\s+(?:a\s+)?task\s+(?:called\s+|named\s+)?|title\s+(?:is\s+)?|name\s+(?:this\s+task\s+)?(?:is\s+)?)\s*[":']?\s*([^.!?;,\n]+?)\s*[":']?""",
                RegexOption.IGNORE_CASE
            ),

            // "I need to" patterns - enhanced for paragraph text
            Regex(
                """(?:i\s+need\s+to\s+|i\s+have\s+to\s+|i\s+must\s+|i\s+should\s+|i\s+want\s+to\s+|i'm\s+going\s+to\s+|i\s+plan\s+to\s+)([^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|because|since|as|and|but|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // "Reminder to" patterns
            Regex(
                """(?:reminder\s+to\s+|remind\s+me\s+to\s+|don't\s+forget\s+to\s+|make\s+sure\s+to\s+|please\s+remind\s+me\s+to\s+)([^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Action-based patterns with common verbs
            Regex(
                """(?:^|[.!?]\s*)(?:(?:please\s+)?(?:help\s+me\s+)?(?:to\s+)?)((?:complete|finish|do|make|prepare|organize|schedule|plan|call|email|buy|get|pick\s+up|drop\s+off|visit|attend|review|update|check|fix|repair|clean|wash|cook|order|write|send|submit|deliver|purchase|contact|meet\s+with)\s+[^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Goal/objective patterns
            Regex(
                """(?:my\s+goal\s+is\s+to\s+|the\s+goal\s+is\s+to\s+|objective\s+is\s+to\s+|aim\s+is\s+to\s+|purpose\s+is\s+to\s+)([^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Work/project patterns
            Regex(
                """(?:working\s+on\s+|focus\s+on\s+|concentrate\s+on\s+|dealing\s+with\s+|handling\s+)([^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Quoted task names
            Regex(""""([^"]+)""""),
            Regex("""'([^']+)'"""),

            // Project or assignment patterns
            Regex(
                """(?:project\s+(?:is\s+)?(?:about\s+)?|assignment\s+(?:is\s+)?(?:about\s+)?|work\s+(?:is\s+)?(?:about\s+)?)([^.!?;,\n]+?)(?:\s+(?:by|before|on|at|tomorrow|today|this|next|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // First sentence as fallback (enhanced to stop at conjunctions)
            Regex(
                """^([^.!?;,\n]+?)(?:\s+(?:and|but|however|although|because|since|as|while|when|if|unless|until|after|before|\.|$))""",
                RegexOption.IGNORE_CASE
            )
        )

        val match = findFirstMatch(patterns, text)
        val result = match?.let { cleanTaskName(it.groupValues[1]) } ?: ""
        Log.d("TaskParser", "Extracted Task Name: '$result'")
        return result
    }

    private fun extractDateTime(text: String): String {
        val patterns = listOf(
            // Full date + time combinations
            Regex(
                """(?:on\s+|by\s+|before\s+|at\s+|due\s+|scheduled\s+for\s+|deadline\s+is\s+)?(?:(?:monday|tuesday|wednesday|thursday|friday|saturday|sunday)\s+)?(?:(?:january|february|march|april|may|june|july|august|september|october|november|december)\s+)?\d{1,2}(?:st|nd|rd|th)?\s*,?\s*(?:\d{4}\s+)?(?:at\s+)?\d{1,2}:\d{2}\s*(?:am|pm)?""",
                RegexOption.IGNORE_CASE
            ),

            // Specific time patterns
            Regex(
                """(?:at\s+|by\s+|before\s+|around\s+|approximately\s+)(\d{1,2}:\d{2}\s*(?:am|pm)|(?:noon|midnight))""",
                RegexOption.IGNORE_CASE
            ),
            Regex("""(\d{1,2}:\d{2}\s*(?:am|pm))""", RegexOption.IGNORE_CASE),

            // Day of week patterns (enhanced)
            Regex(
                """(?:on\s+|by\s+|this\s+|next\s+|coming\s+|upcoming\s+)?((?:monday|tuesday|wednesday|thursday|friday|saturday|sunday|today|tomorrow|day\s+after\s+tomorrow|next\s+(?:monday|tuesday|wednesday|thursday|friday|saturday|sunday|week|month))(?:\s+(?:morning|afternoon|evening|night|at\s+\d{1,2}(?::\d{2})?\s*(?:am|pm)?))?)""",
                RegexOption.IGNORE_CASE
            ),

            // Month and date patterns
            Regex(
                """(?:on\s+|by\s+|before\s+)?((?:january|february|march|april|may|june|july|august|september|october|november|december)\s+\d{1,2}(?:st|nd|rd|th)?(?:\s+\d{4})?(?:\s+at\s+\d{1,2}:\d{2}\s*(?:am|pm))?)""",
                RegexOption.IGNORE_CASE
            ),

            // Numeric date patterns
            Regex(
                """(\d{1,2}[-/]\d{1,2}(?:[-/]\d{2,4})?(?:\s+at\s+\d{1,2}:\d{2}\s*(?:am|pm))?)""",
                RegexOption.IGNORE_CASE
            ),

            // Relative time patterns (enhanced)
            Regex(
                """(?:in\s+|after\s+|within\s+)?(\d+\s+(?:minutes?|hours?|days?|weeks?|months?)\s*(?:from\s+now|later|ahead)?)""",
                RegexOption.IGNORE_CASE
            ),

            // Time periods
            Regex(
                """(?:this\s+|next\s+|coming\s+|upcoming\s+)?(morning|afternoon|evening|night|week|month|year)""",
                RegexOption.IGNORE_CASE
            ),

            // Deadline patterns
            Regex(
                """(?:deadline\s+is\s+|due\s+(?:date\s+)?(?:is\s+)?|expires?\s+(?:on\s+)?|finish\s+by\s+)([^.!?;,\n]+?)(?:\s|$|\.)""",
                RegexOption.IGNORE_CASE
            ),

            // End of day/week patterns
            Regex(
                """(?:end\s+of\s+(?:the\s+)?|by\s+end\s+of\s+(?:the\s+)?)(day|week|month|year|today|tomorrow|monday|tuesday|wednesday|thursday|friday|saturday|sunday)""",
                RegexOption.IGNORE_CASE
            )
        )

        val match = findFirstMatch(patterns, text)
        val result = match?.groupValues?.get(1)?.trim() ?: ""
        Log.d("TaskParser", "Extracted DateTime: '$result'")
        return result
    }

    private fun extractTask1(text: String): String {
        val patterns = listOf(
            // Explicit first task patterns
            Regex(
                """(?:first\s+(?:task|thing|priority|item|step)|task\s+(?:one|1|number\s+one)|priority\s+(?:one|1|number\s+one)|step\s+(?:one|1))\s*(?:is\s+)?:?\s*([^.!?;,\n]+?)(?:\.|$|and\s+(?:second|then|next|also))""",
                RegexOption.IGNORE_CASE
            ),

            // Tomorrow's focus patterns
            Regex(
                """(?:tomorrow'?s?\s+(?:focus|priority|first\s+task|main\s+task)|focus\s+tomorrow|main\s+focus\s+tomorrow)\s*(?:is\s+)?:?\s*([^.!?;,\n]+?)(?:\.|$|and\s+(?:second|then|next|also))""",
                RegexOption.IGNORE_CASE
            ),

            // Initial/primary task patterns
            Regex(
                """(?:initial\s+task|primary\s+task|main\s+task|key\s+task|important\s+task)\s*(?:is\s+)?:?\s*([^.!?;,\n]+?)(?:\.|$|and\s+(?:second|then|next|also))""",
                RegexOption.IGNORE_CASE
            ),

            // Sequential patterns (first action mentioned)
            Regex(
                """(?:^|[.!?]\s*)(?:first\s+|initially\s+|to\s+start\s+|starting\s+with\s+|begin\s+by\s+|begin\s+with\s+)(?:i\s+(?:need\s+to\s+|will\s+|should\s+))?([^.!?;,\n]+?)(?:\s+(?:then|next|after\s+that|secondly|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Action-based patterns (looking for first major action)
            Regex(
                """(?:^|[.!?]\s*)((?:complete|finish|do|make|prepare|organize|schedule|plan|call|email|buy|get|pick\s+up|drop\s+off|visit|attend|review|update|check|fix|repair|clean|wash|cook|order|write|send|submit|deliver|purchase|contact|meet\s+with)\s+[^.!?;,\n]+?)(?:\s+(?:then|next|after\s+that|and\s+then|secondly|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Morning/early task patterns
            Regex(
                """(?:in\s+the\s+morning|early\s+on|first\s+thing|to\s+start\s+the\s+day)\s*,?\s*(?:i\s+(?:need\s+to\s+|will\s+|should\s+))?([^.!?;,\n]+?)(?:\s+(?:then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            )
        )

        val match = findFirstMatch(patterns, text)
        val result = match?.let { cleanTaskName(it.groupValues[1]) } ?: ""
        Log.d("TaskParser", "Extracted Task1: '$result'")
        return result
    }

    private fun extractTask2(text: String): String {
        val patterns = listOf(
            // Explicit second task patterns
            Regex(
                """(?:second\s+(?:task|thing|priority|item|step)|task\s+(?:two|2|number\s+two)|priority\s+(?:two|2|number\s+two)|step\s+(?:two|2))\s*(?:is\s+)?:?\s*([^.!?;,\n]+?)(?:\.|$)""",
                RegexOption.IGNORE_CASE
            ),

            // Sequential continuation patterns
            Regex(
                """(?:then\s+|next\s+|after\s+that\s+|secondly\s+|also\s+|additionally\s+|furthermore\s+|moreover\s+|plus\s+)(?:i\s+(?:need\s+to\s+|will\s+|should\s+|have\s+to\s+|must\s+|plan\s+to\s+))?([^.!?;,\n]+?)(?:\s+(?:and|then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // "And" continuation patterns
            Regex(
                """(?:and\s+(?:then\s+)?(?:i\s+(?:need\s+to\s+|will\s+|should\s+|have\s+to\s+|must\s+|plan\s+to\s+))?)((?:complete|finish|do|make|prepare|organize|schedule|plan|call|email|buy|get|pick\s+up|drop\s+off|visit|attend|review|update|check|fix|repair|clean|wash|cook|order|write|send|submit|deliver|purchase|contact|meet\s+with)\s+[^.!?;,\n]+?)(?:\s+(?:and|then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Later task patterns
            Regex(
                """(?:later\s+(?:on\s+)?|afterwards\s+|after\s+(?:that\s+)?|following\s+that\s+|subsequent(?:ly)?\s+)(?:i\s+(?:need\s+to\s+|will\s+|should\s+|have\s+to\s+|must\s+|plan\s+to\s+))?([^.!?;,\n]+?)(?:\s+(?:and|then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Afternoon/later time patterns
            Regex(
                """(?:in\s+the\s+afternoon|later\s+in\s+the\s+day|after\s+lunch|in\s+the\s+evening)\s*,?\s*(?:i\s+(?:need\s+to\s+|will\s+|should\s+))?([^.!?;,\n]+?)(?:\s+(?:and|then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            ),

            // Alternative/option patterns
            Regex(
                """(?:alternatively|otherwise|or\s+(?:maybe\s+)?|another\s+option\s+is\s+to)\s*(?:i\s+(?:could\s+|might\s+|should\s+))?([^.!?;,\n]+?)(?:\s+(?:and|then|next|after\s+that|\.|$))""",
                RegexOption.IGNORE_CASE
            )
        )

        val match = findFirstMatch(patterns, text)
        val result = match?.let { cleanTaskName(it.groupValues[1]) } ?: ""
        Log.d("TaskParser", "Extracted Task2: '$result'")
        return result
    }

    private fun extractPriority(text: String): Int {
        val highPatterns = listOf(
            Regex(
                """(?:high\s+priority|urgent|important|critical|asap|emergency|crucial|vital|essential)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:priority\s+(?:is\s+)?(?:high|urgent|critical|maximum|top))""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:very\s+important|extremely\s+important|super\s+important|highly\s+important|most\s+important)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:needs?\s+to\s+be\s+done\s+(?:asap|immediately|urgently|quickly|right\s+away))""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:can't\s+wait|cannot\s+wait|must\s+be\s+done\s+(?:today|now|immediately))""",
                RegexOption.IGNORE_CASE
            ),
            Regex("""(?:deadline\s+is\s+(?:today|tomorrow|this\s+week))""", RegexOption.IGNORE_CASE)
        )

        val lowPatterns = listOf(
            Regex(
                """(?:low\s+priority|not\s+urgent|when\s+(?:i\s+)?(?:have\s+)?time|whenever|optional|flexible)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:priority\s+(?:is\s+)?(?:low|not\s+urgent|minimal|least))""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:if\s+(?:i\s+)?(?:have\s+)?time|when\s+(?:i\s+)?(?:get\s+)?(?:a\s+)?chance|no\s+rush|take\s+(?:my|your)\s+time)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:can\s+wait|not\s+in\s+a\s+hurry|no\s+hurry|leisurely|at\s+(?:my|your)\s+own\s+pace)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:nice\s+to\s+have|would\s+be\s+nice|if\s+possible|maybe\s+later)""",
                RegexOption.IGNORE_CASE
            ),
            Regex(
                """(?:sometime\s+(?:this\s+week|next\s+week|this\s+month|next\s+month))""",
                RegexOption.IGNORE_CASE
            )
        )

        val priority = when {
            highPatterns.any { it.containsMatchIn(text) } -> 0
            lowPatterns.any { it.containsMatchIn(text) } -> 2
            else -> 1
        }

        Log.d("TaskParser", "Extracted Priority: $priority (0=High, 1=Medium, 2=Low)")
        return priority
    }

    private fun extractNotes(text: String, originalText: String): String {
        val notePatterns = listOf(
            // Explicit note patterns
            Regex(
                """(?:notes?\s*:?\s*|note\s+to\s+self\s*:?\s*|additional\s+info\s*:?\s*|remember\s*:?\s*|important\s*:?\s*|don't\s+forget\s*:?\s*)([^.!?;,\n]+(?:[.!?;,\n][^.!?;,\n]+)*)""",
                RegexOption.IGNORE_CASE
            ),

            // Context/background patterns
            Regex(
                """(?:context\s*:?\s*|background\s*:?\s*|details?\s*:?\s*|description\s*:?\s*|more\s+info\s*:?\s*)([^.!?;,\n]+(?:[.!?;,\n][^.!?;,\n]+)*)""",
                RegexOption.IGNORE_CASE
            ),

            // Reminder patterns
            Regex(
                """(?:don't\s+forget\s+that\s+|remember\s+that\s+|make\s+sure\s+that\s+|keep\s+in\s+mind\s+that\s+|note\s+that\s+)([^.!?;,\n]+(?:[.!?;,\n][^.!?;,\n]+)*)""",
                RegexOption.IGNORE_CASE
            ),

            // Reason/because patterns
            Regex(
                """(?:because\s+|since\s+|as\s+|the\s+reason\s+is\s+|this\s+is\s+(?:important\s+)?because\s+)([^.!?;,\n]+(?:[.!?;,\n][^.!?;,\n]+)*)""",
                RegexOption.IGNORE_CASE
            ),

            // Additional context patterns
            Regex(
                """(?:also\s+note\s+that\s+|it's\s+worth\s+noting\s+that\s+|by\s+the\s+way\s+|additionally\s+|furthermore\s+)([^.!?;,\n]+(?:[.!?;,\n][^.!?;,\n]+)*)""",
                RegexOption.IGNORE_CASE
            )
        )

        val foundNote = findFirstMatch(notePatterns, text)?.groupValues?.get(1)?.trim()

        val result = foundNote ?: run {
            // Extract unused sentences for notes
            val usedText = mutableSetOf<String>()

            val taskName = extractTaskName(text).lowercase()
            val dateTime = extractDateTime(text).lowercase()
            val task1 = extractTask1(text).lowercase()
            val task2 = extractTask2(text).lowercase()

            usedText.addAll(listOf(taskName, dateTime, task1, task2).filter { it.isNotEmpty() })

            val sentences = originalText.split(Regex("""[.!?;]+"""))
                .map { it.trim() }
                .filter { it.isNotBlank() && it.length > 15 } // Increased minimum length for meaningful notes

            val unusedSentences = sentences.filter { sentence ->
                val sentenceLower = sentence.lowercase()
                usedText.none { used ->
                    used.isNotEmpty() && (
                            sentenceLower.contains(used) ||
                                    used.contains(sentenceLower) ||
                                    // Check for similar content using word overlap
                                    calculateWordOverlap(sentenceLower, used) > 0.5
                            )
                }
            }

            unusedSentences.joinToString(". ").trim()
        }

        Log.d("TaskParser", "Extracted Notes: '$result'")
        return result
    }

    private fun calculateWordOverlap(text1: String, text2: String): Double {
        val words1 = text1.split(Regex("""\s+""")).filter { it.length > 3 }.toSet()
        val words2 = text2.split(Regex("""\s+""")).filter { it.length > 3 }.toSet()

        if (words1.isEmpty() || words2.isEmpty()) return 0.0

        val intersection = words1.intersect(words2).size
        val union = words1.union(words2).size

        return intersection.toDouble() / union.toDouble()
    }

    private fun findFirstMatch(patterns: List<Regex>, text: String): MatchResult? {
        return patterns.asSequence().mapNotNull { pattern ->
            pattern.find(text)?.also { match ->
                Log.d("TaskParser", "Pattern matched: ${pattern.pattern}")
                Log.d("TaskParser", "Match: ${match.value}")
            }
        }.firstOrNull()
    }

    private fun cleanTaskName(taskName: String): String {
        return taskName.trim()
            .removePrefix("to ")
            .removePrefix("i ")
            .removePrefix("we ")
            .removePrefix("you ")
            .removeSuffix(" task")
            .removeSuffix(" item")
            .removeSuffix(" thing")
            .trim()
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            .let { cleaned ->
                // Remove trailing conjunctions and prepositions
                cleaned.replace(
                    Regex(
                        """(?:\s+(?:and|but|or|so|because|since|as|when|while|if|unless|until|after|before))$""",
                        RegexOption.IGNORE_CASE
                    ), ""
                )
            }
    }
}
