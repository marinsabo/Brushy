package hr.brushy.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Query("SELECT * FROM child_profile WHERE id = 1")
    fun observe(): Flow<ChildProfileEntity?>

    @Query("SELECT * FROM child_profile WHERE id = 1")
    suspend fun get(): ChildProfileEntity?

    @Upsert
    suspend fun upsert(profile: ChildProfileEntity)
}

@Dao
interface BrushingDao {
    @Insert
    suspend fun insert(session: BrushingSessionEntity): Long

    @Query("SELECT * FROM brushing_session WHERE localDate BETWEEN :from AND :to ORDER BY startedAt")
    suspend fun between(from: String, to: String): List<BrushingSessionEntity>

    @Query("SELECT * FROM brushing_session WHERE localDate BETWEEN :from AND :to ORDER BY startedAt")
    fun observeBetween(from: String, to: String): Flow<List<BrushingSessionEntity>>

    @Query("SELECT DISTINCT localDate FROM brushing_session WHERE completed = 1")
    suspend fun completedDates(): List<String>

    @Query("SELECT DISTINCT localDate FROM brushing_session WHERE completed = 1")
    fun observeCompletedDates(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM brushing_session WHERE completed = 1")
    fun observeCompletedCount(): Flow<Int>

    @Query("SELECT localDate AS date, COUNT(*) AS count FROM brushing_session WHERE completed = 1 AND localDate BETWEEN :from AND :to GROUP BY localDate")
    suspend fun completedPerDay(from: String, to: String): List<DayCount>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRepair(day: RepairedDayEntity): Long

    @Query("SELECT * FROM repaired_day")
    suspend fun repairs(): List<RepairedDayEntity>

    @Query("SELECT * FROM repaired_day")
    fun observeRepairs(): Flow<List<RepairedDayEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAck(ack: StreakBreakAckEntity)

    @Query("SELECT localDate FROM streak_break_ack")
    suspend fun acks(): List<String>
}

data class DayCount(val date: String, val count: Int)

@Dao
interface LedgerDao {
    /** Returns -1 when the refKey already exists. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: CoinTransactionEntity): Long

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transaction")
    suspend fun balance(): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transaction")
    fun observeBalance(): Flow<Int>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transaction WHERE amount > 0")
    suspend fun lifetimeEarned(): Int

    @Query("SELECT COALESCE(SUM(amount), 0) FROM coin_transaction WHERE amount > 0")
    fun observeLifetimeEarned(): Flow<Int>

    @Query("SELECT MAX(createdAt) FROM coin_transaction WHERE reason = :reason AND amount > 0")
    suspend fun lastRewardAt(reason: String): Long?

    @Query("SELECT * FROM coin_transaction ORDER BY id")
    suspend fun all(): List<CoinTransactionEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM coin_transaction WHERE refKey = :refKey)")
    suspend fun hasRefKey(refKey: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM coin_transaction WHERE refKey = :refKey)")
    fun observeRefKey(refKey: String): Flow<Boolean>
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quiz_level_result WHERE levelId = :levelId")
    suspend fun result(levelId: String): QuizLevelResultEntity?

    @Query("SELECT * FROM quiz_level_result")
    fun observeResults(): Flow<List<QuizLevelResultEntity>>

    @Upsert
    suspend fun upsertResult(result: QuizLevelResultEntity)

    @Insert
    suspend fun insertAttempt(attempt: QuizAttemptEntity)

    @Query("SELECT * FROM quiz_attempt WHERE localDate BETWEEN :from AND :to")
    suspend fun attemptsBetween(from: String, to: String): List<QuizAttemptEntity>

    @Query("SELECT * FROM quiz_attempt WHERE localDate BETWEEN :from AND :to")
    fun observeAttemptsBetween(from: String, to: String): Flow<List<QuizAttemptEntity>>
}

@Dao
interface TaskDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaim(claim: WeeklyTaskClaimEntity): Long

    @Query("SELECT taskId FROM weekly_task_claim WHERE weekId = :weekId")
    suspend fun claimed(weekId: String): List<String>

    @Query("SELECT taskId FROM weekly_task_claim WHERE weekId = :weekId")
    fun observeClaimed(weekId: String): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFoodLookup(lookup: FoodLookupEntity)

    @Query("SELECT DISTINCT foodId FROM food_lookup WHERE localDate BETWEEN :from AND :to")
    suspend fun foodsBetween(from: String, to: String): List<String>

    @Query("SELECT DISTINCT foodId FROM food_lookup WHERE localDate BETWEEN :from AND :to")
    fun observeFoodsBetween(from: String, to: String): Flow<List<String>>

    /** Foods looked up most recently first (one row per food per day, so the latest day counts). */
    @Query("SELECT foodId FROM food_lookup GROUP BY foodId ORDER BY MAX(createdAt) DESC LIMIT :limit")
    fun observeRecentFoods(limit: Int): Flow<List<String>>
}

@Dao
interface ShopDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOwned(item: OwnedItemEntity): Long

    @Query("SELECT * FROM owned_item")
    fun observeOwned(): Flow<List<OwnedItemEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM owned_item WHERE itemId = :itemId)")
    suspend fun owns(itemId: String): Boolean

    @Upsert
    suspend fun equip(item: EquippedItemEntity)

    @Query("DELETE FROM equipped_item WHERE category = :category")
    suspend fun unequip(category: String)

    @Query("SELECT * FROM equipped_item")
    fun observeEquipped(): Flow<List<EquippedItemEntity>>
}
