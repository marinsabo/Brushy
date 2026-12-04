package hr.brushy.app.feature.lab

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import hr.brushy.app.BrushyLocale
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.BrushyPill
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.components.SpeechBubble
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.data.content.Fact
import hr.brushy.app.data.content.Food
import hr.brushy.app.data.content.FoodCategory
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.model.ProfileRules
import hr.brushy.app.domain.mascot.MascotMood
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Doctor Brushy pose: holding a test tube (search), thumbs-up (good score) or worried (bad score / unknown food). */
enum class DoctorPose { PLAIN, THUMBS_UP, WORRIED }

private val FoodCategory.label: Int get() = when (this) {
    FoodCategory.FRUIT -> R.string.lab_fruit
    FoodCategory.VEGETABLES -> R.string.lab_vegetables
    FoodCategory.SWEETS -> R.string.lab_sweets
    FoodCategory.DRINKS -> R.string.lab_drinks
    FoodCategory.DAIRY -> R.string.lab_dairy
    FoodCategory.SNACKS -> R.string.lab_snacks
    FoodCategory.MEALS -> R.string.lab_meals
}

private val FoodCategory.icon: String get() = when (this) {
    FoodCategory.FRUIT -> "apple"
    FoodCategory.VEGETABLES -> "u1f955"
    FoodCategory.SWEETS -> "u1f36c"
    FoodCategory.DRINKS -> "juice_glass"
    FoodCategory.DAIRY -> "u1f95b"
    FoodCategory.SNACKS -> "u1f968"
    FoodCategory.MEALS -> "u1f35d"
}

/** Laboratorij browsing and search (PRODUCT_SPEC §8). */
@Composable
fun LabScreen(header: @Composable () -> Unit, onOpenFood: (String) -> Unit) {
    val container = LocalAppContainer.current
    val vm: LabViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                LabViewModel(container.foodRepository, container.eventBus, container.clock, createSavedStateHandle())
            }
        },
    )
    val state by vm.state.collectAsState()
    val searchAllowed by remember(container) {
        container.profileRepository.profile.map { profile ->
            profile?.let { !ProfileRules.isYoung(it.birthYear, container.clock.today()) } == true
        }
    }.collectAsState(initial = null)
    val keyboard = LocalSoftwareKeyboardController.current
    val category = state.category
    // Keep the saved search offset until the age gate is known and the full list can be measured.
    val canRestoreScroll = category != null || searchAllowed != null
    val scroll = remember(category, canRestoreScroll) {
        ScrollState(if (canRestoreScroll) vm.scrollOffset else 0)
    }
    var revealOutcome by remember { mutableStateOf(false) }

    LaunchedEffect(scroll) {
        if (canRestoreScroll) {
            snapshotFlow { scroll.value }.collect { offset ->
                if (vm.state.value.category == category) vm.scrollOffset = offset
            }
        }
    }

    fun openFood(food: Food) {
        revealOutcome = false
        if (canRestoreScroll) vm.scrollOffset = scroll.value
        vm.recordView(food)
        onOpenFood(food.id)
    }

    LabSearchContent(
        state = state,
        header = header,
        onQueryChange = vm::onQueryChange,
        onSearch = {
            keyboard?.hide()
            val food = vm.search()
            if (food != null) openFood(food)
            else revealOutcome = vm.state.value.outcome != LabOutcome.None
        },
        onCategory = {
            keyboard?.hide()
            revealOutcome = false
            vm.browse(it)
        },
        onCloseCategory = {
            vm.closeCategory()
            revealOutcome = state.outcome != LabOutcome.None
        },
        showSearch = searchAllowed == true,
        onChoose = ::openFood,
        onFactTap = vm::nextFact,
        scroll = scroll,
        revealOutcome = revealOutcome,
    )
}

@Composable
private fun Doctor(pose: DoctorPose, modifier: Modifier = Modifier) {
    val art = when (pose) {
        DoctorPose.PLAIN -> "mascot_doctor"
        DoctorPose.THUMBS_UP -> "mascot_doctor_thumbs"
        DoctorPose.WORRIED -> "mascot_doctor_worried"
    }
    MascotRenderer(modifier = modifier, mood = MascotMood.DOCTOR, poseArt = art)
}

/**
 * Stateless search screen (also used by screenshot tests): picture categories → a food grid → result
 * (PRODUCT_SPEC §8). Typed search sits below the categories from age 9.
 */
