package hr.brushy.app

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import hr.brushy.app.reminders.launchReminderSync
import kotlinx.coroutines.launch

class BrushyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.withBrushyLocale())
    }

    override fun onCreate() {
        super.onCreate()
        applyBrushyLocale()
        container = AppContainer(this)
        // A level reached just before the app was killed is still celebrated.
        container.appScope.launch { container.progression.refresh() }
        // Brushed-day rewards reached before this version (or before a crash) are granted.
        container.appScope.launch { container.grantEarnedRewards() }
        // Reminders follow the settings (times, onboarding done / data wiped), observed once.
        container.appScope.launchReminderSync(container.settingsRepository.settings, container.reminderScheduler)
        // A lockout survives restarts; load it before the gate can be opened.
        container.appScope.launch { container.parentSettings.restore() }
        // Leaving the app (home, recents, screen off) ends the parent session: a child picking up
        // the phone never lands in an unlocked panel.
        ProcessLifecycleOwner.get().lifecycle.addObserver(LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) container.parentSettings.endSession()
        })
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyBrushyLocale()
    }
}
