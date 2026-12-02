package hr.brushy.app.data.db

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(application = Application::class)
class BrushyDatabaseTest {
    @Test fun secureDeleteIsEnabledOnOpen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertSecureDeleteEnabled(BrushyDatabase.inMemory(context))
        assertSecureDeleteEnabled(BrushyDatabase.create(context))
    }

    private fun assertSecureDeleteEnabled(db: BrushyDatabase) {
        try {
            db.openHelper.writableDatabase.query("PRAGMA secure_delete").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(1, cursor.getInt(0))
            }
        } finally {
            db.close()
        }
    }
}
