package hr.brushy.app.navigation

import hr.brushy.app.feature.timer.SayOnce
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import hr.brushy.app.core.haptics.HapticPattern
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.audio.UiSound
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import hr.brushy.app.R
import hr.brushy.app.core.time.today
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.components.WeekStrip
import hr.brushy.app.domain.mascot.CosmeticItem
import hr.brushy.app.feature.dashboard.dashboardViewModel
import hr.brushy.app.feature.tutorial.FirstDayGiftScreen
import hr.brushy.app.feature.tutorial.HandoffScreen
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.compose.LifecycleResumeEffect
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
import hr.brushy.app.core.ui.theme.rememberCoinArrival
import hr.brushy.app.domain.mascot.LevelRules
import hr.brushy.app.feature.dashboard.DashboardScreen
import hr.brushy.app.feature.dentist.DentistStoryScreen
import hr.brushy.app.feature.lab.LabResultContent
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
import hr.brushy.app.feature.parent.TermsOfUseScreen
import hr.brushy.app.feature.quiz.QuizEndScreen
import hr.brushy.app.feature.daily.DailyChallengeScreen
import hr.brushy.app.data.repo.QuizRepository
import java.time.LocalDate
import hr.brushy.app.feature.quiz.QuizMapScreen
import hr.brushy.app.feature.quiz.QuizSessionScreen
import hr.brushy.app.feature.shop.ShopScreen
import hr.brushy.app.feature.mojbrushy.DiplomaScreen
import hr.brushy.app.feature.mojbrushy.MojBrushyScreen
import hr.brushy.app.feature.mojbrushy.SavingsLine
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.feature.timer.BedtimeScreen
import hr.brushy.app.domain.reward.RewardEvent
import hr.brushy.app.feature.timer.BrushingEnding
import hr.brushy.app.feature.timer.TimerEndScreen
import hr.brushy.app.feature.timer.TimerScreen
import hr.brushy.app.feature.tutorial.TutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.tutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialOverlay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * The app's navigation graph (PRODUCT_SPEC §1). Feature screens are called with plain callbacks;
 * all routing decisions (bottom nav, reward chain, parent session) live here.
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
    LaunchedEffect(navController, settings?.onboardingDone, settings?.handoffPending, openTimerRequests) {
        if (settings?.onboardingDone == true && settings?.handoffPending == false) {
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

    /** After BRAVO (and the diploma): the golden or level-up celebration, then sleep or Dom. */
    fun continueAfterBravo(golden: Boolean, bedtime: Boolean, calm: Boolean) {
        val level = container.progression.pendingLevelUp.value
        when {
            golden || level != null -> navController.navigateTab(Route.LevelUp(level ?: LevelRules.MAX_LEVEL, golden = golden, bedtime = bedtime, calm = calm))
            bedtime -> navController.navigateTab(Route.Bedtime)
            else -> navController.backTo(Route.Dashboard)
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
                AskParentScreen(onParentHere = { navController.navigate(Route.PinSetup) }, onBack = dropUnlessResumed { navController.popBackStack() })
            }
            composable<Route.PinSetup> { entry ->
                SecureWindow()
                PinSetupScreen(onboardingViewModel(navController, entry), onNext = { navController.navigate(Route.PinConfirm) }, onBack = dropUnlessResumed { navController.popBackStack() })
            }
            composable<Route.PinConfirm> { entry ->
                SecureWindow()
                PinConfirmScreen(onboardingViewModel(navController, entry), onConfirmed = { navController.navigate(Route.AddChild) { popUpTo<Route.PinConfirm> { inclusive = true } } }, onBack = dropUnlessResumed { navController.popBackStack() })
            }
            composable<Route.AddChild> { entry ->
                AddChildScreen(
                    onboardingViewModel(navController, entry),
                    onSaved = { navController.navigate(Route.NotificationPermission) },
                    onOpenConsentDocuments = { navController.navigate(Route.ConsentDocuments) },
                    onBack = dropUnlessResumed { navController.popBackStack() },
                )
            }
            composable<Route.ConsentDocuments> {
                TermsOfUseScreen(onBack = dropUnlessResumed { navController.popBackStack() }, includePrivacyPolicy = true)
            }
            composable<Route.NotificationPermission> { entry ->
                NotificationPermissionScreen(onboardingViewModel(navController, entry), onDone = {
                    scope.launch {
                        container.settingsRepository.setOnboardingDone(handoffPending = true)
                        navController.navigate(Route.Dashboard) { popUpTo(Route.Onboarding) { inclusive = true } }
                    }
                })
            }
        }

        composable<Route.Dashboard> {
            val child by container.profileRepository.profile.collectAsState(initial = null)
            if (settings?.handoffPending == true) {
                child?.let { profile ->
                    HandoffScreen(profile.name) { scope.launch { container.settingsRepository.finishHandoff() } }
                }
                return@composable
            }

            val tutorial = settings?.tutorialDone == false
            var gifts by remember { mutableStateOf<List<CosmeticItem>?>(null) }
            var claiming by remember { mutableStateOf(false) }
            LifecycleResumeEffect(tutorial) {
                val job = scope.launch {
                    gifts = if (tutorial) container.shopRepository.firstDayGiftChoices() else emptyList()
                }
                onPauseOrDispose { job.cancel() }
            }
            if (tutorial && gifts == null) return@composable
            if (tutorial && !gifts.isNullOrEmpty()) {
                val haptics = LocalHaptics.current
                FirstDayGiftScreen(gifts.orEmpty(), claiming) { itemId ->
                    if (!claiming) {
                        claiming = true
                        scope.launch {
                            try {
                                if (container.shopRepository.claimFirstDayGift(itemId)) {
                                    haptics.play(HapticPattern.EQUIP)
                                }
                                gifts = container.shopRepository.firstDayGiftChoices()
                            } finally {
                                claiming = false
                            }
                        }
                    }
                }
                return@composable
            }

            val anchors = remember { TutorialAnchors() }
            val dashboard = dashboardViewModel()
            val state by dashboard.state.collectAsState()
            ChildArea(
                selected = BottomTab.Home,
                navController,
                container,
                timerButtonModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.TIMER_BUTTON),
                quizTabModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.QUIZ_TAB),
                tutorialActive = tutorial,
            ) { onOpenStreak, onOpenShop ->
                DashboardScreen(
                    onOpenShop = onOpenShop,
                    onOpenStreak = onOpenStreak,
                    onOpenParent = { navController.navigate(Route.ParentPinGate) { launchSingleTop = true } },
                    onBrush = { navController.navigate(Route.Timer) { launchSingleTop = true } },
                    anchors = anchors,
                    onOpenDentistStory = { navController.navigate(Route.DentistStory) { launchSingleTop = true } },
                    onOpenBrushy = { navController.navigateTab(Route.MojBrushy) },
                )
            }
            if (tutorial) {
                state.slots?.let { slots ->
                    TutorialOverlay(
                        anchors,
                        onFinish = { scope.launch { container.settingsRepository.setTutorialDone() } },
                        childName = child?.name,
                        canBrushNow = slots.canBrushNow,
                        slot = slots.current,
                        voice = { SayOnce(it) },
                        onFirstAction = {
                            scope.launch {
                                container.settingsRepository.setTutorialDone()
                                navController.navigateTab(if (slots.canBrushNow) Route.Timer else Route.QuizMap)
                            }
                        },
                    )
                }
            }
        }
        composable<Route.DentistStory> { DentistStoryScreen(onClose = dropUnlessResumed { navController.popBackStack() }) }
        composable<Route.StreakExtended> { entry ->
            val route = entry.toRoute<Route.StreakExtended>()
            LaunchedEffect(entry) {
                val ending = BrushingEnding.of(container.clock.now().atZone(container.clock.zone()).toLocalTime())
                navController.navigate(Route.TimerEnd(route.coinsEarned, firstCompletedToday = true, ending = ending, rewardEvent = RewardEvent.STREAK)) {
                    popUpTo<Route.StreakExtended> { inclusive = true }
                }
            }
        }
        composable<Route.Bedtime> { BedtimeScreen() }
        composable<Route.LevelUp> { entry ->
            val route = entry.toRoute<Route.LevelUp>()
            LevelUpScreen(route.level, golden = route.golden, calm = route.calm, onContinue = {
                scope.launch { container.progression.acknowledgeLevelUp() }
                if (route.bedtime) navController.navigateTab(Route.Bedtime)
                else navController.backTo(if (route.toQuizMap) Route.QuizMap else Route.Dashboard)
            })
        }

        composable<Route.Timer> {
            TimerScreen(
                onFinished = { result ->
                    navController.navigate(Route.TimerEnd(
                        result.coinsEarned, result.firstCompletedToday, result.newStreak, result.ending, result.rewardEvent,
                    )) { popUpTo(Route.Timer) { inclusive = true } }
                },
                onAbandoned = { navController.backTo(Route.Dashboard) },
            )
        }
        composable<Route.TimerEnd> { entry ->
            val route = entry.toRoute<Route.TimerEnd>()
            TimerEndScreen(route.coinsEarned, route.newStreak, route.ending, route.firstCompletedToday, route.rewardEvent, onContinue = {
                scope.launch(Dispatchers.Main.immediate) {
                    val current = container.settingsRepository.current()
                    // The parent can switch the sleep screen off; BRAVO still says good night.
                    val calm = route.ending == BrushingEnding.BEDTIME
                    val bedtime = calm && current.bedtimeEnding
                    // The coins land in Dom's Zubići chip with ticks; not at bedtime, which stays quiet.
                    if (!calm) container.arrivingCoins.value = route.coinsEarned
                    val golden = route.firstCompletedToday && container.brushingRepository.streak.first().current == LevelRules.GOLDEN_STREAK
                    val diploma = !current.diplomaSeen && Journey.progress(container.brushingRepository.brushedDays.first()).diplomaEarned
                    if (diploma) {
                        container.settingsRepository.setDiplomaSeen()
                        navController.navigateTab(Route.Diploma(golden, bedtime, calm = calm))
                    } else {
                        continueAfterBravo(golden, bedtime, calm)
                    }
                }
            })
        }
        composable<Route.Diploma> { entry ->
            val route = entry.toRoute<Route.Diploma>()
            DiplomaScreen(replay = route.replay, calm = route.calm, onContinue = {
                if (navController.currentBackStackEntry != entry) return@DiplomaScreen
                if (route.replay) navController.popBackStack() else continueAfterBravo(route.golden, route.bedtime, route.calm)
            })
        }

        composable<Route.Lab> { entry ->
            ChildArea(BottomTab.Lab, navController, container) { onOpenStreak, onOpenShop ->
                LabScreen(
                    header = { ChildTabHeader(container, onOpenStreak, onOpenShop) },
                    onOpenFood = { foodId ->
                        if (navController.currentBackStackEntry == entry) navController.navigate(Route.LabFood(foodId))
                    },
                )
            }
        }
        composable<Route.LabFood> { entry ->
            val food = container.foodRepository.food(entry.toRoute<Route.LabFood>().foodId)
            val onBack: () -> Unit = {
                if (navController.currentBackStackEntry == entry) navController.popBackStack()
            }
            if (food == null) {
                LaunchedEffect(entry) { onBack() }
            } else {
                // The verdict is heard once, as the score lands after the lab scan: a bright chord for
                // tooth-friendly food, a soft "hmm" otherwise.
                var verdictPlayed by rememberSaveable { mutableStateOf(false) }
                val playVerdict = {
                    if (!verdictPlayed) container.uiSounds.play(if (food.isGood) UiSound.LAB_GOOD else UiSound.LAB_BAD)
                    verdictPlayed = true
                }
                ChildArea(
                    BottomTab.Lab, navController, container,
                    // The Lab tab from a food goes back to the list it came from, not a fresh Lab.
                    onReselect = onBack,
                ) { onOpenStreak, onOpenShop ->
                    LabResultContent(food, { ChildTabHeader(container, onOpenStreak, onOpenShop) }, onBack, onVerdict = playVerdict)
                }
            }
        }
        composable<Route.QuizMap> { entry ->
            ChildArea(BottomTab.Quiz, navController, container) { onOpenStreak, onOpenShop ->
                QuizMapScreen(
                    header = { ChildTabHeader(container, onOpenStreak, onOpenShop) },
                    // A double tap must not open two quiz sessions.
                    onStartLevel = { if (navController.currentBackStackEntry == entry) navController.navigate(Route.QuizSession(it)) },
                )
            }
        }
        composable<Route.QuizSession> { entry ->
            val levelId = entry.toRoute<Route.QuizSession>().levelId
            // "Pitanje dana" uses a dated id and plays its own challenge, then ends like a quiz.
            if (levelId.startsWith(QuizRepository.DAILY_PREFIX)) {
                DailyChallengeScreen(
                    day = LocalDate.parse(levelId.removePrefix(QuizRepository.DAILY_PREFIX)),
                    onQuit = { navController.backTo(Route.QuizMap) },
                    onFinished = { correct, total, coins ->
                        navController.navigate(Route.QuizEnd(levelId, correct, total, coins)) { popUpTo(Route.QuizMap) }
                    },
                )
                return@composable
            }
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
        composable<Route.MojBrushy> {
            ChildArea(BottomTab.Brushy, navController, container) { onOpenStreak, onOpenShop ->
                MojBrushyScreen(
                    header = { ChildTabHeader(container, onOpenStreak, onOpenShop) },
                    onOpenShop = onOpenShop,
                    onOpenDiploma = { navController.navigate(Route.Diploma(replay = true)) { launchSingleTop = true } },
                )
            }
        }
        composable<Route.Shop> {
            ChildArea(BottomTab.Brushy, navController, container, inShop = true) { onOpenStreak, onOpenShop ->
                ShopScreen(
                    header = { ChildTabHeader(container, onOpenStreak, onOpenShop) },
                    onOpenWardrobe = { navController.navigateTab(Route.MojBrushy) },
                )
            }
        }

        composable<Route.ParentPinGate> {
            SecureWindow()
            ParentPinGateScreen(
                onUnlocked = { navController.navigate(Route.ParentPanel) { popUpTo(Route.ParentPinGate) { inclusive = true } } },
                onBack = dropUnlessResumed { navController.popBackStack() },
            )
        }
        composable<Route.ParentPanel> { entry ->
            ParentSession(entry, container)
            ParentOnly(container.parentSettings, navController) {
                ParentPanelScreen(
                    onBack = dropUnlessResumed { navController.popBackStack() },
                    onChangePin = { navController.navigate(Route.ChangePin) },
                    onStoredData = { navController.navigate(Route.StoredData) },
                    onTermsOfUse = { navController.navigate(Route.TermsOfUse) },
                    onPrivacyPolicy = { navController.navigate(Route.PrivacyPolicy) },
                    onDataDeleted = {
                        navController.navigate(Route.Onboarding) { popUpTo(navController.graph.id) { inclusive = true } }
                    },
                )
            }
        }
        composable<Route.ChangePin> {
            ParentOnly(container.parentSettings, navController) { ChangePinScreen(onDone = dropUnlessResumed { navController.popBackStack() }) }
        }
        composable<Route.StoredData> {
            ParentOnly(container.parentSettings, navController) { StoredDataScreen(onBack = dropUnlessResumed { navController.popBackStack() }) }
        }
        composable<Route.TermsOfUse> {
            ParentOnly(container.parentSettings, navController) {
                TermsOfUseScreen(onBack = dropUnlessResumed { navController.popBackStack() })
            }
        }
        composable<Route.PrivacyPolicy> { PrivacyPolicyScreen(onBack = dropUnlessResumed { navController.popBackStack() }) }
    }
}

