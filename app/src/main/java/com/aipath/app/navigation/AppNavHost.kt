package com.aipath.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.aipath.app.feature.done.LessonDoneScreen
import com.aipath.app.feature.home.HomeScreen
import com.aipath.app.feature.lesson.LessonScreen
import com.aipath.app.feature.mentor.MentorScreen
import com.aipath.app.feature.onboarding.GoalScreen
import com.aipath.app.feature.onboarding.InterestsScreen
import com.aipath.app.feature.onboarding.WelcomeScreen
import com.aipath.app.feature.path.PathScreen
import com.aipath.app.feature.premium.PremiumScreen
import com.aipath.app.feature.progress.ProgressScreen
import com.aipath.app.feature.prompts.PromptsScreen
import com.aipath.app.feature.quiz.QuizScreen
import com.aipath.app.feature.settings.SettingsScreen
import com.aipath.app.ui.components.FloatingNavBar
import com.aipath.app.ui.components.TopTab
import com.aipath.app.ui.theme.AppTheme

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.toTopTab()

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            // M3 switches this to Home once onboarding is saved in DataStore.
            startDestination = Route.Welcome,
            enterTransition = { fadeIn(tween(250)) },
            exitTransition = { fadeOut(tween(250)) },
        ) {
            composable<Route.Welcome> {
                WelcomeScreen(onStart = { navController.navigate(Route.Goal) })
            }
            composable<Route.Goal> {
                GoalScreen(
                    onBack = { navController.popBackStack() },
                    onContinue = { navController.navigate(Route.Interests) },
                )
            }
            composable<Route.Interests> {
                InterestsScreen(
                    onBack = { navController.popBackStack() },
                    onFinish = {
                        navController.navigate(Route.Home) {
                            popUpTo<Route.Welcome> { inclusive = true }
                        }
                    },
                )
            }
            composable<Route.Home> {
                HomeScreen(
                    onContinueLesson = { navController.navigate(Route.Lesson(DemoIds.FIRST_LESSON)) },
                    onOpenSettings = { navController.navigate(Route.Settings) },
                )
            }
            composable<Route.Path> { entry ->
                val route = entry.toRoute<Route.Path>()
                PathScreen(
                    trackId = route.trackId,
                    onOpenLesson = { lessonId -> navController.navigate(Route.Lesson(lessonId)) },
                )
            }
            composable<Route.Lesson> { entry ->
                val route = entry.toRoute<Route.Lesson>()
                LessonScreen(
                    lessonId = route.lessonId,
                    onClose = { navController.popBackStack() },
                    onStartQuiz = { navController.navigate(Route.Quiz(route.lessonId)) },
                )
            }
            composable<Route.Quiz> { entry ->
                val route = entry.toRoute<Route.Quiz>()
                QuizScreen(
                    lessonId = route.lessonId,
                    onClose = { navController.popBackStack() },
                    onFinish = {
                        navController.navigate(Route.LessonDone(route.lessonId)) {
                            popUpTo<Route.Lesson> { inclusive = true }
                        }
                    },
                )
            }
            composable<Route.LessonDone> { entry ->
                val route = entry.toRoute<Route.LessonDone>()
                LessonDoneScreen(
                    lessonId = route.lessonId,
                    onGoHome = { navController.navigateToTab(TopTab.Home) },
                )
            }
            composable<Route.Prompts> { PromptsScreen() }
            composable<Route.Progress> { ProgressScreen() }
            composable<Route.Mentor> { MentorScreen(onBack = { navController.popBackStack() }) }
            composable<Route.Premium> { PremiumScreen(onBack = { navController.popBackStack() }) }
            composable<Route.Settings> {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPremium = { navController.navigate(Route.Premium) },
                )
            }
        }

        if (currentTab != null) {
            FloatingNavBar(
                selected = currentTab,
                onSelect = { tab -> navController.navigateToTab(tab) },
                onMentorClick = { navController.navigate(Route.Mentor) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = AppTheme.spacing.screenPaddingTight,
                        end = AppTheme.spacing.screenPaddingTight,
                        bottom = AppTheme.spacing.screenPaddingTight,
                    ),
            )
        }
    }
}

private fun NavDestination.toTopTab(): TopTab? = when {
    hasRoute<Route.Home>() -> TopTab.Home
    hasRoute<Route.Path>() -> TopTab.Learn
    hasRoute<Route.Prompts>() -> TopTab.Prompts
    hasRoute<Route.Progress>() -> TopTab.Progress
    else -> null
}

private fun NavHostController.navigateToTab(tab: TopTab) {
    val route: Route = when (tab) {
        TopTab.Home -> Route.Home
        // M4: open the last track the user opened (BUILD_SPEC.md 8.5).
        TopTab.Learn -> Route.Path(DemoIds.FIRST_TRACK)
        TopTab.Prompts -> Route.Prompts
        TopTab.Progress -> Route.Progress
    }
    navigate(route) {
        // Home is the root of the tab stack once onboarding is done.
        popUpTo<Route.Home> { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
