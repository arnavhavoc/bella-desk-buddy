package com.arnavhavoc.bella.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arnavhavoc.bella.brain.AiProviderTester
import com.arnavhavoc.bella.brain.ProviderTestResult
import com.arnavhavoc.bella.character.CharacterExpression
import com.arnavhavoc.bella.character.CharacterMood
import com.arnavhavoc.bella.character.CharacterUiState
import com.arnavhavoc.bella.core.LatencyRecorder
import com.arnavhavoc.bella.core.LatencySample
import com.arnavhavoc.bella.data.BellaSettings
import com.arnavhavoc.bella.data.SettingsStore
import com.arnavhavoc.bella.service.ThermalSnapshot
import com.arnavhavoc.bella.service.ThermalSource
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveScreen {
    FACE,
    ONBOARDING,
    SETTINGS
}

data class ProviderCheckUiState(
    val running: Boolean = false,
    val lastResult: ProviderTestResult? = null
)

data class BellaUiState(
    val settings: BellaSettings = BellaSettings(),
    val loadedSettings: Boolean = false,
    val activeScreen: ActiveScreen = ActiveScreen.FACE,
    val onboardingStep: Int = 0,
    val character: CharacterUiState = CharacterUiState(),
    val geminiTest: ProviderCheckUiState = ProviderCheckUiState(),
    val groqTest: ProviderCheckUiState = ProviderCheckUiState(),
    val thermal: ThermalSnapshot = ThermalSnapshot(0f, charging = false, isWarm = false, isHot = false),
    val latencySamples: List<LatencySample> = emptyList()
)

