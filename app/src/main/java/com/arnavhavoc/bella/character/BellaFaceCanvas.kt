package com.arnavhavoc.bella.character

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.arnavhavoc.bella.core.BellaConfig
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

/**
 * Custom Compose Canvas character face tuned for true-black AMOLED desk mode on Redmi Note 10 Pro:
 * - Pure black (#000000) background
 * - Subtle periodic pixel shift to prevent burn-in
 * - Respects display cutout / center punch-hole safe margins
 * - Spring-animated eyes, brows, mouth, blush, hearts (petting), and anger vein (repeated pokes)
 */
@Composable
fun BellaFaceCanvas(
    state: CharacterUiState,
    targetFps: Int,
    burnInShiftEnabled: Boolean,
    onTap: (normalizedX: Float, normalizedY: Float) -> Unit,
    onDoubleTap: () -> Unit,
    onLongPress: () -> Unit,
    onPet: (normalizedX: Float, normalizedY: Float) -> Unit,
    onGazeDragEnd: () -> Unit,
    modifier: Modifier = Modifier
) {
    var blinking by remember { mutableStateOf(false) }
    var timeSec by remember { mutableDoubleStateOf(0.0) }
    var breathPhase by remember { mutableFloatStateOf(0f) }
    var idleDriftX by remember { mutableFloatStateOf(0f) }
    var idleDriftY by remember { mutableFloatStateOf(0f) }

    // Natural blink timer
    LaunchedEffect(state.mood) {
        while (true) {
            delay(Random.nextLong(2600L, 5600L))
            if (state.mood != CharacterMood.SLEEPING) {
                blinking = true
                delay(120L)
                blinking = false
            }
        }
    }

    // Gentle idle gaze wander
    LaunchedEffect(state.mood) {
        while (true) {
            delay(Random.nextLong(2200L, 4800L))
            if (state.mood == CharacterMood.IDLE || state.mood == CharacterMood.THINKING) {
                idleDriftX = (Random.nextFloat() - 0.5f) * 0.35f
                idleDriftY = (Random.nextFloat() - 0.5f) * 0.22f
            } else {
                idleDriftX = 0f
                idleDriftY = 0f
            }
        }
    }

    // Frame clock capped to targetFps (60 default, 120 optional)
    LaunchedEffect(targetFps) {
        val minFrameNs = 1_000_000_000L / targetFps.coerceIn(30, 120)
        var lastDrawnNs = 0L
        val startNs = System.nanoTime()
        while (true) {
            withFrameNanos { nowNs ->
                if (nowNs - lastDrawnNs >= minFrameNs) {
                    lastDrawnNs = nowNs
                    val t = (nowNs - startNs) / 1_000_000_000.0
                    timeSec = t
                    breathPhase = sin(t * 1.8).toFloat()
                }
            }
        }
    }

    val target = remember(state, blinking) { CharacterPhysics.targetPose(state, blinking) }

    val eyeOpen by animateFloatAsState(
        targetValue = target.eyeOpenness,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "eyeOpen"
    )
    val happyCurve by animateFloatAsState(
        targetValue = target.happyCurve,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "happyCurve"
    )
    val browTilt by animateFloatAsState(
        targetValue = target.browTilt,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow),
        label = "browTilt"
    )
    val mouthOpen by animateFloatAsState(
        targetValue = target.mouthOpen,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "mouthOpen"
    )
    val mouthSmile by animateFloatAsState(
        targetValue = target.mouthSmile,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessLow),
        label = "mouthSmile"
    )
    val blushAlpha by animateFloatAsState(
        targetValue = target.blushAlpha,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "blushAlpha"
    )
    val gazeX by animateFloatAsState(
        targetValue = (state.gazeX + idleDriftX).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "gazeX"
    )
    val gazeY by animateFloatAsState(
        targetValue = (state.gazeY + idleDriftY).coerceIn(-1f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessLow),
        label = "gazeY"
    )
    val squashX by animateFloatAsState(
        targetValue = target.squashX,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "squashX"
    )
    val squashY by animateFloatAsState(
        targetValue = target.squashY,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow),
        label = "squashY"
    )

    val density = LocalDensity.current
    val (shiftXDp, shiftYDp) = CharacterPhysics.computeBurnInShiftDp(timeSec, burnInShiftEnabled)
    val shiftXPx = with(density) { shiftXDp.dp.toPx() }
    val shiftYPx = with(density) { shiftYDp.dp.toPx() }
    val punchMarginPx = with(density) { BellaConfig.PUNCH_HOLE_SAFE_MARGIN_DP.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.displayCutout)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { pos ->
                        val nx = ((pos.x / size.width.coerceAtLeast(1)) - 0.5f) * 2f
                        val ny = ((pos.y / size.height.coerceAtLeast(1)) - 0.5f) * 2f
                        onTap(nx.coerceIn(-1f, 1f), ny.coerceIn(-1f, 1f))
                    },
                    onDoubleTap = { onDoubleTap() },
                    onLongPress = { onLongPress() }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { onGazeDragEnd() },
                    onDragCancel = { onGazeDragEnd() }
                ) { change, _ ->
                    change.consume()
                    val nx = ((change.position.x / size.width.coerceAtLeast(1)) - 0.5f) * 2f
                    val ny = ((change.position.y / size.height.coerceAtLeast(1)) - 0.5f) * 2f
                    onPet(nx.coerceIn(-1f, 1f), ny.coerceIn(-1f, 1f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawEdgeGlow(target.edgeGlowHex)

            val usableHeight = (size.height - punchMarginPx * 2f).coerceAtLeast(size.height * 0.65f)
            val base = min(size.width * 0.52f, usableHeight * 0.72f)
            val centerX = size.width * 0.5f + shiftXPx
            val centerY = size.height * 0.5f + shiftYPx + breathPhase * base * 0.012f

            scale(scaleX = squashX, scaleY = squashY, pivot = Offset(centerX, centerY)) {
                val eyeSpacing = base * 0.54f
                val eyeY = centerY - base * 0.05f + gazeY * base * 0.06f
                val eyeW = base * 0.34f * target.eyeWidthScale
                val eyeH = base * 0.42f * target.eyeHeightScale * eyeOpen.coerceAtLeast(0.04f)
                val lookShiftX = gazeX * base * 0.08f

                // Left & Right futuristic glowing eyes
                drawBellaEye(
                    center = Offset(centerX - eyeSpacing + lookShiftX, eyeY),
                    width = eyeW,
                    height = eyeH,
                    happyCurve = happyCurve,
                    gazeX = gazeX,
                    gazeY = gazeY,
                    timeSec = timeSec
                )
                drawBellaEye(
                    center = Offset(centerX + eyeSpacing + lookShiftX, eyeY),
                    width = eyeW,
                    height = eyeH,
                    happyCurve = happyCurve,
                    gazeX = gazeX,
                    gazeY = gazeY,
                    timeSec = timeSec
                )

                // Expressive brows
                drawBrows(
                    centerX = centerX + lookShiftX,
                    eyeY = eyeY,
                    eyeSpacing = eyeSpacing,
                    eyeW = eyeW,
                    base = base,
                    browTilt = browTilt
                )

                // Soft cheek blush
                if (blushAlpha > 0.02f) {
                    drawBlush(
                        centerX = centerX + lookShiftX * 0.5f,
                        y = eyeY + base * 0.27f,
                        spacing = eyeSpacing * 1.18f,
                        radius = base * 0.13f,
                        alpha = blushAlpha
                    )
                }

                // Expressive mouth (lip-sync ready)
                drawMouth(
                    center = Offset(centerX + lookShiftX * 0.4f, centerY + base * 0.30f),
                    width = base * 0.24f,
                    mouthOpen = mouthOpen,
                    mouthSmile = mouthSmile
                )

                // Floating hearts when petted
                if (target.showHearts) {
                    drawFloatingHearts(
                        origin = Offset(centerX, eyeY - base * 0.34f),
                        base = base,
                        timeSec = timeSec
                    )
                }

                // Anime anger vein when poked repeatedly
                if (target.showAngerVein) {
                    drawAngerVein(
                        center = Offset(centerX + eyeSpacing + eyeW * 0.55f, eyeY - base * 0.35f),
                        sizePx = base * 0.13f
                    )
                }

                // Sleeping Zzz
                if (target.showZzz) {
                    drawZzzIndicator(
                        origin = Offset(centerX + eyeSpacing * 0.9f, eyeY - base * 0.32f),
                        base = base,
                        timeSec = timeSec
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawEdgeGlow(glowHex: Long) {
    if (glowHex == 0L) return
    val color = Color(glowHex)
    val glowWidth = min(size.width, size.height) * 0.07f
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = 0.28f), Color.Transparent),
            startY = 0f,
            endY = glowWidth
        ),
        size = Size(size.width, glowWidth)
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, color.copy(alpha = 0.28f)),
            startY = size.height - glowWidth,
            endY = size.height
        ),
        topLeft = Offset(0f, size.height - glowWidth),
        size = Size(size.width, glowWidth)
    )
}

