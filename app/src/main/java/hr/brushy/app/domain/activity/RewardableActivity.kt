package hr.brushy.app.domain.activity

import hr.brushy.app.domain.events.ActivityEvent
import hr.brushy.app.domain.events.ActivityEventBus
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Runs a block atomically (a Room transaction in the app), so a record never lands without its coins. */
interface Transactor {
    suspend fun <T> run(block: suspend () -> T): T

    /** No transaction: for tests and in-memory fakes. */
    object Direct : Transactor {
        override suspend fun <T> run(block: suspend () -> T): T = block()
    }
}

/** Result of [RewardableActivity.execute]. */
sealed interface ActivityResult<out O> {
    data class Done<O>(val outcome: O) : ActivityResult<O>
    data class Refused(val reason: String) : ActivityResult<Nothing>
}

/**
 * Template Method (thesis 8.3): the fixed flow of every Zubići-earning activity —
 * canStart → perform → evaluate → computeReward → recordAndPublish. [execute] is final; subclasses
 * supply only the steps. Coins are never credited here: the published event reaches `WalletObserver`.
 *
 * @param I input, @param P performed record, @param E evaluation, @param O outcome returned to the UI.
 */
abstract class RewardableActivity<I, P, E, O>(
    private val bus: ActivityEventBus,
    private val transactor: Transactor = Transactor.Direct,
) {

    private val execution = Mutex()

    suspend fun execute(input: I): ActivityResult<O> = execution.withLock {
        canStart(input)?.let { return ActivityResult.Refused(it) }
        val performed = perform(input)
        val evaluation = evaluate(performed)
        val reward = computeReward(evaluation)
        // The record and the observers' ledger posts commit together or not at all.
        val outcome = transactor.run {
            val (outcome, event) = record(performed, evaluation, reward)
            bus.publish(event)
            outcome
        }
        return ActivityResult.Done(outcome)
    }

    /** Null if allowed, otherwise a refusal reason (for logs/tests, not UI copy). */
    protected abstract suspend fun canStart(input: I): String?
    protected abstract suspend fun perform(input: I): P
    protected abstract suspend fun evaluate(performed: P): E
    protected abstract fun computeReward(evaluation: E): Int
    /** Persists the outcome; returns it with the event to publish. */
    protected abstract suspend fun record(performed: P, evaluation: E, reward: Int): Pair<O, ActivityEvent>
}
