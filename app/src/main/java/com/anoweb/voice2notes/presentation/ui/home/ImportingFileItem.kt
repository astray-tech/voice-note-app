package com.anoweb.voice2notes.presentation.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.domain.model.ImportingFileInfo
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import kotlinx.coroutines.delay


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun ImportingFileItem(
    importingFileInfo: ImportingFileInfo,
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel
) {
    var isArrowVisible by remember { mutableStateOf(true) }
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current
        // Toggle visibility every second while importing
        LaunchedEffect(importingFileInfo.isCompleted) {
            if (!importingFileInfo.isCompleted) {
                while (true) {
                    delay(1000)
                    isArrowVisible = !isArrowVisible
                }
            }
        }

        Card(
            modifier = modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = localTheme.bottomSheetItemBg
//                if (importingFileInfo.isCompleted)
//                Color(0xFFE8F5E8) else Color(0xFFF4F4F6)
            ),
            border = BorderStroke(
                width = 1.dp,
                color = Color(0xFF5E60CE)
//                if (importingFileInfo.isCompleted)
//                Color(0xFF4CAF50)
//            else Color(0xFF5E60CE)
            ),

            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                Color(0xFF81C1E8),
//                            if (importingFileInfo.isCompleted)
//                                Color(0xFF4CAF50)
//                            else Color(0xFF87CEEB),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            painter = painterResource(id = R.drawable.ic_music_note),
                            contentDescription = "Audio file",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )

                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(
                        text = importingFileInfo.fileName,
                        fontSize = 14.sp,
                        color = localTheme.headingText,
                        maxLines = 1,
                        fontWeight = FontWeight.Medium,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!importingFileInfo.isCompleted) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_cloud_arrow_up),
                                contentDescription = "",
                                tint = Color(0xFF4EA8DE)
                            )

                            FadingArrowIcon(isArrowVisible)
                        }
                        Text(
                            "${(importingFileInfo.progress * 100).toInt()}%",
                            fontSize = 16.sp,
                            color = localTheme.headingText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    } else {
                        Text(
                            "Imported",
                            fontSize = 12.sp,
                            color = localTheme.text700,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FadingArrowIcon(isVisible: Boolean) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {

        Icon(
            painter = painterResource(R.drawable.ic_arrow_up),
            contentDescription = "",
            modifier = Modifier
                .padding(top = 8.dp)
                .size(9.dp),
            tint = Color(0xFF4EA8DE)

        )
    }
}