package com.anoweb.voice2notes.presentation.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.navigation.Screens
import com.anoweb.voice2notes.presentation.theme.LocalTheme
import com.anoweb.voice2notes.presentation.theme.ThemeViewModel
import com.anoweb.voice2notes.presentation.theme.darkThemeColors
import com.anoweb.voice2notes.presentation.theme.lightThemeColors
import com.anoweb.voice2notes.presentation.theme.shouldUseDarkTheme


/**
 * Author: Mahmood Ahmad
 */



@Composable
fun CustomBottomBarWithTrueCutout(
    gradientColors: List<Color>,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onFabClick: () -> Unit,
    navController: NavHostController,
    onImportClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    themeViewModel: ThemeViewModel
) {
    val fabRadius = 28.dp
    val cutoutRadius = fabRadius + 8.dp

    // State for FAB expansion
    var isExpanded by remember { mutableStateOf(false) }
    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors

    CompositionLocalProvider(LocalTheme provides themeColor) {
        val localTheme = LocalTheme.current

        Box(modifier = modifier.fillMaxWidth()) {
            // Custom shaped bottom bar background using XML path
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp) // a bit taller than XML (58.dp) to leave room for FAB cutout
            ) {
                val pathData =
                    "M-305.9,41.06C-307.04,18.18 -288.8,-1 -265.89,-1H141.79C155.32,-1 167.31,7.74 171.44,20.62C180.54,48.96 220.39,49.61 230.42,21.59L230.98,20.03C235.49,7.42 247.44,-1 260.83,-1H696.94C719.06,-1 737,16.94 737,39.06C737,61.18 719.06,79.12 696.94,79.12H-265.89C-287.24,79.12 -304.84,62.38 -305.9,41.06Z"

                // Parse + scale
                val path = PathParser().parsePathString(pathData).toPath()
                val scaleX = size.width / 402f   // viewportWidth
                val scaleY = size.height / 58f   // viewportHeight
                val matrix = android.graphics.Matrix().apply {
                    setScale(scaleX, scaleY)
                }
                val androidPath = path.asAndroidPath()
                androidPath.transform(matrix)
                val scaledPath = Path().apply {
                    reset()
                    addPath(androidPath.asComposePath())
                }

                // Draw background
                drawPath(
                    path = scaledPath,
                    color = localTheme.boxBackground
                )

                // Optional: Shadow stroke
                drawPath(
                    path = scaledPath,
                    color = Color.Black.copy(alpha = 0.08f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Navigation items
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                NavigationItem(
                    selectedIcon = R.drawable.ic_home_filled,
                    unselectedIcon = R.drawable.ic_home_outline,
                    label = "Home",
                    selected = selectedTab == 0,
                    selectedColor = gradientColors.first(),
                    onClick = { onTabSelected(0) }
                )

                Spacer(modifier = Modifier.width(80.dp)) // space for FAB cutout

                NavigationItem(
                    selectedIcon = R.drawable.ic_library_filled,
                    unselectedIcon = R.drawable.ic_library_outline,
                    label = "Library",
                    selected = selectedTab == 1,
                    selectedColor = gradientColors.first(),
                    onClick = { onTabSelected(1) }
                )
            }

            // Expandable FAB
            ExpandableFAB(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-21).dp),
                gradientColors = gradientColors,
                isExpanded = isExpanded,
                onFabClick = {
                    isExpanded = !isExpanded
                    onFabClick()
                },
                onImportClick = {
                    onImportClick()
                    isExpanded = false
                },
                onMicrophoneClick = {
                    navController.navigate(Screens.RecordingScreen.createRoute(-1))
                    isExpanded = false
                },
                onUpdateClick = {
                    navController.navigate(Screens.TemplateListScreen.route)
                    isExpanded = false
                },
                actionButtonBgColor = localTheme.boxBackground,
            )
        }
    }
}



//@Composable
//fun CustomBottomBarWithTrueCutout(
//    gradientColors: List<Color>,
//    selectedTab: Int,
//    onTabSelected: (Int) -> Unit,
//    onFabClick: () -> Unit,
//    navController: NavHostController,
//    onImportClick: () -> Unit = {},
//    modifier: Modifier = Modifier,
//    themeViewModel: ThemeViewModel
//) {
//    // State for FAB expansion
//    var isExpanded by remember { mutableStateOf(false) }
//    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
//    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
//    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors
//
//    CompositionLocalProvider(LocalTheme provides themeColor) {
//        val localTheme = LocalTheme.current
//
//        Box(
//            modifier = modifier
//                .fillMaxWidth()
//                .height(58.dp)
//
//        ) {
//            // SVG background
//            Image(
//                painter = painterResource(id = R.drawable.bottom_bg),
//                contentDescription = null,
//                modifier = Modifier.fillMaxSize(),
//                contentScale = ContentScale.FillBounds
//            )
//
//            // Navigation items row
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .align(Alignment.BottomCenter)
//                    .padding(horizontal = 32.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                NavigationItem(
//                    selectedIcon = R.drawable.ic_home_filled,
//                    unselectedIcon = R.drawable.ic_home_outline,
//                    label = "Home",
//                    selected = selectedTab == 0,
//                    selectedColor = gradientColors.first(),
//                    onClick = { onTabSelected(0) }
//                )
//
//                Spacer(modifier = Modifier.width(80.dp)) // leave notch space for FAB
//
//                NavigationItem(
//                    selectedIcon = R.drawable.ic_library_filled,
//                    unselectedIcon = R.drawable.ic_library_outline,
//                    label = "Library",
//                    selected = selectedTab == 1,
//                    selectedColor = gradientColors.first(),
//                    onClick = { onTabSelected(1) }
//                )
//            }
//
//            // FAB in center notch
//            ExpandableFAB(
//                modifier = Modifier
//                    .align(Alignment.TopCenter)
//                    .offset(y = (-18).dp),
//                gradientColors = gradientColors,
//                isExpanded = isExpanded,
//                onFabClick = {
//                    isExpanded = !isExpanded
//                    onFabClick()
//                },
//                onImportClick = {
//                    onImportClick()
//                    isExpanded = false
//                },
//                onMicrophoneClick = {
//                    navController.navigate(Screens.RecordingScreen.createRoute(-1))
//                    isExpanded = false
//                },
//                onUpdateClick = {
//                    navController.navigate(Screens.TemplateListScreen.route)
//                    isExpanded = false
//                },
//                actionButtonBgColor = localTheme.boxBackground,
//            )
//        }
//    }
//}



