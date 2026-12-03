package hr.brushy.app.feature.lab

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.first
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.BrushyLocale
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.ChildTopBar
import hr.brushy.app.core.ui.components.SpeechBubble
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.data.content.Fact
import hr.brushy.app.data.content.Food

/** Doctor Brushy pose: holding a test tube (search), thumbs-up (good score) or worried (bad score / unknown food). */
enum class DoctorPose { PLAIN, THUMBS_UP, WORRIED }

/** One BRZA PRETRAGA pill (PRODUCT_SPEC §8: Čokolada, Jabuka, Sok). */
private data class QuickSearch(val label: Int, val query: String, val icon: String)

private val QuickSearches = listOf(
    QuickSearch(R.string.lab_quick_chocolate, "Čokolada", "chocolate"),
    QuickSearch(R.string.lab_quick_apple, "Jabuka", "apple"),
    QuickSearch(R.string.lab_quick_juice, "Sok", "orange_juice"),
)

/**
 * Laboratorij search + result (DESIGN_SPEC §3.10–3.11). The bottom nav is drawn by the nav host;
 * every food shown is published as `FoodViewed` by [LabViewModel].
 */
@Composable
fun LabScreen(onClose: () -> Unit, onOpenShop: (() -> Unit)? = null) {
    val container = LocalAppContainer.current
    val vm: LabViewModel = viewModel(factory = container.vmFactory { LabViewModel(foodRepository, eventBus, clock) })
    val state by vm.state.collectAsState()
    val balance by container.economyRepository.balance.collectAsState(initial = 0)
    val keyboard = LocalSoftwareKeyboardController.current

    val food = state.result
    if (food != null) {
        LabResultContent(food, balance, onClose, onBackToSearch = vm::backToSearch, onOpenShop = onOpenShop)
    } else {
        LabSearchContent(
            state = state,
            balance = balance,
            onClose = onClose,
            onQueryChange = vm::onQueryChange,
            onSearch = { keyboard?.hide(); vm.search() },
            onQuickSearch = { keyboard?.hide(); vm.quickSearch(it) },
            onChoose = vm::choose,
            onFactTap = vm::nextFact,
            onOpenShop = onOpenShop,
        )
    }
}

@Composable
private fun Doctor(pose: DoctorPose, modifier: Modifier = Modifier) {
    val catalog = rememberAssetCatalog()
    val art = when (pose) {
        DoctorPose.PLAIN -> catalog.mascot(hr.brushy.app.domain.mascot.MascotMood.DOCTOR)
        DoctorPose.THUMBS_UP -> catalog.mascotDoctor(thumbsUp = true)
        DoctorPose.WORRIED -> catalog.mascotDoctorWorried()
    }
    Image(painterResource(art), contentDescription = null, modifier = modifier, contentScale = ContentScale.Fit)
}

/** Stateless search screen (also used by screenshot tests). */
@Composable
fun LabSearchContent(
    state: LabUiState,
    balance: Int,
    onClose: () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onQuickSearch: (String) -> Unit,
    onChoose: (Food) -> Unit,
    onFactTap: () -> Unit,
    onOpenShop: (() -> Unit)? = null,
) {
    val scroll = rememberScrollState()
    LaunchedEffect(state.outcome) {
        if (state.outcome != LabOutcome.None) {
            val end = snapshotFlow { scroll.maxValue }.first { it != Int.MAX_VALUE }
            scroll.animateScrollTo(end)
        }
    }
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        ChildTopBar(balance, onClose, onBalanceClick = onOpenShop)
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(42.dp))
            Row(Modifier.fillMaxWidth()) {
                Doctor(
                    if (state.outcome == LabOutcome.NotFound) DoctorPose.WORRIED else DoctorPose.PLAIN,
                    Modifier.fillMaxWidth(0.48f).height(206.dp),
                )
                Column(Modifier.weight(1f).padding(start = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.lab_quick_search), style = BrushyType.Title.copy(fontSize = 19.sp, lineHeight = 23.sp), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    QuickSearches.forEach { q ->
                        BrushyPill({ onQuickSearch(q.query) }, Modifier.fillMaxWidth().padding(bottom = 12.dp), ButtonVariant.Cyan, ButtonSize.Small) {
                            BrushyIcon(q.icon, Modifier.size(24.dp))
                            Text(
                                stringResource(q.label),
                                style = BrushyType.Label.copy(fontSize = 15.sp, lineHeight = 18.sp),
                                color = BrushyColors.OnCyan,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.lab_type_food), style = BrushyType.Title.copy(fontSize = 23.sp), textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            FoodField(state.query, onQueryChange, onSearch)
            Spacer(Modifier.height(22.dp))
            BrushyPill(onSearch, Modifier.width(250.dp), size = ButtonSize.Medium) {
                Text(stringResource(R.string.lab_search), style = BrushyType.Label.copy(fontSize = 22.sp, lineHeight = 26.sp), color = BrushyColors.OnYellow)
            }
            Spacer(Modifier.height(40.dp))
            when (val outcome = state.outcome) {
                LabOutcome.None -> state.fact?.let { FactCard(it, onFactTap) }
                is LabOutcome.Choices -> ChoicesCard(outcome.foods, onChoose)
                LabOutcome.NotFound -> SpeechBubble(BubbleTail.TopStart, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.lab_not_found), style = BrushyType.Body.copy(fontSize = 17.sp, lineHeight = 24.sp), textAlign = TextAlign.Center)
                }
            }
            Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@Composable
private fun FoodField(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    val description = stringResource(R.string.cd_lab_food_field)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = BrushyType.Label.copy(fontSize = 18.sp),
        cursorBrush = SolidColor(BrushyColors.TextPrimary),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSearch() }),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = description },
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .background(BrushyColors.White, BrushyShapes.Pill)
                    .border(2.dp, Color(0xFF111111), BrushyShapes.Pill)
                    .padding(start = 18.dp, end = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrushyIcon(AssetKeys.CUTLERY, Modifier.size(30.dp))
                Spacer(Modifier.width(12.dp))
                Box(Modifier.weight(1f)) { inner() }
            }
        },
    )
}

