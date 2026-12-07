package hr.brushy.app.feature.quiz

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import hr.brushy.app.R
import hr.brushy.app.core.assets.rememberAssetCatalog
import hr.brushy.app.core.ui.components.BrushyButton
import hr.brushy.app.core.ui.components.BrushyIcon
import hr.brushy.app.core.ui.components.ButtonSize
import hr.brushy.app.core.ui.components.ButtonVariant
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyShapes
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.data.content.StoryCast
import hr.brushy.app.data.content.StoryCharacter
import hr.brushy.app.data.content.StoryInteraction
import hr.brushy.app.data.content.StoryPanel
import hr.brushy.app.data.content.StoryPlacement
import hr.brushy.app.data.content.StoryRules
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Panels are 3:4 portrait; backgrounds are painted at 768×1024 (docs/stories/AUTHORING_GUIDE.md). */
const val STORY_PANEL_ASPECT = 3f / 4f

/**
 * A story panel with its choice or find moment (PRODUCT_SPEC §7.1). [folder] is the chapter's folder
 * under `content/` (`stories/<chapterId>`), where its backgrounds, cut-outs and recordings live.
 */
@Composable
fun QuizStoryPanel(
    panel: StoryPanel,
    moment: StoryMoment,
    folder: String,
    cast: StoryCast,
    onPick: (Int) -> Unit,
    onFind: (Int) -> Unit,
    onMiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = panel.interaction
    Column(modifier.padding(horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            val width = minOf(maxWidth, maxHeight * STORY_PANEL_ASPECT)
            StoryScene(panel, moment, folder, cast, onFind, onMiss, Modifier.widthIn(max = width).aspectRatio(STORY_PANEL_ASPECT))
        }
        if (interaction != null) StoryMomentControls(interaction, moment, cast, onPick)
    }
}

@Composable
private fun StoryScene(
    panel: StoryPanel,
    moment: StoryMoment,
    folder: String,
    cast: StoryCast,
    onFind: (Int) -> Unit,
    onMiss: () -> Unit,
    modifier: Modifier,
) {
    val description = stringResource(R.string.cd_quiz_story_panel) + ". " +
        (listOf(panel.narration) + panel.bubbles.map { "${cast.character(it.who)?.name ?: it.who}: ${it.text}" }).filter { it.isNotBlank() }.joinToString(" ")
    val find = panel.interaction?.takeIf { it.type == StoryInteraction.TYPE_FIND }
    val minTouch = with(LocalDensity.current) { 24.dp.toPx() }
    BoxWithConstraints(
        modifier
            .clip(BrushyShapes.Card)
            .border(3.dp, BrushyColors.BrushyBlue.copy(alpha = 0.25f), BrushyShapes.Card)
            .semantics { contentDescription = description }
            .then(
                if (find == null) Modifier else Modifier.pointerInput(find, moment.found) {
                    detectTapGestures { tap ->
                        val w = size.width.toFloat()
                        val h = size.height.toFloat()
                        val hit = find.targets.indices.firstOrNull { i ->
                            val t = find.targets[i]
                            i !in moment.found && hypot(tap.x - t.x * w, tap.y - t.y * h) <= maxOf(t.r * w, minTouch)
                        }
                        if (hit != null) onFind(hit) else if (find.targets.indices.any { it !in moment.found }) onMiss()
                    }
                },
            ),
    ) {
        val w = maxWidth
        val h = maxHeight
        StoryBackground(panel.background, folder)
        // Characters: each stands with its feet at (centerX, feetY), height = size × panel height.
        Layout(
            content = {
                panel.characters.forEach { p ->
                    StoryFigure(p, cast.character(p.who), Modifier.size(h * p.height * FIGURE_ASPECT, h * p.height))
                }
            },
            modifier = Modifier.fillMaxSize(),
        ) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }
            layout(constraints.maxWidth, constraints.maxHeight) {
                placeables.forEachIndexed { i, pl ->
                    val p = panel.characters[i]
                    pl.place((p.centerX * constraints.maxWidth - pl.width / 2f).roundToInt(), (p.feetY * constraints.maxHeight - pl.height).roundToInt())
                }
            }
        }
        find?.targets?.forEachIndexed { i, t ->
            val found = i in moment.found
            val help = !found && moment.misses >= QuizSessionViewModel.FIND_HELP_AFTER_MISSES
            Box(Modifier.offset(w * t.x - w * t.size / 2, h * t.y - w * t.size / 2).size(w * t.size)) {
                if (t.image.isNotBlank()) {
                    rememberContentImage("$folder/${t.image}")?.let { Image(it, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit) }
                }
                if (found || help) {
                    Canvas(Modifier.fillMaxSize().scale(if (found) 1f else 1.1f)) {
                        drawCircle(if (found) BrushyColors.Green else BrushyColors.Yellow, style = Stroke(width = 5.dp.toPx()))
                    }
                }
            }
        }
        if (panel.narration.isNotBlank()) {
            Text(
                panel.narration,
                Modifier.align(Alignment.TopCenter).padding(10.dp).fillMaxWidth()
                    .background(Color(0xF2FFFDF2), RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp),
                style = BrushyType.Body.copy(fontSize = 17.sp, lineHeight = 23.sp),
                textAlign = TextAlign.Center,
            )
        }
        StoryBubbles(panel, cast)
    }
}

