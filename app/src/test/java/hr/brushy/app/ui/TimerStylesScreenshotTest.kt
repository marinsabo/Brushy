package hr.brushy.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.mascot.LocalMascotLook
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.data.repo.MascotLook
import hr.brushy.app.domain.mascot.CosmeticCategory
import hr.brushy.app.domain.mascot.Loadout
import hr.brushy.app.domain.mascot.MascotForm
import hr.brushy.app.domain.timer.Quadrant
import hr.brushy.app.feature.timer.TimerRunningContent
import hr.brushy.app.feature.timer.TimerStylePreview
import hr.brushy.app.feature.timer.TimerStyleThumbnail
import hr.brushy.app.feature.timer.TimerUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Every timer style's ring at five points of the session, plus the shop thumbnails. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h960dp-mdpi")
class TimerStylesScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private val styles = listOf("timer_blago", "timer_izlijeganje", "timer_mjesec", "timer_bambus", "timer_utakmica", "timer_plak")
    private val beats = listOf(0.1f, 0.35f, 0.6f, 0.85f, 1f)

    @Test fun timerStyleBeats() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(BrushyColors.Cyan)) {
                    styles.forEach { id ->
                        Row {
                            beats.forEach { p -> TimerStylePreview(id, p, Modifier.padding(4.dp).size(140.dp)) }
                            Box(Modifier.padding(4.dp)) { TimerStyleThumbnail(id, Modifier.size(52.dp)) }
                        }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }

    /** Each style at 60 % across a second and a half of motion: the light, drifting details and leading object move. */
    @Test fun timerStyleMotion() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            BrushyTheme {
                Column(Modifier.background(BrushyColors.Cyan)) {
                    styles.forEach { id ->
                        Row { listOf(0.4f, 0.8f, 1.2f, 1.6f, 2.0f).forEach { t -> TimerStylePreview(id, 0.6f, Modifier.padding(4.dp).size(140.dp), time = t) } }
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }

    /** The styled ring on the running timer, 0:50 left; the middle is unchanged. */
    @Test
    @Config(qualifiers = "w390dp-h847dp-xhdpi")
    fun timerRunningWithStyle() {
        compose.mainClock.autoAdvance = false
        val ui = TimerUiState(
            quadrant = Quadrant.LOWER_RIGHT, completedQuadrants = 2, quadrantProgress = 0.4f,
            remainingSec = 50, progress = 0.6f, pendingZubici = 50,
        )
        val look = MascotLook(1, MascotForm.Level(1), Loadout(mapOf(CosmeticCategory.TIMER to "timer_mjesec")))
        compose.setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalMascotLook provides look) {
                    TimerRunningContent(ui, onQuit = {}, onTogglePause = {}, animate = false)
                }
            }
        }
        compose.onRoot().captureRoboImage()
    }
}
