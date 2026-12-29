package com.arnavhavoc.bella.ui

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: BellaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        hideSystemBars()

        setContent {
            val uiState by viewModel.uiState.collectAsState()

            LaunchedEffect(uiState.settings.targetFps) {
                applyPreferredRefreshRate(uiState.settings.targetFps)
            }

            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = Color.Black,
                    surface = Color(0xFF10161F),
                    primary = Color(0xFF38F2FF),
                    onPrimary = Color.Black
                )
            ) {
                when (uiState.activeScreen) {
                    ActiveScreen.FACE -> BellaFaceScreen(
                        settings = uiState.settings,
                        character = uiState.character,
                        onTap = viewModel::onTapFace,
                        onDoubleTap = viewModel::onDoubleTapFace,
                        onLongPress = viewModel::openSettings,
                        onPet = viewModel::onPetFace,
                        onGazeDragEnd = viewModel::onGazeDragEnd
                    )

                    ActiveScreen.ONBOARDING -> OnboardingWizardScreen(
                        uiState = uiState,
                        onStepChange = viewModel::setOnboardingStep,
                        onTestGemini = viewModel::testGeminiKey,
                        onTestGroq = viewModel::testGroqKey,
                        onFinish = viewModel::completeOnboarding
                    )

                    ActiveScreen.SETTINGS -> SettingsScreen(
                        uiState = uiState,
                        onBack = viewModel::openFace,
                        onOpenOnboarding = { viewModel.openOnboarding(0) },
                        onSaveGeminiKey = viewModel::saveGeminiKey,
                        onSaveGroqKey = viewModel::saveGroqKey,
                        onTestGemini = viewModel::testGeminiKey,
                        onTestGroq = viewModel::testGroqKey,
                        onSaveModels = viewModel::saveModels,
                        onSaveVoiceAndWake = viewModel::saveVoiceAndWake,
                        onSaveDisplay = viewModel::saveDisplayOptions,
                        onToggleBootStart = viewModel::setAutoStartOnBoot,
                        onPreviewExpression = viewModel::previewExpression,
                        onClearLatency = viewModel::clearLatencySamples
                    )
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    private fun applyPreferredRefreshRate(targetFps: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val display = display ?: return
        val bestMode = display.supportedModes
            .minByOrNull { kotlin.math.abs(it.refreshRate - targetFps.toFloat()) }
            ?: return
        val lp = window.attributes
        if (lp.preferredDisplayModeId != bestMode.modeId) {
            lp.preferredDisplayModeId = bestMode.modeId
            window.attributes = lp
        }
    }
}
