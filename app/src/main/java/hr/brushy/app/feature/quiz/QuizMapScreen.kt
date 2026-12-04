package hr.brushy.app.feature.quiz

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import hr.brushy.app.core.haptics.hapticClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.components.ButtonSize
import androidx.compose.foundation.layout.PaddingValues
import hr.brushy.app.core.time.today
import hr.brushy.app.data.repo.QuizRepository
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.core.assets.AssetKeys
import hr.brushy.app.core.ui.components.BubbleShape
import hr.brushy.app.core.ui.components.BubbleTail
import hr.brushy.app.core.ui.components.Brushy3DSurface
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.TailEdge
import hr.brushy.app.core.ui.components.bottomBarContentPadding
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.mascot.MascotRenderer
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.mascot.MascotMood
import hr.brushy.app.domain.quiz.ChapterNode
import hr.brushy.app.domain.quiz.LevelNode
import hr.brushy.app.domain.quiz.QuizTree

enum class NodeState { DONE, CURRENT, LOCKED }

/** The chapter shown by default: the one holding the next level to play (or the last one when all are done). */
fun QuizTree.defaultChapter(): ChapterNode? =
    currentLevel?.let { cur -> chapters.firstOrNull { c -> c.levels.any { it.id == cur.id } } } ?: chapters.lastOrNull()

fun QuizTree.nodeState(level: LevelNode): NodeState = when {
    level.completed -> NodeState.DONE
    isUnlocked(level.id) -> NodeState.CURRENT
    else -> NodeState.LOCKED
}

/** Quiz map + level preview (DESIGN_SPEC §3.12–3.13). Data: `quizRepository.tree`. */
@Composable
fun QuizMapScreen(header: @Composable () -> Unit, onStartLevel: (levelId: String) -> Unit) {
    val container = LocalAppContainer.current
    val tree by container.quizRepository.tree.collectAsState(initial = null)
    var chapterId by rememberSaveable { mutableStateOf<String?>(null) }
    var previewId by rememberSaveable { mutableStateOf<String?>(null) }
    var picker by rememberSaveable { mutableStateOf(false) }
    val t = tree
    if (t == null) {
        Column(Modifier.fillMaxSize().background(BrushyColors.White)) { header() }
        return
    }
    val chapter = t.chapters.firstOrNull { it.id == chapterId && t.isUnlocked(it) } ?: t.defaultChapter()
    QuizMapContent(
        tree = t,
        chapter = chapter,
        previewLevelId = previewId,
        pickerOpen = picker,
        header = header,
        daily = {
            val day = container.clock.today()
            val playedFlow = remember(day) { container.quizRepository.dailyPlayed(day) }
            val played by playedFlow.collectAsState(initial = null)
            DailyQuestionCard(
                unlocked = t.levels.any { it.completed },
                played = played,
                onStart = { onStartLevel(QuizRepository.dailyId(day)) },
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 12.dp),
            )
        },
        onNodeClick = { previewId = if (previewId == it) null else it },
        onDismissPreview = { previewId = null },
        onStart = { previewId = null; onStartLevel(it) },
        onOpenPicker = { picker = true },
        onPickChapter = { chapterId = it; previewId = null; picker = false },
        onDismissPicker = { picker = false },
    )
}

private val NodeFace = 94.dp
private val NodeEdge = 7.dp
private val NodeStep = 134.dp
private val FirstNodeTop = 38.dp
/** Zig-zag x centres as a share of the width (Quiz.webp: 170, 52, 186, 340 dp of 390). */
private val NodeX = listOf(0.436f, 0.135f, 0.477f, 0.872f)
private val PopoverWidth = 234.dp

/** Stateless map UI (also used by screenshot tests). */
/** "Pitanje dana" (PRODUCT_SPEC §7): 3 questions from solved levels, once a day. [played] is null while loading. */
@Composable
fun DailyQuestionCard(unlocked: Boolean, played: Boolean?, onStart: () -> Unit, modifier: Modifier = Modifier) {
    BrushyCard(modifier.fillMaxWidth(), elevation = 4.dp, contentPadding = PaddingValues(12.dp)) {
        Text(stringResource(R.string.quiz_daily_title), style = BrushyType.Title)
        Text(
            stringResource(
                when {
                    !unlocked -> R.string.quiz_daily_locked
                    played == true -> R.string.quiz_daily_done
                    else -> R.string.quiz_daily_text
                },
                RewardRules.DAILY_QUESTION,
            ),
            style = BrushyType.Body,
        )
        if (unlocked && played == false) {
            BrushyButton(
                stringResource(R.string.quiz_daily_start), onStart,
                Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp), size = ButtonSize.Medium,
            )
        }
    }
}

