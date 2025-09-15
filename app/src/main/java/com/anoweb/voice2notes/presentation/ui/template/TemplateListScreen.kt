package com.anoweb.voice2notes.presentation.ui.template

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme


/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateListScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()

) {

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

            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "New Note",
                                fontWeight = FontWeight.Bold,
                                color = localTheme.headingText,
                                fontSize = 24.sp
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                navController.navigateUp()
                            }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_back),
                                    contentDescription = "Back",
                                    tint = localTheme.headingText
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                },
                containerColor = Color.Transparent
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState())
                ) {

                    Text(
                        "Choose a template",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = localTheme.headingText
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    TemplateListItem(
                        item = TemplateItem(
                            id = 1,
                            title = "Lecture",
                            description = "Capture key points from lectures.",
                            image = R.drawable.img_lecture
                        ),
                        navController = navController,
                        themeViewModel = themeViewModel
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TemplateListItem(
                        item = TemplateItem(
                            id = 2,
                            title = "Meeting",
                            description = "Summarize discussions and action items.",
                            image = R.drawable.img_meeting
                        ),
                        navController = navController,
                        themeViewModel = themeViewModel


                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TemplateListItem(
                        item = TemplateItem(
                            id = 3,
                            title = "Journal",
                            description = "Reflect on your thoughts and experiences.",
                            image = R.drawable.img_journal
                        ),
                        navController = navController,
                        themeViewModel = themeViewModel


                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TemplateListItem(
                        item = TemplateItem(
                            id = 4,
                            title = "Idea",
                            description = "Brainstorm and organize your ideas.",
                            image = R.drawable.img_idea
                        ),
                        navController = navController,
                        themeViewModel = themeViewModel


                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TemplateListItem(
                        item = TemplateItem(
                            id = 5,
                            title = "Task",
                            description = "Plan and tackle your tasks step by step",
                            image = R.drawable.img_journal
                        ),
                        navController = navController,
                        themeViewModel = themeViewModel


                    )

                }

            }

        }
    }

}

@Composable
fun TemplateListItem(
    modifier: Modifier = Modifier,
    item: TemplateItem,
    navController: NavHostController,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, localTheme.borderColor, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(localTheme.textFieldBg)
                .clickable {
                    navController.navigate(Screens.RecordingScreen.createRoute(item.id))
                }
                .padding(horizontal = 12.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(item.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = localTheme.headingText)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(item.description, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = localTheme.textSecondaryMain)
                }
                Image(painter = painterResource(item.image), contentDescription = item.title)
            }
        }
    }
}


data class TemplateItem(
    val id: Int,
    val title: String,
    val description: String,
    val image: Int
)