package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.CoinTransactionEntity
import hr.brushy.app.domain.economy.Ledger
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.LevelRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Zubići ledger: append-only, balance = SUM, never negative, idempotent by refKey. */
class EconomyRepository(private val db: BrushyDatabase, private val clock: Clock) : Ledger {
    private val dao = db.ledgerDao()

    val balance: Flow<Int> = dao.observeBalance()
    val lifetimeEarned: Flow<Int> = dao.observeLifetimeEarned()
    val level: Flow<Int> = lifetimeEarned.map(LevelRules::levelFor).distinctUntilChanged()

    override suspend fun post(amount: Int, reason: LedgerReason, refKey: String): Boolean = db.withTransaction {
        postInTransaction(amount, reason, refKey)
    }

    /** For callers already inside `db.withTransaction` (purchases, paid repairs). */
    internal suspend fun postInTransaction(amount: Int, reason: LedgerReason, refKey: String): Boolean {
        if (amount < 0 && dao.balance() + amount < 0) return false
        return dao.insert(CoinTransactionEntity(amount = amount, reason = reason.name, refKey = refKey, createdAt = clock.now().toEpochMilli())) != -1L
    }

    override suspend fun balance(): Int = dao.balance()
    override suspend fun lifetimeEarned(): Int = dao.lifetimeEarned()
}
