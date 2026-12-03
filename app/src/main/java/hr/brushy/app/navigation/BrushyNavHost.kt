package hr.brushy.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.toRoute
import hr.brushy.app.AppContainer
import hr.brushy.app.core.ui.components.BottomNavBar
import hr.brushy.app.core.ui.components.BottomTab
import hr.brushy.app.core.ui.theme.BrushyMotion
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.feature.dashboard.DashboardScreen
import hr.brushy.app.feature.dentist.DentistStoryScreen
import hr.brushy.app.feature.lab.LabScreen
import hr.brushy.app.feature.levelup.LevelUpScreen
import hr.brushy.app.feature.onboarding.AddChildScreen
import hr.brushy.app.feature.onboarding.AskParentScreen
import hr.brushy.app.feature.onboarding.NotificationPermissionScreen
import hr.brushy.app.feature.onboarding.PinConfirmScreen
import hr.brushy.app.feature.onboarding.PinSetupScreen
import hr.brushy.app.feature.onboarding.WelcomeScreen
import hr.brushy.app.feature.onboarding.onboardingViewModel
import hr.brushy.app.feature.parent.ChangePinScreen
import hr.brushy.app.feature.parent.ParentPanelScreen
import hr.brushy.app.feature.parent.ParentPinGateScreen
import hr.brushy.app.feature.parent.PrivacyPolicyScreen
import hr.brushy.app.feature.parent.StoredDataScreen
import hr.brushy.app.feature.quiz.QuizEndScreen
import hr.brushy.app.feature.quiz.QuizMapScreen
import hr.brushy.app.feature.quiz.QuizSessionScreen
import hr.brushy.app.feature.shop.ShopScreen
import hr.brushy.app.feature.streak.StreakBrokenScreen
import hr.brushy.app.feature.streak.StreakExtendedScreen
import hr.brushy.app.feature.timer.TimerEndScreen
import hr.brushy.app.feature.timer.TimerScreen
import hr.brushy.app.feature.tutorial.TutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.tutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialOverlay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * The app's navigation graph (PRODUCT_SPEC §1). Feature screens are called with plain callbacks;
 * all routing decisions (bottom nav, X → Dashboard, reward chain, parent session) live here.
 *
 * @param onboardingDone decides the start destination (Welcome vs Dashboard).
 * @param openTimerRequests emits when a reminder notification asks to open the Timer.
 */
