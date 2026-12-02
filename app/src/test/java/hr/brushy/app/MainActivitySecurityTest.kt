package hr.brushy.app

import android.content.Intent
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The exported launcher must not pass another app's extras (e.g. Navigation deep-link ids) on. */
@RunWith(AndroidJUnit4::class)
class MainActivitySecurityTest {

    @Test fun launchIntentExtrasAreDroppedBeforeNavigationSeesThem() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        // Same action/category as the cleaned intent: ActivityScenario waits for an activity whose
        // intent filterEquals() the launch intent, and setIntent(cleanIntent()) runs in onCreate.
        val hostile = Intent(context, MainActivity::class.java)
            .setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            .putExtra("android-support-nav:controller:deepLinkIds", intArrayOf(1, 2, 3))
            .putExtra("android-support-nav:controller:deepLinkIntent", Intent("x"))
        ActivityScenario.launch<MainActivity>(hostile).use { scenario ->
            scenario.onActivity { activity ->
                assertNull(activity.intent.extras)
                assertEquals(Intent.ACTION_MAIN, activity.intent.action)
                assertTrue(activity.window.decorView.filterTouchesWhenObscured)
            }
        }
    }
}
