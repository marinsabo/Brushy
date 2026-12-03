package hr.brushy.app.feature

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.AppContainer
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.feature.onboarding.ChildFormState
import hr.brushy.app.feature.onboarding.OnboardingViewModel
import hr.brushy.app.reminders.ReminderSchedule
import hr.brushy.app.reminders.ReminderScheduler
import hr.brushy.app.testing.FakeClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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
import java.time.LocalDateTime
import java.time.LocalTime

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(AndroidJUnit4::class)
class OnboardingViewModelTest {
    @get:Rule val tmp = TemporaryFolder()

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val clock = FakeClock.at(LocalDateTime.parse("2026-12-03T08:00"))
    private val storeScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val scheduled = mutableListOf<Pair<LocalTime?, LocalTime?>>()
    private lateinit var db: BrushyDatabase
    private lateinit var c: AppContainer
    private lateinit var vm: OnboardingViewModel

    @Before fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        db = BrushyDatabase.inMemory(context)
        val store = PreferenceDataStoreFactory.create(scope = storeScope) { tmp.newFile("settings.preferences_pb") }
        val reminders = object : ReminderScheduler {
            override fun schedule(schedule: ReminderSchedule) { scheduled += schedule.morning to schedule.evening }
            override fun cancelAll() = Unit
        }
        c = AppContainer(context, clock, db, store, reminders)
        vm = OnboardingViewModel(c.settingsRepository, c.profileRepository, c.reminderScheduler, c.clock)
    }

    @After fun tearDown() {
        db.close()
        storeScope.cancel()
        Dispatchers.resetMain()
    }

    private fun typePin(pin: String) = pin.forEach(vm::pinDigit)
    private fun typeConfirm(pin: String) = pin.forEach(vm::confirmDigit)

    @Test fun pinSetupStopsAtFourDigitsAndBackspaceWorks() {
        typePin("12345")
        assertEquals("1234", vm.pin.value.first)
        assertTrue(vm.pin.value.firstComplete)
        vm.pinBackspace()
        assertEquals("123", vm.pin.value.first)
        assertFalse(vm.pin.value.firstComplete)
    }

    @Test fun mismatchClearsConfirmationAndShowsError() = runBlocking {
        typePin("1234")
        vm.startPinConfirm()
        typeConfirm("4321")
        val s = vm.pin.value
        assertEquals("", s.confirm)
        assertEquals(1, s.mismatches)
        assertTrue(s.showMismatch)
        assertFalse(s.saved)
        assertFalse(c.settingsRepository.current().hasPin)
        // Typing again hides the error.
        vm.confirmDigit('1')
        assertFalse(vm.pin.value.showMismatch)
    }

    @Test fun matchingPinIsStoredHashed() = runBlocking {
        typePin("2580")
        vm.startPinConfirm()
        typeConfirm("2580")
        withTimeout(5_000) { vm.pin.first { it.saved } }
        assertTrue(c.settingsRepository.verify("2580"))
        assertFalse(c.settingsRepository.verify("0000"))
    }

    @Test fun returningToSetupStartsOver() {
        typePin("1234")
        vm.startPinConfirm()
        typeConfirm("12")
        vm.startPinSetup()
        assertEquals("", vm.pin.value.first)
        assertEquals("", vm.pin.value.confirm)
    }

    @Test fun nameValidation() {
        fun ok(name: String) = ChildFormState(name = name, birthYear = "2018", termsAccepted = true, currentYear = 2026)
        assertEquals("Ana", ok("  Ana ").normalizedName)
        assertEquals("Ana-Marija Horvat", ok("Ana-Marija Horvat").normalizedName)
        assertEquals("Đurđica", ok("Đurđica").normalizedName)
        assertNull(ok("").normalizedName)
        assertNull(ok("   ").normalizedName)
        assertNull(ok("Ana3").normalizedName)
        assertNull(ok("A".repeat(21)).normalizedName)
        assertTrue(ok("Ana3").nameError)
        assertFalse(ok("").nameError)
        assertFalse(ok("Ana3").canSave)
    }

    @Test fun nameLengthIsMeasuredAfterTrimmingTheFullInput() {
        vm.setName(" ".repeat(30) + "Ana")
        assertEquals("Ana", vm.child.value.normalizedName)
        vm.setName("Ana" + " ".repeat(30) + "1")
        assertNull(vm.child.value.normalizedName)
    }

    @Test fun birthYearValidation() {
        fun s(year: String) = ChildFormState(name = "Ana", birthYear = year, termsAccepted = true, currentYear = 2026)
        assertTrue(s("2010").yearValid)
        assertTrue(s("2026").yearValid)
        assertFalse(s("2009").yearValid)
        assertFalse(s("2027").yearValid)
        assertFalse(s("+999").yearValid)
        assertFalse(s("20x6").yearValid)
        assertFalse(s("201").yearValid)
        assertFalse(s("201").yearError) // incomplete → no error yet
        assertTrue(s("2009").yearError)
        assertEquals(2026, vm.child.value.currentYear) // from the injected clock
    }

    @Test fun birthYearKeypadAcceptsFourDigitsOnly() {
        assertFalse(vm.child.value.yearActive)
        vm.setYearActive(true)
        "20189".forEach(vm::yearDigit)
        assertEquals("2018", vm.child.value.birthYear)
        assertTrue(vm.child.value.yearActive) // Back dismisses the keypad before leaving the form
        vm.yearBackspace()
        assertEquals("201", vm.child.value.birthYear)
    }

    @Test fun termsAreRequired() {
        vm.setName("Ana")
        "2018".forEach(vm::yearDigit)
        assertFalse(vm.child.value.canSave)
        vm.setTermsAccepted(true)
        assertTrue(vm.child.value.canSave)
    }

    @Test fun invalidFormIsNotSaved() = runBlocking {
        vm.setName("Ana")
        "2005".forEach(vm::yearDigit)
        vm.setTermsAccepted(true)
        vm.saveChild()
        assertFalse(vm.child.value.saved)
        assertNull(c.profileRepository.get())
    }

    @Test fun validFormSavesTrimmedProfile() = runBlocking {
        vm.setName("  Ana ")
        "2018".forEach(vm::yearDigit)
        vm.setTermsAccepted(true)
        vm.saveChild()
        withTimeout(5_000) { vm.child.first { it.saved } }
        val profile = c.profileRepository.get()!!
        assertEquals("Ana", profile.name)
        assertEquals(2018, profile.birthYear)
    }

    @Test fun remindersScheduledWithDefaults() = runBlocking {
        vm.scheduleReminders()
        assertEquals(listOf(LocalTime.of(8, 0) to LocalTime.of(20, 0)), scheduled)
    }
}
