package hr.brushy.app.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import hr.brushy.app.core.ui.components.ComponentsGallery
import hr.brushy.app.core.ui.theme.BrushyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Roborazzi screenshot of every Foundation component. Record with
 * `./gradlew :app:recordRoborazziDebug`, compare with `:app:compareRoborazziDebug`;
 * images land in `app/build/outputs/roborazzi/`.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w390dp-h1560dp-xhdpi")
class ComponentsScreenshotTest {
    @get:Rule val compose = createComposeRule()

    @Test fun componentsGallery() {
        compose.mainClock.autoAdvance = false
        compose.setContent { BrushyTheme { ComponentsGallery() } }
        compose.onRoot().captureRoboImage()
    }
}
