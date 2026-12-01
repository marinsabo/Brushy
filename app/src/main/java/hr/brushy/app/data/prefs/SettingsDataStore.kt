package hr.brushy.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalTime

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Preference keys (the only DataStore in the app). */
object SettingsKeys {
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    val DURATION_MIN = intPreferencesKey("duration_min")
    /** Minutes after midnight. */
    val MORNING_REMINDER = intPreferencesKey("morning_reminder")
    val EVENING_REMINDER = intPreferencesKey("evening_reminder")
    val TUTORIAL_DONE = booleanPreferencesKey("tutorial_done")
    val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    val GOLDEN_UNLOCKED = booleanPreferencesKey("golden_unlocked")
    val CELEBRATED_LEVEL = intPreferencesKey("celebrated_level")
}

data class AppSettings(
    val durationMin: Int = 2,
    val morningReminder: LocalTime = LocalTime.of(8, 0),
    val eveningReminder: LocalTime = LocalTime.of(20, 0),
    val tutorialDone: Boolean = false,
    val onboardingDone: Boolean = false,
    val goldenUnlocked: Boolean = false,
    val celebratedLevel: Int = 1,
    val hasPin: Boolean = false,
)