@Composable
fun BrushyNavHost(
    container: AppContainer,
    onboardingDone: Boolean,
    openTimerRequests: Flow<Unit> = emptyFlow(),
    navController: NavHostController = rememberNavController(),
) {
    val scope = rememberCoroutineScope()

    val settings by container.settingsRepository.settings.collectAsState(initial = null)
    var shownBreak by remember { mutableStateOf<LocalDate?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    LifecycleResumeEffect(navController, settings?.onboardingDone) {
        val job = lifecycleOwner.lifecycleScope.launch {
            if (settings?.onboardingDone != true) return@launch
            val entry = navController.currentBackStackEntry ?: return@launch
            if (entry.destination.hasRoute<Route.StreakBroken>()) return@launch
            val pending = container.streakRepair.pendingBreak() ?: return@launch
            if (navController.currentBackStackEntry == entry && pending.firstMissedDay != shownBreak) {
                shownBreak = pending.firstMissedDay
                navController.navigate(Route.StreakBroken)
            }
        }
        onPauseOrDispose {
            job.cancel()
            shownBreak = null
        }
    }

    LaunchedEffect(navController, settings?.onboardingDone, openTimerRequests) {
        if (settings?.onboardingDone == true) {
            openTimerRequests.collect {
                if (navController.currentDestination?.hasRoute<Route.Timer>() != true) {
                    navController.navigateTab(Route.Timer)
                }
            }
        }
    }

    /** After a reward screen: LevelUp if a new level is waiting, else back to [home]. */
    fun continueAfterRewards(home: Route) {
        val level = container.progression.pendingLevelUp.value
        if (level != null) {
            navController.navigate(Route.LevelUp(level, toQuizMap = home == Route.QuizMap)) { popUpTo(home) }
        } else {
            navController.backTo(home)
        }
    }

    NavHost(
        navController,
        startDestination = if (onboardingDone) Route.Dashboard else Route.Onboarding,
        enterTransition = { fadeIn(tween(BrushyMotion.ScreenMillis, delayMillis = 40)) + scaleIn(tween(BrushyMotion.ScreenMillis), initialScale = 0.97f) },
        exitTransition = { fadeOut(tween(140)) },
        popEnterTransition = { fadeIn(tween(BrushyMotion.ScreenMillis, delayMillis = 40)) + scaleIn(tween(BrushyMotion.ScreenMillis), initialScale = 0.97f) },
        popExitTransition = { fadeOut(tween(140)) },
    ) {
        navigation<Route.Onboarding>(startDestination = Route.Welcome) {
            composable<Route.Welcome> {
                WelcomeScreen(onParent = { navController.navigate(Route.PinSetup) }, onChild = { navController.navigate(Route.AskParent) })
            }
            composable<Route.AskParent> {
                AskParentScreen(onParentHere = { navController.navigate(Route.PinSetup) }, onBack = navController::popBackStack)
            }
            composable<Route.PinSetup> { entry ->
                SecureWindow()
                PinSetupScreen(onboardingViewModel(navController, entry), onNext = { navController.navigate(Route.PinConfirm) }, onBack = navController::popBackStack)
            }
            composable<Route.PinConfirm> { entry ->
                SecureWindow()
                PinConfirmScreen(onboardingViewModel(navController, entry), onConfirmed = { navController.navigate(Route.AddChild) { popUpTo<Route.PinConfirm> { inclusive = true } } }, onBack = navController::popBackStack)
            }
            composable<Route.AddChild> { entry ->
                AddChildScreen(
                    onboardingViewModel(navController, entry),
                    onSaved = { navController.navigate(Route.NotificationPermission) },
                    onBack = navController::popBackStack,
                )
            }
            composable<Route.NotificationPermission> { entry ->
                NotificationPermissionScreen(onboardingViewModel(navController, entry), onDone = {
                    scope.launch {
                        container.settingsRepository.setOnboardingDone()
                        navController.navigate(Route.Dashboard) { popUpTo(Route.Onboarding) { inclusive = true } }
                    }
                })
            }
        }

        composable<Route.Dashboard> {
            val anchors = remember { TutorialAnchors() }
            ChildArea(
                selected = null,
                navController,
                timerButtonModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.TIMER_BUTTON),
            ) {
                DashboardScreen(
                    onOpenShop = { navController.navigateTab(Route.Shop) },
                    anchors = anchors,
                    onOpenDentistStory = { navController.navigate(Route.DentistStory) },
                )
            }
            if (settings?.tutorialDone == false) {
                TutorialOverlay(anchors, onFinish = { scope.launch { container.settingsRepository.setTutorialDone() } })
            }
        }
        composable<Route.DentistStory> { DentistStoryScreen(onClose = navController::popBackStack) }
        composable<Route.StreakBroken> {
            StreakBrokenScreen(onDone = navController::popBackStack)
        }
        composable<Route.StreakExtended> { entry ->
            StreakExtendedScreen(
                entry.toRoute<Route.StreakExtended>().coinsEarned,
                onContinue = { continueAfterRewards(Route.Dashboard) },
                onGoldenUnlocked = {
                    val level = container.progression.pendingLevelUp.value ?: LevelRules.MAX_LEVEL
                    navController.navigate(Route.LevelUp(level, golden = true)) { popUpTo(Route.Dashboard) }
                },
            )
        }
        composable<Route.LevelUp> { entry ->
            val route = entry.toRoute<Route.LevelUp>()
            LevelUpScreen(route.level, golden = route.golden, onContinue = {
                scope.launch { container.progression.acknowledgeLevelUp() }
                navController.backTo(if (route.toQuizMap) Route.QuizMap else Route.Dashboard)
            })
        }

        composable<Route.Timer> {
            TimerScreen(
                onFinished = { coins, first ->
                    navController.navigate(Route.TimerEnd(coins, first)) { popUpTo(Route.Timer) { inclusive = true } }
                },
                onAbandoned = { navController.backTo(Route.Dashboard) },
            )
        }
        composable<Route.TimerEnd> { entry ->
            val route = entry.toRoute<Route.TimerEnd>()
            TimerEndScreen(route.coinsEarned, onContinue = {
                if (route.firstCompletedToday) {
                    navController.navigate(Route.StreakExtended(route.coinsEarned)) { popUpTo(Route.Dashboard) }
                } else {
                    continueAfterRewards(Route.Dashboard)
                }
            })
        }

        composable<Route.Lab> {
            ChildArea(BottomTab.Lab, navController) { LabScreen(onClose = { navController.backTo(Route.Dashboard) }) }
        }
        composable<Route.QuizMap> {
            ChildArea(BottomTab.Quiz, navController) {
                QuizMapScreen(
                    onClose = { navController.backTo(Route.Dashboard) },
                    onStartLevel = { navController.navigate(Route.QuizSession(it)) },
                    onOpenShop = { navController.navigateTab(Route.Shop) },
                )
            }
        }
        composable<Route.QuizSession> { entry ->
            val levelId = entry.toRoute<Route.QuizSession>().levelId
            QuizSessionScreen(
                levelId = levelId,
                onQuit = { navController.backTo(Route.QuizMap) },
                onFinished = { correct, total, coins ->
                    navController.navigate(Route.QuizEnd(levelId, correct, total, coins)) { popUpTo(Route.QuizMap) }
                },
            )
        }
        composable<Route.QuizEnd> { entry ->
            val r = entry.toRoute<Route.QuizEnd>()
            QuizEndScreen(r.levelId, r.correct, r.total, r.coinsEarned, onContinue = { continueAfterRewards(Route.QuizMap) })
        }
        composable<Route.Shop> {
            ChildArea(BottomTab.Shop, navController) { ShopScreen(onClose = { navController.backTo(Route.Dashboard) }) }
        }

        composable<Route.ParentPinGate> {
            SecureWindow()
            ParentPinGateScreen(
                onUnlocked = { navController.navigate(Route.ParentPanel) { popUpTo(Route.ParentPinGate) { inclusive = true } } },
                onBack = navController::popBackStack,
            )
        }
        composable<Route.ParentPanel> { entry ->
            ParentSession(entry, container)
            ParentOnly(container.parentSettings, navController) {
                ParentPanelScreen(
                    onBack = navController::popBackStack,
                    onChangePin = { navController.navigate(Route.ChangePin) },
                    onStoredData = { navController.navigate(Route.StoredData) },
                    onPrivacyPolicy = { navController.navigate(Route.PrivacyPolicy) },
                    onDataDeleted = {
                        navController.navigate(Route.Onboarding) { popUpTo(navController.graph.id) { inclusive = true } }
                    },
                )
            }
        }
        composable<Route.ChangePin> {
            ParentOnly(container.parentSettings, navController) { ChangePinScreen(onDone = navController::popBackStack) }
        }
        composable<Route.StoredData> {
            ParentOnly(container.parentSettings, navController) { StoredDataScreen(onBack = navController::popBackStack) }
        }
        composable<Route.PrivacyPolicy> { PrivacyPolicyScreen(onBack = navController::popBackStack) }
    }
}

