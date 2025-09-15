package com.anoweb.voice2notes.presentation.ui


/**
 * Author: Mahmood Ahmad
 */


import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.domain.utils.OnboardingDataStore
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import com.anoweb.voice2notes.ui.theme.fontFamily
import kotlinx.coroutines.delay

@Composable
fun AnimatedSplashScreen(
    iconRes: Int,
    onAnimationComplete: () -> Unit = {},
    modifier: Modifier = Modifier,
    navController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()

) {
    var animationStarted by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val onboardingStatus =
        OnboardingDataStore.getOnboardingStatus(context).collectAsState(initial = false).value

//    LaunchedEffect(Unit) {
//
//
//
//    }
    LaunchedEffect(key1 = onboardingStatus, onAnimationComplete) {
        delay(300) // Reduced initial delay for quicker start
        animationStarted = true
        delay(2700) // Adjusted total duration
        onAnimationComplete()
        // Navigate based on the onboarding status
        if (onboardingStatus) {
            navController.navigate(Screens.MainScreen.route) {
                // Clear the navigation stack to prevent navigating back to splash or onboarding
                popUpTo(Screens.SplashScreen.route) { inclusive = true }
            }
        } else {
            navController.navigate(Screens.WelcomeScreen.route) {
                // Clear the navigation stack to prevent navigating back to splash once onboarding is completed
                popUpTo(Screens.SplashScreen.route) { inclusive = true }
            }
        }
    }


    // Smoother icon scale animation with cubic bezier easing
    val iconScale by animateFloatAsState(
        targetValue = if (animationStarted) 0.35f else 1f,
        animationSpec = tween(
            durationMillis = 1000,
            delayMillis = 800,
            easing = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f) // Custom smooth easing
        ),
        label = "iconScale"
    )

    // Smoother icon horizontal movement
    val iconOffsetX by animateFloatAsState(
        targetValue = if (animationStarted) -190f else 0f,
        animationSpec = tween(
            durationMillis = 1000,
            delayMillis = 800,
            easing = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1f) // Material design standard easing
        ),
        label = "iconOffsetX"
    )

    // Smoother text slide-in animation
    val textOffsetX by animateFloatAsState(
        targetValue = if (animationStarted) 60f else 400f,
        animationSpec = tween(
            durationMillis = 800,
            delayMillis = 1200,
            easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1f) // Decelerate easing
        ),
        label = "textOffsetX"
    )

    // Smoother text fade-in with slight overlap
    val textAlpha by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = 1100,
            easing = CubicBezierEasing(0.4f, 0.0f, 0.6f, 1f) // Smooth fade
        ),
        label = "textAlpha"
    )

    // Optional: Add a subtle scale animation to the text for extra polish
    val textScale by animateFloatAsState(
        targetValue = if (animationStarted) 1f else 0.8f,
        animationSpec = tween(
            durationMillis = 600,
            delayMillis = 1100,
            easing = CubicBezierEasing(0.0f, 0.0f, 0.2f, 1f)
        ),
        label = "textScale"
    )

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

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    ,
                contentAlignment = Alignment.Center
            ) {
                // Icon with smoother animation
                Image(
                    imageVector = ImageVector.vectorResource(id = iconRes),
                    contentDescription = "App Icon",
                    modifier = Modifier
                        .size(240.dp)
                        .graphicsLayer(
                            scaleX = iconScale,
                            scaleY = iconScale,
                            translationX = iconOffsetX
                        )
                )

                // Text with enhanced smooth animation
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontSize = 53.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF5E60CE),
                                fontFamily = fontFamily,
                                letterSpacing = (-1).sp
                            )
                        ) {
                            append("Voice")
                        }
                        withStyle(
                            style = SpanStyle(
                                fontSize = 46.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF5E60CE),
                                fontFamily = fontFamily,
                                letterSpacing = (-1).sp
                            )
                        ) {
                            append("2")
                        }
                        withStyle(
                            style = SpanStyle(
                                fontSize = 53.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF5E60CE),
                                fontFamily = fontFamily,
                                letterSpacing = (-1).sp
                            )
                        ) {
                            append("NoTe")
                        }
                    },
                    modifier = Modifier.graphicsLayer(
                        alpha = textAlpha,
                        translationX = textOffsetX,
                        scaleX = textScale,
                        scaleY = textScale
                    ).padding(start = 16.dp)
                )

            }
        }
    }
}