@Composable
fun LabSearchContent(
    state: LabUiState,
    header: @Composable () -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onCategory: (FoodCategory) -> Unit,
    onChoose: (Food) -> Unit,
    onFactTap: () -> Unit,
    onCloseCategory: () -> Unit = {},
    showSearch: Boolean = true,
    scroll: ScrollState = key(state.category) { rememberScrollState() },
    revealOutcome: Boolean = true,
) {
    LaunchedEffect(revealOutcome, state.outcome, state.category, scroll) {
        if (revealOutcome && state.category == null && state.outcome != LabOutcome.None) {
            val end = snapshotFlow { scroll.maxValue }.first { it != Int.MAX_VALUE }
            scroll.animateScrollTo(end)
        }
    }
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        header()
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            val category = state.category
            if (category != null) {
                BrushyPill(onCloseCategory, Modifier.minimumInteractiveComponentSize(), ButtonVariant.Cyan, ButtonSize.Medium) {
                    Text(stringResource(R.string.lab_back_categories), style = BrushyType.Label, color = BrushyColors.OnCyan)
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(category.label), style = BrushyType.Title)
                Spacer(Modifier.height(12.dp))
                PictureGrid(state.categoryFoods) { food, modifier ->
                    PictureTile(food.name, food.icon, modifier) { onChoose(food) }
                }
            } else {
                PictureGrid(FoodCategory.entries) { item, modifier ->
                    PictureTile(stringResource(item.label), item.icon, modifier) { onCategory(item) }
                }
                if (showSearch) {
                    Spacer(Modifier.height(20.dp))
                    Text(stringResource(R.string.lab_type_food), style = BrushyType.Title, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    FoodField(state.query, onQueryChange, onSearch)
                    Spacer(Modifier.height(12.dp))
                    BrushyPill(onSearch, size = ButtonSize.Medium) {
                        Text(stringResource(R.string.lab_search), style = BrushyType.Label, color = BrushyColors.OnYellow)
                    }
                }
                Spacer(Modifier.height(24.dp))
                when (val outcome = state.outcome) {
                    LabOutcome.None -> state.fact?.let { FactCard(it, onFactTap) }
                    is LabOutcome.Choices -> ChoicesCard(outcome.foods, onChoose)
                    LabOutcome.NotFound -> Column(Modifier.fillMaxWidth()) {
                        Doctor(DoctorPose.WORRIED, Modifier.size(120.dp))
                        SpeechBubble(BubbleTail.TopStart, Modifier.fillMaxWidth()) {
                            Text(stringResource(R.string.lab_not_found), style = BrushyType.Body, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/** Three tiles per row, equal heights; a short last row is centred. */
@Composable
private fun <T> PictureGrid(items: List<T>, tile: @Composable (T, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.chunked(3).forEach { row ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val gap = (3 - row.size) / 2f
                if (gap > 0) Spacer(Modifier.weight(gap))
                row.forEach { tile(it, Modifier.weight(1f).fillMaxHeight()) }
                if (gap > 0) Spacer(Modifier.weight(gap))
            }
        }
    }
}

@Composable
private fun PictureTile(label: String, icon: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .background(BrushyColors.Cyan.copy(alpha = 0.18f), LabCardShape)
            .hapticClickable(role = Role.Button, onClick = onClick)
            .heightIn(min = 84.dp)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        BrushyIcon(icon, Modifier.size(42.dp))
        Text(label, style = BrushyType.Caption, textAlign = TextAlign.Center)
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
                    .heightIn(min = 48.dp)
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
            .hapticClickable(remember { MutableInteractionSource() }, indication = null, role = Role.Button, onClick = onTap)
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
                BrushyPill({ onChoose(food) }, Modifier.minimumInteractiveComponentSize(), variant = ButtonVariant.Cyan, size = ButtonSize.Small) {
                    BrushyIcon(food.icon, Modifier.size(22.dp))
                    FoodName(food.name, BrushyType.Label, maxSize = 14, minSize = 11, color = BrushyColors.OnCyan)
                }
            }
        }
    }
}

@Composable
private fun FoodName(
    name: String,
    style: TextStyle,
    maxSize: Int,
    minSize: Int,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
) {
    val label = name.uppercase(BrushyLocale)
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val width = Constraints(maxWidth = constraints.maxWidth)
        val fittedStyle = (maxSize downTo minSize).asSequence()
            .map { style.copy(fontSize = it.sp, lineHeight = (it + 3).sp) }
            .firstOrNull { !measurer.measure(label, style = it, maxLines = 2, constraints = width).hasVisualOverflow }
            ?: style.copy(fontSize = minSize.sp, lineHeight = (minSize + 3).sp)
        Text(label, style = fittedStyle, color = color, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** Stateless result screen (also used by screenshot tests). */
@Composable
fun LabResultContent(food: Food, header: @Composable () -> Unit, onBack: () -> Unit) {
    val scoreColor = if (food.isGood) BrushyColors.Green else BrushyColors.Red
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        header()
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(53.dp))
            val back = stringResource(R.string.cd_lab_back)
            Row(
                Modifier
                    .padding(horizontal = 18.dp)
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(BrushyColors.White, BrushyShapes.Pill)
                    .border(2.dp, Color(0xFF111111), BrushyShapes.Pill)
                    .hapticClickable(role = Role.Button, onClick = onBack)
                    .semantics { contentDescription = back }
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrushyIcon(AssetKeys.CUTLERY, Modifier.size(28.dp))
                FoodName(food.name, BrushyType.Title, maxSize = 21, minSize = 14, modifier = Modifier.weight(1f))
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
