package com.anoweb.voice2notes.presentation.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.anoweb.voice2notes.R


/**
 * Author: Mahmood Ahmad
 */


data class CustomTheme(
    val surface: Int,
    val headingText: Color,
    val textSecondaryMain: Color,
    val text700: Color,
    val boxBackground: Color,
    val boxLightBlue: Color,
    val iconColor: Color,
    val textFieldBg: Color,
    val borderColor: Color,
    val tabUnselected: Color,
    val bottomSheetItemBg: Color,
    val checkBoxUnselected: Color,
    val text400: Color,
    val buttonBg: Color,
    val settingBorder: Color,
    val settingBg: Color,
    val cursorColor: Color,
    val iconBoxColor: Color,
    val purpleBg: Color,
    val error: Color,
    val emojiIconColor: Color,
    val isLight: Boolean
)

val lightThemeColors = CustomTheme(
    surface = R.drawable.onboarding_bg,
    headingText = Color(0xFF1B1D28),

    isLight = true,
    textSecondaryMain = Color(0xFF6B7280),
    boxBackground = Color(0xFFFFFFFF),
    text700 = Color(0xFF565C67),
    boxLightBlue = Color(0xFFD9DBE6),
    iconColor = Color(0xFF6B7280),

    textFieldBg = Color(0xFFFFFFFF),
    borderColor = Color(0xFFF5F5F5),
    tabUnselected = Color(0xFF313131),

    bottomSheetItemBg = Color(0xFFF4F4F6),
    checkBoxUnselected = Color(0xFF565C67),
    text400 = Color(0xFF979CA8),
    buttonBg = Color(0xFFF4F4F6),
    settingBorder = Color(0xFFD9DBE6),
    settingBg = Color(0xFFF4F4F6),
    cursorColor = Color.Black,
    iconBoxColor = Color(0xFFD9DBE6),
    error = Color(0xFFEF4444),
    emojiIconColor = Color(0xFFD6D3D1),
    purpleBg = Color(0xFFD9DBE6),
)

val darkThemeColors = CustomTheme(
    surface = R.drawable.bg_dark,
    headingText = Color(0xFFFFFFFF),

    isLight = false,
    textSecondaryMain = Color(0xFF979CA8),
    boxBackground = Color(0xFF1E1E1E),
    text700 = Color(0xFF979CA8),
    boxLightBlue = Color(0xFF2A2A2A),
    iconColor = Color(0xFF979CA8),
    textFieldBg = Color(0xFF181818),
    borderColor = Color(0xFF313131),
    tabUnselected = Color(0xFFFFFFFF),
    bottomSheetItemBg = Color(0xFF121212),
    checkBoxUnselected = Color(0xFFD9DBE6),
    text400 = Color(0xFF6B7280),
    buttonBg = Color(0xFF121212),
    settingBorder = Color(0xFF313131),
    settingBg = Color(0xFF121212),
    cursorColor = Color.White,
    iconBoxColor = Color(0xFF313131),
    error = Color(0xFFEF4444),
    emojiIconColor = Color(0xFFFFFFFF),
    purpleBg = Color(0xFFD9DBE6),


)

val LocalTheme = staticCompositionLocalOf<CustomTheme> {
    error("No colors provided")
}