@Composable
fun QuizMapContent(
    tree: QuizTree,
    chapter: ChapterNode?,
    previewLevelId: String?,
    pickerOpen: Boolean,
    header: @Composable () -> Unit,
    onNodeClick: (String) -> Unit,
    onDismissPreview: () -> Unit,
    onStart: (String) -> Unit,
    onOpenPicker: () -> Unit,
    onPickChapter: (String) -> Unit,
    onDismissPicker: () -> Unit,
    daily: @Composable () -> Unit = {},
) {
    Box(Modifier.fillMaxSize().background(BrushyColors.White)) {
        Column(Modifier.fillMaxSize()) {
            header()
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.radialGradient(listOf(Color(0xFFFFF4D6), Color(0x00FFFFFF)), center = Offset(560f, 820f), radius = 900f)),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Spacer(Modifier.height(18.dp))
                    daily()
                    if (chapter != null) {
                        ChapterCard(tree.chapters.indexOf(chapter) + 1, chapter, onOpenPicker, Modifier.padding(horizontal = 16.dp))
                        LevelPath(tree, chapter, previewLevelId, onNodeClick, onDismissPreview, onStart)
                    }
                    Spacer(Modifier.height(bottomBarContentPadding + 24.dp))
                }
            }
        }
        if (pickerOpen) ChapterPicker(tree, chapter?.id, onPickChapter, onDismissPicker)
    }
}

@Composable
private fun ChapterCard(number: Int, chapter: ChapterNode, onClick: () -> Unit, modifier: Modifier = Modifier, locked: Boolean = false) {
    val shape = RoundedCornerShape(28.dp)
    Brushy3DSurface(
        onClick = onClick,
        face = if (locked) BrushyColors.DisabledFace else BrushyColors.BrushyBlue,
        edgeColor = if (locked) BrushyColors.DisabledShadow else BrushyColors.BrushyBlueShadow,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        minHeight = 72.dp,
        enabled = !locked,
    ) {
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).heightIn(min = 72.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = 30.dp, end = 8.dp)) {
                Text(stringResource(R.string.quiz_chapter_number, number), style = BrushyType.Label.copy(fontSize = 15.sp, lineHeight = 19.sp), color = if (locked) BrushyColors.White else Color(0xFFC6DCF6))
                Text(chapter.title, style = BrushyType.Title.copy(fontSize = 20.sp, lineHeight = 26.sp), color = BrushyColors.White)
            }
            Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF1F5AA6)))
            Box(Modifier.width(74.dp), contentAlignment = Alignment.Center) {
                if (locked) {
                    BrushyIcon(AssetKeys.NAV_PARENT, Modifier.size(40.dp), stringResource(R.string.cd_quiz_chapter_locked))
                } else {
                    BrushyIcon(chapter.icon, Modifier.size(48.dp))
                }
            }
        }
    }
}

