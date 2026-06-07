package com.example.ui

import android.graphics.RuntimeShader
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders a state-of-the-art 2026 Future Nexus dynamic spatial backdrop.
 * Features organic fluid mesh gradients, glowing aura fields, and interactive floating cyber-dust particles.
 */
@Composable
fun FutureNexusBackdrop(
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "NexusBackgroundEngine")
    
    // Slow organic fluid morph cycles
    val timeVal by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "timeVal"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // 1. Deep Obsidian Base (Dark) vs Creamy Alabaster Glass (Light)
        if (isDark) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF03050C), // Deep Obsidian
                        Color(0xFF070B16), // Space Navy
                        Color(0xFF0C1324)  // Cobalt Shadows
                    )
                )
            )
        } else {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF8FAFC), // Alabaster Ice
                        Color(0xFFEFF6FF), // Soft Blue Glass
                        Color(0xFFF5F3FF)  // Pale Lilac
                    )
                )
            )
        }

        // 2. Organic Morphed Mesh Blob 1 (Top Left) - Neon Violet
        val xOffset1 = w * 0.25f + sin(timeVal) * 60f
        val yOffset1 = h * 0.2f + cos(timeVal * 0.8f) * 60f
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF7C3AED).copy(alpha = 0.28f * pulseScale), Color.Transparent)
                } else {
                    listOf(Color(0xFFC084FC).copy(alpha = 0.32f * pulseScale), Color.Transparent)
                },
                radius = w * 0.65f,
                center = Offset(xOffset1, yOffset1)
            )
        )

        // Organic Morphed Mesh Blob 2 (Center Right) - Cyber Cyan
        val xOffset2 = w * 0.8f + cos(timeVal * 0.7f) * 70f
        val yOffset2 = h * 0.5f + sin(timeVal * 1.1f) * 70f
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF06B6D4).copy(alpha = 0.20f * (1.3f - pulseScale)), Color.Transparent)
                } else {
                    listOf(Color(0xFF22D3EE).copy(alpha = 0.26f * (1.3f - pulseScale)), Color.Transparent)
                },
                radius = w * 0.75f,
                center = Offset(xOffset2, yOffset2)
            )
        )

        // Organic Morphed Mesh Blob 3 (Bottom Left) - Emerald Aurora Accent
        val xOffset3 = w * 0.1f + sin(timeVal * 0.5f) * 50f
        val yOffset3 = h * 0.85f + cos(timeVal * 0.9f) * 50f
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDark) {
                    listOf(Color(0xFF10B981).copy(alpha = 0.12f), Color.Transparent)
                } else {
                    listOf(Color(0xFF34D399).copy(alpha = 0.20f), Color.Transparent)
                },
                radius = w * 0.5f,
                center = Offset(xOffset3, yOffset3)
            )
        )

        // 3. Cyber-Dust Floating Particles (Highly Modern Spatial UX Detail)
        val particleCount = 12
        for (i in 0 until particleCount) {
            val speedFactor = 1.0f + (i % 3) * 0.4f
            val phaseOffset = i * 2.1f
            val px = (w * (0.1f + (i * 0.08f) % 0.8f) + sin(timeVal * speedFactor + phaseOffset) * 40f)
            val py = ((h * (0.2f + (i * 0.07f) % 0.7f) - (timeVal * 50f * speedFactor)) % h)
            val adjustedPy = if (py < 0) py + h else py
            
            val pSize = 3f + (i % 4) * 1.5f
            val pAlpha = (0.1f + (i % 5) * 0.06f) * (0.5f + 0.5f * sin(timeVal * 2f + phaseOffset))

            drawCircle(
                color = if (isDark) Color(0xFF38BDF8).copy(alpha = pAlpha) else Color(0xFF0284C7).copy(alpha = pAlpha),
                radius = pSize,
                center = Offset(px, adjustedPy)
            )
        }
    }
}

private fun strokeStyle(width: Float) = androidx.compose.ui.graphics.drawscope.Stroke(
    width = width
)

