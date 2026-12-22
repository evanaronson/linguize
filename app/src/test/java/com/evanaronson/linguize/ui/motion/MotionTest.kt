package com.evanaronson.linguize.ui.motion

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.tween
import org.junit.Assert.assertEquals
import org.junit.Test

/** The numbers Motion writes out for scripts to read are the ones Compose names. */
class MotionTest {
    @Test fun theEasingIsComposesStandardOne() {
        assertEquals(FastOutSlowInEasing, Motion.EASING)
        assertEquals("And tween's default", tween<Float>(Motion.FLIP_MILLIS), Motion.flip)
    }

    @Test fun theRevealSpringIsAnimatedVisibilitysOwn() {
        assertEquals(Spring.StiffnessMediumLow, Motion.REVEAL_STIFFNESS, 0f)
        assertEquals(Spring.DampingRatioNoBouncy, Motion.REVEAL_DAMPING_RATIO, 0f)
    }
}
