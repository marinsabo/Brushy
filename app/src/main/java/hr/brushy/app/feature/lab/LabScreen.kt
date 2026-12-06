package hr.brushy.app.feature.lab

import androidx.compose.foundation.ScrollState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.IntOffset
import hr.brushy.app.core.ui.mascot.systemRemovesAnimations
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.FoodSuggestions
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
                LabViewModel(
                    container.foodRepository, container.eventBus, container.clock, createSavedStateHandle(),
                    container.weeklyTaskRepository.recentFoods(RECENT_FOODS),
                )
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

    LaunchedEffect(scroll) {
        if (canRestoreScroll) {
            snapshotFlow { scroll.value }.collect { offset ->
                if (vm.state.value.category == category) vm.scrollOffset = offset
            }
        }
    }

    fun openFood(food: Food) {
        keyboard?.hide()
        if (canRestoreScroll) vm.scrollOffset = scroll.value
        vm.recordView(food)
        onOpenFood(food.id)
    }

    LabSearchContent(
        state = state,
        header = header,
        onQueryChange = vm::onQueryChange,
        onSubmit = {
            keyboard?.hide()
            vm.submit()?.let(::openFood)
        },
        onCategory = {
            keyboard?.hide()
            vm.browse(it)
        },
        onCloseCategory = vm::closeCategory,
        showSearch = searchAllowed == true,
        onChoose = ::openFood,
        onFactTap = vm::nextFact,
        scroll = scroll,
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
 * (PRODUCT_SPEC §8). From age 9 a search field sits on top: before typing it offers recent foods and
 * examples, while typing the categories give way to live picture results.
 */
@Composable
fun LabSearchContent(
    state: LabUiState,
    header: @Composable () -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onCategory: (FoodCategory) -> Unit,
    onChoose: (Food) -> Unit,
    onFactTap: () -> Unit,
    onCloseCategory: () -> Unit = {},
    showSearch: Boolean = true,
    scroll: ScrollState = key(state.category) { rememberScrollState() },
    /** Screenshot tests show the field focused, as after a tap. */
    initiallyFocused: Boolean = false,
) {
    var focused by remember { mutableStateOf(initiallyFocused) }
    Column(Modifier.fillMaxSize().background(BrushyColors.White)) {
        header()
        Column(
            Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(16.dp))
            val category = state.category
            val results = state.results
            if (category != null) {
                BrushyPill(onCloseCategory, Modifier.minimumInteractiveComponentSize(), ButtonVariant.Cyan, ButtonSize.Medium) {
                    Text(stringResource(R.string.lab_back_categories), style = BrushyType.Label, color = BrushyColors.OnCyan)
                }
                Spacer(Modifier.height(12.dp))
                Text(stringResource(category.label), style = BrushyType.Title)
                Spacer(Modifier.height(12.dp))
                PictureGrid(state.categoryFoods) { food, modifier ->
                    PictureTile(AnnotatedString(food.name), food.icon, modifier) { onChoose(food) }
                }
            } else {
                if (showSearch) {
                    SearchField(state.query, onQueryChange, onSubmit, focused, onFocus = { focused = it })
                    Spacer(Modifier.height(16.dp))
                }
                when {
                    showSearch && results != null -> SearchResults(state.query, results, onChoose)
                    else -> {
                        if (showSearch && focused) {
                            StartSearching(state.recent, state.examples, onChoose, onExample = onQueryChange)
                            Spacer(Modifier.height(20.dp))
                        }
                        PictureGrid(FoodCategory.entries) { item, modifier ->
                            PictureTile(AnnotatedString(stringResource(item.label)), item.icon, modifier) { onCategory(item) }
                        }
                        Spacer(Modifier.height(24.dp))
                        state.fact?.let { FactCard(it, onFactTap) }
                    }
                }
            }
            Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

/** Before typing: the foods looked up lately and a few words to try. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartSearching(recent: List<Food>, examples: List<Food>, onChoose: (Food) -> Unit, onExample: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (recent.isNotEmpty()) {
            SectionLabel(stringResource(R.string.lab_recent))
            PictureGrid(recent.take(3)) { food, modifier ->
                PictureTile(AnnotatedString(food.name), food.icon, modifier) { onChoose(food) }
            }
            Spacer(Modifier.height(16.dp))
        }
        SectionLabel(stringResource(R.string.lab_try))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            examples.forEach { food ->
                BrushyPill({ onExample(food.name) }, Modifier.minimumInteractiveComponentSize(), variant = ButtonVariant.Cyan, size = ButtonSize.Small) {
                    BrushyIcon(food.icon, Modifier.size(22.dp))
                    Text(food.name, style = BrushyType.Label, color = BrushyColors.OnCyan)
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, Modifier.fillMaxWidth().padding(bottom = 8.dp), style = BrushyType.Label, color = BrushyColors.TextSecondary)
}

/** While typing: matching foods as pictures with the typed letters bold, nearest spellings, or doctor Brushy. */
@Composable
private fun SearchResults(query: String, results: FoodSuggestions, onChoose: (Food) -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        when {
            results.foods.isEmpty() -> Column(Modifier.fillMaxWidth()) {
                Doctor(DoctorPose.WORRIED, Modifier.size(120.dp))
                SpeechBubble(BubbleTail.TopStart, Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.lab_not_found), style = BrushyType.Body, textAlign = TextAlign.Center)
                }
            }
            else -> {
                if (results.close) SectionLabel(stringResource(R.string.lab_maybe))
                PictureGrid(results.foods) { food, modifier ->
                    val name = if (results.close) AnnotatedString(food.name) else highlighted(food.name, query)
                    PictureTile(name, food.icon, modifier) { onChoose(food) }
                }
            }
        }
    }
}

