package hr.brushy.app.domain.mascot

/** Level thresholds by lifetime earned Zubići (PRODUCT_SPEC §9). */
object LevelRules {
    val THRESHOLDS = listOf(0, 500, 1_500, 3_000, 5_000, 8_000, 11_500, 15_500)
    val MAX_LEVEL = THRESHOLDS.size
    const val GOLDEN_STREAK = 66

    fun levelFor(lifetimeEarned: Int): Int = THRESHOLDS.indexOfLast { lifetimeEarned >= it }.coerceAtLeast(0) + 1

    /** Zubići needed for the next level, or null at max level. */
    fun nextThreshold(level: Int): Int? = THRESHOLDS.getOrNull(level)
}

/** Base art of the mascot. */
sealed interface MascotForm {
    data class Level(val level: Int) : MascotForm
    data object Golden : MascotForm

    companion object {
        /** The golden Brushy, once unlocked, is the base form from then on. */
        fun of(level: Int, goldenUnlocked: Boolean): MascotForm = if (goldenUnlocked) Golden else Level(level.coerceIn(1, LevelRules.MAX_LEVEL))
    }
}

enum class MascotMood { HAPPY, SAD, EXCITED, ENCOURAGING, DOCTOR }

/** Where the mascot is shown; the single input of [MascotMoodResolver] besides the streak. */
enum class MascotContext { HOME, REWARD, QUIZ, LAB }

/** The one place that decides Brushy's emotional state (PRODUCT_SPEC §9). */
object MascotMoodResolver {
    fun resolve(context: MascotContext, streakBroken: Boolean = false): MascotMood = when (context) {
        MascotContext.REWARD -> MascotMood.EXCITED
        MascotContext.LAB -> MascotMood.DOCTOR
        MascotContext.QUIZ -> MascotMood.ENCOURAGING
        MascotContext.HOME -> if (streakBroken) MascotMood.SAD else MascotMood.HAPPY
    }
}
