package hr.brushy.app.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import hr.brushy.app.data.content.ContentLoader
import hr.brushy.app.data.prefs.SettingsKeys
import hr.brushy.app.data.repo.FoodRepository
import hr.brushy.app.data.repo.FoodSearchResult
import hr.brushy.app.data.repo.LegacySha256PinHasher
import hr.brushy.app.data.repo.Pbkdf2PinHasher
import hr.brushy.app.data.repo.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.time.LocalTime

class ContentAndSettingsTest {
    @get:Rule val tmp = TemporaryFolder()

    private val quizJson = """
        { "chapters": [ {
            "id": "ch1", "title": "Napad Šećerne Vile", "icon": "ice_cream", "extra": 1,
            "levels": [ { "id": "ch1_l1", "title": "Upoznaj neprijatelja",
                "questions": [ { "id": "ch1_l1_q1", "text": "Što?", "hint": "Čime?",
                    "answers": [ { "id": "a", "label": "Četkicu", "icon": "toothbrush" }, { "id": "d", "label": "Jabuku", "icon": "apple" } ],
                    "correct": "a", "explanation": "Trebamo četkicu, a ne {chosen}!", "source": "ADA", "difficulty": "easy" } ] } ] } ] }
    """.trimIndent()

    private val foodsJson = """
        { "foods": [
          { "id": "apple", "name": "Jabuka", "aliases": ["jabuke","jabuku"], "score": 10, "icon": "apple",
            "properties": [ {"text": "Izvor vlakana", "good": true} ], "comment": "Hrskava!", "source": "ADA" },
          { "id": "chocolate", "name": "Čokolada", "aliases": ["cokoladica"], "score": 2, "icon": "chocolate" },
          { "id": "milk_chocolate", "name": "Mliječna čokolada", "score": 2 },
          { "id": "juice", "name": "Sok", "score": 3, "future_field": [1,2] } ] }
    """.trimIndent()

    private fun loader(files: Map<String, String>, errors: MutableList<String> = mutableListOf()) =
        ContentLoader({ files[it]?.byteInputStream() }, { name, _ -> errors += name })

    @Test fun parsesContractAndToleratesUnknownKeys() {
        val c = loader(mapOf("quiz.json" to quizJson, "foods.json" to foodsJson, "facts.json" to """{"facts":[{"text":"Sir je super-hrana za zube!","source":"x"}]}"""))
        val q = c.quiz.chapters.single().levels.single().questions.single()
        assertEquals("ice_cream", c.quiz.chapters.single().icon)
        assertEquals("a", q.correct)
        assertEquals("Trebamo četkicu, a ne jabuku!", q.explanationFor(q.answers[1]))
        assertEquals(4, c.foods.foods.size)
        assertTrue(c.foods.foods.first().isGood)
        assertEquals(1, c.facts.facts.size)
    }

    @Test fun missingOrBrokenContentIsEmpty() {
        val errors = mutableListOf<String>()
        val c = loader(mapOf("foods.json" to "{ not json"), errors)
        assertTrue(c.quiz.chapters.isEmpty())
        assertTrue(c.foods.foods.isEmpty())
        assertEquals(listOf("foods.json"), errors)
    }

    @Test fun foodSearchIsCaseAndDiacriticInsensitive() {
        val foods = FoodRepository(loader(mapOf("foods.json" to foodsJson)))
        assertEquals("chocolate", (foods.search("cokolada") as FoodSearchResult.Found).food.id)
        assertEquals("chocolate", (foods.search(" ČOKOLADA ") as FoodSearchResult.Found).food.id)
        assertEquals("apple", (foods.search("jabuku") as FoodSearchResult.Found).food.id)
        assertEquals("juice", (foods.search("so") as FoodSearchResult.Found).food.id)
        assertEquals(2, (foods.search("čok") as FoodSearchResult.Choices).foods.size)
        assertEquals(FoodSearchResult.NotFound, foods.search("pizza"))
        assertEquals(FoodSearchResult.NotFound, foods.search("  "))
        assertEquals("dzem", FoodRepository.normalize("Džem"))
        assertEquals("dumbir", FoodRepository.normalize("Đumbir"))
    }