/** Child-area screens with the bottom nav overlaid at the bottom (Dashboard, Lab, Quiz map, Shop). */
@Composable
private fun ChildArea(
    selected: BottomTab?,
    navController: NavHostController,
    timerButtonModifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        content()
        BottomNavBar(
            selected = selected,
            onSelect = { tab ->
                when (tab) {
                    BottomTab.Lab -> navController.navigateTab(Route.Lab)
                    BottomTab.Quiz -> navController.navigateTab(Route.QuizMap)
                    BottomTab.Timer -> navController.navigate(Route.Timer) { launchSingleTop = true }
                    BottomTab.Shop -> navController.navigateTab(Route.Shop)
                    BottomTab.Parent -> navController.navigate(Route.ParentPinGate) { launchSingleTop = true }
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
            timerButtonModifier = timerButtonModifier,
        )
    }
}

/**
 * Parent panel session (thesis 8.2, 8.6): analytics observes events only while the panel's
 * back-stack entry lives; leaving the panel (entry destroyed) ends the PIN session, so the next
 * visit asks for the PIN again. Sub-screens (Change PIN, …) keep the session.
 */
@Composable
private fun ParentSession(entry: NavBackStackEntry, container: AppContainer) {
    DisposableEffect(entry) {
        container.eventBus.subscribe(container.parentAnalytics)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_DESTROY) {
                container.eventBus.unsubscribe(container.parentAnalytics)
                container.parentSettings.endSession()
            }
        }
        // Stays registered while sub-screens cover the panel; both actions are idempotent.
        entry.lifecycle.addObserver(observer)
        onDispose { }
    }
}

/** Lab/Quiz/Shop sit directly above the Dashboard, so X and system back both return there. */
private fun NavHostController.navigateTab(route: Route) = navigate(route) {
    popUpTo(Route.Dashboard)
    launchSingleTop = true
}

/** Pops back to [route] if it is on the stack, otherwise starts fresh at it. */
private fun NavHostController.backTo(route: Route) {
    if (!popBackStack(route, inclusive = false)) {
        navigate(route) { popUpTo(graph.findStartDestination().id) { inclusive = true } }
    }
}
