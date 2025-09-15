package com.anoweb.voice2notes.presentation.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anoweb.voice2notes.R
import kotlinx.coroutines.delay


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun FolderCardPager(
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 3 })

    // Auto-scroll effect
    LaunchedEffect(pagerState) {
        while (true) {
            delay(3000) // Wait 3 seconds

            val nextPage = if (pagerState.currentPage == 2) {
                0 // Jump directly from page 3 to page 1
            } else {
                pagerState.currentPage + 1
            }

            pagerState.animateScrollToPage(
                page = nextPage,
                animationSpec = tween(
                    durationMillis = 800,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    // Sample data for the three cards
    val folderData = listOf(
        FolderCardData(
            title = "Never forget again",
            description = "Export or share your notes \nanytime in the format that fits\nyour flow.",
            gradientColors = listOf(Color(0xFF6930C3), Color(0xFF5E60CE)),
            imageRes = R.drawable.img,
            width = 172.dp,
            height =  172.dp,
        ),
        FolderCardData(
            title = "Just say it",
            description = "create a note, or search  truly \nhands-free productivity.",
            gradientColors = listOf(Color(0xFF6930C3), Color(0xFF5E60CE)),
            imageRes = R.drawable.img_2_2,
            width = 172.dp,
            height = 172.dp
        ),
        FolderCardData(
            title = "Your notes, your way",
            description = "Set quick reminders from your \nnotes to stay on track.",
            gradientColors = listOf(Color(0xFF6930C3), Color(0xFF5E60CE)),
            imageRes = R.drawable.img_3_2,
            width = 172.dp,
            height = 172.dp
        )
    )

    Column {
        // Horizontal Pager
        HorizontalPager(
            state = pagerState,
            modifier = modifier
        ) { page ->
            FolderCard(
                folderData = folderData[page]
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Page Indicators with Animation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(3) { index ->
                val isSelected = pagerState.currentPage == index

                // Animated values
                val width by animateDpAsState(
                    targetValue = if (isSelected) 30.dp else 12.dp,
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = FastOutSlowInEasing
                    ),
                    label = "indicator_width"
                )

                val alpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0.3f,
                    animationSpec = tween(
                        durationMillis = 300,
                        easing = FastOutSlowInEasing
                    ),
                    label = "indicator_alpha"
                )

                val scale by animateFloatAsState(
                    targetValue = if (isSelected) 1.1f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "indicator_scale"
                )

                Box(
                    modifier = Modifier
                        .size(width = width, height = 7.dp)
                        .scale(scale)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            Color(0xFF6930C3).copy(alpha = alpha)
                        )
                )

                if (index < 2) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
    }
}

data class FolderCardData(
    val title: String,
    val description: String,
    val gradientColors: List<Color>,
    val imageRes: Int,
    val width: Dp,
    val height: Dp
)

@Composable
fun FolderCard(
    folderData: FolderCardData,
    modifier: Modifier = Modifier
) {
    // Use Box to allow image to overflow
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(132.dp) // Keep original card height
    )
    {
        // The card itself
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp),
            shape = RoundedCornerShape(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = folderData.gradientColors
                        )
                    )
                    .padding(start = 16.dp)
            ) {
                // Only text content inside the card
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.6f), // Limit width to give space for image
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = folderData.title,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = folderData.description,
                        color = Color(0xFFC2C3EF),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Image positioned absolutely outside the card
        Image(
            painter = painterResource(folderData.imageRes),
            contentDescription = null,
            modifier = Modifier
                .width(folderData.width)
                .height(folderData.height)
                .align(Alignment.CenterEnd)
                .offset(y = (-20).dp) // This will now work and stick out
        )
    }
}