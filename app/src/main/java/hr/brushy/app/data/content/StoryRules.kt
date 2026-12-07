package hr.brushy.app.data.content

/**
 * Checks story files against the quiz and the cast (PRODUCT_SPEC §7.1), so a writer's mistake shows up
 * as a readable line in `StoryContentTest` instead of a blank panel on a child's phone.
 * [problems] must be empty to ship; [missingFiles] lists the pictures and recordings the stories use
 * that are not delivered yet (the app draws a stand-in for those, so drafts play before the art exists).
 */
object StoryRules {
    const val MAX_BUBBLE_WORDS = 8
    const val MAX_NARRATION_WORDS = 20
    const val MAX_REPLY_WORDS = 12
    const val MAX_PROMPT_WORDS = 8
    const val MAX_BUBBLES = 2
    const val MAX_CHARACTERS = 3
    const val MAX_INTRO_PANELS = 5
    const val MAX_BEAT_PANELS = 3
    const val MAX_ENDING_PANELS = 4
    const val MAX_TARGETS = 3

    data class Report(val problems: List<String>, val missingFiles: List<String>)

    /** [exists] answers for a path under `content/` (e.g. `stories/ch1/bg_kitchen.webp`). */
    fun check(quiz: QuizContent, cast: StoryCast, stories: List<ChapterStory>, exists: (String) -> Boolean): Report {
        val problems = mutableListOf<String>()
        val missing = mutableListOf<String>()
        checkCast(cast, problems)
        for (story in stories) {
            val chapter = quiz.chapters.firstOrNull { it.id == story.chapter }
            if (chapter == null) {
                problems += "${story.chapter}: no quiz chapter has this id"
                continue
            }
            val seen = mutableSetOf<String>()
            for (level in story.levels) {
                val where = "${story.chapter}/${level.level}"
                val quizLevel = chapter.levels.firstOrNull { it.id == level.level }
                if (quizLevel == null) {
                    problems += "$where: chapter ${chapter.id} has no level with this id"
                    continue
                }
                if (!seen.add(level.level)) problems += "$where: the level has two stories"
                if (level.intro.size > MAX_INTRO_PANELS) problems += "$where intro: ${level.intro.size} panels, at most $MAX_INTRO_PANELS"
                if (level.ending.size > MAX_ENDING_PANELS) problems += "$where ending: ${level.ending.size} panels, at most $MAX_ENDING_PANELS"
                level.beforeQuestion.forEach { (key, panels) ->
                    val n = key.toIntOrNull()
                    if (n == null || n !in 1..quizLevel.questions.size) {
                        problems += "$where beforeQuestion \"$key\": must be a question number 1–${quizLevel.questions.size}"
                    }
                    if (panels.size > MAX_BEAT_PANELS) problems += "$where before question $key: ${panels.size} panels, at most $MAX_BEAT_PANELS"
                }
                val labelled = level.intro.mapIndexed { i, p -> "intro ${i + 1}" to p } +
                    level.beforeQuestion.toSortedMap(compareBy { it.toIntOrNull() ?: Int.MAX_VALUE }).flatMap { (k, ps) -> ps.mapIndexed { i, p -> "before q$k panel ${i + 1}" to p } } +
                    level.ending.mapIndexed { i, p -> "ending ${i + 1}" to p }
                labelled.forEach { (name, panel) -> checkPanel("$where $name", story.chapter, panel, cast, exists, problems, missing) }
            }
        }
        return Report(problems, missing.distinct())
    }

    private fun checkCast(cast: StoryCast, problems: MutableList<String>) {
        if (cast.character(StoryInteraction.BRUSHY) == null) problems += "cast: Brushy (id \"brushy\") is missing"
        cast.characters.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach { problems += "cast: id \"$it\" is used twice" }
        for (c in cast.characters) {
            if (parseColor(c.color) == null) problems += "cast ${c.id}: colour \"${c.color}\" is not #RRGGBB"
        }
    }

