package com.anoweb.voice2notes.presentation.navigation


/**
 * Author: Mahmood Ahmad
 */


sealed class Screens(
    val route: String
)
{

    object SplashScreen : Screens("splash_screen")
    object WelcomeScreen : Screens("welcome_screen")
    object LibraryScreen : Screens("library_screen")
    object AuthenticationScreen : Screens("authentication_screen")
    object SignInScreen : Screens("sign_in_screen")
    object SignUpScreen : Screens("sign_up_screen")
    object TemplateListScreen : Screens("template_list_screen")
    object TemplateScreen : Screens("template_screen")
    object RecentlyDeletedScreen1 : Screens("recently_deleted_screen_1")
    object RecentlyDeletedScreen2 : Screens("recently_deleted_screen_2")
    object FeedbackScreen1 : Screens("feedback_screen_1")
    object FeedbackScreen2 : Screens("feedback_screen_2")
    object RateUsScreen : Screens("rate_us_screen")
    object PrivacyPolicyScreen : Screens("privacy_policy_screen")
    object SettingsScreen : Screens("settings_screen")
    object SearchScreen {
        const val route = "search_screen/{searchType}"
        fun createRoute(searchType: String) = "search_screen/$searchType"
    }
    object RecordingScreen : Screens("recording_screen") {
        const val routeWithArgs = "recording_screen/{templateId}"
        fun createRoute(templateId: Int?) =
            if (templateId != null) "recording_screen/$templateId" else "recording_screen/-1"
    }



    object MainScreen: Screens("main_screen")
    object VoiceNotesScreen {
        const val route = "voice_notes_screen"
        const val routeWithArgs = "voice_notes_screen/{recordingId}"

        fun createRoute(recordingId: Long) = "voice_notes_screen/$recordingId"
    }


    object MeetingTemplateScreen : Screens("meeting_template_screen/{templateId}") {
        fun createRoute(templateId: Long?): String {
            return if (templateId != null) {
                "meeting_template_screen/$templateId"
            } else {
                "meeting_template_screen/null"
            }
        }
    }

    object LectureTemplateScreen : Screens("lecture_template_screen/{templateId}") {
        fun createRoute(templateId: Long?): String {
            return if (templateId != null) {
                "lecture_template_screen/$templateId"
            } else {
                "lecture_template_screen/null"
            }
        }
    }

    object JournalTemplateScreen : Screens("journal_template_screen/{templateId}") {
        fun createRoute(templateId: Long?): String {
            return if (templateId != null) {
                "journal_template_screen/$templateId"
            } else {
                "journal_template_screen/null"
            }
        }
    }

    object IdeaTemplateScreen : Screens("idea_template_screen/{templateId}") {
        fun createRoute(templateId: Long?): String {
            return if (templateId != null) {
                "idea_template_screen/$templateId"
            } else {
                "idea_template_screen/null"
            }
        }
    }

    object NewTaskTemplateScreen : Screens("new_task_template_screen/{templateId}") {
        fun createRoute(templateId: Long?): String {
            return if (templateId != null) {
                "new_task_template_screen/$templateId"
            } else {
                "new_task_template_screen/null"
            }
        }
    }


}