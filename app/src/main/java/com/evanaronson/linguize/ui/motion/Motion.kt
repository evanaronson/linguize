package com.evanaronson.linguize.ui.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntSize

/**
 * Every animation the app owns, and every wait timed to one. Callers use the specs and
 * transitions by meaning; scripts/check_architecture.py keeps raw ones out of the other UI
 * files. The values are literals, or arithmetic on the ones above them, so a script can
 * read them from this file without running Compose.
 *
 * Compose scales the animations by the system's animator scale (off makes them instant). It
 * doesn't scale the waits; each says which clock it runs on.
 */
object Motion {
    // Animations

    /**
     * Something opens in place: a disclosure, a message's corrections, the room typing takes. A
     * disclosure also waits this long, by the frame clock ([frameDelay]), before it scrolls to what
     * it opened.
     */
    const val EXPAND_MILLIS = 220

    /** The same things close: quicker, as the writer is done with them. */
    const val COLLAPSE_MILLIS = 160

    /** A chat bubble's text crossfades to its translation, or back. */
    const val FLIP_MILLIS = 180

    /**
     * Lab, Type to accept: how a correctly typed change resolves in the text, within
     * [CORRECT_HOLD_MILLIS]: the underline fades over the expand time, the soft highlight rises
     * with it, stays for the collapse time, then fades over the expand time again, ending before
     * the accept. See [settleStep].
     */
    const val SETTLE_MILLIS = 2 * EXPAND_MILLIS + COLLAPSE_MILLIS

    /** The curve of every timed animation but [settle]: Compose's FastOutSlowInEasing, tween's default. */
    val EASING = CubicBezierEasing(0.4f, 0.0f, 0.2f, 1.0f)

    /** The spring of [revealIn] and [revealOut], Compose's own for AnimatedVisibility: stiffness. */
    const val REVEAL_STIFFNESS = 400f

    /** The same spring's damping ratio; 1 doesn't bounce. */
    const val REVEAL_DAMPING_RATIO = 1f

    // Waits

    /**
     * Until a change's explanation panel has opened ([revealIn]) and can be scrolled to: by the
     * wall clock, or, while typing in it, by the frame clock ([frameDelay]).
     */
    const val PANEL_OPENED_WAIT_MILLIS = 320L

    /** Wall clock: until the last explanation panel has folded away ([revealOut]), before the final action is scrolled to. */
    const val PANEL_FOLDED_WAIT_MILLIS = 320L

    /**
     * Frame clock ([frameDelay]): how long typing still counts as going on after its field or
     * the keyboard goes away, as they do for a moment between one change and the next.
     */
    const val TYPING_HANDOFF_MILLIS = 250L

    /**
     * Frame clock ([frameDelay]): how long a correctly typed change shows as correct before it is
     * accepted and the card moves on. Under about 400 ms the success state isn't registered before
     * it's gone; over a second it feels sluggish when a check has many changes. The system's
     * animator scale shortens the motion around it, not this hold, so the success state always
     * shows.
     */
    const val CORRECT_HOLD_MILLIS = 700L

    // Specs and transitions

    /** Content opens in place, fading in; it grows from its [from] edge, which shows first. */
    fun expandIn(from: Alignment.Vertical = Alignment.Bottom): EnterTransition = growIn(EXPAND_MILLIS, from)

    /** Content opened with [expandIn] closes. */
    fun collapseOut(): ExitTransition = shrinkOut(COLLAPSE_MILLIS)

    /**
     * A header's summary comes back as the content below it closes. This and [summaryOut] swap the
     * two durations on purpose, so the summary moves in step with that content.
     */
    fun summaryIn(): EnterTransition = growIn(COLLAPSE_MILLIS)

    /** A header's summary gives way as the content below it opens; see [summaryIn]. */
    fun summaryOut(): ExitTransition = shrinkOut(EXPAND_MILLIS)

    /** Content shows in a Column on a spring: AnimatedVisibility's defaults there, written out. */
    fun revealIn(): EnterTransition = fadeIn(revealSpring()) + expandVertically(revealSpring(IntSize.VisibilityThreshold))

    /** Content shown with [revealIn] goes. */
    fun revealOut(): ExitTransition = fadeOut(revealSpring()) + shrinkVertically(revealSpring(IntSize.VisibilityThreshold))

    /** Lab, Type to accept: the card and the text make room as typing starts ([active]), and relax after it. */
    fun typingRoom(active: Boolean): AnimationSpec<Float> = eased(if (active) EXPAND_MILLIS else COLLAPSE_MILLIS)

    /** A disclosure's chevron turns; the same both ways. */
    val chevronTurn: AnimationSpec<Float> = eased(EXPAND_MILLIS)

    /** See [FLIP_MILLIS]. */
    val flip: FiniteAnimationSpec<Float> = eased(FLIP_MILLIS)

    /** Runs [settleStep]'s progress, so linear: the curve is there. */
    val settle: AnimationSpec<Float> = tween(SETTLE_MILLIS, easing = LinearEasing)

    /** The underline's and the highlight's strength at [progress] (0 to 1) of [SETTLE_MILLIS]. */
    fun settleStep(progress: Float): Pair<Float, Float> {
        val rise = EXPAND_MILLIS.toFloat() / SETTLE_MILLIS
        val underline = 1f - (progress / rise).coerceIn(0f, 1f)
        val glow = when {
            progress < rise -> progress / rise
            progress < 1f - rise -> 1f
            else -> ((1f - progress) / rise).coerceIn(0f, 1f)
        }
        return underline to glow
    }

    /**
     * Waits [millis] by the frame clock, as an animation does, rather than the wall clock: the
     * waits that use it belong to what's on screen (they pause with it), and tests can drive them.
     */
    suspend fun frameDelay(millis: Long) {
        val start = withFrameMillis { it }
        do {
            val now = withFrameMillis { it }
        } while (now - start < millis)
    }

    private fun growIn(millis: Int, from: Alignment.Vertical = Alignment.Bottom): EnterTransition =
        expandVertically(eased(millis), expandFrom = from) + fadeIn(eased(millis))

    private fun shrinkOut(millis: Int): ExitTransition = shrinkVertically(eased(millis)) + fadeOut(eased(millis))

    private fun <T> eased(millis: Int): TweenSpec<T> = tween(millis, easing = EASING)

    private fun <T> revealSpring(threshold: T? = null): SpringSpec<T> = spring(REVEAL_DAMPING_RATIO, REVEAL_STIFFNESS, threshold)
}
