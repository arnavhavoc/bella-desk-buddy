package com.arnavhavoc.bella.core

import org.junit.Assert.assertEquals
import org.junit.Test

class LatencyTrackerTest {

    @Test
    fun `records bounded samples and clears`() {
        val tracker = InMemoryLatencyTracker(maxSamples = 3)
        tracker.record("wake", 120)
        tracker.record("ws_connect", 240)
        tracker.record("first_audio", 950)
        tracker.record("lan_action", 45)

        val samples = tracker.samples.value
        assertEquals(3, samples.size)
        assertEquals(listOf("ws_connect", "first_audio", "lan_action"), samples.map { it.stage })

        tracker.clear()
        assertEquals(0, tracker.samples.value.size)
    }
}