@HiltViewModel
class BellaViewModel @Inject constructor(
    private val preferences: SettingsStore,
    private val providerTester: AiProviderTester,
    private val latencyRecorder: LatencyRecorder,
    private val thermalMonitor: ThermalSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(BellaUiState())
    val uiState: StateFlow<BellaUiState> = _uiState.asStateFlow()

    private var expressionResetJob: Job? = null
    private var lastPokeAtMs = 0L

    init {
        viewModelScope.launch {
            preferences.settings.collect { settings ->
                _uiState.update { current ->
                    val nextScreen = if (!current.loadedSettings && !settings.onboardingCompleted) {
                        ActiveScreen.ONBOARDING
                    } else {
                        current.activeScreen
                    }
                    current.copy(
                        settings = settings,
                        loadedSettings = true,
                        activeScreen = nextScreen
                    )
                }
            }
        }
        viewModelScope.launch {
            latencyRecorder.samples.collect { samples ->
                _uiState.update { it.copy(latencySamples = samples) }
            }
        }
        refreshThermal()
    }

    fun refreshThermal() {
        val snap = thermalMonitor.sample()
        _uiState.update {
            it.copy(
                thermal = snap,
                character = it.character.copy(charging = snap.charging)
            )
        }
    }

    fun openSettings() {
        refreshThermal()
        _uiState.update { it.copy(activeScreen = ActiveScreen.SETTINGS) }
    }

    fun openFace() {
        _uiState.update { it.copy(activeScreen = ActiveScreen.FACE) }
    }

    fun openOnboarding(step: Int = 0) {
        _uiState.update { it.copy(activeScreen = ActiveScreen.ONBOARDING, onboardingStep = step) }
    }

    fun setOnboardingStep(step: Int) {
        _uiState.update { it.copy(onboardingStep = step.coerceIn(0, 3)) }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingCompleted(true)
            _uiState.update { it.copy(activeScreen = ActiveScreen.FACE) }
        }
    }

    fun onTapFace(nx: Float, ny: Float, nowMs: Long = System.currentTimeMillis()) {
        val current = _uiState.value.character
        if (current.mood == CharacterMood.SLEEPING) {
            _uiState.update {
                it.copy(
                    character = it.character.copy(
                        mood = CharacterMood.IDLE,
                        expression = CharacterExpression.SURPRISED,
                        statusCaption = "Mmm... I'm awake!"
                    )
                )
            }
            scheduleExpressionClear(1600L)
            return
        }

        val rapidPoke = (nowMs - lastPokeAtMs) < 2500L
        lastPokeAtMs = nowMs
        val newPokeCount = if (rapidPoke) current.pokeCount + 1 else 1
        val angry = newPokeCount >= 4

        _uiState.update {
            it.copy(
                character = it.character.copy(
                    gazeX = nx * 0.7f,
                    gazeY = ny * 0.7f,
                    pokeCount = newPokeCount,
                    expression = if (angry) CharacterExpression.ANGRY else CharacterExpression.HAPPY,
                    affection = if (angry) (current.affection - 2).coerceAtLeast(0) else current.affection,
                    statusCaption = if (angry) "Hey! Stop poking me!" else ""
                )
            )
        }
        scheduleExpressionClear(if (angry) 2400L else 1200L, resetPokes = angry)
    }

    fun onPetFace(nx: Float, ny: Float) {
        _uiState.update {
            val prev = it.character
            if (prev.mood == CharacterMood.SLEEPING) return@update it
            it.copy(
                character = prev.copy(
                    gazeX = nx * 0.6f,
                    gazeY = ny * 0.6f,
                    expression = CharacterExpression.PETTING,
                    affection = (prev.affection + 1).coerceAtMost(100),
                    pokeCount = 0,
                    petHeartSeed = prev.petHeartSeed + 1L,
                    statusCaption = ""
                )
            )
        }
        scheduleExpressionClear(1800L)
    }

    fun onGazeDragEnd() {
        _uiState.update {
            it.copy(character = it.character.copy(gazeX = 0f, gazeY = 0f))
        }
    }

    fun onDoubleTapFace() {
        _uiState.update {
            val sleeping = it.character.mood == CharacterMood.SLEEPING
            it.copy(
                character = it.character.copy(
                    mood = if (sleeping) CharacterMood.IDLE else CharacterMood.SLEEPING,
                    expression = CharacterExpression.NONE,
                    statusCaption = if (sleeping) "" else "Goodnight..."
                )
            )
        }
    }

    fun previewExpression(expression: CharacterExpression) {
        _uiState.update {
            it.copy(character = it.character.copy(expression = expression))
        }
        if (expression != CharacterExpression.NONE) {
            scheduleExpressionClear(2400L)
        }
    }

    private fun scheduleExpressionClear(delayMs: Long, resetPokes: Boolean = false) {
        expressionResetJob?.cancel()
        expressionResetJob = viewModelScope.launch {
            delay(delayMs)
            _uiState.update {
                it.copy(
                    character = it.character.copy(
                        expression = CharacterExpression.NONE,
                        gazeX = 0f,
                        gazeY = 0f,
                        pokeCount = if (resetPokes) 0 else it.character.pokeCount,
                        statusCaption = ""
                    )
                )
            }
        }
    }

    fun saveGeminiKey(key: String) {
        viewModelScope.launch { preferences.saveGeminiKey(key) }
    }

    fun saveGroqKey(key: String) {
        viewModelScope.launch { preferences.saveGroqKey(key) }
    }

    fun testGeminiKey(keyInput: String, modelInput: String) {
        val model = modelInput.trim().ifBlank { _uiState.value.settings.reasoningModel }
        viewModelScope.launch {
            preferences.saveGeminiKey(keyInput)
            val keyToUse = keyInput.trim().ifBlank { _uiState.value.settings.effectiveGeminiKey() }
            _uiState.update { it.copy(geminiTest = ProviderCheckUiState(running = true)) }
            val result = providerTester.testGeminiInteractions(keyToUse, model)
            _uiState.update { it.copy(geminiTest = ProviderCheckUiState(running = false, lastResult = result)) }
        }
    }

    fun testGroqKey(keyInput: String, modelInput: String) {
        val model = modelInput.trim().ifBlank { _uiState.value.settings.groqLlmModel }
        viewModelScope.launch {
            preferences.saveGroqKey(keyInput)
            val keyToUse = keyInput.trim().ifBlank { _uiState.value.settings.effectiveGroqKey() }
            _uiState.update { it.copy(groqTest = ProviderCheckUiState(running = true)) }
            val result = providerTester.testGroqChat(keyToUse, model)
            _uiState.update { it.copy(groqTest = ProviderCheckUiState(running = false, lastResult = result)) }
        }
    }

    fun saveModels(
        liveModel: String,
        liveFallbackModel: String,
        reasoningModel: String,
        groqSttModel: String,
        groqLlmModel: String
    ) {
        viewModelScope.launch {
            preferences.updateModels(liveModel, liveFallbackModel, reasoningModel, groqSttModel, groqLlmModel)
        }
    }

    fun saveVoiceAndWake(voiceName: String, voiceAccent: String, wakePhrase: String, sensitivity: Float) {
        viewModelScope.launch {
            preferences.updateVoiceAndWake(voiceName, voiceAccent, wakePhrase, sensitivity)
        }
    }

    fun saveDisplayOptions(targetFps: Int, burnInShiftEnabled: Boolean) {
        viewModelScope.launch {
            preferences.updateDisplayOptions(targetFps, burnInShiftEnabled)
        }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setAutoStartOnBoot(enabled)
        }
    }

    fun clearLatencySamples() {
        latencyRecorder.clear()
    }
}
