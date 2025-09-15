package com.anoweb.voice2notes.presentation.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.anoweb.voice2notes.presentation.theme.ThemeMode
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.presentation.ui.dialog.RatingFeedbackDialog

/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    var showRatingDialog by remember { mutableStateOf(false) }

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier.fillMaxSize()
        )
        {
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
                                "Settings", fontWeight = FontWeight.Bold, fontSize = 24.sp,
                                color = localTheme.headingText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_back),
                                    contentDescription = "Back",
                                    tint = localTheme.headingText
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent,

                            )
                    )
                },
                // Make Scaffold transparent to show the background gradient
                containerColor = Color.Transparent
            )
            { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        SettingsSection(title = "General", themeViewModel = themeViewModel) { vm ->
                            SettingsClickableItem(
                                icon = R.drawable.ic_email,
                                title = "Email",
                                subtitle = "devonizart590@gmail.com",
                                themeViewModel = themeViewModel
                            )
                            SettingsToggleItem(
                                icon = R.drawable.ic_notification,
                                title = "Notification",
                                initialChecked = true,
                                themeViewModel = themeViewModel

                            )
                            SettingsThemeToggleItem(
                                icon = R.drawable.ic_theme,
                                title = "Theme",
                                currentMode = currentThemeMode,
                                onThemeChange = { newMode ->
                                    vm.setTheme(newMode) // 👈 use passed viewModel
                                },
                                themeViewModel = themeViewModel

                            )
                        }

                    }

                    item {
                        SettingsSection(title = "Trash", themeViewModel = themeViewModel) {
                            SettingsClickableItem(
                                icon = R.drawable.ic_delete,
                                title = "Recently Deleted items",
                                onClick = {

                                    navController.navigate(Screens.RecentlyDeletedScreen2.route)

                                },
                                themeViewModel = themeViewModel

                            )
                        }
                    }

                    item {
                        SettingsSection(title = "Others", themeViewModel = themeViewModel) {
                            SettingsClickableItem(
                                icon = R.drawable.ic_feedback,
                                title = "Feedback",
                                onClick = {
                                    navController.navigate(Screens.FeedbackScreen2.route)

                                },
                                themeViewModel = themeViewModel

                            )
                            SettingsClickableItem(
                                icon = R.drawable.ic_rate_us,
                                title = "Rate us",
                                onClick = {
                                    showRatingDialog = true
                                },
                                themeViewModel = themeViewModel

                            )
                            SettingsClickableItem(
                                icon = R.drawable.ic_privacy_policy,
                                title = "Privacy Policy",
                                themeViewModel = themeViewModel

                            )
                        }
                    }
                }
            }
        }
        if (showRatingDialog) {
            RatingFeedbackDialog(
                onRatingChanged = {
                },
                onNoThanks = {
                    showRatingDialog = false
                },
                onRateUs = {
                    showRatingDialog = false
                }
            )
        }
    }
}


@Composable
fun SettingsSection(
    title: String,
    themeViewModel: ThemeViewModel,
    content: @Composable ColumnScope.(ThemeViewModel) -> Unit
) {

    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Column(

            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(localTheme.textFieldBg)

        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                modifier = Modifier.padding(start = 12.dp),
                color = localTheme.text700,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )

            Column {
                content(themeViewModel)
            }
            Spacer(modifier = Modifier.height(16.dp))

        }
    }
}

@Composable
fun SettingsClickableItem(
    icon: Int,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit = {},
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.settingBorder
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.settingBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),

            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClick = {
                            onClick()
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF81C1E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = title,
                        tint = Color(0xFFFFFFFF)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = localTheme.textSecondaryMain
                        )
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.arrow_right),
                    contentDescription = null,
                    tint = localTheme.headingText
                )
            }
        }
    }
}

@Composable
fun SettingsToggleItem(
    icon: Int,
    title: String,
    initialChecked: Boolean,
    themeViewModel: ThemeViewModel
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = null
    var checked by remember { mutableStateOf(initialChecked) }
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.settingBorder
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.settingBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),

            ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF81C1E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = title,
                        tint = Color(0xFFFFFFFF)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = localTheme.headingText,
                    modifier = Modifier.weight(1f)
                )
                Image(
                    painter = painterResource(if (checked) R.drawable.ic_switch_on else R.drawable.ic_switch_off),
                    contentDescription = null,
                    modifier = Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = indication,
                        onClick = { checked = !checked }
                    )
                )
            }
        }
    }
}

@Composable
fun SettingsThemeToggleItem(
    icon: Int,
    title: String,
    currentMode: ThemeMode, // Assuming ThemeMode.LIGHT / ThemeMode.DARK
    onThemeChange: (ThemeMode) -> Unit,
    themeViewModel: ThemeViewModel
) {
    val interactionSource = remember { MutableInteractionSource() }
    val indication = null
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors


    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current
        val isDark = currentMode == ThemeMode.DARK

        Card(
            border = BorderStroke(
                width = 1.dp,
                color = localTheme.settingBorder
            ),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.settingBg
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .padding(vertical = 8.dp, horizontal = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF81C1E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(icon),
                        contentDescription = title,
                        tint = Color.White
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = localTheme.headingText,
                    modifier = Modifier.weight(1f)
                )

                Image(
                    painter = painterResource(
                        if (isDark) R.drawable.ic_switch_on else R.drawable.ic_switch_off
                    ),
                    contentDescription = if (isDark) "Dark Mode" else "Light Mode",
                    modifier = Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = indication,
                        onClick = {
                            val newMode = if (isDark) ThemeMode.LIGHT else ThemeMode.DARK
                            onThemeChange(newMode)
                        }
                    )
                )
            }
        }
    }
}
