package hr.brushy.app.data.repo

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import hr.brushy.app.data.prefs.AppSettings
import hr.brushy.app.data.prefs.SettingsKeys
import hr.brushy.app.domain.events.ProgressionStore
import hr.brushy.app.domain.parent.PinAttemptStore
import hr.brushy.app.domain.parent.PinAttempts
import hr.brushy.app.domain.parent.PinRules
import hr.brushy.app.domain.parent.PinVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.LocalDate
import java.time.LocalTime

/**
 * App settings over DataStore. The PIN is stored only as a salted hash made by [pinHasher]
 * (Keystore-bound PBKDF2 in the app), together with the wrong-attempt state ([PinAttemptStore]).
 * Parent-only setters are reached through `ParentSettingsProxy`, not directly from child screens.
 */
class SettingsRepository(
    private val store: DataStore<Preferences>,
    private val pinHasher: PinHasher = Pbkdf2PinHasher,
) : ProgressionStore, PinVerifier, PinAttemptStore {

    val settings: Flow<AppSettings> = store.data.map { p ->
        AppSettings(
            durationMin = p[SettingsKeys.DURATION_MIN] ?: 2,
            morningReminder = p[SettingsKeys.MORNING_REMINDER]?.let(::timeOf) ?: LocalTime.of(8, 0),
            eveningReminder = p[SettingsKeys.EVENING_REMINDER]?.let(::timeOf) ?: LocalTime.of(20, 0),
            morningReminderEnabled = p[SettingsKeys.MORNING_REMINDER_ENABLED] ?: true,
            eveningReminderEnabled = p[SettingsKeys.EVENING_REMINDER_ENABLED] ?: true,
            dentistDate = p[SettingsKeys.DENTIST_DATE]?.let(LocalDate::ofEpochDay),
            dentistReminderEnabled = p[SettingsKeys.DENTIST_REMINDER_ENABLED] ?: true,
            tutorialDone = p[SettingsKeys.TUTORIAL_DONE] ?: false,
            onboardingDone = p[SettingsKeys.ONBOARDING_DONE] ?: false,
            goldenUnlocked = p[SettingsKeys.GOLDEN_UNLOCKED] ?: false,
            celebratedLevel = p[SettingsKeys.CELEBRATED_LEVEL] ?: 1,
            hapticsEnabled = p[SettingsKeys.HAPTICS_ENABLED] ?: true,
            brushingSound = p[SettingsKeys.BRUSHING_SOUND] ?: true,
            proBrushing = p[SettingsKeys.PRO_BRUSHING] ?: false,
            bedtimeEnding = p[SettingsKeys.BEDTIME_ENDING] ?: true,
            savingsGoal = p[SettingsKeys.SAVINGS_GOAL],
            brushingVoice = p[SettingsKeys.BRUSHING_VOICE] ?: true,
            handoffPending = p[SettingsKeys.HANDOFF_PENDING] ?: false,
            diplomaSeen = p[SettingsKeys.DIPLOMA_SEEN] ?: false,
            avatarHintShown = p[SettingsKeys.AVATAR_HINT_SHOWN] ?: false,
            maintenanceMode = p[SettingsKeys.MAINTENANCE_MODE] ?: false,
            hasPin = p[SettingsKeys.PIN_HASH] != null,
        )
    }

    suspend fun current(): AppSettings = settings.first()

    suspend fun setPin(pin: String) {
        require(PinRules.isWellFormed(pin)) { "PIN must be ${PinRules.LENGTH} digits" }
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val (hasher, hash) = hashWithBest(salt, pin)
        store.edit {
            it[SettingsKeys.PIN_SALT] = salt.toHex()
            it[SettingsKeys.PIN_HASH] = hash.toHex()
            it[SettingsKeys.PIN_ALGO] = hasher.id
        }
    }

    /**
     * The first PIN, from onboarding. Refused once onboarding is done, so reaching the setup screens
     * again can never replace the parent's PIN (that needs "Promijeni PIN" and the old PIN).
     */
    suspend fun setInitialPin(pin: String): Boolean {
        if (current().onboardingDone) return false
        setPin(pin)
        return true
    }

    override suspend fun verify(pin: String): Boolean {
        val p = store.data.first()
        val salt = p[SettingsKeys.PIN_SALT]?.hexToBytes() ?: return false
        val expected = p[SettingsKeys.PIN_HASH]?.hexToBytes() ?: return false
        val hasher = when (p[SettingsKeys.PIN_ALGO]) {
            null, LegacySha256PinHasher.id -> LegacySha256PinHasher
            Pbkdf2PinHasher.id -> Pbkdf2PinHasher
            pinHasher.id -> pinHasher
            else -> return false
        }
        val actual = runCatching { withContext(Dispatchers.Default) { hasher.hash(salt, pin) } }.getOrNull() ?: return false
        val ok = MessageDigest.isEqual(expected, actual)
        // Upgrade older hashes while the correct PIN is at hand.
        if (ok && hasher.id != pinHasher.id) setPin(pin)
        return ok
    }

    /** [pinHasher], or plain PBKDF2 if the device's keystore fails (never store a weaker hash). */
    private suspend fun hashWithBest(salt: ByteArray, pin: String): Pair<PinHasher, ByteArray> = withContext(Dispatchers.Default) {
        runCatching { pinHasher to pinHasher.hash(salt, pin) }
            .getOrElse { Pbkdf2PinHasher to Pbkdf2PinHasher.hash(salt, pin) }
    }

    override suspend fun load(): PinAttempts {
        val p = store.data.first()
        return PinAttempts(
            failures = p[SettingsKeys.PIN_FAILURES] ?: 0,
            lockouts = p[SettingsKeys.PIN_LOCKOUTS] ?: 0,
            lockedUntilElapsedMs = p[SettingsKeys.PIN_LOCKED_UNTIL] ?: 0,
            boot = p[SettingsKeys.PIN_LOCK_BOOT] ?: 0,
        )
    }

    override suspend fun save(attempts: PinAttempts) {
        store.edit {
            it[SettingsKeys.PIN_FAILURES] = attempts.failures
            it[SettingsKeys.PIN_LOCKOUTS] = attempts.lockouts
            it[SettingsKeys.PIN_LOCKED_UNTIL] = attempts.lockedUntilElapsedMs
            it[SettingsKeys.PIN_LOCK_BOOT] = attempts.boot
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) { store.edit { it[SettingsKeys.HAPTICS_ENABLED] = enabled } }

    suspend fun setBrushingSound(enabled: Boolean) { store.edit { it[SettingsKeys.BRUSHING_SOUND] = enabled } }
    suspend fun setProBrushing(enabled: Boolean) { store.edit { it[SettingsKeys.PRO_BRUSHING] = enabled } }
    suspend fun setBrushingVoice(enabled: Boolean) { store.edit { it[SettingsKeys.BRUSHING_VOICE] = enabled } }
    suspend fun setBedtimeEnding(enabled: Boolean) { store.edit { it[SettingsKeys.BEDTIME_ENDING] = enabled } }
    suspend fun setMaintenanceMode(enabled: Boolean) { store.edit { it[SettingsKeys.MAINTENANCE_MODE] = enabled } }

    suspend fun setSavingsGoal(itemId: String?) {
        store.edit { if (itemId == null) it.remove(SettingsKeys.SAVINGS_GOAL) else it[SettingsKeys.SAVINGS_GOAL] = itemId }
    }

    suspend fun setDiplomaSeen() = store.edit { it[SettingsKeys.DIPLOMA_SEEN] = true }
    suspend fun setAvatarHintShown() = store.edit { it[SettingsKeys.AVATAR_HINT_SHOWN] = true }

    suspend fun setDuration(minutes: Int) {
        require(minutes == 2 || minutes == 3)
        store.edit { it[SettingsKeys.DURATION_MIN] = minutes }
    }

    suspend fun setMorningReminder(time: LocalTime) = store.edit { it[SettingsKeys.MORNING_REMINDER] = time.toSecondOfDay() / 60 }
    suspend fun setEveningReminder(time: LocalTime) = store.edit { it[SettingsKeys.EVENING_REMINDER] = time.toSecondOfDay() / 60 }

    suspend fun setMorningReminderEnabled(enabled: Boolean) {
        store.edit { it[SettingsKeys.MORNING_REMINDER_ENABLED] = enabled }
    }

    suspend fun setEveningReminderEnabled(enabled: Boolean) {
        store.edit { it[SettingsKeys.EVENING_REMINDER_ENABLED] = enabled }
    }

    suspend fun setDentistDate(date: LocalDate?) {
        store.edit {
            if (date == null) it.remove(SettingsKeys.DENTIST_DATE)
            else it[SettingsKeys.DENTIST_DATE] = date.toEpochDay()
        }
    }

    suspend fun setDentistReminderEnabled(enabled: Boolean) {
        store.edit { it[SettingsKeys.DENTIST_REMINDER_ENABLED] = enabled }
    }

    suspend fun setOnboardingDone(handoffPending: Boolean = false) = store.edit {
        it[SettingsKeys.ONBOARDING_DONE] = true
        it[SettingsKeys.HANDOFF_PENDING] = handoffPending
    }

    suspend fun finishHandoff() = store.edit { it[SettingsKeys.HANDOFF_PENDING] = false }
    suspend fun setTutorialDone() = store.edit { it[SettingsKeys.TUTORIAL_DONE] = true }

    /** Returns true once per profile, including when two timer starts race. */
    suspend fun claimTimerSideHint(): Boolean {
        var shouldShow = false
        store.edit {
            shouldShow = it[SettingsKeys.TIMER_SIDE_HINT_SHOWN] != true
            it[SettingsKeys.TIMER_SIDE_HINT_SHOWN] = true
        }
        return shouldShow
    }

    suspend fun clear() = store.edit { it.clear() }

    override suspend fun celebratedLevel() = current().celebratedLevel
    override suspend fun setCelebratedLevel(level: Int) { store.edit { it[SettingsKeys.CELEBRATED_LEVEL] = level } }
    override suspend fun goldenUnlocked() = current().goldenUnlocked
    override suspend fun unlockGolden() { store.edit { it[SettingsKeys.GOLDEN_UNLOCKED] = true } }

    private fun timeOf(minutes: Int) = LocalTime.of(minutes / 60, minutes % 60)

    private companion object {
        fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
        fun String.hexToBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
    }
}
