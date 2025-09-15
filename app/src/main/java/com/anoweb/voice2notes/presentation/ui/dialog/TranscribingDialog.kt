package com.anoweb.voice2notes.presentation.ui.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme


/**
 * Author: Mahmood Ahmad
 */

@Composable
fun TranscriptionDialog(
    isVisible: Boolean = true,
    progress: Float = 0f,
    onDismiss: () -> Unit = {},
    onOkClick: () -> Unit = {},
    onDontShowAgainChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    var dontShowAgain by remember { mutableStateOf(false) }

    val gradientBrush = remember {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF4EA8DE),
                Color(0xFF5E60CE),
                Color(0xFF7A43D1),
            )
        )
    }

    if (isVisible) {
        val currentThemeMode by themeViewModel.currentTheme.collectAsState()
        val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
        val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

        CompositionLocalProvider(LocalTheme provides themeColor) {
            val localTheme = LocalTheme.current

            Dialog(onDismissRequest = onDismiss) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = localTheme.textFieldBg
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Title
                        Text(
                            text = "Note",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = localTheme.headingText,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Progress bar
                        LinearProgressIndicator(
                            progress = progress / 100f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            color = Color(0xFF6366F1),
                            trackColor = Color(0xFFE5E7EB)
                        )

                        // Transcribing text
                        Text(
                            text = "Transcribing... ${progress.toInt()}%",
                            fontSize = 16.sp,
                            color = localTheme.text700,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Tip text
                        Text(
                            text = "Tip: An audio file without noise will increase your transcription accuracy.",
                            fontSize = 14.sp,
                            color = localTheme.textSecondaryMain,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Checkbox row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = dontShowAgain,
                                onCheckedChange = {
                                    dontShowAgain = it
                                    onDontShowAgainChanged(it)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFF6930C3),
                                    uncheckedColor = localTheme.checkBoxUnselected,
                                    checkmarkColor = Color.White
                                )
                            )
                            Text(
                                text = "Don't show this again",
                                fontSize = 14.sp,
                                color =  localTheme.textSecondaryMain,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        // OK Button
                        Button(
                            onClick = onOkClick,
                            modifier = Modifier
                                .shadow(
                                    elevation = 6.dp,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .background(
                                    brush = gradientBrush,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .fillMaxWidth()
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent // Purple-blue gradient start color
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Export",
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
}