@Composable
private fun LevelPath(
    tree: QuizTree,
    chapter: ChapterNode,
    previewLevelId: String?,
    onNodeClick: (String) -> Unit,
    onDismissPreview: () -> Unit,
    onStart: (String) -> Unit,
) {
    val levels = chapter.levels
    val height = FirstNodeTop + NodeStep * (levels.size - 1).coerceAtLeast(0) + NodeFace + NodeEdge + 110.dp
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .hapticClickable(remember { MutableInteractionSource() }, indication = null, enabled = previewLevelId != null, onClick = onDismissPreview),
    ) {
        val width = maxWidth
        fun centerX(i: Int): Dp = width * NodeX[i % NodeX.size]
        fun centerY(i: Int): Dp = FirstNodeTop + NodeStep * i + NodeFace / 2

        // The bare pose peeks in from the right edge. Fit an outfit within the visible area.
        val hasOutfit = LocalMascotLook.current?.loadout?.equipped?.isNotEmpty() == true
        MascotRenderer(
            modifier = Modifier.offset(x = width - 153.dp, y = 54.dp)
                .size(width = if (hasOutfit) 153.dp else 264.dp, height = 304.dp),
            mood = MascotMood.HAPPY,
        )
        Canvas(Modifier.fillMaxSize()) {
            for (i in 0 until levels.size - 1) {
                drawLine(
                    BrushyColors.BrushyBlue,
                    Offset(centerX(i).toPx(), centerY(i).toPx()),
                    Offset(centerX(i + 1).toPx(), centerY(i + 1).toPx()),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
        levels.forEachIndexed { i, level ->
            LevelNodeButton(
                tree.nodeState(level),
                onClick = { onNodeClick(level.id) },
                modifier = Modifier.offset(x = centerX(i) - NodeFace / 2, y = centerY(i) - NodeFace / 2),
            )
        }
        val previewIndex = levels.indexOfFirst { it.id == previewLevelId }
        if (previewIndex >= 0 && tree.nodeState(levels[previewIndex]) != NodeState.LOCKED) {
            val level = levels[previewIndex]
            val cx = centerX(previewIndex)
            val left = (cx - 180.dp).coerceIn(16.dp, (width - 16.dp - PopoverWidth).coerceAtLeast(16.dp))
            LevelPreview(
                level,
                tailFraction = ((cx - left) / PopoverWidth).coerceIn(0.1f, 0.9f),
                onStart = { onStart(level.id) },
                modifier = Modifier.offset(x = left, y = centerY(previewIndex) + NodeFace / 2 + NodeEdge + 12.dp),
            )
        }
    }
}

@Composable
private fun LevelNodeButton(state: NodeState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (face, edge) = when (state) {
        NodeState.DONE -> BrushyColors.Yellow to Color(0xFFC9A000)
        NodeState.CURRENT -> BrushyColors.Cyan to Color(0xFF0E9DB8)
        NodeState.LOCKED -> Color(0xFF777777) to Color(0xFF474646)
    }
    val description = stringResource(
        when (state) {
            NodeState.DONE -> R.string.cd_quiz_level_done
            NodeState.CURRENT -> R.string.cd_quiz_level_current
            NodeState.LOCKED -> R.string.cd_quiz_level_locked
        },
    )
    Brushy3DSurface(
        onClick = onClick,
        face = face,
        edgeColor = edge,
        modifier = modifier.size(NodeFace, NodeFace + NodeEdge).semantics { contentDescription = description },
        shape = CircleShape,
        edge = NodeEdge,
        minHeight = NodeFace,
        enabled = state != NodeState.LOCKED,
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (state) {
                NodeState.DONE -> BrushyIcon(AssetKeys.CHECK, Modifier.size(58.dp), tint = BrushyColors.White)
                NodeState.CURRENT -> BrushyIcon(AssetKeys.TOOTH, Modifier.size(56.dp), tint = BrushyColors.White)
                NodeState.LOCKED -> Text("?", style = BrushyType.Numeric.copy(fontSize = 56.sp, lineHeight = 60.sp), color = BrushyColors.White)
            }
        }
    }
}

/** Cyan popover under a node: level title + "POČNI +N 🦷" / "PONOVI" (Quiz_quiz-loading.webp). */
@Composable
private fun LevelPreview(level: LevelNode, tailFraction: Float, onStart: () -> Unit, modifier: Modifier = Modifier) {
    val shape = BubbleShape(BubbleTail(TailEdge.Top, tailFraction), corner = 12.dp, tailWidth = 18.dp, tailHeight = 10.dp)
    Box(modifier.width(PopoverWidth).clickable(remember { MutableInteractionSource() }, indication = null) { }) {
        Box(Modifier.matchParentSize().padding(top = 5.dp).background(Color(0xFF0098B6), shape))
        Column(
            Modifier.padding(bottom = 5.dp).background(BrushyColors.Cyan, shape).padding(start = 14.dp, end = 14.dp, top = 17.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(level.title, style = BrushyType.Label.copy(fontSize = 16.sp, lineHeight = 21.sp), color = BrushyColors.OnCyan, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            val obtainable = level.zubiciObtainable
            Brushy3DSurface(onStart, BrushyColors.White, Color(0xFFA0908A), Modifier.fillMaxWidth(), edge = 3.dp, minHeight = 36.dp) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                    if (obtainable > 0) {
                        Text(stringResource(R.string.quiz_start, obtainable), style = BrushyType.Label.copy(fontSize = 17.sp, lineHeight = 20.sp), color = BrushyColors.RewardText)
                        BrushyIcon(AssetKeys.ZUBICI, Modifier.size(26.dp))
                    } else {
                        Text(stringResource(R.string.quiz_replay), style = BrushyType.Label.copy(fontSize = 16.sp, lineHeight = 20.sp), color = BrushyColors.RewardText)
                    }
                }
            }
        }
    }
}

/** Bottom sheet listing chapters; locked ones are grey with a lock and cannot be picked. */
@Composable
private fun ChapterPicker(tree: QuizTree, selectedId: String?, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(BrushyColors.Scrim).hapticClickable(remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(BrushyColors.White, BrushyShapes.Sheet)
                .clickable(remember { MutableInteractionSource() }, indication = null) { }
                .windowInsetsPadding(WindowInsets.navigationBars)
                // The nav host draws the bottom nav over child-area screens; keep the list above it.
                .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = bottomBarContentPadding + 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.width(58.dp).height(4.dp).background(BrushyColors.DisabledLight, BrushyShapes.Pill))
            Text(stringResource(R.string.quiz_chapters_title), style = BrushyType.Title)
            tree.chapters.forEachIndexed { i, c ->
                ChapterCard(
                    i + 1, c,
                    onClick = { if (c.id == selectedId) onDismiss() else onPick(c.id) },
                    locked = !tree.isUnlocked(c),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
