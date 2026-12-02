package hr.brushy.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ChildProfileEntity::class, BrushingSessionEntity::class, CoinTransactionEntity::class,
        RepairedDayEntity::class, StreakBreakAckEntity::class, QuizLevelResultEntity::class,
        QuizAttemptEntity::class, FoodLookupEntity::class, WeeklyTaskClaimEntity::class,
        OwnedItemEntity::class, EquippedItemEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class BrushyDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun brushingDao(): BrushingDao
    abstract fun ledgerDao(): LedgerDao
    abstract fun quizDao(): QuizDao
    abstract fun taskDao(): TaskDao
    abstract fun shopDao(): ShopDao

    companion object {
        private val secureDelete = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                // SQLite cursors execute lazily. Read the result before closing.
                db.query("PRAGMA secure_delete = ON").use { it.moveToFirst() }
            }
        }

        fun create(context: Context): BrushyDatabase =
            Room.databaseBuilder(context, BrushyDatabase::class.java, "brushy.db")
                .addCallback(secureDelete)
                .build()

        /** For Robolectric tests. */
        fun inMemory(context: Context): BrushyDatabase =
            Room.inMemoryDatabaseBuilder(context, BrushyDatabase::class.java)
                .addCallback(secureDelete)
                .allowMainThreadQueries()
                .build()
    }
}
