package com.arnavhavoc.bella.character

import com.arnavhavoc.bella.core.BellaConfig
import kotlin.math.PI
import kotlin.math.sin

enum class CharacterMood {
    IDLE,
    LISTENING,
    THINKING,
    SEARCHING,
    SPEAKING,
    TYPING,
    MUSIC_VIBING,
    GAMING,
    SLEEPY,
    SLEEPING
}

enum class CharacterExpression {
    NONE,
    HAPPY,
    PETTING,
    ANGRY,
    SHY,
    SURPRISED,
    SAD,
    CONFUSED,
    ERROR,
    SUCCESS,
    REMINDER
}

data class CharacterUiState(
    val mood: CharacterMood = CharacterMood.IDLE,
    val expression: CharacterExpression = CharacterExpression.NONE,
    val gazeX: Float = 0f,
    val gazeY: Float = 0f,
    val speechLevel: Float = 0f,
    val affection: Int = 50,
    val pokeCount: Int = 0,
    val petHeartSeed: Long = 0L,
    val charging: Boolean = false,
    val spectrumBands: List<Float> = emptyList(),
    val statusCaption: String = ""
)

data class CharacterPose(
    val eyeOpenness: Float = 1f,
    val eyeWidthScale: Float = 1f,
    val eyeHeightScale: Float = 1f,
    val happyCurve: Float = 0f,
    val browTilt: Float = 0f,
    val mouthOpen: Float = 0.08f,
    val mouthSmile: Float = 0.35f,
    val blushAlpha: Float = 0.15f,
    val showAngerVein: Boolean = false,
    val showHearts: Boolean = false,
    val showZzz: Boolean = false,
    val edgeGlowHex: Long = 0x00000000L,
    val squashX: Float = 1f,
    val squashY: Float = 1f
)

object CharacterPhysics {
    fun computeBurnInShiftDp(timeSec: Double, enabled: Boolean): Pair<Float, Float> {
        if (!enabled) return 0f to 0f
        val x = (sin(timeSec * (2.0 * PI / 180.0)) * BellaConfig.BURN_IN_SHIFT_MAX_DP).toFloat()
        val y = (sin(timeSec * (2.0 * PI / 240.0) + 1.1) * (BellaConfig.BURN_IN_SHIFT_MAX_DP * 0.65f)).toFloat()
        return x to y
    }