/** [name] with the typed part in bold, matched without case or diacritics ("cok" in "Čokolada"). */
private fun highlighted(name: String, query: String): AnnotatedString {
    val key = FoodRepository.normalize(name)
    val q = FoodRepository.normalize(query)
    // Croatian letters normalise one to one, so positions carry over; skip the bold if they ever do not.
    val at = key.indexOf(q).takeIf { q.isNotEmpty() && key.length == name.length } ?: -1
    return buildAnnotatedString {
        append(name)
        if (at >= 0) addStyle(SpanStyle(fontWeight = FontWeight.Black, color = BrushyColors.BrushyBlue), at, at + q.length)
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
private fun PictureTile(label: AnnotatedString, icon: String, modifier: Modifier, onClick: () -> Unit) {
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

/** The search field: magnifier, a question as placeholder, a clear button once something is typed. */
@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    focused: Boolean,
    onFocus: (Boolean) -> Unit,
) {
    val description = stringResource(R.string.cd_lab_food_field)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = BrushyType.Label.copy(fontSize = 18.sp, color = BrushyColors.TextPrimary),
        cursorBrush = SolidColor(BrushyColors.BrushyBlue),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        modifier = Modifier.fillMaxWidth().onFocusChanged { onFocus(it.isFocused) }.semantics { contentDescription = description },
        decorationBox = { inner ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .shadow(if (focused) 6.dp else 2.dp, BrushyShapes.Pill, spotColor = BrushyColors.CyanShadow, ambientColor = BrushyColors.CyanShadow)
                    .background(BrushyColors.White, BrushyShapes.Pill)
                    .border(if (focused) 3.dp else 2.dp, if (focused) BrushyColors.BrushyBlue else BrushyColors.Cyan, BrushyShapes.Pill)
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrushyIcon(AssetKeys.MAGNIFIER, Modifier.size(28.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(stringResource(R.string.lab_search_hint), style = BrushyType.Body.copy(fontSize = 17.sp), color = BrushyColors.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    inner()
                }
                if (query.isNotEmpty()) {
                    val clear = stringResource(R.string.cd_lab_clear)
                    Box(
                        Modifier.size(48.dp).hapticClickable(role = Role.Button, onClick = { onQueryChange("") }).semantics { contentDescription = clear },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.size(28.dp).background(BrushyColors.DayEmpty, CircleShape), contentAlignment = Alignment.Center) {
                            BrushyIcon(AssetKeys.CLOSE, Modifier.size(14.dp), tint = BrushyColors.Icon)
                        }
                    }
                } else {
                    Spacer(Modifier.width(10.dp))
                }
            }
        },
    )
}

/** Recent foods offered before typing. */
private const val RECENT_FOODS = 3

private val LabCardShape = RoundedCornerShape(20.dp)

private fun Modifier.labCard() = this
    .fillMaxWidth()
    .shadow(10.dp, LabCardShape, ambientColor = Color.Black.copy(alpha = 0.18f), spotColor = Color.Black.copy(alpha = 0.18f))
    .background(BrushyColors.White, LabCardShape)

/** How long the lab scan runs before the score lands. */
private const val ScanMillis = 1_400L

/** The food under doctor Brushy's magnifier, which circles over it, with "Analiziram…" below. */
@Composable
private fun Scanning(icon: String) {
    val turn by rememberInfiniteTransition(label = "scan").animateFloat(
        0f, 2f * PI.toFloat(), infiniteRepeatable(tween(900, easing = LinearEasing)), label = "scanTurn",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(44.dp)) {
            BrushyIcon(icon, Modifier.size(36.dp).align(Alignment.Center))
            BrushyIcon(
                AssetKeys.MAGNIFIER,
                Modifier.size(26.dp).align(Alignment.Center).offset { IntOffset((cos(turn) * 10.dp.toPx()).roundToInt(), (sin(turn) * 8.dp.toPx()).roundToInt()) },
            )
        }
        Text(stringResource(R.string.lab_scanning), style = BrushyType.Caption, color = BrushyColors.TextSecondary)
    }
}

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