/** Speech bubbles sit above the speaker's head with a tail; a speaker not in the panel talks from the bottom edge. */
@Composable
private fun StoryBubbles(panel: StoryPanel, cast: StoryCast) {
    if (panel.bubbles.isEmpty()) return
    val tailPx = with(LocalDensity.current) { 12.dp.toPx() }
    val marginPx = with(LocalDensity.current) { 8.dp.toPx() }
    Layout(
        content = {
            panel.bubbles.forEach { b ->
                val speaker = cast.character(b.who)
                Column(
                    Modifier.widthIn(max = 230.dp).background(Color.White, BrushyShapes.Bubble)
                        .border(2.dp, speaker.tint(), BrushyShapes.Bubble).padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(speaker?.name ?: b.who, style = BrushyType.Caption, color = speaker.tint())
                    Text(b.text, style = BrushyType.Label.copy(fontSize = 18.sp, lineHeight = 23.sp), color = BrushyColors.TextPrimary, textAlign = TextAlign.Center)
                }
            }
            panel.bubbles.forEach { b ->
                Canvas(Modifier.size(20.dp, 12.dp)) {
                    val path = Path().apply { moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }
                    drawPath(path, Color.White)
                    drawPath(path, cast.character(b.who).tint(), style = Stroke(2.dp.toPx()))
                    drawLine(Color.White, Offset(2.dp.toPx(), 0f), Offset(size.width - 2.dp.toPx(), 0f), strokeWidth = 3.dp.toPx())
                }
            }
        },
        modifier = Modifier.fillMaxSize(),
    ) { measurables, constraints ->
        val n = panel.bubbles.size
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val bubbles = measurables.take(n).map { it.measure(loose) }
        val tails = measurables.drop(n).map { it.measure(loose) }
        val w = constraints.maxWidth
        val h = constraints.maxHeight
        layout(w, h) {
            var bottomY = h - marginPx
            panel.bubbles.forEachIndexed { i, b ->
                val bubble = bubbles[i]
                val standing = panel.characters.firstOrNull { it.who == b.who }
                if (standing != null) {
                    val cx = standing.centerX * w
                    val headY = (standing.feetY - standing.height) * h
                    val x = (cx - bubble.width / 2f).coerceIn(marginPx, w - marginPx - bubble.width)
                    val y = (headY - tailPx - bubble.height).coerceIn(marginPx, h - marginPx - bubble.height - tailPx)
                    bubble.place(x.roundToInt(), y.roundToInt())
                    tails[i].place((cx - tails[i].width / 2f).coerceIn(x + 8f, x + bubble.width - 8f - tails[i].width).roundToInt(), (y + bubble.height - 2).roundToInt())
                } else {
                    bottomY -= bubble.height
                    bubble.place(((w - bubble.width) / 2f).roundToInt(), bottomY.roundToInt())
                    bottomY -= marginPx
                }
            }
        }
    }
}

@Composable
private fun StoryBackground(background: String, folder: String) {
    val image = if (background.isNotBlank() && !background.startsWith("#")) rememberContentImage("$folder/$background") else null
    val color = StoryRules.parseColor(background)?.let { Color(it) }
    when {
        image != null -> Image(image, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        color != null -> Box(Modifier.fillMaxSize().background(color))
        // Missing picture: a soft sky-to-floor stand-in, so drafts are playable before the art exists.
        else -> Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFD7ECFF), Color(0xFFF4FAFF), Color(0xFFE3F1D9)))))
    }
}

