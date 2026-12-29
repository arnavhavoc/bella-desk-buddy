package com.arnavhavoc.bella.character

import com.arnavhavoc.bella.core.BellaConfig
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterPhysicsTest {

    @Test
    fun `burn in shift stays within configured dp bounds`() {
        for (sec in 0..360 step 15) {
            val (dx, dy) = CharacterPhysics.computeBurnInShiftDp(sec.toDouble(), enabled = true)
            assertTrue(abs(dx) <= BellaConfig.BURN_IN_SHIFT_MAX_DP + 0.001f)
            assertTrue(abs(dy) <= BellaConfig.BURN_IN_SHIFT_MAX_DP + 0.001f)
        }
        assertEquals(0f to 0f, CharacterPhysics.computeBurnInShiftDp(42.0, enabled = false))
    }

    @Test
    fun `petting shows hearts and angry shows anger vein`() {
        val petPose = CharacterPhysics.targetPose(
            CharacterUiState(expression = CharacterExpression.PETTING),
            blinking = false
        )
        assertTrue(petPose.showHearts)
        assertFalse(petPose.showAngerVein)

        val angryPose = CharacterPhysics.targetPose(
            CharacterUiState(expression = CharacterExpression.ANGRY),
            blinking = false
        )
        assertTrue(angryPose.showAngerVein)
        assertTrue(angryPose.browTilt > 0.5f)
    }

    @Test
    fun `sleeping keeps eyes closed and shows zzz`() {
        val sleepPose = CharacterPhysics.targetPose(
            CharacterUiState(mood = CharacterMood.SLEEPING),
            blinking = false
        )
        assertTrue(sleepPose.showZzz)
        assertTrue(sleepPose.eyeOpenness < 0.1f)
    }
}
