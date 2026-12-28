package dev.mahmoud.matixfiles.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LocalLiquidGlass = staticCompositionLocalOf { false }

/**
 * Full-app ambient liquid aurora backdrop matching MATIX Files design tokens:
 * 3 soft radial light orbs (primary blue, violet, sky) drifting slowly over 26s / 32s / 38s.
 */
@Composable
fun LiquidGlassBackdrop(
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val glass = LocalVxGlass.current
    val primary = MaterialTheme.colorScheme.primary
    // Ambient orbs follow the MATIX identity.
    val (orb2, orb3) = MatixColors.Cyan to Color(0xFF60A5FA)

    Box(modifier = modifier.fillMaxSize().background(bg)) {
        if (enabled && glass.blobAlpha > 0f) {
            val transition = rememberInfiniteTransition(label = "vx_ambient_blobs")
            val a1 = transition.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(26000, easing = LinearEasing), RepeatMode.Restart),
                label = "blob1"
            )
            val a2 = transition.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(32000, easing = LinearEasing), RepeatMode.Restart),
                label = "blob2"
            )
            val a3 = transition.animateFloat(
                initialValue = 0f,
                targetValue = (2.0 * PI).toFloat(),
                animationSpec = infiniteRepeatable(tween(38000, easing = LinearEasing), RepeatMode.Restart),
                label = "blob3"
            )
            // Quantize the drift: reading the raw animated values in the draw
            // phase redrew three full-screen radial gradients every frame,
            // behind every scrolling list. The orbs move so slowly that
            // ~8 steps/sec looks identical but frees the GPU for scrolling.
            val t1 by remember { derivedStateOf { (a1.value * 24f).toInt() / 24f } }
            val t2 by remember { derivedStateOf { (a2.value * 24f).toInt() / 24f } }
            val t3 by remember { derivedStateOf { (a3.value * 24f).toInt() / 24f } }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val baseRadius = maxOf(w, h) * 0.56f
                val a = glass.blobAlpha

                val c1 = Offset(w * (0.18f + 0.16f * cos(t1)), h * (0.12f + 0.10f * sin(t1)))
                val c2 = Offset(w * (0.86f + 0.14f * sin(t2)), h * (0.42f + 0.14f * cos(t2)))
                val c3 = Offset(w * (0.28f + 0.18f * sin(t3)), h * (0.86f + 0.10f * cos(t3)))

                drawCircle(
                    brush = Brush.radialGradient(listOf(primary.copy(alpha = a), Color.Transparent), center = c1, radius = baseRadius),
                    radius = baseRadius,
                    center = c1
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(orb2.copy(alpha = a * 0.88f), Color.Transparent), center = c2, radius = baseRadius * 0.92f),
                    radius = baseRadius * 0.92f,
                    center = c2
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(orb3.copy(alpha = a * 0.78f), Color.Transparent), center = c3, radius = baseRadius * 0.86f),
                    radius = baseRadius * 0.86f,
                    center = c3
                )
            }
        }
        content()
    }
}

/**
 * Frosted Liquid Glass surface: translucent fill, 1dp outer hairline, 1dp inner top specular highlight.
 * Falls back cleanly to solid surfaceContainer when Liquid Glass is off.
 */
fun Modifier.liquidGlassSurface(
    shape: Shape,
    elevated: Boolean = false
): Modifier = composed {
    val enabled = LocalLiquidGlass.current
    val cs = MaterialTheme.colorScheme
    val glass = LocalVxGlass.current
    if (!enabled) {
        return@composed this
            .clip(shape)
            .background(cs.surfaceContainer)
            .border(1.dp, cs.outlineVariant, shape)
    }

    val fill = if (elevated) glass.bgStrong else glass.bg
    this
        .clip(shape)
        .background(fill)
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(glass.highlight, glass.border, glass.border)
            ),
            shape = shape
        )
}

/**
 * MATIX hero card surface: royal blue gradient with cyan and royal-blue glows,
 * soft rings, and a sweeping shine while Liquid Glass is on. AMOLED goes near-black.
 */
fun Modifier.heroCardSurface(shape: Shape): Modifier = composed {
    val enabled = LocalLiquidGlass.current
    val dark = LocalVxDark.current
    val amoled = LocalVxAmoled.current
    val transition = rememberInfiniteTransition(label = "vx_hero_shine")
    val shineAnim = transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine"
    )
    // Quantized so the hero card does not redraw every frame while lists scroll.
    val shinePos by remember { derivedStateOf { (shineAnim.value * 60f).toInt() / 60f } }

    val gradient = when {
        amoled -> listOf(Color(0xFF0B2350), Color(0xFF071426), Color(0xFF020812))
        dark -> listOf(Color(0xFF2563EB), Color(0xFF16398A), Color(0xFF0A1F44))
        else -> listOf(Color(0xFF2563EB), Color(0xFF1D4ED8), Color(0xFF0A1F44))
    }
    val rim = if (dark) MatixColors.Cyan.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.38f)

    this
        .clip(shape)
        .background(Brush.linearGradient(colors = gradient))
        .drawWithContent {
            val w = size.width
            val h = size.height
            // Cyan glow top-right, royal-blue glow bottom-left and a soft wave accent
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MatixColors.Cyan.copy(alpha = if (dark) 0.30f else 0.28f), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.08f), radius = w * 0.62f
                ),
                radius = w * 0.62f, center = Offset(w * 0.92f, h * 0.08f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF60A5FA).copy(alpha = if (dark) 0.24f else 0.20f), Color.Transparent),
                    center = Offset(w * 0.08f, h * 0.96f), radius = w * 0.60f
                ),
                radius = w * 0.60f, center = Offset(w * 0.08f, h * 0.96f)
            )
            val ring = Color.White.copy(alpha = if (dark) 0.08f else 0.16f)
            listOf(0.26f, 0.19f, 0.12f).forEach { f ->
                drawCircle(
                    color = ring,
                    radius = w * f,
                    center = Offset(w * 0.98f, h * 0.04f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            drawContent()
            if (enabled) {
                val x = w * shinePos
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        start = Offset(x - w * 0.28f, 0f),
                        end = Offset(x + w * 0.28f, h)
                    )
                )
            }
        }
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(colors = listOf(rim, rim.copy(alpha = rim.alpha * 0.5f))),
            shape = shape
        )
}
