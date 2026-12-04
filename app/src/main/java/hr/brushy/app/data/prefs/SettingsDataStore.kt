package hr.brushy.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.time.LocalDate
import java.time.LocalTime

val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Preference keys (the only DataStore in the app). */
object SettingsKeys {
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PIN_SALT = stringPreferencesKey("pin_salt")
    /** Which [hr.brushy.app.data.repo.PinHasher] made PIN_HASH; absent = legacy plain SHA-256. */
    val PIN_ALGO = stringPreferencesKey("pin_algo")
    val PIN_FAILURES = intPreferencesKey("pin_failures")
    val PIN_LOCKOUTS = intPreferencesKey("pin_lockouts")
    val PIN_LOCKED_UNTIL = longPreferencesKey("pin_locked_until_elapsed")
    val PIN_LOCK_BOOT = intPreferencesKey("pin_lock_boot")
    val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    val BRUSHING_SOUND = booleanPreferencesKey("brushing_sound")
    val PRO_BRUSHING = booleanPreferencesKey("pro_brushing")
    val BEDTIME_ENDING = booleanPreferencesKey("bedtime_ending")
    val BRUSHING_VOICE = booleanPreferencesKey("brushing_voice")
    val DURATION_MIN = intPreferencesKey("duration_min")
    /** Minutes after midnight. */
    val MORNING_REMINDER = intPreferencesKey("morning_reminder")
    val EVENING_REMINDER = intPreferencesKey("evening_reminder")
    val MORNING_REMINDER_ENABLED = booleanPreferencesKey("morning_reminder_enabled")
    val EVENING_REMINDER_ENABLED = booleanPreferencesKey("evening_reminder_enabled")
    val DENTIST_DATE = longPreferencesKey("dentist_date")
    val DENTIST_REMINDER_ENABLED = booleanPreferencesKey("dentist_reminder_enabled")
    val TIMER_SIDE_HINT_SHOWN = booleanPreferencesKey("timer_side_hint_shown")
    val TUTORIAL_DONE = booleanPreferencesKey("tutorial_done")
    val HANDOFF_PENDING = booleanPreferencesKey("handoff_pending")
    val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    val GOLDEN_UNLOCKED = booleanPreferencesKey("golden_unlocked")
    val CELEBRATED_LEVEL = intPreferencesKey("celebrated_level")
    /** Store item id the child saves toward ("Štedim za…"). */
    val SAVINGS_GOAL = stringPreferencesKey("savings_goal")
    val DIPLOMA_SEEN = booleanPreferencesKey("diploma_seen")
    /** The Dom avatar bounced once to show it opens Moj Brushy. */
    val AVATAR_HINT_SHOWN = booleanPreferencesKey("avatar_hint_shown")
    /** "Čuvar osmijeha" after the diploma; parent-only. */
    val MAINTENANCE_MODE = booleanPreferencesKey("maintenance_mode")
}

data class AppSettings(
    val durationMin: Int = 2,
    val morningReminder: LocalTime = LocalTime.of(8, 0),
    val eveningReminder: LocalTime = LocalTime.of(20, 0),
    val tutorialDone: Boolean = false,
    val onboardingDone: Boolean = false,
    val goldenUnlocked: Boolean = false,
    val celebratedLevel: Int = 1,
    val savingsGoal: String? = null,
    val hasPin: Boolean = false,
    val brushingSound: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val bedtimeEnding: Boolean = true,
    val brushingVoice: Boolean = true,
    val proBrushing: Boolean = false,
    val handoffPending: Boolean = false,
    val morningReminderEnabled: Boolean = true,
    val eveningReminderEnabled: Boolean = true,
    val dentistDate: LocalDate? = null,
    val dentistReminderEnabled: Boolean = true,
    val diplomaSeen: Boolean = false,
    val avatarHintShown: Boolean = false,
    val maintenanceMode: Boolean = false,
)
