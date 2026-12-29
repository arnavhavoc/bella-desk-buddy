package com.arnavhavoc.bella.voice

/**
 * Phase 1 contract for on-device wake word (sherpa-onnx), Silero VAD, and audio streaming.
 */
interface WakeWordDetector {
    fun startListening(wakePhrase: String, sensitivity: Float, onWakeDetected: () -> Unit)
    fun stopListening()
}
