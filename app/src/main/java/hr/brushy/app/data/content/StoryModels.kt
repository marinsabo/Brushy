package hr.brushy.app.data.content

import kotlinx.serialization.Serializable

// Quiz stories (PRODUCT_SPEC §7.1, ARCHITECTURE §4 "Quiz stories"). Writers fill these files; the
// authoring guide is docs/stories/AUTHORING_GUIDE.md. Optional fields default so a half-written
// story still loads, and StoryRules lists what is wrong with it.

/** `content/stories/cast.json`: every character and the picture for each of its poses. */
@Serializable
data class StoryCast(val characters: List<StoryCharacter> = emptyList()) {
    fun character(id: String): StoryCharacter? = characters.firstOrNull { it.id == id }
}

/**
 * [poses] maps a pose name to a picture: a file under `content/stories/cast/` (e.g. `vila/happy.webp`)
 * or `res:<drawable>` for art the app already has (Brushy's mascot poses). [color] (#RRGGBB) tints
 * the speech bubble's name tag and the stand-in figure drawn while a picture is missing.
 */
@Serializable
data class StoryCharacter(
    val id: String,
    val name: String,
    val color: String = "#3E8EDE",
    val poses: Map<String, String> = emptyMap(),
)

/** `content/stories/<chapterId>/story.json`: the story of one quiz chapter, level by level. */
@Serializable
data class ChapterStory(
    val chapter: String,
    val title: String = "",
    val levels: List<LevelStory> = emptyList(),
)

/**
 * The story around one quiz level: [intro] before question 1, [beforeQuestion] keyed by question
 * number ("1".."5") and [ending] after the last answer, before the results screen.
 */
@Serializable
data class LevelStory(
    val level: String,
    val intro: List<StoryPanel> = emptyList(),
    val beforeQuestion: Map<String, List<StoryPanel>> = emptyMap(),
    val ending: List<StoryPanel> = emptyList(),
) {
    fun before(questionNumber: Int): List<StoryPanel> = beforeQuestion[questionNumber.toString()].orEmpty()
    val panelCount: Int get() = intro.size + beforeQuestion.values.sumOf { it.size } + ending.size
}

/**
 * One comic panel, assembled from layers back to front: [background], [characters], [narration]
 * (caption at the top), [bubbles], then the optional [interaction]. [audio] is a recording in the
 * chapter folder that reads the panel aloud.
 */
@Serializable
data class StoryPanel(
    val background: String = "",
    val characters: List<StoryPlacement> = emptyList(),
    val narration: String = "",
    val bubbles: List<StoryBubble> = emptyList(),
    val audio: String = "",
    val interaction: StoryInteraction? = null,
)

/**
 * A character standing in the panel. [place] is left, center or right; [x] (0 = left edge, 1 = right
 * edge, the character's middle) and [size] (share of the panel height) override it. Characters stand
 * on the bottom edge unless [y] (their feet, 0 = top, 1 = bottom) says otherwise. [flip] mirrors them.
 */
@Serializable
data class StoryPlacement(
    val who: String,
    val pose: String,
    val place: String = PLACE_CENTER,
    val x: Float? = null,
    val y: Float? = null,
    val size: Float? = null,
    val flip: Boolean = false,
) {
    val centerX: Float get() = x ?: when (place) {
        PLACE_LEFT -> 0.25f
        PLACE_RIGHT -> 0.75f
        else -> 0.5f
    }
    val feetY: Float get() = y ?: 1f
    val height: Float get() = size ?: DEFAULT_SIZE

    companion object {
        const val PLACE_LEFT = "left"
        const val PLACE_CENTER = "center"
        const val PLACE_RIGHT = "right"
        val PLACES = setOf(PLACE_LEFT, PLACE_CENTER, PLACE_RIGHT)
        const val DEFAULT_SIZE = 0.55f
    }
}

/** A speech bubble said by [who] (a cast id), drawn above that character if they stand in the panel. */
@Serializable
data class StoryBubble(val who: String, val text: String)

/**
 * Something the child does before the story goes on. Story moments never pay Zubići or count as
 * quiz answers, and never block: a wrong pick only gets a gentle [StoryOption.reply].
 *
 * - [TYPE_CHOICE]: two [options]; the child taps one.
 * - [TYPE_FIND]: tap every target in the picture ([targets]); after a few misses they glow.
 */
@Serializable
data class StoryInteraction(
    val type: String,
    val prompt: String = "",
    val options: List<StoryOption> = emptyList(),
    val targets: List<StoryTarget> = emptyList(),
    /** Said (by [replyBy]) when every target is found. */
    val found: String = "",
    /** Who says the replies; Brushy by default. */
    val replyBy: String = BRUSHY,
) {
    companion object {
        const val TYPE_CHOICE = "choice"
        const val TYPE_FIND = "find"
        const val BRUSHY = "brushy"
    }
}

/**
 * A choice button. [right] = false makes it a gentle wrong pick: the [reply] shows, the option fades
 * and the child picks again. When both options are right it is a free decision and the story simply
 * goes on after the reply.
 */
@Serializable
data class StoryOption(
    val text: String,
    val icon: String = "",
    val right: Boolean = true,
    val reply: String = "",
)

/**
 * A spot to find: centre ([x], [y]) as a share of the panel width and height and radius [r] as a
 * share of the panel width (touch area is at least 48 dp anyway). [image] is an optional cut-out
 * from the chapter folder drawn there, e.g. Kario peeking out.
 */
@Serializable
data class StoryTarget(
    val x: Float,
    val y: Float,
    val r: Float = 0.08f,
    val image: String = "",
    val size: Float = 0.2f,
)
