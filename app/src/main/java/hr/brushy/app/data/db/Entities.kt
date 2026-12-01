package hr.brushy.app.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Single child profile per device (id is always 1). */
@Entity(tableName = "child_profile")
data class ChildProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val birthYear: Int,
    val createdAt: Long,
)

/** [localDate] is ISO `yyyy-MM-dd` derived once via `DayRules`; [slot] is `MORNING`/`EVENING`. */
@Entity(tableName = "brushing_session", indices = [Index("localDate")])
data class BrushingSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startedAt: Long,
    val endedAt: Long,
    val zoneId: String,
    val localDate: String,
    val slot: String,
    val durationSec: Int,
    val completedQuadrants: Int,
    val completed: Boolean,
    val rewarded: Boolean,
)

/** Append-only ledger. The unique [refKey] makes awards idempotent (NULLs are allowed repeatedly). */
@Entity(tableName = "coin_transaction", indices = [Index(value = ["refKey"], unique = true)])
data class CoinTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int,
    val reason: String,
    val refKey: String?,
    val createdAt: Long,
)

/** [kind] is `PAID` or `PARENT`. */
@Entity(tableName = "repaired_day")
data class RepairedDayEntity(
    @PrimaryKey val localDate: String,
    val kind: String,
    val createdAt: Long,
)

/** A streak break the child has seen and dismissed, keyed by its first missed day. */
@Entity(tableName = "streak_break_ack")
data class StreakBreakAckEntity(@PrimaryKey val localDate: String)

@Entity(tableName = "quiz_level_result")
data class QuizLevelResultEntity(
    @PrimaryKey val levelId: String,
    val bestCorrect: Int,
    val perfectAwarded: Boolean,
    val completedAt: Long,
)

/** Every finished quiz level (history for the "Majstor kvizova"/"Sveznalica" weekly tasks). */
@Entity(tableName = "quiz_attempt", indices = [Index("localDate")])
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val levelId: String,
    val correct: Int,
    val total: Int,
    val completedAt: Long,
    val localDate: String,
)

@Entity(tableName = "food_lookup", primaryKeys = ["foodId", "localDate"])
data class FoodLookupEntity(
    val foodId: String,
    val localDate: String,
    val createdAt: Long,
)

@Entity(tableName = "weekly_task_claim", primaryKeys = ["weekId", "taskId"])
data class WeeklyTaskClaimEntity(
    val weekId: String,
    val taskId: String,
    val claimedAt: Long,
)

@Entity(tableName = "owned_item")
data class OwnedItemEntity(@PrimaryKey val itemId: String, val purchasedAt: Long)

/** [category] is a `CosmeticCategory` name; one item per category. */
@Entity(tableName = "equipped_item")
data class EquippedItemEntity(@PrimaryKey val category: String, val itemId: String)