//
//@Composable
//fun CustomBottomBarWithTrueCutout(
//    gradientColors: List<Color>,
//    selectedTab: Int,
//    onTabSelected: (Int) -> Unit,
//    onFabClick: () -> Unit,
//    navController: NavHostController,
//    onImportClick: () -> Unit = {},
//    modifier: Modifier = Modifier,
//    themeViewModel: ThemeViewModel
//) {
//    val fabRadius = 28.dp
//    val fabRadiusPx = with(LocalDensity.current) { fabRadius.toPx() }
//    val cutoutRadius = fabRadius + 8.dp
//    val cutoutRadiusPx = with(LocalDensity.current) { cutoutRadius.toPx() }
//
//    // State for FAB expansion
//    var isExpanded by remember { mutableStateOf(false) }
//    val currentThemeMode by themeViewModel.currentTheme.collectAsState()
//    val isDarkTheme = shouldUseDarkTheme(currentThemeMode)
//    val themeColor = if (isDarkTheme) darkThemeColors else lightThemeColors
//    CompositionLocalProvider(LocalTheme provides themeColor) {
//        val localTheme = LocalTheme.current
//
//        Box(modifier = modifier.fillMaxWidth()) {
//            // Custom shaped bottom bar background
//            Canvas(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(80.dp)
//            )
//            {
//                val path = Path().apply {
//                    val centerX = size.width / 2
//                    val topY = 0f
//                    val bottomY = size.height
//
//                    // Start from top-left
//                    moveTo(0f, topY)
//
//                    // Line to start of the cutout
//                    lineTo(centerX - cutoutRadiusPx, topY)
//
//                    // Arc for half-circle cutout
//                    arcTo(
//                        rect = Rect(
//                            left = centerX - cutoutRadiusPx,
//                            top = topY - cutoutRadiusPx,
//                            right = centerX + cutoutRadiusPx,
//                            bottom = topY + cutoutRadiusPx
//                        ),
//                        startAngleDegrees = 180f,
//                        sweepAngleDegrees = -180f,
//                        forceMoveTo = false
//                    )
//
//                    // Line to top-right
//                    lineTo(size.width, topY)
//
//                    // Finish the rectangle
//                    lineTo(size.width, bottomY)
//                    lineTo(0f, bottomY)
//                    close()
//                }
//
//                drawPath(
//                    path = path,
//                    color = localTheme.boxBackground,
//                    style = Fill
//                )
//
//                // Optional: Shadow
//                drawPath(
//                    path = path,
//                    color = Color.Black.copy(alpha = 0.1f),
//                    style = Stroke(width = 1.dp.toPx())
//                )
//            }
//
//            // Navigation items
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(80.dp)
//                    .padding(horizontal = 32.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.Top
//            ) {
//                NavigationItem(
//                    selectedIcon = R.drawable.ic_home_filled,
//                    unselectedIcon = R.drawable.ic_home_outline,
//                    label = "Home",
//                    selected = selectedTab == 0,
//                    selectedColor = gradientColors.first(),
//                    onClick = { onTabSelected(0) }
//                )
//
//
//                Spacer(modifier = Modifier.width(80.dp)) // Space for FAB cutout
//
//                NavigationItem(
//                    selectedIcon = R.drawable.ic_library_filled,
//                    unselectedIcon = R.drawable.ic_library_outline,
//                    label = "Library",
//                    selected = selectedTab == 1,
//                    selectedColor = gradientColors.first(),
//                    onClick = { onTabSelected(1) }
//                )
//            }
//
//            // Expandable FAB with enhanced action buttons animation
//            ExpandableFAB(
//                modifier = Modifier
//                    .align(Alignment.TopCenter)
//                    .offset(y = (-28).dp),
//                gradientColors = gradientColors,
//                isExpanded = isExpanded,
//                onFabClick = {
//                    isExpanded = !isExpanded
//                    onFabClick()
//                },
//                onImportClick = {
//                    onImportClick()
//                    isExpanded = false
//                },
//                onMicrophoneClick = {
//                    // Handle microphone action
//                    navController.navigate(Screens.RecordingScreen.createRoute(-1))
//                    isExpanded = false
//                },
//                onUpdateClick = {
//                    // Handle update action
//                    navController.navigate(Screens.TemplateListScreen.route)
//                    isExpanded = false
//                },
//                actionButtonBgColor = localTheme.boxBackground,
//            )
//        }
//    }
//}