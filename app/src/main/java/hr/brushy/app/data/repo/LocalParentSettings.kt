package hr.brushy.app.data.repo

import hr.brushy.app.domain.parent.CalendarDay
import hr.brushy.app.domain.parent.ParentSettings
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.domain.streak.RepairResult
import hr.brushy.app.domain.streak.StreakRepairService
import hr.brushy.app.reminders.ReminderScheduler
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
    private val wipe: suspend () -> Unit,
) : ParentSettings {
    override suspend fun setBrushingSound(enabled: Boolean) = settings.setBrushingSound(enabled)
    override suspend fun setBedtimeEnding(enabled: Boolean) = settings.setBedtimeEnding(enabled)
    override suspend fun setMaintenanceMode(enabled: Boolean) = settings.setMaintenanceMode(enabled)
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

    override suspend fun changePin(oldPin: String, newPin: String): Boolean {
        if (!PinRules.isWellFormed(newPin) || !settings.verify(oldPin)) return false
        settings.setPin(newPin)
        return true
    }

    override suspend fun approveMissedDay(date: LocalDate): RepairResult = repairs.repairByParent(date)

    override suspend fun calendar(month: YearMonth): List<CalendarDay> = brushing.calendar(month)

    override suspend fun deleteAllData() = wipe()

    private suspend fun reschedule() = settings.current().let { reminders.schedule(it.morningReminder, it.eveningReminder) }
}