/** A pose picture, or a stand-in figure in the character's colour with its name while the art is missing. */
@Composable
private fun StoryFigure(placement: StoryPlacement, character: StoryCharacter?, modifier: Modifier) {
    val picture = character?.poses?.get(placement.pose).orEmpty()
    val flip = Modifier.scale(scaleX = if (placement.flip) -1f else 1f, scaleY = 1f)
    if (picture.startsWith(StoryRules.RES_PREFIX)) {
        val id = rememberAssetCatalog().drawableOrZero(picture.removePrefix(StoryRules.RES_PREFIX))
        if (id != 0) {
            Image(painterResource(id), null, modifier.then(flip), contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
            return
        }
    } else if (picture.isNotBlank()) {
        rememberContentImage("stories/cast/$picture")?.let {
            Image(it, null, modifier.then(flip), contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
            return
        }
    }
    Box(modifier, contentAlignment = Alignment.BottomCenter) {
        Box(
            Modifier.fillMaxHeight().aspectRatio(0.55f).background(character.tint().copy(alpha = 0.85f), RoundedCornerShape(50, 50, 18, 18)),
            contentAlignment = Alignment.Center,
        ) {
            Text("${character?.name ?: placement.who}\n${placement.pose}", color = Color.White, style = BrushyType.Caption, textAlign = TextAlign.Center)
        }
    }
}

/** The prompt, the two choice buttons and the reply to the last pick, or the find prompt and its "found" line. */
@Composable
private fun StoryMomentControls(interaction: StoryInteraction, moment: StoryMoment, cast: StoryCast, onPick: (Int) -> Unit) {
    val replier = cast.character(interaction.replyBy)
    val reply = when (interaction.type) {
        StoryInteraction.TYPE_CHOICE -> moment.lastPick?.let { interaction.options.getOrNull(it)?.reply }.orEmpty()
        StoryInteraction.TYPE_FIND -> if (moment.found.size >= interaction.targets.size) interaction.found else ""
        else -> ""
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (interaction.prompt.isNotBlank() && reply.isBlank()) {
            Text(interaction.prompt, style = BrushyType.QuizQuestion, textAlign = TextAlign.Center)
        }
        if (reply.isNotBlank()) {
            Text(
                buildString { replier?.let { append(it.name).append(": ") }; append(reply) },
                Modifier.fillMaxWidth().background(Color.White, BrushyShapes.Bubble).border(2.dp, replier.tint(), BrushyShapes.Bubble)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                style = BrushyType.Label.copy(fontSize = 18.sp, lineHeight = 23.sp),
                textAlign = TextAlign.Center,
            )
        }
        if (interaction.type == StoryInteraction.TYPE_CHOICE) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                interaction.options.forEachIndexed { i, o ->
                    val faded = i in moment.wrongPicks || (moment.picked != null && moment.picked != i)
                    BrushyButton(
                        o.text,
                        { onPick(i) },
                        Modifier.weight(1f).heightIn(min = 56.dp).alpha(if (faded) 0.4f else 1f),
                        variant = if (moment.picked == i) ButtonVariant.Green else ButtonVariant.White,
                        size = ButtonSize.Medium,
                        enabled = !faded && moment.picked == null,
                        leading = o.icon.takeIf { it.isNotBlank() }?.let { key -> { BrushyIcon(key, Modifier.size(28.dp)) } },
                    )
                }
            }
        }
    }
}

private fun StoryCharacter?.tint(): Color = this?.let { StoryRules.parseColor(it.color) }?.let { Color(it) } ?: BrushyColors.BrushyBlue

/** A figure's box is this wide for its height; cut-outs fit inside it, standing on its bottom edge. */
private const val FIGURE_ASPECT = 1.3f

private val storyImages = LruCache<String, ImageBitmap>(12)

/** A picture from `assets/content/<path>`, decoded off the main thread, or null while loading or missing. */
@Composable
private fun rememberContentImage(path: String): ImageBitmap? {
    val context = LocalContext.current
    val image by produceState(storyImages.get(path), path) {
        if (value != null) return@produceState
        value = withContext(Dispatchers.IO) { loadStoryImage(context, path) }
    }
    return image
}

/** Decodes `assets/content/<path>` into the panel cache; null when missing. Proof-sheet tests call it first. */
internal fun loadStoryImage(context: android.content.Context, path: String): ImageBitmap? = storyImages.get(path) ?: try {
    context.assets.open("content/$path").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()?.also { storyImages.put(path, it) }
} catch (_: java.io.IOException) {
    null
}
