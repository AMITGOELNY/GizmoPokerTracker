package com.ghn.poker.feature.auth.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LaunchMotionTest {
    @Test
    fun liftMovesForwardAndSettlesAtTheSamePositionOnWarmLaunch() {
        assertEquals(0f, 0f.liftProgress())
        assertEquals(0f, LIFT_START.toFloat().liftProgress())
        var previous = 0f
        for (ms in LIFT_START + 1..LIFT_END) {
            val progress = ms.toFloat().liftProgress()
            assertTrue(progress in previous..1f, "Unexpected lift position at $ms ms")
            previous = progress
        }
        assertEquals(1f, previous)
        assertEquals(previous, LAUNCH_END.liftProgress())
    }

    @Test
    fun liftEasesAtBothEndsAndClearsTheFormBeforeItAppears() {
        val frame = 16f
        assertTrue((LIFT_START + frame).liftProgress() < .001f)
        assertTrue((LIFT_END - frame).liftProgress() > .999f)
        assertTrue(FORM_START.toFloat().liftProgress() > .8f)
    }
}