/**
 * Procedural AGSL Shader for 2026 liquid refraction glassmorphism distortion.
 * Simulates ultra-fine frosted acrylic, organic mesh refractions, and subtle dynamic noise.
 */
private val NEXUS_GLASS_SHADER = """
    uniform float2 size;
    uniform float time;
    uniform float isDark;

    float hash(float2 p) {
        p = fract(p * float2(127.1, 311.7));
        return fract(sin(dot(p, float2(12.9898, 78.233))) * 43758.5453);
    }

    float noise(float2 p) {
        float2 i = floor(p);
        float2 f = fract(p);
        f = f * f * (3.0 - 2.0 * f);
        float a = hash(i + float2(0.0, 0.0));
        float b = hash(i + float2(1.0, 0.0));
        float c = hash(i + float2(0.0, 1.0));
        float d = hash(i + float2(1.0, 1.0));
        return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
    }

    float4 main(float2 coords) {
        float2 uv = coords / size;
        
        // Generate micro-ripples for high-precision refraction
        float n1 = noise(coords * 0.01 + time * 0.1);
        float n2 = noise(coords * 0.01 - time * 0.08 + 15.0);
        float2 distortedUv = uv + float2(n1 - 0.5, n2 - 0.5) * 0.04;
        
        // Base frosted glass acrylic color
        float4 baseColor;
        if (isDark > 0.5) {
            // Sleek obsidian glass
            baseColor = mix(float4(0.06, 0.08, 0.13, 0.76), float4(0.03, 0.04, 0.07, 0.84), distortedUv.y);
        } else {
            // Pure crystal glass
            baseColor = mix(float4(1.0, 1.0, 1.0, 0.65), float4(0.96, 0.98, 1.0, 0.72), distortedUv.y);
        }
        
        // Soft glowing highlights matching our 2026 mesh gradients
        float dPurple = distance(distortedUv, float2(0.3, 0.2));
        float glowPurple = smoothstep(0.6, 0.0, dPurple) * (isDark > 0.5 ? 0.10 : 0.06);
        float4 purpleColor = float4(0.64, 0.35, 1.0, 1.0) * glowPurple;
        
        float dCyan = distance(distortedUv, float2(0.7, 0.8));
        float glowCyan = smoothstep(0.7, 0.0, dCyan) * (isDark > 0.5 ? 0.12 : 0.07);
        float4 cyanColor = float4(0.02, 0.71, 0.84, 1.0) * glowCyan;
        
        float4 finalColor = baseColor + purpleColor + cyanColor;
        
        // Dynamic micro-glare/sheen (very subtle to represent real crystal, not thick Aero glossy sweeps)
        float sheen = 0.0;
        if (uv.y < 0.15) {
            sheen = (1.0 - (uv.y / 0.15)) * (isDark > 0.5 ? 0.06 : 0.15);
        }
        finalColor.rgb += float3(sheen);
        
        return finalColor;
    }
""".trimIndent()

/**
 * Transforms any container into a premium 2026 "Future Nexus" Glassmorphic Panel.
 * Uses a double-layer frosted acrylic fill, dynamic drop shadows, and high-precision border gradients.
 */
