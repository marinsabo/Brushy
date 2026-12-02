package hr.brushy.app.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import hr.brushy.app.AppContainer
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.PurchaseResult
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.BrushingOutcome
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.time.LocalDateTime
import java.time.LocalDate

/** Room-backed repositories + full AppContainer wiring, in memory (Robolectric). */
@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {
    @get:Rule val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-03T08:00"))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var db: BrushyDatabase
    private lateinit var c: AppContainer

    @Before fun setUp() {
        db = BrushyDatabase.inMemory(context)
        val store = PreferenceDataStoreFactory.create(scope = storeScope) { tmp.newFile("settings.preferences_pb") }
        c = AppContainer(context, clock, db, store)
    }

    @After fun tearDown() {
        db.close()
        storeScope.cancel()
    }

    private suspend fun brush(at: String): BrushingOutcome {
        clock.setLocal(LocalDateTime.parse(at))
        val start = clock.now()
        return (c.brushingActivity.execute(TimerResult(start, start.plusSeconds(120), 120, 4, true)) as ActivityResult.Done).outcome
    }

    @Test fun ledgerIsIdempotentAndNeverNegative() = runBlocking {
        val ledger = c.economyRepository
        assertTrue(ledger.post(100, LedgerReason.BRUSHING, "a"))
        assertFalse(ledger.post(100, LedgerReason.BRUSHING, "a"))
        assertFalse(ledger.post(-101, LedgerReason.PURCHASE, "b"))
        assertTrue(ledger.post(-100, LedgerReason.PURCHASE, "c"))
        assertEquals(0, ledger.balance())
        assertEquals(100, ledger.lifetimeEarned())
        assertEquals(2, db.ledgerDao().all().size)
    }

    @Test fun balanceFlowFollowsLedger() = runBlocking {
        c.economyRepository.balance.test {
            assertEquals(0, awaitItem())
            c.economyRepository.post(25, LedgerReason.STREAK_BONUS, "x")
            assertEquals(25, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun purchaseIsAtomic() = runBlocking {
        val crown = ShopCatalog.item("crown_cvijece")!!
        c.economyRepository.post(499, LedgerReason.QUIZ, "seed")
        assertEquals(PurchaseResult.NotEnough(1), c.shopRepository.purchase(crown))
        assertTrue(c.shopRepository.owned.first().isEmpty())
        assertEquals(1, db.ledgerDao().all().size)

        c.economyRepository.post(1, LedgerReason.QUIZ, "seed2")
        assertEquals(PurchaseResult.Purchased, c.shopRepository.purchase(crown))
        assertEquals(setOf(crown.id), c.shopRepository.owned.first())
        assertEquals(0, c.economyRepository.balance())
        assertEquals(PurchaseResult.AlreadyOwned, c.shopRepository.purchase(crown))
        assertEquals(0, c.economyRepository.balance())

        assertFalse(c.shopRepository.equip(ShopCatalog.item("crown_ledena")!!))
        assertTrue(c.shopRepository.equip(crown))
        assertEquals(crown.id, c.shopRepository.loadout.first().slot(CosmeticCategory.CROWN).item?.id)
    }

    @Test fun paidRepairRollsBackWhenDebitFails() = runBlocking {
        brush("2026-12-01T08:00") // Tue; Wed missed; today Thu → 100 Zubići only
        clock.setLocal(LocalDateTime.parse("2026-12-03T09:00"))
        assertEquals(RepairOption.NeedMore(100), c.streakRepair.paidRepairOption())
        // Bypass the service check to hit the transaction itself.
        assertFalse(c.brushingRepository.recordPaidRepair(java.time.LocalDate.of(2026, 12, 2), 200, clock.now()))
        assertTrue(db.brushingDao().repairs().isEmpty())
        assertEquals(100, c.economyRepository.balance())

        c.economyRepository.post(100, LedgerReason.QUIZ, "seed")
        assertTrue(c.streakRepair.repairPaid() is RepairResult.Repaired)
        assertEquals(0, c.economyRepository.balance())
        assertEquals(2, c.brushingRepository.streak.first().current)
        assertNull(c.streakRepair.pendingBreak())
    }

    @Test fun fullBrushingFlowThroughContainer() = runBlocking {
        val first = brush("2026-12-03T08:00")
        assertEquals(100, first.reward)
        assertTrue(first.firstCompletedToday)
        assertEquals(0, brush("2026-12-03T08:05").reward)
        assertEquals(100, c.economyRepository.balance())
        val streak = c.brushingRepository.streak.first()
        assertEquals(1, streak.current)
        assertEquals(DayMark.DONE, streak.week[3]) // Thursday
        assertEquals(DayMark.MISSED, streak.week[0])
        val tasks = c.weeklyTaskRepository.state.first()
        assertEquals(3, tasks.tasks.size)
        assertEquals("2026-W49", tasks.weekId)
    }

    @Test fun concurrentSameSlotCompletionsOnlyPayOnce() = runBlocking {
        val start = clock.now()
        val result = TimerResult(start, start.plusSeconds(120), 120, 4, true)
        val outcomes = List(2) {
            async { (c.brushingActivity.execute(result) as ActivityResult.Done).outcome }
        }.awaitAll()
        assertEquals(listOf(0, 100), outcomes.map { it.reward }.sorted())
        assertEquals(1, outcomes.count { it.firstCompletedToday })
        assertEquals(100, c.economyRepository.balance())
    }

    @Test fun mondayEarlyMorningStartsNewTaskWeekButSharesSundayEveningReward() = runBlocking {
        assertEquals(100, brush("2026-12-06T20:00").reward)
        assertEquals(0, brush("2026-12-07T01:00").reward)
        val sundayWeek = c.weeklyTaskRepository.weekActivity(LocalDate.parse("2026-11-30"))
        val mondayWeek = c.weeklyTaskRepository.weekActivity(LocalDate.parse("2026-12-07"))
        assertEquals(LocalDate.parse("2026-12-06"), sundayWeek.sessions.single().localDate)
        assertEquals(LocalDate.parse("2026-12-07"), mondayWeek.sessions.single().localDate)
        assertEquals("2026-W50", c.weeklyTaskRepository.state.first().weekId)
    }

    @Test fun clearAllDataWipesEverything() = runBlocking {
        brush("2026-12-03T08:00")
        c.settingsRepository.setPin("1234")
        c.settingsRepository.setOnboardingDone()
        c.profileRepository.save("Ana", 2018)
        c.clearAllData()
        assertEquals(0, c.economyRepository.balance())
        assertNull(c.profileRepository.get())
        assertEquals(0, c.brushingRepository.streak.first().current)
        val s = c.settingsRepository.current()
        assertFalse(s.onboardingDone)
        assertFalse(s.hasPin)
    }

    @Test fun parentProxyGuardsRealSettings() = runBlocking {
        c.settingsRepository.setPin("2468")
        assertTrue(runCatching { c.parentSettings.setBrushingDuration(3) }.isFailure)
        c.parentSettings.unlock("2468")
        c.parentSettings.setBrushingDuration(3)
        assertEquals(3, c.settingsRepository.current().durationMin)
        assertTrue(c.parentSettings.changePin("2468", "1357"))
        assertTrue(c.settingsRepository.verify("1357"))
        c.parentSettings.endSession()
        assertTrue(runCatching { c.parentSettings.setBrushingDuration(2) }.isFailure)
    }
}
