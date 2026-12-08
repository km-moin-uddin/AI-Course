package com.aipath.app.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.graphics.TransformOrigin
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
fun AppNavHost(
    startDestination: Route,
    navController: NavHostController = rememberNavController(),
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentTab = backStackEntry?.destination?.toTopTab()

    Box(Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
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
                    onOpenLesson = { lessonId -> navController.navigate(Route.Lesson(lessonId)) },
                    onOpenTrack = { trackId -> navController.navigate(Route.Path(trackId)) },
                    onSeeAll = { navController.navigateToTab(TopTab.Learn) },
                    onOpenSettings = { navController.navigate(Route.Settings) },
                )
            }
            composable<Route.Path> {
                PathScreen(
                    onBack = { navController.popBackStack() },
                    onOpenLesson = { lessonId -> navController.navigate(Route.Lesson(lessonId)) },
                )
            }
            composable<Route.Lesson> { entry ->
                val route = entry.toRoute<Route.Lesson>()
                LessonScreen(
                    onClose = { navController.popBackStack() },
                    onStartQuiz = { locale -> navController.navigate(Route.Quiz(route.lessonId, locale)) },
                    onOpenMentor = { navController.navigate(Route.Mentor) },
                )
            }
            composable<Route.Quiz> { entry ->
                val route = entry.toRoute<Route.Quiz>()
                QuizScreen(
                    onClose = { navController.popBackStack() },
                    onFinished = { result, locale ->
                        navController.navigate(
                            Route.LessonDone(
                                lessonId = route.lessonId,
                                locale = locale,
                                xp = result.xpEarned,
                                correct = result.correct,
                                total = result.total,
                            ),
                        ) {
                            // Back from Done returns to the screen that opened the lesson (Path or Home).
                            popUpTo<Route.Lesson> { inclusive = true }
                        }
                    },
                )
            }
            composable<Route.LessonDone> {
                LessonDoneScreen(
                    onNextLesson = { lessonId ->
                        navController.navigate(Route.Lesson(lessonId)) {
                            popUpTo<Route.LessonDone> { inclusive = true }
                        }
                    },
                    onBackToPath = { navController.popBackStack() },
                    onGoHome = {
                        // Plain pop (no saveState) so the Learn tab does not restore this Done screen.
                        if (!navController.popBackStack<Route.Home>(inclusive = false)) {
                            navController.navigate(Route.Home)
                        }
                    },
                )
            }
            composable<Route.Prompts> { PromptsScreen() }
            composable<Route.Progress> { ProgressScreen() }
            // Grows out of the AI Mentor button (bottom right) and shrinks back into it.
            composable<Route.Mentor>(
                enterTransition = {
                    scaleIn(tween(260), initialScale = 0.85f, transformOrigin = MentorOrigin) + fadeIn(tween(260))
                },
                popExitTransition = {
                    scaleOut(tween(220), targetScale = 0.85f, transformOrigin = MentorOrigin) + fadeOut(tween(220))
                },
            ) { MentorScreen(onBack = { navController.popBackStack() }) }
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
        // Last opened track, else the goal pillar's first track (resolved in PathViewModel).
        TopTab.Learn -> Route.Path()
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

/** Where the AI Mentor FAB sits on screen, as a fraction of the screen size. */
private val MentorOrigin = TransformOrigin(pivotFractionX = 0.9f, pivotFractionY = 0.95f)
