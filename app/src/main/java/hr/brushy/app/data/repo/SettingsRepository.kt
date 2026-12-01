package hr.brushy.app.data.repo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import hr.brushy.app.data.prefs.AppSettings
import hr.brushy.app.data.prefs.SettingsKeys
import hr.brushy.app.domain.events.ProgressionStore
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.domain.parent.PinVerifier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalTime

/**
 * App settings over DataStore. The PIN is stored only as a salted SHA-256 hash.
 * Parent-only setters are reached through `ParentSettingsProxy`, not directly from child screens.
 */
class SettingsRepository(private val store: DataStore<Preferences>) : ProgressionStore, PinVerifier {

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            durationMin = p[SettingsKeys.DURATION_MIN] ?: 2,
            morningReminder = p[SettingsKeys.MORNING_REMINDER]?.let(::timeOf) ?: LocalTime.of(8, 0),
            eveningReminder = p[SettingsKeys.EVENING_REMINDER]?.let(::timeOf) ?: LocalTime.of(20, 0),
            tutorialDone = p[SettingsKeys.TUTORIAL_DONE] ?: false,
            onboardingDone = p[SettingsKeys.ONBOARDING_DONE] ?: false,
            goldenUnlocked = p[SettingsKeys.GOLDEN_UNLOCKED] ?: false,
            celebratedLevel = p[SettingsKeys.CELEBRATED_LEVEL] ?: 1,
            hasPin = p[SettingsKeys.PIN_HASH] != null,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setPin(pin: String) {
        require(PinRules.isWellFormed(pin)) { "PIN must be ${PinRules.LENGTH} digits" }
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        store.edit {
            it[SettingsKeys.PIN_SALT] = salt.toHex()
            it[SettingsKeys.PIN_HASH] = hash(salt, pin).toHex()
        }
    }

    override suspend fun verify(pin: String): Boolean {
        val p = store.data.first()
        val salt = p[SettingsKeys.PIN_SALT]?.hexToBytes() ?: return false
        val expected = p[SettingsKeys.PIN_HASH]?.hexToBytes() ?: return false
        return MessageDigest.isEqual(expected, hash(salt, pin))
    }

    suspend fun setDuration(minutes: Int) {
        require(minutes == 2 || minutes == 3)
        store.edit { it[SettingsKeys.DURATION_MIN] = minutes }
    }

    suspend fun setMorningReminder(time: LocalTime) = store.edit { it[SettingsKeys.MORNING_REMINDER] = time.toSecondOfDay() / 60 }
    suspend fun setEveningReminder(time: LocalTime) = store.edit { it[SettingsKeys.EVENING_REMINDER] = time.toSecondOfDay() / 60 }
    suspend fun setOnboardingDone() = store.edit { it[SettingsKeys.ONBOARDING_DONE] = true }
    suspend fun setTutorialDone() = store.edit { it[SettingsKeys.TUTORIAL_DONE] = true }

    suspend fun clear() = store.edit { it.clear() }

    override suspend fun celebratedLevel() = current().celebratedLevel
    override suspend fun setCelebratedLevel(level: Int) { store.edit { it[SettingsKeys.CELEBRATED_LEVEL] = level } }
    override suspend fun goldenUnlocked() = current().goldenUnlocked
    override suspend fun unlockGolden() { store.edit { it[SettingsKeys.GOLDEN_UNLOCKED] = true } }

    private fun timeOf(minutes: Int) = LocalTime.of(minutes / 60, minutes % 60)

    private companion object {
        fun hash(salt: ByteArray, pin: String): ByteArray =
            MessageDigest.getInstance("SHA-256").run { update(salt); digest(pin.toByteArray(Charsets.UTF_8)) }

        fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
        fun String.hexToBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
