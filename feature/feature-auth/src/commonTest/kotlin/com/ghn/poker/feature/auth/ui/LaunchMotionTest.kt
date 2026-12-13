package com.ghn.poker.feature.auth.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LaunchMotionTest {
    @Test
    fun liftMovesForwardAndSettlesAtTheSamePositionOnWarmLaunch() {
        assertEquals(0f, 0f.liftProgress())
        assertEquals(0f, LiftStart.toFloat().liftProgress())
        var previous = 0f
        for (ms in LiftStart + 1..LiftEnd) {
            val progress = ms.toFloat().liftProgress()
            assertTrue(progress in previous..1f, "Unexpected lift position at $ms ms")
            previous = progress
        }
        assertEquals(1f, previous)
        assertEquals(previous, LaunchEnd.liftProgress())
    }

    @Test
    fun liftEasesAtBothEndsAndClearsTheFormBeforeItAppears() {
        val frame = 16f
        assertTrue((LiftStart + frame).liftProgress() < .001f)
        assertTrue((LiftEnd - frame).liftProgress() > .999f)
        assertTrue(FormStart.toFloat().liftProgress() > .8f)
    }
}