private fun DrawScope.drawBellaEye(
    center: Offset,
    width: Float,
    height: Float,
    happyCurve: Float,
    gazeX: Float,
    gazeY: Float,
    timeSec: Double
) {
    val cyan = Color(0xFF38F2FF)
    val lavender = Color(0xFFB388FF)
    val fringeDx = (cos(timeSec * 1.3) * width * 0.028).toFloat()
    val fringeDy = (sin(timeSec * 1.7) * width * 0.02).toFloat()

    if (happyCurve > 0.65f) {
        // Warm arched happy eye
        val arcPath = Path().apply {
            moveTo(center.x - width * 0.55f, center.y + height * 0.1f)
            quadraticTo(
                center.x,
                center.y - height * 0.55f,
                center.x + width * 0.55f,
                center.y + height * 0.1f
            )
        }
        drawPath(
            path = arcPath,
            color = cyan.copy(alpha = 0.35f),
            style = Stroke(width = width * 0.22f, cap = StrokeCap.Round)
        )
        drawPath(
            path = arcPath,
            color = Color.White,
            style = Stroke(width = width * 0.12f, cap = StrokeCap.Round)
        )
        return
    }

    val radius = CornerRadius(width * 0.45f, min(width, height) * 0.45f)
    val topLeft = Offset(center.x - width * 0.5f, center.y - height * 0.5f)
    val boxSize = Size(width, height)

    // Soft outer AMOLED halo
    drawRoundRect(
        color = cyan.copy(alpha = 0.16f),
        topLeft = Offset(topLeft.x - width * 0.08f, topLeft.y - height * 0.08f),
        size = Size(width * 1.16f, height * 1.16f),
        cornerRadius = radius
    )

    // Subtle holographic cyan/lavender rim
    drawRoundRect(
        color = cyan.copy(alpha = 0.55f),
        topLeft = Offset(topLeft.x - fringeDx, topLeft.y - fringeDy),
        size = boxSize,
        cornerRadius = radius,
        style = Stroke(width = width * 0.09f)
    )
    drawRoundRect(
        color = lavender.copy(alpha = 0.45f),
        topLeft = Offset(topLeft.x + fringeDx, topLeft.y + fringeDy),
        size = boxSize,
        cornerRadius = radius,
        style = Stroke(width = width * 0.07f)
    )

    // Core luminous eye body
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFFF6FCFF), Color(0xFFD8F7FF))
        ),
        topLeft = topLeft,
        size = boxSize,
        cornerRadius = radius
    )

    // Cute specular highlight inside eye if open enough
    if (height > width * 0.35f) {
        val sparklePos = Offset(
            center.x - width * 0.16f + gazeX * width * 0.08f,
            center.y - height * 0.18f + gazeY * height * 0.06f
        )
        drawCircle(
            color = Color.White,
            radius = width * 0.11f,
            center = sparklePos
        )
        drawCircle(
            color = Color(0xFF0A121C).copy(alpha = 0.16f),
            radius = width * 0.06f,
            center = Offset(
                center.x + width * 0.15f + gazeX * width * 0.1f,
                center.y + height * 0.14f + gazeY * height * 0.08f
            )
        )
    }
}