/** Child-area screens with the bottom nav overlaid at the bottom (Dashboard, Lab, Quiz map, Shop). */
@Composable
private fun ChildArea(
    selected: BottomTab,
    navController: NavHostController,
    container: AppContainer,
    timerButtonModifier: Modifier = Modifier,
    quizTabModifier: Modifier = Modifier,
    tutorialActive: Boolean = false,
    inShop: Boolean = false,
    onReselect: () -> Unit = {},
    content: @Composable (onOpenStreak: () -> Unit, onOpenShop: () -> Unit) -> Unit,
) {
    var showStreak by rememberSaveable { mutableStateOf(false) }
    var showSavings by rememberSaveable { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().then(if (tutorialActive) Modifier.clearAndSetSemantics {} else Modifier)) {
        content(
            { showStreak = true },
            { if (inShop) showSavings = true else navController.navigate(Route.Shop) { launchSingleTop = true } },
        )
        BottomNavBar(
            selected = selected,
            onSelect = { tab ->
                if (tab == selected && !inShop) onReselect()
                else when (tab) {
                    BottomTab.Lab -> navController.navigateTab(Route.Lab)
                    BottomTab.Quiz -> navController.navigateTab(Route.QuizMap)
                    BottomTab.Timer -> navController.navigate(Route.Timer) { launchSingleTop = true }
                    BottomTab.Brushy -> navController.navigateTab(Route.MojBrushy)
                    BottomTab.Home -> navController.backTo(Route.Dashboard)
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
            timerButtonModifier = timerButtonModifier,
            quizTabModifier = quizTabModifier,
        )
    }
    if (showStreak) {
        val streak by container.brushingRepository.streak.collectAsStateWithLifecycle(initialValue = null)
        val current = streak?.current ?: 0
        ChildInfoDialog(
            title = pluralStringResource(R.plurals.cd_streak_length, current, current),
            onClose = { showStreak = false },
        ) {
            streak?.let { WeekStrip(it.week, circle = 27.dp, today = container.clock.today().dayOfWeek) }
        }
    }
    if (showSavings) {
        val owned by container.shopRepository.owned.collectAsState(initial = emptySet())
        val balance by container.economyRepository.balance.collectAsState(initial = 0)
        val lowestPrice = container.shopRepository.catalog.filterNot { it.id in owned }.minOfOrNull { it.price }
        val goal by container.settingsRepository.settings.collectAsState(initial = null)
        ChildInfoDialog(stringResource(R.string.shop_savings_title), { showSavings = false }) {
            if (goal?.savingsGoal != null && goal?.savingsGoal !in owned) {
                SavingsLine(onClick = null)
                return@ChildInfoDialog
            }
            Text(
                when {
                    lowestPrice == null -> stringResource(R.string.shop_savings_complete)
                    balance >= lowestPrice -> stringResource(R.string.shop_savings_ready)
                    else -> {
                        val missing = lowestPrice - balance
                        pluralStringResource(R.plurals.dashboard_repair_missing, missing, missing)
                    }
                },
            )
        }
    }
}

@Composable
private fun ChildTabHeader(container: AppContainer, onOpenStreak: () -> Unit, onOpenShop: () -> Unit) {
    val streak by container.brushingRepository.streak.collectAsStateWithLifecycle(initialValue = null)
    val balance by container.economyRepository.balance.collectAsState(initial = 0)
    val (shown, scale) = rememberCoinArrival(balance, container.arrivingCoins)
    DashboardHeader(
        streak?.current ?: 0, shown, onStreakClick = onOpenStreak, onBalanceClick = onOpenShop,
        balanceChipModifier = Modifier.graphicsLayer { scaleX = scale; scaleY = scale },
    )
}

@Composable
private fun ChildInfoDialog(title: String, onClose: () -> Unit, content: @Composable () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = content,
        confirmButton = {
            HapticTextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.child_info_close))
            }
        },
    )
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

/** Lab/Quiz/Shop sit directly above the Dashboard, so system back returns there. */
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
