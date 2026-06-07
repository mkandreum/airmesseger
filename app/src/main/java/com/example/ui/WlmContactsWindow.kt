package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Contact
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WlmContactsWindow(
    viewModel: MessengerViewModel,
    modifier: Modifier = Modifier,
    isOverlayWindow: Boolean = false,
    onContactSelected: (Contact) -> Unit = {}
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val allContacts by viewModel.allContacts.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    var showStatusDropdown by remember { mutableStateOf(false) }
    var isEditingName by remember { mutableStateOf(false) }
    var isEditingStatusMsg by remember { mutableStateOf(false) }

    var editedName by remember(userProfile) { mutableStateOf(userProfile?.name ?: "") }
    var editedStatusMsg by remember(userProfile) { mutableStateOf(userProfile?.statusMessage ?: "") }
    var showAvatarPicker by remember { mutableStateOf(false) }
    var showAddContactDialog by remember { mutableStateOf(false) }

    // Dialog state for quick action alerts
    var quickActionAlertText by remember { mutableStateOf<String?>(null) }

    val focusManager = LocalFocusManager.current

    // Foldout state for accordion categories
    val categoryExpanded = remember {
        mutableStateMapOf<String, Boolean>().apply {
            put("Favoritos", true)
            put("Amigos", true)
            put("Trabajo", true)
            put("Sin grupo", true)
        }
    }

    // Retro 2009 translucent Aero Glass colors
    val panelBg = if (isDark) Color(0x2A101626) else Color(0x35FFFFFF)
    val contentBg = if (isDark) Color(0x4D070B15) else Color(0x66FFFFFF)
    val dividerColor = if (isDark) Color(0x1AFFFFFF) else Color(0x1F000000)
    val textPrimary = if (isDark) Color(0xFFFFFFFF) else Color(0xFF0F172A)
    val textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {


        // --- Header / User personal profile area (Bento Grid) ---
        userProfile?.let { profile ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Bento Item 1: Avatar Card
                    Box(
                        modifier = Modifier
                            .weight(0.32f)
                            .height(96.dp)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.02f),
                                RoundedCornerShape(18.dp)
                            )
                            .border(
                                0.8.dp,
                                if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(18.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        AvatarView(
                            avatarIndex = profile.avatarIndex,
                            size = 56.dp,
                            statusType = profile.statusType,
                            modifier = Modifier
                                .clickable { showAvatarPicker = true }
                                .testTag("my_profile_avatar")
                        )
                    }

                    // Bento Item 2: User details Card (Name & status message)
                    Column(
                        modifier = Modifier
                            .weight(0.68f)
                            .height(96.dp)
                            .background(
                                if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.02f),
                                RoundedCornerShape(18.dp)
                            )
                            .border(
                                0.8.dp,
                                if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.5f),
                                RoundedCornerShape(18.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        // Editable Profile name
                        if (isEditingName) {
                            OutlinedTextField(
                                value = editedName,
                                onValueChange = { editedName = it },
                                textStyle = TextStyle(fontSize = 13.sp, color = textPrimary, fontWeight = FontWeight.Bold),
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        isEditingName = false
                                        viewModel.updateProfile(
                                            editedName,
                                            userProfile?.statusMessage ?: "",
                                            userProfile?.statusType ?: "available",
                                            userProfile?.avatarIndex ?: 0
                                        )
                                    }) {
                                        Icon(Icons.Default.Check, "Save", tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                                    }
                                }
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { isEditingName = true }
                            ) {
                                Text(
                                    text = profile.name,
                                    color = textPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit name",
                                    tint = textSecondary.copy(alpha = 0.5f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Editable status message
                        if (isEditingStatusMsg) {
                            OutlinedTextField(
                                value = editedStatusMsg,
                                onValueChange = { editedStatusMsg = it },
                                textStyle = TextStyle(fontSize = 11.sp, color = textSecondary),
                                modifier = Modifier.fillMaxWidth().height(42.dp),
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        isEditingStatusMsg = false
                                        viewModel.updateProfile(
                                            userProfile?.name ?: "Tú",
                                            editedStatusMsg,
                                            userProfile?.statusType ?: "available",
                                            userProfile?.avatarIndex ?: 0
                                        )
                                    }) {
                                        Icon(Icons.Default.Check, "Save", tint = Color(0xFF3B82F6), modifier = Modifier.size(16.dp))
                                    }
                                }
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { isEditingStatusMsg = true }
                            ) {
                                Text(
                                    text = if (profile.statusMessage.isBlank()) "¿Qué estás pensando?" else profile.statusMessage,
                                    color = if (profile.statusMessage.isBlank()) textSecondary.copy(alpha = 0.6f) else textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit status message",
                                    tint = textSecondary.copy(alpha = 0.4f),
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }

                // Bento Item 3: Presence selector & Quick Stats
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isDark) Color.White.copy(alpha = 0.04f) else Color.Black.copy(alpha = 0.02f),
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            0.8.dp,
                            if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.5f),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Dropdown selector
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showStatusDropdown = true }
                                .background(
                                    if (isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.04f),
                                    RoundedCornerShape(20.dp)
                                )
                                .border(
                                    0.8.dp,
                                    if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                                    RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("status_dropdown_trigger")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(getStatusColor(profile.statusType))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = getStatusLabel(profile.statusType),
                                fontSize = 11.sp,
                                color = textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.ArrowDropDown,
                                contentDescription = "Status options",
                                tint = textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        // Retro-themed Status Dropdown Menu
                        DropdownMenu(
                            expanded = showStatusDropdown,
                            onDismissRequest = { showStatusDropdown = false },
                            modifier = Modifier
                                .background(if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9))
                                .border(0.8.dp, dividerColor, RoundedCornerShape(12.dp))
                        ) {
                            val statuses = listOf(
                                "available" to "🟢 Disponible",
                                "busy" to "🔴 No molestar",
                                "away" to "🟡 Ausente",
                                "invisible" to "⚪ Invisible"
                            )
                            statuses.forEach { (type, label) ->
                                DropdownMenuItem(
                                    text = { Text(label, fontSize = 12.sp, color = textPrimary) },
                                    onClick = {
                                        showStatusDropdown = false
                                        viewModel.updateProfile(
                                            profile.name,
                                            profile.statusMessage,
                                            type,
                                            profile.avatarIndex
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // Stats element (2026 feel stats)
                    Text(
                        text = "🟢 ${allContacts.count { it.statusType != "offline" }} Online",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }

        HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

        // --- Search bar / filter block ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                textStyle = TextStyle(fontSize = 11.sp, color = textPrimary),
                placeholder = {
                    Text(
                        "Buscar o agregar contacto...",
                        fontSize = 11.sp,
                        color = textSecondary.copy(alpha = 0.6f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        modifier = Modifier.size(14.dp),
                        tint = textSecondary
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .testTag("contact_search_bar"),
                singleLine = true,
                shape = RoundedCornerShape(21.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF818CF8),
                    unfocusedBorderColor = dividerColor,
                    focusedContainerColor = if (isDark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.4f),
                    unfocusedContainerColor = if (isDark) Color.Black.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.2f)
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Add contact quick text button styled as a modern 2026 button
            NexusModernButton(
                onClick = { showAddContactDialog = true },
                glassColor = Color(0xFF3B82F6),
                modifier = Modifier
                    .height(38.dp)
                    .testTag("add_contact_button")
            ) {
                Text("+ Contacto", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }



        // --- TAB BODY AREA ---
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (selectedTab) {
                0 -> {
                    // Contact list tab (Grouped Accordions)
                    val filteredContacts = allContacts.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                        it.email.contains(searchQuery, ignoreCase = true)
                    }

                    if (filteredContacts.isEmpty()) {
                        WlmEmptyContactsState(isDark)
                    } else {
                        val groups = listOf("Favoritos", "Amigos", "Trabajo")
                        val uncategorized = filteredContacts.filter { it.groupName !in groups }

                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            groups.forEach { groupName ->
                                val groupContacts = filteredContacts.filter { it.groupName == groupName }
                                if (groupContacts.isNotEmpty() || searchQuery.isBlank()) {
                                    WlmGroupAccordionHeader(
                                        name = groupName,
                                        countOnline = groupContacts.count { it.statusType != "offline" },
                                        countTotal = groupContacts.size,
                                        isExpanded = categoryExpanded[groupName] ?: true,
                                        isDark = isDark,
                                        onToggle = { categoryExpanded[groupName] = !(categoryExpanded[groupName] ?: true) }
                                    )

                                    AnimatedVisibility(
                                        visible = categoryExpanded[groupName] ?: true,
                                        enter = expandVertically(),
                                        exit = shrinkVertically()
                                    ) {
                                        Column {
                                            groupContacts.forEach { contact ->
                                                WlmContactRow(
                                                    contact = contact,
                                                    isDark = isDark,
                                                    onSelect = { onContactSelected(contact) },
                                                    onDelete = { viewModel.deleteContact(contact.id) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (uncategorized.isNotEmpty()) {
                                WlmGroupAccordionHeader(
                                    name = "Sin grupo",
                                    countOnline = uncategorized.count { it.statusType != "offline" },
                                    countTotal = uncategorized.size,
                                    isExpanded = categoryExpanded["Sin grupo"] ?: true,
                                    isDark = isDark,
                                    onToggle = { categoryExpanded["Sin grupo"] = !(categoryExpanded["Sin grupo"] ?: true) }
                                )

                                AnimatedVisibility(
                                    visible = categoryExpanded["Sin grupo"] ?: true,
                                    enter = expandVertically(),
                                    exit = shrinkVertically()
                                ) {
                                    Column {
                                        uncategorized.forEach { contact ->
                                            WlmContactRow(
                                                contact = contact,
                                                isDark = isDark,
                                                onSelect = { onContactSelected(contact) },
                                                onDelete = { viewModel.deleteContact(contact.id) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // Chats/Conversations Recent Tab
                    // Find contacts that have active chat logs or unread messages
                    val recents = allContacts.filter { it.unreadCount > 0 || it.lastMessageTime > 0 }
                        .sortedByDescending { it.lastMessageTime }

                    if (recents.isEmpty()) {
                        WlmEmptyRecentChatsState(isDark)
                    } else {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            recents.forEach { contact ->
                                WlmRecentChatContactRow(
                                    contact = contact,
                                    isDark = isDark,
                                    onClick = { onContactSelected(contact) }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    // Feed social updates tab (Charming retro stories)
                    WlmSocialUpdatesFeed(isDark)
                }
            }
        }

        HorizontalDivider(color = dividerColor, thickness = 0.5.dp)

        // --- Bottom action bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .background(panelBg)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                WlmBottomActionIcon(
                    label = "📧 Mail",
                    isDark = isDark,
                    onClick = { quickActionAlertText = "¡Tienes 12 correos nuevos sin leer en tu bandeja de entrada de Hotmail!" }
                )
                WlmBottomActionIcon(
                    label = "📷 Webcam",
                    isDark = isDark,
                    onClick = { quickActionAlertText = "Servicio de Webcam listo para videollamadas Metro de alta velocidad." }
                )
                WlmBottomActionIcon(
                    label = "🎮 Juegos",
                    isDark = isDark,
                    onClick = { quickActionAlertText = "Invita a un amigo a jugar Buscaminas o Tres en línea clásicos." }
                )
            }

            // Quick toggles: Dark Mode & Reset database button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { viewModel.toggleDarkMode() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Text(
                        text = if (isDark) "☀️" else "🌙",
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = "⚙️",
                    fontSize = 15.sp,
                    color = textSecondary,
                    modifier = Modifier
                        .clickable { viewModel.toggleDarkMode() }
                        .padding(4.dp)
                )
            }
        }
    }

    // --- DIALOGS AND POPUPS ---

    // Avatar Picker Dialog
    if (showAvatarPicker) {
        AlertDialog(
            onDismissRequest = { showAvatarPicker = false },
            title = { Text("Elegir Avatar Clásico", fontSize = 15.sp, color = textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Selecciona un avatar MSN de la época:", fontSize = 12.sp, color = textSecondary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (i in 0..8) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clickable {
                                        showAvatarPicker = false
                                        viewModel.updateProfile(
                                            userProfile?.name ?: "Tú",
                                            userProfile?.statusMessage ?: "",
                                            userProfile?.statusType ?: "available",
                                            i
                                        )
                                    }
                            ) {
                                AvatarView(avatarIndex = i, size = 48.dp)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAvatarPicker = false }) {
                    Text("Cancelar", fontSize = 12.sp)
                }
            },
            containerColor = contentBg
        )
    }

    // Add Contact Dialog
    if (showAddContactDialog) {
        var friendName by remember { mutableStateOf("") }
        var friendEmail by remember { mutableStateOf("") }
        var friendGroup by remember { mutableStateOf("Amigos") }
        var selectedFriendAvatar by remember { mutableStateOf(3) }

        AlertDialog(
            onDismissRequest = { showAddContactDialog = false },
            title = {
                Text(
                    "Agregar un Contacto Nuevo",
                    fontSize = 15.sp,
                    color = textPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = friendName,
                        onValueChange = { friendName = it },
                        label = { Text("Nombre o alias", fontSize = 11.sp) },
                        textStyle = TextStyle(fontSize = 12.sp, color = textPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = friendEmail,
                        onValueChange = { friendEmail = it },
                        label = { Text("Email (Hotmail o MSN)", fontSize = 11.sp) },
                        textStyle = TextStyle(fontSize = 12.sp, color = textPrimary),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Column {
                        Text("Grupo de contactos:", fontSize = 11.sp, color = textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Favoritos", "Amigos", "Trabajo").forEach { group ->
                                val isSel = friendGroup == group
                                FilterChip(
                                    selected = isSel,
                                    onClick = { friendGroup = group },
                                    label = { Text(group, fontSize = 10.sp) }
                                )
                            }
                        }
                    }

                    Column {
                        Text("Elige su avatar:", fontSize = 11.sp, color = textSecondary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (i in 1..8) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .border(
                                            if (selectedFriendAvatar == i) 2.dp else 0.dp,
                                            if (selectedFriendAvatar == i) Color(0xFF0078D7) else Color.Transparent,
                                            RoundedCornerShape(4.dp)
                                        )
                                        .clickable { selectedFriendAvatar = i }
                                ) {
                                    AvatarView(avatarIndex = i, size = 36.dp)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (friendName.isNotBlank() && friendEmail.isNotBlank()) {
                            viewModel.addContact(
                                friendName,
                                friendEmail,
                                "¡Hola! Estoy usando AirMessenger 😊",
                                friendGroup,
                                selectedFriendAvatar
                            )
                            showAddContactDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0078D7))
                ) {
                    Text("Agregar", fontSize = 12.sp, color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddContactDialog = false }) {
                    Text("Cancelar", fontSize = 12.sp)
                }
            },
            containerColor = contentBg
        )
    }

    // Quick Alert Dialog
    quickActionAlertText?.let { alertText ->
        AlertDialog(
            onDismissRequest = { quickActionAlertText = null },
            title = { Text("Notificación de AirMessenger", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = textPrimary) },
            text = { Text(alertText, fontSize = 12.sp, color = textSecondary) },
            confirmButton = {
                Button(onClick = { quickActionAlertText = null }) {
                    Text("Aceptar", fontSize = 11.sp)
                }
            },
            containerColor = contentBg
        )
    }
}

@Composable
fun WlmTitleButton(
    symbol: String,
    isDark: Boolean,
    isClose: Boolean = false,
    onClick: () -> Unit
) {
    val dotColor = when (symbol) {
        "✖" -> Color(0xFFEF4444) // Close: Red
        "⬜" -> Color(0xFF10B981) // Maximize: Green
        "—" -> Color(0xFFF59E0B) // Minimize: Yellow
        else -> if (isDark) Color.LightGray else Color.DarkGray
    }
    Box(
        modifier = Modifier
            .size(24.dp, 24.dp)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(dotColor)
                .border(0.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        )
    }
}

@Composable
fun WlmGroupAccordionHeader(
    name: String,
    countOnline: Int,
    countTotal: Int,
    isExpanded: Boolean,
    isDark: Boolean,
    onToggle: () -> Unit
) {
    val barGradient = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF1E293B).copy(alpha = 0.4f), Color(0xFF0F172A).copy(alpha = 0.5f))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFEFF6FF).copy(alpha = 0.6f), Color(0xFFDBEAFE).copy(alpha = 0.4f))
        )
    }
    val textAndArrowColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(barGradient)
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (isExpanded) "▾" else "▸",
            fontSize = 13.sp,
            color = textAndArrowColor,
            modifier = Modifier.padding(end = 8.dp)
        )
        Text(
            text = name.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = textAndArrowColor,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "$countOnline / $countTotal",
            fontSize = 10.sp,
            color = textAndArrowColor.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WlmContactRow(
    contact: Contact,
    isDark: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    var showOptions by remember { mutableStateOf(false) }

    val rowBg = Color.Transparent
    val textCol = if (contact.statusType == "offline") {
        if (isDark) Color(0xFF666666) else Color(0xFF999999)
    } else {
        if (isDark) Color(0xFFE5E5E5) else Color(0xFF1E1E1E)
    }
    
    val statusMsgCol = if (isDark) Color(0xFF888888) else Color(0xFF666666)
    val dividerColor = if (isDark) Color(0xFF2A2A2A) else Color(0xFFF0F0F0)

    val rowModifier = Modifier
        .fillMaxWidth()
        .height(52.dp)
        .combinedClickable(
            onClick = { onSelect() },
            onLongClick = { showOptions = true }
        )
        .padding(horizontal = 12.dp, vertical = 6.dp)
        .alpha(if (contact.statusType == "offline") 0.55f else 1.0f)

    Column {
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarView(
                avatarIndex = contact.avatarIndex,
                size = 36.dp,
                statusType = contact.statusType
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = contact.name,
                        color = textCol,
                        fontSize = 12.sp,
                        fontWeight = if (contact.statusType != "offline") FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    
                    // Typing pen icon overlay if typing
                    if (contact.isTyping) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "✍️",
                            fontSize = 10.sp,
                            modifier = Modifier.alpha(0.8f)
                        )
                    }

                    if (contact.unreadCount > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFE81123))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = contact.unreadCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(1.dp))

                Text(
                    text = if (contact.isTyping) "Escribiendo mensaje..." else contact.statusMessage,
                    color = if (contact.isTyping) Color(0xFF0078D7) else statusMsgCol,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Quick handle to delete/interact
            Text(
                text = "⋮",
                color = textCol.copy(alpha = 0.5f),
                fontSize = 16.sp,
                modifier = Modifier
                    .clickable { showOptions = true }
                    .padding(8.dp)
            )
        }

        DropdownMenu(
            expanded = showOptions,
            onDismissRequest = { showOptions = false }
        ) {
            DropdownMenuItem(
                text = { Text("Abrir Conversación", fontSize = 12.sp) },
                onClick = {
                    showOptions = false
                    onSelect()
                }
            )
            DropdownMenuItem(
                text = { Text("Eliminar Contacto", fontSize = 12.sp, color = Color.Red) },
                onClick = {
                    showOptions = false
                    onDelete()
                }
            )
        }

        HorizontalDivider(color = dividerColor, thickness = 0.5.dp)
    }
}

@Composable
fun WlmRecentChatContactRow(
    contact: Contact,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val textPrimary = if (isDark) Color(0xFFF5F5F5) else Color(0xFF1A1A1A)
    val textSecondary = if (isDark) Color(0xFF888888) else Color(0xFF666666)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarView(avatarIndex = contact.avatarIndex, size = 40.dp, statusType = contact.statusType)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(contact.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (contact.unreadCount > 0) "¡Tienes ${contact.unreadCount} mensajes sin leer!" else contact.statusMessage,
                fontSize = 10.sp,
                color = if (contact.unreadCount > 0) Color(0xFFE81123) else textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun WlmSocialUpdatesFeed(isDark: Boolean) {
    val textPrimary = if (isDark) Color(0xFFF5F5F5) else Color(0xFF1A1A1A)
    val textSecondary = if (isDark) Color(0xFF888888) else Color(0xFF666666)

    val updates = listOf(
        "María García" to "cambió su mensaje personal:\nEn el trabajo sigo 💼 - Hace 5 min",
        "Carlos Rodríguez" to "ahora está escuchando:\nLinkin Park - Numb 🎵 - Hace 15 min",
        "Ana López" to "cambió su foto de perfil:\nMariposa Retro 🦋 - Hace 1 hora",
        "Pablo Martínez" to "cambió su estado:\n🔴 Ocupado (No molestar) - Hace 2 horas",
        "Jefe 😅" to "escribió en su Space de Windows Live:\n'Cómo optimizar tu jornada laboral sin morir en el intento' - Hace 1 día"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "NOVEDADES DE CONTACTOS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = textSecondary
        )

        updates.forEach { (sender, act) ->
            Row {
                Text("🔔", fontSize = 12.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(sender, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0078D7))
                    Text(act, fontSize = 10.sp, color = textPrimary, lineHeight = 13.sp)
                }
            }
        }
    }
}

@Composable
fun WlmEmptyContactsState(isDark: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("👥", fontSize = 28.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "No se encontraron contactos en tu lista.",
            fontSize = 11.sp,
            color = if (isDark) Color.Gray else Color.DarkGray,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun WlmEmptyRecentChatsState(isDark: Boolean) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("💬", fontSize = 28.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            "No tienes conversaciones recientes.\n¡Doble clic en un amigo para chatear!",
            fontSize = 11.sp,
            color = if (isDark) Color.Gray else Color.DarkGray,
            fontWeight = FontWeight.Normal,
            lineHeight = 15.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun WlmBottomActionIcon(
    label: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val col = if (isDark) Color(0xFFBBBBBB) else Color(0xFF444444)
    Text(
        text = label,
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold,
        color = col,
        modifier = Modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp, horizontal = 2.dp)
    )
}

// Custom Modifier extension to draw borders easily
fun Modifier.bottomBorder(strokeWidth: Dp, color: Color) = this.drawBehind {
    val strokeWidthPx = strokeWidth.toPx()
    val width = size.width
    val height = size.height - (strokeWidthPx / 2)
    drawLine(
        color = color,
        start = androidx.compose.ui.geometry.Offset(0f, height),
        end = androidx.compose.ui.geometry.Offset(width, height),
        strokeWidth = strokeWidthPx
    )
}

// Extension function for combinedClickable helper
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Modifier.combinedClickable(
    onClick: () -> Unit,
    onLongClick: () -> Unit
): Modifier {
    return this.then(Modifier.combinedClickable(
        onClick = onClick,
        onLongClick = onLongClick,
        interactionSource = remember { MutableInteractionSource() },
        indication = LocalIndication.current
    ))
}