    @Test fun pinIsStoredSaltedAndHashed() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { tmp.newFile("s.preferences_pb") }
        val settings = SettingsRepository(store)
        assertFalse(settings.verify("1234"))
        settings.setPin("1234")
        val prefs = store.data.first()
        val hash1 = prefs[SettingsKeys.PIN_HASH]!!
        assertFalse(hash1.contains("1234"))
        assertEquals(64, hash1.length)
        assertTrue(settings.verify("1234"))
        assertFalse(settings.verify("1235"))
        settings.setPin("1234")
        assertNotEquals(hash1, store.data.first()[SettingsKeys.PIN_HASH]) // new salt
        assertTrue(settings.current().hasPin)
        assertEquals(Pbkdf2PinHasher.id, store.data.first()[SettingsKeys.PIN_ALGO])
    }

    @Test fun legacySha256PinStillWorksAndIsUpgraded() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { tmp.newFile("s.preferences_pb") }
        val salt = ByteArray(16) { it.toByte() }
        store.edit { // as written by the first build: no algorithm key
            it[SettingsKeys.PIN_SALT] = salt.joinToString("") { b -> "%02x".format(b) }
            it[SettingsKeys.PIN_HASH] = LegacySha256PinHasher.hash(salt, "4321").joinToString("") { b -> "%02x".format(b) }
        }
        val settings = SettingsRepository(store)
        assertFalse(settings.verify("1234"))
        assertEquals(null, store.data.first()[SettingsKeys.PIN_ALGO])
        assertTrue(settings.verify("4321"))
        assertEquals(Pbkdf2PinHasher.id, store.data.first()[SettingsKeys.PIN_ALGO])
        assertTrue(settings.verify("4321"))
    }

    @Test fun initialPinCannotReplaceThePinAfterOnboarding() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { tmp.newFile("s.preferences_pb") }
        val settings = SettingsRepository(store)
        assertTrue(settings.setInitialPin("1111"))
        assertTrue(settings.setInitialPin("2222")) // still in onboarding: may go back and change it
        settings.setOnboardingDone()
        assertFalse(settings.setInitialPin("3333"))
        assertTrue(settings.verify("2222"))
        assertFalse(settings.verify("3333"))
    }

    @Test fun timerSideHintIsClaimedOnceAndResetsWithProfileData() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) {
            tmp.newFile("timer.preferences_pb")
        }
        val settings = SettingsRepository(store)
        val claims = List(2) { async { settings.claimTimerSideHint() } }.awaitAll()
        assertEquals(1, claims.count { it })
        assertFalse(SettingsRepository(store).claimTimerSideHint())

        settings.clear()
        assertTrue(settings.claimTimerSideHint())
    }

    @Test fun brushingAudioPreferencesPersistIndependentlyAndResetOnWipe() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { tmp.newFile("audio.preferences_pb") }
        val settings = SettingsRepository(store)
        assertTrue(settings.current().brushingSound)
        assertTrue(settings.current().brushingVoice)
        assertFalse(settings.current().proBrushing)
        settings.setBrushingVoice(false)
        settings.setBrushingSound(false)
        settings.setProBrushing(true)
        val reopened = SettingsRepository(store)
        assertTrue(reopened.current().proBrushing)
        assertFalse(reopened.current().brushingSound)
        assertFalse(reopened.current().brushingVoice)
        reopened.setBrushingSound(true)
        assertTrue(reopened.current().brushingSound)
        assertFalse(reopened.current().brushingVoice)
        reopened.clear()
        assertFalse(settings.current().proBrushing)
        assertTrue(settings.current().brushingSound)
        assertTrue(settings.current().brushingVoice)
    }

    @Test fun hapticsDefaultOnPersistAndResetOnWipe() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) {
            tmp.newFile("haptics.preferences_pb")
        }
        val settings = SettingsRepository(store)
        assertTrue(settings.current().hapticsEnabled)
        settings.setHapticsEnabled(false)
        val reopened = SettingsRepository(store)
        assertFalse(reopened.current().hapticsEnabled)
        reopened.clear()
        assertTrue(settings.current().hapticsEnabled)
    }

    @Test fun settingsDefaultsAndReminderTimes() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)) { tmp.newFile("t.preferences_pb") }
        val settings = SettingsRepository(store)
        val d = settings.current()
        assertEquals(2, d.durationMin)
        assertEquals(LocalTime.of(8, 0), d.morningReminder)
        assertEquals(LocalTime.of(20, 0), d.eveningReminder)
        settings.setEveningReminder(LocalTime.of(19, 45))
        assertEquals(LocalTime.of(19, 45), settings.current().eveningReminder)
    }
}
