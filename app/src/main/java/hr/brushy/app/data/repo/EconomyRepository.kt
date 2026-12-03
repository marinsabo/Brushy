package hr.brushy.app.data.repo

import androidx.room.withTransaction
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.CoinTransactionEntity
import hr.brushy.app.domain.economy.Ledger
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.economy.RefKeys
import hr.brushy.app.domain.economy.RewardRules
import hr.brushy.app.domain.parent.DentistConfirmation
import hr.brushy.app.domain.mascot.LevelRules
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.Duration
import java.time.LocalDate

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

    /** The ledger entry records the confirmation even when the reward is on cooldown. */
    internal suspend fun confirmDentistVisit(date: LocalDate): DentistConfirmation = db.withTransaction {
        val reason = LedgerReason.DENTIST_VISIT
        val earliest = clock.now().minus(Duration.ofDays(RewardRules.DENTIST_REWARD_INTERVAL_DAYS))
        val lastReward = dao.lastRewardAt(reason.name)
        val amount = if (lastReward == null || lastReward <= earliest.toEpochMilli()) RewardRules.DENTIST_VISIT else 0
        if (postInTransaction(amount, reason, RefKeys.dentistVisit(date)) && amount > 0) {
            DentistConfirmation.REWARDED
        } else {
            DentistConfirmation.CONFIRMED
        }
    }

    override suspend fun balance(): Int = dao.balance()
    override suspend fun lifetimeEarned(): Int = dao.lifetimeEarned()
}
