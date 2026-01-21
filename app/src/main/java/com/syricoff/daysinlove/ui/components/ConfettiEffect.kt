package com.syricoff.daysinlove.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class ConfettiParticle(
    val id: Int,
    val color: Color,
    val initialX: Float,
    val initialY: Float,
    val angle: Float,
    val speed: Float,
    val rotationSpeed: Float,
    val scale: Float
)

@Composable
fun ConfettiEffect(
    isVisible: Boolean,
    colors: List<Color> = listOf(
        Color(0xFFFFC107), Color(0xFFF44336), Color(0xFFE91E63),
        Color(0xFF9C27B0), Color(0xFF2196F3), Color(0xFF4CAF50)
    ),
    onComplete: () -> Unit = {}
) {
    if (!isVisible) return

    val particles = remember {
        List(50) { id ->
            ConfettiParticle(
                id = id,
                color = colors.random(),
                initialX = Random.nextFloat(), // relative 0-1
                initialY = -0.1f - Random.nextFloat() * 0.2f, // Start above screen
                angle = (Random.nextFloat() * 0.5f + 0.25f) * PI.toFloat(), // Downward direction
                speed = Random.nextFloat() * 1000f + 500f,
                rotationSpeed = Random.nextFloat() * 10f - 5f,
                scale = Random.nextFloat() * 0.5f + 0.5f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti") // Use infinite for driving manual anim if needed, or just LaunchedEffect

    // We use Animatable to drive the "time" of the explosion
    val timeAnim = remember { Animatable(0f) }
    
    LaunchedEffect(isVisible) {
        if (isVisible) {
            timeAnim.snapTo(0f)
            timeAnim.animateTo(
                targetValue = 2f, // 2 seconds duration
                animationSpec = tween(2000, easing = LinearEasing)
            )
            onComplete()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = maxWidth.value
        val height = maxHeight.value
        // If dimensions are invalid, don't draw
        if (width <= 0 || height <= 0) return@BoxWithConstraints

        val progress = timeAnim.value
        
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { particle ->
                // Basic physics simulation based on time
                val time = progress
                
                // Position logic
                // x = x0 + v*cos(angle)*t
                // y = y0 + v*sin(angle)*t + 0.5*g*t^2
                
                // Adjust for canvas pixels
                val x = particle.initialX * size.width + cos(particle.angle) * 100f * time + (sin(time * 5f + particle.id) * 20f) // Add some wobble
                val y = (particle.initialY * size.height) + (particle.speed * time) + (0.5f * 980f * time * time * 0.5f) // Gravity
                
                // Rotation
                val rotation = particle.rotationSpeed * time * 360f
                
                // Opacity fade out at the end
                val alpha = (1.5f - time).coerceIn(0f, 1f)
                
                if (y < size.height + 50 && alpha > 0) {
                    withTransform({
                        translate(left = x, top = y)
                        rotate(rotation)
                        scale(scaleX = particle.scale, scaleY = particle.scale)
                    }) {
                        // Draw multiple shapes? just circles and rects for now
                        if (particle.id % 2 == 0) {
                             drawCircle(
                                 color = particle.color.copy(alpha = alpha),
                                 radius = 6.dp.toPx()
                             )
                        } else {
                            drawRect(
                                color = particle.color.copy(alpha = alpha),
                                topLeft = Offset(-5.dp.toPx(), -5.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(10.dp.toPx(), 10.dp.toPx())
                            )
                        }
                    }
                }
            }
        }
    }
}
