package hr.brushy.app.feature.dashboard

import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.time.today
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.CheckMark
import hr.brushy.app.core.ui.components.DashboardHeader
import hr.brushy.app.core.ui.components.ProgressRing
import hr.brushy.app.core.ui.components.SpeechBubble
import hr.brushy.app.core.ui.components.WeekStrip
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.tasks.TaskStatus
import hr.brushy.app.domain.tasks.WeeklyTaskState
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.feature.dentist.DentistStoryCard
import hr.brushy.app.feature.tutorial.TutorialAnchor
import hr.brushy.app.feature.tutorial.TutorialAnchors
import hr.brushy.app.feature.tutorial.tutorialAnchor

/**
 * Dashboard (DESIGN_SPEC §3.4). The bottom nav is drawn by the nav host around this screen.
 * [anchors] receives the spotlight bounds for the tutorial overlay.
 */
@Composable
fun DashboardScreen(onOpenShop: () -> Unit, anchors: TutorialAnchors? = null, onOpenDentistStory: () -> Unit = {}) {
    val container = LocalAppContainer.current
    val vm: DashboardViewModel = viewModel(
        factory = container.vmFactory {
            DashboardViewModel(
                brushingRepository.streak,
                economyRepository.balance,
                mascotRepository.look,
                weeklyTaskRepository.state,
                weeklyTaskActivity,
                clock,
            )
        },
    )
    // Re-collect "today"-dependent state on every resume (midnight / new week while backgrounded).
    LifecycleResumeEffect(vm) {
        vm.onResume()
        onPauseOrDispose { vm.onPause() }
    }
    val state by vm.state.collectAsState()
    val today = container.clock.today()
    DashboardContent(state, onOpenShop = onOpenShop, onClaim = vm::claim, anchors = anchors) {
        DentistStoryCard(today, onOpenDentistStory)
    }
}

@Composable
fun DashboardContent(
    state: DashboardUiState,
    onOpenShop: () -> Unit,
    onClaim: (WeeklyTaskType) -> Unit,
    anchors: TutorialAnchors? = null,
    initiallyExpanded: WeeklyTaskType? = null,
    dentistCard: @Composable () -> Unit = {},
) {
    val catalog = rememberAssetCatalog()
    Column(
        Modifier.fillMaxSize().background(BrushyColors.Cyan).statusBarsPadding().background(BrushyColors.DashboardBg).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DashboardHeader(
            streak = state.streak,
            balance = state.balance,
            onBalanceClick = onOpenShop,
            streakChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp),
            balanceChipModifier = Modifier.height(52.dp).widthIn(min = 108.dp).tutorialAnchor(anchors, TutorialAnchor.ZUBICI_CHIP),
            avatarModifier = Modifier.tutorialAnchor(anchors, TutorialAnchor.AVATAR),
            bandHeight = 82.dp,
            avatarSize = 118.dp,
        ) {
            val cd = stringResource(R.string.cd_avatar)
            Image(painterResource(catalog.mascotAvatar(state.avatar)), cd, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        }
        Spacer(Modifier.height(32.dp))
        dentistCard()
        WeekCard(state, Modifier.padding(horizontal = 16.dp).tutorialAnchor(anchors, TutorialAnchor.WEEK_CARD))
        Spacer(Modifier.height(35.dp))
        TasksCard(state, onClaim, initiallyExpanded, Modifier.padding(horizontal = 16.dp).tutorialAnchor(anchors, TutorialAnchor.TASKS_CARD))
        Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun WeekCard(state: DashboardUiState, modifier: Modifier = Modifier) {
    BrushyCard(
        modifier.fillMaxWidth(),
        elevation = 8.dp,
        contentPadding = PaddingValues(start = 9.dp, end = 9.dp, top = 20.dp, bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(R.string.dashboard_week_title), style = BrushyType.Title)
        Spacer(Modifier.height(16.dp))
        WeekStrip(state.week, circle = 40.dp, today = state.today)
    }
}

@Composable
private fun TasksCard(state: DashboardUiState, onClaim: (WeeklyTaskType) -> Unit, initiallyExpanded: WeeklyTaskType?, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(initiallyExpanded) }
    BrushyCard(
        modifier.fillMaxWidth(),
        elevation = 8.dp,
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 19.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 0.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(60.dp).background(BrushyColors.Cyan, CircleShape), contentAlignment = Alignment.Center) {
                BrushyIcon(AssetKeys.CHEST, Modifier.size(44.dp))
            }
            Text(
                stringResource(R.string.dashboard_tasks_title),
                Modifier.weight(1f),
                style = BrushyType.Title,
                textAlign = TextAlign.Center,
            )
            ProgressRing(
                state.ringPercent / 100f,
                Modifier.padding(end = 2.dp),
                size = 54.dp,
                stroke = 6.dp,
                color = BrushyColors.BrushyBlue.copy(alpha = 0.75f),
                track = Color(0xFFEBEAE8),
                label = "${state.ringPercent}%",
            )
        }
        Spacer(Modifier.height(17.dp))
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            state.tasks.forEachIndexed { i, task ->
                TaskRow(i + 1, task, onClick = { expanded = if (expanded == task.type) null else task.type }, onClaim = { onClaim(task.type) })
                if (expanded == task.type) TaskDescription(task)
            }
        }
    }
}