private val LabCardShape = RoundedCornerShape(20.dp)

private fun Modifier.labCard() = this
    .fillMaxWidth()
    .shadow(10.dp, LabCardShape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
    .background(BrushyColors.White, LabCardShape)

/** Tap for another fact. */
@Composable
private fun FactCard(fact: Fact, onTap: () -> Unit) {
    Column(
        Modifier
            .labCard()
            .clickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onTap)
            .heightIn(min = 156.dp)
            .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 20.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            BrushyIcon(AssetKeys.BULB, Modifier.size(28.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.lab_did_you_know), style = BrushyType.Title.copy(fontSize = 18.sp, lineHeight = 23.sp), color = Color(0xFF555555))
        }
        Spacer(Modifier.height(14.dp))
        Text(fact.text, style = BrushyType.Body.copy(fontSize = 16.sp, lineHeight = 23.sp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoicesCard(foods: List<Food>, onChoose: (Food) -> Unit) {
    Column(Modifier.labCard().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(R.string.lab_choose), style = BrushyType.Title.copy(fontSize = 18.sp))
        Spacer(Modifier.height(14.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            foods.forEach { food ->
                BrushyPill({ onChoose(food) }, variant = ButtonVariant.Cyan, size = ButtonSize.Small) {
                    BrushyIcon(food.icon, Modifier.size(22.dp))
                    Text(food.name.uppercase(BrushyLocale), style = BrushyType.Label.copy(fontSize = 14.sp, lineHeight = 17.sp), color = BrushyColors.OnCyan, maxLines = 1)
                }
            }
        }
    }
}

/** Stateless result screen (also used by screenshot tests). */
@Composable
fun LabResultContent(food: Food, balance: Int, onClose: () -> Unit, onBackToSearch: () -> Unit, onOpenShop: (() -> Unit)? = null) {
    val scoreColor = if (food.isGood) BrushyColors.Green else BrushyColors.Red
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        ChildTopBar(balance, onClose, onBalanceClick = onOpenShop)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(53.dp))
            val back = stringResource(R.string.cd_lab_back_to_search)
            Row(
                Modifier
                    .padding(horizontal = 18.dp)
                    .fillMaxWidth()
                    .height(41.dp)
                    .background(BrushyColors.White, BrushyShapes.Pill)
                    .border(2.dp, Color(0xFF111111), BrushyShapes.Pill)
                    .clickable(role = Role.Button, onClick = onBackToSearch)
                    .semantics { contentDescription = back }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrushyIcon(AssetKeys.CUTLERY, Modifier.size(28.dp))
                Text(food.name.uppercase(BrushyLocale), style = BrushyType.Title.copy(fontSize = 21.sp), textAlign = TextAlign.Center, modifier = Modifier.weight(1f), maxLines = 1)
                Spacer(Modifier.width(28.dp))
            }
            Spacer(Modifier.height(45.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Doctor(if (food.isGood) DoctorPose.THUMBS_UP else DoctorPose.WORRIED, Modifier.width(180.dp).height(180.dp))
                Spacer(Modifier.width(12.dp))
                Column(
                    Modifier.weight(1f).heightIn(min = 156.dp).background(BrushyColors.White, LabCardShape).border(2.dp, scoreColor, LabCardShape),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        stringResource(R.string.lab_zubi_score),
                        Modifier.padding(horizontal = 8.dp),
                        style = BrushyType.Title.copy(fontSize = 18.sp, lineHeight = 23.sp),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(stringResource(R.string.lab_score_value, food.score), style = BrushyType.Numeric.copy(fontSize = 37.sp, lineHeight = 40.sp), color = scoreColor)
                }
            }
            Spacer(Modifier.height(20.dp))
            SpeechBubble(BubbleTail.TopStart, Modifier.fillMaxWidth().padding(horizontal = 17.dp)) {
                Text(food.comment, style = BrushyType.Body, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.width(300.dp), verticalArrangement = Arrangement.spacedBy(17.dp)) {
                food.properties.forEach { p ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .background(BrushyColors.White, BrushyShapes.Pill)
                            .border(1.5.dp, if (p.good) BrushyColors.Green else BrushyColors.Red, BrushyShapes.Pill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(p.text.uppercase(BrushyLocale), style = BrushyType.Label.copy(fontSize = 18.sp), textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
        }
    }
}
