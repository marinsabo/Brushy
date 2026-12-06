package hr.brushy.app.domain.economy

/** Every Zubići number from PRODUCT_SPEC §3–§7 (research Tables 2–4). */
object RewardRules {
    const val DENTIST_VISIT = 150
    const val DENTIST_REWARD_INTERVAL_DAYS = 90L
    const val QUADRANTS = 4
    const val PER_QUADRANT = 25
    const val PER_SESSION = QUADRANTS * PER_QUADRANT
    const val MAX_REWARDED_SESSIONS_PER_DAY = 2
    const val QUIZ_PER_CORRECT = 5
    /** Pitanje dana: up to 15 a day, partial (e.g. 3 per card sorted right in "Prijatelj ili neprijatelj?"). */
    const val DAILY_MAX = 15
    const val DAILY_SWIPE_CARD = 3
    const val QUIZ_PERFECT = 10
    const val WEEKLY_TASK = 40
    const val STREAK_REPAIR_COST = 200

    /**
     * Bonus for reaching streak day [day]: 7 → 25, 14 → 50, 30 → 100; afterwards every 30th day
     * +100 and every other 7th day +25.
     */
    fun streakBonus(day: Int): Int = when {
        day <= 0 -> 0
        day == 14 -> 50
        day % 30 == 0 -> 100
        day % 7 == 0 -> 25
        else -> 0
    }
}

/** Ledger reason codes (PRODUCT_SPEC §5). Stored by [name]. */
enum class LedgerReason { BRUSHING, QUIZ, DAILY_QUIZ, QUIZ_PERFECT, WEEKLY_TASK, STREAK_BONUS, PURCHASE, STREAK_REPAIR, FIRST_DAY_GIFT, DENTIST_VISIT }

/** Idempotency keys: a ledger row with an existing refKey is never written twice. */
object RefKeys {
    fun brushing(sessionId: Long) = "brushing:$sessionId"
    fun streakBonus(date: java.time.LocalDate) = "streak-bonus:$date"
    fun streakRepair(date: java.time.LocalDate) = "streak-repair:$date"
    fun task(weekId: String, taskId: String) = "task:$weekId:$taskId"
    fun quiz(levelId: String, newBest: Int) = "quiz:$levelId:$newBest"
    fun quizPerfect(levelId: String) = "quiz-perfect:$levelId"
    const val FIRST_DAY_GIFT = "first-day-gift"
    fun purchase(itemId: String) = "purchase:$itemId"
    fun dentistVisit(date: java.time.LocalDate) = "dentist-visit:$date"
}

/** Append-only Zubići ledger (implemented by `EconomyRepository`). */
interface Ledger {
    /**
     * Appends an entry unless one with [refKey] already exists. Debits that would make the balance
     * negative are refused. Returns true if the entry was written.
     */
    suspend fun post(amount: Int, reason: LedgerReason, refKey: String): Boolean

    suspend fun balance(): Int

    /** Sum of positive entries — drives the mascot level. */
    suspend fun lifetimeEarned(): Int
}
