package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ChatMessage
import com.example.data.Contact
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WlmChatWindow(
    viewModel: MessengerViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {}
) {
    val activeContact by viewModel.activeContact.collectAsState()
    val activeConversation by viewModel.activeConversation.collectAsState()
    val shakeTrigger by viewModel.shakeTrigger.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    // Formatting options
    val inputFontColor by viewModel.textFontColor.collectAsState()
    val inputIsBold by viewModel.textIsBold.collectAsState()
    val inputIsItalic by viewModel.textIsItalic.collectAsState()
    val inputIsUnderline by viewModel.textIsUnderline.collectAsState()

    var inputMessageText by remember { mutableStateOf("") }
    var sidebarExpanded by remember { mutableStateOf(true) }
    var showEmoticonsGrid by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }

    // Visual shake offsets
    var shakeX by remember { mutableStateOf(0f) }
    var shakeY by remember { mutableStateOf(0f) }

    // Simple nudge bounce state
    var isBouncing by remember { mutableStateOf(false) }
    val nudgeScale by animateFloatAsState(
        targetValue = if (isBouncing) 1.25f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium),
        finishedListener = { isBouncing = false },
        label = "nudge_bounce"
    )
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            isBouncing = true
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val messageListState = rememberLazyListState()

    // Theme adjustments – Retro 2009 translucent Aero Glass colors
    val panelBg = if (isDark) Color(0x751E283A) else Color(0x65CDE0FF)
    val contentBg = if (isDark) Color(0x8C10141A) else Color(0xB2FFFFFF) 
    val separatorColor = if (isDark) Color(0x2EFFFFFF) else Color(0x280D47A1)
    val textPrimary = if (isDark) Color(0xFFFAFAFA) else Color(0xFF0D47A1)
    val textSecondary = if (isDark) Color(0xFFB5C9DF) else Color(0xFF2C5E94)

    // Trigger visual shake when shakeTrigger increments
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            // Rapid offset shake
            for (step in 1..8) {
                shakeX = (-10..10).random().toFloat()
                shakeY = (-10..10).random().toFloat()
                delay(40)
            }
            // Restore center
            shakeX = 0f
            shakeY = 0f
        }
    }

    // Scroll to bottom when conversation increases
    LaunchedEffect(activeConversation.size) {
        if (activeConversation.isNotEmpty()) {
            messageListState.animateScrollToItem(activeConversation.size - 1)
        }
    }

    // The entire window frame shaking is accomplished using Modifier.offset!
    Column(
        modifier = modifier
            .fillMaxSize()
            .offset(x = shakeX.dp, y = shakeY.dp)
            .background(Color.Transparent)
    ) {
        // --- Native iOS 26 Conversation Header ---
        activeContact?.let { contact ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        if (isDark) Color(0xFF0F172A).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.4f)
                    )
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Back button on mobile portrait
                IconButton(onClick = onBack, modifier = Modifier.size(36.dp).testTag("chat_back_button")) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = textPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(4.dp))
                
                AvatarView(
                    avatarIndex = contact.avatarIndex,
                    size = 40.dp,
                    statusType = contact.statusType,
                    modifier = Modifier.testTag("chat_contact_header_avatar")
                )

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        color = textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = if (contact.isTyping) "✍️ escribiendo..." else contact.statusMessage,
                        color = if (contact.isTyping) Color(0xFF818CF8) else textSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontStyle = if (contact.isTyping) FontStyle.Italic else FontStyle.Normal
                    )
                }

                // Call Actions
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(end = 4.dp)
                ) {
                    IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                        Text("📹", fontSize = 18.sp)
                    }
                    IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Voice Call",
                            tint = textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = separatorColor, thickness = 0.5.dp)

        // --- MIDDLE BODY (Messages on left side, slide-out sidebar info on right) ---
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Main Messages area (left pane)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // List of loaded messages
                LazyColumn(
                    state = messageListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(activeConversation.size) { i ->
                        val message = activeConversation[i]
                        WlmMessageBubble(
                            message = message,
                            contactName = activeContact?.name ?: "Otro",
                            isDark = isDark
                        )
                    }
                }

                // Small typing status indicator at the base of the list
                activeContact?.takeIf { it.isTyping }?.let { contact ->
                    Text(
                        text = "✍️ ${contact.name} está escribiendo...",
                        color = textSecondary,
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
                    )
                }

                HorizontalDivider(color = separatorColor, thickness = 0.5.dp)

                // --- FORMATTING TOOLBAR ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .background(if (isDark) Color(0xFF1D1D1D) else Color(0xFFF4F4F4))
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Emoticons button
                        IconButton(
                            onClick = { showEmoticonsGrid = !showEmoticonsGrid },
                            modifier = Modifier.size(24.dp).testTag("emoticon_button")
                        ) {
                            Text("😊", fontSize = 13.sp)
                        }

                        // Bold formatting toggle
                        IconButton(
                            onClick = { viewModel.textIsBold.value = !inputIsBold },
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (inputIsBold) (if (isDark) Color(0xFF3A3A3A) else Color(0xFFDCDCDC))
                                    else Color.Transparent,
                                    RoundedCornerShape(2.dp)
                                )
                        ) {
                            Text("B", fontWeight = FontWeight.Bold, color = textPrimary, fontSize = 10.sp)
                        }

                        // Italic formatting toggle
                        IconButton(
                            onClick = { viewModel.textIsItalic.value = !inputIsItalic },
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (inputIsItalic) (if (isDark) Color(0xFF3A3A3A) else Color(0xFFDCDCDC))
                                    else Color.Transparent,
                                    RoundedCornerShape(2.dp)
                                )
                        ) {
                            Text("I", fontStyle = FontStyle.Italic, color = textPrimary, fontSize = 10.sp)
                        }

                        // Underline formatting toggle
                        IconButton(
                            onClick = { viewModel.textIsUnderline.value = !inputIsUnderline },
                            modifier = Modifier
                                .size(24.dp)
                                .background(
                                    if (inputIsUnderline) (if (isDark) Color(0xFF3A3A3A) else Color(0xFFDCDCDC))
                                    else Color.Transparent,
                                    RoundedCornerShape(2.dp)
                                )
                        ) {
                            Text("U", textDecoration = TextDecoration.Underline, color = textPrimary, fontSize = 10.sp)
                        }

                        // Colors palette selector trigger
                        IconButton(
                            onClick = { showColorPicker = !showColorPicker },
                            modifier = Modifier.size(24.dp).testTag("color_picker_button")
                        ) {
                            Text("🎨", fontSize = 10.sp)
                        }
                    }

                    // Classical MSN nudge buzz trigger (Zumbido!)
                    Button(
                        onClick = { viewModel.sendNudge() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFEC4899),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        modifier = Modifier
                            .height(28.dp)
                            .graphicsLayer {
                                scaleX = nudgeScale
                                scaleY = nudgeScale
                            }
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(14.dp),
                                ambientColor = Color(0xFFEC4899).copy(alpha = 0.4f),
                                spotColor = Color(0xFFEC4899).copy(alpha = 0.6f)
                            )
                            .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .testTag("nudge_button")
                    ) {
                        Text("⚡ Zumbido", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Formatting Popups
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Ascii emoticons grid helper
                    if (showEmoticonsGrid) {
                        val msnEmoticonList = listOf(
                            ":)" to "😊",
                            ":D" to "😁",
                            ":P" to "😛",
                            ";)" to "😉",
                            ":(" to "😞",
                            ":O" to "😮",
                            "(H)" to "😎",
                            ":|" to "😐",
                            ">:(" to "😠",
                            ":S" to "😕",
                            "\\o/" to "🙌"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Color(0xFF242424) else Color(0xFFEAEAEA))
                                .horizontalScroll(rememberScrollState())
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            msnEmoticonList.forEach { (textCode, icon) ->
                                Text(
                                    text = "$icon $textCode",
                                    fontSize = 12.sp,
                                    color = textPrimary,
                                    modifier = Modifier
                                        .clickable {
                                            inputMessageText += " $textCode "
                                            showEmoticonsGrid = false
                                        }
                                        .background(
                                            if (isDark) Color(0xFF1E1E1E) else Color.White,
                                            RoundedCornerShape(2.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Font color options selection
                    if (showColorPicker) {
                        val colorMap = listOf(
                            "#1A1A1A" to "Negro",
                            "#0078D7" to "Azul",
                            "#107C10" to "Verde",
                            "#E81123" to "Rojo",
                            "#7F10C0" to "Púrpura"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Color(0xFF242424) else Color(0xFFEAEAEA))
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            colorMap.forEach { (hex, label) ->
                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            viewModel.textFontColor.value = hex
                                            showColorPicker = false
                                        }
                                        .background(Color(android.graphics.Color.parseColor(hex)), RoundedCornerShape(2.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = if (hex == "#1D1D1D" || hex == "#1A1A1A") Color.White else Color.White,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = separatorColor, thickness = 0.5.dp)

                // --- CHAT TEXT INPUT ROW ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputMessageText,
                        onValueChange = { inputMessageText = it },
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            color = textPrimary,
                            fontWeight = if (inputIsBold) FontWeight.Bold else FontWeight.Normal,
                            fontStyle = if (inputIsItalic) FontStyle.Italic else FontStyle.Normal,
                            textDecoration = if (inputIsUnderline) TextDecoration.Underline else TextDecoration.None
                        ),
                        placeholder = {
                            Text(
                                "Escribe un mensaje aquí...",
                                fontSize = 11.sp,
                                color = textSecondary.copy(alpha = 0.6f)
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("chat_message_input"),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF00E5FF),
                            unfocusedBorderColor = separatorColor,
                            focusedContainerColor = contentBg,
                            unfocusedContainerColor = contentBg
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Modern Send Button
                    NexusModernButton(
                        onClick = {
                            if (inputMessageText.isNotBlank()) {
                                viewModel.sendMessage(inputMessageText)
                                inputMessageText = ""
                            }
                        },
                        glassColor = Color(0xFF3B82F6),
                        modifier = Modifier
                            .height(38.dp)
                            .testTag("send_message_button")
                    ) {
                        Text("Enviar", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            // Expanded companion contact side panel info, toggle-collapsible
            AnimatedVisibility(
                visible = sidebarExpanded,
                enter = expandHorizontally(expandFrom = Alignment.End),
                exit = shrinkHorizontally(shrinkTowards = Alignment.End),
                modifier = Modifier.fillMaxHeight()
            ) {
                Row(modifier = Modifier.fillMaxHeight()) {
                    VerticalDivider(color = separatorColor, modifier = Modifier.fillMaxHeight().width(0.5.dp))

                    activeContact?.let { contact ->
                        Column(
                            modifier = Modifier
                                .width(150.dp)
                                .fillMaxHeight()
                                .background(if (isDark) Color(0xFF1B1B1B) else Color(0xFFF9F9F9))
                                .padding(12.dp)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Big profile avatar image
                            AvatarView(avatarIndex = contact.avatarIndex, size = 86.dp)
                            
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = contact.name,
                                color = textPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = contact.email,
                                color = textSecondary,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            HorizontalDivider(color = separatorColor, thickness = 0.5.dp)

                            Spacer(modifier = Modifier.height(14.dp))

                            // Shared info category mockup
                            Text(
                                "ARCHIVOS COMPARTIDOS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "📎 Sin archivos",
                                fontSize = 9.sp,
                                color = textSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "FOTOS COMPARTIDAS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = textSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "📷 Ninguna todavía",
                                fontSize = 9.sp,
                                color = textSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                        }
                    }
                }
            }

            // Collapse handle button with sliding arrow indicator
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(16.dp)
                    .background(if (isDark) Color(0xFF222222) else Color(0xFFE8E8E8))
                    .clickable { sidebarExpanded = !sidebarExpanded },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (sidebarExpanded) "▶" else "◀",
                    fontSize = 8.sp,
                    color = textSecondary
                )
            }
        }
    }
}

// Render dynamic custom formatted chat bubbles
@Composable
fun WlmMessageBubble(
    message: ChatMessage,
    contactName: String,
    isDark: Boolean
) {
    if (message.isNudge) {
        // Render Nudge/Zumbido warning strip bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .background(
                    if (isDark) Color(0x664C1014) else Color(0x66FEECEE),
                    RoundedCornerShape(12.dp)
                )
                .border(1.dp, Color(0xFFE81123).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "⚡ ${message.content}",
                color = if (isDark) Color(0xFFFF828A) else Color(0xFFC4111F),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    } else {
        val bubbleShape = if (message.isMe) {
            RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = 16.dp,
                bottomEnd = 4.dp
            )
        } else {
            RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = 4.dp,
                bottomEnd = 16.dp
            )
        }

        val bubbleBg = if (message.isMe) {
            Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color(0xBF0A84FF), Color(0x990055D4)) // iOS Vibrant Blue Glass
                } else {
                    listOf(Color(0xD9007AFF), Color(0xB33399FF)) // iOS Light Blue Glass
                }
            )
        } else {
            Brush.linearGradient(
                colors = if (isDark) {
                    listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.05f))
                } else {
                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.65f))
                }
            )
        }

        val bubbleBorder = if (message.isMe) {
            Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.10f))
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = if (isDark) 0.20f else 0.60f), Color.White.copy(alpha = 0.10f))
            )
        }

        val senderColor = if (message.isMe) {
            if (isDark) Color(0xFF64D2FF) else Color(0xFF007AFF)
        } else {
            if (isDark) Color(0xFF30D158) else Color(0xFF34C759)
        }

        val nameText = if (message.isMe) "Tú" else message.senderName

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = if (message.isMe) Alignment.End else Alignment.Start
        ) {
            // Header showing name and time above the bubble
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = nameText,
                    color = senderColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                val timeLabel = remember(message.timestamp) { formatSimpleTime(message.timestamp) }
                Text(
                    text = timeLabel,
                    color = if (isDark) Color.Gray else Color.LightGray,
                    fontSize = 8.sp
                )
            }

            // The glass bubble container itself
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 6.dp,
                        shape = bubbleShape,
                        clip = false,
                        ambientColor = if (message.isMe) Color(0xFF007AFF).copy(alpha = 0.15f) else Color.Transparent,
                        spotColor = if (message.isMe) Color(0xFF007AFF).copy(alpha = 0.25f) else Color.Transparent
                    )
                    .clip(bubbleShape)
                    .background(bubbleBg)
                    .border(0.8.dp, bubbleBorder, bubbleShape)
                    // Bevel sheen highlight drawing representing SVG distortion
                    .drawBehind {
                        val w = size.width
                        val h = size.height
                        
                        // Top light sheen
                        val sheenPath = Path().apply {
                            moveTo(8f, 1f)
                            lineTo(w - 8f, 1f)
                            quadraticTo(w - 1f, 1f, w - 1f, 8f)
                            lineTo(w - 1f, h * 0.25f)
                            quadraticTo(w * 0.5f, h * 0.12f, 1f, h * 0.25f)
                            lineTo(1f, 8f)
                            quadraticTo(1f, 1f, 8f, 1f)
                            close()
                        }
                        drawPath(
                            path = sheenPath,
                            color = Color.White.copy(alpha = if (message.isMe) 0.25f else 0.4f)
                        )
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                val contentParsed = remember(message.content) { parseMsnEmoticonsUnicode(message.content) }
                val parsedBubbleColor = remember(message.fontColor) {
                    try {
                        Color(android.graphics.Color.parseColor(message.fontColor))
                    } catch (e: Exception) {
                        if (isDark) Color.White else Color.Black
                    }
                }

                Text(
                    text = contentParsed,
                    color = parsedBubbleColor,
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontStyle = if (message.isItalic) FontStyle.Italic else FontStyle.Normal,
                    fontWeight = if (message.isBold) FontWeight.Bold else FontWeight.Normal,
                    textDecoration = if (message.isUnderline) TextDecoration.Underline else TextDecoration.None
                )
            }
        }
    }
}

// Convert common text codes to interactive emojis representing historical emoticons
fun parseMsnEmoticonsUnicode(text: String): String {
    var outcome = text
    val replacements = mapOf(
        ":)" to "😊",
        ":-)" to "😊",
        ":D" to "😁",
        ":-D" to "😁",
        ":P" to "😛",
        ":-P" to "😛",
        ";)" to "😉",
        ";-)" to "😉",
        ":(" to "😞",
        ":-(" to "😞",
        ":O" to "😮",
        ":-O" to "😮",
        "(H)" to "😎",
        "(h)" to "😎",
        ":|" to "😐",
        ":-|" to "😐",
        ">:(" to "😠",
        ">:-(" to "😠",
        ":S" to "😕",
        ":-S" to "😕",
        "\\o/" to "🙌"
    )
    for ((key, value) in replacements) {
        outcome = outcome.replace(key, value)
    }
    return outcome
}

fun formatSimpleTime(timestamp: Long): String {
    val date = java.util.Date(timestamp)
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(date)
}
