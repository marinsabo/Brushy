package hr.brushy.app

import android.app.LocaleManager
import android.content.Context
import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.annotation.Config
import java.util.Locale

/** Croatian one/few/other: 1 and 21 take "one", 2–4 and 22 "few", 5 "other". */
@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "en")
class CroatianPluralsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val res = context.resources

    @Test fun applicationUsesCroatianOnAnEnglishDevice() {
        assertEquals("en", Resources.getSystem().configuration.locales[0].language)
        assertEquals("hr", res.configuration.locales.toLanguageTags())
        assertEquals("hr", Locale.getDefault(Locale.Category.FORMAT).language)
        assertEquals("hr", context.getSystemService(LocaleManager::class.java).applicationLocales.toLanguageTags())
    }

    @Test fun activityUsesCroatianOnAnEnglishDevice() {
        Robolectric.buildActivity(MainActivity::class.java).use { controller ->
            val activity = controller.create().get()
            assertEquals("hr", activity.resources.configuration.locales.toLanguageTags())
            assertEquals("DAN", activity.resources.getQuantityString(R.plurals.streak_days, 21))
        }
    }

    @Test fun streakDays() {
        val expected = mapOf(1 to "DAN", 2 to "DANA", 5 to "DANA", 21 to "DAN", 22 to "DANA")
        expected.forEach { (n, word) -> assertEquals("$n", word, res.getQuantityString(R.plurals.streak_days, n)) }
    }

    @Test fun shopBuy() {
        val expected = mapOf(1 to "Kupi za 1 Zubić", 2 to "Kupi za 2 Zubića", 5 to "Kupi za 5 Zubića", 21 to "Kupi za 21 Zubić", 22 to "Kupi za 22 Zubića")
        expected.forEach { (n, text) -> assertEquals(text, res.getQuantityString(R.plurals.cd_shop_buy, n, n)) }
    }

    @Test fun streakRepair() {
        val expected = mapOf(1 to "Zubić", 2 to "Zubića", 5 to "Zubića", 21 to "Zubić", 22 to "Zubića")
        expected.forEach { (n, word) -> assertEquals("Popravi utorak za $n $word", res.getQuantityString(R.plurals.cd_streak_repair, n, "utorak", n)) }
    }
}
