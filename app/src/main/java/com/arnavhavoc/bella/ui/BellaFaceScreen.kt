package com.arnavhavoc.bella.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arnavhavoc.bella.character.BellaFaceCanvas
import com.arnavhavoc.bella.character.CharacterUiState
import com.arnavhavoc.bella.data.BellaSettings

@Composable
fun BellaFaceScreen(
    settings: BellaSettings,
    character: CharacterUiState,
    onTap: (Float, Float) -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    onPet: (Float, Float) -> Unit,
    onGazeDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        BellaFaceCanvas(
            state = character,
            targetFps = settings.targetFps,
            burnInShiftEnabled = settings.burnInShiftEnabled,
            onTap = onTap,
            onDoubleTap = onDoubleTap,
            onLongPress = onLongPress,
            onPet = onPet,
            onGazeDragEnd = onGazeDragEnd
        )

        if (character.statusCaption.isNotBlank()) {
            Text(
                text = character.statusCaption,
                color = Color(0xCCBDF4FF),
                fontSize = 15.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 18.dp)
            )
        } else {
            Text(
                text = "• tap   •• sleep   — settings   ↔ pet",
                color = Color(0x44FFFFFF),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            )
        }
    }
}
