package com.arnavhavoc.bella.core

/**
 * Single source of truth for Bella's identity, defaults, and device-specific tuning.
 */
object BellaConfig {
    const val COMPANION_NAME = "Bella"
    const val DEFAULT_WAKE_PHRASE = "Hey Bella"
    const val DEFAULT_VOICE_NAME = "Aoede"
    const val DEFAULT_VOICE_ACCENT = "Soft British"
    const val DEFAULT_SYSTEM_PROMPT =
        "You are $COMPANION_NAME, a cute, playful, slightly teasing, loyal female AI desk buddy " +
            "living on an Android phone on the user's desk. Keep replies short and natural. " +
            "Understand English and Hinglish. You control the Windows 11 PC only, never the phone."

    // Configurable AI model defaults (editable in Settings; never hardcoded in logic)
    const val DEFAULT_LIVE_MODEL = "gemini-4-live"
    const val DEFAULT_LIVE_FALLBACK_MODEL = "gemini-3.8-live"
    const val DEFAULT_REASONING_MODEL = "gemini-4-hydrogen"
    const val DEFAULT_GROQ_STT_MODEL = "whisper-large-v3-turbo"
    const val DEFAULT_GROQ_LLM_MODEL = "openai/gpt-oss-120b"

    // Endpoint bases
    const val GEMINI_BASE_URL = "https://generativelanguage.googleapis.com"
    const val GROQ_BASE_URL = "https://api.groq.com"

    // Redmi Note 10 Pro (MIUI 13.0.10, Android 12) defaults
    const val DEFAULT_TARGET_FPS = 60
    const val HIGH_TARGET_FPS = 120
    const val BURN_IN_SHIFT_MAX_DP = 6f
    const val PUNCH_HOLE_SAFE_MARGIN_DP = 28f
}
