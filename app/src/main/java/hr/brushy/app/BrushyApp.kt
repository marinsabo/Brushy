package hr.brushy.app

import android.app.Application
import hr.brushy.app.reminders.launchReminderSync
import kotlinx.coroutines.launch

class BrushyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // A level reached just before the app was killed is still celebrated.
        container.appScope.launch { container.progression.refresh() }
        // Reminders follow the settings (times, onboarding done / data wiped), observed once.
        container.appScope.launchReminderSync(container.settingsRepository.settings, container.reminderScheduler)
    }
}
