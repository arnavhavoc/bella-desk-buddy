package com.arnavhavoc.bella.context

/**
 * Phase 3 contract for PC awareness signals (typing speed, WASAPI FFT spectrum, fullscreen games).
 */
data class PcAwarenessSnapshot(
    val pcOnline: Boolean = false,
    val typingActive: Boolean = false,
    val typingWpm: Int = 0,
    val gamingActive: Boolean = false,
    val spectrumBands: List<Float> = emptyList()
)