fun Modifier.nexusGlass(
    isDark: Boolean,
    cornerRadius: Dp = 24.dp,
    borderAlpha: Float = 0.15f,
    time: Float = 0f
): Modifier = this
    .shadow(
        elevation = 20.dp,
        shape = RoundedCornerShape(cornerRadius),
        clip = false,
        ambientColor = if (isDark) Color(0x3B000000) else Color(0x1F0F172A),
        spotColor = if (isDark) Color(0x2B818CF8) else Color(0x15475569)
    )
    .drawBehind {
        val w = size.width
        val h = size.height
        val crPx = cornerRadius.toPx()
        
        // 1. Crystal Frosted Acrylic Base (AGSL Shader on API 33+, canvas fallback on older APIs)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                val runtimeShader = RuntimeShader(NEXUS_GLASS_SHADER).apply {
                    setFloatUniform("size", w, h)
                    setFloatUniform("time", time)
                    setFloatUniform("isDark", if (isDark) 1.0f else 0.0f)
                }
                drawRoundRect(
                    brush = ShaderBrush(runtimeShader),
                    cornerRadius = CornerRadius(crPx, crPx)
                )
            } catch (e: Exception) {
                fallbackGlassFill(isDark, crPx)
            }
        } else {
            fallbackGlassFill(isDark, crPx)
        }

        // Draw high-end real SVG-like distorted glass refractions using custom bezier curves
        val refractionPath = Path().apply {
            moveTo(0f, h * 0.15f)
            cubicTo(
                w * 0.25f, h * 0.05f + sin(time * 0.05f) * 12f,
                w * 0.55f, h * 0.35f + cos(time * 0.04f) * 15f,
                w * 0.85f, h * 0.20f
            )
            cubicTo(
                w * 0.92f, h * 0.15f,
                w * 0.97f, h * 0.22f,
                w, h * 0.30f
            )
            lineTo(w, 0f)
            lineTo(0f, 0f)
            close()
        }
        drawPath(
            path = refractionPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = if (isDark) 0.05f else 0.16f),
                    Color.White.copy(alpha = 0.0f)
                )
            )
        )

        val bottomRefractionPath = Path().apply {
            moveTo(0f, h * 0.85f)
            cubicTo(
                w * 0.35f, h * 0.95f + cos(time * 0.03f) * 10f,
                w * 0.65f, h * 0.75f + sin(time * 0.04f) * 12f,
                w, h * 0.90f
            )
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = bottomRefractionPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color(0xFF818CF8).copy(alpha = if (isDark) 0.03f else 0.06f)
                )
            )
        )

        // 2. High-Precision Micro Border
        val borderBrush = Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = borderAlpha + 0.10f),
                    Color(0xFF818CF8).copy(alpha = 0.20f),
                    Color.White.copy(alpha = borderAlpha)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = borderAlpha + 0.30f),
                    Color(0xFF38BDF8).copy(alpha = 0.25f),
                    Color.White.copy(alpha = borderAlpha + 0.05f)
                )
            },
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        drawRoundRect(
            brush = borderBrush,
            cornerRadius = CornerRadius(crPx, crPx),
            style = strokeStyle(1.0f) // Super thin high-precision line
        )

        // 3. Inner Bevel Highlight
        val bevelHighlight = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = if (isDark) 0.20f else 0.45f),
                Color.Transparent
            ),
            startY = 0f,
            endY = h * 0.12f
        )
        drawRoundRect(
            brush = bevelHighlight,
            cornerRadius = CornerRadius(crPx, crPx),
            style = strokeStyle(0.6f)
        )
    }

private fun androidx.compose.ui.graphics.drawscope.DrawScope.fallbackGlassFill(isDark: Boolean, crPx: Float) {
    // 3D water drop liquid glossy fill (opaque/solid style with liquid gradients)
    val glassFill = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E293B), // Opaque dark water base
                Color(0xFF0F172A)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFE2E8F0), // Opaque glossy liquid base
                Color(0xFFF1F5F9)
            )
        )
    }
    drawRoundRect(
        brush = glassFill,
        cornerRadius = CornerRadius(crPx, crPx)
    )
}

/**
 * Modern 2026 style glassmorphic action button.
 * Incorporates a clean glass background, fine borders, and smooth springy scale feedback.
 */
@Composable
fun NexusModernButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEnabled: Boolean = true,
    glassColor: Color = Color(0xFF3B82F6),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "button_scale"
    )

    val shadowElevation by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 8.dp,
        label = "button_shadow"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(shadowElevation, RoundedCornerShape(14.dp), clip = false)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = isEnabled,
                onClick = onClick
            )
            .drawBehind {
                val w = size.width
                val h = size.height

                // Elegant dual acrylic fill
                val fillBrush = Brush.verticalGradient(
                    colors = listOf(
                        glassColor.copy(alpha = 0.80f),
                        Color(
                            red = (glassColor.red * 0.80f).coerceAtLeast(0f),
                            green = (glassColor.green * 0.80f).coerceAtLeast(0f),
                            blue = (glassColor.blue * 0.80f).coerceAtLeast(0f),
                            alpha = 0.90f
                        )
                    )
                )
                drawRect(brush = fillBrush)

                // High-precision inner micro-border
                drawRect(
                    color = Color.White.copy(alpha = 0.35f),
                    style = strokeStyle(0.8f)
                )
            }
            .border(0.6.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(14.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            content()
        }
    }
}

