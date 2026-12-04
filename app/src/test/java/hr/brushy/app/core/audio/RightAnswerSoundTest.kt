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
}
