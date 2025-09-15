package com.anoweb.voice2notes.presentation.ui.bottomSheet

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.anoweb.voice2notes.R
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
fun SpeedBottomSheet(
    onDismissRequest: () -> Unit,
    onSpeedSelected: (Float) -> Unit,
    currentSpeed: Float,
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true // This ensures the sheet opens fully
    )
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

        // Track the temporary selected option
        var selectedOption by remember { mutableStateOf(getSpeedDisplayText(currentSpeed)) }

        ModalBottomSheet(
            containerColor = localTheme.textFieldBg,
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = {
                Image(
                    painter = painterResource(R.drawable.drag_handle),
                    contentDescription = null,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        )
        {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {

                // Title
                Text(
                    text = "Playback Speed",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = localTheme.headingText,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // Speed options
                SpeedOptionItem(
                    title = "0.25x",
                    isSelected = selectedOption == "0.25x",
                    onClick = { selectedOption = "0.25x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "0.5x",
                    isSelected = selectedOption == "0.5x",
                    onClick = { selectedOption = "0.5x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "0.75x",
                    isSelected = selectedOption == "0.75x",
                    onClick = { selectedOption = "0.75x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "Normal (1x)",
                    isSelected = selectedOption == "Normal (1x)",
                    onClick = { selectedOption = "Normal (1x)" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "1.25x",
                    isSelected = selectedOption == "1.25x",
                    onClick = { selectedOption = "1.25x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "1.5x",
                    isSelected = selectedOption == "1.5x",
                    onClick = { selectedOption = "1.5x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(8.dp))

                SpeedOptionItem(
                    title = "2x",
                    isSelected = selectedOption == "2x",
                    onClick = { selectedOption = "2x" },
                    themeViewModel = themeViewModel
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { onDismissRequest() },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = localTheme.bottomSheetItemBg
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF565C67)
                        )
                    }

                    Button(
                        onClick = {
                            val speed = parseSpeedFromDisplayText(selectedOption)
                            onSpeedSelected(speed)
                        },
                        modifier = Modifier
                            .shadow(
                                elevation = 6.dp,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .background(
                                brush = gradientBrush,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .weight(1f)
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Apply",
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

// Helper functions to convert between float values and display text
private fun getSpeedDisplayText(speed: Float): String {
    return when (speed) {
        0.25f -> "0.25x"
        0.5f -> "0.5x"
        0.75f -> "0.75x"
        1.0f -> "Normal (1x)"
        1.25f -> "1.25x"
        1.5f -> "1.5x"
        2.0f -> "2x"
        else -> "${speed}x"
    }
}

private fun parseSpeedFromDisplayText(displayText: String): Float {
    return when (displayText) {
        "0.25x" -> 0.25f
        "0.5x" -> 0.5f
        "0.75x" -> 0.75f
        "Normal (1x)" -> 1.0f
        "1.25x" -> 1.25f
        "1.5x" -> 1.5f
        "2x" -> 2.0f
        else -> 1.0f
    }
}
@Composable
fun SpeedOptionItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    themeViewModel: ThemeViewModel
) {
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(localTheme.bottomSheetItemBg)
                .clickable { onClick() }
                .padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = localTheme.headingText,
                modifier = Modifier.weight(1f)
            )

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = Color(0xFF6930C3),
                    unselectedColor = localTheme.text700
                )
            )
        }
    }
}