    private fun checkPanel(
        where: String, chapterId: String, panel: StoryPanel, cast: StoryCast,
        exists: (String) -> Boolean, problems: MutableList<String>, missing: MutableList<String>,
    ) {
        if (panel.background.isBlank() && panel.characters.isEmpty() && panel.narration.isBlank() && panel.bubbles.isEmpty()) {
            problems += "$where: the panel is empty"
        }
        if (panel.background.isNotBlank() && !panel.background.startsWith("#") && !exists("stories/$chapterId/${panel.background}")) {
            missing += "stories/$chapterId/${panel.background}"
        }
        if (panel.background.startsWith("#") && parseColor(panel.background) == null) problems += "$where: background colour \"${panel.background}\" is not #RRGGBB"
        if (panel.audio.isNotBlank() && !exists("stories/$chapterId/${panel.audio}")) missing += "stories/$chapterId/${panel.audio}"
        if (panel.characters.size > MAX_CHARACTERS) problems += "$where: ${panel.characters.size} characters, at most $MAX_CHARACTERS"
        for (p in panel.characters) {
            val character = cast.character(p.who)
            when {
                character == null -> problems += "$where: \"${p.who}\" is not in cast.json"
                p.pose !in character.poses -> problems += "$where: ${p.who} has no pose \"${p.pose}\" (has: ${character.poses.keys.joinToString()})"
                else -> character.poses.getValue(p.pose).let { picture ->
                    // Brushy's res: poses are the app's own art; cut-outs only count once a story uses them.
                    if (!picture.startsWith(RES_PREFIX) && !exists("stories/cast/$picture")) missing += "stories/cast/$picture (${p.who} ${p.pose})"
                }
            }
            if (p.place !in StoryPlacement.PLACES) problems += "$where: ${p.who} place \"${p.place}\" must be left, center or right"
            if (p.x != null && p.x !in 0f..1f) problems += "$where: ${p.who} x must be 0–1"
            if (p.y != null && p.y !in 0f..1f) problems += "$where: ${p.who} y must be 0–1"
            if (p.size != null && p.size !in 0.1f..1f) problems += "$where: ${p.who} size must be 0.1–1"
        }
        if (words(panel.narration) > MAX_NARRATION_WORDS) problems += "$where: narration has ${words(panel.narration)} words, at most $MAX_NARRATION_WORDS"
        if (panel.bubbles.size > MAX_BUBBLES) problems += "$where: ${panel.bubbles.size} bubbles, at most $MAX_BUBBLES"
        for (b in panel.bubbles) {
            if (cast.character(b.who) == null) problems += "$where: bubble by \"${b.who}\", who is not in cast.json"
            if (b.text.isBlank()) problems += "$where: a bubble by ${b.who} is empty"
            if (words(b.text) > MAX_BUBBLE_WORDS) problems += "$where: bubble \"${b.text}\" has ${words(b.text)} words, at most $MAX_BUBBLE_WORDS"
        }
        panel.interaction?.let { checkInteraction(where, chapterId, it, cast, exists, problems, missing) }
    }

    private fun checkInteraction(
        where: String, chapterId: String, i: StoryInteraction, cast: StoryCast,
        exists: (String) -> Boolean, problems: MutableList<String>, missing: MutableList<String>,
    ) {
        if (words(i.prompt) > MAX_PROMPT_WORDS) problems += "$where: prompt has ${words(i.prompt)} words, at most $MAX_PROMPT_WORDS"
        if (cast.character(i.replyBy) == null) problems += "$where: replyBy \"${i.replyBy}\" is not in cast.json"
        when (i.type) {
            StoryInteraction.TYPE_CHOICE -> {
                if (i.options.size != 2) problems += "$where: a choice has exactly 2 options, not ${i.options.size}"
                if (i.options.none { it.right }) problems += "$where: at least one option must be right"
                for (o in i.options) {
                    if (o.text.isBlank()) problems += "$where: an option has no text"
                    if (words(o.text) > 4) problems += "$where: option \"${o.text}\" is longer than 4 words"
                    if (!o.right && o.reply.isBlank()) problems += "$where: wrong option \"${o.text}\" needs a reply that says why"
                    if (words(o.reply) > MAX_REPLY_WORDS) problems += "$where: reply \"${o.reply}\" has ${words(o.reply)} words, at most $MAX_REPLY_WORDS"
                }
            }
            StoryInteraction.TYPE_FIND -> {
                if (i.targets.size !in 1..MAX_TARGETS) problems += "$where: find needs 1–$MAX_TARGETS targets, not ${i.targets.size}"
                if (words(i.found) > MAX_REPLY_WORDS) problems += "$where: found \"${i.found}\" has ${words(i.found)} words, at most $MAX_REPLY_WORDS"
                for (t in i.targets) {
                    if (t.x !in 0f..1f || t.y !in 0f..1f) problems += "$where: a target is outside the panel (x and y must be 0–1)"
                    if (t.r !in 0.03f..0.3f) problems += "$where: a target radius r must be 0.03–0.3"
                    if (t.image.isNotBlank() && !exists("stories/$chapterId/${t.image}")) missing += "stories/$chapterId/${t.image}"
                }
            }
            else -> problems += "$where: interaction type \"${i.type}\" must be choice or find"
        }
    }

    fun words(text: String): Int = text.split(Regex("\\s+")).count { it.any(Char::isLetterOrDigit) }

    /** #RRGGBB → ARGB, or null. */
    fun parseColor(hex: String): Long? =
        if (hex.length == 7 && hex[0] == '#') hex.substring(1).toLongOrNull(16)?.let { 0xFF000000 or it } else null

    const val RES_PREFIX = "res:"
}
