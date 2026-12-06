package hr.brushy.app.core.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class RightAnswerSoundTest {
    @Test fun runClimbsResolvesAtThreeAndBiggerAtFive() {
        assertEquals(
            listOf(
                UiSound.QUIZ_CORRECT, UiSound.QUIZ_CORRECT_2, UiSound.QUIZ_STREAK,
                UiSound.QUIZ_CORRECT_4, UiSound.QUIZ_PERFECT, UiSound.QUIZ_PERFECT,
            ),
            (1..6).map(::rightAnswerSound),
        )
    }

    @Test fun quickPokesClimbUntilBrushyGiggles() {
        assertEquals(
            listOf(UiSound.BRUSHY_BOOP to 1f, UiSound.BRUSHY_BOOP to 1.1225f, UiSound.BRUSHY_BOOP to 1.2599f,
                UiSound.BRUSHY_BOOP to 1.4983f, UiSound.BRUSHY_GIGGLE to 1f),
            (0..4).map(::boopSound),
        )
    }

    @Test fun zoneChimesClimbTheScale() {
        assertEquals(listOf(UiSound.ZONE_1, UiSound.ZONE_3, UiSound.ZONE_4, UiSound.ZONE_6), (0..3).map { zoneChime(it, pro = false) })
        assertEquals((0..8).map { UiSound.entries[UiSound.ZONE_1.ordinal + it] }, (0..8).map { zoneChime(it, pro = true) })
    }

}
