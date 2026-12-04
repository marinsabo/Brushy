package hr.brushy.app

import android.content.Context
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import hr.brushy.app.core.haptics.LocalHaptics
import hr.brushy.app.core.audio.LocalUiSounds
import kotlinx.coroutines.launch
import hr.brushy.app.core.ui.mascot.LocalMascotLook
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

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base.withBrushyLocale())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // A recreated activity gets its launch intent again; the reminder was already handled then.
        if (savedInstanceState == null) handle(intent)
        // Navigation would otherwise follow destination ids/deep links any app can put in the
        // launch intent (this activity is exported), e.g. straight to parent screens.
        setIntent(cleanIntent())
        // Ignore taps that pass through another app's overlay (tapjacking the PIN pad / wipe).
        window.decorView.filterTouchesWhenObscured = true
        val container = (application as BrushyApp).container
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                val view = window.decorView
                container.haptics.attach(view)
                try {
                    container.settingsRepository.settings.collect { container.haptics.setEnabled(it.hapticsEnabled) }
                } finally {
                    container.haptics.detach(view)
                }
            }
        }
        setContent {
            BrushyTheme {
                CompositionLocalProvider(LocalAppContainer provides container, LocalHaptics provides container.haptics, LocalUiSounds provides container.uiSounds) {
                    // Start destination is decided once per launch; later changes (e.g. data wipe) navigate explicitly.
                    val onboardingDone by produceState<Boolean?>(null) {
                        value = container.settingsRepository.settings.first().onboardingDone
                    }
                    when (val done = onboardingDone) {
                        null -> Box(Modifier.fillMaxSize().background(BrushyColors.White))
                        else -> {
                            val look by container.mascotRepository.look.collectAsStateWithLifecycle(initialValue = null)
                            CompositionLocalProvider(LocalMascotLook provides look) {
                                BrushyNavHost(container, done, openTimerRequests)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
        setIntent(cleanIntent())
    }

    /** Only the reminder's "open the timer" is understood; malformed extras are ignored, never crash. */
    private fun handle(intent: Intent?) {
        val open = runCatching { intent?.getStringExtra(Route.EXTRA_OPEN) }.getOrNull()
        if (open == Route.OPEN_TIMER) openTimer.trySend(Unit)
    }

    private fun cleanIntent() = Intent(this, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
}
