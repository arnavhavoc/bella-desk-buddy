package com.arnavhavoc.bella.ui

import com.arnavhavoc.bella.brain.AiProviderTester
import com.arnavhavoc.bella.brain.ProviderTestResult
import com.arnavhavoc.bella.character.CharacterExpression
import com.arnavhavoc.bella.character.CharacterMood
import com.arnavhavoc.bella.core.InMemoryLatencyTracker
import com.arnavhavoc.bella.data.BellaSettings
import com.arnavhavoc.bella.data.SettingsStore
import com.arnavhavoc.bella.service.ThermalSnapshot
import com.arnavhavoc.bella.service.ThermalSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BellaViewModelTest {

    private class FakeSettingsStore : SettingsStore {
        override val settings = MutableStateFlow(BellaSettings(onboardingCompleted = true))
        override suspend fun saveGeminiKey(rawKey: String) {
            settings.update { it.copy(geminiApiKey = rawKey.trim()) }
        }
        override suspend fun saveGroqKey(rawKey: String) {
            settings.update { it.copy(groqApiKey = rawKey.trim()) }
        }
        override suspend fun updateModels(
            liveModel: String,
            liveFallbackModel: String,
            reasoningModel: String,
            groqSttModel: String,
            groqLlmModel: String
        ) {
            settings.update {
                it.copy(
                    liveModel = liveModel,
                    liveFallbackModel = liveFallbackModel,
                    reasoningModel = reasoningModel,
                    groqSttModel = groqSttModel,
                    groqLlmModel = groqLlmModel
                )
            }
        }
        override suspend fun updateVoiceAndWake(
            voiceName: String,
            voiceAccent: String,
            wakePhrase: String,
            wakeSensitivity: Float
        ) {
            settings.update {
                it.copy(
                    voiceName = voiceName,
                    voiceAccent = voiceAccent,
                    wakePhrase = wakePhrase,
                    wakeSensitivity = wakeSensitivity
                )
            }
        }
        override suspend fun updateDisplayOptions(targetFps: Int, burnInShiftEnabled: Boolean) {
            settings.update { it.copy(targetFps = targetFps, burnInShiftEnabled = burnInShiftEnabled) }
        }
        override suspend fun setAutoStartOnBoot(enabled: Boolean) {
            settings.update { it.copy(autoStartOnBoot = enabled) }
        }
        override suspend fun setOnboardingCompleted(completed: Boolean) {
            settings.update { it.copy(onboardingCompleted = completed) }
        }
    }

    private class FakeProviderTester : AiProviderTester {
        override suspend fun testGeminiInteractions(apiKey: String, model: String) =
            ProviderTestResult("Gemini Interactions", model, true, 200, 42L, "Connected: OK")

        override suspend fun testGroqChat(apiKey: String, model: String) =
            ProviderTestResult("Groq", model, true, 200, 28L, "Connected: OK")
    }

    private class FakeThermalSource : ThermalSource {
        override fun sample() = ThermalSnapshot(33.5f, charging = true, isWarm = false, isHot = false)
    }

    private lateinit var viewModel: BellaViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = BellaViewModel(
            preferences = FakeSettingsStore(),
            providerTester = FakeProviderTester(),
            latencyRecorder = InMemoryLatencyTracker(),
            thermalMonitor = FakeThermalSource()
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `petting increases affection and triggers petting hearts`() {
        val startAffection = viewModel.uiState.value.character.affection
        viewModel.onPetFace(0.2f, -0.1f)
        val charState = viewModel.uiState.value.character
        assertEquals(CharacterExpression.PETTING, charState.expression)
        assertEquals(startAffection + 1, charState.affection)
    }

    @Test
    fun `four rapid pokes make Bella angry`() {
        repeat(3) { i ->
            viewModel.onTapFace(0f, 0f, nowMs = 1000L + i * 200L)
            assertEquals(CharacterExpression.HAPPY, viewModel.uiState.value.character.expression)
        }
        viewModel.onTapFace(0f, 0f, nowMs = 1800L)
        assertEquals(CharacterExpression.ANGRY, viewModel.uiState.value.character.expression)
    }

    @Test
    fun `double tap toggles sleeping mood`() {
        viewModel.onDoubleTapFace()
        assertEquals(CharacterMood.SLEEPING, viewModel.uiState.value.character.mood)
        viewModel.onDoubleTapFace()
        assertEquals(CharacterMood.IDLE, viewModel.uiState.value.character.mood)
    }

    @Test
    fun `provider tests update UI results`() = runTest {
        viewModel.testGeminiKey("abc", "gemini-4-hydrogen")
        viewModel.testGroqKey("xyz", "openai/gpt-oss-120b")

        assertTrue(viewModel.uiState.value.geminiTest.lastResult?.success == true)
        assertTrue(viewModel.uiState.value.groqTest.lastResult?.success == true)
    }
}
