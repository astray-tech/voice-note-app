package com.anoweb.voice2notes.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.anoweb.voice2notes.R
import com.anoweb.voice2notes.presentation.ui.AnimatedSplashScreen
import com.anoweb.voice2notes.presentation.ui.auth.AuthentificationScreen
import com.anoweb.voice2notes.presentation.ui.auth.SignInScreen
import com.anoweb.voice2notes.presentation.ui.auth.SignUpScreen
import com.anoweb.voice2notes.presentation.ui.feedback.SendFeedbackScreen
import com.anoweb.voice2notes.presentation.ui.feedback.SendFeedbackScreen1
import com.anoweb.voice2notes.presentation.ui.home.MainScreen
import com.anoweb.voice2notes.presentation.ui.library.LibraryScreen
import com.anoweb.voice2notes.presentation.ui.onboarding.WelcomeScreen
import com.anoweb.voice2notes.presentation.ui.recording.VoiceNotesScreen
import com.anoweb.voice2notes.presentation.ui.recording.VoiceRecordingScreen
import com.anoweb.voice2notes.presentation.ui.search.FileSearchScreen
import com.anoweb.voice2notes.presentation.ui.settings.SettingsScreen
import com.anoweb.voice2notes.presentation.ui.template.TemplateListScreen
import com.anoweb.voice2notes.presentation.ui.template.daily_journal.DailyJournalTemplateScreen
import com.anoweb.voice2notes.presentation.ui.template.lecture.LectureScreen
import com.anoweb.voice2notes.presentation.ui.template.meeting.MeetingTemplateScreen
import com.anoweb.voice2notes.presentation.ui.template.new_idea.NewIdeaTemplateScreen
import com.anoweb.voice2notes.presentation.ui.template.new_task.NewTaskTemplateScreen
import com.anoweb.voice2notes.presentation.ui.trash.TrashScreen
import com.anoweb.voice2notes.presentation.ui.trash.TrashScreen2
import com.anoweb.voice2notes.presentation.viewmodel.AudioRecordingViewModel


/**
 * Author: Mahmood Ahmad
 */


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavHost(modifier: Modifier = Modifier, navController: NavHostController,viewModel: AudioRecordingViewModel) {

    var hideBottomBar by remember { mutableStateOf(false) }
    NavHost(
        navController = navController,
        startDestination = Screens.SplashScreen.route
    ) {
        composable(
            Screens.SplashScreen.route
        ) {
            AnimatedSplashScreen(
                iconRes = R.drawable.ic_splash,
                onAnimationComplete = {
                    navController.navigate(Screens.WelcomeScreen.route)
                },
                navController = navController
            )
        }

        composable(
            Screens.WelcomeScreen.route
        ) {
            WelcomeScreen(
                navController = navController
            )


        }

        composable(
            Screens.LibraryScreen.route
        ) {
            LibraryScreen(
                navController = navController
            )
        }
        composable(
            Screens.AuthenticationScreen.route
        ) {
            AuthentificationScreen(
                navController = navController
            )
        }
        composable(
            Screens.SignInScreen.route
        ) {
            SignInScreen()
        }
        composable(
            Screens.SignUpScreen.route
        ) {
            SignUpScreen()
        }

        composable(
            Screens.RecentlyDeletedScreen1.route
        ) {

            TrashScreen()

        }
        composable(
            Screens.RecentlyDeletedScreen2.route
        ) {

            TrashScreen2(
                navController = navController
            )

        }

        composable(
            Screens.SettingsScreen.route
        ) {

            SettingsScreen(
                navController = navController
            )

        }
        composable(
            Screens.FeedbackScreen1.route
        ) {
            SendFeedbackScreen(
                navController = navController
            )
        }
        composable(
            Screens.FeedbackScreen2.route
        ) {
            SendFeedbackScreen1(
                navController = navController
            )
        }
        composable(
            route = Screens.SearchScreen.route,
            arguments = listOf(navArgument("searchType") { type = NavType.StringType })
        ) { backStackEntry ->
            val searchType = backStackEntry.arguments?.getString("searchType") ?: "files"
            FileSearchScreen(
                navController = navController,
                searchType = searchType
            )
        }

        composable(
            route = Screens.RecordingScreen.routeWithArgs,
            arguments = listOf(
                navArgument("templateId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val templateId = backStackEntry.arguments?.getInt("templateId") ?: -1
            VoiceRecordingScreen(
                viewModel = viewModel,
                navController = navController,
                templateId = templateId
            )
        }


        composable(
            Screens.MainScreen.route
        ) {
            MainScreen(
                navController = navController,
                audioRecordingViewModel = viewModel,
            )
        }

        composable(
            route = Screens.VoiceNotesScreen.routeWithArgs,
            arguments = listOf(
                navArgument("recordingId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val recordingId = backStackEntry.arguments?.getLong("recordingId") ?: -1L
            VoiceNotesScreen(
                navController = navController,
                viewModel = viewModel,
                recordingId = recordingId
            )
        }

        composable(
            Screens.TemplateListScreen.route
        ) {
            TemplateListScreen(
                navController = navController,
            )
        }


        composable(
            route = Screens.MeetingTemplateScreen.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType  // use String so we can allow "null"
                    nullable = true
                }
            )
        )
        { backStackEntry ->
            val templateIdArg = backStackEntry.arguments?.getString("templateId")
            val templateId: Long? = templateIdArg?.toLongOrNull()

            MeetingTemplateScreen(
                navController = navController,
                modifier = Modifier,
                audioRecordingViewModel = viewModel,
                templateId = templateId
            )
        }

        composable(
            route = Screens.LectureTemplateScreen.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType  // use String so we can allow "null"
                    nullable = true
                }
            )
        )
        { backStackEntry ->
            val templateIdArg = backStackEntry.arguments?.getString("templateId")
            val templateId: Long? = templateIdArg?.toLongOrNull()

            LectureScreen(
                navHostController = navController,
                modifier = Modifier,
                audioRecordingViewModel = viewModel,
                templateId = templateId
            )
        }




        composable(
            route = Screens.NewTaskTemplateScreen.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType  // use String so we can allow "null"
                    nullable = true
                }
            )
        )
        { backStackEntry ->
            val templateIdArg = backStackEntry.arguments?.getString("templateId")
            val templateId: Long? = templateIdArg?.toLongOrNull()

            NewTaskTemplateScreen(
                navHostController = navController,
                modifier = Modifier,
                audioRecordingViewModel = viewModel,
                templateId = templateId
            )
        }
        composable(
            route = Screens.IdeaTemplateScreen.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType  // use String so we can allow "null"
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val templateIdArg = backStackEntry.arguments?.getString("templateId")
            val templateId: Long? = templateIdArg?.toLongOrNull()

            NewIdeaTemplateScreen(
                navHostController = navController,
                modifier = Modifier,
                audioRecordingViewModel = viewModel,
                templateId = templateId
            )
        }
        composable(
            route = Screens.JournalTemplateScreen.route,
            arguments = listOf(
                navArgument("templateId") {
                    type = NavType.StringType  // use String so we can allow "null"
                    nullable = true
                }
            )
        ) { backStackEntry ->
            val templateIdArg = backStackEntry.arguments?.getString("templateId")
            val templateId: Long? = templateIdArg?.toLongOrNull()

            DailyJournalTemplateScreen(
                navHostController = navController,
                modifier = Modifier,
                audioRecordingViewModel = viewModel,
                templateId = templateId
            )
        }



    }


}