private fun DrawScope.drawBrows(
    centerX: Float,
    eyeY: Float,
    eyeSpacing: Float,
    eyeW: Float,
    base: Float,
    browTilt: Float
) {
    val browY = eyeY - base * 0.28f
    val halfLen = eyeW * 0.42f
    val tiltDy = browTilt * base * 0.065f
    val stroke = Stroke(width = base * 0.025f, cap = StrokeCap.Round)

    // Left brow
    drawLine(
        color = Color(0xFFBDEFFF).copy(alpha = 0.85f),
        start = Offset(centerX - eyeSpacing - halfLen, browY - tiltDy),
        end = Offset(centerX - eyeSpacing + halfLen, browY + tiltDy),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round
    )
    // Right brow
    drawLine(
        color = Color(0xFFBDEFFF).copy(alpha = 0.85f),
        start = Offset(centerX + eyeSpacing - halfLen, browY + tiltDy),
        end = Offset(centerX + eyeSpacing + halfLen, browY - tiltDy),
        strokeWidth = stroke.width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawBlush(
    centerX: Float,
    y: Float,
    spacing: Float,
    radius: Float,
    alpha: Float
) {
    val blushColor = Color(0xFFFF7EB6).copy(alpha = alpha * 0.55f)
    drawOval(
        color = blushColor,
        topLeft = Offset(centerX - spacing - radius, y - radius * 0.45f),
        size = Size(radius * 2f, radius * 0.9f)
    )
    drawOval(
        color = blushColor,
        topLeft = Offset(centerX + spacing - radius, y - radius * 0.45f),
        size = Size(radius * 2f, radius * 0.9f)
    )
}

private fun DrawScope.drawMouth(
    center: Offset,
    width: Float,
    mouthOpen: Float,
    mouthSmile: Float
) {
    val curveOffset = mouthSmile * width * 0.38f
    val openHeight = mouthOpen * width * 0.45f
    val path = Path().apply {
        moveTo(center.x - width * 0.5f, center.y)
        quadraticTo(center.x, center.y + curveOffset, center.x + width * 0.5f, center.y)
        if (openHeight > width * 0.08f) {
            quadraticTo(center.x, center.y + curveOffset + openHeight, center.x - width * 0.5f, center.y)
            close()
        }
    }
    if (openHeight > width * 0.08f) {
        drawPath(path = path, color = Color(0xFFFF80AB).copy(alpha = 0.85f))
    }
    drawPath(
        path = path,
        color = Color(0xFFEAFBFF),
        style = Stroke(width = width * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFloatingHearts(origin: Offset, base: Float, timeSec: Double) {
    for (i in 0..2) {
        val phase = ((timeSec * 0.8 + i * 0.33) % 1.0).toFloat()
        val x = origin.x + (i - 1) * base * 0.34f + sin(phase * PI * 2f).toFloat() * base * 0.04f
        val y = origin.y - phase * base * 0.28f
        val alpha = (1f - phase).coerceIn(0f, 1f)
        val r = base * 0.055f
        val color = Color(0xFFFF6EC7).copy(alpha = alpha)
        translate(x, y) {
            drawCircle(color = color, radius = r * 0.6f, center = Offset(-r * 0.45f, -r * 0.2f))
            drawCircle(color = color, radius = r * 0.6f, center = Offset(r * 0.45f, -r * 0.2f))
            val tip = Path().apply {
                moveTo(-r * 1.0f, -r * 0.05f)
                lineTo(0f, r * 1.15f)
                lineTo(r * 1.0f, -r * 0.05f)
                close()
            }
            drawPath(tip, color = color)
        }
    }
}

private fun DrawScope.drawAngerVein(center: Offset, sizePx: Float) {
    val color = Color(0xFFFF4057)
    val stroke = Stroke(width = sizePx * 0.22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (q in 0..3) {
        val sx = if (q % 2 == 0) 1f else -1f
        val sy = if (q < 2) 1f else -1f
        val p = Path().apply {
            moveTo(center.x + sx * sizePx * 0.2f, center.y + sy * sizePx * 0.8f)
            quadraticTo(
                center.x + sx * sizePx * 0.22f,
                center.y + sy * sizePx * 0.22f,
                center.x + sx * sizePx * 0.8f,
                center.y + sy * sizePx * 0.2f
            )
        }
        drawPath(p, color = color, style = stroke)
    }
}

private fun DrawScope.drawZzzIndicator(origin: Offset, base: Float, timeSec: Double) {
    val drift = ((timeSec * 0.4) % 1.0).toFloat()
    val stroke = Stroke(width = base * 0.02f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in 0..1) {
        val s = base * (0.07f + i * 0.03f)
        val cx = origin.x + i * base * 0.14f
        val cy = origin.y - (drift + i * 0.35f) * base * 0.18f
        val alpha = (1f - drift).coerceIn(0.2f, 0.9f)
        val zPath = Path().apply {
            moveTo(cx - s, cy - s)
            lineTo(cx + s, cy - s)
            lineTo(cx - s, cy + s)
            lineTo(cx + s, cy + s)
        }
        drawPath(zPath, color = Color(0xFF80D8FF).copy(alpha = alpha), style = stroke)
    }
}
