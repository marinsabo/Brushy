package hr.brushy.app.feature.timer

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/** The recording script (and so `import_voice.py`) names exactly the clips the app looks up. */
class VoiceScriptTest {
    private val script = File("../docs/content/audio/VOICE_SCRIPT.md").readText()

    @Test fun scriptListsEveryRecordingTheAppPlays() {
        val inScript = Regex("""^\| `(brushy_voice_[a-z_]+)\.ogg`""", RegexOption.MULTILINE)
            .findAll(script).map { it.groupValues[1] }.toSortedSet()
        val timer = AudioCue.entries.flatMap { cue -> listOf("day", "evening").map { "brushy_voice_${it}_${cue.voiceName}" } }
        val screens = VoiceLine.entries.map { "brushy_voice_${it.fileName}" }
        assertEquals((timer + screens).toSortedSet(), inScript)
    }
}
