package hr.brushy.app.core.haptics

import android.content.Context
import android.os.VibratorManager
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import hr.brushy.app.core.haptics.HapticPattern.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowVibrator

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class AndroidHapticsTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val effects = mutableListOf<Int>()
    private val view = object : View(context) {
        override fun performHapticFeedback(feedbackConstant: Int): Boolean {
            effects += feedbackConstant
            return true
        }
    }
    private var now = 100L

    private fun engine() = AndroidHaptics(
        context, vibrator = null,
        capabilities = HapticCapabilities(35, true, false, emptySet(), permission = false),
        uptime = { now },
    ).apply {
        attach(view)
        setEnabled(true)
    }

    @Test fun parentAndSystemSwitchesSilenceEveryPattern() {
        val haptics = engine()
        Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0)
        HapticPattern.entries.forEach { haptics.play(it) }
        assertTrue(effects.isEmpty())
        Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1)
        haptics.setEnabled(false)
        HapticPattern.entries.forEach { haptics.play(it) }
        assertTrue(effects.isEmpty())
        haptics.setEnabled(true)
        haptics.play(KEY_DOWN)
        assertEquals(listOf(HapticFeedbackConstants.VIRTUAL_KEY), effects)
        haptics.detach(view)
        now += 100
        haptics.play(KEY_DOWN)
        assertEquals(1, effects.size)
    }

    @Test fun cachedCapabilitiesDriveTheVibratorAndSystemOffSilencesEveryTier() {
        val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
        val shadow = Shadow.extract<ShadowVibrator>(vibrator)
        for ((tier, primitives, amplitude) in listOf(
            Triple(HapticTier.COMPOSITION, setOf(Primitive.TICK, Primitive.CLICK), true),
            Triple(HapticTier.AMPLITUDE, emptySet(), true),
            Triple(HapticTier.ON_OFF, emptySet(), false),
        )) {
            val engine = AndroidHaptics(context, vibrator,
                HapticCapabilities(35, true, amplitude, primitives)).apply {
                attach(view)
                setEnabled(true)
            }
            assertEquals(tier, engine.tier(CORRECT, HapticMood.NORMAL))
            Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 0)
            HapticPattern.entries.forEach { engine.play(it) }
            assertFalse(shadow.isVibrating)
            assertTrue(effects.isEmpty())
            Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1)
            engine.play(CORRECT)
            assertTrue(shadow.isVibrating)
            engine.cancel()
            assertFalse(shadow.isVibrating)
        }
    }

    @Test fun partiallySupportedPresetsStillVibrateForRewards() {
        val vibrator = context.getSystemService(VibratorManager::class.java).defaultVibrator
        val shadow = Shadow.extract<ShadowVibrator>(vibrator)
        Settings.System.putInt(context.contentResolver, Settings.System.HAPTIC_FEEDBACK_ENABLED, 1)
        val engine = AndroidHaptics(context, vibrator,
            HapticCapabilities(35, true, false, emptySet(), presets = setOf(Preset.CLICK))).apply {
            attach(view)
            setEnabled(true)
        }
        engine.play(CORRECT)
        assertTrue(shadow.isVibrating)
        engine.cancel()
    }

    @Test fun reducedMotionKeepsFeedbackAndDebouncesRapidRepeats() {
        val haptics = engine()
        Settings.Global.putFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        haptics.play(COUNT_TICK, 0.5f)
        haptics.play(BRUSHING_DONE)
        haptics.play(KEY_DOWN)
        now += 39
        haptics.play(KEY_DOWN)
        now++
        haptics.play(KEY_DOWN)
        assertEquals(listOf(HapticFeedbackConstants.CONFIRM, HapticFeedbackConstants.VIRTUAL_KEY, HapticFeedbackConstants.VIRTUAL_KEY), effects)
    }

    @Test
    @Config(sdk = [26, 35])
    fun missingVibratorIsSilent() {
        val haptics = AndroidHaptics(context, vibrator = null)
        haptics.attach(view)
        haptics.setEnabled(true)
        HapticPattern.entries.forEach { haptics.play(it) }
        haptics.cancel()
        assertTrue(effects.isEmpty())
    }
}
