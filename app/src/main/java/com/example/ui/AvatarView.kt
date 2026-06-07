package com.example.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/**
 * Renders a premium 2026 squircle avatar with a modern flat-neon presence ring.
 * Removes outdated glossy overlays and 3D glassy spheres, opting for clean minimalist styling.
 */
@Composable
fun AvatarView(
    avatarIndex: Int,
    size: Dp,
    statusType: String? = null,
    modifier: Modifier = Modifier
) {
    val gradient = getAvatarGradient(avatarIndex)
    val symbol = getAvatarSymbol(avatarIndex)
    
    // Modern 2026 neon presence colors
    val presenceColor = when (statusType?.lowercase()) {
        "available" -> Color(0xFF10B981) // Neon Green
        "busy" -> Color(0xFFEF4444)      // Neon Crimson
        "away" -> Color(0xFFF59E0B)      // Neon Amber
        "invisible", "offline" -> Color(0xFF6B7280) // Modern Cool Grey
        else -> Color(0xFF3B82F6).copy(alpha = 0.5f) // Electric Blue
    }

    // Avatar corner radius - 2026 organic squircle style
    val squircleRadius = size * 0.28f
    val squircleShape = RoundedCornerShape(squircleRadius)
    val innerSquircleShape = RoundedCornerShape(squircleRadius * 0.85f)

    // Pulse animation for active statuses (Available / Busy / Away)
    val infiniteTransition = rememberInfiniteTransition(label = "PresenceGlow")
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 8.dp,
                shape = squircleShape,
                clip = false,
                ambientColor = presenceColor.copy(alpha = 0.18f),
                spotColor = presenceColor.copy(alpha = 0.35f)
            )
            // Premium Crystal Glass Backing and Bevel Highlight Reflections
            .drawBehind {
                val w = size.width
                val h = size.height
                val cr = squircleRadius.toPx()
                
                // 3D Water drop glossy opaque base
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF8FAFC),
                            Color(0xFFCBD5E1)
                        )
                    ),
                    cornerRadius = CornerRadius(cr, cr)
                )
                
                // Outer droplet liquid highlights
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White,
                            presenceColor,
                            Color(0xFF94A3B8)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(w, h)
                    ),
                    cornerRadius = CornerRadius(cr, cr),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.8f.dp.toPx())
                )
                
                // Intense liquid/water drop sheen reflection
                val dropletSheen = Path().apply {
                    moveTo(3f, 3f)
                    lineTo(w - 3f, 3f)
                    quadraticTo(w - 1f, 3f, w - 1f, h * 0.35f)
                    quadraticTo(w * 0.5f, h * 0.2f, 1f, h * 0.35f)
                    lineTo(1f, 3f)
                    close()
                }
                drawPath(
                    path = dropletSheen,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            .padding(4.dp)
            .clip(innerSquircleShape)
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        // Render stylized vector/emoji symbol
        Text(
            text = symbol,
            fontSize = (size.value * 0.45f).sp,
            lineHeight = (size.value * 0.50f).sp
        )

        // Overlay status indicator dot in the bottom-right corner as a modern flat glowing pill
        statusType?.let { status ->
            val statusColor = getStatusColor(status)
            val indicatorSymbol = getStatusIndicatorSymbol(status)
            
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                // Neon glow ring layer
                Box(
                    modifier = Modifier
                        .size((size.value * 0.42f).coerceAtLeast(18f).dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(statusColor.copy(alpha = 0.35f * pulseGlow), Color.Transparent)
                            ),
                            CircleShape
                        )
                )

                // Clean Modern Flat Badge
                Box(
                    modifier = Modifier
                        .size((size.value * 0.32f).coerceAtLeast(13f).dp)
                        .background(statusColor, CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (indicatorSymbol.isNotEmpty() && size.value >= 32f) {
                        Text(
                            text = indicatorSymbol,
                            fontSize = (size.value * 0.14f).coerceAtLeast(6f).sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.offset(y = (-0.5).dp)
                        )
                    }
                }
            }
        }
    }
}

// Map WLM status types to retro 2009 colors modernized to 2026 palette
fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "available" -> Color(0xFF10B981) // Neon Green
        "busy", "dnd" -> Color(0xFFEF4444) // Neon Crimson
        "away" -> Color(0xFFF59E0B)      // Neon Amber
        "invisible", "offline" -> Color(0xFF6B7280) // Modern Cool Grey
        else -> Color(0xFF6B7280)
    }
}

// Small symbol representing status overlays (e.g. checkmark, bar, clock)
fun getStatusIndicatorSymbol(status: String): String {
    return when (status.lowercase()) {
        "available" -> "✓"
        "busy" -> "—"
        "away" -> "⏰"
        else -> "✖"
    }
}

// Text translation of status types
fun getStatusLabel(status: String): String {
    return when (status.lowercase()) {
        "available" -> "Disponible"
        "busy" -> "No molestar"
        "away" -> "Ausente"
        "invisible" -> "Aparecer sin conexión"
        "offline" -> "Desconectado"
        else -> "Desconectado"
    }
}

fun getAvatarGradient(index: Int): Brush {
    val colors = when (index) {
        0 -> listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8)) // Me (Vibrant Royal Blue)
        1 -> listOf(Color(0xFFD946EF), Color(0xFF86198F)) // María (Modern Magenta)
        2 -> listOf(Color(0xFFF97316), Color(0xFFC2410C)) // Carlos (Vibrant Orange)
        3 -> listOf(Color(0xFF10B981), Color(0xFF047857)) // Ana (Emerald Wave)
        4 -> listOf(Color(0xFF06B6D4), Color(0xFF0891B2)) // Pablo (Cyber Cyan)
        5 -> listOf(Color(0xFFFBBF24), Color(0xFFD97706)) // Jefe (Golden Amber)
        6 -> listOf(Color(0xFF14B8A6), Color(0xFF0F766E)) // Compañero (Sleek Teal)
        7 -> listOf(Color(0xFFEC4899), Color(0xFFBE185D)) // Laura (Hot Pink)
        8 -> listOf(Color(0xFF94A3B8), Color(0xFF475569)) // Diego (Obsidian Slate)
        else -> listOf(Color(0xFF60A5FA), Color(0xFF2563EB))
    }
    return Brush.verticalGradient(colors)
}

fun getAvatarSymbol(index: Int): String {
    return when (index) {
        0 -> "⚡" // Redesigned mascot to look 2026/energy active!
        1 -> "🌸" // Flower (María)
        2 -> "🎸" // Guitar (Carlos)
        3 -> "🐈" // Kitten (Ana)
        4 -> "🎮" // Controller (Pablo)
        5 -> "☕" // Coffee cup (Jefe)
        6 -> "💻" // Laptop developer (Compañero)
        7 -> "🎨" // Art brush (Laura)
        8 -> "🛸" // UFO saucer (Diego)
        else -> "👤"
    }
}
