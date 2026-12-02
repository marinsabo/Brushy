package hr.brushy.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyTheme
import hr.brushy.app.navigation.BrushyNavHost
import hr.brushy.app.navigation.Route
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow

/** Single activity (portrait, edge-to-edge) hosting [BrushyNavHost]. */
class MainActivity : ComponentActivity() {
    private val openTimer = Channel<Unit>(Channel.CONFLATED)
    private val openTimerRequests = openTimer.receiveAsFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        handle(intent)
        val container = (application as BrushyApp).container
        setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalAppContainer provides container) {
                    // Start destination is decided once per launch; later changes (e.g. data wipe) navigate explicitly.
                    val onboardingDone by produceState<Boolean?>(null) {
                        value = container.settingsRepository.settings.first().onboardingDone
                    }
                    when (val done = onboardingDone) {
                        null -> Box(Modifier.fillMaxSize().background(BrushyColors.White))
                        else -> BrushyNavHost(container, done, openTimerRequests)
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent?) {
        if (intent?.getStringExtra(Route.EXTRA_OPEN) == Route.OPEN_TIMER) {
            intent.removeExtra(Route.EXTRA_OPEN)
            openTimer.trySend(Unit)
        }
    }
}
