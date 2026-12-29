package com.arnavhavoc.bella.data

import android.content.Context
import androidx.core.content.edit
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.arnavhavoc.bella.BuildConfig
import com.arnavhavoc.bella.core.BellaConfig
import com.arnavhavoc.bella.core.SecretBox
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.bellaDataStore: DataStore<Preferences> by preferencesDataStore(name = "bella_settings")

data class BellaSettings(
    val companionName: String = BellaConfig.COMPANION_NAME,
    val wakePhrase: String = BellaConfig.DEFAULT_WAKE_PHRASE,
    val wakeSensitivity: Float = 0.55f,
    val voiceName: String = BellaConfig.DEFAULT_VOICE_NAME,
    val voiceAccent: String = BellaConfig.DEFAULT_VOICE_ACCENT,
    val liveModel: String = BellaConfig.DEFAULT_LIVE_MODEL,
    val liveFallbackModel: String = BellaConfig.DEFAULT_LIVE_FALLBACK_MODEL,
    val reasoningModel: String = BellaConfig.DEFAULT_REASONING_MODEL,
    val groqSttModel: String = BellaConfig.DEFAULT_GROQ_STT_MODEL,
    val groqLlmModel: String = BellaConfig.DEFAULT_GROQ_LLM_MODEL,
    val targetFps: Int = BellaConfig.DEFAULT_TARGET_FPS,
    val burnInShiftEnabled: Boolean = true,
    val autoStartOnBoot: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val geminiApiKey: String = "",
    val groqApiKey: String = ""
) {
    fun effectiveGeminiKey(): String = geminiApiKey.trim().ifBlank { BuildConfig.GEMINI_API_KEY.trim() }
    fun effectiveGroqKey(): String = groqApiKey.trim().ifBlank { BuildConfig.GROQ_API_KEY.trim() }
}

interface SettingsStore {
    val settings: Flow<BellaSettings>
    suspend fun saveGeminiKey(rawKey: String)
    suspend fun saveGroqKey(rawKey: String)
    override suspend fun updateModels(
        liveModel: String,
        liveFallbackModel: String,
        reasoningModel: String,
        groqSttModel: String,
        groqLlmModel: String
    )
    override suspend fun updateVoiceAndWake(
        voiceName: String,
        voiceAccent: String,
        wakePhrase: String,
        wakeSensitivity: Float
    )
    suspend fun updateDisplayOptions(targetFps: Int, burnInShiftEnabled: Boolean)
    suspend fun setAutoStartOnBoot(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
}

@Singleton
class BellaPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsStore {
    private val bootPrefs = context.getSharedPreferences(BOOT_PREFS, Context.MODE_PRIVATE)

    override val settings: Flow<BellaSettings> = context.bellaDataStore.data.map { prefs ->
        val sealedGemini = prefs[KEY_GEMINI_SEALED].orEmpty()
        val sealedGroq = prefs[KEY_GROQ_SEALED].orEmpty()
        BellaSettings(
            companionName = prefs[KEY_COMPANION_NAME] ?: BellaConfig.COMPANION_NAME,
            wakePhrase = prefs[KEY_WAKE_PHRASE] ?: BellaConfig.DEFAULT_WAKE_PHRASE,
            wakeSensitivity = prefs[KEY_WAKE_SENSITIVITY] ?: 0.55f,
            voiceName = prefs[KEY_VOICE_NAME] ?: BellaConfig.DEFAULT_VOICE_NAME,
            voiceAccent = prefs[KEY_VOICE_ACCENT] ?: BellaConfig.DEFAULT_VOICE_ACCENT,
            liveModel = prefs[KEY_LIVE_MODEL] ?: BellaConfig.DEFAULT_LIVE_MODEL,
            liveFallbackModel = prefs[KEY_LIVE_FALLBACK_MODEL] ?: BellaConfig.DEFAULT_LIVE_FALLBACK_MODEL,
            reasoningModel = prefs[KEY_REASONING_MODEL] ?: BellaConfig.DEFAULT_REASONING_MODEL,
            groqSttModel = prefs[KEY_GROQ_STT_MODEL] ?: BellaConfig.DEFAULT_GROQ_STT_MODEL,
            groqLlmModel = prefs[KEY_GROQ_LLM_MODEL] ?: BellaConfig.DEFAULT_GROQ_LLM_MODEL,
            targetFps = prefs[KEY_TARGET_FPS] ?: BellaConfig.DEFAULT_TARGET_FPS,
            burnInShiftEnabled = prefs[KEY_BURN_IN_SHIFT] ?: true,
            autoStartOnBoot = prefs[KEY_AUTO_START] ?: false,
            onboardingCompleted = prefs[KEY_ONBOARDING_DONE] ?: false,
            geminiApiKey = SecretBox.open(sealedGemini).orEmpty(),
            groqApiKey = SecretBox.open(sealedGroq).orEmpty()
        )
    }

