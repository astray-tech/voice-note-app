package com.anoweb.voice2notes.presentation.ui.onboarding

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.domain.utils.OnboardingDataStore
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme
import kotlinx.coroutines.launch


/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PagerScreen(
    modifier: Modifier = Modifier,
    onBoardingPage: OnBoarding,
    pagerState: PagerState,
    navController: NavHostController,
    themeViewModel: ThemeViewModel = hiltViewModel()
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {
        // Background Image
        Image(
            painter = painterResource(localTheme.surface),
            contentDescription = "onboarding_bg",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Centered content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        )
        {

            Image(
                painter = painterResource(onBoardingPage.image2),
                contentDescription = "onboarding image",
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onBoardingPage.image2Height != null)
                            Modifier.height(onBoardingPage.image2Height)
                        else Modifier
                    ),
            )



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Image(
                    painter = painterResource(onBoardingPage.image),
                    contentDescription = "onboarding image",
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = onBoardingPage.title,
                    fontWeight = FontWeight.Bold,
                    color = localTheme.headingText,
                    textAlign = TextAlign.Center,
                    fontSize = 26.sp,
                    lineHeight = 32.sp
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                text = onBoardingPage.desc,
                color = localTheme.textSecondaryMain,
                textAlign = TextAlign.Center,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(24.dp))

            DotsIndicator(
                totalDots = 3,
                selectedIndex = pagerState.currentPage,
            )
        }

        // Bottom Skip / Finish button
        SkipOrFinishButton(
            pagerState = pagerState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            onClick = {
                if (pagerState.currentPage == 2) {
                    scope.launch {
                        OnboardingDataStore.saveOnboardingStatus(context, true)
                        navController.navigate(Screens.MainScreen.route) {
                            popUpTo(Screens.WelcomeScreen.route) { inclusive = true }
                        }
                    }


                } else {
                    scope.launch {
                        pagerState.animateScrollToPage(
                            page = pagerState.currentPage + 1,
                            animationSpec = tween(
                                durationMillis = 300,
                                easing = FastOutSlowInEasing
                            )
                        )
                    }
                }
            },
            textButtonColor = localTheme.textSecondaryMain,
        )
    }}
}
