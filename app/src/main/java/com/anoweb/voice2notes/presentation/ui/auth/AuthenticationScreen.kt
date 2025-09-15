package com.anoweb.voice2notes.presentation.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors


/**
 * Author: Mahmood Ahmad
 */


@Composable
fun AuthentificationScreen(modifier: Modifier = Modifier, navController: NavHostController) {


    val themeColor = if (isSystemInDarkTheme()) darkThemeColors else lightThemeColors
    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {

            Image(
                painter = painterResource(localTheme.surface),
                contentDescription = "onboarding_bg",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )



            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Spacer to push the illustration down from the status bar
                Spacer(modifier = Modifier.height(100.dp))

                // Main Illustration
                // IMPORTANT: Replace 'R.drawable.login_illustration' with your actual drawable resource.
                Image(
                    painter = painterResource(id = R.drawable.auth_image),
                    contentDescription = "Security illustration with a padlock",
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .aspectRatio(1.1f),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Headline Text
                Text(
                    text = "One Step Away from\nSmarter Notes 💡",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp,
                    color = localTheme.headingText
                )

                Spacer(modifier = Modifier.height(60.dp))

                // Google Login Button
                LoginOptionButton(
                    iconResId = R.drawable.ic_google,
                    text = "Continue with Google",
                    onClick = { /* TODO: Handle Google Login */ },
                    textColor = localTheme.headingText,
                    buttonColor = localTheme.boxBackground
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Email Login Button
                LoginOptionButton(
                    iconResId = R.drawable.ic_gmail,
                    text = "Continue with Email",
                    onClick = { navController.navigate(Screens.SignUpScreen.route) },
                    textColor = localTheme.headingText,
                    buttonColor = localTheme.boxBackground
                )
            }
        }
    }
}

@Composable
fun LoginOptionButton(
    iconResId: Int,
    text: String,
    onClick: () -> Unit,
    textColor: Color,
    buttonColor: Color
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = Color.Black
        ),

        ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // IMPORTANT: Replace with your actual drawable resources.
            Image(
                painter = painterResource(id = iconResId),
                contentDescription = null, // The button text provides context
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = textColor

            )
        }
    }
}
