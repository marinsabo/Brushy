package hr.brushy.app.data

import android.app.NotificationManager
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import hr.brushy.app.AppContainer
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.data.db.StreakBreakAckEntity
import hr.brushy.app.data.prefs.AppSettings
import hr.brushy.app.data.repo.PurchaseResult
import hr.brushy.app.data.repo.QuizRepository
import hr.brushy.app.domain.activity.ActivityResult
import hr.brushy.app.domain.activity.BrushingOutcome
import hr.brushy.app.domain.activity.QuizInput
import hr.brushy.app.domain.economy.LedgerReason
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.core.time.Slot
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.ShopCatalog
import hr.brushy.app.domain.parent.DentistConfirmation
import hr.brushy.app.domain.parent.GateResult
import hr.brushy.app.domain.parent.ParentAccessDeniedException
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.parent.PinAttempts
import hr.brushy.app.domain.parent.WallElapsedClock
import hr.brushy.app.domain.streak.DayMark
import hr.brushy.app.domain.streak.RepairOption
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.tasks.WeeklyTaskType
import hr.brushy.app.domain.timer.TimerResult
import hr.brushy.app.testing.FakeClock
import hr.brushy.app.testing.ZAGREB
import hr.brushy.app.reminders.ReminderKind
import hr.brushy.app.reminders.deliverReminder
import hr.brushy.app.reminders.ReminderSchedule
import hr.brushy.app.reminders.ReminderScheduler
import hr.brushy.app.reminders.reminderSchedule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.withContext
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
import hr.brushy.app.domain.economy.RewardRules
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.random.Random

/** Room-backed repositories + full AppContainer wiring, in memory (Robolectric). */
@RunWith(AndroidJUnit4::class)
class RoomRepositoriesTest {
    @get:Rule val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-03T08:00"))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var db: BrushyDatabase
    private lateinit var store: DataStore<Preferences>
    private lateinit var c: AppContainer

    private var cancelledReminders = 0
    private val reminders = object : ReminderScheduler {
        override fun schedule(schedule: ReminderSchedule) = Unit
        override fun cancelAll() { cancelledReminders++ }
    }

    @Test fun firstDayGiftCanOnlyClaimOneCommonCapeEvenWhenSelectionsRace() = runBlocking {
        c.profileRepository.save("Mia", 2018)
        val choices = c.shopRepository.firstDayGiftChoices()
        assertEquals(setOf("cape_plavi", "cape_zeleni"), choices.map { it.id }.toSet())
        assertFalse(c.shopRepository.claimFirstDayGift("cape_galakticki"))
        val results = choices.map { item -> async { c.shopRepository.claimFirstDayGift(item.id) } }.awaitAll()
        assertEquals(1, results.count { it })
        val claimedId = choices[results.indexOf(true)].id
        assertEquals(setOf(claimedId), c.shopRepository.owned.first())
        assertEquals(claimedId, c.shopRepository.loadout.first().equipped[CosmeticCategory.CAPE])
        assertEquals(0, c.economyRepository.balance())
        assertEquals(0, c.economyRepository.lifetimeEarned())
        assertTrue(c.shopRepository.firstDayGiftChoices().isEmpty())
    }

    @Test fun anUnclaimedGiftExpiresAfterTheProfileCreationDay() = runBlocking {
        c.profileRepository.save("Mia", 2018)
        clock.setLocal(LocalDateTime.parse("2026-12-04T08:00"))
        assertTrue(c.shopRepository.firstDayGiftChoices().isEmpty())
        assertFalse(c.shopRepository.claimFirstDayGift("cape_plavi"))
    }

    @Before fun setUp() {
        db = BrushyDatabase.inMemory(context)
        val settingsFile = tmp.root.resolve("settings.preferences_pb")
        store = PreferenceDataStoreFactory.create(scope = storeScope) { settingsFile }
        c = AppContainer(context, clock, db, store, reminderScheduler = reminders, elapsedClock = WallElapsedClock(clock))
    }

    @After fun tearDown() {
        c.appScope.cancel()
        db.close()
        storeScope.cancel()
    }

    private suspend fun brush(at: String): BrushingOutcome {
        clock.setLocal(LocalDateTime.parse(at))
        val start = clock.now()
        return (c.brushingActivity.execute(TimerResult(start, start.plusSeconds(120), 120, 4, true)) as ActivityResult.Done).outcome
    }

