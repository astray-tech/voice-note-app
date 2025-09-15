package com.anoweb.voice2notes.presentation.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


/**
 * Author: Mahmood Ahmad
 */

@Composable
fun NavigationItem(
    selectedIcon: Int,
    unselectedIcon: Int,
    label: String,
    selected: Boolean,
    selectedColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(
                onClick = { onClick() },
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            )
            .padding(top = 8.dp, start = 8.dp, end = 8.dp)
    ) {
        Icon(
            painter = painterResource(id = if (selected) selectedIcon else unselectedIcon),
            contentDescription = label,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 16.sp,
            style =
                if (selected) {
                TextStyle(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF4EA8DE),
                        Color(0xFF5E60CE),
                        Color(0xFF7A43D1),

                    )
                )
            )}else{
                TextStyle(
                    color = Color(0xFF565C67)
                )
            },
            fontWeight = FontWeight.SemiBold
        )
    }
}
