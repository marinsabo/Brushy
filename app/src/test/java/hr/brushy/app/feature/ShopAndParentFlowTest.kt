package hr.brushy.app.feature

import hr.brushy.app.feature.mojbrushy.MojBrushyViewModel
import hr.brushy.app.domain.economy.SavingsGoal
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.AppContainer
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.repo.PurchaseResult
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.domain.parent.WallElapsedClock
import hr.brushy.app.domain.parent.DayRing
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.feature.parent.ChangePinStep
import hr.brushy.app.feature.parent.ChangePinViewModel
import hr.brushy.app.feature.parent.DeleteStep
import hr.brushy.app.feature.parent.ParentGateViewModel
import hr.brushy.app.feature.parent.ParentPanelViewModel
import hr.brushy.app.feature.parent.RepairMessage
import hr.brushy.app.feature.shop.ItemAction
import hr.brushy.app.feature.shop.ShopUiState
import hr.brushy.app.feature.shop.ShopViewModel
import hr.brushy.app.reminders.ReminderSchedule
import hr.brushy.app.reminders.ReminderScheduler
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Store and parent-panel ViewModels over the real container (Room in memory, DataStore in a temp file). */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class ShopAndParentFlowTest {
    @get:Rule val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-11-20T09:00"))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val reminders = RecordingReminders()
    private val mainDispatcher = UnconfinedTestDispatcher()
    private lateinit var db: BrushyDatabase
    private lateinit var c: AppContainer

    private class RecordingReminders : ReminderScheduler {
        var scheduled: Pair<LocalTime?, LocalTime?>? = null
        var cancelled = 0
        override fun schedule(schedule: ReminderSchedule) { scheduled = schedule.morning to schedule.evening }
        override fun cancelAll() { cancelled++ }
    }

    @Before fun setUp() {
        Dispatchers.setMain(mainDispatcher)
        db = BrushyDatabase.inMemory(context)
        val store = PreferenceDataStoreFactory.create(scope = storeScope) { tmp.newFile("settings.preferences_pb") }
        c = AppContainer(context, clock, db, store, reminders, elapsedClock = WallElapsedClock(clock))
    }

    @After fun tearDown() {
        db.close()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private suspend fun <T> StateFlow<T>.await(predicate: (T) -> Boolean): T = withTimeout(5_000) { first(predicate) }

    private suspend fun brush(date: String) {
        clock.setLocal(LocalDateTime.parse("${date}T08:00"))
        val start = clock.now()
        assertTrue(c.brushingActivity.execute(TimerResult(start, start.plusSeconds(120), 120, 4, true)) is ActivityResult.Done)
    }

    // ---------------------------------------------------------------- store

    @Test fun concurrentPurchasesNeverOverspend() = runBlocking {
        c.economyRepository.post(600, LedgerReason.QUIZ, "seed")
        val commons = ShopCatalog.forSale.filter { it.price == 500 }
        val results = commons.map { item -> async(Dispatchers.IO) { c.shopRepository.purchase(item) } }.awaitAll()
        assertEquals(1, results.count { it == PurchaseResult.Purchased })
        assertTrue(results.filterNot { it == PurchaseResult.Purchased }.all { it is PurchaseResult.NotEnough })
        assertEquals(100, c.economyRepository.balance())
        assertEquals(1, c.shopRepository.owned.first().size)
    }

    @Test fun sheetActionFollowsBalanceAndOwnership() {
        val iskrice = ShopCatalog.item("fx_iskrice")!!
        assertEquals(ItemAction.NeedMore(200, 150), ShopUiState(balance = 50).action(iskrice))
        assertEquals(ItemAction.Buy(200), ShopUiState(balance = 200).action(iskrice))
        assertEquals(ItemAction.Owned, ShopUiState(owned = setOf(iskrice.id)).action(iskrice))
        val worn = ShopUiState(owned = setOf(iskrice.id), loadout = hr.brushy.app.domain.mascot.Loadout().equip(iskrice))
        assertEquals(ItemAction.Owned, worn.action(iskrice))
    }

    @Test fun savingsGoalIsSetFromTheSheetAndEndsWhenBought() = runBlocking<Unit> {
        c.economyRepository.post(600, LedgerReason.QUIZ, "seed")
        val vm = ShopViewModel(
            c.shopRepository, c.mascotRepository, c.economyRepository.balance,
            goal = c.settingsRepository.settings.map { it.savingsGoal }, saveGoal = c.settingsRepository::setSavingsGoal,
        )
        val cape = ShopCatalog.item("cape_galakticki")!!
        vm.select(cape)
        vm.state.await { it.selected == cape }
        vm.toggleGoal()
        vm.state.await { it.goal == cape.id }
        val goal = SavingsGoal.of(c.settingsRepository.current().savingsGoal, emptySet(), 600)!!
        assertEquals(400, goal.missing)
        assertNull(SavingsGoal.of(cape.id, setOf(cape.id), 600))
        vm.toggleGoal()
        vm.state.await { it.goal == null }
    }

    @Test fun previewBuyEquipUnequip() = runBlocking {
        c.economyRepository.post(700, LedgerReason.QUIZ, "seed")
        val vm = ShopViewModel(c.shopRepository, c.mascotRepository, c.economyRepository.balance)
        val crown = ShopCatalog.item("crown_cvijece")!!
        vm.state.await { it.balance == 700 }

        // Preview: the candidate is worn in the sheet only; cancelling changes nothing.
        vm.select(crown)
        val previewing = vm.state.await { it.selected == crown }
        assertEquals(crown.id, previewing.previewLoadout.slot(CosmeticCategory.CROWN).item?.id)
        assertNull(previewing.loadout.slot(CosmeticCategory.CROWN).item)
        vm.dismiss()
        assertNull(vm.state.await { it.selected == null }.loadout.slot(CosmeticCategory.CROWN).item)
        assertEquals(700, c.economyRepository.balance())
        assertTrue(c.shopRepository.owned.first().isEmpty())

        vm.select(crown)
        vm.act() // KUPI
        vm.state.await { crown.id in it.owned && it.balance == 500 && it.purchased == crown.id }
        vm.act() // a second tap during purchase feedback
        withTimeout(5_000) {
            while (vm.state.value.purchasing != null) {
                mainDispatcher.scheduler.advanceTimeBy(600)
                delay(10)
            }
        }
        // The shop only sells; wearing happens in Moj Brushy.
        assertEquals(ItemAction.Owned, vm.state.value.action(crown))
        vm.act()
        assertFalse(vm.state.value.isEquipped(crown))
        val wardrobe = MojBrushyViewModel(
            c.mascotRepository.look, c.economyRepository.lifetimeEarned, flowOf(0), c.economyRepository.balance,
            c.settingsRepository.settings, c.brushingRepository.brushedDays, c.shopRepository,
        )
        wardrobe.state.await { crown in it.owned }
        wardrobe.toggle(crown)
        assertEquals(crown.id, withTimeout(5_000) { c.shopRepository.loadout.first { it.slot(CosmeticCategory.CROWN).item != null } }.slot(CosmeticCategory.CROWN).item?.id)
        wardrobe.state.await { it.look?.loadout?.slot(CosmeticCategory.CROWN)?.item == crown }
        wardrobe.toggle(crown)
        withTimeout(5_000) { c.shopRepository.loadout.first { it.slot(CosmeticCategory.CROWN).item == null } }

        // Not enough Zubići: the button does nothing.
        val rare = ShopCatalog.item("crown_dijamantna")!!
        vm.select(rare)
        assertEquals(ItemAction.NeedMore(2_000, 1_500), vm.state.await { it.selected == rare }.action(rare))
        vm.act()
        assertEquals(500, c.economyRepository.balance())
        assertFalse(rare.id in c.shopRepository.owned.first())
    }

    // ---------------------------------------------------------------- parent

    private suspend fun unlockedPanel(): ParentPanelViewModel {
        c.settingsRepository.setPin("2468")
        c.parentSettings.unlock("2468")
        return ParentPanelViewModel(c.parentSettings, c.settingsRepository, c.profileRepository, clock, c.brushingRepository, c.economyRepository.level)
    }

    @Test fun editsProfileWithExistingValidationAndPreservesHistory() = runBlocking {
        c.profileRepository.save("Ana", 2018)
        val original = c.profileRepository.get()!!
        brush("2026-11-23")
        val vm = unlockedPanel()
        vm.editChild("123", "2017").join()
        vm.editChild("Iva", "2009").join()
        assertEquals(original, c.profileRepository.get())
        vm.editChild("  Iva-Marija  ", "2017").join()
        val updated = vm.state.await { it.child?.name == "Iva-Marija" }.child!!
        assertEquals(original.copy(name = "Iva-Marija", birthYear = 2017), updated)
        assertEquals(1, c.brushingRepository.completedSessionCount.first())

        c.parentSettings.endSession()
        vm.editChild("Mia", "2018").join()
        assertTrue(vm.denied.value)
        assertEquals(updated, c.profileRepository.get())
    }

    @Test fun weekCountsDistinctSlotsAndDayDetailIncludesInterruptedSessions() = runBlocking {
        c.profileRepository.save("Ana", 2018)
        brush("2026-11-24")
        brush("2026-11-27") // Later weekday than the report date.
        brush("2026-12-01")
        brush("2026-12-01")
        clock.setLocal(LocalDateTime.parse("2026-12-01T20:00"))
        val start = clock.now()
        c.brushingActivity.execute(TimerResult(start, start.plusSeconds(40), 40, 1, false))

        val vm = unlockedPanel()
        val week = vm.state.await { it.week != null }.week!!
        assertEquals(1, week.morning)
        assertEquals(0, week.evening)
        assertEquals(1, week.previous)
        assertEquals(120, week.averageSeconds)
        assertEquals(1, week.abandoned)

        val day = vm.state.await { it.days.isNotEmpty() }.days.first { it.date == LocalDate.of(2026, 12, 1) }
        vm.select(day)
        val detail = vm.state.await { it.detail != null }.detail!!
        assertEquals(listOf(120, 120, 40), detail.sessions.map { it.durationSec })
        assertFalse(detail.sessions.last().completed)
        assertNull(vm.state.value.selected)
        vm.closeDetail()
        assertNull(vm.state.value.detail)
    }

    @Test fun gateLocksOutAfterFiveWrongPins() = runBlocking {
        c.settingsRepository.setPin("2468")
        val vm = ParentGateViewModel(c.parentSettings)
        "0000".forEach(vm.pin::digit)
        assertEquals(4, vm.pin.state.await { it.attemptsLeft != null }.attemptsLeft)
        repeat(4) { "0000".forEach(vm.pin::digit); vm.pin.state.await { it.digits.isEmpty() } }
        assertEquals(30L, vm.pin.state.await { it.locked }.lockSeconds)
        "2468".forEach(vm.pin::digit) // ignored while locked
        assertFalse(vm.granted.value)
        clock.advance(java.time.Duration.ofSeconds(31))
        assertEquals(0L, c.parentSettings.lockoutSecondsLeft())
    }

    @Test fun parentRepairsOneRedDayPerWeek() = runBlocking {
        c.profileRepository.save("Ana", 2018) // created 2026-11-20
        brush("2026-11-27")
        brush("2026-11-30")
        brush("2026-12-02")
        clock.setLocal(LocalDateTime.parse("2026-12-03T19:00"))
        val vm = unlockedPanel()
        val loaded = vm.state.await { it.days.isNotEmpty() }
        assertEquals(2026, loaded.month.year)
        assertEquals(DayRing.RED, loaded.days.first { it.date == LocalDate.of(2026, 12, 1) }.ring)

        vm.repair()
        assertEquals(RepairMessage.PickADay, vm.state.await { it.message != null }.message)

        vm.select(loaded.days.first { it.date == LocalDate.of(2026, 12, 1) })
        vm.repair()
        val repaired = vm.state.await { it.message is RepairMessage.Repaired && it.days.any { d -> d.repaired } }
        assertTrue(repaired.days.first { it.date == LocalDate.of(2026, 12, 1) }.repaired)
        assertEquals(3, c.brushingRepository.streak.first().current)

        // A second approval in the same ISO week is refused.
        vm.previousMonth()
        val november = vm.state.await { it.month.monthValue == 11 }
        vm.select(november.days.first { it.date == LocalDate.of(2026, 11, 29) })
        vm.repair()
        assertEquals(RepairMessage.WeeklyLimit, vm.state.await { it.message == RepairMessage.WeeklyLimit }.message)
    }

    @Test fun settingsChangesRescheduleReminders() = runBlocking {
        val vm = unlockedPanel()
        vm.setDuration(3)
        vm.setMorning(LocalTime.of(7, 15))
        vm.setEvening(LocalTime.of(19, 45))
        val s = vm.state.await { it.durationMin == 3 && it.evening == LocalTime.of(19, 45) }
        assertEquals(LocalTime.of(7, 15), s.morning)
        withTimeout(5_000) { while (reminders.scheduled?.second != LocalTime.of(19, 45)) delay(10) }
        assertEquals(LocalTime.of(7, 15) to LocalTime.of(19, 45), reminders.scheduled)
    }

    @Test fun dentistSummaryUsesEveryCompletedSessionInTheLastFourWeeks() = runBlocking {
        suspend fun record(at: String, seconds: Int, completed: Boolean = true) {
            clock.setLocal(LocalDateTime.parse(at))
            val start = clock.now()
            c.brushingActivity.execute(TimerResult(start, start.plusSeconds(seconds.toLong()), seconds, if (completed) 4 else 1, completed))
        }
        record("2026-11-05T08:00", 120) // 28 days ago, outside the period
        record("2026-11-06T08:00", 120)
        record("2026-11-06T09:00", 120) // same slot, still a completed brushing
        record("2026-12-03T19:00", 180)
        record("2026-12-03T19:05", 30, completed = false)
        val vm = unlockedPanel()
        vm.loadDentistSummary()
        val summary = checkNotNull(vm.state.await { it.dentistSummary != null }.dentistSummary)
        assertEquals(3, summary.total)
        assertEquals(2, summary.morning)
        assertEquals(1, summary.evening)
        assertEquals(140, summary.averageSeconds)
        assertEquals(1, summary.interrupted)
    }

    @Test fun proBrushingIsOffUntilTheParentTurnsItOn() = runBlocking {
        c.profileRepository.save("Ana", 2015) // 11: recommended, but never switched on by itself
        val vm = unlockedPanel()
        vm.state.await { it.child != null }
        assertFalse(c.settingsRepository.current().proBrushing)
        assertFalse(vm.state.value.proBrushing)
        vm.setProBrushing(true)
        vm.state.await { it.proBrushing }
        assertTrue(c.settingsRepository.current().proBrushing)
    }

    @Test fun changePinOldNewConfirm() = runBlocking {
        c.settingsRepository.setPin("2468")
        c.parentSettings.unlock("2468")
        val vm = ChangePinViewModel(c.parentSettings)
        "1111".forEach(vm::digit)
        assertEquals(4, vm.oldEntry.state.await { it.attemptsLeft != null }.attemptsLeft)
        "2468".forEach(vm::digit)
        vm.state.await { it.step == ChangePinStep.NEW }
        "1357".forEach(vm::digit)
        vm.state.await { it.step == ChangePinStep.CONFIRM }
        "1350".forEach(vm::digit)
        assertTrue(vm.state.await { it.step == ChangePinStep.NEW }.mismatch)
        "1357".forEach(vm::digit)
        vm.state.await { it.step == ChangePinStep.CONFIRM }
        "1357".forEach(vm::digit)
        vm.state.await { it.step == ChangePinStep.DONE }
        assertTrue(c.settingsRepository.verify("1357"))
        assertFalse(c.settingsRepository.verify("2468"))
    }

    @Test fun deleteNeedsBothConfirmationsAndWipesEverything() = runBlocking {
        c.profileRepository.save("Ana", 2018)
        brush("2026-11-20")
        c.economyRepository.post(600, LedgerReason.QUIZ, "seed")
        c.shopRepository.purchase(ShopCatalog.item("fx_iskrice")!!)
        c.settingsRepository.setOnboardingDone()
        val vm = unlockedPanel()

        vm.startDelete()
        assertEquals(DeleteStep.CONFIRM, vm.state.value.deleteStep)
        vm.cancelDelete()
        assertEquals(DeleteStep.NONE, vm.state.value.deleteStep)
        vm.startDelete()
        vm.confirmDelete()
        assertEquals(DeleteStep.PIN, vm.state.value.deleteStep)
        "9999".forEach(vm.deletePin::digit)
        vm.deletePin.state.await { it.attemptsLeft != null }
        assertFalse(vm.deleted.value)
        assertEquals("Ana", c.profileRepository.get()?.name)

        "2468".forEach(vm.deletePin::digit)
        vm.deleted.await { it }
        assertNull(c.profileRepository.get())
        assertEquals(0, c.economyRepository.balance())
        assertTrue(c.shopRepository.owned.first().isEmpty())
        assertEquals(0, c.brushingRepository.completedSessionCount.first())
        val s = c.settingsRepository.current()
        assertFalse(s.onboardingDone)
        assertFalse(s.hasPin)
        assertEquals(1, reminders.cancelled)
        assertFalse(c.parentSettings.isAuthorized)
    }
}
