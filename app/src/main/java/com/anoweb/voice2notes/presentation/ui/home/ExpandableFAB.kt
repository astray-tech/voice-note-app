package com.anoweb.voice2notes.presentation.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.anoweb.voice2notes.R


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun ExpandableFAB(
    modifier: Modifier = Modifier,
    gradientColors: List<Color>,
    isExpanded: Boolean,
    onFabClick: () -> Unit,
    onImportClick: () -> Unit,
    onMicrophoneClick: () -> Unit,
    onUpdateClick: () -> Unit,
    actionButtonBgColor: Color
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else 45f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "fab_rotation"
    )

    // Animate FAB scale smoothly instead of instant change
    val fabScale by animateFloatAsState(
        targetValue = if (isExpanded) 1.1f else 1f,
        animationSpec = tween(300, easing = FastOutSlowInEasing),
        label = "fab_scale"
    )

    // Staggered animations for each button
    val deleteScale by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 250,
            delayMillis = if (isExpanded) 50 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "delete_scale"
    )

    val micScale by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 250,
            delayMillis = if (isExpanded) 100 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "mic_scale"
    )

    val updateScale by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 250,
            delayMillis = if (isExpanded) 150 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "update_scale"
    )

    // Movement animations - buttons move from center outward
    val deleteOffset by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            delayMillis = if (isExpanded) 50 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "delete_offset"
    )

    val micOffset by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            delayMillis = if (isExpanded) 100 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "mic_offset"
    )

    val updateOffset by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            delayMillis = if (isExpanded) 150 else 0,
            easing = FastOutSlowInEasing
        ),
        label = "update_offset"
    )

    // Alpha animations with slight delays
    val deleteAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 200,
            delayMillis = if (isExpanded) 100 else 0,
            easing = LinearEasing
        ),
        label = "delete_alpha"
    )

    val micAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 200,
            delayMillis = if (isExpanded) 150 else 0,
            easing = LinearEasing
        ),
        label = "mic_alpha"
    )

    val updateAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(
            durationMillis = 200,
            delayMillis = if (isExpanded) 200 else 0,
            easing = LinearEasing
        ),
        label = "update_alpha"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Action buttons - Always render but with animated visibility
        // This prevents the conditional rendering issue

        // Delete button (left) - emerges from center and moves to position
        ActionButton(
            icon = R.drawable.ic_import,
            contentDescription = "Delete",
            backgroundColor = actionButtonBgColor,
            modifier = Modifier
                .offset(
                    x = (-65 * deleteOffset).dp,
                    y = (-35 * deleteOffset).dp
                )
                .scale(deleteScale)
                .alpha(deleteAlpha),
            onClick = onImportClick,
            enabled = deleteAlpha > 0.1f // Only clickable when visible
        )

        // Microphone button (top) - emerges from center and moves upward
        ActionButton(
            icon = R.drawable.ic_microphone_fab,
            contentDescription = "Microphone",
            backgroundColor = actionButtonBgColor,
            modifier = Modifier
                .offset(
                    x = 0.dp,
                    y = (-80 * micOffset).dp
                )
                .scale(micScale)
                .alpha(micAlpha),
            onClick = onMicrophoneClick,
            enabled = micAlpha > 0.1f // Only clickable when visible
        )

        // Update button (right) - emerges from center and moves to position
        ActionButton(
            icon = R.drawable.ic_template,
            contentDescription = "Update",
            backgroundColor = actionButtonBgColor,
            modifier = Modifier
                .offset(
                    x = (65 * updateOffset).dp,
                    y = (-35 * updateOffset).dp
                )
                .scale(updateScale)
                .alpha(updateAlpha),
            onClick = onUpdateClick,
            enabled = updateAlpha > 0.1f // Only clickable when visible
        )

        // Main FAB with smooth scale animation
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .border(width = 1.dp, Color(0xFFFFFFFF), CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = gradientColors,
                        start = Offset(0f, 0f),
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    ),
                    shape = CircleShape
                )
                .clickable { onFabClick() }
                .scale(fabScale), // Use animated scale instead of instant
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = "Add new file",
                tint = Color.White,
                modifier = Modifier
                    .size(18.dp)
                    .rotate(rotation)
            )
        }
    }
}
