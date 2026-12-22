package com.evanaronson.linguize.ui.card

import com.evanaronson.linguize.ui.card.TypeToAccept.Progress
import com.evanaronson.linguize.ui.motion.Motion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lab, Type to accept: what counts as typing the change. */
class TypeToAcceptTest {
    @Test fun aPrefixIsOnTrackAndOneCharacterOffIsOff() {
        assertEquals(Progress.Empty, TypeToAccept.progress("", "amigos"))
        assertEquals(Progress.OnTrack, TypeToAccept.progress("a", "amigos"))
        assertEquals(Progress.OnTrack, TypeToAccept.progress("amigo", "amigos"))
        assertEquals(Progress.Off, TypeToAccept.progress("amix", "amigos"))
        assertEquals(Progress.Off, TypeToAccept.progress("amigoss", "amigos"))
        assertEquals(Progress.Match, TypeToAccept.progress("amigos", "amigos"))
    }

    @Test fun caseAndAccentsCount() {
        assertEquals(Progress.Off, TypeToAccept.progress("Amigos", "amigos"))
        assertEquals(Progress.Off, TypeToAccept.progress("estas", "estàs"))
        assertEquals(Progress.Off, TypeToAccept.progress("estás", "estàs"))
        assertEquals(Progress.Match, TypeToAccept.progress("estàs", "estàs"))
    }

    @Test fun unicodeFormsAreTheSame() {
        val composed = "estàs"
        val decomposed = "estàs"
        assertEquals(Progress.Match, TypeToAccept.progress(decomposed, composed))
        assertEquals(Progress.Match, TypeToAccept.progress(composed, decomposed))
        // A letter still waiting for its accent isn't off yet.
        assertEquals(Progress.OnTrack, TypeToAccept.progress("esta", composed))
    }

    @Test fun apostrophesAreOne() {
        assertEquals(Progress.Match, TypeToAccept.progress("l'home", "l’home"))
        assertEquals(Progress.Match, TypeToAccept.progress("l’home", "l'home"))
        assertEquals(Progress.Off, TypeToAccept.progress("l\"home", "l'home"))
    }

    @Test fun spacingInsideCountsButNotAtTheEnds() {
        assertEquals("de la", TypeToAccept.target(" de la "))
        assertEquals(Progress.Off, TypeToAccept.progress("dela", "de la"))
        // A keyboard's space before the word doesn't count; see keyboardSpacesDontCountAsWrong.
        assertEquals(Progress.OnTrack, TypeToAccept.progress(" de", "de la"))
        assertEquals("ens veiem demà", TypeToAccept.target("ens veiem\ndemà"))
    }

    @Test fun deletionsAndSpacingHaveNothingToType() {
        assertNull(TypeToAccept.target(""))
        assertNull(TypeToAccept.target(" "))
        assertNull(TypeToAccept.target("\n"))
    }

    @Test fun typedLineBreaksAreDropped() {
        assertEquals("amigos", TypeToAccept.typed("amigos\n"))
    }

    @Test fun longRewordingsAreTypedInFull() {
        val target = "Em sabria greu que no poguessis venir dissabte a la nit"
        assertEquals(target, TypeToAccept.target(target))
        assertEquals(Progress.OnTrack, TypeToAccept.progress(target.dropLast(3), target))
        assertEquals(Progress.Match, TypeToAccept.progress(target, target))
    }

    @Test fun theSwitchesGateTheFeedback() {
        var vibrate = true
        var sound = false
        val calls = mutableListOf<String>()
        val output = object : FeedbackOutput {
            override fun haptic() { calls += "haptic" }
            override fun sound() { calls += "sound" }
        }
        val feedback = CorrectFeedback({ vibrate }, { sound }, output)
        feedback.correct()
        assertEquals(listOf("haptic"), calls)
        vibrate = false
        sound = true
        feedback.correct()
        assertEquals("Read as each change matches", listOf("haptic", "sound"), calls)
        sound = false
        feedback.correct()
        assertEquals(listOf("haptic", "sound"), calls)
    }

    @Test fun theChangeSettlesWithinTheHold() {
        assertTrue("Resolved before it is accepted", Motion.SETTLE_MILLIS < Motion.CORRECT_HOLD_MILLIS)
        assertTrue(Motion.CORRECT_HOLD_MILLIS in 400L..1000L)
        assertEquals(1f to 0f, Motion.settleStep(0f))
        val (underline, glow) = Motion.settleStep(0.5f)
        assertEquals("The mark has let go", 0f, underline, 0f)
        assertEquals("The new words glow", 1f, glow, 0f)
        assertEquals(0f to 0f, Motion.settleStep(1f))
    }

    @Test fun keyboardSpacesDontCountAsWrong() {
        // A keyboard's space after the word, or before it, or doubled between words.
        assertEquals(Progress.Match, TypeToAccept.progress("d'una ", "d'una"))
        assertEquals(Progress.Match, TypeToAccept.progress(" d'una", "d'una"))
        assertEquals(Progress.OnTrack, TypeToAccept.progress("es ", "es difondrà"))
        assertEquals(Progress.Match, TypeToAccept.progress("es  difondrà ", "es difondrà"))
        assertEquals(Progress.Empty, TypeToAccept.progress("  ", "amigos"))
        // A wrong letter is still wrong.
        assertEquals(Progress.Off, TypeToAccept.progress("d'uno ", "d'una"))
    }
}