    @Test fun sessionAndItsCoinsCommitTogether() = runBlocking {
        val failing = hr.brushy.app.domain.events.ActivityObserver { error("disk full") }
        c.eventBus.subscribe(failing)
        val failed = runCatching { brush("2026-12-01T08:00") }
        c.eventBus.unsubscribe(failing)
        assertTrue(failed.isFailure)
        // Nothing half-stored: no "rewarded" session without its coins, so the next try still pays.
        assertTrue(c.brushingRepository.sessionsBetween(LocalDate.parse("2026-12-01"), LocalDate.parse("2026-12-01")).isEmpty())
        assertEquals(100, brush("2026-12-01T08:05").reward)
        assertEquals(100, c.economyRepository.balance())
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

    @Test fun independentReminderSettingsPersistAndResetOnWipe() = runBlocking {
        val settings = c.settingsRepository
        val proxy = c.parentSettings
        assertTrue(settings.current().morningReminderEnabled)
        assertTrue(settings.current().eveningReminderEnabled)
        assertTrue(runCatching { proxy.setEveningReminderEnabled(false) }.exceptionOrNull() is ParentAccessDeniedException)
        settings.setPin("2468")
        assertEquals(GateResult.Granted, proxy.unlock("2468"))
        proxy.setMorningReminderEnabled(false)
        assertFalse(settings.current().morningReminderEnabled)
        assertTrue(settings.current().eveningReminderEnabled)
        proxy.setEveningReminderEnabled(false)
        proxy.setMorningReminderEnabled(true)
        assertTrue(settings.current().morningReminderEnabled)
        assertFalse(settings.current().eveningReminderEnabled)
        proxy.deleteAllData()
        assertTrue(settings.current().morningReminderEnabled)
        assertTrue(settings.current().eveningReminderEnabled)
    }

    @Test fun brushingReminderScheduleAndDeliveryRespectBothSwitchesInMaintenanceMode() = runBlocking {
        val notifications = context.getSystemService(NotificationManager::class.java)
        val manager = shadowOf(notifications)
        val settings = c.settingsRepository
        settings.setOnboardingDone()

        for (maintenance in listOf(false, true)) {
            settings.setMaintenanceMode(maintenance)
            for (morning in listOf(false, true)) {
                settings.setMorningReminderEnabled(morning)
                for (evening in listOf(false, true)) {
                    settings.setEveningReminderEnabled(evening)
                    val current = settings.current()
                    val expected = ReminderSchedule(
                        current.morningReminder.takeIf { morning && !maintenance },
                        current.eveningReminder.takeIf { evening },
                    )
                    assertEquals(expected, current.reminderSchedule())
                    for (kind in listOf(ReminderKind.MORNING, ReminderKind.EVENING)) {
                        notifications.cancelAll()
                        deliverReminder(context, c, kind, clock.now())
                        assertEquals(expected.time(kind) != null, manager.allNotifications.isNotEmpty())
                    }
                }
            }
        }
    }

    @Test fun inFlightAlarmsRespectTheCurrentSwitchesAndVisitDate() = runBlocking {
        val manager = shadowOf(context.getSystemService(NotificationManager::class.java))
        val settings = c.settingsRepository
        settings.setOnboardingDone()
        settings.setMorningReminderEnabled(false)
        deliverReminder(context, c, ReminderKind.MORNING, clock.now())
        assertTrue(manager.allNotifications.isEmpty())
        deliverReminder(context, c, ReminderKind.EVENING, clock.now())
        assertEquals(1, manager.allNotifications.size)
        context.getSystemService(NotificationManager::class.java).cancelAll()

        clock.setLocal(clock.today(), LocalTime.of(18, 0))
        settings.setDentistDate(clock.today().plusDays(4))
        deliverReminder(context, c, ReminderKind.DENTIST, clock.now())
        assertTrue(manager.allNotifications.isEmpty())
        settings.setDentistDate(clock.today().plusDays(3))
        settings.setDentistReminderEnabled(false)
        deliverReminder(context, c, ReminderKind.DENTIST, clock.now())
        assertTrue(manager.allNotifications.isEmpty())
        settings.setDentistReminderEnabled(true)
        settings.setMaintenanceMode(true)
        assertNull(settings.current().reminderSchedule().dentistDate)
        deliverReminder(context, c, ReminderKind.DENTIST, clock.now())
        assertTrue(manager.allNotifications.isEmpty())
        settings.setMaintenanceMode(false)
        deliverReminder(context, c, ReminderKind.DENTIST, clock.now())
        assertEquals(1, manager.allNotifications.size)
    }

    @Test fun dentistConfirmationIsPinProtectedIdempotentAndCappedAtNinetyDays() = runBlocking {
        val settings = c.settingsRepository
        val proxy = c.parentSettings
        val first = clock.today()
        assertTrue(runCatching { proxy.setDentistDate(first) }.exceptionOrNull() is ParentAccessDeniedException)
        assertTrue(runCatching { proxy.confirmDentistVisit(first) }.exceptionOrNull() is ParentAccessDeniedException)
        settings.setPin("2468")
        assertEquals(GateResult.Granted, proxy.unlock("2468"))
        proxy.setDentistDate(first.plusDays(1))
        assertEquals(DentistConfirmation.UNAVAILABLE, proxy.confirmDentistVisit(first.plusDays(1)))
        proxy.setDentistDate(first)
        val confirmations = List(2) { async(Dispatchers.IO) { proxy.confirmDentistVisit(first) } }.awaitAll()
        assertEquals(1, confirmations.count { it == DentistConfirmation.REWARDED })
        assertNull(settings.current().dentistDate)
        assertEquals(150, c.economyRepository.balance())

        // Rescheduling the same date never produces another confirmation.
        proxy.setDentistDate(first)
        assertEquals(DentistConfirmation.CONFIRMED, proxy.confirmDentistVisit(first))
        assertEquals(1, db.ledgerDao().all().size)

        clock.setLocal(first.plusDays(89).atTime(8, 0))
        proxy.setDentistDate(clock.today())
        assertEquals(DentistConfirmation.CONFIRMED, proxy.confirmDentistVisit(clock.today()))
        clock.setLocal(first.plusDays(90).atTime(8, 0))
        proxy.setDentistDate(clock.today())
        assertEquals(DentistConfirmation.REWARDED, proxy.confirmDentistVisit(clock.today()))
        assertEquals(listOf(150, 0, 150), db.ledgerDao().all().map { it.amount })

        proxy.setDentistDate(clock.today().plusDays(7))
        proxy.setDentistReminderEnabled(false)
        assertFalse(settings.current().dentistReminderEnabled)
        proxy.deleteAllData()
        assertNull(settings.current().dentistDate)
        assertTrue(settings.current().dentistReminderEnabled)
        assertTrue(db.ledgerDao().all().isEmpty())
    }

    @Test fun balanceFlowFollowsLedger() = runBlocking {
        c.economyRepository.balance.test {
            assertEquals(0, awaitItem())
            c.economyRepository.post(25, LedgerReason.STREAK_BONUS, "x")
            assertEquals(25, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test fun purchaseRequiresFundsAndAllowsEquippingOnlyOwnedItems() = runBlocking {
        val crown = ShopCatalog.item("crown_cvijece")!!
        c.economyRepository.post(199, LedgerReason.QUIZ, "seed")
        assertEquals(PurchaseResult.NotEnough(1), c.shopRepository.purchase(crown))
        assertTrue(c.shopRepository.owned.first().isEmpty())
        assertEquals(1, db.ledgerDao().all().size)

        c.economyRepository.post(1, LedgerReason.QUIZ, "seed2")
        assertEquals(PurchaseResult.Purchased, c.shopRepository.purchase(crown))
        assertEquals(setOf(crown.id), c.shopRepository.owned.first())
        assertEquals(0, c.economyRepository.balance())
        assertEquals(PurchaseResult.AlreadyOwned, c.shopRepository.purchase(crown))
        assertEquals(0, c.economyRepository.balance())

        assertFalse(c.shopRepository.equip(ShopCatalog.item("crown_klasicna")!!))
        assertTrue(c.shopRepository.equip(crown))
        assertEquals(crown.id, c.shopRepository.loadout.first().slot(CosmeticCategory.CROWN).item?.id)
    }

    @Test fun failedOwnershipInsertRollsBackPurchaseDebitAndAllowsRetry() = runBlocking {
        val item = ShopCatalog.item("crown_cvijece")!!
        c.economyRepository.post(item.price, LedgerReason.QUIZ, "seed")
        val sqlite = withContext(Dispatchers.IO) { db.openHelper.writableDatabase }
        withContext(Dispatchers.IO) {
            sqlite.execSQL(
                "CREATE TRIGGER reject_owned_item BEFORE INSERT ON owned_item " +
                    "BEGIN SELECT RAISE(ABORT, 'test ownership failure'); END",
            )
        }

        val failure = runCatching { c.shopRepository.purchase(item) }.exceptionOrNull()
        assertTrue("Expected the ownership trigger to abort the purchase: $failure",
            failure is SQLiteConstraintException && failure.message.orEmpty().contains("test ownership failure"))
        assertEquals(item.price, c.economyRepository.balance())
        assertTrue(c.shopRepository.owned.first().isEmpty())

        withContext(Dispatchers.IO) { sqlite.execSQL("DROP TRIGGER reject_owned_item") }
        assertEquals(PurchaseResult.Purchased, c.shopRepository.purchase(item))
        assertEquals(0, c.economyRepository.balance())
        assertEquals(setOf(item.id), c.shopRepository.owned.first())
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

    @Test fun mondayEarlyMorningBelongsToSundayEveningForRewardsAndTasks() = runBlocking {
        assertEquals(100, brush("2026-12-06T20:00").reward)
        assertEquals(0, brush("2026-12-07T01:00").reward)
        val sundayWeek = c.weeklyTaskRepository.weekActivity(LocalDate.parse("2026-11-30"))
        val mondayWeek = c.weeklyTaskRepository.weekActivity(LocalDate.parse("2026-12-07"))
        assertEquals(2, sundayWeek.sessions.size)
        assertEquals(0, mondayWeek.sessions.size)
        assertEquals("2026-W50", c.weeklyTaskRepository.state.first().weekId)
    }

    @Test fun dashboardKeepsMorningAndEveningSeparateAcrossMidnight() = runBlocking {
        brush("2026-12-03T08:00")
        clock.setLocal(LocalDateTime.parse("2026-12-03T14:00"))
        val openEvening = c.brushingRepository.observeSlots().first()
        assertTrue(openEvening.canBrushNow)
        assertEquals(mapOf(Slot.MORNING to 100), openEvening.today)

        brush("2026-12-03T20:00")
        clock.setLocal(LocalDateTime.parse("2026-12-04T01:00"))
        val overnight = c.brushingRepository.observeSlots().first()
        assertTrue(overnight.overnight)
        assertFalse(overnight.canBrushNow)
        assertEquals(mapOf(Slot.EVENING to 100), overnight.today)
        assertEquals(Slot.entries.toSet(), overnight.week[3])

        clock.setLocal(LocalDateTime.parse("2026-12-04T04:00"))
        val nextMorning = c.brushingRepository.observeSlots().first()
        assertTrue(nextMorning.canBrushNow)
        assertTrue(nextMorning.today.isEmpty())
    }

    @Test fun firstBrushingAfterABreakClearsTheDashboardCard() = runBlocking {
        brush("2026-12-01T08:00")
        clock.setLocal(LocalDateTime.parse("2026-12-03T08:00"))
        assertTrue(c.streakRepair.pendingDashboardBreak()?.repairableByChild == true)
        brush("2026-12-03T08:00")
        assertNull(c.streakRepair.pendingDashboardBreak())
        clock.setLocal(LocalDateTime.parse("2026-12-04T00:01"))
        assertTrue(c.streakRepair.restartedOn(LocalDate.parse("2026-12-03")))
    }

    @Test fun movingWestPreservesTheStreakDaysStoredInZagreb() = runBlocking {
        brush("2026-03-28T20:00")
        val sunday = LocalDate.of(2026, 3, 29)
        assertEquals(0, brush("2026-03-29T00:01").reward)

        clock.zoneId = ZoneId.of("America/Los_Angeles")
        brush("2026-03-30T08:00")

        val recorded = c.brushingRepository.sessionsBetween(sunday, sunday).single()
        assertEquals(ZAGREB, recorded.zoneId)
        assertEquals(sunday, recorded.localDate)
        assertEquals(sunday.minusDays(1), recorded.startedAt.atZone(clock.zoneId).toLocalDate())
        assertEquals(3, c.brushingRepository.streak.first().current)
    }

    @Test fun seededEconomySequencesPreserveLedgerOwnershipAndRepairInvariants() = runBlocking {
        val random = Random(0xB205)
        val wallet = c.economyRepository
        val items = ShopCatalog.forSale.filter { it.price <= 1_000 }
        // Each cycle offers an actual one-day break. Shuffling operations varies the
        // available balance at repair/purchase time while retaining a reproducible trace.
        val expectedOwned = mutableSetOf<String>()
        val expectedCredits = mutableMapOf<String, Int>()
        var successfulRepairs = 0
        var rejectedRepairs = 0
        var rejectedPurchases = 0
        repeat(24) { cycle ->
            val start = LocalDate.of(2026, 12, 3).plusDays(cycle * 3L)
            brush("${start}T08:00")
            val today = start.plusDays(2)
            clock.setLocal(today)
            repeat(2) {
                for (operation in (0..2).shuffled(random)) {
                    val before = wallet.balance()
                    val rowsBefore = db.ledgerDao().all()
                    when (operation) {
                        0 -> {
                            val key = "generated-earn:${random.nextInt(16)}"
                            val amount = random.nextInt(75, 401)
                            val fresh = key !in expectedCredits
                            assertEquals(fresh, wallet.post(amount, LedgerReason.QUIZ, key))
                            if (fresh) expectedCredits[key] = amount
                            assertEquals(before + if (fresh) amount else 0, wallet.balance())
                        }
                        1 -> {
                            val item = items.random(random)
                            val expected = when {
                                item.id in expectedOwned -> PurchaseResult.AlreadyOwned
                                before < item.price -> PurchaseResult.NotEnough(item.price - before)
                                else -> PurchaseResult.Purchased
                            }
                            assertEquals(expected, c.shopRepository.purchase(item))
                            if (expected == PurchaseResult.Purchased) {
                                expectedOwned += item.id
                                assertEquals(before - item.price, wallet.balance())
                            } else {
                                if (expected is PurchaseResult.NotEnough) rejectedPurchases++
                                assertEquals(rowsBefore, db.ledgerDao().all())
                            }
                        }
                        else -> {
                            val repairsBefore = db.brushingDao().repairs()
                            val yesterday = today.minusDays(1).toString()
                            val alreadyRepaired = repairsBefore.any { it.localDate == yesterday }
                            val result = c.streakRepair.repairPaid()
                            if (!alreadyRepaired && before >= 200) {
                                assertTrue(result is RepairResult.Repaired)
                                assertEquals(before - 200, wallet.balance())
                                assertEquals(repairsBefore.size + 1, db.brushingDao().repairs().size)
                                assertTrue(db.brushingDao().repairs().any { it.localDate == yesterday })
                                successfulRepairs++
                            } else {
                                assertFalse(result is RepairResult.Repaired)
                                assertEquals(rowsBefore, db.ledgerDao().all())
                                assertEquals(repairsBefore, db.brushingDao().repairs())
                                rejectedRepairs++
                            }
                        }
                    }
                    val entries = db.ledgerDao().all()
                    assertEquals(entries.sumOf { it.amount }, wallet.balance())
                    assertTrue(wallet.balance() >= 0)
                    assertEquals(entries.size, entries.map { it.refKey }.toSet().size)
                    assertEquals(expectedOwned, c.shopRepository.owned.first() - ShopCatalog.earned.map { it.id }.toSet())
                    assertEquals(expectedCredits, entries.filter { it.refKey?.startsWith("generated-earn:") == true }
                        .associate { it.refKey!! to it.amount })
                }
            }
        }
        assertTrue(successfulRepairs > 0 && rejectedRepairs > 0 && rejectedPurchases > 0 && expectedOwned.isNotEmpty())
    }

    @Test fun clearAllDataWipesEveryTableSettingsAndPinAttemptsAndCancelsReminders() = runBlocking {
        val date = LocalDate.parse("2026-12-03")
        val item = ShopCatalog.item("crown_cvijece")!!
        c.profileRepository.save("Ana", 2018)
        brush("${date}T08:00")
        c.economyRepository.post(500, LedgerReason.BRUSHING, "seed")
        assertEquals(PurchaseResult.Purchased, c.shopRepository.purchase(item))
        assertTrue(c.shopRepository.equip(item))
        val level = c.quizRepository.levelOrder().first()
        assertTrue(c.quizActivity.execute(QuizInput(level, 5, 5)) is ActivityResult.Done)
        c.weeklyTaskRepository.recordFoodLookup("apple", date, clock.now())
        assertTrue(c.weeklyTaskRepository.recordClaim("2026-W49", WeeklyTaskType.entries.first(), clock.now()))
        assertTrue(c.brushingRepository.recordParentRepair(date.minusDays(1), clock.now()))
        db.brushingDao().insertAck(StreakBreakAckEntity(date.minusDays(2).toString()))
        c.settingsRepository.setPin("1234")
        c.settingsRepository.setOnboardingDone(handoffPending = true)
        c.settingsRepository.setTutorialDone()
        c.settingsRepository.setDuration(3)
        c.settingsRepository.setMorningReminder(LocalTime.of(9, 15))
        c.settingsRepository.setEveningReminder(LocalTime.of(19, 45))
        c.settingsRepository.setCelebratedLevel(3)
        c.settingsRepository.unlockGolden()
        c.settingsRepository.setBrushingSound(false)
        c.settingsRepository.setBrushingVoice(false)
        c.settingsRepository.setProBrushing(true)
        c.settingsRepository.setBedtimeEnding(false)
        c.settingsRepository.setMorningReminderEnabled(false)
        c.settingsRepository.setEveningReminderEnabled(false)
        c.settingsRepository.setDentistDate(date)
        c.settingsRepository.setDentistReminderEnabled(false)
        c.settingsRepository.setMaintenanceMode(true)
        c.settingsRepository.setSavingsGoal("cape_zeleni")
        c.settingsRepository.setDiplomaSeen()
        c.settingsRepository.setAvatarHintShown()
        assertTrue(c.settingsRepository.claimTimerSideHint())
        assertTrue(c.shopRepository.claimFirstDayGift("cape_plavi"))
        assertEquals(15, c.quizRepository.finishDaily(date, 15, c.economyRepository))
        assertEquals(GateResult.Granted, c.parentSettings.unlock("1234"))
        assertEquals(DentistConfirmation.REWARDED, c.parentSettings.confirmDentistVisit(date))
        c.parentSettings.endSession()
        repeat(5) { c.parentSettings.unlock("0000") }
        assertTrue(c.parentSettings.lockoutSecondsLeft() > 0)
        assertTrue(c.settingsRepository.load() != PinAttempts())

        c.clearAllData()

        assertNull(c.profileRepository.get())
        assertTrue(c.brushingRepository.sessionsBetween(date.minusDays(2), date).isEmpty())
        assertEquals(0, c.brushingRepository.brushedDays.first())
        assertTrue(c.brushingRepository.repairs().isEmpty())
        assertTrue(c.brushingRepository.acknowledgedBreaks().isEmpty())
        assertTrue(db.ledgerDao().all().isEmpty())
        assertNull(c.quizRepository.result(level))
        assertTrue(db.quizDao().attemptsBetween(date.toString(), date.toString()).isEmpty())
        assertTrue(c.weeklyTaskRepository.weekActivity(date.minusDays(3)).foodsViewed.isEmpty())
        assertTrue(c.weeklyTaskRepository.claimedTasks("2026-W49").isEmpty())
        assertTrue(c.shopRepository.owned.first().isEmpty())
        assertTrue(db.shopDao().observeEquipped().first().isEmpty())
        assertEquals(AppSettings(), c.settingsRepository.current())
        assertEquals(PinAttempts(), c.settingsRepository.load())
        assertTrue(store.data.first().asMap().isEmpty())
        assertEquals(0L, c.parentSettings.lockoutSecondsLeft())
        assertFalse(c.settingsRepository.verify("1234"))
        assertEquals(1, cancelledReminders)

        c.settingsRepository.setPin("2468")
        assertEquals(GateResult.Wrong(4), c.parentSettings.unlock("0000"))
        assertEquals(GateResult.Granted, c.parentSettings.unlock("2468"))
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

    @Test fun brushedDaysCountEveryDayWithACompletedBrushingAndNeverDrop() = runBlocking {
        brush("2026-12-01T08:00")
        brush("2026-12-01T20:00")
        brush("2026-12-03T08:00") // 2 Dec missed: the streak breaks, the journey doesn't
        clock.setLocal(LocalDateTime.parse("2026-12-04T08:00"))
        val start = clock.now()
        c.brushingActivity.execute(TimerResult(start, start.plusSeconds(30), 30, 1, false))
        assertEquals(2, c.brushingRepository.brushedDays.first())
        assertEquals(2, Journey.progress(c.brushingRepository.brushedDays.first()).brushedDays)
    }

    @Test fun brushedDayRewardsAreGrantedOnceAtTheirThresholdAndNeverSold() = runBlocking {
        val day = LocalDateTime.parse("2026-11-01T08:00")
        repeat(6) { brush(day.plusDays(it.toLong()).toString()) }
        assertTrue(c.shopRepository.owned.first().isEmpty())
        brush(day.plusDays(6).toString()) // 7th brushed day: the observer grants Žuti pojas
        assertEquals(setOf("belt_zuti"), c.shopRepository.owned.first())
        assertEquals(PurchaseResult.AlreadyOwned, c.shopRepository.purchase(ShopCatalog.item("belt_zuti")!!))
        c.economyRepository.post(5_000, LedgerReason.QUIZ, "seed")
        val balance = c.economyRepository.balance()
        assertEquals(PurchaseResult.NotForSale, c.shopRepository.purchase(ShopCatalog.item("belt_zeleni")!!))
        assertEquals(balance, c.economyRepository.balance())

        // App start and repeats are idempotent; every threshold reached is granted.
        c.grantEarnedRewards()
        c.shopRepository.grantEarnedRewards(66)
        c.shopRepository.grantEarnedRewards(66)
        assertEquals(setOf("belt_zuti", "belt_zeleni", "belt_plavi", "fx_zvjezdana_aura"), c.shopRepository.owned.first())
        assertTrue(ShopCatalog.earned.none { it in ShopCatalog.forSale })
        assertTrue(c.shopRepository.equip(ShopCatalog.item("belt_plavi")!!))
    }

    @Test fun dailySwipeNeedsASolvedLevelAndPaysOncePerDay() = runBlocking {
        val today = clock.now().atZone(clock.zone()).toLocalDate()
        assertNull(c.quizRepository.dailySwipe(today))
        c.profileRepository.save("Ana", 2015)
        val level = c.quizRepository.levelOrder().first()
        assertTrue(c.quizActivity.execute(QuizInput(level, 5, 5)) is ActivityResult.Done)
        val cards = c.quizRepository.dailySwipe(today)!!
        assertEquals(QuizRepository.DAILY_CARDS, cards.size)
        assertEquals(cards, c.quizRepository.dailySwipe(today)) // fixed for the day
        // Only clear cases, at least two of each side.
        assertTrue(cards.all { it.score >= 7 || it.score <= 3 })
        assertTrue(cards.count { it.score >= 7 } >= 2 && cards.count { it.score <= 3 } >= 2)
        assertFalse(c.quizRepository.dailyPlayed(today).first())
        val before = c.economyRepository.balance()
        assertEquals(12, c.quizRepository.finishDaily(today, 4 * RewardRules.DAILY_SWIPE_CARD, c.economyRepository))
        assertEquals(0, c.quizRepository.finishDaily(today, 15, c.economyRepository))
        assertEquals(before + 12, c.economyRepository.balance())
        assertTrue(c.quizRepository.dailyPlayed(today).first())
        assertNull(c.quizRepository.dailySwipe(today))
        // Started before midnight: still paid, once, for yesterday, never above the cap. Older days pay nothing.
        assertEquals(RewardRules.DAILY_MAX, c.quizRepository.finishDaily(today.minusDays(1), 99, c.economyRepository))
        assertEquals(0, c.quizRepository.finishDaily(today.minusDays(1), 15, c.economyRepository))
        assertEquals(0, c.quizRepository.finishDaily(today.minusDays(2), 15, c.economyRepository))
    }
}