/** In progress: white + shadow, "+40" · completed: green border + "Preuzmi" · claimed: grey + ✓. */
@Composable
private fun TaskRow(number: Int, task: WeeklyTaskState, onClick: () -> Unit, onClaim: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val claimed = task.status == TaskStatus.CLAIMED
    val base = Modifier.fillMaxWidth().heightIn(min = 60.dp)
    val styled = when (task.status) {
        TaskStatus.IN_PROGRESS -> base.shadow(5.dp, shape, ambientColor = Color.Black.copy(alpha = 0.2f), spotColor = Color.Black.copy(alpha = 0.2f)).background(BrushyColors.White, shape)
        TaskStatus.COMPLETED -> base.background(BrushyColors.White, shape).border(1.5.dp, BrushyColors.Green.copy(alpha = 0.55f), shape)
        TaskStatus.CLAIMED -> base.background(Color(0xFFF5F7F9), shape)
    }
    Row(
        styled.clip(shape).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(30.dp)
                .background(if (claimed) BrushyColors.Cyan.copy(alpha = 0.5f) else BrushyColors.Cyan, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), style = BrushyType.Label.copy(fontSize = 15.sp), color = BrushyColors.OnCyan)
        }
        Text(
            stringResource(taskName(task.type)),
            Modifier.weight(1f),
            style = BrushyType.Body.copy(fontSize = 16.sp, fontWeight = FontWeight.ExtraBold),
            color = if (claimed) BrushyColors.Disabled else BrushyColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        when (task.status) {
            TaskStatus.IN_PROGRESS -> Column(Modifier.padding(end = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                BrushyIcon(AssetKeys.ZUBICI, Modifier.size(28.dp).alpha(0.76f))
                Text("+${RewardRules.WEEKLY_TASK}", style = BrushyType.Label.copy(fontSize = 15.sp, lineHeight = 16.sp), color = BrushyColors.RewardText)
            }
            TaskStatus.COMPLETED -> BrushyButton(
                stringResource(R.string.dashboard_claim),
                onClaim,
                variant = ButtonVariant.Green,
                size = ButtonSize.Small,
            )
            TaskStatus.CLAIMED -> CheckMark(Modifier.size(36.dp), BrushyColors.Green, strokeFraction = 0.2f)
        }
    }
}

/** Small bubble with the task's description and progress, under the tapped row. */
@Composable
private fun TaskDescription(task: WeeklyTaskState) {
    SpeechBubble(BubbleTail.TopCenter, Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(stringResource(taskDescription(task.type)), style = BrushyType.Body, textAlign = TextAlign.Center)
            Text(
                stringResource(R.string.dashboard_task_progress, task.progress, task.target),
                style = BrushyType.Label.copy(fontSize = 14.sp),
                color = BrushyColors.BrushyBlue,
            )
        }
    }
}

@StringRes
fun taskName(type: WeeklyTaskType): Int = when (type) {
    WeeklyTaskType.MAJSTOR_KVIZOVA -> R.string.task_majstor_kvizova
    WeeklyTaskType.SVEZNALICA -> R.string.task_sveznalica
    WeeklyTaskType.ISTRAZIVAC -> R.string.task_istrazivac
    WeeklyTaskType.CETKAC -> R.string.task_cetkac
    WeeklyTaskType.RANORANILAC -> R.string.task_ranoranilac
    WeeklyTaskType.NOCNA_STRAZA -> R.string.task_nocna_straza
    WeeklyTaskType.SAVRSEN_DAN -> R.string.task_savrsen_dan
}

@StringRes
fun taskDescription(type: WeeklyTaskType): Int = when (type) {
    WeeklyTaskType.MAJSTOR_KVIZOVA -> R.string.task_majstor_kvizova_desc
    WeeklyTaskType.SVEZNALICA -> R.string.task_sveznalica_desc
    WeeklyTaskType.ISTRAZIVAC -> R.string.task_istrazivac_desc
    WeeklyTaskType.CETKAC -> R.string.task_cetkac_desc
    WeeklyTaskType.RANORANILAC -> R.string.task_ranoranilac_desc
    WeeklyTaskType.NOCNA_STRAZA -> R.string.task_nocna_straza_desc
    WeeklyTaskType.SAVRSEN_DAN -> R.string.task_savrsen_dan_desc
}