    fun targetPose(state: CharacterUiState, blinking: Boolean): CharacterPose {
        val base = when (state.mood) {
            CharacterMood.IDLE -> CharacterPose()
            CharacterMood.LISTENING -> CharacterPose(
                eyeOpenness = 1.08f,
                eyeWidthScale = 1.05f,
                eyeHeightScale = 1.08f,
                mouthSmile = 0.45f,
                edgeGlowHex = 0xFF00E5FFL,
                squashX = 1.02f,
                squashY = 1.03f
            )
            CharacterMood.THINKING -> CharacterPose(
                eyeOpenness = 0.85f,
                browTilt = -0.35f,
                mouthOpen = 0.05f,
                mouthSmile = 0.05f,
                edgeGlowHex = 0xFF7C4DFFL
            )
            CharacterMood.SEARCHING -> CharacterPose(
                eyeOpenness = 0.95f,
                browTilt = -0.25f,
                mouthSmile = 0.1f,
                edgeGlowHex = 0xFF40C4FFL
            )
            CharacterMood.SPEAKING -> CharacterPose(
                eyeOpenness = 1.0f,
                mouthOpen = (0.15f + state.speechLevel * 0.75f).coerceIn(0.12f, 0.95f),
                mouthSmile = 0.55f,
                edgeGlowHex = 0xFF00E5FFL,
                squashY = 1f + state.speechLevel * 0.04f
            )
            CharacterMood.TYPING -> CharacterPose(
                eyeOpenness = 0.9f,
                mouthSmile = 0.25f,
                edgeGlowHex = 0xFF64FFDAL
            )
            CharacterMood.MUSIC_VIBING -> CharacterPose(
                eyeOpenness = 0.85f,
                happyCurve = 0.5f,
                mouthSmile = 0.7f,
                blushAlpha = 0.35f,
                edgeGlowHex = 0xFFFF4081L
            )
            CharacterMood.GAMING -> CharacterPose(
                eyeOpenness = 0.92f,
                browTilt = 0.2f,
                mouthSmile = 0.25f,
                edgeGlowHex = 0xFF7C4DFFL
            )
            CharacterMood.SLEEPY -> CharacterPose(
                eyeOpenness = 0.42f,
                mouthOpen = 0.2f,
                mouthSmile = 0f,
                blushAlpha = 0.2f
            )
            CharacterMood.SLEEPING -> CharacterPose(
                eyeOpenness = 0.05f,
                happyCurve = 0.2f,
                mouthOpen = 0.08f,
                mouthSmile = 0.1f,
                showZzz = true
            )
        }

        val expressed = when (state.expression) {
            CharacterExpression.NONE -> base
            CharacterExpression.HAPPY -> base.copy(
                happyCurve = 0.95f,
                mouthSmile = 0.95f,
                mouthOpen = 0.22f,
                blushAlpha = 0.55f,
                squashX = 1.05f,
                squashY = 0.96f
            )
            CharacterExpression.PETTING -> base.copy(
                happyCurve = 1.0f,
                mouthSmile = 0.9f,
                blushAlpha = 0.7f,
                showHearts = true,
                edgeGlowHex = 0xFFFF6EC7L,
                squashX = 1.04f,
                squashY = 0.95f
            )
            CharacterExpression.ANGRY -> base.copy(
                eyeOpenness = 0.65f,
                browTilt = 0.9f,
                mouthSmile = -0.65f,
                mouthOpen = 0.18f,
                blushAlpha = 0.3f,
                showAngerVein = true,
                edgeGlowHex = 0xFFFF3D57L,
                squashX = 0.97f,
                squashY = 1.04f
            )
            CharacterExpression.SHY -> base.copy(
                eyeOpenness = 0.85f,
                browTilt = -0.45f,
                mouthSmile = 0.2f,
                blushAlpha = 0.85f
            )
            CharacterExpression.SURPRISED -> base.copy(
                eyeOpenness = 1.2f,
                eyeWidthScale = 1.12f,
                eyeHeightScale = 1.15f,
                browTilt = -0.6f,
                mouthOpen = 0.65f,
                mouthSmile = 0f,
                squashX = 0.96f,
                squashY = 1.06f
            )
            CharacterExpression.SAD -> base.copy(
                eyeOpenness = 0.75f,
                browTilt = -0.75f,
                mouthSmile = -0.55f,
                blushAlpha = 0.1f,
                edgeGlowHex = 0xFF448AFFL
            )
            CharacterExpression.CONFUSED -> base.copy(
                eyeOpenness = 0.9f,
                browTilt = -0.5f,
                mouthSmile = -0.15f
            )
            CharacterExpression.ERROR -> base.copy(
                eyeOpenness = 0.7f,
                browTilt = 0.45f,
                mouthSmile = -0.5f,
                edgeGlowHex = 0xFFFF5252L
            )
            CharacterExpression.SUCCESS -> base.copy(
                happyCurve = 0.85f,
                mouthSmile = 0.85f,
                blushAlpha = 0.45f,
                edgeGlowHex = 0xFF00E676L
            )
            CharacterExpression.REMINDER -> base.copy(
                eyeOpenness = 1.1f,
                mouthSmile = 0.55f,
                edgeGlowHex = 0xFFFFAB40L
            )
        }

        return if (blinking && state.mood != CharacterMood.SLEEPING && state.expression != CharacterExpression.PETTING) {
            expressed.copy(eyeOpenness = 0.04f)
        } else {
            expressed
        }
    }
}