/**
 * Stateless result screen (also used by screenshot tests). It opens with a short lab scan: doctor
 * Brushy's magnifier circles the food, then the score pops in and [onVerdict] fires (the result
 * sound), and the comment and properties fade in. A tap skips the scan; without animations there is none.
 */
@Composable
fun LabResultContent(
    food: Food,
    header: @Composable () -> Unit,
    onBack: () -> Unit,
    animate: Boolean = !systemRemovesAnimations(),
    onVerdict: () -> Unit = {},
) {
    val scoreColor = if (food.isGood) BrushyColors.Green else BrushyColors.Red
    var scanned by rememberSaveable(food.id) { mutableStateOf(!animate) }
    LaunchedEffect(food.id, scanned) {
        if (!scanned) {
            delay(ScanMillis)
            scanned = true
        } else {
            onVerdict()
        }
    }
    val reveal by animateFloatAsState(if (scanned) 1f else 0f, if (animate) tween(450, delayMillis = 150) else snap(), label = "reveal")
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
                Doctor(
                    when {
                        !scanned -> DoctorPose.PLAIN
                        food.isGood -> DoctorPose.THUMBS_UP
                        else -> DoctorPose.WORRIED
                    },
                    Modifier.width(180.dp).height(180.dp),
                )
                Spacer(Modifier.width(12.dp))
                val borderColor by animateColorAsState(if (scanned) scoreColor else BrushyColors.Cyan, label = "scoreBorder")
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 156.dp)
                        .background(BrushyColors.White, LabCardShape)
                        .border(2.dp, borderColor, LabCardShape)
                        .hapticClickable(remember { MutableInteractionSource() }, indication = null, enabled = !scanned, onClick = { scanned = true }),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        stringResource(R.string.lab_zubi_score),
                        Modifier.padding(horizontal = 8.dp),
                        style = BrushyType.Title.copy(fontSize = 18.sp, lineHeight = 23.sp),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.height(64.dp), contentAlignment = Alignment.Center) {
                        if (scanned) {
                            val pop = remember { Animatable(if (animate) 0.4f else 1f) }
                            LaunchedEffect(Unit) { pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow)) }
                            Text(
                                stringResource(R.string.lab_score_value, food.score),
                                Modifier.scale(pop.value),
                                style = BrushyType.Numeric.copy(fontSize = 37.sp, lineHeight = 40.sp),
                                color = scoreColor,
                            )
                        } else {
                            Scanning(food.icon)
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            SpeechBubble(BubbleTail.TopStart, Modifier.fillMaxWidth().padding(horizontal = 17.dp).alpha(reveal)) {
                Text(food.comment, style = BrushyType.Body, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.width(300.dp).alpha(reveal), verticalArrangement = Arrangement.spacedBy(17.dp)) {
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
