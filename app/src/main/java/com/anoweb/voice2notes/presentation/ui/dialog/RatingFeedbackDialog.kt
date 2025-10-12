package com.anoweb.voice2notes.presentation.ui.dialog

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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


@Composable
fun RatingFeedbackDialog(
    modifier: Modifier = Modifier,
    onRatingChanged: (Int) -> Unit = {},
    onNoThanks: () -> Unit = {},
    onRateUs: () -> Unit = {},
    themeViewModel: ThemeViewModel = hiltViewModel()
) {

    var selectedRating by remember { mutableIntStateOf(5) }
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

        Dialog(
            onDismissRequest = {},
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = localTheme.textFieldBg
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 8.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Icon based on rating using your custom drawables
                    Image(
                        painter = painterResource(id = getDrawableForRating(selectedRating)),
                        contentDescription = "Rating feedback icon",
                        modifier = Modifier
                            .size(109.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title
                    Text(
                        text = "Thanks!",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = localTheme.headingText,
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Description
                    Text(
                        text = "You just made our day! It's amazing to know you had such a wonderful experience. We're thrilled you loved it!",
                        fontSize = 14.sp,
                        color = localTheme.text700,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Star Rating (custom icons)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    )
                    {
                        repeat(5) { index ->
                            val starIndex = index + 1
                            val starDrawable = if (starIndex <= selectedRating) {
                                R.drawable.ic_star_filled
                            } else {
                                R.drawable.ic_star_unfilled
                            }
                            Image(
                                painter = painterResource(id = starDrawable),
                                contentDescription = "Star $starIndex",
                                modifier = Modifier
                                    .size(42.dp)
                                    .clickable (
                                        onClick = {
                                            selectedRating = starIndex
                                            onRatingChanged(starIndex)
                                        },
                                        indication = null,
                                        interactionSource = null
                                    )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))

                    // Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    )
                    {
                        // No Thanks Button
                        Button(
                            onClick = {
                                onNoThanks()
                            },
                            modifier = Modifier

                                .weight(1f)
                                .height(44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = localTheme.bottomSheetItemBg // Purple-blue gradient start color
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "No Thanks!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF565C67)
                            )
                        }

                        Button(
                            onClick = {
                                onRateUs()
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
                                containerColor = Color.Transparent // Purple-blue gradient start color
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Rate Us",
                                fontSize = 14.sp,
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

private fun getDrawableForRating(rating: Int): Int {
    return when (rating) {
        1 -> R.drawable.ic_rating_1_star // Replace with your drawable names
        2 -> R.drawable.ic_rating_2_star
        3 -> R.drawable.ic_rating_3_star
        4 -> R.drawable.ic_rating_4_star
        5 -> R.drawable.ic_rating_5_star
        else -> R.drawable.ic_rating_3_star
    }
}