/**
 * A beautiful custom-drawn vector representation of the Future Nexus Messenger Logo (Butterfly).
 * Designed for 2026 aesthetics with organic glows and modern neon gradients.
 */
@Composable
fun NexusButterflyLogo(
    modifier: Modifier = Modifier,
    isDark: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        
        // Wing gradients (electric cyan, rich violet, hot pink)
        val leftWingBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF818CF8), Color(0xFFC084FC)),
            start = Offset(0f, 0f),
            end = Offset(w * 0.5f, h)
        )
        val rightWingBrush = Brush.linearGradient(
            colors = listOf(Color(0xFF38BDF8), Color(0xFF818CF8)),
            start = Offset(w * 0.5f, 0f),
            end = Offset(w, h)
        )
        
        // Left Upper Wing
        val leftUpperPath = Path().apply {
            moveTo(w * 0.45f, h * 0.45f)
            cubicTo(
                w * 0.35f, h * 0.15f,
                w * 0.05f, h * 0.10f,
                w * 0.10f, h * 0.40f
            )
            cubicTo(
                w * 0.15f, h * 0.55f,
                w * 0.35f, h * 0.55f,
                w * 0.45f, h * 0.45f
            )
            close()
        }
        drawPath(path = leftUpperPath, brush = leftWingBrush)
        
        // Left Lower Wing
        val leftLowerPath = Path().apply {
            moveTo(w * 0.45f, h * 0.50f)
            cubicTo(
                w * 0.35f, h * 0.55f,
                w * 0.10f, h * 0.60f,
                w * 0.15f, h * 0.80f
            )
            cubicTo(
                w * 0.20f, h * 0.90f,
                w * 0.35f, h * 0.80f,
                w * 0.45f, h * 0.50f
            )
            close()
        }
        drawPath(path = leftLowerPath, brush = leftWingBrush)
        
        // Right Upper Wing
        val rightUpperPath = Path().apply {
            moveTo(w * 0.55f, h * 0.45f)
            cubicTo(
                w * 0.65f, h * 0.15f,
                w * 0.95f, h * 0.10f,
                w * 0.90f, h * 0.40f
            )
            cubicTo(
                w * 0.85f, h * 0.55f,
                w * 0.65f, h * 0.55f,
                w * 0.55f, h * 0.45f
            )
            close()
        }
        drawPath(path = rightUpperPath, brush = rightWingBrush)
        
        // Right Lower Wing
        val rightLowerPath = Path().apply {
            moveTo(w * 0.55f, h * 0.50f)
            cubicTo(
                w * 0.65f, h * 0.55f,
                w * 0.90f, h * 0.60f,
                w * 0.85f, h * 0.80f
            )
            cubicTo(
                w * 0.80f, h * 0.90f,
                w * 0.65f, h * 0.80f,
                w * 0.55f, h * 0.50f
            )
            close()
        }
        drawPath(path = rightLowerPath, brush = rightWingBrush)
        
        // Body (sleek capsule)
        val bodyBrush = Brush.verticalGradient(
            colors = listOf(Color.White, Color(0xFF818CF8))
        )
        drawRoundRect(
            brush = bodyBrush,
            topLeft = Offset(w * 0.47f, h * 0.25f),
            size = androidx.compose.ui.geometry.Size(w * 0.06f, h * 0.55f),
            cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
        )
        
        // Body neon glow aura
        drawCircle(
            color = Color(0xFFC084FC).copy(alpha = 0.4f),
            radius = w * 0.08f,
            center = Offset(w * 0.5f, h * 0.5f)
        )
    }
}

