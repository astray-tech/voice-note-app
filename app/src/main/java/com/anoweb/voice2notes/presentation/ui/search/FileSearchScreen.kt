package com.anoweb.voice2notes.presentation.ui.search

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.data.local.entity.Template
import com.anoweb.voice2notes.data.model.TemplateType
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.utils.formatDuration
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel
import com.anoweb.voice2notes.presentation.viewmodel.TemplateViewModel
import kotlinx.coroutines.delay
import com.anoweb.voice2notes.R

/**
 * Author: Mahmood Ahmad
 */



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileSearchScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    searchType: String = "files", // Pass this from navigation
    viewModel: AudioRecordingViewModel = hiltViewModel(),
    templateViewModel: TemplateViewModel = hiltViewModel(),
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    var searchText by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<Any>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var hasSearched by remember { mutableStateOf(false) }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors


    // Debounced search effect
    LaunchedEffect(searchText) {
        if (searchText.isNotBlank() && searchText.length >= 2) {
            isLoading = true
            delay(300) // Debounce delay

            try {
                when (searchType) {
                    "files" -> {
                        viewModel.searchRecordings(searchText) { results ->
                            searchResults = results
                            hasSearched = true
                            isLoading = false
                        }
                    }
                    "templates" -> {
                        templateViewModel.searchTemplates(searchText) { results ->
                            searchResults = results
                            hasSearched = true
                            isLoading = false
                        }
                    }
                    else -> {
                        searchResults = emptyList()
                        hasSearched = true
                        isLoading = false
                    }
                }
            } catch (e: Exception) {
                searchResults = emptyList()
                hasSearched = true
                isLoading = false
            }
        } else {
            searchResults = emptyList()
            hasSearched = false
            isLoading = false
        }
    }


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
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            navController.navigateUp()
                        }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_back),
                            contentDescription = "Back",
                            tint = localTheme.headingText
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = when (searchType) {
                                    "files" -> "Search for files"
                                    "folders" -> "Search for folders"
                                    "templates" -> "Search for templates"
                                    else -> "Search"
                                },
                                color = localTheme.textSecondaryMain
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_search),
                                contentDescription = "Search",
                                tint = localTheme.headingText
                            )
                        },
                        trailingIcon = {
                            if (searchText.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        searchText = ""
                                        searchResults = emptyList()
                                        hasSearched = false
                                    }
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_close), // You'll need this icon
                                        contentDescription = "Clear",
                                        tint = localTheme.headingText
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = localTheme.textFieldBg,
                            unfocusedContainerColor = localTheme.textFieldBg,
                            focusedTextColor = localTheme.headingText,
                            unfocusedTextColor = localTheme.headingText,
                            cursorColor = localTheme.headingText
                        ),
                        shape = RoundedCornerShape(8.dp),
                        singleLine = true,
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Search Results Content
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(
                                    color = Color(0xFF5E60CE)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Searching...",
                                    color = localTheme.textSecondaryMain,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }

                    searchText.isEmpty() -> {
                        // Show search suggestions or recent searches
                        SearchEmptyState(
                            searchType = searchType,
                            themeViewModel = themeViewModel

                        )
                    }

                    searchText.isNotBlank() && searchText.length < 2 -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Type at least 2 characters to search",
                                color = localTheme.textSecondaryMain,
                                fontSize = 16.sp
                            )
                        }
                    }

                    hasSearched && searchResults.isEmpty() -> {
                        // No results found
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_search),
                                    contentDescription = "No results",
                                    tint = localTheme.textSecondaryMain,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No results found",
                                    color = localTheme.headingText,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Try adjusting your search terms",
                                    color = localTheme.textSecondaryMain,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }

                    searchResults.isNotEmpty() -> {
                        // Show search results
                        SearchResultsContent(
                            searchType = searchType,
                            searchResults = searchResults,
                            navController = navController,
                            searchQuery = searchText,
                            themeViewModel = themeViewModel

                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SearchEmptyState(searchType: String,
                     themeViewModel: ThemeViewModel
                     ) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Icon(
                    painter = painterResource(
                        when (searchType) {
                            "files" -> R.drawable.ic_file
                            "folders" -> R.drawable.ic_folder
                            "templates" -> R.drawable.ic_template // You'll need this icon
                            else -> R.drawable.ic_search
                        }
                    ),
                    contentDescription = "Search",
                    tint = localTheme.textSecondaryMain,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = when (searchType) {
                        "files" -> "Search your audio files"
                        "folders" -> "Search your folders"
                        "templates" -> "Search your templates"
                        else -> "Start typing to search"
                    },
                    color = localTheme.headingText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = when (searchType) {
                        "files" -> "Find recordings by title, notes, or transcription"
                        "folders" -> "Find folders by name"
                        "templates" -> "Find templates by name"
                        else -> "Search through your content"
                    },
                    color = localTheme.textSecondaryMain,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SearchResultsContent(
    searchType: String,
    searchResults: List<Any>, // Change to Any to handle both AudioRecording and Template
    navController: NavHostController,
    searchQuery: String,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Results header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${searchResults.size} result${if (searchResults.size != 1) "s" else ""} for \"$searchQuery\"",
                    color = localTheme.textSecondaryMain,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Results list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    searchResults.size,
                    key = { index ->
                        when (val item = searchResults[index]) {
                            is AudioRecording -> "recording_${item.id}"
                            is Template -> "template_${item.id}"
                            else -> "item_$index"
                        }
                    }
                ) { index ->
                    when (searchType) {
                        "files" -> {
                            val recording = searchResults[index] as AudioRecording
                            SearchResultFileItem(
                                recording = recording,
                                searchQuery = searchQuery,
                                onClick = {
                                    navController.navigate("${Screens.VoiceNotesScreen.route}/${recording.id}")
                                },
                                themeViewModel = themeViewModel
                            )
                        }
                        "templates" -> {
                            val template = searchResults[index] as Template
                            SearchResultTemplateItem(
                                template = template,
                                searchQuery = searchQuery,
                                onClick = {
                                    // Navigate to appropriate template screen based on type
                                    when (template.templateType) {
                                        TemplateType.LECTURE -> {
                                            navController.navigate(
                                                Screens.LectureTemplateScreen.createRoute(template.id)
                                            )
                                        }
                                        TemplateType.MEETING -> {
                                            navController.navigate(
                                                Screens.MeetingTemplateScreen.createRoute(template.id)
                                            )
                                        }
                                        TemplateType.JOURNAL -> {
                                            navController.navigate(
                                                Screens.JournalTemplateScreen.createRoute(template.id)
                                            )
                                        }
                                        TemplateType.TASK -> {
                                            navController.navigate(
                                                Screens.NewTaskTemplateScreen.createRoute(template.id)
                                            )
                                        }
                                        TemplateType.IDEA -> {
                                            navController.navigate(
                                                Screens.IdeaTemplateScreen.createRoute(template.id)
                                            )
                                        }
                                    }
                                },
                                themeViewModel = themeViewModel

                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun SearchResultTemplateItem(
    template: Template,
    searchQuery: String,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(1.dp, localTheme.borderColor),
            colors = CardDefaults.cardColors(containerColor = localTheme.textFieldBg),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_file), // You need to add this icon
                    contentDescription = "Template",
                    tint = Color(0xFF4EA8DE),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // Highlighted Title
                    HighlightedText(
                        text = template.title,
                        highlight = searchQuery,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        normalColor = localTheme.headingText,
                        highlightColor = Color(0xFF5E60CE)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Template type badge
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = template.dateTime,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = localTheme.textSecondaryMain
                        )
                    }


                }
            }
        }
    }
}

@Composable
fun SearchResultFileItem(
    recording: AudioRecording,
    searchQuery: String,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(1.dp, localTheme.borderColor),
            colors = CardDefaults.cardColors(containerColor = localTheme.textFieldBg),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .clickable { onClick() }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_file),
                    contentDescription = "Audio File",
                    tint = Color(0xFF4EA8DE),
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    // ✅ Only Title Highlight
                    HighlightedText(
                        text = recording.title,
                        highlight = searchQuery,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        normalColor = localTheme.headingText,
                        highlightColor = Color(0xFF5E60CE)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${recording.recordingDate}  ${recording.recordingTime}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = localTheme.textSecondaryMain
                        )

                        if (recording.duration > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${formatDuration(recording.duration)}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = localTheme.textSecondaryMain
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HighlightedText(
    text: String,
    highlight: String,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    normalColor: Color,
    highlightColor: Color,
    maxLines: Int = Int.MAX_VALUE
) {
    val annotatedString = buildAnnotatedString {
        val startIndex = text.indexOf(highlight, ignoreCase = true)
        if (startIndex >= 0) {
            append(text.substring(0, startIndex))
            withStyle(
                style = SpanStyle(
                    color = highlightColor,
                    fontWeight = FontWeight.Bold,
                    background = highlightColor.copy(alpha = 0.2f)
                )
            ) {
                append(text.substring(startIndex, startIndex + highlight.length))
            }
            append(text.substring(startIndex + highlight.length))
        } else {
            append(text)
        }
    }

    Text(
        text = annotatedString,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = normalColor,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis
    )
}

fun getSearchSnippet(text: String, query: String, snippetLength: Int = 100): String {
    val index = text.indexOf(query, ignoreCase = true)
    if (index == -1) return text.take(snippetLength) + if (text.length > snippetLength) "..." else ""

    val start = maxOf(0, index - snippetLength / 2)
    val end = minOf(text.length, start + snippetLength)

    val snippet = text.substring(start, end)
    val prefix = if (start > 0) "..." else ""
    val suffix = if (end < text.length) "..." else ""

    return prefix + snippet + suffix
}