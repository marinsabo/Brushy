package hr.brushy.app

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import hr.brushy.app.core.time.Clock
import hr.brushy.app.data.db.BrushyDatabase
import hr.brushy.app.domain.parent.WallElapsedClock
import hr.brushy.app.reminders.NoOpReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import org.junit.rules.ExternalResource
import java.io.File
import java.time.Instant
import java.time.ZoneId
import kotlin.io.path.createTempDirectory
import kotlin.time.Duration
import kotlin.time.TestTimeSource

internal class BrushyTestFixture : ExternalResource() {
    private val storeJob = SupervisorJob()
    private val timeSource = TestTimeSource()
    private val clock = FakeClock()
    private lateinit var directory: File
    lateinit var container: AppContainer
        private set

    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        directory = createTempDirectory(context.cacheDir.toPath(), "brushy-test-").toFile()
        // Compose 1.7's test recomposer can resume a suspended effect on the thread
        // that completes a DataStore edit. Keep onboarding navigation on the main thread.
        val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(storeJob + Dispatchers.Main.immediate)) {
            File(directory, "settings.preferences_pb")
        }
        container = AppContainer(
            context = context,
            clock = clock,
            database = BrushyDatabase.inMemory(context),
            dataStore = store,
            reminderScheduler = NoOpReminderScheduler,
            timerTimeSource = timeSource,
            elapsedClock = WallElapsedClock(clock),
        )
    }

    fun advance(duration: Duration) {
        clock.instant = clock.instant.plusMillis(duration.inWholeMilliseconds)
        timeSource += duration
    }

    override fun after() {
        container.appScope.cancel()
        runBlocking { storeJob.cancelAndJoin() }
        container.database.close()
        directory.deleteRecursively()
    }

    private class FakeClock : Clock {
        @Volatile
        var instant: Instant = Instant.parse("2026-12-02T07:00:00Z")

        override fun now(): Instant = instant
        override fun zone(): ZoneId = ZoneId.of("Europe/Zagreb")
    }
}
