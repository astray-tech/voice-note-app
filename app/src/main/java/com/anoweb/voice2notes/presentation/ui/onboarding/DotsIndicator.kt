package com.anoweb.voice2notes.presentation.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Author: Mahmood Ahmad
 */




@Composable
fun DotsIndicator(
    totalDots: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.padding(16.dp)
    ) {
        for (i in 0 until totalDots) {
            val isSelected = i == selectedIndex

            // Animate color and width changes
            val color by animateColorAsState(
                targetValue = if (isSelected) Color(0xFF5E60CE) else Color(0xFF979CA8),
                animationSpec = tween(300),
                label = "dot_color"
            )

            val width by animateDpAsState(
                targetValue = if (isSelected) 30.dp else 12.dp,
                animationSpec = tween(300),
                label = "dot_width"
            )

            Box(
                modifier = Modifier
                    .padding(horizontal = 2.dp)
                    .width(width)
                    .height(7.dp)
                    .background(color = color, shape = RoundedCornerShape(200.dp))
            )
        }
    }
}
