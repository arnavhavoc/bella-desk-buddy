package com.arnavhavoc.bella.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.arnavhavoc.bella.character.CharacterExpression
import com.arnavhavoc.bella.core.BellaConfig
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: BellaUiState,
    onBack: () -> Unit,
    onOpenOnboarding: () -> Unit,
    onSaveGeminiKey: (String) -> Unit,
    onSaveGroqKey: (String) -> Unit,
    onTestGemini: (key: String, model: String) -> Unit,
    onTestGroq: (key: String, model: String) -> Unit,
    onSaveModels: (live: String, liveFallback: String, reasoning: String, groqStt: String, groqLlm: String) -> Unit,
    onSaveVoiceAndWake: (voice: String, accent: String, wakePhrase: String, sensitivity: Float) -> Unit,
    onSaveDisplay: (fps: Int, burnInShift: Boolean) -> Unit,
    onToggleBootStart: (Boolean) -> Unit,
    onPreviewExpression: (CharacterExpression) -> Unit,
    onClearLatency: () -> Unit
) {
    val s = uiState.settings
    var geminiKey by remember(s.geminiApiKey) { mutableStateOf(s.geminiApiKey) }
    var groqKey by remember(s.groqApiKey) { mutableStateOf(s.groqApiKey) }
    var liveModel by remember(s.liveModel) { mutableStateOf(s.liveModel) }
    var liveFallbackModel by remember(s.liveFallbackModel) { mutableStateOf(s.liveFallbackModel) }
    var reasoningModel by remember(s.reasoningModel) { mutableStateOf(s.reasoningModel) }
    var groqSttModel by remember(s.groqSttModel) { mutableStateOf(s.groqSttModel) }
    var groqLlmModel by remember(s.groqLlmModel) { mutableStateOf(s.groqLlmModel) }
    var voiceName by remember(s.voiceName) { mutableStateOf(s.voiceName) }
    var voiceAccent by remember(s.voiceAccent) { mutableStateOf(s.voiceAccent) }
    var wakePhrase by remember(s.wakePhrase) { mutableStateOf(s.wakePhrase) }
    var wakeSensitivity by remember(s.wakeSensitivity) { mutableFloatStateOf(s.wakeSensitivity) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 24.dp, vertical = 14.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "${s.companionName} Settings",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = onOpenOnboarding) {
                Text("MIUI 13 Wizard")
            }
        }

        // 1. API Keys & Connection Tests
        SettingsCard(title = "API Keys (Android Keystore Encrypted)") {
            OutlinedTextField(
                value = geminiKey,
                onValueChange = { geminiKey = it },
                label = { Text("Gemini API Key (Google AI Studio)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onSaveGeminiKey(geminiKey) }) { Text("Save Gemini") }
                Button(
                    onClick = { onTestGemini(geminiKey, reasoningModel) },
                    enabled = !uiState.geminiTest.running
                ) {
                    Text(if (uiState.geminiTest.running) "Testing..." else "Test key")
                }
            }
            uiState.geminiTest.lastResult?.let { res ->
                Text(
                    text = "${res.provider} (${res.model}): ${res.message}",
                    color = if (res.success) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(6.dp))

            OutlinedTextField(
                value = groqKey,
                onValueChange = { groqKey = it },
                label = { Text("Groq API Key") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onSaveGroqKey(groqKey) }) { Text("Save Groq") }
                Button(
                    onClick = { onTestGroq(groqKey, groqLlmModel) },
                    enabled = !uiState.groqTest.running
                ) {
                    Text(if (uiState.groqTest.running) "Testing..." else "Test key")
                }
            }
            uiState.groqTest.lastResult?.let { res ->
                Text(
                    text = "${res.provider} (${res.model}): ${res.message}",
                    color = if (res.success) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        // 2. Configurable Model IDs
        SettingsCard(title = "Model IDs (Never hardcoded in logic)") {
            OutlinedTextField(
                value = liveModel,
                onValueChange = { liveModel = it },
                label = { Text("Gemini Live primary") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = liveFallbackModel,
                onValueChange = { liveFallbackModel = it },
                label = { Text("Gemini Live fallback") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = reasoningModel,
                onValueChange = { reasoningModel = it },
                label = { Text("Gemini Interactions / Vision model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = groqSttModel,
                onValueChange = { groqSttModel = it },
                label = { Text("Groq fallback STT model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = groqLlmModel,
                onValueChange = { groqLlmModel = it },
                label = { Text("Groq fallback LLM model") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    onSaveModels(liveModel, liveFallbackModel, reasoningModel, groqSttModel, groqLlmModel)
                }
            ) {
                Text("Save Model IDs")
            }
        }

        // 3. Voice, Accent & Wake Word
        SettingsCard(title = "Voice, Accent & Wake Word") {
            Text("Built-in female voice", color = Color(0xFFB0BEC5), style = MaterialTheme.typography.bodySmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Aoede", "Kore", "Leda", "Sulafat").forEach { option ->
                    FilterChip(
                        selected = voiceName == option,
                        onClick = { voiceName = option },
                        label = { Text(option) }
                    )
                }
            }
            OutlinedTextField(
                value = voiceAccent,
                onValueChange = { voiceAccent = it },
                label = { Text("Voice Accent / Style") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = wakePhrase,
                onValueChange = { wakePhrase = it },
                label = { Text("Wake Phrase") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Wake sensitivity: ${String.format(Locale.US, "%.2f", wakeSensitivity)}",
                color = Color.White
            )
            Slider(
                value = wakeSensitivity,
                onValueChange = { wakeSensitivity = it },
                valueRange = 0.1f..0.95f
            )
            Button(onClick = { onSaveVoiceAndWake(voiceName, voiceAccent, wakePhrase, wakeSensitivity) }) {
                Text("Save Voice & Wake")
            }
        }

        // 4. Display & MIUI 13 Desk Mode
        SettingsCard(title = "AMOLED Desk Display & Device (Redmi Note 10 Pro)") {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("120 fps high refresh (default 60 fps)", color = Color.White, modifier = Modifier.weight(1f))
                Switch(
                    checked = s.targetFps >= BellaConfig.HIGH_TARGET_FPS,
                    onCheckedChange = { high ->
                        onSaveDisplay(
                            if (high) BellaConfig.HIGH_TARGET_FPS else BellaConfig.DEFAULT_TARGET_FPS,
                            s.burnInShiftEnabled
                        )
                    }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("AMOLED burn-in pixel shift", color = Color.White, modifier = Modifier.weight(1f))
                Switch(
                    checked = s.burnInShiftEnabled,
                    onCheckedChange = { onSaveDisplay(s.targetFps, it) }
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Auto-start after phone reboot", color = Color.White, modifier = Modifier.weight(1f))
                Switch(
                    checked = s.autoStartOnBoot,
                    onCheckedChange = onToggleBootStart
                )
            }
            Text(
                text = "Thermal: ${String.format(Locale.US, "%.1f", uiState.thermal.batteryCelsius)}°C" +
                    (if (uiState.thermal.charging) " · Charging" else "") +
                    (if (uiState.thermal.isHot) " · HOT" else if (uiState.thermal.isWarm) " · Warm" else " · Normal"),
                color = Color(0xFFB0BEC5),
                style = MaterialTheme.typography.bodySmall
            )
        }

        // 5. Debug & Per-Stage Latency
        SettingsCard(title = "Debug: Expressions & Stage Latency") {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    CharacterExpression.HAPPY,
                    CharacterExpression.PETTING,
                    CharacterExpression.ANGRY,
                    CharacterExpression.SHY,
                    CharacterExpression.SURPRISED,
                    CharacterExpression.SAD,
                    CharacterExpression.CONFUSED
                ).forEach { expr ->
                    OutlinedButton(
                        onClick = {
                            onPreviewExpression(expr)
                            onBack()
                        }
                    ) {
                        Text(expr.name.lowercase())
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Recorded latency stages (${uiState.latencySamples.size})", color = Color.White, modifier = Modifier.weight(1f))
                OutlinedButton(onClick = onClearLatency) { Text("Clear") }
            }
            if (uiState.latencySamples.isEmpty()) {
                Text("Run 'Test key' above to record live stage latency.", color = Color(0xFF90A4AE))
            } else {
                uiState.latencySamples.takeLast(8).reversed().forEach { sample ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "${sample.stage}: ${sample.durationMs} ms",
                            color = if (sample.success) Color(0xFF80D8FF) else Color(0xFFFF8A80),
                            modifier = Modifier.width(240.dp)
                        )
                        Text(sample.detail, color = Color(0xFFB0BEC5), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF10161F)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF80E5FF),
                fontWeight = FontWeight.Medium
            )
            content()
        }
    }
}
