package com.anoweb.voice2notes.presentation.ui.template.daily_journal

import android.util.Log
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import com.anoweb.voice2notes.presentation.ui.template.new_idea.TitleRow
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.HomeViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel


/**
 * Author: Mahmood Ahmad
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyJournalTemplateScreen(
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
    var gratitude by remember { mutableStateOf("") }
    var keyEvents by remember { mutableStateOf("") }
    var reflection by remember { mutableStateOf("") }
    var selectedMood by remember { mutableStateOf(2) } // Default neutral
    var task1Text by remember { mutableStateOf("Task 1") }
    var task2Text by remember { mutableStateOf("Task 2") }
    var task1Checked by remember { mutableStateOf(false) }
    var task2Checked by remember { mutableStateOf(false) }
    var isAutoFilled by remember { mutableStateOf(false) }

    // Add save state
    var showSaveConfirmation by remember { mutableStateOf(false) }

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
                    gratitude = it.gratitude ?: ""
                    keyEvents = it.keyEvents ?: ""
                    reflection = it.reflection ?: ""
                    selectedMood = it.mood ?: 2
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
                // Parse the transcription and auto-fill fields
                val parsedContent = JournalContentParser.parseJournalContent(transcription)

                // Update the fields with parsed content
                if (parsedContent.gratitude.isNotBlank()) {
                    gratitude = parsedContent.gratitude
                }
                if (parsedContent.keyEvents.isNotBlank()) {
                    keyEvents = parsedContent.keyEvents
                }
                if (parsedContent.reflection.isNotBlank()) {
                    reflection = parsedContent.reflection
                }

                // Update mood
                selectedMood = parsedContent.mood

                // Update tasks
                parsedContent.tasks.forEachIndexed { index, task ->
                    when (index) {
                        0 -> task1Text = task.take(50) // Limit task length
                        1 -> task2Text = task.take(50)
                    }
                }

                isAutoFilled = true

                Log.d("AutoFill", "Journal auto-filled with:")
                Log.d("AutoFill", "Gratitude: ${parsedContent.gratitude}")
                Log.d("AutoFill", "Key Events: ${parsedContent.keyEvents}")
                Log.d("AutoFill", "Reflection: ${parsedContent.reflection}")
                Log.d("AutoFill", "Mood: ${parsedContent.mood}")
                Log.d("AutoFill", "Tasks: ${parsedContent.tasks}")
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
                            text = "Daily Journal",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = localTheme.headingText
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { navHostController.popBackStack() }) {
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
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                ) {
                    TitleRow(
                        title = "Mood",
                        titleColor = localTheme.text700,
                        showIcon = false
                    )
                    MoodSelector(
                        selectedMood = selectedMood,
                        onMoodSelected = { selectedMood = it },
                        backgroundColor = localTheme.textFieldBg,
                        iconColor = localTheme.emojiIconColor
                    )
                    TitleRow(
                        title = "Gratitude",
                        titleColor = localTheme.text700,
                        showIcon = true
                    )
                    OutlinedTextField(
                        value = gratitude,
                        onValueChange = { gratitude = it },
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
                                "What are you grateful for?",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    TitleRow(
                        title = "Key Events",
                        titleColor = localTheme.text700,
                        showIcon = true
                    )
                    OutlinedTextField(
                        value = keyEvents,
                        onValueChange = { keyEvents = it },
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
                                "Key Events",
                                color = localTheme.textSecondaryMain
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    TitleRow(
                        title = "Reflection",
                        titleColor = localTheme.text700,
                        showIcon = true
                    )
                    OutlinedTextField(
                        value = reflection,
                        onValueChange = { reflection = it },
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
                                "Reflection",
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
                    ) {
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
                                text = task1Text,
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
                                text = task2Text,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                modifier = Modifier.padding(start = 4.dp, top = 12.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            // Save the journal entry
                            if (templateId == null) {
                                templateViewModel.saveJournalTemplate(
                                    gratitude = gratitude,
                                    keyEvents = keyEvents,
                                    reflection = reflection,
                                    selectedMood = selectedMood,
                                    task1Checked = task1Checked,
                                    task2Checked = task2Checked
                                )
                            } else {
                                // Update
                                templateViewModel.updateJournalTemplate(
                                    gratitude = gratitude,
                                    keyEvents = keyEvents,
                                    reflection = reflection,
                                    selectedMood = selectedMood,
                                    task1Checked = task1Checked,
                                    task2Checked = task2Checked,
                                    templateId = templateId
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
                            "Save Journal Entry",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }}
        }
    }
}

@Composable
fun MoodSelector(
    modifier: Modifier = Modifier,
    selectedMood: Int,
    onMoodSelected: (Int) -> Unit,
    backgroundColor: Color,
    iconColor: Color
) {
    // Base gray icons
    val baseMoods = listOf(
        R.drawable.ic_mood_sad,
        R.drawable.ic_mood_depressed,
        R.drawable.ic_mood_neutral,
        R.drawable.ic_mood_happy,
        R.drawable.ic_mood_overjoyed
    )

    // Overlay colorful icons
    val colorfulMoods = listOf(
        R.drawable.ic_rating_1_star,
        R.drawable.ic_rating_2_star,
        R.drawable.ic_rating_3_star,
        R.drawable.ic_rating_4_star,
        R.drawable.ic_rating_5_star
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        // Base row (gray icons + dividers) → defines row height
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(backgroundColor, shape = RoundedCornerShape(50))
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            baseMoods.forEachIndexed { index, icon ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onMoodSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = iconColor
                    )
                }

                if (index != baseMoods.lastIndex) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(22.dp)
                            .background(Color(0xFFD6D3D1))
                    )
                }
            }
        }

        // Overlay colorful icons stacked above base row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            baseMoods.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = index == selectedMood,
                        enter = scaleIn(animationSpec = tween(300)) + fadeIn(),
                        exit = scaleOut(animationSpec = tween(200)) + fadeOut()
                    ) {
                        Icon(
                            painter = painterResource(id = colorfulMoods[index]),
                            contentDescription = null,
                            modifier = Modifier.size(100.dp), // freely large
                            tint = Color.Unspecified
                        )
                    }
                }
            }
        }
    }

}

data class ParsedJournalContent(
    val gratitude: String = "",
    val keyEvents: String = "",
    val reflection: String = "",
    val mood: Int = 2, // Default neutral mood
    val tasks: List<String> = emptyList()
)
object MoodDetector {
    private val moodKeywords = mapOf(
        0 to listOf("sad", "terrible", "awful", "horrible", "devastated", "depressed", "miserable", "heartbroken", "disappointed", "frustrated", "angry", "upset"),
        1 to listOf("down", "low", "unhappy", "blue", "gloomy", "melancholy", "discouraged", "worried", "anxious", "stressed", "tired", "drained"),
        2 to listOf("okay", "fine", "normal", "average", "neutral", "so-so", "decent", "alright", "stable", "calm", "balanced"),
        3 to listOf("good", "happy", "pleased", "content", "positive", "cheerful", "upbeat", "satisfied", "grateful", "blessed", "hopeful", "optimistic"),
        4 to listOf("amazing", "fantastic", "wonderful", "excellent", "great", "awesome", "brilliant", "ecstatic", "thrilled", "overjoyed", "incredible", "perfect", "outstanding")
    )

    fun detectMood(text: String): Int {
        val lowercaseText = text.lowercase()
        val moodScores = mutableMapOf<Int, Int>()

        // Count occurrences of mood keywords
        moodKeywords.forEach { (moodLevel, keywords) ->
            val count = keywords.sumOf { keyword ->
                // Count word boundaries to avoid partial matches
                "\\b${Regex.escape(keyword)}\\b".toRegex().findAll(lowercaseText).count()
            }
            if (count > 0) {
                moodScores[moodLevel] = count
            }
        }

        // Return the mood with highest score, or default neutral if no matches
        return moodScores.maxByOrNull { it.value }?.key ?: 2
    }
}

// Main parser class for journal content
object JournalContentParser {

    // Regex patterns for different sections
    private val gratitudePatterns = listOf(
        // Direct gratitude mentions
        "(?i)(?:i am |i'm |i feel |today i am |today i'm )?(?:grateful|thankful|blessed|appreciate|appreciating)\\s+(?:for\\s+)?([^.!?]+[.!?]?)".toRegex(),
        "(?i)(?:what i'm grateful for|grateful for)\\s*:?\\s*([^.!?]+)".toRegex(),
        "(?i)(?:thankful|blessed)\\s+(?:for\\s+)?([^.!?]+)".toRegex(),
        "(?i)(?:i appreciate|appreciating)\\s+([^.!?]+)".toRegex(),
        // Context-based gratitude
        "(?i)(?:lucky|fortunate)\\s+(?:to have|for)\\s+([^.!?]+)".toRegex(),
        "(?i)(?:happy about|pleased with|glad for)\\s+([^.!?]+)".toRegex()
    )

    private val keyEventsPatterns = listOf(
        // Direct event mentions
        "(?i)(?:today|this morning|this afternoon|this evening|earlier)\\s+([^.!?]*(?:happened|occurred|did|went|was|had)[^.!?]*[.!?]?)".toRegex(),
        "(?i)(?:key events?|main events?|important things?|what happened)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:first|then|next|after that|later|finally)\\s+([^.!?]+[.!?]?)".toRegex(),
        // Meeting/work events
        "(?i)(?:had a meeting|attended|participated in|worked on|completed|finished)\\s+([^.!?]+[.!?]?)".toRegex(),
        "(?i)(?:meeting with|call with|talked to|spoke with)\\s+([^.!?]+[.!?]?)".toRegex(),
        // Personal events
        "(?i)(?:went to|visited|saw|met|spent time)\\s+([^.!?]+[.!?]?)".toRegex(),
        // Achievement/completion
        "(?i)(?:accomplished|achieved|completed|finished|done with)\\s+([^.!?]+[.!?]?)".toRegex()
    )

    private val reflectionPatterns = listOf(
        // Direct reflection mentions
        "(?i)(?:reflecting on|thinking about|i think|i feel|i realize|i learned|i noticed)\\s+([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:reflection|thoughts?|feelings?|insights?)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:what i learned|lessons learned|takeaways?)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        // Emotional processing
        "(?i)(?:i feel like|i believe|i understand|it seems|it appears)\\s+([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:looking back|in hindsight|upon reflection)\\s+([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        // Growth and learning
        "(?i)(?:i'm learning|i've learned|i discovered|i found out)\\s+([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:this taught me|this showed me|this made me realize)\\s+([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex()
    )

    private val taskPatterns = listOf(
        // Tomorrow/future tasks
        "(?i)(?:tomorrow|next|later|future|plan to|need to|want to|should|must|have to)\\s+([^.!?]+[.!?]?)".toRegex(),
        "(?i)(?:tasks?|goals?|objectives?|priorities|focus)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        "(?i)(?:tomorrow's|next day's|future)\\s+(?:tasks?|goals?|focus|priorities)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex(),
        // Action items
        "(?i)(?:i will|i'll|planning to|going to|intend to)\\s+([^.!?]+[.!?]?)".toRegex(),
        "(?i)(?:action items?|to do|todo)\\s*:?\\s*([^.!?]+(?:[.!?][^.!?]+)*[.!?]?)".toRegex()
    )

    fun parseJournalContent(transcription: String): ParsedJournalContent {
        val cleanText = transcription.trim()

        return ParsedJournalContent(
            gratitude = extractGratitude(cleanText),
            keyEvents = extractKeyEvents(cleanText),
            reflection = extractReflection(cleanText),
            mood = MoodDetector.detectMood(cleanText),
            tasks = extractTasks(cleanText)
        )
    }

    private fun extractGratitude(text: String): String {
        val matches = mutableSetOf<String>()

        gratitudePatterns.forEach { pattern ->
            pattern.findAll(text).forEach { match ->
                match.groups[1]?.value?.let { content ->
                    matches.add(cleanExtractedText(content))
                }
            }
        }

        return matches.joinToString(". ").take(500) // Limit length
    }

    private fun extractKeyEvents(text: String): String {
        val matches = mutableSetOf<String>()

        keyEventsPatterns.forEach { pattern ->
            pattern.findAll(text).forEach { match ->
                match.groups[1]?.value?.let { content ->
                    matches.add(cleanExtractedText(content))
                }
            }
        }

        // If no specific patterns match, try to extract sentences with time indicators
        if (matches.isEmpty()) {
            val timePatterns = "(?i)\\b(?:today|this morning|afternoon|evening|yesterday|earlier|later|then|first|second|third|finally)\\b".toRegex()
            text.split(".").forEach { sentence ->
                if (timePatterns.containsMatchIn(sentence) && sentence.trim().length > 20) {
                    matches.add(cleanExtractedText(sentence.trim()))
                }
            }
        }

        return matches.joinToString(". ").take(1000) // Limit length
    }

    private fun extractReflection(text: String): String {
        val matches = mutableSetOf<String>()

        reflectionPatterns.forEach { pattern ->
            pattern.findAll(text).forEach { match ->
                match.groups[1]?.value?.let { content ->
                    matches.add(cleanExtractedText(content))
                }
            }
        }

        // If no specific patterns match, look for introspective language
        if (matches.isEmpty()) {
            val introspectivePatterns = "(?i)\\b(?:i feel|i think|i believe|i realize|i understand|it seems|perhaps|maybe|i wonder)\\b".toRegex()
            text.split(".").forEach { sentence ->
                if (introspectivePatterns.containsMatchIn(sentence) && sentence.trim().length > 15) {
                    matches.add(cleanExtractedText(sentence.trim()))
                }
            }
        }

        return matches.joinToString(". ").take(1000) // Limit length
    }

    private fun extractTasks(text: String): List<String> {
        val tasks = mutableSetOf<String>()

        taskPatterns.forEach { pattern ->
            pattern.findAll(text).forEach { match ->
                match.groups[1]?.value?.let { content ->
                    val cleanTask = cleanExtractedText(content)
                    if (cleanTask.isNotBlank() && cleanTask.length > 5) {
                        tasks.add(cleanTask)
                    }
                }
            }
        }

        // Split multiple tasks if they contain "and" or commas
        val splitTasks = mutableSetOf<String>()
        tasks.forEach { task ->
            if (task.contains(" and ") || task.contains(", ")) {
                val parts = task.split(" and |, ".toRegex())
                parts.forEach { part ->
                    val trimmed = part.trim()
                    if (trimmed.length > 5) {
                        splitTasks.add(trimmed)
                    }
                }
            } else {
                splitTasks.add(task)
            }
        }

        return splitTasks.take(5).toList() // Limit to 5 tasks
    }

    private fun cleanExtractedText(text: String): String {
        return text.trim()
            .removePrefix("that ")
            .removePrefix("that I ")
            .removePrefix("for ")
            .removeSuffix(".")
            .removeSuffix("!")
            .removeSuffix("?")
            .trim()
            .replaceFirstChar { it.uppercaseChar() }
    }
}