    override suspend fun saveGeminiKey(rawKey: String) {
        val sealed = SecretBox.seal(rawKey.trim()) ?: return
        context.bellaDataStore.edit { it[KEY_GEMINI_SEALED] = sealed }
    }

    override suspend fun saveGroqKey(rawKey: String) {
        val sealed = SecretBox.seal(rawKey.trim()) ?: return
        context.bellaDataStore.edit { it[KEY_GROQ_SEALED] = sealed }
    }

    override suspend fun updateModels(
        liveModel: String,
        liveFallbackModel: String,
        reasoningModel: String,
        groqSttModel: String,
        groqLlmModel: String
    ) {
        context.bellaDataStore.edit { prefs ->
            prefs[KEY_LIVE_MODEL] = liveModel.trim().ifBlank { BellaConfig.DEFAULT_LIVE_MODEL }
            prefs[KEY_LIVE_FALLBACK_MODEL] =
                liveFallbackModel.trim().ifBlank { BellaConfig.DEFAULT_LIVE_FALLBACK_MODEL }
            prefs[KEY_REASONING_MODEL] = reasoningModel.trim().ifBlank { BellaConfig.DEFAULT_REASONING_MODEL }
            prefs[KEY_GROQ_STT_MODEL] = groqSttModel.trim().ifBlank { BellaConfig.DEFAULT_GROQ_STT_MODEL }
            prefs[KEY_GROQ_LLM_MODEL] = groqLlmModel.trim().ifBlank { BellaConfig.DEFAULT_GROQ_LLM_MODEL }
        }
    }

    override suspend fun updateVoiceAndWake(
        voiceName: String,
        voiceAccent: String,
        wakePhrase: String,
        wakeSensitivity: Float
    ) {
        context.bellaDataStore.edit { prefs ->
            prefs[KEY_VOICE_NAME] = voiceName.trim().ifBlank { BellaConfig.DEFAULT_VOICE_NAME }
            prefs[KEY_VOICE_ACCENT] = voiceAccent.trim().ifBlank { BellaConfig.DEFAULT_VOICE_ACCENT }
            prefs[KEY_WAKE_PHRASE] = wakePhrase.trim().ifBlank { BellaConfig.DEFAULT_WAKE_PHRASE }
            prefs[KEY_WAKE_SENSITIVITY] = wakeSensitivity.coerceIn(0.1f, 0.95f)
        }
    }

    override suspend fun updateDisplayOptions(targetFps: Int, burnInShiftEnabled: Boolean) {
        val cleanFps = if (targetFps >= 120) BellaConfig.HIGH_TARGET_FPS else BellaConfig.DEFAULT_TARGET_FPS
        context.bellaDataStore.edit { prefs ->
            prefs[KEY_TARGET_FPS] = cleanFps
            prefs[KEY_BURN_IN_SHIFT] = burnInShiftEnabled
        }
    }

    override suspend fun setAutoStartOnBoot(enabled: Boolean) {
        bootPrefs.edit { putBoolean(KEY_BOOT_ENABLED, enabled) }
        context.bellaDataStore.edit { it[KEY_AUTO_START] = enabled }
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.bellaDataStore.edit { it[KEY_ONBOARDING_DONE] = completed }
    }

    companion object {
        const val BOOT_PREFS = "bella_boot_prefs"
        const val KEY_BOOT_ENABLED = "auto_start_on_boot"

        private val KEY_COMPANION_NAME = stringPreferencesKey("companion_name")
        private val KEY_WAKE_PHRASE = stringPreferencesKey("wake_phrase")
        private val KEY_WAKE_SENSITIVITY = floatPreferencesKey("wake_sensitivity")
        private val KEY_VOICE_NAME = stringPreferencesKey("voice_name")
        private val KEY_VOICE_ACCENT = stringPreferencesKey("voice_accent")
        private val KEY_LIVE_MODEL = stringPreferencesKey("live_model")
        private val KEY_LIVE_FALLBACK_MODEL = stringPreferencesKey("live_fallback_model")
        private val KEY_REASONING_MODEL = stringPreferencesKey("reasoning_model")
        private val KEY_GROQ_STT_MODEL = stringPreferencesKey("groq_stt_model")
        private val KEY_GROQ_LLM_MODEL = stringPreferencesKey("groq_llm_model")
        private val KEY_TARGET_FPS = intPreferencesKey("target_fps")
        private val KEY_BURN_IN_SHIFT = booleanPreferencesKey("burn_in_shift")
        private val KEY_AUTO_START = booleanPreferencesKey("auto_start_on_boot")
        private val KEY_ONBOARDING_DONE = booleanPreferencesKey("onboarding_completed")
        private val KEY_GEMINI_SEALED = stringPreferencesKey("gemini_api_key_sealed")
        private val KEY_GROQ_SEALED = stringPreferencesKey("groq_api_key_sealed")
    }
}
