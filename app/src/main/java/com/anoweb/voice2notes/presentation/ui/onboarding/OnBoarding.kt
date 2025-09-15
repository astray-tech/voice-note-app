package com.anoweb.voice2notes.presentation.ui.onboarding

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anoweb.voice2notes.R

/**
 * Author: Mahmood Ahmad
 */


sealed class OnBoarding(
    val title: String,
    val desc: String,
    val image: Int,
    val image2: Int,
    val image2Height: Dp? = null // default = no height
) {
    object First : OnBoarding(
        title = "Capture Your Voice,\n Instantly",
        desc = "High-quality voice recording with one tap\n anytime, anywhere. Organize by title, tags, and\n folders.",
        image = R.drawable.onboarding_img1,
        image2 = R.drawable.img_onboarding_3
        // No custom height
    )

    object Second : OnBoarding(
        title = "Turn Speech Into\n Smart Text",
        desc = "Transcribe your voice in real-time or offline\n fast, accurate, and ready to edit or export.",
        image = R.drawable.onboarding_img2,
        image2 = R.drawable.img_onboarding_2,
        image2Height = 276.dp
    )

    object Third : OnBoarding(
        title = "Never Miss a\n Thought Again",
        desc = "Set reminders for your notes or voice memos\n so your best ideas never get lost in the noise.",
        image = R.drawable.onboarding_img3,
        image2 = R.drawable.img_onboarding_1,
        image2Height = 288.dp
    )
}

