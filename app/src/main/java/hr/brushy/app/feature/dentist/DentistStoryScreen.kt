package hr.brushy.app.feature.dentist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import hr.brushy.app.core.haptics.HapticTextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import hr.brushy.app.LocalAppContainer
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import java.time.LocalDate

internal fun storyAvailable(today: LocalDate, visit: LocalDate?): Boolean =
    visit != null && visit in today..today.plusDays(7)

@Composable
internal fun DentistStoryCard(today: LocalDate, onOpen: () -> Unit) {
    val settings by LocalAppContainer.current.settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
    if (!storyAvailable(today, settings?.dentistDate)) return

    BrushyCard(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
        Image(painterResource(R.drawable.ic_calendar), null, Modifier.size(40.dp))
        HapticTextButton(onClick = onOpen, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(stringResource(R.string.dentist_story_title), style = BrushyType.Label, textAlign = TextAlign.Center)
        }
    }
}

private data class StoryPage(val picture: Int, val caption: Int)

private val pages = listOf(
    StoryPage(R.drawable.mascot_standing, R.string.dentist_story_arrival),
    StoryPage(R.drawable.mascot_winking, R.string.dentist_story_chair),
    StoryPage(R.drawable.mascot_doctor, R.string.dentist_story_mirror),
    StoryPage(R.drawable.mascot_doctor_thumbs, R.string.dentist_story_questions),
    StoryPage(R.drawable.mascot_celebrating, R.string.dentist_story_goodbye),
)

@Composable
internal fun DentistStoryScreen(onClose: () -> Unit) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val page = pages[index]
    Column(
        Modifier.fillMaxSize().background(BrushyColors.DashboardBg).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.dentist_story_title), style = BrushyType.Title, textAlign = TextAlign.Center)
        BrushyCard(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(page.picture), null, Modifier.size(168.dp))
            Text(stringResource(page.caption), style = BrushyType.Body, textAlign = TextAlign.Center)
        }
        Text(stringResource(R.string.dentist_story_progress, index + 1, pages.size), style = BrushyType.Caption)
        val last = index == pages.lastIndex
        HapticTextButton(
            onClick = { if (last) onClose() else index++ },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(if (last) R.string.dentist_story_done else R.string.dentist_story_next), style = BrushyType.Label)
        }
        HapticTextButton(
            onClick = { if (index == 0) onClose() else index-- },
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text(stringResource(if (index == 0) R.string.dentist_story_close else R.string.dentist_story_previous), style = BrushyType.Label)
        }
    }
}
