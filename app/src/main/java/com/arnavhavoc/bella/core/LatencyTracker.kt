package com.arnavhavoc.bella.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LatencySample(
    val stage: String,
    val durationMs: Long,
    val success: Boolean,
    val detail: String = "",
    val recordedAtMs: Long = System.currentTimeMillis()
)

interface LatencyRecorder {
    val samples: StateFlow<List<LatencySample>>
    fun record(stage: String, durationMs: Long, success: Boolean = true, detail: String = "")
    fun clear()
}

class InMemoryLatencyTracker(private val maxSamples: Int = 50) : LatencyRecorder {
    private val _samples = MutableStateFlow<List<LatencySample>>(emptyList())
    override val samples: StateFlow<List<LatencySample>> = _samples.asStateFlow()

    @Synchronized
    override fun record(stage: String, durationMs: Long, success: Boolean, detail: String) {
        val entry = LatencySample(
            stage = stage,
            durationMs = durationMs.coerceAtLeast(0L),
            success = success,
            detail = detail
        )
        _samples.value = (_samples.value + entry).takeLast(maxSamples)
    }

    @Synchronized
    override fun clear() {
        _samples.value = emptyList()
    }
}
