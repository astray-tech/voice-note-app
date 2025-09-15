package com.anoweb.voice2notes.presentation.ui.onboarding

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController


/**
 * Author: Mahmood Ahmad
 */


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WelcomeScreen(modifier: Modifier = Modifier,navController: NavHostController) {
    val pages = listOf(
        OnBoarding.First, OnBoarding.Second, OnBoarding.Third
    )

    val pagerState = rememberPagerState(initialPage = 0) {
        pages.size
    }

    Column(modifier = Modifier.fillMaxSize(),
    ) {
        HorizontalPager(
            modifier = Modifier.weight(10f),
            state = pagerState, verticalAlignment = Alignment.Top
        ) { position ->
            PagerScreen(
                onBoardingPage = pages[position],
                pagerState = pagerState,
                modifier = modifier,
                navController = navController,
            )
        }


    }
}