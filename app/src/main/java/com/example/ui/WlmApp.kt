package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun WlmApp(
    viewModel: MessengerViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    val activeContactId by viewModel.activeContactId.collectAsState()
    val toastNotification by viewModel.toastNotification.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp
    val isTablet = screenWidth >= 600

    val infiniteTransition = rememberInfiniteTransition(label = "NexusTimeEngine")
    val shaderTime by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(60000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shaderTime"
    )

    var showProfileGridPopup by remember { mutableStateOf(false) }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        // --- Immersive 2026 Future Dynamic Backdrop ---
        FutureNexusBackdrop(isDark = isDark, modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // --- iOS 26 Dynamic Island Header ---
            DynamicIslandHeader(
                userProfile = userProfile,
                isDark = isDark,
                onToggleDark = { viewModel.toggleDarkMode() },
                onAvatarClick = { showProfileGridPopup = true }
            )

            // --- Main Content Screen Layout (Natively Responsive) ---
            if (isTablet) {
                // Tablet/Landscape Spatial Split Screen
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 86.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(340.dp)
                            .fillMaxHeight()
                            .nexusGlass(isDark = isDark, cornerRadius = 24.dp, time = shaderTime)
                    ) {
                        WlmContactsWindow(
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize(),
                            onContactSelected = { contact ->
                                viewModel.setActiveContact(contact.id)
                            }
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .nexusGlass(isDark = isDark, cornerRadius = 24.dp, time = shaderTime)
                    ) {
                        if (activeContactId != null) {
                            WlmChatWindow(
                                viewModel = viewModel,
                                onBack = { viewModel.setActiveContact(null) },
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            // Empty state placeholder
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                NexusButterflyLogo(modifier = Modifier.size(80.dp), isDark = isDark)
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = "AirMessenger",
                                    color = if (isDark) Color.White else Color(0xFF0F172A),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Selecciona un chat para iniciar una conversación en el acto.",
                                    color = if (isDark) Color.LightGray else Color(0xFF475569),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            } else {
                // Mobile Portrait Native Single Screen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 86.dp)
                ) {
                    // Contact list / Feed Main viewport
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .nexusGlass(isDark = isDark, cornerRadius = 28.dp, time = shaderTime)
                    ) {
                        WlmContactsWindow(
                            viewModel = viewModel,
                            modifier = Modifier.fillMaxSize(),
                            onContactSelected = { contact ->
                                viewModel.setActiveContact(contact.id)
                            }
                        )
                    }

                    // Native iOS Horizontal slide overlay for Chat
                    AnimatedVisibility(
                        visible = activeContactId != null,
                        enter = slideInHorizontally(initialOffsetX = { it }),
                        exit = slideOutHorizontally(targetOffsetX = { it })
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .nexusGlass(isDark = isDark, cornerRadius = 28.dp, time = shaderTime)
                        ) {
                            WlmChatWindow(
                                viewModel = viewModel,
                                onBack = { viewModel.setActiveContact(null) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }

        // ══════════════════════════════════════════════════════════════════
        // FLOATING PILL DOCK NAVIGATION BAR (iOS 26 Liquid Glass Style)
        // ══════════════════════════════════════════════════════════════════
        GlassPillNavBar(
            selectedTab = selectedTab,
            isDark = isDark,
            onTabChange = { viewModel.setSelectedTab(it) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .navigationBarsPadding()
        )

        // --- MODERN FLOATING TOAST NOTIFICATION ---
        AnimatedVisibility(
            visible = toastNotification != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 88.dp)
                .widthIn(max = 300.dp)
        ) {
            toastNotification?.let { toast ->
                Box(
                    modifier = Modifier
                        .nexusGlass(isDark = isDark, cornerRadius = 20.dp, time = shaderTime)
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarView(avatarIndex = toast.avatarIndex, size = 38.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = toast.title,
                                color = if (isDark) Color.White else Color(0xFF0F172A),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = toast.body,
                                color = if (isDark) Color.LightGray else Color(0xFF475569),
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * iOS 26 dynamic Dynamic Island header displaying the app title, butterfly logo,
 * status badge, theme control, and quick user profile shortcut actions.
 */
@Composable
fun DynamicIslandHeader(
    userProfile: UserProfile?,
    isDark: Boolean,
    onToggleDark: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .statusBarsPadding()
    ) {
        // Dynamic Island Body
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .background(
                    if (isDark) Color(0xFF0F172A).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.75f),
                    RoundedCornerShape(26.dp)
                )
                .border(
                    0.8.dp,
                    if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                    RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            NexusButterflyLogo(modifier = Modifier.size(18.dp), isDark = isDark)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "AirMessenger",
                color = if (isDark) Color.White else Color(0xFF0F172A),
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
            userProfile?.let { profile ->
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(getStatusColor(profile.statusType))
                )
            }
        }

        // Quick profile actions
        Row(
            modifier = Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f))
                    .clickable { onToggleDark() },
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (isDark) "☀️" else "🌙", fontSize = 14.sp)
            }

            userProfile?.let { profile ->
                AvatarView(
                    avatarIndex = profile.avatarIndex,
                    size = 34.dp,
                    statusType = profile.statusType,
                    modifier = Modifier.clickable { onAvatarClick() }
                )
            }
        }
    }
}

private data class GlassPillNavItem(
    val id: Int,
    val icon: ImageVector,
    val label: String
)

/**
 * 2026 Spatial floating dock tab bar.
 */
@Composable
private fun GlassPillNavBar(
    selectedTab: Int,
    isDark: Boolean,
    onTabChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        GlassPillNavItem(0, Icons.Default.People, "Contactos"),
        GlassPillNavItem(1, Icons.Default.ChatBubble, "Chats"),
        GlassPillNavItem(2, Icons.Default.Notifications, "Novedades")
    )

    val indicatorPosition by animateFloatAsState(
        targetValue = selectedTab.toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tab_slide"
    )

    val pillShape = RoundedCornerShape(28.dp)

    Box(
        modifier = modifier.testTag("glass_pill_navbar")
    ) {
        // Shadow glow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 2.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = pillShape,
                    ambientColor = if (isDark) Color(0xFF818CF8).copy(alpha = 0.15f) else Color(0xFF475569).copy(alpha = 0.1f),
                    spotColor = if (isDark) Color(0xFF818CF8).copy(alpha = 0.3f) else Color(0xFF475569).copy(alpha = 0.2f)
                )
        )

        Row(
            modifier = Modifier
                .clip(pillShape)
                .drawBehind {
                    val w = size.width
                    val h = size.height
                    val cr = 28.dp.toPx()

                    // Frosted Glass Fill
                    val glassFill = if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF0F172A).copy(alpha = 0.85f), Color(0xFF020617).copy(alpha = 0.95f))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.75f), Color(0xFFF1F5F9).copy(alpha = 0.85f))
                        )
                    }
                    drawRoundRect(brush = glassFill, cornerRadius = CornerRadius(cr, cr))

                    // Sliding liquid indicator
                    val itemWidth = w / items.size
                    val indX = indicatorPosition * itemWidth
                    val indPadding = 6.dp.toPx()
                    val indCorner = 22.dp.toPx()

                    // Soft indicator glow
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF818CF8).copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(indX + itemWidth / 2, h / 2),
                            radius = itemWidth * 0.6f
                        ),
                        topLeft = Offset(indX + indPadding, indPadding),
                        size = androidx.compose.ui.geometry.Size(itemWidth - indPadding * 2, h - indPadding * 2),
                        cornerRadius = CornerRadius(indCorner, indCorner)
                    )

                    // Solid indicator fill
                    val indFill = if (isDark) {
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF312E81).copy(alpha = 0.75f), Color(0xFF1E1B4B).copy(alpha = 0.85f))
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.9f), Color(0xFFE0E7FF).copy(alpha = 0.8f))
                        )
                    }
                    drawRoundRect(
                        brush = indFill,
                        topLeft = Offset(indX + indPadding, indPadding),
                        size = androidx.compose.ui.geometry.Size(itemWidth - indPadding * 2, h - indPadding * 2),
                        cornerRadius = CornerRadius(indCorner, indCorner)
                    )

                    // Inner border highlight
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White.copy(alpha = if (isDark) 0.2f else 0.5f), Color.Transparent),
                            start = Offset(indX, 0f),
                            end = Offset(indX + itemWidth, h)
                        ),
                        topLeft = Offset(indX + indPadding, indPadding),
                        size = androidx.compose.ui.geometry.Size(itemWidth - indPadding * 2, h - indPadding * 2),
                        cornerRadius = CornerRadius(indCorner, indCorner),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.0f)
                    )

                    // Outer border
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (isDark) 0.15f else 0.40f),
                                Color(0xFF818CF8).copy(alpha = 0.25f),
                                Color.White.copy(alpha = if (isDark) 0.05f else 0.15f)
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(w, h)
                        ),
                        cornerRadius = CornerRadius(cr, cr),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.0f)
                    )
                }
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = selectedTab == item.id

                val itemColor = if (isSelected) {
                    if (isDark) Color(0xFF818CF8) else Color(0xFF1E1B4B)
                } else {
                    if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onTabChange(item.id)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = itemColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = itemColor,
                            fontSize = 9.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
