package com.arnavhavoc.bella.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.arnavhavoc.bella.character.BellaFaceCanvas
import com.arnavhavoc.bella.character.CharacterUiState

@Composable
fun OnboardingWizardScreen(
    uiState: BellaUiState,
    onStepChange: (Int) -> Unit,
    onTestGemini: (String, String) -> Unit,
    onTestGroq: (String, String) -> Unit,
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    var micGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val micLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        micGranted = granted
    }

    var geminiInput by remember(uiState.settings.geminiApiKey) {
        mutableStateOf(uiState.settings.geminiApiKey)
    }
    var groqInput by remember(uiState.settings.groqApiKey) {
        mutableStateOf(uiState.settings.groqApiKey)
    }

    val step = uiState.onboardingStep

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(20.dp)
    ) {
        BellaFaceCanvas(
            state = CharacterUiState(),
            targetFps = uiState.settings.targetFps,
            burnInShiftEnabled = uiState.settings.burnInShiftEnabled,
            onTap = { _, _ -> },
            onDoubleTap = {},
            onLongPress = {},
            onPet = { _, _ -> },
            onGazeDragEnd = {},
            modifier = Modifier.weight(0.38f)
        )

        Spacer(Modifier.width(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF10161F)),
            modifier = Modifier
                .weight(0.62f)
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Setup (${step + 1} / 4)",
                        color = Color(0xFF80E5FF),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onFinish) { Text("Skip to face") }
                }

                when (step) {
                    0 -> {
                        Text(
                            text = "Hi, I'm ${uiState.settings.companionName}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "I live on your Redmi Note 10 Pro in true-black AMOLED desk mode " +
                                "and control your Windows 11 PC only — never your phone.",
                            color = Color(0xFFCFD8DC)
                        )
                        Text(
                            text = "Default voice: ${uiState.settings.voiceName} (${uiState.settings.voiceAccent})",
                            color = Color(0xFF80E5FF)
                        )
                    }

                    1 -> {
                        Text(
                            text = "Microphone Permission",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Needed for \"${uiState.settings.wakePhrase}\" and voice conversations. " +
                                "No audio leaves your phone before the wake word.",
                            color = Color(0xFFCFD8DC)
                        )
                        Button(onClick = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }) {
                            Text(if (micGranted) "Microphone Granted" else "Allow Microphone")
                        }
                    }

                    2 -> {
                        Text(
                            text = "MIUI 13.0.10 Background Survival",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "MIUI aggressively kills background apps. On App Info, enable:\n" +
                                "• Autostart → ON\n" +
                                "• Battery saver → No restrictions\n" +
                                "• Other permissions → Show on Lock screen + Display pop-up windows while running in the background\n" +
                                "• Recents switcher → long-press Bella card → tap Padlock",
                            color = Color(0xFFCFD8DC)
                        )
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                    Uri.fromParts("package", context.packageName, null)
                                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            }
                        ) {
                            Text("Open Bella App Info")
                        }
                    }

                    else -> {
                        Text(
                            text = "API Keys & Connection Test",
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        OutlinedTextField(
                            value = geminiInput,
                            onValueChange = { geminiInput = it },
                            label = { Text("Gemini API Key") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onTestGemini(geminiInput, uiState.settings.reasoningModel) },
                                enabled = !uiState.geminiTest.running
                            ) {
                                Text(if (uiState.geminiTest.running) "Testing..." else "Test Gemini")
                            }
                            uiState.geminiTest.lastResult?.let {
                                Text(
                                    text = it.message,
                                    color = if (it.success) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = groqInput,
                            onValueChange = { groqInput = it },
                            label = { Text("Groq API Key") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onTestGroq(groqInput, uiState.settings.groqLlmModel) },
                                enabled = !uiState.groqTest.running
                            ) {
                                Text(if (uiState.groqTest.running) "Testing..." else "Test Groq")
                            }
                            uiState.groqTest.lastResult?.let {
                                Text(
                                    text = it.message,
                                    color = if (it.success) Color(0xFF69F0AE) else Color(0xFFFF8A80),
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (step > 0) {
                        OutlinedButton(onClick = { onStepChange(step - 1) }) { Text("Back") }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (step < 3) {
                        Button(onClick = { onStepChange(step + 1) }) { Text("Next") }
                    } else {
                        Button(onClick = onFinish) { Text("Wake Bella") }
                    }
                }
            }
        }
    }
}
