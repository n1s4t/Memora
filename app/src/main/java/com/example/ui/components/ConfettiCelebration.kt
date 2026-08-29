package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Individual confetti particle state with physics trajectory
 */
data class ConfettiParticle(
    val id: Int,
    val initialX: Float,
    val initialY: Float,
    val velocityX: Float,
    val velocityY: Float,
    val color: Color,
    val size: Float,
    val shapeType: ParticleShape,
    val rotationSpeed: Float,
    val initialRotation: Float
)

enum class ParticleShape {
    CIRCLE,
    RECTANGLE,
    STAR,
    DIAMOND
}

val ConfettiColors = listOf(
    Color(0xFF10B981), // Emerald
    Color(0xFFF59E0B), // Amber / Gold
    Color(0xFF6366F1), // Indigo
    Color(0xFFEC4899), // Pink
    Color(0xFF06B6D4), // Cyan
    Color(0xFF8B5CF6), // Violet
    Color(0xFF3B82F6), // Blue
    Color(0xFF14B8A6)  // Teal
)

/**
 * Controller to trigger subtle reward animations (confetti burst + check pop)
 */
class ConfettiState {
    var isPlaying by mutableStateOf(false)
        private set
    var burstOrigin by mutableStateOf(Offset.Zero)
        private set
    val particles = mutableStateListOf<ConfettiParticle>()

    fun trigger(origin: Offset = Offset.Zero) {
        burstOrigin = origin
        particles.clear()
        val random = Random(System.currentTimeMillis())
        val count = random.nextInt(22, 32)

        for (i in 0 until count) {
            // Semi-radial burst with upward propulsion
            val angle = random.nextDouble(-PI * 0.95, -PI * 0.05)
            val speed = random.nextFloat() * 320f + 160f
            val vx = (cos(angle) * speed).toFloat()
            val vy = (sin(angle) * speed).toFloat()

            particles.add(
                ConfettiParticle(
                    id = i,
                    initialX = origin.x,
                    initialY = origin.y,
                    velocityX = vx,
                    velocityY = vy,
                    color = ConfettiColors[i % ConfettiColors.size],
                    size = random.nextFloat() * 6f + 4f,
                    shapeType = ParticleShape.values()[random.nextInt(ParticleShape.values().size)],
                    rotationSpeed = (random.nextFloat() - 0.5f) * 720f,
                    initialRotation = random.nextFloat() * 360f
                )
            )
        }
        isPlaying = true
    }

    fun onAnimationEnd() {
        isPlaying = false
        particles.clear()
    }
}

@Composable
fun rememberConfettiState(): ConfettiState {
    return remember { ConfettiState() }
}

/**
 * Canvas particle renderer for subtle confetti bursts
 */
@Composable
fun ConfettiParticleOverlay(
    state: ConfettiState,
    modifier: Modifier = Modifier
) {
    if (!state.isPlaying || state.particles.isEmpty()) return

    val progress = remember { Animatable(0f) }

    LaunchedEffect(state.isPlaying) {
        if (state.isPlaying) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = LinearOutSlowInEasing)
            )
            state.onAnimationEnd()
        }
    }

    val currentProgress = progress.value
    val alpha = if (currentProgress < 0.65f) 1f else (1f - (currentProgress - 0.65f) / 0.35f).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("confetti_canvas_overlay")
    ) {
        val gravity = 550f // pixels / s^2 downward acceleration
        val timeSeconds = currentProgress * 0.85f

        state.particles.forEach { p ->
            val x = p.initialX + (p.velocityX * timeSeconds)
            val y = p.initialY + (p.velocityY * timeSeconds) + (0.5f * gravity * timeSeconds * timeSeconds)
            val rotation = p.initialRotation + (p.rotationSpeed * timeSeconds)

            val particleAlpha = (alpha * (1f - currentProgress * 0.2f)).coerceIn(0f, 1f)
            val particleColor = p.color.copy(alpha = particleAlpha)

            rotate(degrees = rotation, pivot = Offset(x, y)) {
                when (p.shapeType) {
                    ParticleShape.CIRCLE -> {
                        drawCircle(
                            color = particleColor,
                            radius = p.size / 2f,
                            center = Offset(x, y)
                        )
                    }
                    ParticleShape.RECTANGLE -> {
                        drawRect(
                            color = particleColor,
                            topLeft = Offset(x - p.size, y - p.size / 2f),
                            size = Size(p.size * 2f, p.size)
                        )
                    }
                    ParticleShape.DIAMOND -> {
                        val path = Path().apply {
                            moveTo(x, y - p.size)
                            lineTo(x + p.size * 0.8f, y)
                            lineTo(x, y + p.size)
                            lineTo(x - p.size * 0.8f, y)
                            close()
                        }
                        drawPath(path = path, color = particleColor)
                    }
                    ParticleShape.STAR -> {
                        drawStarParticle(x, y, p.size, particleColor)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStarParticle(cx: Float, cy: Float, radius: Float, color: Color) {
    val path = Path()
    val innerRadius = radius * 0.45f
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = (i * PI / 4).toFloat()
        val px = cx + (r * cos(angle))
        val py = cy + (r * sin(angle))
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    drawPath(path = path, color = color)
}

/**
 * Animated Check-off Pop & Shockwave Ring for Checkboxes
 */
@Composable
fun CheckOffCelebrationEffect(
    isCompleted: Boolean,
    triggerCelebration: Boolean,
    onCelebrationFinished: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isAnimating by remember { mutableStateOf(false) }

    val ringScale = remember { Animatable(0.4f) }
    val ringAlpha = remember { Animatable(0f) }
    val checkScale = remember { Animatable(1f) }
    val badgeOffset = remember { Animatable(0f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(triggerCelebration) {
        if (triggerCelebration && isCompleted) {
            isAnimating = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)

            // 1. Ring Shockwave
            launch {
                ringScale.snapTo(0.5f)
                ringAlpha.snapTo(0.85f)
                ringScale.animateTo(2.4f, tween(450, easing = FastOutSlowInEasing))
            }
            launch {
                ringAlpha.animateTo(0f, tween(450, easing = FastOutSlowInEasing))
            }

            // 2. Check Bounce Pop
            launch {
                checkScale.snapTo(0.2f)
                checkScale.animateTo(
                    targetValue = 1.35f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )
                checkScale.animateTo(
                    targetValue = 1.0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy)
                )
            }

            // 3. Floating "+1 Done! ✨" Badge
            launch {
                badgeOffset.snapTo(0f)
                badgeAlpha.snapTo(1f)
                badgeOffset.animateTo(-36f, tween(650, easing = FastOutSlowInEasing))
            }
            launch {
                delay(350)
                badgeAlpha.animateTo(0f, tween(300, easing = LinearEasing))
            }

            delay(750)
            isAnimating = false
            onCelebrationFinished()
        }
    }

    if (isAnimating) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            // Expanding Shockwave Ring
            Canvas(
                modifier = Modifier
                    .size(48.dp)
                    .scale(ringScale.value)
                    .alpha(ringAlpha.value)
            ) {
                drawCircle(
                    color = Color(0xFF10B981),
                    radius = size.minDimension / 2f,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Floating "+1 Done!" Micro Badge
            if (badgeAlpha.value > 0.01f) {
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(0, badgeOffset.value.toInt()) }
                        .alpha(badgeAlpha.value),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF10B981),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "+1 Done!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
