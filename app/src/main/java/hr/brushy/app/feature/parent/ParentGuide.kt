package hr.brushy.app.feature.parent

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import hr.brushy.app.R
import hr.brushy.app.core.ui.components.BrushyCard
import hr.brushy.app.core.ui.theme.BrushyColors
import hr.brushy.app.core.ui.theme.BrushyType
import hr.brushy.app.domain.model.ProfileRules
import java.time.LocalDate

internal enum class ParentGuide(@StringRes val title: Int) {
    HELP(R.string.parent_help),
    EMERGENCY(R.string.parent_emergency),
}

@Composable
internal fun ParentGuideScreen(guide: ParentGuide, birthYear: Int?, today: LocalDate, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BrushyColors.White)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        BackLink(onBack)
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(stringResource(guide.title), Modifier.semantics { heading() }, style = BrushyType.Headline)
            when (guide) {
                ParentGuide.HELP -> HelpSections(birthYear, today)
                ParentGuide.EMERGENCY -> EmergencySections()
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}

@StringRes
internal fun eveningAdvice(birthYear: Int?, today: LocalDate): Int = when {
    birthYear == null -> R.string.parent_help_evening_general
    ProfileRules.isYoung(birthYear, today) -> R.string.parent_help_evening_young
    else -> R.string.parent_help_evening_older
}

@Composable
private fun HelpSections(birthYear: Int?, today: LocalDate) {
    GuideSection(R.string.parent_help_evening, eveningAdvice(birthYear, today))
    GuideSection(R.string.parent_help_brushing, R.string.parent_help_brushing_body)
    GuideSection(R.string.parent_help_paste, R.string.parent_help_paste_body, R.string.parent_help_paste_source)
    GuideSection(R.string.parent_help_checkup, R.string.parent_help_checkup_body)
    GuideSection(R.string.parent_help_praise, R.string.parent_help_praise_body)
    Text(stringResource(R.string.parent_help_sources), style = BrushyType.Caption)
    Text(stringResource(R.string.parent_guide_reviewed), style = BrushyType.Caption)
}

@Composable
private fun EmergencySections() {
    Text(stringResource(R.string.parent_emergency_intro), style = BrushyType.Body)
    BrushyCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.parent_emergency_tooth), Modifier.semantics { heading() }, style = BrushyType.Title)
            Text(stringResource(R.string.parent_emergency_tooth_intro), style = BrushyType.Body)
            ToothStep("🦷", R.string.parent_emergency_step_hold)
            ToothStep("💧", R.string.parent_emergency_step_rinse)
            ToothStep("🥛", R.string.parent_emergency_step_store)
            ToothStep("🏥", R.string.parent_emergency_step_dentist)
            Text(stringResource(R.string.parent_emergency_tooth_source), style = BrushyType.Caption)
        }
    }
    GuideSection(R.string.parent_emergency_signs, R.string.parent_emergency_signs_body, R.string.parent_emergency_signs_source)
    Text(stringResource(R.string.parent_guide_reviewed), style = BrushyType.Caption)
    Text(stringResource(R.string.parent_emergency_call), style = BrushyType.Label)
}

@Composable
private fun ToothStep(icon: String, @StringRes label: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(icon, Modifier.clearAndSetSemantics {}, style = BrushyType.Body)
        Text(stringResource(label), style = BrushyType.Body)
    }
}

@Composable
private fun GuideSection(@StringRes title: Int, @StringRes body: Int, @StringRes source: Int? = null) {
    BrushyCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(title), Modifier.semantics { heading() }, style = BrushyType.Title)
            Text(stringResource(body), style = BrushyType.Body)
            source?.let { Text(stringResource(it), style = BrushyType.Caption) }
        }
    }
}
