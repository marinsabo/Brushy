package hr.brushy.app.data.repo

import hr.brushy.app.core.time.Clock
import hr.brushy.app.core.time.today
import hr.brushy.app.domain.journey.Journey
import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.DentistConfirmation
import hr.brushy.app.domain.parent.ParentSettings
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.streak.StreakRepairService
import hr.brushy.app.reminders.ReminderScheduler
import hr.brushy.app.reminders.reminderSchedule
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

/**
 * Real subject behind `ParentSettingsProxy`. Never hand this to UI directly — use
 * `AppContainer.parentSettings` (the proxy).
 */
class LocalParentSettings(
    private val settings: SettingsRepository,
    private val brushing: BrushingRepository,
    private val repairs: StreakRepairService,
    private val reminders: ReminderScheduler,
    private val economy: EconomyRepository,
    private val clock: Clock,
    private val wipe: suspend () -> Unit,
    private val onRewarded: suspend () -> Unit = {},
) : ParentSettings {
    override suspend fun setHapticsEnabled(enabled: Boolean) = settings.setHapticsEnabled(enabled)

    override suspend fun setBrushingSound(enabled: Boolean) = settings.setBrushingSound(enabled)
    override suspend fun setProBrushing(enabled: Boolean) = settings.setProBrushing(enabled)
    override suspend fun setBedtimeEnding(enabled: Boolean) = settings.setBedtimeEnding(enabled)
    override suspend fun setMaintenanceMode(enabled: Boolean) {
        if (enabled && !Journey.progress(brushing.brushedDays.first()).diplomaEarned) return
        settings.setMaintenanceMode(enabled)
        reschedule()
    }
    override suspend fun setBrushingVoice(enabled: Boolean) = settings.setBrushingVoice(enabled)
    override suspend fun setBrushingDuration(minutes: Int) = settings.setDuration(minutes)

    override suspend fun setMorningReminder(time: LocalTime) {
        settings.setMorningReminder(time)
        reschedule()
    }

    override suspend fun setEveningReminder(time: LocalTime) {
        settings.setEveningReminder(time)
        reschedule()
    }

    override suspend fun setMorningReminderEnabled(enabled: Boolean) {
        settings.setMorningReminderEnabled(enabled)
        reschedule()
    }

    override suspend fun setEveningReminderEnabled(enabled: Boolean) {
        settings.setEveningReminderEnabled(enabled)
        reschedule()
    }

    override suspend fun setDentistDate(date: LocalDate?) {
        if (date != null && date < clock.today()) return
        settings.setDentistDate(date)
        reschedule()
    }

    override suspend fun setDentistReminderEnabled(enabled: Boolean) {
        settings.setDentistReminderEnabled(enabled)
        reschedule()
    }

    override suspend fun confirmDentistVisit(date: LocalDate): DentistConfirmation {
        if (settings.current().dentistDate != date || date > clock.today()) return DentistConfirmation.UNAVAILABLE
        val result = economy.confirmDentistVisit(date)
        settings.setDentistDate(null)
        reschedule()
        if (result == DentistConfirmation.REWARDED) onRewarded()
        return result
    }

    override suspend fun changePin(oldPin: String, newPin: String): Boolean {
        if (!PinRules.isWellFormed(newPin) || !settings.verify(oldPin)) return false
        settings.setPin(newPin)
        return true
    }

    override suspend fun approveMissedDay(date: LocalDate): RepairResult = repairs.repairByParent(date)

    override suspend fun calendar(month: YearMonth): List<CalendarDay> = brushing.calendar(month)

    override suspend fun deleteAllData() = wipe()

    private suspend fun reschedule() = settings.current().let { reminders.schedule(it.reminderSchedule()) }
}
